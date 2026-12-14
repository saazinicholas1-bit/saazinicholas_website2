package com.example.data.model

import com.example.ui.viewmodel.FullLearnerReport

/**
 * Represents cumulative progress snapshot for a single academic term.
 */
data class TermProgressPoint(
  val term: AcademicTerm,
  val year: Int,
  val hasData: Boolean,
  val averageScorePercent: Float,
  val gradeLabel: String,
  val assessedSubjectsCount: Int,
  val totalAssessmentsCount: Int,
  val rankInClass: Int?,
  val classSize: Int
)

/**
 * Current-term average score & grade breakdown for an individual subject.
 */
data class CurrentTermSubjectAverage(
  val subject: Subject,
  val hasMarks: Boolean,
  val aoiCount: Int,
  val aoiAverageOutOf3: Float?,
  val examAveragePercent: Float?,
  val botScore: Float?,
  val motScore: Float?,
  val eotScore: Float?,
  val subjectAveragePercent: Float?,
  val gradeLabel: String,
  val competencyLevel: CompetencyLevel? = null,
  val aggregateOrPoints: Int? = null,
  val remark: String = "",
  val classSubjectMeanPercent: Float? = null,
  val isPrincipal: Boolean = false,
  val isSubsidiary: Boolean = false,
  val skillsDemonstrated: List<String> = emptyList()
)

/**
 * Full student profile summary aggregating cumulative multi-term progress and
 * current-term average grades across all subjects.
 */
data class StudentCumulativeProfileSummary(
  val student: Student,
  val currentTerm: AcademicTerm,
  val year: Int,
  val currentTermOverallAveragePercent: Float,
  val currentTermAverageGradeLabel: String,
  val currentTermCompetencyLevel: CompetencyLevel?,
  val currentTermPrimaryDivision: UgandaCurriculumHelper.PrimaryOverallDivision?,
  val currentTermALevelOverall: UgandaCurriculumHelper.ALevelOverallResult?,
  val currentTermRankInClass: Int?,
  val currentTermClassSize: Int,
  val currentTermSubjectsAssessedCount: Int,
  val currentTermTotalSubjectsCount: Int,
  val cumulativeAveragePercent: Float,
  val cumulativeBestTermScore: Float,
  val cumulativeBestTermLabel: String,
  val cumulativeImprovementDeltaPercent: Float?,
  val recordedTermsCount: Int,
  val totalAoiTasksCompleted: Int,
  val totalExamsCompleted: Int,
  val strongestSubject: CurrentTermSubjectAverage?,
  val focusSubject: CurrentTermSubjectAverage?,
  val currentTermSubjectAverages: List<CurrentTermSubjectAverage>,
  val termHistory: List<TermProgressPoint>,
  val acquiredSkills: List<String>,
  val gradingFormulaSummary: String
)

object StudentProfileSummaryCalculator {

