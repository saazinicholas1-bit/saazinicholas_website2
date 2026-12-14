package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room Entity representing a curriculum subject configured for a specific school.
 * Multi-School System Architecture:
 * - Each school administrator configures their own subjects, papers, and assessment weights.
 * - Indices guarantee school-level tenant isolation: changes by one school cannot alter another school's records.
 */
@Entity(
    tableName = "academic_subjects",
    indices = [
        Index(value = ["schoolId", "code", "educationLevel"], unique = true),
        Index(value = ["schoolId"]),
        Index(value = ["educationLevel"]),
        Index(value = ["department"])
    ]
)
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // Multi-School Tenant ID (e.g. "SCH-001" for Kampala High School)
    val schoolId: String = "SCH-001",

    // Unique Subject Code within the school (e.g. "MTC-S", "PHY-S", "ENG-P", "GP-A")
    val code: String,

    // Full Subject Name (e.g. "Mathematics", "Physics", "General Paper")
    val name: String,

    // Education Level: "PRIMARY", "LOWER_SECONDARY", "UPPER_SECONDARY"
    val educationLevel: String,

    // Department grouping: "Sciences", "Mathematics", "Languages", "Humanities", "Vocational"
    val department: String = "General",

    // Whether the subject is core/compulsory for learners at this level in this school
    val isCompulsory: Boolean = true,

    // Upper Secondary (A'Level) classification
    val isPrincipal: Boolean = false, // 3 Principal subjects for A-Level
    val isSubsidiary: Boolean = false, // Subsidiary subjects (GP is compulsory + Sub-ICT/Math)

    // Weekly timetable periods allocated per school timetable
    val periodsPerWeek: Int = 4,

    // Benchmark pass mark percentage for this subject in this school (standard 50.0%)
    val passMark: Double = 50.0,

    // Papers breakdown (e.g. "Paper 1 (Theory 60%), Paper 2 (Practical 40%)")
    val papersDescription: String = "Paper 1 (100%)",

    // Total number of papers configured for this subject
    val paperCount: Int = 1,

    // Serialized paper configurations: "P1:Theory:100:60|P2:Practical:100:40"
    val paperConfigurationsJson: String = "",

    // School Assessment Component Weights (e.g. 20% AoI + 80% EoT Exam = 100%)
    val formativeAoIWeight: Double = 20.0,
    val summativeExamWeight: Double = 80.0,
    val projectWeight: Double = 0.0,

    // NCDC Syllabus Reference code
    val ncdcSyllabusCode: String = "NCDC-2026",

    val createdAtMillis: Long = System.currentTimeMillis()
)
