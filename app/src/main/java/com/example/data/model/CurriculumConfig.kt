package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

data class ConfigValidationResult(
  val isValid: Boolean,
  val errors: List<String> = emptyList()
)

@Entity(tableName = "curriculum_grading_config")
data class CurriculumGradingConfig(
  @PrimaryKey val id: Int = 1,

  // New Lower Secondary Curriculum (NCDC) Component Weightings (must total 100%)
  val secondaryAoiWeightPercent: Float = 20f,
  val secondaryExamWeightPercent: Float = 80f,
  val secondaryProjectWeightPercent: Float = 0f,

  // Lower Secondary Competency Scale Cutoffs (on 0.0 - 3.0 scale)
  val secondaryLevel3MinScore: Float = 2.5f,
  val secondaryLevel2MinScore: Float = 1.5f,
  val secondaryLevel3Label: String = "Level 3: Outstanding",
  val secondaryLevel2Label: String = "Level 2: Moderate",
  val secondaryLevel1Label: String = "Level 1: Basic",
  val secondaryPassThresholdPercent: Float = 50f,

  // Primary Curriculum Assessment Weightings (BOT + MOT + EOT must total 100%)
  val primaryBotWeightPercent: Float = 15f,
  val primaryMotWeightPercent: Float = 15f,
  val primaryEotWeightPercent: Float = 70f,

  // Primary UNEB-Style Grading Scale Cutoffs (minimum % required for each grade)
  val primaryD1Min: Float = 90f,
  val primaryD2Min: Float = 80f,
  val primaryC3Min: Float = 70f,
  val primaryC4Min: Float = 60f,
  val primaryC5Min: Float = 55f,
  val primaryC6Min: Float = 50f,
  val primaryP7Min: Float = 45f,
  val primaryP8Min: Float = 40f,
  val primaryPassThresholdPercent: Float = 50f,

  // Audit metadata
  val presetName: String = "MoES / NCDC Standard",
  val updatedBy: String = "System Default",
  val updatedAtMillis: Long = 0L
) {
  val secondaryWeightTotal: Float
    get() = secondaryAoiWeightPercent + secondaryExamWeightPercent + secondaryProjectWeightPercent

  val primaryWeightTotal: Float
    get() = primaryBotWeightPercent + primaryMotWeightPercent + primaryEotWeightPercent

  val secondaryLevel3MinPercent: Float
    get() = (secondaryLevel3MinScore / 3.0f) * 100f

  val secondaryLevel2MinPercent: Float
    get() = (secondaryLevel2MinScore / 3.0f) * 100f

  fun validate(): ConfigValidationResult {
    val errors = mutableListOf<String>()

    if (secondaryAoiWeightPercent < 0f || secondaryExamWeightPercent < 0f || secondaryProjectWeightPercent < 0f) {
      errors.add("Lower Secondary weightings cannot be negative.")
    }
    if (kotlin.math.abs(secondaryWeightTotal - 100f) > 0.1f) {
      errors.add("Lower Secondary weightings (AoI + Exam + Project) must total 100% (currently ${secondaryWeightTotal.toInt()}%).")
    }
    if (secondaryLevel3MinScore > 3.0f || secondaryLevel3MinScore <= secondaryLevel2MinScore) {
      errors.add("Level 3 minimum score must be greater than Level 2 minimum and at most 3.0.")
    }
    if (secondaryLevel2MinScore <= 0f) {
      errors.add("Level 2 minimum score must be greater than 0.0.")
    }

    if (primaryBotWeightPercent < 0f || primaryMotWeightPercent < 0f || primaryEotWeightPercent < 0f) {
      errors.add("Primary BOT, MOT, and EOT weightings cannot be negative.")
    }
    if (kotlin.math.abs(primaryWeightTotal - 100f) > 0.1f) {
      errors.add("Primary weightings (BOT + MOT + EOT) must total 100% (currently ${primaryWeightTotal.toInt()}%).")
    }

    val cutoffs = listOf(
      "D1" to primaryD1Min,
      "D2" to primaryD2Min,
      "C3" to primaryC3Min,
      "C4" to primaryC4Min,
      "C5" to primaryC5Min,
      "C6" to primaryC6Min,
      "P7" to primaryP7Min,
      "P8" to primaryP8Min
    )
    if (primaryD1Min > 100f || primaryP8Min < 1f) {
      errors.add("Primary grading cutoffs must stay between 1% and 100%.")
    }
    for (i in 0 until cutoffs.lastIndex) {
      val (upperName, upperVal) = cutoffs[i]
      val (lowerName, lowerVal) = cutoffs[i + 1]
      if (upperVal <= lowerVal) {
        errors.add("Primary cutoff $upperName (${upperVal.toInt()}%) must be strictly higher than $lowerName (${lowerVal.toInt()}%).")
        break
      }
    }

    return ConfigValidationResult(isValid = errors.isEmpty(), errors = errors)
  }

  fun competencyLevelForOutOf3(scoreOutOf3: Float): CompetencyLevel {
    return when {
      scoreOutOf3 >= secondaryLevel3MinScore -> CompetencyLevel.OUTSTANDING
      scoreOutOf3 >= secondaryLevel2MinScore -> CompetencyLevel.MODERATE
      else -> CompetencyLevel.BASIC
    }
  }

  fun competencyDisplayLabel(level: CompetencyLevel): String {
    return when (level) {
      CompetencyLevel.OUTSTANDING -> secondaryLevel3Label.ifBlank { level.descriptor }
      CompetencyLevel.MODERATE -> secondaryLevel2Label.ifBlank { level.descriptor }
      CompetencyLevel.BASIC -> secondaryLevel1Label.ifBlank { level.descriptor }
    }
  }

  fun computePrimaryWeightedScore(
    botScore: Float?,
    motScore: Float?,
    eotScore: Float?
  ): Float? {
    val parts = mutableListOf<Pair<Float, Float>>()
    if (botScore != null) parts.add(botScore.coerceIn(0f, 100f) to primaryBotWeightPercent)
    if (motScore != null) parts.add(motScore.coerceIn(0f, 100f) to primaryMotWeightPercent)
    if (eotScore != null) parts.add(eotScore.coerceIn(0f, 100f) to primaryEotWeightPercent)

    if (parts.isEmpty()) return null
    val activeWeightSum = parts.sumOf { it.second.toDouble() }.toFloat()
    return if (activeWeightSum > 0f) {
      val weightedSum = parts.sumOf { (score, weight) -> (score * weight).toDouble() }.toFloat()
      (weightedSum / activeWeightSum).coerceIn(0f, 100f)
    } else {
      (eotScore ?: motScore ?: botScore)?.coerceIn(0f, 100f)
    }
  }

  fun primaryGradeForScore(scorePercent: Float): UgandaCurriculumHelper.PrimarySubjectGrade {
    return when {
      scorePercent >= primaryD1Min -> UgandaCurriculumHelper.PrimarySubjectGrade("D1", 1, "Distinction (Exceptional)")
      scorePercent >= primaryD2Min -> UgandaCurriculumHelper.PrimarySubjectGrade("D2", 2, "Distinction (Very Good)")
      scorePercent >= primaryC3Min -> UgandaCurriculumHelper.PrimarySubjectGrade("C3", 3, "Credit (Good)")
      scorePercent >= primaryC4Min -> UgandaCurriculumHelper.PrimarySubjectGrade("C4", 4, "Credit (Commendable)")
      scorePercent >= primaryC5Min -> UgandaCurriculumHelper.PrimarySubjectGrade("C5", 5, "Credit (Moderate)")
      scorePercent >= primaryC6Min -> UgandaCurriculumHelper.PrimarySubjectGrade("C6", 6, "Credit (Fair)")
      scorePercent >= primaryP7Min -> UgandaCurriculumHelper.PrimarySubjectGrade("P7", 7, "Pass (Basic)")
      scorePercent >= primaryP8Min -> UgandaCurriculumHelper.PrimarySubjectGrade("P8", 8, "Pass (Minimum)")
      else -> UgandaCurriculumHelper.PrimarySubjectGrade("F9", 9, "Fail (Remedial Required)")
    }
  }

  val secondaryWeightSummary: String
    get() = if (secondaryProjectWeightPercent > 0f) {
      "${secondaryAoiWeightPercent.toInt()}% AoI + ${secondaryExamWeightPercent.toInt()}% Exam + ${secondaryProjectWeightPercent.toInt()}% Project"
    } else {
      "${secondaryAoiWeightPercent.toInt()}% AoI + ${secondaryExamWeightPercent.toInt()}% Exams"
    }

  val primaryWeightSummary: String
    get() = "${primaryBotWeightPercent.toInt()}% BOT + ${primaryMotWeightPercent.toInt()}% MOT + ${primaryEotWeightPercent.toInt()}% EOT"
}

