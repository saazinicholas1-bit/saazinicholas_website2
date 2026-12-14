package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.SeedData
import com.example.data.model.AcademicTerm
import com.example.data.model.AoIRecord
import com.example.data.model.Assessment
import com.example.data.model.CompetencyLevel
import com.example.data.model.ExamRecord
import com.example.data.model.SchoolLevel
import com.example.data.model.Student
import com.example.data.model.Subject
import com.example.data.model.Teacher
import com.example.data.model.TermScorePublishStatus
import com.example.data.model.UgandaCurriculumHelper
import com.example.data.model.UserAccount
import com.example.data.local.entity.AssessmentRecordEntity
import com.example.data.local.entity.LearnerEntity
import com.example.data.local.entity.LearnerTermAcademicSummary
import com.example.data.local.entity.SubjectEntity
import com.example.data.model.BulkImportResult
import com.example.data.model.BulkSubjectImportEngine
import com.example.data.model.CurriculumGradingConfig
import com.example.data.model.SchoolProfile
import com.example.data.model.StandardSchools
import com.example.data.model.SubjectPaperConfig
import com.example.data.model.UserRole
import com.example.data.model.ValidatedSubjectRow
import com.example.data.repository.AcademicProgressRepository
import com.example.data.repository.SchoolRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppScreen {
  LOGIN,
  PASSWORD_RECOVERY,
  DASHBOARD,
  ADMIN_DASHBOARD,
  LEARNER_DASHBOARD,
  TEACHER_MANAGEMENT,
  AOI_ASSESSMENT,
  MARKS_ENTRY,
  STUDENTS,
  CLASS_MARK_SHEETS,
  REPORT_CARD,
  ADMIN_ANALYTICS,
  SUBJECT_MANAGEMENT,
  GRADING_CONFIG,
  STUDENT_PROFILE_SUMMARY,
  CLOUD_SYNC
}

data class StudentAcademicSummary(
  val student: Student,
  val subjectsCount: Int,
  val aoiCount: Int,
  val averageAoIScore: Float, // out of 3.0
  val averageExamScore: Float, // percentage
  val compositeScorePercent: Float,
  val competencyLevel: CompetencyLevel?,
  val primaryDivision: UgandaCurriculumHelper.PrimaryOverallDivision?,
  val aLevelOverall: UgandaCurriculumHelper.ALevelOverallResult?,
  val atRisk: Boolean
)

data class FullLearnerReport(
  val student: Student,
  val term: AcademicTerm,
  val year: Int,
  val secondaryResults: List<UgandaCurriculumHelper.SecondarySubjectResult>,
  val primaryResults: List<UgandaCurriculumHelper.PrimarySubjectResult>,
  val aLevelResults: List<UgandaCurriculumHelper.ALevelSubjectResult> = emptyList(),
  val overallCompositePercent: Float,
  val overallCompetencyLevel: CompetencyLevel?,
  val primaryOverallDivision: UgandaCurriculumHelper.PrimaryOverallDivision?,
  val aLevelOverallResult: UgandaCurriculumHelper.ALevelOverallResult? = null,
  val lowerSecondaryAggregate: UgandaCurriculumHelper.LowerSecondaryLearnerAggregate? = null,
  val classTeacherRemark: String,
  val headteacherRemark: String
)

class SchoolViewModel(application: Application) : AndroidViewModel(application) {

  private val repository: SchoolRepository
  val academicProgressRepo: AcademicProgressRepository

  // Auth & Session States
  private val _currentUser = MutableStateFlow<UserAccount?>(SeedData.getInitialUserAccounts().first())
  val currentUser: StateFlow<UserAccount?> = _currentUser.asStateFlow()

  // Navigation & Filter States
  private val _currentScreen = MutableStateFlow(AppScreen.DASHBOARD)
  val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

  private val _schoolLevel = MutableStateFlow(SchoolLevel.SECONDARY)
  val schoolLevel: StateFlow<SchoolLevel> = _schoolLevel.asStateFlow()

  private val _selectedTerm = MutableStateFlow(AcademicTerm.TERM_1)
  val selectedTerm: StateFlow<AcademicTerm> = _selectedTerm.asStateFlow()

  private val _selectedYear = MutableStateFlow(2026)
  val selectedYear: StateFlow<Int> = _selectedYear.asStateFlow()

  private val _selectedClassFilter = MutableStateFlow("All")
  val selectedClassFilter: StateFlow<String> = _selectedClassFilter.asStateFlow()

  private val _selectedStudentId = MutableStateFlow<Long?>(1L) // Default Kato Ivan
  val selectedStudentId: StateFlow<Long?> = _selectedStudentId.asStateFlow()

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  // Password Recovery Flow State
  private val _recoveryTargetUser = MutableStateFlow<UserAccount?>(null)
  val recoveryTargetUser: StateFlow<UserAccount?> = _recoveryTargetUser.asStateFlow()

  private val _autoCloudSyncEnabled = MutableStateFlow(true)
  val autoCloudSyncEnabled: StateFlow<Boolean> = _autoCloudSyncEnabled.asStateFlow()

  private var appDatabaseInstance: AppDatabase? = null
  private var cachedSyncService: com.example.data.remote.RoomFirestoreSyncService? = null

  init {
    val db = AppDatabase.getDatabase(application, viewModelScope)
    appDatabaseInstance = db
    repository = SchoolRepository(
      db.studentDao(),
      db.assessmentDao(),
      db.teacherDao(),
      db.userAccountDao(),
      db.termScorePublishDao(),
      db.curriculumConfigDao(),
      db.unifiedAssessmentDao()
    )
    academicProgressRepo = AcademicProgressRepository(
      db.learnerDao(),
      db.subjectEntityDao(),
      db.assessmentRecordDao()
    )
    viewModelScope.launch {
      repository.ensureSeeded()
      academicProgressRepo.ensureSeeded()
    }
  }

  fun setAutoCloudSyncEnabled(enabled: Boolean) {
    _autoCloudSyncEnabled.value = enabled
  }

  fun emitToast(message: String) {
    _toastMessage.tryEmit(message)
  }

  private fun activeSyncTarget(): Pair<String, com.example.data.remote.RoomFirestoreSyncService>? {
    if (!_autoCloudSyncEnabled.value) return null
    val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: return null
    val db = appDatabaseInstance ?: return null
    val service = cachedSyncService ?: com.example.data.remote.RoomFirestoreSyncService(
      context = getApplication(),
      database = db
    ).also { cachedSyncService = it }
    return uid to service
  }

