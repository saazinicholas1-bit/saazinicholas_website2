package com.example.data.service

import com.example.data.model.AcademicTerm
import com.example.data.model.AoIRecord
import com.example.data.model.Assessment
import com.example.data.model.CompetencyLevel
import com.example.data.model.CurriculumGradingConfig
import com.example.data.model.ExamRecord
import com.example.data.model.SchoolLevel
import com.example.data.model.Student
import com.example.data.model.Subject
import com.example.data.model.UgandaCurriculumHelper

/**
 * Result of applying Ugandan curriculum weighting (default 20% AoI + 80% Exam)
 * to a single Assessment or raw AoI/Exam score pair.
 */
data class WeightedSubjectGrade(
  val subjectId: Long,
  val subjectCode: String,
  val subjectName: String,
  val curriculumLevel: String,
  val aoiRawScore: Float?,
  val aoiMaxScore: Float,
  val aoiNormalizedPercent: Float,
  val aoiWeightedContribution: Float, // out of 20.0% by default
  val examRawScore: Float?,
  val examMaxScore: Float,
  val examNormalizedPercent: Float,
  val examWeightedContribution: Float, // out of 80.0% by default
  val finalWeightedPercent: Float, // 0..100%
  val ncdcScoreOutOf3: Float, // 0.0..3.0
  val competencyLevel: CompetencyLevel,
  val gradeLabel: String,
  val remark: String,
  val aoiWeightPercent: Float = 20f,
  val examWeightPercent: Float = 80f
)

/**
 * Term-level aggregate produced by UgandanGradeCalculatorService for a student's detail view.
 */
data class StudentTermWeightedResult(
  val student: Student,
  val term: AcademicTerm,
  val year: Int,
  val aoiWeightPercent: Float,
  val examWeightPercent: Float,
  val meanAoiNormalizedPercent: Float,
  val meanAoiWeightedContribution: Float,
  val meanExamNormalizedPercent: Float,
  val meanExamWeightedContribution: Float,
  val overallWeightedPercent: Float,
  val overallNcdcOutOf3: Float,
  val competencyLevel: CompetencyLevel?,
  val primaryDivision: UgandaCurriculumHelper.PrimaryOverallDivision?,
  val overallGradeLabel: String,
  val overallRemark: String,
  val subjectGrades: List<WeightedSubjectGrade>,
  val assessedSubjectsCount: Int
)

/**
 * Data point for multi-term Bar Chart visualization in the Student Detail View.
 */
data class TermBarChartPoint(
  val term: AcademicTerm,
  val year: Int,
  val hasData: Boolean,
  val aoiContribution20: Float,
  val examContribution80: Float,
  val totalWeightedPercent: Float,
  val gradeLabel: String,
  val assessedSubjectsCount: Int
)

/**
 * Utility service computing Ugandan curriculum weighted grades:
 * - Default Weighting: 20% Activity of Integration (AoI) + 80% End-of-Term Examination
 * - Supports both Primary (P.1-P.7 PLE D1-F9 & Divisions) and Lower Secondary (S.1-S.4 NCDC Levels 1-3 & UCE Letter Grades).
 */
object UgandanGradeCalculatorService {

  const val DEFAULT_AOI_WEIGHT_PERCENT = 20f
  const val DEFAULT_EXAM_WEIGHT_PERCENT = 80f