  fun calculate(
    student: Student,
    currentTerm: AcademicTerm,
    year: Int,
    allStudents: List<Student>,
    allSubjects: List<Subject>,
    allAoIRecords: List<AoIRecord>,
    allExamRecords: List<ExamRecord>,
    config: CurriculumGradingConfig = CurriculumGradingConfig()
  ): StudentCumulativeProfileSummary {
    val enrolledSubjects = resolveEnrolledSubjects(student, allSubjects, allAoIRecords, allExamRecords, year)
    val classmates = allStudents.filter {
      it.schoolLevel == student.schoolLevel && it.classLevel == student.classLevel
    }.ifEmpty { listOf(student) }

    // 1. Multi-term cumulative progress across TERM_1, TERM_2, TERM_3
    val termSnapshots = AcademicTerm.entries.map { term ->
      computeTermProgressPoint(
        student = student,
        classmates = classmates,
        enrolledSubjects = enrolledSubjects,
        allSubjects = allSubjects,
        allAoIRecords = allAoIRecords,
        allExamRecords = allExamRecords,
        term = term,
        year = year,
        config = config
      )
    }

    // 2. Current-term per-subject averages across all enrolled subjects
    val currentTermSubjectAverages = computeCurrentTermSubjectAverages(
      student = student,
      classmates = classmates,
      enrolledSubjects = enrolledSubjects,
      allAoIRecords = allAoIRecords,
      allExamRecords = allExamRecords,
      term = currentTerm,
      year = year,
      config = config
    )

    val assessedCurrentSubjects = currentTermSubjectAverages.filter { it.hasMarks }
    val currentPoint = termSnapshots.first { it.term == currentTerm }

    // Determine overall current-term standing & grade label per Ugandan curriculum level
    val currentAvgPercent: Float
    val currentGradeLabel: String
    var currentCompLevel: CompetencyLevel? = null
    var currentPrimaryDiv: UgandaCurriculumHelper.PrimaryOverallDivision? = null
    var currentALevelOverall: UgandaCurriculumHelper.ALevelOverallResult? = null

    when (student.schoolLevel) {
      SchoolLevel.UPPER_SECONDARY.name -> {
        val principalResults = mutableListOf<UgandaCurriculumHelper.ALevelSubjectResult>()
        val subsidiaryResults = mutableListOf<UgandaCurriculumHelper.ALevelSubjectResult>()

        assessedCurrentSubjects.forEach { subAvg ->
          val mark = subAvg.subjectAveragePercent ?: return@forEach
          val isGP = subAvg.subject.name.contains("General Paper", ignoreCase = true)
          if (subAvg.isPrincipal) {
            val grade = UgandaCurriculumHelper.getALevelPrincipalGrade(mark)
            principalResults.add(
              UgandaCurriculumHelper.ALevelSubjectResult(
                subjectCode = subAvg.subject.code,
                subjectName = subAvg.subject.name,
                marksObtained = mark,
                grade = grade,
                isPrincipal = true,
                isGeneralPaper = false,
                teacherComment = grade.remark
              )
            )
          } else {
            val grade = UgandaCurriculumHelper.getALevelSubsidiaryGrade(mark, isGP)
            subsidiaryResults.add(
              UgandaCurriculumHelper.ALevelSubjectResult(
                subjectCode = subAvg.subject.code,
                subjectName = subAvg.subject.name,
                marksObtained = mark,
                grade = grade,
                isPrincipal = false,
                isGeneralPaper = isGP,
                teacherComment = grade.remark
              )
            )
          }
        }

        currentALevelOverall = if (assessedCurrentSubjects.isNotEmpty()) {
          UgandaCurriculumHelper.calculateALevelOverall(principalResults, subsidiaryResults)
        } else null

        currentAvgPercent = if (assessedCurrentSubjects.isNotEmpty()) {
          assessedCurrentSubjects.mapNotNull { it.subjectAveragePercent }.average().toFloat()
        } else 0f

        currentGradeLabel = if (currentALevelOverall != null) {
          val eligibilityTag = if (currentALevelOverall.universityEligible) "University Eligible" else "Diploma Tier"
          "${currentALevelOverall.totalPoints}/20 UACE Pts • $eligibilityTag"
        } else {
          "No Term Marks"
        }
      }

      SchoolLevel.SECONDARY.name -> {
        currentAvgPercent = if (assessedCurrentSubjects.isNotEmpty()) {
          assessedCurrentSubjects.mapNotNull { it.subjectAveragePercent }.average().toFloat()
        } else 0f

        val outOf3 = (currentAvgPercent / 100f) * 3f
        currentCompLevel = if (assessedCurrentSubjects.isNotEmpty()) {
          config.competencyLevelForOutOf3(outOf3)
        } else null

        currentGradeLabel = if (currentCompLevel != null) {
          "${config.competencyDisplayLabel(currentCompLevel)} (${UgandaCurriculumHelper.formatScore(outOf3)}/3.0)"
        } else {
          "No Term Marks"
        }
      }

      else -> {
        // Primary (PLE D1-F9 + Aggregate + Division)
        currentAvgPercent = if (assessedCurrentSubjects.isNotEmpty()) {
          assessedCurrentSubjects.mapNotNull { it.subjectAveragePercent }.average().toFloat()
        } else 0f

        val aggList = assessedCurrentSubjects.mapNotNull { it.aggregateOrPoints }
        currentPrimaryDiv = if (aggList.isNotEmpty()) {
          UgandaCurriculumHelper.calculatePrimaryDivision(aggList)
        } else null

        currentGradeLabel = if (currentPrimaryDiv != null) {
          "${currentPrimaryDiv.division} (Agg ${currentPrimaryDiv.totalAggregate})"
        } else {
          "No Term Marks"
        }
      }
    }

    // 3. Cumulative analytics across recorded terms
    val recordedTerms = termSnapshots.filter { it.hasData }
    val cumulativeAvg = if (recordedTerms.isNotEmpty()) {
      recordedTerms.map { it.averageScorePercent }.average().toFloat()
    } else 0f

    val bestTerm = recordedTerms.maxByOrNull { it.averageScorePercent }
    val cumulativeImprovementDelta = if (recordedTerms.size >= 2) {
      val latest = recordedTerms.last().averageScorePercent
      val previous = recordedTerms[recordedTerms.size - 2].averageScorePercent
      latest - previous
    } else null

    val studentYearAois = allAoIRecords.filter { it.studentId == student.id && it.year == year }
    val studentYearExams = allExamRecords.filter { it.studentId == student.id && it.year == year }

    val strongest = assessedCurrentSubjects.maxByOrNull { it.subjectAveragePercent ?: 0f }
    val focus = if (assessedCurrentSubjects.size >= 2) {
      assessedCurrentSubjects.minByOrNull { it.subjectAveragePercent ?: 0f }
    } else null

    val acquiredSkills = (
      currentTermSubjectAverages.flatMap { it.skillsDemonstrated } +
        studentYearAois.map { it.genericSkill }
      ).filter { it.isNotBlank() }.distinct()

    val formulaSummary = when (student.schoolLevel) {
      SchoolLevel.PRIMARY.name -> "Primary Weighting: ${config.primaryWeightSummary}"
      SchoolLevel.SECONDARY.name -> "NCDC Weighting: ${config.secondaryWeightSummary}"
      else -> "UNEB UACE 20-Point Scale (3 Principal + 2 Subsidiary)"
    }

    return StudentCumulativeProfileSummary(
      student = student,
      currentTerm = currentTerm,
      year = year,
      currentTermOverallAveragePercent = currentAvgPercent,
      currentTermAverageGradeLabel = currentGradeLabel,
      currentTermCompetencyLevel = currentCompLevel,
      currentTermPrimaryDivision = currentPrimaryDiv,
      currentTermALevelOverall = currentALevelOverall,
      currentTermRankInClass = currentPoint.rankInClass,
      currentTermClassSize = classmates.size,
      currentTermSubjectsAssessedCount = assessedCurrentSubjects.size,
      currentTermTotalSubjectsCount = enrolledSubjects.size,
      cumulativeAveragePercent = cumulativeAvg,
      cumulativeBestTermScore = bestTerm?.averageScorePercent ?: 0f,
      cumulativeBestTermLabel = bestTerm?.term?.displayName ?: "—",
      cumulativeImprovementDeltaPercent = cumulativeImprovementDelta,
      recordedTermsCount = recordedTerms.size,
      totalAoiTasksCompleted = studentYearAois.size,
      totalExamsCompleted = studentYearExams.size,
      strongestSubject = strongest,
      focusSubject = focus,
      currentTermSubjectAverages = currentTermSubjectAverages,
      termHistory = termSnapshots,
      acquiredSkills = acquiredSkills,
      gradingFormulaSummary = formulaSummary
    )
  }

