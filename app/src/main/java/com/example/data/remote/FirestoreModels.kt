package com.example.data.remote

import androidx.annotation.Keep
import com.example.data.model.AoIRecord
import com.example.data.model.CurriculumGradingConfig
import com.example.data.model.ExamRecord
import com.example.data.model.Student
import com.example.data.model.Subject
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CloudUserSyncProfile(
  @DocumentId val docId: String = "",
  val userId: String = "",
  val displayName: String = "",
  val email: String? = null,
  val lastSyncSummary: String? = null,
  val syncedStudentsCount: Long = 0L,
  val syncedRecordsCount: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudStudentProfile(
  @DocumentId val docId: String = "",
  val userId: String = "",
  val localId: Long = 0L,
  val lin: String = "",
  val fullName: String = "",
  val gender: String = "Male",
  val classLevel: String = "S.1",
  val stream: String = "",
  val schoolLevel: String = "SECONDARY",
  val guardianName: String = "",
  val guardianContact: String = "",
  val combinationCode: String = "",
  val principalSubjects: String = "",
  val subsidiarySubjects: String = "General Paper, Subsidiary ICT",
  val photoUri: String? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
) {
  fun toRoomStudent(resolvedLocalId: Long = 0L): Student = Student(
    id = resolvedLocalId,
    lin = lin,
    fullName = fullName,
    gender = gender,
    classLevel = classLevel,
    stream = stream,
    schoolLevel = normalizeSchoolLevel(schoolLevel),
    guardianName = guardianName,
    guardianContact = guardianContact,
    combinationCode = combinationCode,
    principalSubjects = principalSubjects,
    subsidiarySubjects = subsidiarySubjects,
    photoUri = photoUri
  )
}

@Keep
@IgnoreExtraProperties
data class CloudSubject(
  @DocumentId val docId: String = "",
  val userId: String = "",
  val localId: Long = 0L,
  val code: String = "",
  val name: String = "",
  val schoolLevel: String = "SECONDARY",
  val coreSubject: Boolean = true,
  val principalSubject: Boolean = false,
  val subsidiarySubject: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
) {
  fun toRoomSubject(resolvedLocalId: Long = 0L): Subject = Subject(
    id = resolvedLocalId,
    code = code,
    name = name,
    schoolLevel = normalizeSchoolLevel(schoolLevel),
    isCore = coreSubject,
    isPrincipal = principalSubject,
    isSubsidiary = subsidiarySubject
  )
}

@Keep
@IgnoreExtraProperties
data class CloudAoIRecord(
  @DocumentId val docId: String = "",
  val userId: String = "",
  val localId: Long = 0L,
  val studentLocalId: Long = 0L,
  val studentLin: String = "",
  val subjectLocalId: Long = 0L,
  val subjectCode: String = "",
  val subjectSchoolLevel: String = "SECONDARY",
  val term: String = "TERM_1",
  val year: Long = 2026L,
  val topicTitle: String = "",
  val genericSkill: String = "",
  val scoreOutOf3: Double = 0.0,
  val teacherRemarks: String = "",
  val dateMillis: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
) {
  fun toRoomAoIRecord(resolvedStudentId: Long, resolvedSubjectId: Long): AoIRecord = AoIRecord(
    id = localId,
    studentId = resolvedStudentId,
    subjectId = resolvedSubjectId,
    term = normalizeTerm(term),
    year = year.toInt(),
    topicTitle = topicTitle,
    genericSkill = genericSkill,
    scoreOutOf3 = scoreOutOf3.toFloat().coerceIn(0f, 3.0f),
    teacherRemarks = teacherRemarks,
    dateMillis = if (dateMillis > 0L) dateMillis else System.currentTimeMillis()
  )
}

@Keep
@IgnoreExtraProperties
data class CloudExamRecord(
  @DocumentId val docId: String = "",
  val userId: String = "",
  val localId: Long = 0L,
  val studentLocalId: Long = 0L,
  val studentLin: String = "",
  val subjectLocalId: Long = 0L,
  val subjectCode: String = "",
  val subjectSchoolLevel: String = "SECONDARY",
  val term: String = "TERM_1",
  val year: Long = 2026L,
  val examType: String = "EOT",
  val marksObtained: Double = 0.0,
  val totalMarks: Double = 100.0,
  val dateMillis: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
) {
  fun toRoomExamRecord(resolvedStudentId: Long, resolvedSubjectId: Long): ExamRecord = ExamRecord(
    id = localId,
    studentId = resolvedStudentId,
    subjectId = resolvedSubjectId,
    term = normalizeTerm(term),
    year = year.toInt(),
    examType = examType,
    marksObtained = marksObtained.toFloat().coerceIn(0f, 100f),
    totalMarks = totalMarks.toFloat().coerceIn(1f, 100f),
    dateMillis = if (dateMillis > 0L) dateMillis else System.currentTimeMillis()
  )
}

@Keep
@IgnoreExtraProperties
data class CloudGradingConfig(
  @DocumentId val docId: String = "",
  val userId: String = "",
  val secondaryAoiWeightPercent: Double = 20.0,
  val secondaryExamWeightPercent: Double = 80.0,
  val secondaryProjectWeightPercent: Double = 0.0,
  val secondaryLevel3MinScore: Double = 2.5,
  val secondaryLevel2MinScore: Double = 1.5,
  val secondaryPassThresholdPercent: Double = 50.0,
  val primaryBotWeightPercent: Double = 15.0,
  val primaryMotWeightPercent: Double = 15.0,
  val primaryEotWeightPercent: Double = 70.0,
  val primaryD1Min: Double = 90.0,
  val primaryD2Min: Double = 80.0,
  val primaryC3Min: Double = 70.0,
  val primaryC4Min: Double = 60.0,
  val primaryC5Min: Double = 55.0,
  val primaryC6Min: Double = 50.0,
  val primaryP7Min: Double = 45.0,
  val primaryP8Min: Double = 40.0,
  val primaryPassThresholdPercent: Double = 50.0,
  val presetName: String = "MoES / NCDC Standard",
  val updatedBy: String = "Cloud Sync",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
) {
  fun toRoomConfig(): CurriculumGradingConfig = CurriculumGradingConfig(
    id = 1,
    secondaryAoiWeightPercent = secondaryAoiWeightPercent.toFloat(),
    secondaryExamWeightPercent = secondaryExamWeightPercent.toFloat(),
    secondaryProjectWeightPercent = secondaryProjectWeightPercent.toFloat(),
    secondaryLevel3MinScore = secondaryLevel3MinScore.toFloat(),
    secondaryLevel2MinScore = secondaryLevel2MinScore.toFloat(),
    secondaryPassThresholdPercent = secondaryPassThresholdPercent.toFloat(),
    primaryBotWeightPercent = primaryBotWeightPercent.toFloat(),
    primaryMotWeightPercent = primaryMotWeightPercent.toFloat(),
    primaryEotWeightPercent = primaryEotWeightPercent.toFloat(),
    primaryD1Min = primaryD1Min.toFloat(),
    primaryD2Min = primaryD2Min.toFloat(),
    primaryC3Min = primaryC3Min.toFloat(),
    primaryC4Min = primaryC4Min.toFloat(),
    primaryC5Min = primaryC5Min.toFloat(),
    primaryC6Min = primaryC6Min.toFloat(),
    primaryP7Min = primaryP7Min.toFloat(),
    primaryP8Min = primaryP8Min.toFloat(),
    primaryPassThresholdPercent = primaryPassThresholdPercent.toFloat(),
    presetName = presetName,
    updatedBy = updatedBy,
    updatedAtMillis = updatedAt?.toDate()?.time ?: System.currentTimeMillis()
  )
}

data class SyncExecutionReport(
  val directionLabel: String,
  val studentsSynced: Int,
  val subjectsSynced: Int,
  val aoiRecordsSynced: Int,
  val examRecordsSynced: Int,
  val gradingConfigSynced: Boolean,
  val timestampMillis: Long = System.currentTimeMillis()
) {
  val totalGradeRecords: Int
    get() = aoiRecordsSynced + examRecordsSynced

  val summaryLine: String
    get() = "$directionLabel: $studentsSynced students, $subjectsSynced subjects, $aoiRecordsSynced AoI + $examRecordsSynced Exam grades"
}

object FirestoreSyncMapper {
  private val SAFE_ID_REGEX = Regex("[^a-zA-Z0-9_\\-]")

  fun toSafeDocId(raw: String, fallback: String): String {
    val cleaned = raw.trim().replace(SAFE_ID_REGEX, "_")
    val nonEmpty = cleaned.ifBlank { fallback }
    return nonEmpty.take(120)
  }

  fun studentDocId(student: Student): String =
    toSafeDocId(student.lin, "stu_${student.id}")

  fun subjectDocId(subject: Subject): String =
    toSafeDocId("${normalizeSchoolLevel(subject.schoolLevel)}_${subject.code}", "sub_${subject.id}")

  fun aoiDocId(record: AoIRecord, studentLin: String, subjectCode: String): String =
    toSafeDocId(
      "aoi_${studentLin}_${subjectCode}_${normalizeTerm(record.term)}_${record.year}_${record.id}",
      "aoi_${record.id}"
    )

  fun examDocId(record: ExamRecord, studentLin: String, subjectCode: String): String =
    toSafeDocId(
      "exam_${studentLin}_${subjectCode}_${normalizeTerm(record.term)}_${record.year}_${record.examType}_${record.id}",
      "exam_${record.id}"
    )

  @Suppress("UNCHECKED_CAST")
  private fun Map<String, Any?>.filterNonNull(): Map<String, Any> =
    filterValues { it != null } as Map<String, Any>

  fun userSyncProfileCreateMap(
    userId: String,
    displayName: String,
    email: String?,
    lastSyncSummary: String?,
    syncedStudentsCount: Int,
    syncedRecordsCount: Int
  ): Map<String, Any> = mapOf(
    "userId" to userId,
    "displayName" to displayName.ifBlank { "EduTrack Educator" }.take(100),
    "email" to email?.take(160),
    "lastSyncSummary" to lastSyncSummary?.take(300),
    "syncedStudentsCount" to syncedStudentsCount.coerceIn(0, 50000).toLong(),
    "syncedRecordsCount" to syncedRecordsCount.coerceIn(0, 200000).toLong(),
    "createdAt" to FieldValue.serverTimestamp(),
    "updatedAt" to FieldValue.serverTimestamp()
  ).filterNonNull()

  fun userSyncProfileUpdateMap(
    displayName: String,
    email: String?,
    lastSyncSummary: String?,
    syncedStudentsCount: Int,
    syncedRecordsCount: Int
  ): Map<String, Any> = mapOf(
    "displayName" to displayName.ifBlank { "EduTrack Educator" }.take(100),
    "email" to email?.take(160),
    "lastSyncSummary" to lastSyncSummary?.take(300),
    "syncedStudentsCount" to syncedStudentsCount.coerceIn(0, 50000).toLong(),
    "syncedRecordsCount" to syncedRecordsCount.coerceIn(0, 200000).toLong(),
    "updatedAt" to FieldValue.serverTimestamp()
  ).filterNonNull()

  fun studentCreateMap(userId: String, student: Student): Map<String, Any> =
    (studentUpdateMap(student) + mapOf(
      "userId" to userId,
      "createdAt" to FieldValue.serverTimestamp()
    )).filterNonNull()

  fun studentUpdateMap(student: Student): Map<String, Any> = mapOf(
    "localId" to student.id.coerceAtLeast(0L),
    "lin" to student.lin.ifBlank { "UG-${student.id}" }.take(64),
    "fullName" to student.fullName.ifBlank { "Unnamed Learner" }.take(120),
    "gender" to student.gender.ifBlank { "Male" }.take(30),
    "classLevel" to student.classLevel.ifBlank { "S.1" }.take(20),
    "stream" to student.stream.take(40),
    "schoolLevel" to normalizeSchoolLevel(student.schoolLevel),
    "guardianName" to student.guardianName.take(120),
    "guardianContact" to student.guardianContact.take(40),
    "combinationCode" to student.combinationCode.take(40),
    "principalSubjects" to student.principalSubjects.take(300),
    "subsidiarySubjects" to student.subsidiarySubjects.take(300),
    "photoUri" to student.photoUri?.take(500),
    "updatedAt" to FieldValue.serverTimestamp()
  ).filterNonNull()

  fun subjectCreateMap(userId: String, subject: Subject): Map<String, Any> =
    (subjectUpdateMap(subject) + mapOf(
      "userId" to userId,
      "createdAt" to FieldValue.serverTimestamp()
    )).filterNonNull()

  fun subjectUpdateMap(subject: Subject): Map<String, Any> = mapOf(
    "localId" to subject.id.coerceAtLeast(0L),
    "code" to subject.code.ifBlank { "SUB-${subject.id}" }.take(32),
    "name" to subject.name.ifBlank { "Subject" }.take(100),
    "schoolLevel" to normalizeSchoolLevel(subject.schoolLevel),
    "coreSubject" to subject.isCore,
    "principalSubject" to subject.isPrincipal,
    "subsidiarySubject" to subject.isSubsidiary,
    "updatedAt" to FieldValue.serverTimestamp()
  ).filterNonNull()

  fun aoiCreateMap(
    userId: String,
    record: AoIRecord,
    studentLin: String,
    subjectCode: String,
    subjectSchoolLevel: String
  ): Map<String, Any> =
    (aoiUpdateMap(record, studentLin, subjectCode, subjectSchoolLevel) + mapOf(
      "userId" to userId,
      "createdAt" to FieldValue.serverTimestamp()
    )).filterNonNull()

  fun aoiUpdateMap(
    record: AoIRecord,
    studentLin: String,
    subjectCode: String,
    subjectSchoolLevel: String
  ): Map<String, Any> = mapOf(
    "localId" to record.id.coerceAtLeast(0L),
    "studentLocalId" to record.studentId.coerceAtLeast(0L),
    "studentLin" to studentLin.ifBlank { "UG-${record.studentId}" }.take(64),
    "subjectLocalId" to record.subjectId.coerceAtLeast(0L),
    "subjectCode" to subjectCode.ifBlank { "SUB-${record.subjectId}" }.take(32),
    "subjectSchoolLevel" to normalizeSchoolLevel(subjectSchoolLevel),
    "term" to normalizeTerm(record.term),
    "year" to record.year.coerceIn(2000, 2100).toLong(),
    "topicTitle" to record.topicTitle.ifBlank { "Activity of Integration" }.take(200),
    "genericSkill" to record.genericSkill.take(150),
    "scoreOutOf3" to record.scoreOutOf3.toDouble().coerceIn(0.0, 3.0),
    "teacherRemarks" to record.teacherRemarks.take(500),
    "dateMillis" to record.dateMillis.coerceAtLeast(0L),
    "updatedAt" to FieldValue.serverTimestamp()
  ).filterNonNull()

  fun examCreateMap(
    userId: String,
    record: ExamRecord,
    studentLin: String,
    subjectCode: String,
    subjectSchoolLevel: String
  ): Map<String, Any> =
    (examUpdateMap(record, studentLin, subjectCode, subjectSchoolLevel) + mapOf(
      "userId" to userId,
      "createdAt" to FieldValue.serverTimestamp()
    )).filterNonNull()

  fun examUpdateMap(
    record: ExamRecord,
    studentLin: String,
    subjectCode: String,
    subjectSchoolLevel: String
  ): Map<String, Any> = mapOf(
    "localId" to record.id.coerceAtLeast(0L),
    "studentLocalId" to record.studentId.coerceAtLeast(0L),
    "studentLin" to studentLin.ifBlank { "UG-${record.studentId}" }.take(64),
    "subjectLocalId" to record.subjectId.coerceAtLeast(0L),
    "subjectCode" to subjectCode.ifBlank { "SUB-${record.subjectId}" }.take(32),
    "subjectSchoolLevel" to normalizeSchoolLevel(subjectSchoolLevel),
    "term" to normalizeTerm(record.term),
    "year" to record.year.coerceIn(2000, 2100).toLong(),
    "examType" to record.examType.ifBlank { "EOT" }.take(40),
    "marksObtained" to record.marksObtained.toDouble().coerceIn(0.0, 100.0),
    "totalMarks" to record.totalMarks.toDouble().coerceIn(1.0, 100.0),
    "dateMillis" to record.dateMillis.coerceAtLeast(0L),
    "updatedAt" to FieldValue.serverTimestamp()
  ).filterNonNull()

  fun gradingConfigCreateMap(userId: String, config: CurriculumGradingConfig): Map<String, Any> =
    (gradingConfigUpdateMap(config) + mapOf(
      "userId" to userId,
      "createdAt" to FieldValue.serverTimestamp()
    )).filterNonNull()

  fun gradingConfigUpdateMap(config: CurriculumGradingConfig): Map<String, Any> = mapOf(
    "secondaryAoiWeightPercent" to config.secondaryAoiWeightPercent.toDouble().coerceIn(0.0, 100.0),
    "secondaryExamWeightPercent" to config.secondaryExamWeightPercent.toDouble().coerceIn(0.0, 100.0),
    "secondaryProjectWeightPercent" to config.secondaryProjectWeightPercent.toDouble().coerceIn(0.0, 100.0),
    "secondaryLevel3MinScore" to config.secondaryLevel3MinScore.toDouble().coerceIn(0.0, 3.0),
    "secondaryLevel2MinScore" to config.secondaryLevel2MinScore.toDouble().coerceIn(0.0, 3.0),
    "secondaryPassThresholdPercent" to config.secondaryPassThresholdPercent.toDouble().coerceIn(0.0, 100.0),
    "primaryBotWeightPercent" to config.primaryBotWeightPercent.toDouble().coerceIn(0.0, 100.0),
    "primaryMotWeightPercent" to config.primaryMotWeightPercent.toDouble().coerceIn(0.0, 100.0),
    "primaryEotWeightPercent" to config.primaryEotWeightPercent.toDouble().coerceIn(0.0, 100.0),
    "primaryD1Min" to config.primaryD1Min.toDouble().coerceIn(1.0, 100.0),
    "primaryD2Min" to config.primaryD2Min.toDouble().coerceIn(1.0, 100.0),
    "primaryC3Min" to config.primaryC3Min.toDouble().coerceIn(1.0, 100.0),
    "primaryC4Min" to config.primaryC4Min.toDouble().coerceIn(1.0, 100.0),
    "primaryC5Min" to config.primaryC5Min.toDouble().coerceIn(1.0, 100.0),
    "primaryC6Min" to config.primaryC6Min.toDouble().coerceIn(1.0, 100.0),
    "primaryP7Min" to config.primaryP7Min.toDouble().coerceIn(1.0, 100.0),
    "primaryP8Min" to config.primaryP8Min.toDouble().coerceIn(1.0, 100.0),
    "primaryPassThresholdPercent" to config.primaryPassThresholdPercent.toDouble().coerceIn(0.0, 100.0),
    "presetName" to config.presetName.take(120),
    "updatedBy" to config.updatedBy.take(120),
    "updatedAt" to FieldValue.serverTimestamp()
  ).filterNonNull()
}

private fun normalizeSchoolLevel(raw: String): String = when (raw.uppercase()) {
  "PRIMARY", "SECONDARY", "UPPER_SECONDARY" -> raw.uppercase()
  else -> "SECONDARY"
}

private fun normalizeTerm(raw: String): String = when (raw.uppercase()) {
  "TERM_1", "TERM_2", "TERM_3" -> raw.uppercase()
  else -> "TERM_1"
}