  fun calculateFromRawScores(
    aoiScore: Float?,
    aoiMaxScore: Float = 3.0f,
    examScore: Float?,
    examMaxScore: Float = 100f,
    curriculumLevel: String = "LOWER_SECONDARY",
    subjectId: Long = 0L,
    subjectCode: String = "",
    subjectName: String = "",
    aoiWeightPercent: Float = DEFAULT_AOI_WEIGHT_PERCENT,
    examWeightPercent: Float = DEFAULT_EXAM_WEIGHT_PERCENT,
    config: CurriculumGradingConfig = CurriculumGradingConfig()
  ): WeightedSubjectGrade {
    val safeAoiMax = if (aoiMaxScore > 0f) aoiMaxScore else 3.0f
    val safeExamMax = if (examMaxScore > 0f) examMaxScore else 100f

    val aoiNormalized = if (aoiScore != null) {
      ((aoiScore / safeAoiMax).coerceIn(0f, 1f)) * 100f
    } else 0f

    val examNormalized = if (examScore != null) {
      ((examScore / safeExamMax).coerceIn(0f, 1f)) * 100f
    } else 0f

    val totalConfiguredWeight = (aoiWeightPercent + examWeightPercent).coerceAtLeast(1f)
    val normalizedAoiWeight = (aoiWeightPercent / totalConfiguredWeight) * 100f
    val normalizedExamWeight = (examWeightPercent / totalConfiguredWeight) * 100f

    val aoiContribution = aoiNormalized * (normalizedAoiWeight / 100f)
    val examContribution = examNormalized * (normalizedExamWeight / 100f)
    val finalPercent = (aoiContribution + examContribution).coerceIn(0f, 100f)
    val outOf3 = ((finalPercent / 100f) * 3.0f).coerceIn(0f, 3.0f)

    val compLevel = config.competencyLevelForOutOf3(outOf3)
    val isPrimary = curriculumLevel.equals("PRIMARY", ignoreCase = true)

    val (gradeLabel, remark) = if (isPrimary) {
      val pGrade = config.primaryGradeForScore(finalPercent)
      pGrade.gradeLabel to pGrade.remark
    } else {
      val letter = when {
        finalPercent >= 80f -> "A"
        finalPercent >= 70f -> "B"
        finalPercent >= 55f -> "C"
        finalPercent >= 40f -> "D"
        else -> "E"
      }
      "${compLevel.levelNumber} ($letter)" to compLevel.genericDescription
    }

    return WeightedSubjectGrade(
      subjectId = subjectId,
      subjectCode = subjectCode,
      subjectName = subjectName,
      curriculumLevel = curriculumLevel,
      aoiRawScore = aoiScore,
      aoiMaxScore = safeAoiMax,
      aoiNormalizedPercent = aoiNormalized,
      aoiWeightedContribution = aoiContribution,
      examRawScore = examScore,
      examMaxScore = safeExamMax,
      examNormalizedPercent = examNormalized,
      examWeightedContribution = examContribution,
      finalWeightedPercent = finalPercent,
      ncdcScoreOutOf3 = outOf3,
      competencyLevel = compLevel,
      gradeLabel = gradeLabel,
      remark = remark,
      aoiWeightPercent = normalizedAoiWeight,
      examWeightPercent = normalizedExamWeight
    )
  }

  fun calculateForAssessment(
    assessment: Assessment,
    subjectName: String = "",
    subjectCode: String = "",
    aoiWeightPercent: Float = DEFAULT_AOI_WEIGHT_PERCENT,
    examWeightPercent: Float = DEFAULT_EXAM_WEIGHT_PERCENT,
    config: CurriculumGradingConfig = CurriculumGradingConfig()
  ): WeightedSubjectGrade {
    return calculateFromRawScores(
      aoiScore = assessment.aoiScore,
      aoiMaxScore = assessment.aoiMaxScore,
      examScore = assessment.endOfTermExamScore,
      examMaxScore = assessment.examMaxScore,
      curriculumLevel = assessment.curriculumLevel,
      subjectId = assessment.subjectId,
      subjectCode = subjectCode,
      subjectName = subjectName,
      aoiWeightPercent = aoiWeightPercent,
      examWeightPercent = examWeightPercent,
      config = config
    )
  }