  /**
   * Builds a FullLearnerReport compatible with UgandaReportCardPdfGenerator for direct PDF export.
   */
  fun buildFullLearnerReport(
    student: Student,
    term: AcademicTerm,
    year: Int,
    allSubjects: List<Subject>,
    allAoIRecords: List<AoIRecord>,
    allExamRecords: List<ExamRecord>,
    config: CurriculumGradingConfig = CurriculumGradingConfig()
  ): FullLearnerReport {
    val enrolled = resolveEnrolledSubjects(student, allSubjects, allAoIRecords, allExamRecords, year)
    return when (student.schoolLevel) {
      SchoolLevel.UPPER_SECONDARY.name -> {
        val principalResults = mutableListOf<UgandaCurriculumHelper.ALevelSubjectResult>()
        val subsidiaryResults = mutableListOf<UgandaCurriculumHelper.ALevelSubjectResult>()

        enrolled.forEach { subject ->
          val exam = allExamRecords.firstOrNull {
            it.studentId == student.id && it.subjectId == subject.id && it.term == term.name && it.year == year && it.examType == "EOT"
          } ?: allExamRecords.firstOrNull {
            it.studentId == student.id && it.subjectId == subject.id && it.term == term.name && it.year == year
          } ?: return@forEach

          val isGP = subject.name.contains("General Paper", ignoreCase = true)
          if (subject.isPrincipal || (!subject.isSubsidiary && !isGP)) {
            val grade = UgandaCurriculumHelper.getALevelPrincipalGrade(exam.marksObtained)
            principalResults.add(
              UgandaCurriculumHelper.ALevelSubjectResult(
                subjectCode = subject.code,
                subjectName = subject.name,
                marksObtained = exam.marksObtained,
                grade = grade,
                isPrincipal = true,
                isGeneralPaper = false,
                teacherComment = grade.remark
              )
            )
          } else {
            val grade = UgandaCurriculumHelper.getALevelSubsidiaryGrade(exam.marksObtained, isGP)
            subsidiaryResults.add(
              UgandaCurriculumHelper.ALevelSubjectResult(
                subjectCode = subject.code,
                subjectName = subject.name,
                marksObtained = exam.marksObtained,
                grade = grade,
                isPrincipal = false,
                isGeneralPaper = isGP,
                teacherComment = grade.remark
              )
            )
          }
        }
        val overallALevel = UgandaCurriculumHelper.calculateALevelOverall(principalResults, subsidiaryResults)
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
          classTeacherRemark = overallALevel.remark,
          headteacherRemark = overallALevel.standingSummary
        )
      }

      SchoolLevel.SECONDARY.name -> {
        val secondaryResults = enrolled.mapNotNull { subject ->
          val aois = allAoIRecords.filter {
            it.studentId == student.id && it.subjectId == subject.id && it.term == term.name && it.year == year
          }
          val exam = allExamRecords.firstOrNull {
            it.studentId == student.id && it.subjectId == subject.id && it.term == term.name && it.year == year && it.examType == "EOT"
          } ?: allExamRecords.firstOrNull {
            it.studentId == student.id && it.subjectId == subject.id && it.term == term.name && it.year == year
          }
          if (aois.isEmpty() && exam == null) return@mapNotNull null

          UgandaCurriculumHelper.calculateSecondarySubjectResult(
            subjectCode = subject.code,
            subjectName = subject.name,
            aoiScores = aois.map { it.scoreOutOf3 },
            examScore = exam?.marksObtained,
            skills = aois.map { it.genericSkill }.distinct(),
            remarks = aois.lastOrNull()?.teacherRemarks ?: "",
            config = config
          )
        }
        val aggregate = if (secondaryResults.isNotEmpty()) {
          UgandaCurriculumHelper.calculateLowerSecondaryLearnerAggregate(student, secondaryResults, config)
        } else null

        FullLearnerReport(
          student = student,
          term = term,
          year = year,
          secondaryResults = secondaryResults,
          primaryResults = emptyList(),
          aLevelResults = emptyList(),
          overallCompositePercent = aggregate?.overallCompositePercent ?: 0f,
          overallCompetencyLevel = aggregate?.overallCompetencyLevel,
          primaryOverallDivision = null,
          aLevelOverallResult = null,
          lowerSecondaryAggregate = aggregate,
          classTeacherRemark = aggregate?.classTeacherComment ?: "Pending term assessment completion.",
          headteacherRemark = aggregate?.headteacherRemark ?: "Awaiting full results."
        )
      }

      else -> {
        val primaryResults = enrolled.mapNotNull { subject ->
          val subjectExams = allExamRecords.filter {
            it.studentId == student.id && it.subjectId == subject.id && it.term == term.name && it.year == year
          }
          val eot = subjectExams.firstOrNull { it.examType == "EOT" }
          val bot = subjectExams.firstOrNull { it.examType == "BOT" }
          val mot = subjectExams.firstOrNull { it.examType == "MOT" }
          val weighted = config.computePrimaryWeightedScore(
            botScore = bot?.marksObtained,
            motScore = mot?.marksObtained,
            eotScore = eot?.marksObtained ?: subjectExams.firstOrNull()?.marksObtained
          ) ?: return@mapNotNull null

          val grade = config.primaryGradeForScore(weighted)
          UgandaCurriculumHelper.PrimarySubjectResult(
            subjectCode = subject.code,
            subjectName = subject.name,
            botScore = bot?.marksObtained,
            motScore = mot?.marksObtained,
            eotScore = eot?.marksObtained ?: weighted,
            finalPercentage = weighted,
            grade = grade,
            teacherComment = grade.remark
          )
        }
        val division = UgandaCurriculumHelper.calculatePrimaryDivision(primaryResults.map { it.grade.aggregatePoint })
        val avg = if (primaryResults.isNotEmpty()) primaryResults.map { it.finalPercentage }.average().toFloat() else 0f
        FullLearnerReport(
          student = student,
          term = term,
          year = year,
          secondaryResults = emptyList(),
          primaryResults = primaryResults,
          aLevelResults = emptyList(),
          overallCompositePercent = avg,
          overallCompetencyLevel = null,
          primaryOverallDivision = division,
          aLevelOverallResult = null,
          classTeacherRemark = division.remark,
          headteacherRemark = "Steady effort encouraged across all Primary learning areas."
        )
      }
    }
  }

  private fun resolveEnrolledSubjects(
    student: Student,
    allSubjects: List<Subject>,
    allAoIRecords: List<AoIRecord>,
    allExamRecords: List<ExamRecord>,
    year: Int
  ): List<Subject> {
    val levelSubjects = allSubjects.filter { it.schoolLevel == student.schoolLevel }
    if (student.schoolLevel != SchoolLevel.UPPER_SECONDARY.name) {
      return levelSubjects
    }

    val declaredNames = (
      student.principalSubjects.split(",") + student.subsidiarySubjects.split(",")
      ).map { it.trim() }.filter { it.isNotBlank() }

    val assessedSubjectIds = (
      allAoIRecords.filter { it.studentId == student.id && it.year == year }.map { it.subjectId } +
        allExamRecords.filter { it.studentId == student.id && it.year == year }.map { it.subjectId }
      ).toSet()

    if (declaredNames.isEmpty() && assessedSubjectIds.isEmpty()) {
      return levelSubjects
    }

    val matched = levelSubjects.filter { subject ->
      subject.id in assessedSubjectIds ||
        declaredNames.any { declared ->
          subject.name.equals(declared, ignoreCase = true) ||
            subject.name.contains(declared, ignoreCase = true) ||
            declared.contains(subject.name, ignoreCase = true)
        }
    }
    return matched.ifEmpty { levelSubjects }
  }

  private fun computeTermProgressPoint(
    student: Student,
    classmates: List<Student>,
    enrolledSubjects: List<Subject>,
    allSubjects: List<Subject>,
    allAoIRecords: List<AoIRecord>,
    allExamRecords: List<ExamRecord>,
    term: AcademicTerm,
    year: Int,
    config: CurriculumGradingConfig
  ): TermProgressPoint {
    val levelSubjects = allSubjects.filter { it.schoolLevel == student.schoolLevel }

    val studentSubjectScores = enrolledSubjects.mapNotNull { subject ->
      computeStudentSubjectScorePercent(
        student = student,
        subject = subject,
        term = term,
        year = year,
        allAoIRecords = allAoIRecords,
        allExamRecords = allExamRecords,
        config = config
      )
    }

    val aoisCount = allAoIRecords.count {
      it.studentId == student.id && it.term == term.name && it.year == year
    }
    val examsCount = allExamRecords.count {
      it.studentId == student.id && it.term == term.name && it.year == year
    }
    val hasData = studentSubjectScores.isNotEmpty()
    val avgPercent = if (hasData) studentSubjectScores.map { it.first }.average().toFloat() else 0f

    // Rank across classmates in the same term
    val classmateAverages = classmates.mapNotNull { peer ->
      val peerSubjects = if (peer.id == student.id) enrolledSubjects else levelSubjects
      val scores = peerSubjects.mapNotNull { sub ->
        computeStudentSubjectScorePercent(peer, sub, term, year, allAoIRecords, allExamRecords, config)?.first
      }
      if (scores.isEmpty()) null else peer.id to scores.average().toFloat()
    }.sortedByDescending { it.second }

    val rankIndex = classmateAverages.indexOfFirst { it.first == student.id }
    val rank = if (hasData && rankIndex >= 0) rankIndex + 1 else null

    val gradeLabel = if (!hasData) {
      "No Marks"
    } else when (student.schoolLevel) {
      SchoolLevel.PRIMARY.name -> {
        val aggs = studentSubjectScores.map { config.primaryGradeForScore(it.first).aggregatePoint }
        val div = UgandaCurriculumHelper.calculatePrimaryDivision(aggs)
        "${div.division} (Agg ${div.totalAggregate})"
      }
      SchoolLevel.SECONDARY.name -> {
        val outOf3 = (avgPercent / 100f) * 3f
        val comp = config.competencyLevelForOutOf3(outOf3)
        "${comp.levelNumber} (${UgandaCurriculumHelper.formatScore(outOf3)}/3)"
      }
      else -> {
        val report = buildFullLearnerReport(student, term, year, allSubjects, allAoIRecords, allExamRecords, config)
        val pts = report.aLevelOverallResult?.totalPoints ?: 0
        "$pts / 20 Pts"
      }
    }

    return TermProgressPoint(
      term = term,
      year = year,
      hasData = hasData,
      averageScorePercent = avgPercent,
      gradeLabel = gradeLabel,
      assessedSubjectsCount = studentSubjectScores.size,
      totalAssessmentsCount = aoisCount + examsCount,
      rankInClass = rank,
      classSize = classmates.size
    )
  }

  private fun computeCurrentTermSubjectAverages(
    student: Student,
    classmates: List<Student>,
    enrolledSubjects: List<Subject>,
    allAoIRecords: List<AoIRecord>,
    allExamRecords: List<ExamRecord>,
    term: AcademicTerm,
    year: Int,
    config: CurriculumGradingConfig
  ): List<CurrentTermSubjectAverage> {
    return enrolledSubjects.map { subject ->
      val studentAois = allAoIRecords.filter {
        it.studentId == student.id && it.subjectId == subject.id && it.term == term.name && it.year == year
      }
      val studentExams = allExamRecords.filter {
        it.studentId == student.id && it.subjectId == subject.id && it.term == term.name && it.year == year
      }

      // Benchmark mean across classmates for this subject in current term
      val peerScores = classmates.mapNotNull { peer ->
        computeStudentSubjectScorePercent(peer, subject, term, year, allAoIRecords, allExamRecords, config)?.first
      }
      val classMean = if (peerScores.isNotEmpty()) peerScores.average().toFloat() else null

      val hasMarks = studentAois.isNotEmpty() || studentExams.isNotEmpty()
      val aoiAvg3 = if (studentAois.isNotEmpty()) studentAois.map { it.scoreOutOf3 }.average().toFloat() else null
      val bot = studentExams.firstOrNull { it.examType == "BOT" }?.marksObtained
      val mot = studentExams.firstOrNull { it.examType == "MOT" }?.marksObtained
      val eot = studentExams.firstOrNull { it.examType == "EOT" }?.marksObtained
      val examAvg = if (studentExams.isNotEmpty()) studentExams.map { it.marksObtained }.average().toFloat() else null

      val skills = studentAois.map { it.genericSkill }.filter { it.isNotBlank() }.distinct()

      when (student.schoolLevel) {
        SchoolLevel.UPPER_SECONDARY.name -> {
          val score = eot ?: examAvg
          val isGP = subject.name.contains("General Paper", ignoreCase = true)
          val isPrincipal = subject.isPrincipal || (!subject.isSubsidiary && !isGP)
          if (!hasMarks || score == null) {
            CurrentTermSubjectAverage(
              subject = subject,
              hasMarks = false,
              aoiCount = 0,
              aoiAverageOutOf3 = null,
              examAveragePercent = null,
              botScore = null,
              motScore = null,
              eotScore = null,
              subjectAveragePercent = null,
              gradeLabel = "—",
              remark = "No marks recorded for ${term.displayName}",
              classSubjectMeanPercent = classMean,
              isPrincipal = isPrincipal,
              isSubsidiary = !isPrincipal
            )
          } else {
            val grade = if (isPrincipal) {
              UgandaCurriculumHelper.getALevelPrincipalGrade(score)
            } else {
              UgandaCurriculumHelper.getALevelSubsidiaryGrade(score, isGP)
            }
            val label = if (isPrincipal) "${grade.gradeLabel} (${grade.points} pts)" else grade.gradeLabel
            CurrentTermSubjectAverage(
              subject = subject,
              hasMarks = true,
              aoiCount = 0,
              aoiAverageOutOf3 = null,
              examAveragePercent = examAvg,
              botScore = bot,
              motScore = mot,
              eotScore = eot,
              subjectAveragePercent = score,
              gradeLabel = label,
              aggregateOrPoints = grade.points,
              remark = grade.remark,
              classSubjectMeanPercent = classMean,
              isPrincipal = isPrincipal,
              isSubsidiary = !isPrincipal
            )
          }
        }

        SchoolLevel.SECONDARY.name -> {
          if (!hasMarks) {
            CurrentTermSubjectAverage(
              subject = subject,
              hasMarks = false,
              aoiCount = 0,
              aoiAverageOutOf3 = null,
              examAveragePercent = null,
              botScore = null,
              motScore = null,
              eotScore = null,
              subjectAveragePercent = null,
              gradeLabel = "—",
              remark = "No AoI or Exam marks recorded for ${term.displayName}",
              classSubjectMeanPercent = classMean
            )
          } else {
            val examScoreToUse = eot ?: examAvg
            val result = UgandaCurriculumHelper.calculateSecondarySubjectResult(
              subjectCode = subject.code,
              subjectName = subject.name,
              aoiScores = studentAois.map { it.scoreOutOf3 },
              examScore = examScoreToUse,
              skills = skills,
              remarks = studentAois.lastOrNull()?.teacherRemarks ?: "",
              config = config
            )
            CurrentTermSubjectAverage(
              subject = subject,
              hasMarks = true,
              aoiCount = studentAois.size,
              aoiAverageOutOf3 = if (studentAois.isNotEmpty()) result.aoiAverageOutOf3 else null,
              examAveragePercent = if (studentExams.isNotEmpty()) result.examScorePercent else null,
              botScore = bot,
              motScore = mot,
              eotScore = eot,
              subjectAveragePercent = result.compositePercentage,
              gradeLabel = result.competencyLevel.levelNumber,
              competencyLevel = result.competencyLevel,
              remark = result.teacherComment,
              classSubjectMeanPercent = classMean,
              skillsDemonstrated = skills
            )
          }
        }

        else -> {
          // Primary
          val weightedScore = config.computePrimaryWeightedScore(
            botScore = bot,
            motScore = mot,
            eotScore = eot ?: examAvg
          )
          if (!hasMarks || weightedScore == null) {
            CurrentTermSubjectAverage(
              subject = subject,
              hasMarks = false,
              aoiCount = studentAois.size,
              aoiAverageOutOf3 = aoiAvg3,
              examAveragePercent = examAvg,
              botScore = bot,
              motScore = mot,
              eotScore = eot,
              subjectAveragePercent = null,
              gradeLabel = "—",
              remark = "No assessment marks recorded for ${term.displayName}",
              classSubjectMeanPercent = classMean
            )
          } else {
            val grade = config.primaryGradeForScore(weightedScore)
            CurrentTermSubjectAverage(
              subject = subject,
              hasMarks = true,
              aoiCount = studentAois.size,
              aoiAverageOutOf3 = aoiAvg3,
              examAveragePercent = examAvg,
              botScore = bot,
              motScore = mot,
              eotScore = eot,
              subjectAveragePercent = weightedScore,
              gradeLabel = grade.gradeLabel,
              aggregateOrPoints = grade.aggregatePoint,
              remark = grade.remark,
              classSubjectMeanPercent = classMean
            )
          }
        }
      }
    }.sortedWith(compareByDescending<CurrentTermSubjectAverage> { it.hasMarks }.thenByDescending { it.subjectAveragePercent ?: -1f })
  }

  private fun computeStudentSubjectScorePercent(
    student: Student,
    subject: Subject,
    term: AcademicTerm,
    year: Int,
    allAoIRecords: List<AoIRecord>,
    allExamRecords: List<ExamRecord>,
    config: CurriculumGradingConfig
  ): Pair<Float, Boolean>? {
    val aois = allAoIRecords.filter {
      it.studentId == student.id && it.subjectId == subject.id && it.term == term.name && it.year == year
    }
    val exams = allExamRecords.filter {
      it.studentId == student.id && it.subjectId == subject.id && it.term == term.name && it.year == year
    }
    if (aois.isEmpty() && exams.isEmpty()) return null

    return when (student.schoolLevel) {
      SchoolLevel.PRIMARY.name -> {
        val bot = exams.firstOrNull { it.examType == "BOT" }?.marksObtained
        val mot = exams.firstOrNull { it.examType == "MOT" }?.marksObtained
        val eot = exams.firstOrNull { it.examType == "EOT" }?.marksObtained ?: exams.firstOrNull()?.marksObtained
        val weighted = config.computePrimaryWeightedScore(bot, mot, eot) ?: return null
        weighted to true
      }
      SchoolLevel.SECONDARY.name -> {
        val exam = exams.firstOrNull { it.examType == "EOT" }?.marksObtained ?: exams.firstOrNull()?.marksObtained
        val res = UgandaCurriculumHelper.calculateSecondarySubjectResult(
          subjectCode = subject.code,
          subjectName = subject.name,
          aoiScores = aois.map { it.scoreOutOf3 },
          examScore = exam,
          config = config
        )
        res.compositePercentage to true
      }
      else -> {
        val exam = exams.firstOrNull { it.examType == "EOT" }?.marksObtained ?: exams.firstOrNull()?.marksObtained ?: return null
        exam to true
      }
    }
  }
}
