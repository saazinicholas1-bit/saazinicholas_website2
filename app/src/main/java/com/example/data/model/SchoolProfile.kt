package com.example.data.model

/**
 * Multi-School System Architecture.
 * Encapsulates school identity and school-specific assessment rules.
 * Guarantees strict multi-tenant isolation: one school's subjects, papers,
 * weightings, and learner records are isolated from other schools.
 */
data class SchoolProfile(
    val id: String, // Unique School Tenant ID (e.g. "SCH-001")
    val name: String, // e.g. "Kampala High School"
    val code: String, // e.g. "KHS"
    val district: String, // e.g. "Kampala"
    val centerNumber: String, // UNEB Examination Center Number (e.g. "U0048")
    val motto: String = "Education for Service",
    
    // School-Specific Assessment Rules
    val lowerSecondaryAoIWeight: Double = 20.0, // MoES standard 20%
    val lowerSecondaryExamWeight: Double = 80.0, // MoES standard 80%
    val lowerSecondaryProjectWeight: Double = 0.0, // Optional continuous project
    val primaryContinuousWeight: Double = 30.0,
    val primaryExamWeight: Double = 70.0,
    val defaultPassMark: Double = 50.0,
    val activeAcademicYear: Int = 2026,
    val activeTerm: AcademicTerm = AcademicTerm.TERM_1,
    val isMultiSchoolIsolationActive: Boolean = true
) {
  val assessmentRulesSummary: String
    get() = "Lower Secondary: ${lowerSecondaryAoIWeight.toInt()}% AoI + ${lowerSecondaryExamWeight.toInt()}% EoT Exam | Primary: ${primaryContinuousWeight.toInt()}% Continuous + ${primaryExamWeight.toInt()}% Exam"
}

object StandardSchools {
    val KAMPALA_HIGH = SchoolProfile(
        id = "SCH-001",
        name = "Kampala High School",
        code = "KHS",
        district = "Kampala Central",
        centerNumber = "U0048",
        motto = "Strive for Excellence",
        lowerSecondaryAoIWeight = 20.0,
        lowerSecondaryExamWeight = 80.0
    )

    val ST_MARYS_KISUBI = SchoolProfile(
        id = "SCH-002",
        name = "St. Mary's College Kisubi",
        code = "SMACK",
        district = "Wakiso",
        centerNumber = "U0001",
        motto = "Duc In Altum (Launch into the Deep)",
        lowerSecondaryAoIWeight = 20.0,
        lowerSecondaryExamWeight = 80.0
    )

    val MAKERERE_COLLEGE = SchoolProfile(
        id = "SCH-003",
        name = "Makerere College School",
        code = "MACOS",
        district = "Kampala North",
        centerNumber = "U0025",
        motto = "Knowledge is Power",
        lowerSecondaryAoIWeight = 25.0, // Custom school policy trial
        lowerSecondaryExamWeight = 75.0
    )

    val ALL = listOf(KAMPALA_HIGH, ST_MARYS_KISUBI, MAKERERE_COLLEGE)

    fun findById(id: String): SchoolProfile {
        return ALL.firstOrNull { it.id.equals(id.trim(), ignoreCase = true) } ?: KAMPALA_HIGH
    }
}
