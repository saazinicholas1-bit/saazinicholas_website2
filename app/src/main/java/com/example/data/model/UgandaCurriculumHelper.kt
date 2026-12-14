package com.example.data.model

import java.util.Locale

object UgandaCurriculumHelper {

  // ==========================================
  // LOWER SECONDARY (NCDC NEW CURRICULUM)
  // ==========================================

  /**
   * Result of an individual examination paper (e.g. Paper 1 Theory, Paper 2 Practical).
   */
  data class SubjectPaperResult(
    val paperNumber: Int,
    val paperName: String,
    val rawScore: Float,
    val maxScore: Float = 100f,
    val percentageScore: Float = if (maxScore > 0f) (rawScore / maxScore) * 100f else 0f,
    val weightPercent: Float, // e.g. 60.0%
    val weightedContribution: Float = if (maxScore > 0f) ((rawScore / maxScore) * 100f) * (weightPercent / 100f) else 0f
  )

  data class SecondarySubjectResult(
    val subjectCode: String,
    val subjectName: String,
    val aoiScores: List<Float>,
    val aoiAverageOutOf3: Float,
    val aoiContributionPercent: Float, // Contributed out of AoI weight (e.g. 20%)
    val examScorePercent: Float, // Combined Examination percentage
    val examContributionPercent: Float, // Contributed out of Exam weight (e.g. 80%)
    val compositePercentage: Float, // 0 - 100%
    val compositeScoreOutOf3: Float, // 0.0 - 3.0
    val competencyLevel: CompetencyLevel,
    val genericSkillsDemonstrated: List<String>,
    val teacherComment: String,
    val paperResults: List<SubjectPaperResult> = emptyList(),
    val configuredAoIWeight: Float = 20.0f,
    val configuredExamWeight: Float = 80.0f,
    val configuredProjectWeight: Float = 0.0f,
    val projectScorePercent: Float = 0.0f,
    val projectContributionPercent: Float = 0.0f
  )

  /**
   * Calculates Lower Secondary composite result according to configured paper weightings
   * and school assessment rules, with strict anti-double-counting safeguards.
   */
  fun calculateSecondarySubjectResultWithPapers(
    subjectCode: String,
    subjectName: String,
    aoiScores: List<Float>,
    paperScores: List<SubjectPaperResult> = emptyList(),
    singleExamFallback: Float? = null,
    skills: List<String> = emptyList(),
    remarks: String = "",
    schoolAoIWeight: Float = 20.0f,
    schoolExamWeight: Float = 80.0f,
    schoolProjectWeight: Float = 0.0f,
    projectScore: Float? = null,
    level3MinScore: Float = 2.5f,
    level2MinScore: Float = 1.5f
  ): SecondarySubjectResult {
    // 1. Formative AoI Score (out of 3.0 scale -> percentage -> weighted)
    val aoiAvg = if (aoiScores.isNotEmpty()) aoiScores.average().toFloat() else 0f
    val aoiPercent = (aoiAvg / 3.0f).coerceIn(0f, 1f) * 100.0f
    val aoiContribution = (aoiPercent * (schoolAoIWeight / 100.0f)).coerceAtLeast(0f)

    // 2. Summative Examination Score:
    // If individual papers configured, calculate weighted paper average:
    // Combined Exam % = sum(paper.percentageScore * (paper.weightPercent / 100))
    val combinedExamPercent: Float = if (paperScores.isNotEmpty()) {
      paperScores.sumOf { it.weightedContribution.toDouble() }.toFloat()
    } else {
      singleExamFallback ?: 0f
    }
    val examContribution = (combinedExamPercent.coerceIn(0f, 100f) * (schoolExamWeight / 100.0f))

    // 3. Project / Continuous Assessment (Optional, if configured by school)
    val validProject = projectScore ?: 0f
    val projectContribution = if (schoolProjectWeight > 0f) {
      (validProject.coerceIn(0f, 100f) * (schoolProjectWeight / 100.0f))
    } else 0f

    // 4. Final Composite % (Strictly combines components without double counting)
    val compositePercent = (aoiContribution + examContribution + projectContribution).coerceIn(0f, 100f)
    val compositeOutOf3 = (compositePercent / 100.0f) * 3.0f
    val level = when {
      compositeOutOf3 >= level3MinScore -> CompetencyLevel.OUTSTANDING
      compositeOutOf3 >= level2MinScore -> CompetencyLevel.MODERATE
      else -> CompetencyLevel.BASIC
    }

    val comment = remarks.ifBlank {
      when (level) {
        CompetencyLevel.OUTSTANDING -> "Excellent integration of concepts and high paper performance; self-motivated mastery."
        CompetencyLevel.MODERATE -> "Good understanding of core competencies. Capable of higher achievement with regular practice."
        CompetencyLevel.BASIC -> "Needs close monitoring and remedial assistance to consolidate fundamental learning outcomes."
      }
    }

    return SecondarySubjectResult(
      subjectCode = subjectCode,
      subjectName = subjectName,
      aoiScores = aoiScores,
      aoiAverageOutOf3 = aoiAvg,
      aoiContributionPercent = aoiContribution,
      examScorePercent = combinedExamPercent,
      examContributionPercent = examContribution,
      compositePercentage = compositePercent,
      compositeScoreOutOf3 = compositeOutOf3,
      competencyLevel = level,
      genericSkillsDemonstrated = skills,
      teacherComment = comment,
      paperResults = paperScores,
      configuredAoIWeight = schoolAoIWeight,
      configuredExamWeight = schoolExamWeight,
      configuredProjectWeight = schoolProjectWeight,
      projectScorePercent = validProject,
      projectContributionPercent = projectContribution
    )
  }