object CurriculumConfigPresets {
  val MOES_STANDARD = CurriculumGradingConfig(
    id = 1,
    secondaryAoiWeightPercent = 20f,
    secondaryExamWeightPercent = 80f,
    secondaryProjectWeightPercent = 0f,
    secondaryLevel3MinScore = 2.5f,
    secondaryLevel2MinScore = 1.5f,
    secondaryPassThresholdPercent = 50f,
    primaryBotWeightPercent = 15f,
    primaryMotWeightPercent = 15f,
    primaryEotWeightPercent = 70f,
    primaryD1Min = 90f,
    primaryD2Min = 80f,
    primaryC3Min = 70f,
    primaryC4Min = 60f,
    primaryC5Min = 55f,
    primaryC6Min = 50f,
    primaryP7Min = 45f,
    primaryP8Min = 40f,
    primaryPassThresholdPercent = 50f,
    presetName = "MoES / NCDC Standard (20/80)"
  )

  val CONTINUOUS_FOCUS = CurriculumGradingConfig(
    id = 1,
    secondaryAoiWeightPercent = 30f,
    secondaryExamWeightPercent = 70f,
    secondaryProjectWeightPercent = 0f,
    secondaryLevel3MinScore = 2.4f,
    secondaryLevel2MinScore = 1.4f,
    secondaryPassThresholdPercent = 50f,
    primaryBotWeightPercent = 20f,
    primaryMotWeightPercent = 20f,
    primaryEotWeightPercent = 60f,
    primaryD1Min = 88f,
    primaryD2Min = 78f,
    primaryC3Min = 68f,
    primaryC4Min = 58f,
    primaryC5Min = 53f,
    primaryC6Min = 48f,
    primaryP7Min = 43f,
    primaryP8Min = 38f,
    primaryPassThresholdPercent = 48f,
    presetName = "Continuous Assessment Focus (30/70)"
  )

