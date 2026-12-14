package com.example.data.model

enum class SchoolLevel(val displayName: String, val classLevels: List<String>) {
  PRIMARY("Primary School (P.1 - P.7)", listOf("P.1", "P.2", "P.3", "P.4", "P.5", "P.6", "P.7")),
  SECONDARY("Lower Secondary (S.1 - S.4)", listOf("S.1", "S.2", "S.3", "S.4")),
  UPPER_SECONDARY("Upper Secondary (S.5 - S.6 A-Level)", listOf("S.5", "S.6"))
}

enum class AcademicTerm(val displayName: String, val shortName: String) {
  TERM_1("Term 1", "T1"),
  TERM_2("Term 2", "T2"),
  TERM_3("Term 3", "T3");

  val label: String
    get() = displayName
}

data class ALevelCombination(
  val code: String, // e.g. "PCM/ICT", "HEG/Sub-Math"
  val name: String, // e.g. "Physics, Chemistry, Mathematics with Sub-ICT"
  val category: String, // "Sciences", "Arts / Humanities", "Economics & Business"
  val principal1: String,
  val principal2: String,
  val principal3: String,
  val subsidiary1: String = "General Paper", // Compulsory for all learners in Uganda
  val subsidiary2: String // "Subsidiary ICT" or "Subsidiary Mathematics"
) {
  val summaryText: String
    get() = "$principal1, $principal2, $principal3 with $subsidiary1 & $subsidiary2"

  val offersEconomics: Boolean
    get() = principal1.equals("Economics", ignoreCase = true) ||
        principal2.equals("Economics", ignoreCase = true) ||
        principal3.equals("Economics", ignoreCase = true)

  val offersPrincipalMathematics: Boolean
    get() = principal1.equals("Mathematics", ignoreCase = true) ||
        principal2.equals("Mathematics", ignoreCase = true) ||
        principal3.equals("Mathematics", ignoreCase = true)

  /**
   * UNEB / MoES Policy Rule:
   * Learners offering Economics without Principal Mathematics must offer Subsidiary Mathematics.
   * Learners offering Economics with Principal Mathematics must offer Subsidiary ICT.
   */
  val economicsSubsidiaryPolicyNote: String
    get() = when {
      offersEconomics && !offersPrincipalMathematics ->
        "Economics without Principal Math: Requires Subsidiary Mathematics (UNEB Policy)"
      offersEconomics && offersPrincipalMathematics ->
        "Economics with Principal Math: Requires Subsidiary ICT (UNEB Policy)"
      offersPrincipalMathematics ->
        "Principal Math offered: Requires Subsidiary ICT"
      else ->
        "Subsidiary: $subsidiary2"
    }
}

object StandardALevelCombinations {
  val ALL = listOf(
    ALevelCombination(
      code = "PCM/ICT",
      name = "Physics, Chemistry, Mathematics",
      category = "Sciences",
      principal1 = "Physics",
      principal2 = "Chemistry",
      principal3 = "Mathematics",
      subsidiary1 = "General Paper",
      subsidiary2 = "Subsidiary ICT"
    ),
    ALevelCombination(
      code = "PCB/Sub-Math",
      name = "Physics, Chemistry, Biology",
      category = "Sciences",
      principal1 = "Physics",
      principal2 = "Chemistry",
      principal3 = "Biology",
      subsidiary1 = "General Paper",
      subsidiary2 = "Subsidiary Mathematics"
    ),
    ALevelCombination(
      code = "BCG/Sub-Math",
      name = "Biology, Chemistry, Geography",
      category = "Sciences",
      principal1 = "Biology",
      principal2 = "Chemistry",
      principal3 = "Geography",
      subsidiary1 = "General Paper",
      subsidiary2 = "Subsidiary Mathematics"
    ),
    ALevelCombination(
      code = "PEM/ICT",
      name = "Physics, Economics, Mathematics",
      category = "Sciences",
      principal1 = "Physics",
      principal2 = "Economics",
      principal3 = "Mathematics",
      subsidiary1 = "General Paper",
      subsidiary2 = "Subsidiary ICT"
    ),
    ALevelCombination(
      code = "MEG/ICT",
      name = "Mathematics, Economics, Geography",
      category = "Economics & Business",
      principal1 = "Mathematics",
      principal2 = "Economics",
      principal3 = "Geography",
      subsidiary1 = "General Paper",
      subsidiary2 = "Subsidiary ICT"
    ),
    // Learners offering Economics without Principal Mathematics MUST offer Subsidiary Mathematics per UNEB policy
    ALevelCombination(
      code = "HEG/Sub-Math",
      name = "History, Economics, Geography",
      category = "Arts / Humanities",
      principal1 = "History",
      principal2 = "Economics",
      principal3 = "Geography",
      subsidiary1 = "General Paper",
      subsidiary2 = "Subsidiary Mathematics"
    ),
    ALevelCombination(
      code = "HEL/Sub-Math",
      name = "History, Economics, Literature",
      category = "Arts / Humanities",
      principal1 = "History",
      principal2 = "Economics",
      principal3 = "Literature in English",
      subsidiary1 = "General Paper",
      subsidiary2 = "Subsidiary Mathematics"
    ),
    ALevelCombination(
      code = "DEG/Sub-Math",
      name = "Divinity, Economics, Geography",
      category = "Arts / Humanities",
      principal1 = "Divinity",
      principal2 = "Economics",
      principal3 = "Geography",
      subsidiary1 = "General Paper",
      subsidiary2 = "Subsidiary Mathematics"
    ),
    ALevelCombination(
      code = "LEG/Sub-Math",
      name = "Literature, Economics, Geography",
      category = "Arts / Humanities",
      principal1 = "Literature in English",
      principal2 = "Economics",
      principal3 = "Geography",
      subsidiary1 = "General Paper",
      subsidiary2 = "Subsidiary Mathematics"
    ),
    ALevelCombination(
      code = "MEA/ICT",
      name = "Mathematics, Economics, Fine Art",
      category = "Economics & Business",
      principal1 = "Mathematics",
      principal2 = "Economics",
      principal3 = "Fine Art",
      subsidiary1 = "General Paper",
      subsidiary2 = "Subsidiary ICT"
    ),
    ALevelCombination(
      code = "BAG/Sub-Math",
      name = "Biology, Agriculture, Geography",
      category = "Sciences",
      principal1 = "Biology",
      principal2 = "Agriculture",
      principal3 = "Geography",
      subsidiary1 = "General Paper",
      subsidiary2 = "Subsidiary Mathematics"
    )
  )