  /**
   * Calculates Lower Secondary composite result using configured NCDC AoI/Exam/Project weights and competency scale.
   */
  fun calculateSecondarySubjectResult(
    subjectCode: String,
    subjectName: String,
    aoiScores: List<Float>,
    examScore: Float?,
    skills: List<String> = emptyList(),
    remarks: String = "",
    config: CurriculumGradingConfig = CurriculumGradingConfig()
  ): SecondarySubjectResult {
    return calculateSecondarySubjectResultWithPapers(
      subjectCode = subjectCode,
      subjectName = subjectName,
      aoiScores = aoiScores,
      paperScores = emptyList(),
      singleExamFallback = examScore,
      skills = skills,
      remarks = remarks,
      schoolAoIWeight = config.secondaryAoiWeightPercent,
      schoolExamWeight = config.secondaryExamWeightPercent,
      schoolProjectWeight = config.secondaryProjectWeightPercent,
      level3MinScore = config.secondaryLevel3MinScore,
      level2MinScore = config.secondaryLevel2MinScore
    )
  }

  data class LowerSecondaryLearnerAggregate(
    val student: Student,
    val subjectResults: List<SecondarySubjectResult>,
    val totalSubjects: Int,
    val meanAoiOutOf3: Float,
    val meanAoiContribution20: Float,
    val meanExamPercent: Float,
    val meanExamContribution80: Float,
    val overallCompositePercent: Float,
    val overallCompositeOutOf3: Float,
    val overallCompetencyLevel: CompetencyLevel,
    val level3Count: Int,
    val level2Count: Int,
    val level1Count: Int,
    val unebAssessmentReady: Boolean,
    val genericSkillsAcquired: List<String>,
    val classTeacherComment: String,
    val dosComment: String,
    val headteacherRemark: String
  )

  data class LowerSecondarySubjectBreakdown(
    val subjectCode: String,
    val subjectName: String,
    val assessedLearnersCount: Int,
    val meanAoiOutOf3: Float,
    val meanAoi20Percent: Float,
    val meanExamScore: Float,
    val meanExamPercent: Float = meanExamScore,
    val meanExam80Percent: Float,
    val meanCompositePercent: Float,
    val meanCompositeOutOf3: Float,
    val level3Count: Int,
    val level2Count: Int,
    val level1Count: Int
  )

  data class LowerSecondaryClassAggregateReport(
    val classLevel: String,
    val stream: String,
    val term: AcademicTerm,
    val year: Int,
    val totalLearners: Int,
    val rankedLearners: List<LowerSecondaryLearnerAggregate>,
    val classMeanAoiOutOf3: Float,
    val classMeanAoiContribution20: Float,
    val classMeanExamPercent: Float,
    val classMeanExamContribution80: Float,
    val classMeanCompositePercent: Float,
    val classMeanCompositeOutOf3: Float,
    val classCompetencyLevel: CompetencyLevel,
    val level3Count: Int,
    val level2Count: Int,
    val level1Count: Int,
    val subjectBreakdowns: List<LowerSecondarySubjectBreakdown>,
    val unebReadinessRate: Float
  )

