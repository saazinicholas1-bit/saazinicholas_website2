package com.example.data.model

import kotlin.math.roundToInt

data class GradeDistributionBucket(
  val code: String,
  val label: String,
  val rangeDescription: String,
  val count: Int,
  val percentage: Float,
  val colorHex: Long,
  val studentNames: List<String> = emptyList()
)

data class ScoreBandPoint(
  val bandLabel: String,
  val rangeMin: Float,
  val rangeMax: Float,
  val count: Int,
  val percentage: Float,
  val cumulativePercent: Float
)

data class GradeDistributionAnalysis(
  val schoolLevel: SchoolLevel,
  val classFilter: String,
  val subjectFilter: Subject?,
  val term: AcademicTerm,
  val year: Int,
  val totalAssessed: Int,
  val totalInCohort: Int,
  val meanScorePercent: Float,
  val medianScorePercent: Float,
  val passRatePercent: Float,
  val highestScorePercent: Float,
  val lowestScorePercent: Float,
  val modalBucketLabel: String,
  val trendSummary: String,
  val trendDirectionTag: String,
  val gradeBuckets: List<GradeDistributionBucket>,
  val scoreCurveBuckets: List<ScoreBandPoint>
)

object GradeDistributionCalculator {

  private data class StudentEvaluatedEntry(
    val student: Student,
    val scorePercent: Float,
    val bucketCode: String,
    val passed: Boolean
  )

  private data class BucketDef(
    val code: String,
    val label: String,
    val rangeDescription: String,
    val colorHex: Long
  )

  fun calculate(
    schoolLevel: SchoolLevel,
    classFilter: String,
    selectedSubject: Subject?,
    term: AcademicTerm,
    year: Int,
    allStudents: List<Student>,
    allSubjects: List<Subject>,
    aoiRecords: List<AoIRecord>,
    examRecords: List<ExamRecord>,
    config: CurriculumGradingConfig = CurriculumGradingConfig()
  ): GradeDistributionAnalysis {
    val cohortStudents = allStudents.filter { student ->
      student.schoolLevel == schoolLevel.name &&
        (classFilter == "All" || student.classLevel.equals(classFilter, ignoreCase = true))
    }

    val levelSubjects = allSubjects.filter { it.schoolLevel == schoolLevel.name }
    val passThreshold = when (schoolLevel) {
      SchoolLevel.PRIMARY -> config.primaryPassThresholdPercent
      SchoolLevel.SECONDARY -> config.secondaryPassThresholdPercent
      SchoolLevel.UPPER_SECONDARY -> 40f
    }

    val entries = cohortStudents.mapNotNull { student ->
      evaluateStudent(
        student = student,
        schoolLevel = schoolLevel,
        selectedSubject = selectedSubject,
        levelSubjects = levelSubjects,
        term = term,
        year = year,
        aoiRecords = aoiRecords,
        examRecords = examRecords,
        config = config,
        passThreshold = passThreshold
      )
    }

    val bucketDefs = getBucketDefinitions(schoolLevel, selectedSubject != null, config)
    val totalAssessed = entries.size

    val gradeBuckets = bucketDefs.map { def ->
      val matching = entries.filter { it.bucketCode == def.code }
      val pct = if (totalAssessed > 0) (matching.size.toFloat() / totalAssessed.toFloat()) * 100f else 0f
      GradeDistributionBucket(
        code = def.code,
        label = def.label,
        rangeDescription = def.rangeDescription,
        count = matching.size,
        percentage = pct,
        colorHex = def.colorHex,
        studentNames = matching.map { it.student.fullName }
      )
    }

    // Score Curve / Histogram across 7 bands
    val bands = listOf(
      Triple("<40%", 0f, 39.999f),
      Triple("40-49%", 40f, 49.999f),
      Triple("50-59%", 50f, 59.999f),
      Triple("60-69%", 60f, 69.999f),
      Triple("70-79%", 70f, 79.999f),
      Triple("80-89%", 80f, 89.999f),
      Triple("90-100%", 90f, 100.1f)
    )
    var runningCount = 0
    val scoreCurveBuckets = bands.map { (label, min, max) ->
      val cnt = entries.count { it.scorePercent >= min && it.scorePercent <= max }
      runningCount += cnt
      val pct = if (totalAssessed > 0) (cnt.toFloat() / totalAssessed.toFloat()) * 100f else 0f
      val cumPct = if (totalAssessed > 0) (runningCount.toFloat() / totalAssessed.toFloat()) * 100f else 0f
      ScoreBandPoint(
        bandLabel = label,
        rangeMin = min,
        rangeMax = max,
        count = cnt,
        percentage = pct,
        cumulativePercent = cumPct
      )
    }

    val sortedScores = entries.map { it.scorePercent }.sorted()
    val meanScore = if (sortedScores.isNotEmpty()) sortedScores.average().toFloat() else 0f
    val medianScore = if (sortedScores.isEmpty()) {
      0f
    } else {
      val mid = sortedScores.size / 2
      if (sortedScores.size % 2 == 0) (sortedScores[mid - 1] + sortedScores[mid]) / 2f else sortedScores[mid]
    }
    val passRate = if (totalAssessed > 0) {
      (entries.count { it.passed }.toFloat() / totalAssessed.toFloat()) * 100f
    } else 0f
    val highest = sortedScores.lastOrNull() ?: 0f
    val lowest = sortedScores.firstOrNull() ?: 0f
    val modalBucket = gradeBuckets.filter { it.count > 0 }.maxByOrNull { it.count }

    val subjectLabel = selectedSubject?.name ?: "All Subjects"
    val classLabel = if (classFilter == "All") schoolLevel.displayName else classFilter

    val (trendTag, trendSummary) = when {
      totalAssessed == 0 -> {
        "No Data" to "No recorded assessments found for $classLabel in $subjectLabel (${term.displayName} $year)."
      }
      passRate >= 85f && meanScore >= 72f -> {
        "Strong Mastery" to "Right-skewed proficiency: ${passRate.roundToInt()}% pass rate with peak concentration in ${modalBucket?.label ?: "top tiers"} for $classLabel ($subjectLabel)."
      }
      passRate >= 65f -> {
        "Steady Cohort" to "Healthy distribution around ${meanScore.roundToInt()}% mean. ${modalBucket?.count ?: 0} learner(s) clustered in ${modalBucket?.label ?: "mid-tier"} — stretch mid-band learners toward distinction."
      }
      passRate >= 45f -> {
        "Mixed Spread" to "Wide spread (${lowest.roundToInt()}%–${highest.roundToInt()}%). ${entries.count { !it.passed }} learner(s) below pass threshold need targeted remediation in $subjectLabel."
      }
      else -> {
        "Intervention Needed" to "Left-skewed curve (${passRate.roundToInt()}% pass rate). Schedule immediate remedial clinics for $classLabel in $subjectLabel."
      }
    }

    return GradeDistributionAnalysis(
      schoolLevel = schoolLevel,
      classFilter = classFilter,
      subjectFilter = selectedSubject,
      term = term,
      year = year,
      totalAssessed = totalAssessed,
      totalInCohort = cohortStudents.size,
      meanScorePercent = meanScore,
      medianScorePercent = medianScore,
      passRatePercent = passRate,
      highestScorePercent = highest,
      lowestScorePercent = lowest,
      modalBucketLabel = modalBucket?.code ?: "—",
      trendSummary = trendSummary,
      trendDirectionTag = trendTag,
      gradeBuckets = gradeBuckets,
      scoreCurveBuckets = scoreCurveBuckets
    )
  }

