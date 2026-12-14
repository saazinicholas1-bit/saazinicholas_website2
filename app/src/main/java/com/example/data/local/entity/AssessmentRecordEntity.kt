package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room Entity representing an academic assessment record for a learner.
 * Supports:
 * 1. Lower Secondary (S.1 - S.4) New Competency-Based Curriculum:
 *    - 20% Formative Activities of Integration (AoI) evaluated on NCDC 1.0 to 3.0 rubric scale
 *    - 80% Summative End of Term (EoT) Examinations evaluated out of 100%
 * 2. Primary Curriculum (P.1 - P.7) Continuous and UNEB PLE Assessments
 * 3. Upper Secondary (S.5 - S.6) A'Level Principal & Subsidiary Examination Papers
 */
@Entity(
    tableName = "academic_assessment_records",
    foreignKeys = [
        ForeignKey(
            entity = LearnerEntity::class,
            parentColumns = ["id"],
            childColumns = ["learnerId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["learnerId"]),
        Index(value = ["subjectId"]),
        Index(value = ["learnerId", "subjectId", "academicYear", "term"]),
        Index(value = ["assessmentType"]),
        Index(value = ["academicYear", "term"])
    ]
)
data class AssessmentRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // Foreign Key referencing LearnerEntity(id)
    val learnerId: Long,

    // Foreign Key referencing SubjectEntity(id)
    val subjectId: Long,

    // Academic Year (e.g. 2026)
    val academicYear: Int = 2026,

    // Academic Term: "TERM_1", "TERM_2", "TERM_3"
    val term: String,

    // Assessment Type: "FORMATIVE_AOI", "SUMMATIVE_EOT", "CONTINUOUS_ASSESSMENT", "BOT", "MOT", "MOCK"
    val assessmentType: String,

    // Formative task or Exam title (e.g. "Linear Optimization in Local Poultry Farming", "Paper 1 Mid-Term")
    val topicTitle: String = "",

    // Raw score obtained by the learner
    val rawScore: Double = 0.0,

    // Maximum attainable score for this assessment (e.g. 3.0 for AoI or 100.0 for standard exam)
    val maxScore: Double = 100.0,

    // Normalized percentage score (0.0 to 100.0%)
    val percentageScore: Double = if (maxScore > 0) (rawScore / maxScore) * 100.0 else 0.0,

    // Lower Secondary Formative AoI Competency Score (1.0 to 3.0 scale per NCDC rubric)
    val competencyScore: Double? = null,

    // Formative descriptor: "Outstanding (Level 3)", "Moderate (Level 2)", "Basic (Level 1)"
    val descriptor: String = "",

    // Generic skill observed: "Critical Thinking", "Problem Solving", "Collaboration", "Communication", "ICT", "Creativity"
    val genericSkill: String = "",

    // Weighting percentage for overall composite computation:
    // Formative AoI = 20.0%, Summative EoT = 80.0%
    val weightingPercent: Double = 20.0,

    // Actual contribution to the composite mark (e.g. (percentageScore * weightingPercent) / 100.0)
    val weightedContribution: Double = (percentageScore * weightingPercent) / 100.0,

    // Formative constructive comments by the teacher
    val teacherRemarks: String = "",

    // Staff ID of the assessing teacher
    val teacherStaffId: String = "",

    // UNEB Continuous Assessment e-Portal Status: "PENDING", "VERIFIED", "SUBMITTED"
    val unebStatus: String = "PENDING",

    val recordedAtMillis: Long = System.currentTimeMillis()
)