  /**
   * Calculates comprehensive aggregate performance for an individual Lower Secondary learner
   * strictly adhering to NCDC 20% AoI + 80% Examination weighting rules.
   */
  fun calculateLowerSecondaryLearnerAggregate(
    student: Student,
    subjectResults: List<SecondarySubjectResult>,
    config: CurriculumGradingConfig = CurriculumGradingConfig()
  ): LowerSecondaryLearnerAggregate {
    val totalSubs = subjectResults.size
    val meanAoi3 = if (totalSubs > 0) subjectResults.map { it.aoiAverageOutOf3 }.average().toFloat() else 0f
    val meanAoi20 = if (totalSubs > 0) subjectResults.map { it.aoiContributionPercent }.average().toFloat() else 0f
    val meanExam100 = if (totalSubs > 0) subjectResults.map { it.examScorePercent }.average().toFloat() else 0f
    val meanExam80 = if (totalSubs > 0) subjectResults.map { it.examContributionPercent }.average().toFloat() else 0f
    val meanProj = if (totalSubs > 0) subjectResults.map { it.projectContributionPercent }.average().toFloat() else 0f
    val compositePercent = (meanAoi20 + meanExam80 + meanProj).coerceIn(0f, 100f)
    val compositeOutOf3 = (compositePercent / 100f) * 3.0f

    val overallLevel = config.competencyLevelForOutOf3(compositeOutOf3)
    val l3 = subjectResults.count { it.competencyLevel == CompetencyLevel.OUTSTANDING }
    val l2 = subjectResults.count { it.competencyLevel == CompetencyLevel.MODERATE }
    val l1 = subjectResults.count { it.competencyLevel == CompetencyLevel.BASIC }

    // UNEB Lower Secondary Assessment readiness requires core subjects to have formative AoI recorded
    val unebReady = totalSubs >= 4 && subjectResults.count { it.aoiScores.isNotEmpty() } >= 3 && subjectResults.count { it.examScorePercent > 0 } >= 3

    val allSkills = subjectResults.flatMap { it.genericSkillsDemonstrated }.distinct()

    val teacherComment = when (overallLevel) {
      CompetencyLevel.OUTSTANDING -> "Exemplary performance! Displays profound critical inquiry and outstanding practical problem-solving in AoI integration activities."
      CompetencyLevel.MODERATE -> "Commendable academic effort. Demonstrated strong competency in practical activities; advised to consolidate summative theory revision."
      CompetencyLevel.BASIC -> "Requires structured remedial support and close parental monitoring to achieve curriculum mastery benchmarks."
    }

    val dosComment = when {
      compositePercent >= 75f -> "Mastery demonstrated across all evaluated competencies. Endorsed for UNEB candidate continuous assessment registration."
      compositePercent >= config.secondaryPassThresholdPercent -> "Satisfactory progress. Candidate is encouraged to maintain steady performance in continuous assessments."
      else -> "Academic alert: Learner requires mandatory holiday coaching in science and mathematics integration activities."
    }

    val headRemark = when (overallLevel) {
      CompetencyLevel.OUTSTANDING -> "Outstanding terminal performance. Commended by the School Academic Board. Keep the standard high!"
      CompetencyLevel.MODERATE -> "Good progress. With extra diligence and focus, Level 3 Outstanding is well within reach next term."
      CompetencyLevel.BASIC -> "Must attend scheduled remedial clinics next term to bring up core subject scores."
    }

    return LowerSecondaryLearnerAggregate(
      student = student,
      subjectResults = subjectResults,
      totalSubjects = totalSubs,
      meanAoiOutOf3 = meanAoi3,
      meanAoiContribution20 = meanAoi20,
      meanExamPercent = meanExam100,
      meanExamContribution80 = meanExam80,
      overallCompositePercent = compositePercent,
      overallCompositeOutOf3 = compositeOutOf3,
      overallCompetencyLevel = overallLevel,
      level3Count = l3,
      level2Count = l2,
      level1Count = l1,
      unebAssessmentReady = unebReady,
      genericSkillsAcquired = allSkills,
      classTeacherComment = teacherComment,
      dosComment = dosComment,
      headteacherRemark = headRemark
    )
  }