  fun findByCode(code: String): ALevelCombination? {
    return ALL.firstOrNull { it.code.equals(code.trim(), ignoreCase = true) }
  }

  /**
   * Evaluates mandatory subsidiary subject based on whether Economics and/or Principal Mathematics are offered:
   * - Economics without Principal Math -> "Subsidiary Mathematics"
   * - Economics with Principal Math -> "Subsidiary ICT"
   * - Principal Math offered -> "Subsidiary ICT"
   */
  fun getMandatorySubsidiarySubject(principalSubjects: List<String>): String {
    val hasEconomics = principalSubjects.any { it.contains("Economics", ignoreCase = true) }
    val hasPrincipalMath = principalSubjects.any {
      (it.contains("Mathematics", ignoreCase = true) || it.equals("MTC", ignoreCase = true)) &&
          !it.contains("Subsidiary", ignoreCase = true)
    }
    return when {
      hasEconomics && !hasPrincipalMath -> "Subsidiary Mathematics"
      hasEconomics && hasPrincipalMath -> "Subsidiary ICT"
      hasPrincipalMath -> "Subsidiary ICT"
      else -> "Subsidiary Mathematics"
    }
  }
}

enum class CompetencyLevel(
  val descriptor: String,
  val levelNumber: String,
  val minScore: Float,
  val maxScore: Float,
  val genericDescription: String
) {
  OUTSTANDING(
    descriptor = "Level 3: Outstanding",
    levelNumber = "Level 3",
    minScore = 2.5f,
    maxScore = 3.0f,
    genericDescription = "Consistently demonstrates exceptional understanding, innovation, and independent mastery."
  ),
  MODERATE(
    descriptor = "Level 2: Moderate",
    levelNumber = "Level 2",
    minScore = 1.5f,
    maxScore = 2.49f,
    genericDescription = "Demonstrates good competence and meets the core requirements with occasional guidance."
  ),
  BASIC(
    descriptor = "Level 1: Basic",
    levelNumber = "Level 1",
    minScore = 0.0f,
    maxScore = 1.49f,
    genericDescription = "Demonstrates basic awareness; requires remedial support and regular reinforcement."
  );

  companion object {
    fun fromScore(score: Float): CompetencyLevel {
      return when {
        score >= 2.5f -> OUTSTANDING
        score >= 1.5f -> MODERATE
        else -> BASIC
      }
    }
  }
}

enum class GenericSkill(val label: String) {
  CRITICAL_THINKING("Critical Thinking & Reasoning"),
  PROBLEM_SOLVING("Problem Solving & Analysis"),
  COMMUNICATION("Effective Communication"),
  COLLABORATION("Collaboration & Teamwork"),
  CREATIVITY("Creativity & Innovation"),
  ICT_PROFICIENCY("Digital & ICT Application")
}
