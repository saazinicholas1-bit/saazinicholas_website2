package com.example.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

/**
 * Composite relational data models for Room database queries.
 */

/**
 * Learner with all associated academic assessment records.
 */
data class LearnerWithAssessments(
    @Embedded
    val learner: LearnerEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "learnerId"
    )
    val assessments: List<AssessmentRecordEntity> = emptyList()
)

/**
 * Subject with all recorded assessments across learners.
 */
data class SubjectWithAssessments(
    @Embedded
    val subject: SubjectEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "subjectId"
    )
    val assessments: List<AssessmentRecordEntity> = emptyList()
)

/**
 * Assessment record with both the parent Learner and Subject populated via Room @Relation.
 */
data class AssessmentRecordWithDetails(
    @Embedded
    val assessment: AssessmentRecordEntity,

    @Relation(
        parentColumn = "learnerId",
        entityColumn = "id"
    )
    val learner: LearnerEntity,

    @Relation(
        parentColumn = "subjectId",
        entityColumn = "id"
    )
    val subject: SubjectEntity
)

/**
 * Computed subject-level academic progress for a learner combining:
 * - 20% Formative Activity of Integration (AoI)
 * - 80% Summative Examination (EoT)
 */
data class SubjectProgressBreakdown(
    val subjectId: Long,
    val subjectCode: String,
    val subjectName: String,
    val educationLevel: String,
    val aoiRawScoreOutOf3: Double,
    val aoiPercentage: Double,
    val aoiWeightedScore20: Double, // Contributes out of 20%
    val aoiCompetencyLevel: String,
    val examRawPercentage: Double,
    val examWeightedScore80: Double, // Contributes out of 80%
    val totalAggregateScore: Double, // Out of 100% (AoI 20% + Exam 80%)
    val finalGradeDescriptor: String,
    val teacherRemarks: String
)

/**
 * Full terminal report summary calculated from Room assessment records for a learner.
 */
data class LearnerTermAcademicSummary(
    val learner: LearnerEntity,
    val academicYear: Int,
    val term: String,
    val subjectBreakdowns: List<SubjectProgressBreakdown>,
    val averageAoiScoreOutOf3: Double,
    val averageExamScorePercent: Double,
    val overallCompositeScore: Double,
    val overallCompetencyDescriptor: String,
    val assessmentsRecordedCount: Int,
    val isUnebReady: Boolean
)