  /**
   * Generates a complete class / stream aggregate report and broadsheet for Lower Secondary classes
   * based on the 20% AoI + 80% Exam statutory weighting.
   */
  fun calculateLowerSecondaryClassReport(
    classLevel: String,
    stream: String,
    term: AcademicTerm,
    year: Int,
    students: List<Student>,
    subjects: List<Subject>,
    aoiRecords: List<AoIRecord>,
    examRecords: List<ExamRecord>,
    config: CurriculumGradingConfig = CurriculumGradingConfig()
  ): LowerSecondaryClassAggregateReport {
    val secSubjects = subjects.filter { it.schoolLevel == SchoolLevel.SECONDARY.name }
    val classStudents = students.filter {
      it.schoolLevel == SchoolLevel.SECONDARY.name &&
      (classLevel == "All" || it.classLevel == classLevel) &&
      (stream == "All" || it.stream == stream)
    }

    val learnerAggregates = classStudents.map { student ->
      val subjectResults = secSubjects.mapNotNull { subject ->
        val subjectAois = aoiRecords.filter {
          it.studentId == student.id && it.subjectId == subject.id && it.term == term.name && it.year == year
        }
        val subjectExam = examRecords.firstOrNull {
          it.studentId == student.id && it.subjectId == subject.id && it.term == term.name && it.year == year && it.examType == "EOT"
        } ?: examRecords.firstOrNull {
          it.studentId == student.id && it.subjectId == subject.id && it.term == term.name && it.year == year
        }

        if (subjectAois.isEmpty() && subjectExam == null) return@mapNotNull null

        calculateSecondarySubjectResult(
          subjectCode = subject.code,
          subjectName = subject.name,
          aoiScores = subjectAois.map { it.scoreOutOf3 },
          examScore = subjectExam?.marksObtained,
          skills = subjectAois.map { it.genericSkill }.distinct(),
          remarks = subjectAois.lastOrNull()?.teacherRemarks ?: "",
          config = config
        )
      }

      calculateLowerSecondaryLearnerAggregate(student, subjectResults, config)
    }.sortedByDescending { it.overallCompositePercent }

    val totalLearners = learnerAggregates.size
    val classMeanAoi = if (totalLearners > 0) learnerAggregates.map { it.meanAoiOutOf3 }.average().toFloat() else 0f
    val classMeanAoi20 = if (totalLearners > 0) learnerAggregates.map { it.meanAoiContribution20 }.average().toFloat() else 0f
    val classMeanExam = if (totalLearners > 0) learnerAggregates.map { it.meanExamPercent }.average().toFloat() else 0f
    val classMeanExam80 = if (totalLearners > 0) learnerAggregates.map { it.meanExamContribution80 }.average().toFloat() else 0f
    val classMeanComposite = if (totalLearners > 0) learnerAggregates.map { it.overallCompositePercent }.average().toFloat() else 0f
    val classMeanComposite3 = (classMeanComposite / 100f) * 3f
    val classLevelComp = config.competencyLevelForOutOf3(classMeanComposite3)

    val l3 = learnerAggregates.count { it.overallCompetencyLevel == CompetencyLevel.OUTSTANDING }
    val l2 = learnerAggregates.count { it.overallCompetencyLevel == CompetencyLevel.MODERATE }
    val l1 = learnerAggregates.count { it.overallCompetencyLevel == CompetencyLevel.BASIC }

    val readyCount = learnerAggregates.count { it.unebAssessmentReady }
    val unebRate = if (totalLearners > 0) (readyCount.toFloat() / totalLearners.toFloat()) * 100f else 0f

    // Subject by Subject performance breakdown
    val subjectBreakdowns = secSubjects.mapNotNull { subject ->
      val resultsForSub = learnerAggregates.flatMap { it.subjectResults }.filter { it.subjectCode == subject.code }
      if (resultsForSub.isEmpty()) return@mapNotNull null

      val subMeanAoi = resultsForSub.map { it.aoiAverageOutOf3 }.average().toFloat()
      val subMeanAoi20 = resultsForSub.map { it.aoiContributionPercent }.average().toFloat()
      val subMeanExam = resultsForSub.map { it.examScorePercent }.average().toFloat()
      val subMeanExam80 = resultsForSub.map { it.examContributionPercent }.average().toFloat()
      val subMeanComposite = (subMeanAoi20 + subMeanExam80).coerceIn(0f, 100f)
      val subMeanComp3 = (subMeanComposite / 100f) * 3f

      LowerSecondarySubjectBreakdown(
        subjectCode = subject.code,
        subjectName = subject.name,
        assessedLearnersCount = resultsForSub.size,
        meanAoiOutOf3 = subMeanAoi,
        meanAoi20Percent = subMeanAoi20,
        meanExamScore = subMeanExam,
        meanExam80Percent = subMeanExam80,
        meanCompositePercent = subMeanComposite,
        meanCompositeOutOf3 = subMeanComp3,
        level3Count = resultsForSub.count { it.competencyLevel == CompetencyLevel.OUTSTANDING },
        level2Count = resultsForSub.count { it.competencyLevel == CompetencyLevel.MODERATE },
        level1Count = resultsForSub.count { it.competencyLevel == CompetencyLevel.BASIC }
      )
    }

    return LowerSecondaryClassAggregateReport(
      classLevel = classLevel,
      stream = stream,
      term = term,
      year = year,
      totalLearners = totalLearners,
      rankedLearners = learnerAggregates,
      classMeanAoiOutOf3 = classMeanAoi,
      classMeanAoiContribution20 = classMeanAoi20,
      classMeanExamPercent = classMeanExam,
      classMeanExamContribution80 = classMeanExam80,
      classMeanCompositePercent = classMeanComposite,
      classMeanCompositeOutOf3 = classMeanComposite3,
      classCompetencyLevel = classLevelComp,
      level3Count = l3,
      level2Count = l2,
      level1Count = l1,
      subjectBreakdowns = subjectBreakdowns,
      unebReadinessRate = unebRate
    )
  }