  fun calculateStudentTermResult(
    student: Student,
    assessments: List<Assessment>,
    subjects: List<Subject>,
    term: AcademicTerm,
    year: Int,
    aoiWeightPercent: Float = DEFAULT_AOI_WEIGHT_PERCENT,
    examWeightPercent: Float = DEFAULT_EXAM_WEIGHT_PERCENT,
    config: CurriculumGradingConfig = CurriculumGradingConfig()
  ): StudentTermWeightedResult {
    val subjectById = subjects.associateBy { it.id }
    val termAssessments = assessments.filter {
      it.studentId == student.id &&
        it.term == term.name &&
        it.year == year &&
        (it.aoiScore != null || it.endOfTermExamScore != null)
    }

    val weightedGrades = termAssessments.map { assessment ->
      val subject = subjectById[assessment.subjectId]
      calculateForAssessment(
        assessment = assessment,
        subjectName = subject?.name ?: "Subject #${assessment.subjectId}",
        subjectCode = subject?.code ?: "SUB-${assessment.subjectId}",
        aoiWeightPercent = aoiWeightPercent,
        examWeightPercent = examWeightPercent,
        config = config
      )
    }.sortedByDescending { it.finalWeightedPercent }

    val hasData = weightedGrades.isNotEmpty()
    val meanAoiNorm = if (hasData) weightedGrades.map { it.aoiNormalizedPercent }.average().toFloat() else 0f
    val meanAoiWeighted = if (hasData) weightedGrades.map { it.aoiWeightedContribution }.average().toFloat() else 0f
    val meanExamNorm = if (hasData) weightedGrades.map { it.examNormalizedPercent }.average().toFloat() else 0f
    val meanExamWeighted = if (hasData) weightedGrades.map { it.examWeightedContribution }.average().toFloat() else 0f
    val overallPercent = if (hasData) weightedGrades.map { it.finalWeightedPercent }.average().toFloat() else 0f
    val overallOutOf3 = ((overallPercent / 100f) * 3.0f).coerceIn(0f, 3.0f)

    val isPrimary = student.schoolLevel == SchoolLevel.PRIMARY.name
    val primaryDivision = if (hasData && isPrimary) {
      val aggPoints = weightedGrades.map { config.primaryGradeForScore(it.finalWeightedPercent).aggregatePoint }
      UgandaCurriculumHelper.calculatePrimaryDivision(aggPoints)
    } else null

    val compLevel = if (hasData && !isPrimary) {
      config.competencyLevelForOutOf3(overallOutOf3)
    } else null

    val overallLabel = when {
      !hasData -> "No Marks"
      primaryDivision != null -> "${primaryDivision.division} (Agg ${primaryDivision.totalAggregate})"
      compLevel != null -> "${config.competencyDisplayLabel(compLevel)} (${UgandaCurriculumHelper.formatScore(overallOutOf3)}/3.0)"
      else -> "${UgandaCurriculumHelper.formatScore(overallPercent)}%"
    }

    val overallRemark = when {
      !hasData -> "No AoI or Exam scores recorded for ${term.displayName} $year."
      primaryDivision != null -> primaryDivision.remark
      compLevel == CompetencyLevel.OUTSTANDING ->
        "Exceptional mastery combining strong formative AoI engagement (20%) with top exam performance (80%)."
      compLevel == CompetencyLevel.MODERATE ->
        "Competent progress across AoI tasks and terminal exams; steady improvement toward Level 3."
      else ->
        "Foundational competence; prioritize targeted AoI reinforcement and exam revision."
    }

    return StudentTermWeightedResult(
      student = student,
      term = term,
      year = year,
      aoiWeightPercent = aoiWeightPercent,
      examWeightPercent = examWeightPercent,
      meanAoiNormalizedPercent = meanAoiNorm,
      meanAoiWeightedContribution = meanAoiWeighted,
      meanExamNormalizedPercent = meanExamNorm,
      meanExamWeightedContribution = meanExamWeighted,
      overallWeightedPercent = overallPercent,
      overallNcdcOutOf3 = overallOutOf3,
      competencyLevel = compLevel,
      primaryDivision = primaryDivision,
      overallGradeLabel = overallLabel,
      overallRemark = overallRemark,
      subjectGrades = weightedGrades,
      assessedSubjectsCount = weightedGrades.size
    )
  }

