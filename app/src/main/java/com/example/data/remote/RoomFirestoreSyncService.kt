package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.local.AppDatabase
import com.example.data.local.AssessmentDao
import com.example.data.local.CurriculumConfigDao
import com.example.data.local.StudentDao
import com.example.data.model.AoIRecord
import com.example.data.model.CurriculumGradingConfig
import com.example.data.model.ExamRecord
import com.example.data.model.Student
import com.example.data.model.Subject
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Bidirectional Room-to-Firestore synchronization service.
 * Stores student profiles, subjects, AoI formative grades, summative exam marks,
 * and grading scale configurations scoped strictly under `users/{uid}/...` in
 * the provisioned named Firestore database.
 */
class RoomFirestoreSyncService(
  private val db: FirebaseFirestore,
  private val studentDao: StudentDao,
  private val assessmentDao: AssessmentDao,
  private val curriculumConfigDao: CurriculumConfigDao? = null,
  private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {

  constructor(context: Context, database: AppDatabase) : this(
    db = FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    ),
    studentDao = database.studentDao(),
    assessmentDao = database.assessmentDao(),
    curriculumConfigDao = database.curriculumConfigDao(),
    auth = FirebaseAuth.getInstance()
  )

  private sealed interface BatchWriteOp {
    data class SetCreate(val ref: DocumentReference, val data: Map<String, Any>) : BatchWriteOp
    data class UpdateExisting(val ref: DocumentReference, val data: Map<String, Any>) : BatchWriteOp
  }

  private fun requireSignedInUid(expectedUserId: String): String {
    val uid = auth.currentUser?.uid
      ?: error("User must be signed in with Google before accessing cloud storage.")
    check(uid == expectedUserId) { "Signed-in Google user changed; refusing cross-user sync." }
    return uid
  }

  private fun userDocRef(userId: String) =
    db.collection("users").document(userId)

  private fun studentsCollection(userId: String) =
    userDocRef(userId).collection("students")

  private fun subjectsCollection(userId: String) =
    userDocRef(userId).collection("subjects")

  private fun aoiCollection(userId: String) =
    userDocRef(userId).collection("aoi_records")

  private fun examsCollection(userId: String) =
    userDocRef(userId).collection("exam_records")

  private fun gradingConfigsCollection(userId: String) =
    userDocRef(userId).collection("grading_configs")

  fun observeUserSyncProfile(userId: String): Flow<CloudUserSyncProfile?> =
    userDocRef(userId)
      .snapshots()
      .map { snapshot ->
        if (snapshot.exists()) {
          snapshot.toObject(CloudUserSyncProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        } else {
          null
        }
      }

  fun observeCloudStudents(userId: String): Flow<List<CloudStudentProfile>> =
    studentsCollection(userId)
      .snapshots()
      .map { snapshot ->
        snapshot.toObjects(CloudStudentProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      }

  fun observeCloudSubjects(userId: String): Flow<List<CloudSubject>> =
    subjectsCollection(userId)
      .snapshots()
      .map { snapshot ->
        snapshot.toObjects(CloudSubject::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      }

  fun observeCloudAoIRecords(userId: String): Flow<List<CloudAoIRecord>> =
    aoiCollection(userId)
      .snapshots()
      .map { snapshot ->
        snapshot.toObjects(CloudAoIRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      }

  fun observeCloudExamRecords(userId: String): Flow<List<CloudExamRecord>> =
    examsCollection(userId)
      .snapshots()
      .map { snapshot ->
        snapshot.toObjects(CloudExamRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      }

  suspend fun pushRoomToFirestore(
    userId: String,
    displayName: String,
    email: String?
  ): Result<SyncExecutionReport> {
    val basePath = "users/$userId"
    return try {
      requireSignedInUid(userId)

      val localStudents = withContext(Dispatchers.IO) { studentDao.getAllStudents().first() }
      val localSubjects = withContext(Dispatchers.IO) { studentDao.getAllSubjects().first() }
      val localAoIs = withContext(Dispatchers.IO) { assessmentDao.getAllAoIRecords().first() }
      val localExams = withContext(Dispatchers.IO) { assessmentDao.getAllExamRecords().first() }
      val localConfig = withContext(Dispatchers.IO) { curriculumConfigDao?.getConfigDirect() }

      val studentsById = localStudents.associateBy { it.id }
      val subjectsById = localSubjects.associateBy { it.id }

      val existingUserSnap = userDocRef(userId).get().await()
      val existingStudentIds = studentsCollection(userId).get().await().documents.mapTo(mutableSetOf()) { it.id }
      val existingSubjectIds = subjectsCollection(userId).get().await().documents.mapTo(mutableSetOf()) { it.id }
      val existingAoIIds = aoiCollection(userId).get().await().documents.mapTo(mutableSetOf()) { it.id }
      val existingExamIds = examsCollection(userId).get().await().documents.mapTo(mutableSetOf()) { it.id }
      val existingConfigSnap = gradingConfigsCollection(userId).document("default").get().await()

      val ops = mutableListOf<BatchWriteOp>()

      localSubjects.forEach { subject ->
        val docId = FirestoreSyncMapper.subjectDocId(subject)
        val ref = subjectsCollection(userId).document(docId)
        if (docId in existingSubjectIds) {
          ops += BatchWriteOp.UpdateExisting(ref, FirestoreSyncMapper.subjectUpdateMap(subject))
        } else {
          ops += BatchWriteOp.SetCreate(ref, FirestoreSyncMapper.subjectCreateMap(userId, subject))
        }
      }

      localStudents.forEach { student ->
        val docId = FirestoreSyncMapper.studentDocId(student)
        val ref = studentsCollection(userId).document(docId)
        if (docId in existingStudentIds) {
          ops += BatchWriteOp.UpdateExisting(ref, FirestoreSyncMapper.studentUpdateMap(student))
        } else {
          ops += BatchWriteOp.SetCreate(ref, FirestoreSyncMapper.studentCreateMap(userId, student))
        }
      }

      var syncedAoICount = 0
      localAoIs.forEach { record ->
        val stu = studentsById[record.studentId] ?: return@forEach
        val sub = subjectsById[record.subjectId] ?: return@forEach
        val docId = FirestoreSyncMapper.aoiDocId(record, stu.lin, sub.code)
        val ref = aoiCollection(userId).document(docId)
        if (docId in existingAoIIds) {
          ops += BatchWriteOp.UpdateExisting(
            ref,
            FirestoreSyncMapper.aoiUpdateMap(record, stu.lin, sub.code, sub.schoolLevel)
          )
        } else {
          ops += BatchWriteOp.SetCreate(
            ref,
            FirestoreSyncMapper.aoiCreateMap(userId, record, stu.lin, sub.code, sub.schoolLevel)
          )
        }
        syncedAoICount++
      }

      var syncedExamCount = 0
      localExams.forEach { record ->
        val stu = studentsById[record.studentId] ?: return@forEach
        val sub = subjectsById[record.subjectId] ?: return@forEach
        val docId = FirestoreSyncMapper.examDocId(record, stu.lin, sub.code)
        val ref = examsCollection(userId).document(docId)
        if (docId in existingExamIds) {
          ops += BatchWriteOp.UpdateExisting(
            ref,
            FirestoreSyncMapper.examUpdateMap(record, stu.lin, sub.code, sub.schoolLevel)
          )
        } else {
          ops += BatchWriteOp.SetCreate(
            ref,
            FirestoreSyncMapper.examCreateMap(userId, record, stu.lin, sub.code, sub.schoolLevel)
          )
        }
        syncedExamCount++
      }

      if (localConfig != null) {
        val cfgRef = gradingConfigsCollection(userId).document("default")
        if (existingConfigSnap.exists()) {
          ops += BatchWriteOp.UpdateExisting(cfgRef, FirestoreSyncMapper.gradingConfigUpdateMap(localConfig))
        } else {
          ops += BatchWriteOp.SetCreate(cfgRef, FirestoreSyncMapper.gradingConfigCreateMap(userId, localConfig))
        }
      }

      val report = SyncExecutionReport(
        directionLabel = "Uploaded Room -> Firestore",
        studentsSynced = localStudents.size,
        subjectsSynced = localSubjects.size,
        aoiRecordsSynced = syncedAoICount,
        examRecordsSynced = syncedExamCount,
        gradingConfigSynced = localConfig != null
      )

      val userRef = userDocRef(userId)
      if (existingUserSnap.exists()) {
        ops += BatchWriteOp.UpdateExisting(
          userRef,
          FirestoreSyncMapper.userSyncProfileUpdateMap(
            displayName = displayName,
            email = email,
            lastSyncSummary = report.summaryLine,
            syncedStudentsCount = localStudents.size,
            syncedRecordsCount = syncedAoICount + syncedExamCount
          )
        )
      } else {
        ops += BatchWriteOp.SetCreate(
          userRef,
          FirestoreSyncMapper.userSyncProfileCreateMap(
            userId = userId,
            displayName = displayName,
            email = email,
            lastSyncSummary = report.summaryLine,
            syncedStudentsCount = localStudents.size,
            syncedRecordsCount = syncedAoICount + syncedExamCount
          )
        )
      }

      commitChunked(ops)
      Result.success(report)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, basePath)
      Result.failure(e)
    }
  }

  suspend fun pullFirestoreToRoom(userId: String): Result<SyncExecutionReport> {
    val basePath = "users/$userId"
    return try {
      requireSignedInUid(userId)

      val cloudSubjects = subjectsCollection(userId).get().await()
        .toObjects(CloudSubject::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      val cloudStudents = studentsCollection(userId).get().await()
        .toObjects(CloudStudentProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      val cloudAoIs = aoiCollection(userId).get().await()
        .toObjects(CloudAoIRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      val cloudExams = examsCollection(userId).get().await()
        .toObjects(CloudExamRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      val cloudConfigSnap = gradingConfigsCollection(userId).document("default").get().await()
      val cloudConfig = if (cloudConfigSnap.exists()) {
        cloudConfigSnap.toObject(CloudGradingConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      } else null

      val report = withContext(Dispatchers.IO) {
        val localSubjects = studentDao.getAllSubjects().first().toMutableList()
        val subjectIdByKey = localSubjects.associateBy { "${it.schoolLevel}:${it.code}" }.toMutableMap()

        val subjectsToInsert = mutableListOf<Subject>()
        cloudSubjects.forEach { cs ->
          val key = "${cs.schoolLevel}:${cs.code}"
          val existing = subjectIdByKey[key]
          val roomSubject = cs.toRoomSubject(resolvedLocalId = existing?.id ?: cs.localId)
          subjectsToInsert += roomSubject
        }
        if (subjectsToInsert.isNotEmpty()) {
          studentDao.insertSubjects(subjectsToInsert)
        }
        val refreshedSubjects = studentDao.getAllSubjects().first()
        val refreshedSubjectMap = refreshedSubjects.associateBy { "${it.schoolLevel}:${it.code}" }

        val localStudents = studentDao.getAllStudents().first()
        val studentByLin = localStudents.associateBy { it.lin }.toMutableMap()
        var mergedStudentsCount = 0
        cloudStudents.forEach { cs ->
          val existingByLin = studentByLin[cs.lin] ?: studentDao.getStudentByLin(cs.lin)
          val targetId = existingByLin?.id ?: 0L
          val roomStudent = cs.toRoomStudent(resolvedLocalId = targetId)
          val insertedId = studentDao.insertStudent(roomStudent)
          val resolved = roomStudent.copy(id = if (targetId > 0L) targetId else insertedId)
          studentByLin[resolved.lin] = resolved
          mergedStudentsCount++
        }

        val existingAoIs = assessmentDao.getAllAoIRecords().first()
        val aoiKeyMap = existingAoIs.associateBy {
          "${it.studentId}:${it.subjectId}:${it.term}:${it.year}:${it.topicTitle}"
        }
        var mergedAoICount = 0
        cloudAoIs.forEach { ca ->
          val resolvedStudentId = studentByLin[ca.studentLin]?.id ?: return@forEach
          val resolvedSubjectId = refreshedSubjectMap["${ca.subjectSchoolLevel}:${ca.subjectCode}"]?.id ?: return@forEach
          val lookupKey = "$resolvedStudentId:$resolvedSubjectId:${ca.term}:${ca.year}:${ca.topicTitle}"
          val existing = aoiKeyMap[lookupKey]
          val roomAoI = ca.toRoomAoIRecord(resolvedStudentId, resolvedSubjectId)
            .copy(id = existing?.id ?: 0L)
          assessmentDao.insertAoIRecord(roomAoI)
          mergedAoICount++
        }

        val existingExams = assessmentDao.getAllExamRecords().first()
        val examKeyMap = existingExams.associateBy {
          "${it.studentId}:${it.subjectId}:${it.term}:${it.year}:${it.examType}"
        }
        var mergedExamCount = 0
        cloudExams.forEach { ce ->
          val resolvedStudentId = studentByLin[ce.studentLin]?.id ?: return@forEach
          val resolvedSubjectId = refreshedSubjectMap["${ce.subjectSchoolLevel}:${ce.subjectCode}"]?.id ?: return@forEach
          val lookupKey = "$resolvedStudentId:$resolvedSubjectId:${ce.term}:${ce.year}:${ce.examType}"
          val existing = examKeyMap[lookupKey]
          val roomExam = ce.toRoomExamRecord(resolvedStudentId, resolvedSubjectId)
            .copy(id = existing?.id ?: 0L)
          assessmentDao.insertExamRecord(roomExam)
          mergedExamCount++
        }

        if (cloudConfig != null && curriculumConfigDao != null) {
          curriculumConfigDao.upsertConfig(cloudConfig.toRoomConfig())
        }

        SyncExecutionReport(
          directionLabel = "Restored Firestore -> Room",
          studentsSynced = mergedStudentsCount,
          subjectsSynced = cloudSubjects.size,
          aoiRecordsSynced = mergedAoICount,
          examRecordsSynced = mergedExamCount,
          gradingConfigSynced = cloudConfig != null
        )
      }

      Result.success(report)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.LIST, basePath)
      Result.failure(e)
    }
  }

  suspend fun syncBidirectional(
    userId: String,
    displayName: String,
    email: String?
  ): Result<SyncExecutionReport> {
    val pushResult = pushRoomToFirestore(userId, displayName, email)
    val pushed = pushResult.getOrElse { return Result.failure(it) }
    val pullResult = pullFirestoreToRoom(userId)
    val pulled = pullResult.getOrElse { return Result.failure(it) }
    return Result.success(
      SyncExecutionReport(
        directionLabel = "Two-Way Sync Complete",
        studentsSynced = maxOf(pushed.studentsSynced, pulled.studentsSynced),
        subjectsSynced = maxOf(pushed.subjectsSynced, pulled.subjectsSynced),
        aoiRecordsSynced = maxOf(pushed.aoiRecordsSynced, pulled.aoiRecordsSynced),
        examRecordsSynced = maxOf(pushed.examRecordsSynced, pulled.examRecordsSynced),
        gradingConfigSynced = pushed.gradingConfigSynced || pulled.gradingConfigSynced
      )
    )
  }

  suspend fun syncSingleStudent(userId: String, student: Student): Result<Unit> {
    val docId = FirestoreSyncMapper.studentDocId(student)
    val path = "users/$userId/students/$docId"
    return try {
      requireSignedInUid(userId)
      val ref = studentsCollection(userId).document(docId)
      val existing = ref.get().await()
      if (existing.exists()) {
        ref.update(FirestoreSyncMapper.studentUpdateMap(student)).await()
      } else {
        ref.set(FirestoreSyncMapper.studentCreateMap(userId, student)).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteStudentFromCloud(userId: String, student: Student): Result<Unit> {
    val docId = FirestoreSyncMapper.studentDocId(student)
    val path = "users/$userId/students/$docId"
    return try {
      requireSignedInUid(userId)
      studentsCollection(userId).document(docId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  suspend fun syncSingleAoIRecord(
    userId: String,
    record: AoIRecord,
    studentLin: String,
    subjectCode: String,
    subjectSchoolLevel: String
  ): Result<Unit> {
    val docId = FirestoreSyncMapper.aoiDocId(record, studentLin, subjectCode)
    val path = "users/$userId/aoi_records/$docId"
    return try {
      requireSignedInUid(userId)
      val ref = aoiCollection(userId).document(docId)
      val existing = ref.get().await()
      if (existing.exists()) {
        ref.update(FirestoreSyncMapper.aoiUpdateMap(record, studentLin, subjectCode, subjectSchoolLevel)).await()
      } else {
        ref.set(FirestoreSyncMapper.aoiCreateMap(userId, record, studentLin, subjectCode, subjectSchoolLevel)).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun syncSingleExamRecord(
    userId: String,
    record: ExamRecord,
    studentLin: String,
    subjectCode: String,
    subjectSchoolLevel: String
  ): Result<Unit> {
    val docId = FirestoreSyncMapper.examDocId(record, studentLin, subjectCode)
    val path = "users/$userId/exam_records/$docId"
    return try {
      requireSignedInUid(userId)
      val ref = examsCollection(userId).document(docId)
      val existing = ref.get().await()
      if (existing.exists()) {
        ref.update(FirestoreSyncMapper.examUpdateMap(record, studentLin, subjectCode, subjectSchoolLevel)).await()
      } else {
        ref.set(FirestoreSyncMapper.examCreateMap(userId, record, studentLin, subjectCode, subjectSchoolLevel)).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun syncGradingConfig(userId: String, config: CurriculumGradingConfig): Result<Unit> {
    val path = "users/$userId/grading_configs/default"
    return try {
      requireSignedInUid(userId)
      val ref = gradingConfigsCollection(userId).document("default")
      val existing = ref.get().await()
      if (existing.exists()) {
        ref.update(FirestoreSyncMapper.gradingConfigUpdateMap(config)).await()
      } else {
        ref.set(FirestoreSyncMapper.gradingConfigCreateMap(userId, config)).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  private suspend fun commitChunked(ops: List<BatchWriteOp>) {
    ops.chunked(400).forEach { chunk ->
      val batch = db.batch()
      chunk.forEach { op ->
        when (op) {
          is BatchWriteOp.SetCreate -> batch.set(op.ref, op.data)
          is BatchWriteOp.UpdateExisting -> batch.update(op.ref, op.data)
        }
      }
      batch.commit().await()
    }
  }
}