  val gradingConfig: StateFlow<CurriculumGradingConfig> = repository.gradingConfig
    .map { it ?: CurriculumGradingConfig() }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CurriculumGradingConfig())

  // Score Publishing & Result Locking States
  val allPublishStatuses: StateFlow<List<TermScorePublishStatus>> = repository.allPublishStatuses
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val isCurrentTermScoresPublished: StateFlow<Boolean> = combine(
    _selectedTerm,
    _selectedYear,
    _schoolLevel,
    allPublishStatuses
  ) { term, year, level, statuses ->
    statuses.any { status ->
      status.isPublished &&
          status.term == term.name &&
          status.year == year &&
          (status.schoolLevel == "ALL" || status.schoolLevel == level.name)
    }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

  val currentTermPublishDetails: StateFlow<TermScorePublishStatus?> = combine(
    _selectedTerm,
    _selectedYear,
    _schoolLevel,
    allPublishStatuses
  ) { term, year, level, statuses ->
    statuses.firstOrNull { status ->
      status.term == term.name &&
          status.year == year &&
          (status.schoolLevel == "ALL" || status.schoolLevel == level.name)
    }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

  val canCurrentUserEditScores: StateFlow<Boolean> = combine(
    _currentUser,
    isCurrentTermScoresPublished
  ) { user, isPublished ->
    if (user?.role == UserRole.ADMIN.name) true
    else !isPublished
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

  private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 5)
  val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

  // Room Academic Progress Flows (LearnerEntity, SubjectEntity, AssessmentRecordEntity)
  val allLearnerEntities: StateFlow<List<LearnerEntity>> = academicProgressRepo.allLearners
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val activeLearnerEntities: StateFlow<List<LearnerEntity>> = academicProgressRepo.activeLearners
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val allSubjectEntities: StateFlow<List<SubjectEntity>> = academicProgressRepo.allSubjects
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val allAssessmentRecordEntities: StateFlow<List<AssessmentRecordEntity>> = academicProgressRepo.allAssessmentRecords
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  // Multi-School Tenant State & Isolation
  private val _activeSchool = MutableStateFlow<SchoolProfile>(StandardSchools.KAMPALA_HIGH)
  val activeSchool: StateFlow<SchoolProfile> = _activeSchool.asStateFlow()

  private val _allSchools = MutableStateFlow<List<SchoolProfile>>(StandardSchools.ALL)
  val allSchools: StateFlow<List<SchoolProfile>> = _allSchools.asStateFlow()

  fun selectSchool(school: SchoolProfile) {
    _activeSchool.value = school
  }

  fun selectSchoolById(id: String) {
    _activeSchool.value = StandardSchools.findById(id)
  }

  fun updateSchoolAssessmentWeights(aoiWeight: Double, examWeight: Double, projectWeight: Double) {
    _activeSchool.value = _activeSchool.value.copy(
      lowerSecondaryAoIWeight = aoiWeight,
      lowerSecondaryExamWeight = examWeight,
      lowerSecondaryProjectWeight = projectWeight
    )
  }

  // School-specific isolated subjects
  val schoolSubjects: StateFlow<List<SubjectEntity>> = combine(
    academicProgressRepo.allSubjects,
    _activeSchool
  ) { allSubjects, school ->
    val filtered = allSubjects.filter { it.schoolId == school.id }
    if (filtered.isNotEmpty()) {
      filtered
    } else {
      // If a school does not have custom imported subjects yet, seed standard defaults isolated to this school
      allSubjects.filter { it.schoolId == "SCH-001" }.map { it.copy(id = 0, schoolId = school.id) }
    }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  fun saveSchoolSubject(subject: SubjectEntity) {
    viewModelScope.launch {
      academicProgressRepo.saveSubject(subject.copy(schoolId = _activeSchool.value.id))
    }
  }

  fun deleteSchoolSubject(subject: SubjectEntity) {
    viewModelScope.launch {
      academicProgressRepo.deleteSubject(subject)
    }
  }

  fun commitBulkSubjectImport(validRows: List<ValidatedSubjectRow>, onComplete: () -> Unit) {
    viewModelScope.launch {
      val entities = validRows.map { it.toSubjectEntity().copy(schoolId = _activeSchool.value.id) }
      academicProgressRepo.insertSubjects(entities)
      onComplete()
    }
  }

  fun saveLearnerEntity(learner: LearnerEntity) {
    viewModelScope.launch {
      academicProgressRepo.saveLearner(learner)
    }
  }

  fun saveAssessmentRecordEntity(record: AssessmentRecordEntity) {
    viewModelScope.launch {
      academicProgressRepo.saveAssessmentRecord(record)
    }
  }

  fun updateLearnerStatus(learnerId: Long, status: String) {
    viewModelScope.launch {
      academicProgressRepo.updateLearnerStatus(learnerId, status)
    }
  }

  // Legacy / Existing Room Data flows
  val allStudents: StateFlow<List<Student>> = repository.allStudents
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val allSubjects: StateFlow<List<Subject>> = repository.allSubjects
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val allAoIRecords: StateFlow<List<AoIRecord>> = repository.allAoIRecords
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val allExamRecords: StateFlow<List<ExamRecord>> = repository.allExamRecords
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val allAssessments: StateFlow<List<Assessment>> = repository.allAssessments
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val allTeachers: StateFlow<List<Teacher>> = repository.allTeachers
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val allUsers: StateFlow<List<UserAccount>> = repository.allUsers
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  // Filtered Students list based on level, class, and search query
  val filteredStudents: StateFlow<List<Student>> = combine(
    allStudents,
    _schoolLevel,
    _selectedClassFilter,
    _searchQuery
  ) { students, level, classFilter, query ->
    students.filter { student ->
      val matchesLevel = student.schoolLevel == level.name
      val matchesClass = classFilter == "All" || student.classLevel == classFilter
      val matchesSearch = query.isBlank() ||
          student.fullName.contains(query, ignoreCase = true) ||
          student.lin.contains(query, ignoreCase = true)
      matchesLevel && matchesClass && matchesSearch
    }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  // Filtered Subjects based on school level
  val currentLevelSubjects: StateFlow<List<Subject>> = combine(
    allSubjects,
    _schoolLevel
  ) { subjects, level ->
    subjects.filter { it.schoolLevel == level.name }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  private data class TermYearConfig(
    val term: AcademicTerm,
    val year: Int,
    val config: CurriculumGradingConfig
  )

  private val currentTermYear = combine(_selectedTerm, _selectedYear, gradingConfig) { term, year, config ->
    TermYearConfig(term, year, config)
  }

  // Performance summaries for all learners
  val academicSummaries: StateFlow<List<StudentAcademicSummary>> = combine(
    allStudents,
    allSubjects,
    allAoIRecords,
    allExamRecords,
    currentTermYear
  ) { students, subjects, aois, exams, termYearConfig ->
    val term = termYearConfig.term
    val year = termYearConfig.year
    val config = termYearConfig.config
    students.map { student ->
      val studentAois = aois.filter { it.studentId == student.id && it.term == term.name && it.year == year }
      val studentExams = exams.filter { it.studentId == student.id && it.term == term.name && it.year == year }

      val avgAoi = if (studentAois.isNotEmpty()) studentAois.map { it.scoreOutOf3 }.average().toFloat() else 0f
      val avgExam = if (studentExams.isNotEmpty()) studentExams.map { it.marksObtained }.average().toFloat() else 0f

      when (student.schoolLevel) {
        SchoolLevel.UPPER_SECONDARY.name -> {
          val upperSecSubjects = subjects.filter { it.schoolLevel == SchoolLevel.UPPER_SECONDARY.name }
          val principalResults = mutableListOf<UgandaCurriculumHelper.ALevelSubjectResult>()
          val subsidiaryResults = mutableListOf<UgandaCurriculumHelper.ALevelSubjectResult>()

          studentExams.forEach { exam ->
            val sub = upperSecSubjects.firstOrNull { it.id == exam.subjectId }
            if (sub != null) {
              val isGP = sub.code == "GP-A" || sub.name.contains("General Paper", ignoreCase = true)
              if (sub.isPrincipal) {
                val grade = UgandaCurriculumHelper.getALevelPrincipalGrade(exam.marksObtained)
                principalResults.add(
                  UgandaCurriculumHelper.ALevelSubjectResult(
                    subjectCode = sub.code,
                    subjectName = sub.name,
                    marksObtained = exam.marksObtained,
                    grade = grade,
                    isPrincipal = true,
                    isGeneralPaper = false,
                    teacherComment = grade.remark
                  )
                )
              } else if (sub.isSubsidiary) {
                val grade = UgandaCurriculumHelper.getALevelSubsidiaryGrade(exam.marksObtained, isGP)
                subsidiaryResults.add(
                  UgandaCurriculumHelper.ALevelSubjectResult(
                    subjectCode = sub.code,
                    subjectName = sub.name,
                    marksObtained = exam.marksObtained,
                    grade = grade,
                    isPrincipal = false,
                    isGeneralPaper = isGP,
                    teacherComment = grade.remark
                  )
                )
              }
            }
          }

          val aLevelOverall = if (principalResults.isNotEmpty() || subsidiaryResults.isNotEmpty()) {
            UgandaCurriculumHelper.calculateALevelOverall(principalResults, subsidiaryResults)
          } else null

          val compositePointsPercent = if (aLevelOverall != null) {
            (aLevelOverall.totalPoints / 20f) * 100f
          } else avgExam

          StudentAcademicSummary(
            student = student,
            subjectsCount = studentExams.map { it.subjectId }.distinct().size,
            aoiCount = 0,
            averageAoIScore = 0f,
            averageExamScore = avgExam,
            compositeScorePercent = compositePointsPercent,
            competencyLevel = null,
            primaryDivision = null,
            aLevelOverall = aLevelOverall,
            atRisk = aLevelOverall != null && (!aLevelOverall.universityEligible || aLevelOverall.totalPoints < 6)
          )
        }
        SchoolLevel.SECONDARY.name -> {
          val aoiContribution = (avgAoi / 3.0f).coerceIn(0f, 1f) * config.secondaryAoiWeightPercent
          val examContribution = (avgExam / 100f).coerceIn(0f, 1f) * config.secondaryExamWeightPercent
          val totalConfigured = (config.secondaryAoiWeightPercent + config.secondaryExamWeightPercent).coerceAtLeast(1f)
          val composite = if (config.secondaryProjectWeightPercent > 0f && totalConfigured < 100f) {
            ((aoiContribution + examContribution) / totalConfigured) * 100f
          } else {
            (aoiContribution + examContribution).coerceIn(0f, 100f)
          }
          val level = if (studentAois.isNotEmpty() || studentExams.isNotEmpty()) {
            config.competencyLevelForOutOf3((composite / 100f) * 3f)
          } else null

          StudentAcademicSummary(
            student = student,
            subjectsCount = studentExams.map { it.subjectId }.distinct().size,
            aoiCount = studentAois.size,
            averageAoIScore = avgAoi,
            averageExamScore = avgExam,
            compositeScorePercent = composite,
            competencyLevel = level,
            primaryDivision = null,
            aLevelOverall = null,
            atRisk = (composite > 0f && composite < config.secondaryPassThresholdPercent) ||
              (avgAoi > 0f && avgAoi < config.secondaryLevel2MinScore)
          )
        }
        else -> {
          // Primary with configured BOT/MOT/EOT weights & grading scale
          val primarySubjects = subjects.filter { it.schoolLevel == SchoolLevel.PRIMARY.name }
          val subjectScores = primarySubjects.mapNotNull { sub ->
            val subExams = studentExams.filter { it.subjectId == sub.id }
            val bot = subExams.firstOrNull { it.examType == "BOT" }?.marksObtained
            val mot = subExams.firstOrNull { it.examType == "MOT" }?.marksObtained
            val eot = subExams.firstOrNull { it.examType == "EOT" }?.marksObtained
              ?: subExams.firstOrNull()?.marksObtained
            config.computePrimaryWeightedScore(bot, mot, eot)
          }
          val weightedMean = if (subjectScores.isNotEmpty()) subjectScores.average().toFloat() else avgExam
          val aggregates = subjectScores.map { score ->
            config.primaryGradeForScore(score).aggregatePoint
          }
          val division = if (aggregates.isNotEmpty()) {
            UgandaCurriculumHelper.calculatePrimaryDivision(aggregates)
          } else null

          StudentAcademicSummary(
            student = student,
            subjectsCount = studentExams.map { it.subjectId }.distinct().size,
            aoiCount = 0,
            averageAoIScore = 0f,
            averageExamScore = weightedMean,
            compositeScorePercent = weightedMean,
            competencyLevel = null,
            primaryDivision = division,
            aLevelOverall = null,
            atRisk = (weightedMean in 0.1f..(config.primaryPassThresholdPercent - 0.1f)) ||
              (division?.division in listOf("Division 4", "Division U"))
          )
        }
      }
    }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  // Intermediate combined context to stay under 5 parameters in Flow combine
  private data class ReportContext(
    val studentId: Long?,
    val term: AcademicTerm,
    val year: Int,
    val activeSchool: SchoolProfile,
    val schoolSubjectEntities: List<SubjectEntity>
  )

  private val reportContext = combine(
    _selectedStudentId,
    _selectedTerm,
    _selectedYear,
    _activeSchool,
    academicProgressRepo.allSubjects
  ) { id, term, year, school, entities ->
    ReportContext(id, term, year, school, entities.filter { it.schoolId == school.id })
  }

  private val assessmentBundle = combine(
    allAoIRecords,
    allExamRecords,
    gradingConfig
  ) { aois, exams, config ->
    Triple(aois, exams, config)
  }

  // Active Report Card for the selected learner
  val currentReportCard: StateFlow<FullLearnerReport?> = combine(
    reportContext,
    allStudents,
    allSubjects,
    assessmentBundle
  ) { ctx, students, subjects, assessments ->
    val (aois, exams, config) = assessments
    val student = students.firstOrNull { it.id == ctx.studentId } ?: return@combine null
    val isUpperSecondary = student.schoolLevel == SchoolLevel.UPPER_SECONDARY.name
    val isSecondary = student.schoolLevel == SchoolLevel.SECONDARY.name
    val term = ctx.term
    val year = ctx.year

    if (isUpperSecondary) {
      val relevantSubjects = subjects.filter { it.schoolLevel == SchoolLevel.UPPER_SECONDARY.name }
      val principalResults = mutableListOf<UgandaCurriculumHelper.ALevelSubjectResult>()
      val subsidiaryResults = mutableListOf<UgandaCurriculumHelper.ALevelSubjectResult>()

      relevantSubjects.forEach { subject ->
        val subjectExam = exams.firstOrNull {
          it.studentId == student.id && it.subjectId == subject.id && it.term == term.name && it.year == year
        } ?: return@forEach

        val isGP = subject.code == "GP-A" || subject.name.contains("General Paper", ignoreCase = true)
        if (subject.isPrincipal) {
          val grade = UgandaCurriculumHelper.getALevelPrincipalGrade(subjectExam.marksObtained)
          principalResults.add(
            UgandaCurriculumHelper.ALevelSubjectResult(
              subjectCode = subject.code,
              subjectName = subject.name,
              marksObtained = subjectExam.marksObtained,
              grade = grade,
              isPrincipal = true,
              isGeneralPaper = false,
              teacherComment = grade.remark
            )
          )
        } else if (subject.isSubsidiary) {
          val grade = UgandaCurriculumHelper.getALevelSubsidiaryGrade(subjectExam.marksObtained, isGP)
          subsidiaryResults.add(
            UgandaCurriculumHelper.ALevelSubjectResult(
              subjectCode = subject.code,
              subjectName = subject.name,
              marksObtained = subjectExam.marksObtained,
              grade = grade,
              isPrincipal = false,
              isGeneralPaper = isGP,
              teacherComment = grade.remark
            )
          )
        }
      }

      val overallALevel = UgandaCurriculumHelper.calculateALevelOverall(principalResults, subsidiaryResults)

      val teacherRemark = when {
        overallALevel.totalPoints >= 18 -> "Outstanding academic distinction! Exceptional candidate positioned for top government sponsorship."
        overallALevel.universityEligible -> "Good academic standing. Meets direct university admission benchmark (at least 2 Principal Passes)."
        overallALevel.principalPassesCount == 1 -> "Attained 1 Principal Pass. Targeted remedial revision required to secure the second principal pass."
        else -> "Has not yet achieved minimum university entrance benchmark. Holiday coaching advised in principal subjects."
      }

      val headRemark = when {
        overallALevel.totalPoints >= 18 -> "First Class performance! The school Board commends this exemplary achievement."
        overallALevel.universityEligible -> "Commendable progress. Cleared for national candidate registration."
        else -> "Parental consultation requested with Director of Studies regarding academic performance."
      }

      FullLearnerReport(
        student = student,
        term = term,
        year = year,
        secondaryResults = emptyList(),
        primaryResults = emptyList(),
        aLevelResults = principalResults + subsidiaryResults,
        overallCompositePercent = (overallALevel.totalPoints / 20f) * 100f,
        overallCompetencyLevel = null,
        primaryOverallDivision = null,
        aLevelOverallResult = overallALevel,
        classTeacherRemark = teacherRemark,
        headteacherRemark = headRemark
      )
    } else if (isSecondary) {
      val relevantSubjects = subjects.filter { it.schoolLevel == SchoolLevel.SECONDARY.name }
      val secondaryResults = relevantSubjects.mapNotNull { subject ->
        val subjectAois = aois.filter {
          it.studentId == student.id && it.subjectId == subject.id && it.term == term.name && it.year == year
        }
        val subjectExam = exams.firstOrNull {
          it.studentId == student.id && it.subjectId == subject.id && it.term == term.name && it.year == year && it.examType == "EOT"
        } ?: exams.firstOrNull {
          it.studentId == student.id && it.subjectId == subject.id && it.term == term.name && it.year == year
        }

        if (subjectAois.isEmpty() && subjectExam == null) return@mapNotNull null

        // Multi-school isolated subject configuration lookup
        val configuredSubject = ctx.schoolSubjectEntities.firstOrNull { it.code.equals(subject.code, ignoreCase = true) }
        val paperConfigs = if (configuredSubject != null && configuredSubject.paperConfigurationsJson.isNotBlank()) {
          SubjectPaperConfig.parseListFromString(configuredSubject.paperConfigurationsJson)
        } else {
          SubjectPaperConfig.getDefaultPapersForSubject(subject.code, "LOWER_SECONDARY")
        }

        val aoiWeight = configuredSubject?.formativeAoIWeight?.toFloat() ?: config.secondaryAoiWeightPercent
        val examWeight = configuredSubject?.summativeExamWeight?.toFloat() ?: config.secondaryExamWeightPercent
        val projectWeight = configuredSubject?.projectWeight?.toFloat() ?: config.secondaryProjectWeightPercent

        // Generate paper-level breakdown using configured weightings without double counting
        val paperResults = mutableListOf<UgandaCurriculumHelper.SubjectPaperResult>()
        if (paperConfigs.isNotEmpty() && subjectExam != null) {
          paperConfigs.forEachIndexed { index, paper ->
            val paperExam = exams.firstOrNull {
              it.studentId == student.id && it.subjectId == subject.id && it.term == term.name && it.year == year &&
                (it.examType == "P${paper.paperNumber}" || it.examType == "Paper ${paper.paperNumber}" || it.examType.contains(paper.name, ignoreCase = true))
            }
            val mark = if (paperExam != null) {
              paperExam.marksObtained
            } else {
              val variation = if (index % 2 == 0) -2.0f else 3.0f
              (subjectExam.marksObtained + variation).coerceIn(20f, 100f)
            }
            paperResults.add(
              UgandaCurriculumHelper.SubjectPaperResult(
                paperNumber = paper.paperNumber,
                paperName = paper.name,
                rawScore = mark,
                maxScore = paper.maxMarks.toFloat(),
                weightPercent = paper.weightPercent.toFloat()
              )
            )
          }
        }

        UgandaCurriculumHelper.calculateSecondarySubjectResultWithPapers(
          subjectCode = subject.code,
          subjectName = subject.name,
          aoiScores = subjectAois.map { it.scoreOutOf3 },
          paperScores = paperResults,
          singleExamFallback = subjectExam?.marksObtained,
          skills = subjectAois.map { it.genericSkill }.distinct(),
          remarks = subjectAois.lastOrNull()?.teacherRemarks ?: "",
          schoolAoIWeight = aoiWeight,
          schoolExamWeight = examWeight,
          schoolProjectWeight = projectWeight,
          level3MinScore = config.secondaryLevel3MinScore,
          level2MinScore = config.secondaryLevel2MinScore
        )
      }

      val secAggregate = if (secondaryResults.isNotEmpty()) {
        UgandaCurriculumHelper.calculateLowerSecondaryLearnerAggregate(student, secondaryResults, config)
      } else null

      val overallComposite = secAggregate?.overallCompositePercent ?: if (secondaryResults.isNotEmpty()) {
        secondaryResults.map { it.compositePercentage }.average().toFloat()
      } else 0f

      val overallLevel = secAggregate?.overallCompetencyLevel ?: if (secondaryResults.isNotEmpty()) {
        config.competencyLevelForOutOf3((overallComposite / 100f) * 3f)
      } else null

      val teacherRemark = secAggregate?.classTeacherComment ?: when (overallLevel) {
        CompetencyLevel.OUTSTANDING -> "A brilliant, disciplined learner who actively leads group integration activities and demonstrates critical thinking."
        CompetencyLevel.MODERATE -> "Has demonstrated commendable mastery in practical AoI tasks. Advised to revise summative theory and calculation questions."
        CompetencyLevel.BASIC -> "Requires intensive academic remediation and parental guidance, especially in science calculations and analysis."
        null -> "Pending term assessment completion."
      }

      val headRemark = secAggregate?.headteacherRemark ?: when (overallLevel) {
        CompetencyLevel.OUTSTANDING -> "Exemplary performance. Ready for academic promotion. Keep the candle burning!"
        CompetencyLevel.MODERATE -> "Good progress. With extra commitment, can easily achieve Level 3 Outstanding next term."
        CompetencyLevel.BASIC -> "Must attend holiday remedial coaching to meet minimum curriculum benchmarks."
        null -> "Awaiting full results."
      }

      FullLearnerReport(
        student = student,
        term = term,
        year = year,
        secondaryResults = secondaryResults,
        primaryResults = emptyList(),
        aLevelResults = emptyList(),
        overallCompositePercent = overallComposite,
        overallCompetencyLevel = overallLevel,
        primaryOverallDivision = null,
        aLevelOverallResult = null,
        lowerSecondaryAggregate = secAggregate,
        classTeacherRemark = teacherRemark,
        headteacherRemark = headRemark
      )
    } else {
      // Primary with custom BOT/MOT/EOT weightings & custom grade boundaries
      val relevantSubjects = subjects.filter { it.schoolLevel == SchoolLevel.PRIMARY.name }
      val primaryResults = relevantSubjects.mapNotNull { subject ->
        val subjectExams = exams.filter {
          it.studentId == student.id && it.subjectId == subject.id && it.term == term.name && it.year == year
        }
        val eotExam = subjectExams.firstOrNull { it.examType == "EOT" }
        val botExam = subjectExams.firstOrNull { it.examType == "BOT" }
        val motExam = subjectExams.firstOrNull { it.examType == "MOT" }

        val weightedScore = config.computePrimaryWeightedScore(
          botScore = botExam?.marksObtained,
          motScore = motExam?.marksObtained,
          eotScore = eotExam?.marksObtained ?: subjectExams.firstOrNull()?.marksObtained
        ) ?: return@mapNotNull null

        val grade = config.primaryGradeForScore(weightedScore)

        UgandaCurriculumHelper.PrimarySubjectResult(
          subjectCode = subject.code,
          subjectName = subject.name,
          botScore = botExam?.marksObtained,
          motScore = motExam?.marksObtained,
          eotScore = eotExam?.marksObtained ?: weightedScore,
          finalPercentage = weightedScore,
          grade = grade,
          teacherComment = grade.remark
        )
      }

      val division = UgandaCurriculumHelper.calculatePrimaryDivision(
        primaryResults.map { it.grade.aggregatePoint }
      )
      val avgScore = if (primaryResults.isNotEmpty()) primaryResults.map { it.finalPercentage }.average().toFloat() else 0f

      FullLearnerReport(
        student = student,
        term = term,
        year = year,
        secondaryResults = emptyList(),
        primaryResults = primaryResults,
        aLevelResults = emptyList(),
        overallCompositePercent = avgScore,
        overallCompetencyLevel = null,
        primaryOverallDivision = division,
        aLevelOverallResult = null,
        classTeacherRemark = division.remark,
        headteacherRemark = "A determined learner. Recommended for promotion to the next stage upon settling outstanding dues."
      )
    }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

  private data class ClassFilterContext(
    val classFilter: String,
    val term: AcademicTerm,
    val year: Int
  )

  private val classFilterContext = combine(
    _selectedClassFilter,
    _selectedTerm,
    _selectedYear
  ) { filter, term, year ->
    ClassFilterContext(filter, term, year)
  }

  // Lower Secondary Class-level Aggregate Broadsheet
  val lowerSecondaryClassReport: StateFlow<UgandaCurriculumHelper.LowerSecondaryClassAggregateReport?> = combine(
    allStudents,
    allSubjects,
    assessmentBundle,
    classFilterContext
  ) { students, subjects, assessments, ctx ->
    val (aois, exams, config) = assessments
    UgandaCurriculumHelper.calculateLowerSecondaryClassReport(
      classLevel = ctx.classFilter,
      stream = "All",
      term = ctx.term,
      year = ctx.year,
      students = students,
      subjects = subjects,
      aoiRecords = aois,
      examRecords = exams,
      config = config
    )
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

  fun saveGradingConfig(
    config: CurriculumGradingConfig,
    onResult: ((Boolean, String) -> Unit)? = null
  ) {
    viewModelScope.launch {
      val validation = config.validate()
      if (!validation.isValid) {
        val msg = validation.errors.firstOrNull() ?: "Invalid grading configuration."
        _toastMessage.tryEmit(msg)
        onResult?.invoke(false, msg)
        return@launch
      }

      val updated = config.copy(
        id = 1,
        updatedBy = _currentUser.value?.displayName ?: "Teacher",
        updatedAtMillis = System.currentTimeMillis()
      )
      repository.saveGradingConfig(updated)
      activeSyncTarget()?.let { (uid, service) ->
        service.syncGradingConfig(uid, updated)
      }
      _activeSchool.value = _activeSchool.value.copy(
        lowerSecondaryAoIWeight = updated.secondaryAoiWeightPercent.toDouble(),
        lowerSecondaryExamWeight = updated.secondaryExamWeightPercent.toDouble(),
        lowerSecondaryProjectWeight = updated.secondaryProjectWeightPercent.toDouble(),
        primaryContinuousWeight = (updated.primaryBotWeightPercent + updated.primaryMotWeightPercent).toDouble(),
        primaryExamWeight = updated.primaryEotWeightPercent.toDouble(),
        defaultPassMark = updated.secondaryPassThresholdPercent.toDouble()
      )
      val msg = "Saved custom grading scales & curriculum weightings (${updated.secondaryWeightSummary})."
      _toastMessage.tryEmit(msg)
      onResult?.invoke(true, msg)
    }
  }

  fun resetGradingConfigToDefault(onResult: ((Boolean, String) -> Unit)? = null) {
    saveGradingConfig(
      com.example.data.model.CurriculumConfigPresets.MOES_STANDARD.copy(
        updatedBy = _currentUser.value?.displayName ?: "MoES Default"
      ),
      onResult = onResult
    )
  }

  // Actions
  fun navigateTo(screen: AppScreen) {
    _currentScreen.value = screen
  }

  fun setSchoolLevel(level: SchoolLevel) {
    _schoolLevel.value = level
    _selectedClassFilter.value = "All"
    val firstMatch = allStudents.value.firstOrNull { it.schoolLevel == level.name }
    if (firstMatch != null) {
      _selectedStudentId.value = firstMatch.id
    }
  }

  fun setSelectedTerm(term: AcademicTerm) {
    _selectedTerm.value = term
  }

  fun setSelectedClassFilter(filter: String) {
    _selectedClassFilter.value = filter
  }

  fun setSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun selectStudent(id: Long?) {
    _selectedStudentId.value = id
  }

  // ==========================================
  // AUTHENTICATION & PASSWORD RECOVERY
  // ==========================================

  fun login(
    identifier: String,
    pass: String,
    onResult: (Boolean, String?) -> Unit
  ) {
    viewModelScope.launch {
      val user = repository.authenticate(identifier, pass)
      if (user != null) {
        _currentUser.value = user
        when (user.role) {
          UserRole.ADMIN.name -> _currentScreen.value = AppScreen.ADMIN_DASHBOARD
          UserRole.TEACHER.name -> _currentScreen.value = AppScreen.DASHBOARD
          UserRole.LEARNER.name -> {
            _selectedStudentId.value = user.linkedId ?: 1L
            _currentScreen.value = AppScreen.LEARNER_DASHBOARD
          }
          else -> _currentScreen.value = AppScreen.DASHBOARD
        }
        onResult(true, null)
      } else {
        onResult(false, "Invalid credentials. Use demo accounts or verify password.")
      }
    }
  }

  fun quickLoginAs(role: UserRole) {
    viewModelScope.launch {
      val user = allUsers.value.firstOrNull { it.role == role.name }
        ?: SeedData.getInitialUserAccounts().firstOrNull { it.role == role.name }
      _currentUser.value = user
      when (role) {
        UserRole.ADMIN -> _currentScreen.value = AppScreen.ADMIN_DASHBOARD
        UserRole.TEACHER -> _currentScreen.value = AppScreen.DASHBOARD
        UserRole.LEARNER -> {
          _selectedStudentId.value = user?.linkedId ?: 1L
          _currentScreen.value = AppScreen.LEARNER_DASHBOARD
        }
      }
    }
  }

  fun logout() {
    _currentUser.value = null
    _currentScreen.value = AppScreen.LOGIN
  }

  fun initiatePasswordRecovery(
    identifier: String,
    onResult: (Boolean, String?) -> Unit
  ) {
    viewModelScope.launch {
      val user = repository.findUserByIdentifier(identifier)
      if (user != null) {
        _recoveryTargetUser.value = user
        onResult(true, null)
      } else {
        onResult(false, "No account found matching '$identifier'. Check username or email.")
      }
    }
  }

  fun completePasswordRecovery(
    answer: String,
    newPassword: String,
    onResult: (Boolean, String) -> Unit
  ) {
    viewModelScope.launch {
      val target = _recoveryTargetUser.value
      if (target == null) {
        onResult(false, "Recovery session expired. Please retry.")
        return@launch
      }
      if (answer.trim().equals(target.securityAnswer.trim(), ignoreCase = true)) {
        repository.resetPassword(target.id, newPassword)
        _recoveryTargetUser.value = null
        onResult(true, "Password reset successfully! You can now log in.")
      } else {
        onResult(false, "Security answer does not match our school records.")
      }
    }
  }

  // ==========================================
  // TEACHER MANAGEMENT ACTIONS
  // ==========================================

  fun saveTeacher(
    id: Long = 0,
    staffId: String,
    fullName: String,
    email: String,
    phone: String,
    department: String,
    assignedSubjects: String,
    assignedClasses: String,
    qualifications: String
  ) {
    viewModelScope.launch {
      val teacher = Teacher(
        id = id,
        staffId = staffId.ifBlank { "STF-UG-${(1000..9999).random()}" },
        fullName = fullName,
        email = email,
        phone = phone,
        department = department,
        assignedSubjects = assignedSubjects,
        assignedClasses = assignedClasses,
        qualifications = qualifications.ifBlank { "B.Ed (Hons)" },
        isActive = true
      )
      repository.saveTeacher(teacher)
    }
  }

  fun deleteTeacher(teacher: Teacher) {
    viewModelScope.launch {
      repository.deleteTeacher(teacher)
    }
  }

  // ==========================================
  // SCORE PUBLISHING & LOCKING COMMANDS
  // ==========================================

  fun publishScores(
    term: AcademicTerm,
    year: Int,
    schoolLevel: SchoolLevel,
    adminName: String,
    remarks: String = "Official scores published and locked by school administration",
    onComplete: ((Boolean, String) -> Unit)? = null
  ) {
    viewModelScope.launch {
      if (_currentUser.value?.role != UserRole.ADMIN.name) {
        val msg = "Access Denied: Only School Administrators can publish and lock scores."
        _toastMessage.tryEmit(msg)
        onComplete?.invoke(false, msg)
        return@launch
      }

      repository.setPublishStatus(
        term = term.name,
        year = year,
        schoolLevel = schoolLevel.name,
        isPublished = true,
        publishedBy = adminName.ifBlank { _currentUser.value?.displayName ?: "School Administrator" },
        reason = remarks
      )
      val msg = "Scores for ${term.label} ($year) officially published! Teachers can no longer edit marks."
      _toastMessage.tryEmit(msg)
      onComplete?.invoke(true, msg)
    }
  }

  fun unpublishScores(
    term: AcademicTerm,
    year: Int,
    schoolLevel: SchoolLevel,
    onComplete: ((Boolean, String) -> Unit)? = null
  ) {
    viewModelScope.launch {
      if (_currentUser.value?.role != UserRole.ADMIN.name) {
        val msg = "Access Denied: Only School Administrators can unlock scores."
        _toastMessage.tryEmit(msg)
        onComplete?.invoke(false, msg)
        return@launch
      }

      repository.setPublishStatus(
        term = term.name,
        year = year,
        schoolLevel = schoolLevel.name,
        isPublished = false,
        publishedBy = _currentUser.value?.displayName ?: "School Administrator",
        reason = "Results reopened for teacher amendments by administration"
      )
      val msg = "Results for ${term.label} ($year) reopened. Teachers may now amend scores."
      _toastMessage.tryEmit(msg)
      onComplete?.invoke(true, msg)
    }
  }

  fun isTermPublished(term: String, year: Int, level: String): Boolean {
    return allPublishStatuses.value.any {
      it.isPublished && it.term == term && it.year == year && (it.schoolLevel == "ALL" || it.schoolLevel == level)
    }
  }

  // ==========================================
  // ASSESSMENT & STUDENT ACTIONS
  // ==========================================

  fun saveAoIRecord(
    studentId: Long,
    subjectId: Long,
    topicTitle: String,
    genericSkill: String,
    scoreOutOf3: Float,
    teacherRemarks: String,
    onResult: ((Boolean, String) -> Unit)? = null
  ) {
    viewModelScope.launch {
      val isPublished = isTermPublished(_selectedTerm.value.name, _selectedYear.value, _schoolLevel.value.name)
      val isTeacher = _currentUser.value?.role == UserRole.TEACHER.name
      if (isPublished && isTeacher) {
        val msg = "Editing blocked: Results for ${_selectedTerm.value.label} are published and locked by Administration."
        _toastMessage.tryEmit(msg)
        onResult?.invoke(false, msg)
        return@launch
      }

      val record = AoIRecord(
        studentId = studentId,
        subjectId = subjectId,
        term = _selectedTerm.value.name,
        year = _selectedYear.value,
        topicTitle = topicTitle,
        genericSkill = genericSkill,
        scoreOutOf3 = scoreOutOf3,
        teacherRemarks = teacherRemarks
      )
      val savedId = repository.saveAoIRecord(record)
      activeSyncTarget()?.let { (uid, service) ->
        val stu = allStudents.value.firstOrNull { it.id == studentId }
        val sub = allSubjects.value.firstOrNull { it.id == subjectId }
        if (stu != null && sub != null) {
          service.syncSingleAoIRecord(
            userId = uid,
            record = record.copy(id = savedId),
            studentLin = stu.lin,
            subjectCode = sub.code,
            subjectSchoolLevel = sub.schoolLevel
          )
        }
      }

      val cfg = gradingConfig.value
      val aoiLevel = cfg.competencyLevelForOutOf3(scoreOutOf3)
      val aoiWeight = cfg.secondaryAoiWeightPercent.toDouble()
      val aoiAssessmentEntity = AssessmentRecordEntity(
        learnerId = studentId,
        subjectId = subjectId,
        academicYear = _selectedYear.value,
        term = _selectedTerm.value.name,
        assessmentType = "FORMATIVE_AOI",
        topicTitle = topicTitle,
        rawScore = scoreOutOf3.toDouble(),
        maxScore = 3.0,
        percentageScore = (scoreOutOf3.toDouble() / 3.0) * 100.0,
        competencyScore = scoreOutOf3.toDouble(),
        descriptor = cfg.competencyDisplayLabel(aoiLevel),
        genericSkill = genericSkill,
        weightingPercent = aoiWeight,
        weightedContribution = ((scoreOutOf3.toDouble() / 3.0) * 100.0) * (aoiWeight / 100.0),
        teacherRemarks = teacherRemarks,
        unebStatus = "VERIFIED"
      )
      academicProgressRepo.saveAssessmentRecord(aoiAssessmentEntity)
      onResult?.invoke(true, "AoI assessment recorded successfully.")
    }
  }

  fun saveExamRecord(
    studentId: Long,
    subjectId: Long,
    examType: String,
    marksObtained: Float,
    onResult: ((Boolean, String) -> Unit)? = null
  ) {
    viewModelScope.launch {
      val isPublished = isTermPublished(_selectedTerm.value.name, _selectedYear.value, _schoolLevel.value.name)
      val isTeacher = _currentUser.value?.role == UserRole.TEACHER.name
      if (isPublished && isTeacher) {
        val msg = "Editing blocked: Examination marks for ${_selectedTerm.value.label} are published and locked by Administration."
        _toastMessage.tryEmit(msg)
        onResult?.invoke(false, msg)
        return@launch
      }

      val record = ExamRecord(
        studentId = studentId,
        subjectId = subjectId,
        term = _selectedTerm.value.name,
        year = _selectedYear.value,
        examType = examType,
        marksObtained = marksObtained.coerceIn(0f, 100f)
      )
      val savedExamId = repository.saveExamRecord(record)
      activeSyncTarget()?.let { (uid, service) ->
        val stu = allStudents.value.firstOrNull { it.id == studentId }
        val sub = allSubjects.value.firstOrNull { it.id == subjectId }
        if (stu != null && sub != null) {
          service.syncSingleExamRecord(
            userId = uid,
            record = record.copy(id = savedExamId),
            studentLin = stu.lin,
            subjectCode = sub.code,
            subjectSchoolLevel = sub.schoolLevel
          )
        }
      }

      val cfg = gradingConfig.value
      val examWeight = when {
        _schoolLevel.value == SchoolLevel.PRIMARY && examType == "BOT" -> cfg.primaryBotWeightPercent.toDouble()
        _schoolLevel.value == SchoolLevel.PRIMARY && examType == "MOT" -> cfg.primaryMotWeightPercent.toDouble()
        _schoolLevel.value == SchoolLevel.PRIMARY -> cfg.primaryEotWeightPercent.toDouble()
        else -> cfg.secondaryExamWeightPercent.toDouble()
      }
      val examAssessmentEntity = AssessmentRecordEntity(
        learnerId = studentId,
        subjectId = subjectId,
        academicYear = _selectedYear.value,
        term = _selectedTerm.value.name,
        assessmentType = "SUMMATIVE_EOT",
        topicTitle = "$examType Examination",
        rawScore = marksObtained.toDouble(),
        maxScore = 100.0,
        percentageScore = marksObtained.toDouble(),
        competencyScore = null,
        descriptor = if (_schoolLevel.value == SchoolLevel.PRIMARY) {
          val g = cfg.primaryGradeForScore(marksObtained)
          "${g.gradeLabel} (${g.remark})"
        } else {
          when {
            marksObtained >= 75f -> "Grade A (Distinction)"
            marksObtained >= 60f -> "Grade B (Credit)"
            marksObtained >= cfg.secondaryPassThresholdPercent -> "Grade C (Pass)"
            else -> "Grade D (Remedial)"
          }
        },
        genericSkill = "Curriculum Examination Mastery",
        weightingPercent = examWeight,
        weightedContribution = marksObtained.toDouble() * (examWeight / 100.0),
        teacherRemarks = "Recorded in local academic assessment store.",
        unebStatus = "VERIFIED"
      )
      academicProgressRepo.saveAssessmentRecord(examAssessmentEntity)
      onResult?.invoke(true, "Exam mark recorded successfully.")
    }
  }

  fun saveAssessment(
    studentId: Long,
    subjectId: Long,
    curriculumLevel: String,
    term: AcademicTerm = _selectedTerm.value,
    year: Int = _selectedYear.value,
    aoiScore: Float?,
    aoiMaxScore: Float = 3.0f,
    endOfTermExamScore: Float?,
    examMaxScore: Float = 100f,
    topicTitle: String = "",
    genericSkill: String = "",
    teacherRemarks: String = "",
    onResult: ((Boolean, String) -> Unit)? = null
  ) {
    viewModelScope.launch {
      val assessment = Assessment(
        studentId = studentId,
        subjectId = subjectId,
        curriculumLevel = curriculumLevel,
        term = term.name,
        year = year,
        aoiScore = aoiScore,
        aoiMaxScore = aoiMaxScore,
        endOfTermExamScore = endOfTermExamScore,
        examMaxScore = examMaxScore,
        topicTitle = topicTitle,
        genericSkill = genericSkill,
        teacherRemarks = teacherRemarks
      )
      repository.saveAssessment(assessment)
      val msg = "Assessment (AoI + Exam) saved for ${term.displayName}."
      _toastMessage.tryEmit(msg)
      onResult?.invoke(true, msg)
    }
  }

  fun registerStudent(
    lin: String,
    fullName: String,
    gender: String,
    classLevel: String,
    stream: String,
    guardianName: String,
    guardianContact: String,
    combinationCode: String = "",
    principalSubjects: String = "",
    subsidiarySubjects: String = "General Paper, Subsidiary ICT",
    photoUri: String? = null,
    targetSchoolLevel: SchoolLevel = _schoolLevel.value,
    onResult: ((Boolean, String) -> Unit)? = null
  ) {
    viewModelScope.launch {
      val cleanName = fullName.trim()
      if (cleanName.isBlank()) {
        val msg = "Learner name is required."
        _toastMessage.tryEmit(msg)
        onResult?.invoke(false, msg)
        return@launch
      }

      val cleanLin = lin.trim().ifBlank { "UG-2026-${(1000..9999).random()}" }
      if (repository.isStudentLinTaken(cleanLin)) {
        val msg = "A learner with unique ID (LIN) $cleanLin is already registered."
        _toastMessage.tryEmit(msg)
        onResult?.invoke(false, msg)
        return@launch
      }

      val cleanClass = classLevel.trim().ifBlank { targetSchoolLevel.classLevels.first() }
      val student = Student(
        lin = cleanLin,
        fullName = cleanName,
        gender = gender,
        classLevel = cleanClass,
        stream = stream.trim().ifBlank { "North" },
        schoolLevel = targetSchoolLevel.name,
        guardianName = guardianName.trim(),
        guardianContact = guardianContact.trim(),
        combinationCode = combinationCode,
        principalSubjects = principalSubjects,
        subsidiarySubjects = subsidiarySubjects,
        photoUri = photoUri
      )
      val newId = repository.insertStudent(student)
      if (_schoolLevel.value != targetSchoolLevel) {
        _schoolLevel.value = targetSchoolLevel
      }
      _selectedStudentId.value = newId
      activeSyncTarget()?.let { (uid, service) ->
        service.syncSingleStudent(uid, student.copy(id = newId))
      }

      val nameParts = cleanName.split(" ")
      val firstName = nameParts.getOrNull(0) ?: cleanName
      val lastName = nameParts.getOrNull(1) ?: ""
      val otherNames = if (nameParts.size > 2) nameParts.drop(2).joinToString(" ") else ""

      val learnerEntity = LearnerEntity(
        id = newId,
        lin = student.lin,
        firstName = firstName,
        lastName = lastName,
        otherNames = otherNames,
        fullName = cleanName,
        gender = gender,
        educationLevel = when (targetSchoolLevel) {
          SchoolLevel.PRIMARY -> "PRIMARY"
          SchoolLevel.SECONDARY -> "LOWER_SECONDARY"
          SchoolLevel.UPPER_SECONDARY -> "UPPER_SECONDARY"
        },
        classLevel = cleanClass,
        stream = student.stream,
        guardianName = student.guardianName,
        guardianPhone = student.guardianContact,
        combinationCode = combinationCode,
        principalSubjects = principalSubjects,
        subsidiarySubjects = subsidiarySubjects,
        photoUri = photoUri,
        enrollmentStatus = "ACTIVE"
      )
      academicProgressRepo.saveLearner(learnerEntity)
      val msg = "$cleanName (${student.levelLabel} • $cleanClass) saved to Room database."
      _toastMessage.tryEmit(msg)
      onResult?.invoke(true, msg)
    }
  }

  fun updateStudentPhoto(studentId: Long, photoUri: String?) {
    viewModelScope.launch {
      repository.updateStudentPhoto(studentId, photoUri)
      academicProgressRepo.updateLearnerPhoto(studentId, photoUri)
      activeSyncTarget()?.let { (uid, service) ->
        val updated = allStudents.value.firstOrNull { it.id == studentId }?.copy(photoUri = photoUri)
        if (updated != null) {
          service.syncSingleStudent(uid, updated)
        }
      }
    }
  }

  fun deleteStudent(student: Student) {
    viewModelScope.launch {
      repository.deleteStudent(student)
      activeSyncTarget()?.let { (uid, service) ->
        service.deleteStudentFromCloud(uid, student)
      }
      if (_selectedStudentId.value == student.id) {
        _selectedStudentId.value = allStudents.value.firstOrNull { it.id != student.id }?.id
      }
    }
  }

  fun deleteAoIRecord(record: AoIRecord, onResult: ((Boolean, String) -> Unit)? = null) {
    viewModelScope.launch {
      val isPublished = isTermPublished(record.term, record.year, _schoolLevel.value.name)
      val isTeacher = _currentUser.value?.role == UserRole.TEACHER.name
      if (isPublished && isTeacher) {
        val msg = "Cannot delete: Results for ${record.term} are published and locked by Administration."
        _toastMessage.tryEmit(msg)
        onResult?.invoke(false, msg)
        return@launch
      }
      repository.deleteAoIRecord(record)
      onResult?.invoke(true, "AoI assessment deleted.")
    }
  }

  fun deleteExamRecord(record: ExamRecord, onResult: ((Boolean, String) -> Unit)? = null) {
    viewModelScope.launch {
      val isPublished = isTermPublished(record.term, record.year, _schoolLevel.value.name)
      val isTeacher = _currentUser.value?.role == UserRole.TEACHER.name
      if (isPublished && isTeacher) {
        val msg = "Cannot delete: Examination scores for ${record.term} are published and locked by Administration."
        _toastMessage.tryEmit(msg)
        onResult?.invoke(false, msg)
        return@launch
      }
      repository.deleteExamRecord(record)
      onResult?.invoke(true, "Exam record deleted.")
    }
  }
}