  fun calculateMultiTermBarData(
    student: Student,
    assessments: List<Assessment>,
    subjects: List<Subject>,
    year: Int,
    aoiWeightPercent: Float = DEFAULT_AOI_WEIGHT_PERCENT,
    examWeightPercent: Float = DEFAULT_EXAM_WEIGHT_PERCENT,
    config: CurriculumGradingConfig = CurriculumGradingConfig()
  ): List<TermBarChartPoint> {
    return AcademicTerm.entries.map { term ->
      val result = calculateStudentTermResult(
        student = student,
        assessments = assessments,
        subjects = subjects,
        term = term,
        year = year,
        aoiWeightPercent = aoiWeightPercent,
        examWeightPercent = examWeightPercent,
        config = config
      )
      TermBarChartPoint(
        term = term,
        year = year,
        hasData = result.assessedSubjectsCount > 0,
        aoiContribution20 = result.meanAoiWeightedContribution,
        examContribution80 = result.meanExamWeightedContribution,
        totalWeightedPercent = result.overallWeightedPercent,
        gradeLabel = result.overallGradeLabel,
        assessedSubjectsCount = result.assessedSubjectsCount
      )
    }
  }

  /**
   * Merges dedicated Room `Assessment` records with legacy `AoIRecord` and `ExamRecord` entries
   * for a student so live marks entered in any screen are reflected in the 20/80 calculator and chart.
   */
  fun mergeAssessmentsAndLegacyRecords(
    student: Student,
    assessments: List<Assessment>,
    aoiRecords: List<AoIRecord>,
    examRecords: List<ExamRecord>
  ): List<Assessment> {
    val curriculum = when (student.schoolLevel) {
      SchoolLevel.PRIMARY.name -> "PRIMARY"
      SchoolLevel.SECONDARY.name -> "LOWER_SECONDARY"
      else -> student.schoolLevel
    }

    val byKey = linkedMapOf<Triple<Long, String, Int>, Assessment>()
    assessments
      .filter { it.studentId == student.id }
      .forEach { a -> byKey[Triple(a.subjectId, a.term, a.year)] = a }

    val studentAois = aoiRecords.filter { it.studentId == student.id }
    val studentExams = examRecords.filter { it.studentId == student.id }

    val legacyKeys = (
      studentAois.map { Triple(it.subjectId, it.term, it.year) } +
        studentExams.map { Triple(it.subjectId, it.term, it.year) }
      ).distinct()

    legacyKeys.forEach { key ->
      val (subjectId, term, year) = key
      val matchingAois = studentAois.filter { it.subjectId == subjectId && it.term == term && it.year == year }
      val matchingExams = studentExams.filter { it.subjectId == subjectId && it.term == term && it.year == year }

      val legacyAoiAvg = if (matchingAois.isNotEmpty()) matchingAois.map { it.scoreOutOf3 }.average().toFloat() else null
      val legacyExam = matchingExams.firstOrNull { it.examType == "EOT" }?.marksObtained
        ?: matchingExams.firstOrNull()?.marksObtained

      val existing = byKey[key]
      if (existing == null) {
        byKey[key] = Assessment(
          studentId = student.id,
          subjectId = subjectId,
          curriculumLevel = curriculum,
          term = term,
          year = year,
          aoiScore = legacyAoiAvg,
          aoiMaxScore = 3.0f,
          endOfTermExamScore = legacyExam,
          examMaxScore = 100f,
          topicTitle = matchingAois.lastOrNull()?.topicTitle ?: "",
          genericSkill = matchingAois.lastOrNull()?.genericSkill ?: "",
          teacherRemarks = matchingAois.lastOrNull()?.teacherRemarks ?: ""
        )
      } else {
        byKey[key] = existing.copy(
          aoiScore = existing.aoiScore ?: legacyAoiAvg,
          endOfTermExamScore = existing.endOfTermExamScore ?: legacyExam
        )
      }
    }

    return byKey.values.toList()
  }
}