  /**
   * Formats official Lower Secondary Terminal Report text for export & sharing.
   */
  fun formatLowerSecondaryReportShareText(
    agg: LowerSecondaryLearnerAggregate,
    term: AcademicTerm,
    year: Int
  ): String {
    val sb = StringBuilder()
    sb.appendLine("==================================================")
    sb.appendLine("       KAMPALA MODEL ACADEMY & HIGH SCHOOL")
    sb.appendLine("  MINISTRY OF EDUCATION AND SPORTS • UNEB NO. U3284")
    sb.appendLine(" LOWER SECONDARY CONTINUOUS ASSESSMENT & TERMINAL REPORT")
    sb.appendLine("   (NCDC REGULATIONS: 20% AoI + 80% SUMMATIVE EXAM)")
    sb.appendLine("==================================================")
    sb.appendLine("Learner: ${agg.student.fullName}")
    sb.appendLine("LIN: ${agg.student.lin} | Gender: ${agg.student.gender}")
    sb.appendLine("Class: ${agg.student.classLevel} (${agg.student.stream}) | Term: ${term.displayName} $year")
    sb.appendLine("Parent/Guardian: ${agg.student.guardianName} (${agg.student.guardianContact})")
    sb.appendLine("--------------------------------------------------")
    sb.appendLine("NCDC STATUTORY WEIGHTING FORMULA:")
    sb.appendLine("• Formative AoI (20%): (AoI Avg / 3.0) × 20")
    sb.appendLine("• Summative Exam (80%): (Exam Mark / 100) × 80")
    sb.appendLine("• Subject Composite %: AoI (20%) + Exam (80%)")
    sb.appendLine("• Scaled Score / 3.0: (Composite % / 100) × 3.0")
    sb.appendLine("--------------------------------------------------")
    sb.appendLine("SUBJECT EVALUATION BREAKDOWN:")
    sb.appendLine("%-16s %-9s %-9s %-9s %-6s %s".format("Subject", "AoI(/3)", "AoI(20%)", "Exam(%)", "Tot%", "Level"))

    agg.subjectResults.forEach { r ->
      sb.appendLine(
        "%-16s %-9s %-9s %-9s %-6s %s".format(
          r.subjectName.take(15),
          formatScore(r.aoiAverageOutOf3) + "/3",
          formatScore(r.aoiContributionPercent) + "%",
          formatScore(r.examScorePercent) + "%",
          formatScore(r.compositePercentage) + "%",
          r.competencyLevel.levelNumber
        )
      )
    }

    sb.appendLine("--------------------------------------------------")
    sb.appendLine("OVERALL AGGREGATE PERFORMANCE:")
    sb.appendLine("• Mean AoI Score: ${formatScore(agg.meanAoiOutOf3)} / 3.0  [AoI Share: ${formatScore(agg.meanAoiContribution20)}% / 20%]")
    sb.appendLine("• Mean Summative Exam: ${formatScore(agg.meanExamPercent)}%  [Exam Share: ${formatScore(agg.meanExamContribution80)}% / 80%]")
    sb.appendLine("• Aggregate Composite Score: ${formatScore(agg.overallCompositePercent)}% (${formatScore(agg.overallCompositeOutOf3)} / 3.0)")
    sb.appendLine("• Overall Competency Level: ${agg.overallCompetencyLevel.descriptor} (${agg.overallCompetencyLevel.levelNumber})")
    sb.appendLine("• Level Distribution: Level 3 (Outstanding): ${agg.level3Count} | Level 2 (Moderate): ${agg.level2Count} | Level 1 (Basic): ${agg.level1Count}")
    sb.appendLine("• UNEB CA Readiness: ${if (agg.unebAssessmentReady) "VERIFIED & READY FOR UNEB SUBMISSION" else "INCOMPLETE CONTINUOUS ASSESSMENT RECORDS"}")
    if (agg.genericSkillsAcquired.isNotEmpty()) {
      sb.appendLine("• Generic Skills Demonstrated: ${agg.genericSkillsAcquired.joinToString(", ")}")
    }
    sb.appendLine("--------------------------------------------------")
    sb.appendLine("ENDORSEMENTS:")
    sb.appendLine("Class Teacher Remarks: “${agg.classTeacherComment}”")
    sb.appendLine("Director of Studies (DOS): “${agg.dosComment}”")
    sb.appendLine("Headteacher Remarks: “${agg.headteacherRemark}”")
    sb.appendLine("Next Term Begins: 18th May 2026")
    sb.appendLine("==================================================")
    return sb.toString()
  }