  private fun evaluateStudent(
    student: Student,
    schoolLevel: SchoolLevel,
    selectedSubject: Subject?,
    levelSubjects: List<Subject>,
    term: AcademicTerm,
    year: Int,
    aoiRecords: List<AoIRecord>,
    examRecords: List<ExamRecord>,
    config: CurriculumGradingConfig,
    passThreshold: Float
  ): StudentEvaluatedEntry? {
    if (selectedSubject != null) {
      val aois = aoiRecords.filter {
        it.studentId == student.id && it.subjectId == selectedSubject.id && it.term == term.name && it.year == year
      }
      val exams = examRecords.filter {
        it.studentId == student.id && it.subjectId == selectedSubject.id && it.term == term.name && it.year == year
      }
      if (aois.isEmpty() && exams.isEmpty()) return null

      return when (schoolLevel) {
        SchoolLevel.PRIMARY -> {
          val bot = exams.firstOrNull { it.examType == "BOT" }?.marksObtained
          val mot = exams.firstOrNull { it.examType == "MOT" }?.marksObtained
          val eot = exams.firstOrNull { it.examType == "EOT" }?.marksObtained ?: exams.firstOrNull()?.marksObtained
          val weighted = config.computePrimaryWeightedScore(bot, mot, eot) ?: return null
          val grade = config.primaryGradeForScore(weighted)
          StudentEvaluatedEntry(student, weighted, grade.gradeLabel, weighted >= passThreshold)
        }
        SchoolLevel.SECONDARY -> {
          val exam = exams.firstOrNull { it.examType == "EOT" }?.marksObtained ?: exams.firstOrNull()?.marksObtained
          val res = UgandaCurriculumHelper.calculateSecondarySubjectResult(
            subjectCode = selectedSubject.code,
            subjectName = selectedSubject.name,
            aoiScores = aois.map { it.scoreOutOf3 },
            examScore = exam,
            config = config
          )
          val code = when (res.competencyLevel) {
            CompetencyLevel.OUTSTANDING -> "L3"
            CompetencyLevel.MODERATE -> "L2"
            CompetencyLevel.BASIC -> "L1"
          }
          StudentEvaluatedEntry(student, res.compositePercentage, code, res.compositePercentage >= passThreshold)
        }
        SchoolLevel.UPPER_SECONDARY -> {
          val mark = (exams.firstOrNull { it.examType == "EOT" } ?: exams.firstOrNull())?.marksObtained ?: return null
          val isSub = selectedSubject.isSubsidiary || selectedSubject.name.contains("General Paper", ignoreCase = true)
          val code = if (isSub) {
            if (mark >= 40f) "O" else "F"
          } else {
            UgandaCurriculumHelper.getALevelPrincipalGrade(mark).gradeLabel
          }
          StudentEvaluatedEntry(student, mark, code, mark >= 40f)
        }
      }
    } else {
      // Overall across all assessed subjects in the selected term
      return when (schoolLevel) {
        SchoolLevel.PRIMARY -> {
          val results = levelSubjects.mapNotNull { sub ->
            val exams = examRecords.filter {
              it.studentId == student.id && it.subjectId == sub.id && it.term == term.name && it.year == year
            }
            val bot = exams.firstOrNull { it.examType == "BOT" }?.marksObtained
            val mot = exams.firstOrNull { it.examType == "MOT" }?.marksObtained
            val eot = exams.firstOrNull { it.examType == "EOT" }?.marksObtained ?: exams.firstOrNull()?.marksObtained
            config.computePrimaryWeightedScore(bot, mot, eot)
          }
          if (results.isEmpty()) return null
          val avg = results.average().toFloat()
          val div = UgandaCurriculumHelper.calculatePrimaryDivision(results.map { config.primaryGradeForScore(it).aggregatePoint })
          val bucket = when (div.division) {
            "Division 1" -> "DIV1"
            "Division 2" -> "DIV2"
            "Division 3" -> "DIV3"
            "Division 4" -> "DIV4"
            else -> "DIVU"
          }
          StudentEvaluatedEntry(student, avg, bucket, avg >= passThreshold)
        }
        SchoolLevel.SECONDARY -> {
          val results = levelSubjects.mapNotNull { sub ->
            val aois = aoiRecords.filter {
              it.studentId == student.id && it.subjectId == sub.id && it.term == term.name && it.year == year
            }
            val exam = examRecords.firstOrNull {
              it.studentId == student.id && it.subjectId == sub.id && it.term == term.name && it.year == year && it.examType == "EOT"
            } ?: examRecords.firstOrNull {
              it.studentId == student.id && it.subjectId == sub.id && it.term == term.name && it.year == year
            }
            if (aois.isEmpty() && exam == null) return@mapNotNull null
            UgandaCurriculumHelper.calculateSecondarySubjectResult(
              subjectCode = sub.code,
              subjectName = sub.name,
              aoiScores = aois.map { it.scoreOutOf3 },
              examScore = exam?.marksObtained,
              config = config
            )
          }
          if (results.isEmpty()) return null
          val agg = UgandaCurriculumHelper.calculateLowerSecondaryLearnerAggregate(student, results, config)
          val code = when (agg.overallCompetencyLevel) {
            CompetencyLevel.OUTSTANDING -> "L3"
            CompetencyLevel.MODERATE -> "L2"
            CompetencyLevel.BASIC -> "L1"
          }
          StudentEvaluatedEntry(student, agg.overallCompositePercent, code, agg.overallCompositePercent >= passThreshold)
        }
        SchoolLevel.UPPER_SECONDARY -> {
          val report = StudentProfileSummaryCalculator.buildFullLearnerReport(
            student = student,
            term = term,
            year = year,
            allSubjects = levelSubjects,
            allAoIRecords = aoiRecords,
            allExamRecords = examRecords,
            config = config
          )
          if (report.aLevelResults.isEmpty()) return null
          val pts = report.aLevelOverallResult?.totalPoints ?: 0
          val avgMark = report.aLevelResults.map { it.marksObtained }.average().toFloat()
          val code = when {
            pts >= 18 -> "P18"
            pts >= 14 -> "P14"
            pts >= 10 -> "P10"
            pts >= 6 -> "P6"
            else -> "P0"
          }
          StudentEvaluatedEntry(student, avgMark, code, report.aLevelOverallResult?.universityEligible == true)
        }
      }
    }
  }

