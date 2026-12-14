package com.example.data.repository

import com.example.data.local.AssessmentDao
import com.example.data.local.CurriculumConfigDao
import com.example.data.local.SeedData
import com.example.data.local.StudentDao
import com.example.data.local.TeacherDao
import com.example.data.local.TermScorePublishDao
import com.example.data.local.UserAccountDao
import com.example.data.local.UnifiedAssessmentDao
import com.example.data.model.AoIRecord
import com.example.data.model.Assessment
import com.example.data.model.CurriculumGradingConfig
import com.example.data.model.ExamRecord
import com.example.data.model.Student
import com.example.data.model.Subject
import com.example.data.model.Teacher
import com.example.data.model.TermScorePublishStatus
import com.example.data.model.UserAccount
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext

class SchoolRepository(
  private val studentDao: StudentDao,
  private val assessmentDao: AssessmentDao,
  private val teacherDao: TeacherDao,
  private val userAccountDao: UserAccountDao,
  private val termScorePublishDao: TermScorePublishDao,
  private val curriculumConfigDao: CurriculumConfigDao? = null,
  private val unifiedAssessmentDao: UnifiedAssessmentDao? = null
) {

  val gradingConfig: Flow<CurriculumGradingConfig?> =
    curriculumConfigDao?.getConfig() ?: flowOf(CurriculumGradingConfig())

  suspend fun saveGradingConfig(config: CurriculumGradingConfig) {
    withContext(Dispatchers.IO) {
      curriculumConfigDao?.upsertConfig(config)
    }
  }

  val allPublishStatuses: Flow<List<TermScorePublishStatus>> = termScorePublishDao.getAllPublishStatuses()

  fun getPublishStatus(term: String, year: Int, schoolLevel: String): Flow<TermScorePublishStatus?> {
    return termScorePublishDao.getPublishStatus(term, year, schoolLevel)
  }

  suspend fun getPublishStatusDirect(term: String, year: Int, schoolLevel: String): TermScorePublishStatus? {
    return withContext(Dispatchers.IO) {
      termScorePublishDao.getPublishStatusDirect(term, year, schoolLevel)
    }
  }

  suspend fun setPublishStatus(
    term: String,
    year: Int,
    schoolLevel: String,
    isPublished: Boolean,
    publishedBy: String,
    reason: String
  ) {
    withContext(Dispatchers.IO) {
      val existing = termScorePublishDao.getPublishStatusDirect(term, year, schoolLevel)
      if (existing != null) {
        termScorePublishDao.updatePublishStatus(
          term = term,
          year = year,
          schoolLevel = schoolLevel,
          isPublished = isPublished,
          publishedBy = publishedBy,
          timestamp = System.currentTimeMillis(),
          reason = reason
        )
      } else {
        termScorePublishDao.insertOrUpdatePublishStatus(
          TermScorePublishStatus(
            term = term,
            year = year,
            schoolLevel = schoolLevel,
            isPublished = isPublished,
            publishedBy = publishedBy,
            publishedAtMillis = System.currentTimeMillis(),
            lockReason = reason
          )
        )
      }
    }
  }

  val allStudents: Flow<List<Student>> = studentDao.getAllStudents()

  fun getStudentsBySchoolLevel(schoolLevel: String): Flow<List<Student>> {
    return studentDao.getStudentsBySchoolLevel(schoolLevel)
  }

  fun getStudentsByClass(classLevel: String): Flow<List<Student>> {
    return studentDao.getStudentsByClass(classLevel)
  }

  fun getStudentsByLevelAndClass(schoolLevel: String, classLevel: String): Flow<List<Student>> {
    return studentDao.getStudentsByLevelAndClass(schoolLevel, classLevel)
  }

  fun getStudentsByLevelClassAndStream(
    schoolLevel: String,
    classLevel: String,
    stream: String
  ): Flow<List<Student>> {
    return studentDao.getStudentsByLevelClassAndStream(schoolLevel, classLevel, stream)
  }

  fun getDistinctStreamsBySchoolLevel(schoolLevel: String): Flow<List<String>> {
    return studentDao.getDistinctStreamsBySchoolLevel(schoolLevel)
  }

  fun searchStudents(query: String): Flow<List<Student>> {
    return studentDao.searchStudents(query)
  }

  fun getStudentById(id: Long): Flow<Student?> {
    return studentDao.getStudentById(id)
  }

  fun getStudentByLinFlow(lin: String): Flow<Student?> {
    return studentDao.getStudentByLinFlow(lin)
  }

  suspend fun getStudentByLin(lin: String): Student? {
    return withContext(Dispatchers.IO) {
      studentDao.getStudentByLin(lin.trim())
    }
  }

  suspend fun isStudentLinTaken(lin: String): Boolean {
    return withContext(Dispatchers.IO) {
      studentDao.existsByLin(lin.trim())
    }
  }

  val totalStudentCount: Flow<Int> = studentDao.getStudentCount()

  fun getStudentCountBySchoolLevel(schoolLevel: String): Flow<Int> {
    return studentDao.getStudentCountBySchoolLevel(schoolLevel)
  }

  fun getSubjectsBySchoolLevel(schoolLevel: String): Flow<List<Subject>> {
    return studentDao.getSubjectsBySchoolLevel(schoolLevel)
  }

  val allSubjects: Flow<List<Subject>> = studentDao.getAllSubjects()

  val allAoIRecords: Flow<List<AoIRecord>> = assessmentDao.getAllAoIRecords()

  fun getAoIRecordsForStudent(studentId: Long, term: String, year: Int): Flow<List<AoIRecord>> {
    return assessmentDao.getAoIRecordsForStudent(studentId, term, year)
  }

  fun getAllAoIRecordsForStudent(studentId: Long): Flow<List<AoIRecord>> {
    return assessmentDao.getAllAoIRecordsForStudent(studentId)
  }

  val allExamRecords: Flow<List<ExamRecord>> = assessmentDao.getAllExamRecords()

  fun getExamRecordsForStudent(studentId: Long, term: String, year: Int): Flow<List<ExamRecord>> {
    return assessmentDao.getExamRecordsForStudent(studentId, term, year)
  }

  fun getAllExamRecordsForStudent(studentId: Long): Flow<List<ExamRecord>> {
    return assessmentDao.getAllExamRecordsForStudent(studentId)
  }

  suspend fun insertStudent(student: Student): Long {
    return withContext(Dispatchers.IO) {
      studentDao.insertStudent(student)
    }
  }

  suspend fun updateStudent(student: Student) {
    withContext(Dispatchers.IO) {
      studentDao.updateStudent(student)
    }
  }

  suspend fun deleteStudent(student: Student) {
    withContext(Dispatchers.IO) {
      studentDao.deleteStudent(student)
    }
  }

  suspend fun deleteStudentById(studentId: Long) {
    withContext(Dispatchers.IO) {
      studentDao.deleteStudentById(studentId)
    }
  }

  suspend fun updateStudentPhoto(studentId: Long, photoUri: String?) {
    withContext(Dispatchers.IO) {
      studentDao.updateStudentPhoto(studentId, photoUri)
    }
  }

  val allAssessments: Flow<List<Assessment>> =
    unifiedAssessmentDao?.getAllAssessments() ?: flowOf(emptyList())

  fun getAssessmentsForStudent(studentId: Long): Flow<List<Assessment>> {
    return unifiedAssessmentDao?.getAssessmentsForStudent(studentId) ?: flowOf(emptyList())
  }

  fun getAssessmentsForStudentByTerm(studentId: Long, term: String, year: Int): Flow<List<Assessment>> {
    return unifiedAssessmentDao?.getAssessmentsForStudentByTerm(studentId, term, year) ?: flowOf(emptyList())
  }

  suspend fun saveAssessment(assessment: Assessment): Long {
    return withContext(Dispatchers.IO) {
      unifiedAssessmentDao?.insertAssessment(assessment) ?: 0L
    }
  }

  suspend fun deleteAssessment(assessment: Assessment) {
    withContext(Dispatchers.IO) {
      unifiedAssessmentDao?.deleteAssessment(assessment)
    }
  }

  suspend fun saveAoIRecord(record: AoIRecord): Long {
    return withContext(Dispatchers.IO) {
      val id = assessmentDao.insertAoIRecord(record)
      if (unifiedAssessmentDao != null) {
        val existing = unifiedAssessmentDao.getAssessmentForStudentSubjectTerm(
          studentId = record.studentId,
          subjectId = record.subjectId,
          term = record.term,
          year = record.year
        )
        val merged = existing?.copy(
          aoiScore = record.scoreOutOf3,
          aoiMaxScore = 3.0f,
          topicTitle = record.topicTitle.ifBlank { existing.topicTitle },
          genericSkill = record.genericSkill.ifBlank { existing.genericSkill },
          teacherRemarks = record.teacherRemarks.ifBlank { existing.teacherRemarks },
          updatedAtMillis = System.currentTimeMillis()
        ) ?: Assessment(
          studentId = record.studentId,
          subjectId = record.subjectId,
          curriculumLevel = "LOWER_SECONDARY",
          term = record.term,
          year = record.year,
          aoiScore = record.scoreOutOf3,
          aoiMaxScore = 3.0f,
          topicTitle = record.topicTitle,
          genericSkill = record.genericSkill,
          teacherRemarks = record.teacherRemarks
        )
        unifiedAssessmentDao.insertAssessment(merged)
      }
      id
    }
  }

  suspend fun deleteAoIRecord(record: AoIRecord) {
    withContext(Dispatchers.IO) {
      assessmentDao.deleteAoIRecord(record)
    }
  }

  suspend fun saveExamRecord(record: ExamRecord): Long {
    return withContext(Dispatchers.IO) {
      val id = assessmentDao.insertExamRecord(record)
      if (unifiedAssessmentDao != null) {
        val existing = unifiedAssessmentDao.getAssessmentForStudentSubjectTerm(
          studentId = record.studentId,
          subjectId = record.subjectId,
          term = record.term,
          year = record.year
        )
        val merged = existing?.copy(
          endOfTermExamScore = record.marksObtained,
          examMaxScore = record.totalMarks,
          updatedAtMillis = System.currentTimeMillis()
        ) ?: Assessment(
          studentId = record.studentId,
          subjectId = record.subjectId,
          curriculumLevel = "LOWER_SECONDARY",
          term = record.term,
          year = record.year,
          endOfTermExamScore = record.marksObtained,
          examMaxScore = record.totalMarks
        )
        unifiedAssessmentDao.insertAssessment(merged)
      }
      id
    }
  }

  suspend fun deleteExamRecord(record: ExamRecord) {
    withContext(Dispatchers.IO) {
      assessmentDao.deleteExamRecord(record)
    }
  }

  // Teacher operations
  val allTeachers: Flow<List<Teacher>> = teacherDao.getAllTeachers()

  fun getTeacherById(id: Long): Flow<Teacher?> {
    return teacherDao.getTeacherById(id)
  }

  suspend fun saveTeacher(teacher: Teacher): Long {
    return withContext(Dispatchers.IO) {
      if (teacher.id == 0L) {
        teacherDao.insertTeacher(teacher)
      } else {
        teacherDao.updateTeacher(teacher)
        teacher.id
      }
    }
  }

  suspend fun deleteTeacher(teacher: Teacher) {
    withContext(Dispatchers.IO) {
      teacherDao.deleteTeacher(teacher)
    }
  }

  // User Account & Auth operations
  val allUsers: Flow<List<UserAccount>> = userAccountDao.getAllUsers()

  suspend fun findUserByIdentifier(identifier: String): UserAccount? {
    return withContext(Dispatchers.IO) {
      userAccountDao.findUserByIdentifier(identifier.trim())
    }
  }

  suspend fun authenticate(identifier: String, pass: String): UserAccount? {
    return withContext(Dispatchers.IO) {
      userAccountDao.authenticate(identifier.trim(), pass.trim())
    }
  }

  suspend fun resetPassword(userId: Long, newPass: String) {
    withContext(Dispatchers.IO) {
      userAccountDao.updatePassword(userId, newPass.trim())
    }
  }

  suspend fun saveUser(user: UserAccount): Long {
    return withContext(Dispatchers.IO) {
      userAccountDao.insertUser(user)
    }
  }

  suspend fun ensureSeeded() {
    withContext(Dispatchers.IO) {
      val existing = studentDao.getAllStudents().first()
      if (existing.isEmpty()) {
        studentDao.insertSubjects(SeedData.getInitialSubjects())
        studentDao.insertStudents(SeedData.getInitialStudents())
        assessmentDao.insertAoIRecords(SeedData.getInitialAoIRecords())
        assessmentDao.insertExamRecords(SeedData.getInitialExamRecords())
      }
      val existingTeachers = teacherDao.getAllTeachers().first()
      if (existingTeachers.isEmpty()) {
        teacherDao.insertTeachers(SeedData.getInitialTeachers())
      }
      val existingUsers = userAccountDao.getAllUsers().first()
      if (existingUsers.isEmpty()) {
        userAccountDao.insertUsers(SeedData.getInitialUserAccounts())
      }
      if (curriculumConfigDao != null && curriculumConfigDao.getConfigDirect() == null) {
        curriculumConfigDao.upsertConfig(CurriculumGradingConfig())
      }
      if (unifiedAssessmentDao != null && unifiedAssessmentDao.getAllAssessments().first().isEmpty()) {
        unifiedAssessmentDao.insertAssessments(SeedData.getInitialAssessments())
      }
    }
  }
}