  /**
   * Formats Lower Secondary Class Broadsheet for export & sharing.
   */
  fun formatLowerSecondaryBroadsheetShareText(report: LowerSecondaryClassAggregateReport): String {
    val sb = StringBuilder()
    sb.appendLine("==================================================")
    sb.appendLine("       KAMPALA MODEL ACADEMY & HIGH SCHOOL")
    sb.appendLine("  LOWER SECONDARY CLASS PERFORMANCE BROADSHEET")
    sb.appendLine("   (NCDC 20% AoI + 80% EXAM COMPOSITE RANKING)")
    sb.appendLine("==================================================")
    sb.appendLine("Class: ${report.classLevel} (${report.stream}) | Term: ${report.term.displayName} ${report.year}")
    sb.appendLine("Total Candidates Evaluated: ${report.totalLearners}")
    sb.appendLine("Class Mean AoI (20%): ${formatScore(report.classMeanAoiContribution20)}% (Avg ${formatScore(report.classMeanAoiOutOf3)}/3.0)")
    sb.appendLine("Class Mean Exam (80%): ${formatScore(report.classMeanExamContribution80)}% (Avg ${formatScore(report.classMeanExamPercent)}%)")
    sb.appendLine("Class Mean Composite: ${formatScore(report.classMeanCompositePercent)}% (${formatScore(report.classMeanCompositeOutOf3)}/3.0 - ${report.classCompetencyLevel.descriptor})")
    sb.appendLine("Competency Distribution: L3: ${report.level3Count} | L2: ${report.level2Count} | L1: ${report.level1Count}")
    sb.appendLine("UNEB Readiness Rate: ${formatScore(report.unebReadinessRate)}%")
    sb.appendLine("--------------------------------------------------")
    sb.appendLine("%-4s %-20s %-8s %-8s %-8s %s".format("Rank", "Learner Name", "AoI(20%)", "Exam(80%)", "Tot%", "Level"))

    report.rankedLearners.forEachIndexed { idx, lr ->
      sb.appendLine(
        "%-4s %-20s %-8s %-8s %-8s %s".format(
          "#${idx + 1}",
          lr.student.fullName.take(19),
          formatScore(lr.meanAoiContribution20) + "%",
          formatScore(lr.meanExamContribution80) + "%",
          formatScore(lr.overallCompositePercent) + "%",
          lr.overallCompetencyLevel.levelNumber
        )
      )
    }

    sb.appendLine("--------------------------------------------------")
    sb.appendLine("SUBJECT PERFORMANCE SUMMARY:")
    report.subjectBreakdowns.forEach { sub ->
      sb.appendLine("• ${sub.subjectName}: Mean ${formatScore(sub.meanCompositePercent)}% (AoI: ${formatScore(sub.meanAoiOutOf3)}/3 | Exam: ${formatScore(sub.meanExamScore)}% | L3:${sub.level3Count} L2:${sub.level2Count} L1:${sub.level1Count})")
    }
    sb.appendLine("==================================================")
    return sb.toString()
  }

  // ==========================================
  // UPPER SECONDARY (A'LEVEL / UACE 20-POINT SYSTEM)
  // 3 Principle Subjects (max 18 pts) + 2 Subsidiary Subjects (GP Compulsory, max 2 pts) = 20 Points
  // ==========================================

  data class ALevelSubjectGrade(
    val gradeLabel: String, // "A", "B", "C", "D", "E", "O", "F"
    val points: Int, // 6, 5, 4, 3, 2, 1, 0
    val isPrincipalPass: Boolean, // A to E (qualifies for university admission)
    val isSubsidiaryPass: Boolean, // O level pass or subsidiary pass
    val remark: String
  )

  data class ALevelSubjectResult(
    val subjectCode: String,
    val subjectName: String,
    val marksObtained: Float,
    val grade: ALevelSubjectGrade,
    val isPrincipal: Boolean,
    val isGeneralPaper: Boolean = false,
    val teacherComment: String
  )

  data class ALevelOverallResult(
    val totalPoints: Int, // Maximum 20 Points
    val principalPassesCount: Int, // 0 to 3
    val subsidiaryPassesCount: Int, // 0 to 2
    val universityEligible: Boolean, // Direct entry requires at least 2 Principal Passes
    val standingSummary: String,
    val remark: String
  )