  private fun getBucketDefinitions(
    schoolLevel: SchoolLevel,
    isSingleSubject: Boolean,
    config: CurriculumGradingConfig
  ): List<BucketDef> {
    if (isSingleSubject) {
      return when (schoolLevel) {
        SchoolLevel.PRIMARY -> listOf(
          BucketDef("D1", "D1", "${config.primaryD1Min.toInt()}%+", 0xFF0C4A34),
          BucketDef("D2", "D2", "${config.primaryD2Min.toInt()}–${(config.primaryD1Min - 1).toInt()}%", 0xFF157351),
          BucketDef("C3", "C3", "${config.primaryC3Min.toInt()}–${(config.primaryD2Min - 1).toInt()}%", 0xFF1E3A8A),
          BucketDef("C4", "C4", "${config.primaryC4Min.toInt()}–${(config.primaryC3Min - 1).toInt()}%", 0xFF2563EB),
          BucketDef("C5", "C5", "${config.primaryC5Min.toInt()}–${(config.primaryC4Min - 1).toInt()}%", 0xFF0F766E),
          BucketDef("C6", "C6", "${config.primaryC6Min.toInt()}–${(config.primaryC5Min - 1).toInt()}%", 0xFFE5A118),
          BucketDef("P7", "P7", "${config.primaryP7Min.toInt()}–${(config.primaryC6Min - 1).toInt()}%", 0xFFD97706),
          BucketDef("P8", "P8", "${config.primaryP8Min.toInt()}–${(config.primaryP7Min - 1).toInt()}%", 0xFF92400E),
          BucketDef("F9", "F9", "<${config.primaryP8Min.toInt()}%", 0xFFDC2626)
        )
        SchoolLevel.SECONDARY -> listOf(
          BucketDef("L3", "Level 3", "Outstanding (${config.secondaryLevel3MinPercent.roundToInt()}%+)", 0xFF0C4A34),
          BucketDef("L2", "Level 2", "Moderate (${config.secondaryLevel2MinPercent.roundToInt()}–${(config.secondaryLevel3MinPercent - 1).roundToInt()}%)", 0xFF2563EB),
          BucketDef("L1", "Level 1", "Basic (<${config.secondaryLevel2MinPercent.roundToInt()}%)", 0xFFDC2626)
        )
        SchoolLevel.UPPER_SECONDARY -> listOf(
          BucketDef("A", "Grade A", "80%+ (6 pts)", 0xFF0C4A34),
          BucketDef("B", "Grade B", "70–79% (5 pts)", 0xFF157351),
          BucketDef("C", "Grade C", "60–69% (4 pts)", 0xFF1E3A8A),
          BucketDef("D", "Grade D", "50–59% (3 pts)", 0xFF2563EB),
          BucketDef("E", "Grade E", "40–49% (2 pts)", 0xFFE5A118),
          BucketDef("O", "Sub O", "35–39% (1 pt)", 0xFFD97706),
          BucketDef("F", "Fail F", "<35% (0 pts)", 0xFFDC2626)
        )
      }
    } else {
      return when (schoolLevel) {
        SchoolLevel.PRIMARY -> listOf(
          BucketDef("DIV1", "Div 1", "Agg 4–12", 0xFF0C4A34),
          BucketDef("DIV2", "Div 2", "Agg 13–23", 0xFF2563EB),
          BucketDef("DIV3", "Div 3", "Agg 24–29", 0xFFE5A118),
          BucketDef("DIV4", "Div 4", "Agg 30–34", 0xFFD97706),
          BucketDef("DIVU", "Div U", "Ungraded", 0xFFDC2626)
        )
        SchoolLevel.SECONDARY -> listOf(
          BucketDef("L3", "Level 3", "Outstanding (${config.secondaryLevel3MinScore}/3+)", 0xFF0C4A34),
          BucketDef("L2", "Level 2", "Moderate (${config.secondaryLevel2MinScore}/3+)", 0xFF2563EB),
          BucketDef("L1", "Level 1", "Basic (<${config.secondaryLevel2MinScore}/3)", 0xFFDC2626)
        )
        SchoolLevel.UPPER_SECONDARY -> listOf(
          BucketDef("P18", "18-20", "Govt Sponsorship", 0xFF0C4A34),
          BucketDef("P14", "14-17", "Very Good Degree", 0xFF157351),
          BucketDef("P10", "10-13", "Good Standing", 0xFF2563EB),
          BucketDef("P6", "6-9", "Diploma / Borderline", 0xFFE5A118),
          BucketDef("P0", "0-5", "At-Risk", 0xFFDC2626)
        )
      }
    }
  }
}