  val PROJECT_BLENDED = CurriculumGradingConfig(
    id = 1,
    secondaryAoiWeightPercent = 20f,
    secondaryExamWeightPercent = 70f,
    secondaryProjectWeightPercent = 10f,
    secondaryLevel3MinScore = 2.5f,
    secondaryLevel2MinScore = 1.5f,
    secondaryPassThresholdPercent = 50f,
    primaryBotWeightPercent = 10f,
    primaryMotWeightPercent = 20f,
    primaryEotWeightPercent = 70f,
    primaryD1Min = 90f,
    primaryD2Min = 80f,
    primaryC3Min = 70f,
    primaryC4Min = 60f,
    primaryC5Min = 55f,
    primaryC6Min = 50f,
    primaryP7Min = 45f,
    primaryP8Min = 40f,
    primaryPassThresholdPercent = 50f,
    presetName = "Project-Blended NCDC (20/70/10)"
  )

  val STRICT_CANDIDATE = CurriculumGradingConfig(
    id = 1,
    secondaryAoiWeightPercent = 20f,
    secondaryExamWeightPercent = 80f,
    secondaryProjectWeightPercent = 0f,
    secondaryLevel3MinScore = 2.6f,
    secondaryLevel2MinScore = 1.6f,
    secondaryPassThresholdPercent = 55f,
    primaryBotWeightPercent = 0f,
    primaryMotWeightPercent = 0f,
    primaryEotWeightPercent = 100f,
    primaryD1Min = 92f,
    primaryD2Min = 84f,
    primaryC3Min = 74f,
    primaryC4Min = 65f,
    primaryC5Min = 58f,
    primaryC6Min = 52f,
    primaryP7Min = 47f,
    primaryP8Min = 42f,
    primaryPassThresholdPercent = 52f,
    presetName = "Candidate / UNEB Strict Scale"
  )

  val ALL = listOf(MOES_STANDARD, CONTINUOUS_FOCUS, PROJECT_BLENDED, STRICT_CANDIDATE)
}