  /**
   * Grades A-Level Principle Subjects:
   * 80 - 100%: A (6 pts)
   * 70 - 79%:  B (5 pts)
   * 60 - 69%:  C (4 pts)
   * 50 - 59%:  D (3 pts)
   * 40 - 49%:  E (2 pts)
   * 35 - 39%:  O (1 pt - Subsidiary Pass)
   * 00 - 34%:  F (0 pts - Fail)
   */
  fun getALevelPrincipalGrade(score: Float): ALevelSubjectGrade {
    return when {
      score >= 80f -> ALevelSubjectGrade("A", 6, isPrincipalPass = true, isSubsidiaryPass = true, "Principal Distinction")
      score >= 70f -> ALevelSubjectGrade("B", 5, isPrincipalPass = true, isSubsidiaryPass = true, "Principal Credit (Very Good)")
      score >= 60f -> ALevelSubjectGrade("C", 4, isPrincipalPass = true, isSubsidiaryPass = true, "Principal Credit (Good)")
      score >= 50f -> ALevelSubjectGrade("D", 3, isPrincipalPass = true, isSubsidiaryPass = true, "Principal Pass (Satisfactory)")
      score >= 40f -> ALevelSubjectGrade("E", 2, isPrincipalPass = true, isSubsidiaryPass = true, "Principal Pass (Basic)")
      score >= 35f -> ALevelSubjectGrade("O", 1, isPrincipalPass = false, isSubsidiaryPass = true, "Subsidiary Pass (Pass Level)")
      else -> ALevelSubjectGrade("F", 0, isPrincipalPass = false, isSubsidiaryPass = false, "Fail (Remedial Required)")
    }
  }

  /**
   * Grades Subsidiary Subjects (General Paper is compulsory, Sub-ICT or Sub-Maths):
   * Pass (>= 40%) earns 1 point towards total 20 points.
   * Fail (< 40%) earns 0 points.
   */
  fun getALevelSubsidiaryGrade(score: Float, isGeneralPaper: Boolean): ALevelSubjectGrade {
    val passed = score >= 40f
    val label = if (passed) "1 (Pass)" else "F (Fail)"
    val points = if (passed) 1 else 0
    val subjectLabel = if (isGeneralPaper) "General Paper (Compulsory)" else "Subsidiary Subject"
    val remark = if (passed) "$subjectLabel Passed successfully." else "$subjectLabel Failed; required to retake."
    return ALevelSubjectGrade(
      gradeLabel = label,
      points = points,
      isPrincipalPass = false,
      isSubsidiaryPass = passed,
      remark = remark
    )
  }

  /**
   * Computes Overall UACE Standing (Max 20 Points):
   * 3 Principle Subjects x 6 pts max = 18 pts
   * General Paper pass = 1 pt
   * Subsidiary pass = 1 pt
   * Total = 20 Points
   */
  fun calculateALevelOverall(
    principalResults: List<ALevelSubjectResult>,
    subsidiaryResults: List<ALevelSubjectResult>
  ): ALevelOverallResult {
    val principalPoints = principalResults.take(3).sumOf { it.grade.points }
    val subsidiaryPoints = subsidiaryResults.take(2).sumOf { it.grade.points }
    val totalPoints = (principalPoints + subsidiaryPoints).coerceIn(0, 20)

    val principalPasses = principalResults.take(3).count { it.grade.isPrincipalPass }
    val subsidiaryPasses = subsidiaryResults.take(2).count { it.grade.isSubsidiaryPass }

    val universityEligible = principalPasses >= 2

    val standingSummary = when {
      totalPoints >= 18 -> "First Class Standing (Exceptional Candidate)"
      totalPoints >= 14 -> "Very Good Academic Standing"
      totalPoints >= 10 -> "Good Standing (Diploma & Degree Eligible)"
      universityEligible -> "Satisfactory (Direct University Admission Eligible)"
      principalPasses == 1 -> "Partial Pass (Diploma / Certificate Level Only)"
      else -> "Ungraded (Does not qualify for University Admission)"
    }

    val remark = when {
      principalPasses == 3 && totalPoints >= 18 -> "Brilliant UACE performance! Well placed for competitive government scholarship courses."
      principalPasses >= 2 -> "Meets direct university admission requirements (at least 2 Principal Passes)."
      principalPasses == 1 -> "Has 1 Principal pass; recommended for diploma course transition or subject improvement."
      else -> "Failed to attain 2 Principal passes. Substantial revision required before UNEB examinations."
    }

    return ALevelOverallResult(
      totalPoints = totalPoints,
      principalPassesCount = principalPasses,
      subsidiaryPassesCount = subsidiaryPasses,
      universityEligible = universityEligible,
      standingSummary = standingSummary,
      remark = remark
    )
  }

  // ==========================================
  // PRIMARY SCHOOL (PLE & CONTINUOUS ASSESSMENT)
  // ==========================================

  data class PrimarySubjectGrade(
    val gradeLabel: String, // e.g. "D1", "C3", "F9"
    val aggregatePoint: Int, // 1 to 9
    val remark: String
  )

  data class PrimarySubjectResult(
    val subjectCode: String,
    val subjectName: String,
    val botScore: Float?,
    val motScore: Float?,
    val eotScore: Float,
    val finalPercentage: Float,
    val grade: PrimarySubjectGrade,
    val teacherComment: String
  )

  data class PrimaryOverallDivision(
    val totalAggregate: Int,
    val division: String, // "Division 1", "Division 2", "Division 3", "Division 4", "Division U"
    val remark: String
  )

  fun getPrimaryGrade(
    scorePercent: Float,
    config: CurriculumGradingConfig = CurriculumGradingConfig()
  ): PrimarySubjectGrade {
    return config.primaryGradeForScore(scorePercent)
  }

  fun calculatePrimaryWeightedScore(
    botScore: Float?,
    motScore: Float?,
    eotScore: Float?,
    config: CurriculumGradingConfig = CurriculumGradingConfig()
  ): Float? {
    return config.computePrimaryWeightedScore(botScore, motScore, eotScore)
  }

  fun calculatePrimaryDivision(aggregates: List<Int>): PrimaryOverallDivision {
    if (aggregates.isEmpty()) {
      return PrimaryOverallDivision(0, "Ungraded", "No examination scores recorded")
    }
    val total = aggregates.sum()
    val maxSingle = aggregates.maxOrNull() ?: 9

    val division = when {
      total in 4..12 && maxSingle <= 6 -> "Division 1"
      total in 4..23 && maxSingle <= 7 -> "Division 2"
      total in 24..29 -> "Division 3"
      total in 30..34 -> "Division 4"
      else -> "Division U"
    }

    val remark = when (division) {
      "Division 1" -> "Outstanding achievement! Well-prepared for Secondary transition."
      "Division 2" -> "Good academic standing; recommended for continuous encouragement."
      "Division 3" -> "Satisfactory performance; needs targeted reinforcement in weaker subjects."
      "Division 4" -> "Basic pass; substantial revision required across core areas."
      else -> "Ungraded. Immediate remedial academic intervention recommended."
    }

    return PrimaryOverallDivision(total, division, remark)
  }

  /**
   * Data class representing evaluation of UNEB A-Level Economics subsidiary requirement:
   * "Learners at A level who offer economics without principal mathematics in their combination
   *  should offer subsidiary mathematics. Those who offer economics with principal mathematics
   *  should offer subsidiary ICT."
   */
  data class EconomicsSubsidiaryRuleEvaluation(
    val offersEconomics: Boolean,
    val offersPrincipalMathematics: Boolean,
    val mandatorySubsidiary: String, // "Subsidiary Mathematics" or "Subsidiary ICT"
    val ruleDescription: String,
    val isCompliant: Boolean
  )

  /**
   * Evaluates compliance of an A-Level learner's combination with the UNEB Economics Subsidiary Policy.
   */
  fun evaluateEconomicsSubsidiaryRule(
    principalSubjects: List<String>,
    subsidiarySubjects: List<String> = emptyList()
  ): EconomicsSubsidiaryRuleEvaluation {
    val offersEconomics = principalSubjects.any { it.contains("Economics", ignoreCase = true) }
    val offersPrincipalMath = principalSubjects.any {
      (it.contains("Mathematics", ignoreCase = true) || it.equals("MTC", ignoreCase = true)) &&
          !it.contains("Subsidiary", ignoreCase = true)
    }

    val mandatorySubsidiary = when {
      offersEconomics && !offersPrincipalMath -> "Subsidiary Mathematics"
      offersEconomics && offersPrincipalMath -> "Subsidiary ICT"
      offersPrincipalMath -> "Subsidiary ICT"
      else -> "Subsidiary Mathematics"
    }

    val ruleDescription = when {
      offersEconomics && !offersPrincipalMath ->
        "Economics without Principal Math: Requires Subsidiary Mathematics (UNEB MoES policy to support quantitative analysis)."
      offersEconomics && offersPrincipalMath ->
        "Economics with Principal Math: Requires Subsidiary ICT (UNEB MoES policy since Principal Math is already taken)."
      offersPrincipalMath ->
        "Principal Math offered: Requires Subsidiary ICT (Subsidiary Math cannot be taken alongside Principal Math)."
      else ->
        "Subsidiary elective: Subsidiary Mathematics or Subsidiary ICT alongside compulsory General Paper."
    }

    val isCompliant = if (!offersEconomics) {
      true
    } else if (subsidiarySubjects.isEmpty()) {
      true
    } else {
      subsidiarySubjects.any { it.contains(mandatorySubsidiary, ignoreCase = true) }
    }

    return EconomicsSubsidiaryRuleEvaluation(
      offersEconomics = offersEconomics,
      offersPrincipalMathematics = offersPrincipalMath,
      mandatorySubsidiary = mandatorySubsidiary,
      ruleDescription = ruleDescription,
      isCompliant = isCompliant
    )
  }

  fun formatScore(value: Float, decimals: Int = 1): String {
    return String.format(Locale.US, "%.${decimals}f", value)
  }
}
