package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room Entity representing a learner in the Ugandan education system.
 * Accommodates Primary (P.1 - P.7), Lower Secondary (S.1 - S.4), and Upper Secondary (S.5 - S.6).
 * Adheres to Uganda Ministry of Education and Sports (MoES) and UNEB Learner Identification Number (LIN) standards.
 */
@Entity(
    tableName = "learners",
    indices = [
        Index(value = ["lin"], unique = true),
        Index(value = ["educationLevel"]),
        Index(value = ["classLevel"]),
        Index(value = ["enrollmentStatus"])
    ]
)
data class LearnerEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // Uganda MoES Learner Identification Number (e.g. "UG-2024-8841-KATO")
    val lin: String,

    val firstName: String,
    val lastName: String,
    val otherNames: String = "",

    // Computed / cached display name
    val fullName: String = "$firstName $lastName $otherNames".trim(),

    val gender: String, // "Male" or "Female"
    val dateOfBirth: String = "", // e.g. "2009-04-12"

    // Education Level: "PRIMARY", "LOWER_SECONDARY", "UPPER_SECONDARY"
    val educationLevel: String,

    // Specific Class: "P.1" through "P.7", "S.1" through "S.4", or "S.5" - "S.6"
    val classLevel: String,

    // Class stream / section: e.g. "Stream North", "Blue", "A"
    val stream: String = "",

    // Parent / Guardian Information
    val guardianName: String = "",
    val guardianPhone: String = "",
    val guardianEmail: String = "",
    val homeAddress: String = "",

    // Enrollment & Lifecycle Status
    // Values: "ACTIVE", "WITHDRAWN", "ARCHIVED", "ALUMNI"
    val enrollmentStatus: String = "ACTIVE",
    val enrollmentDate: String = "2024-02-01",

    // Optional profile picture / avatar URI
    val photoUri: String? = null,

    // Upper Secondary (A'Level) Specifics
    val combinationCode: String = "", // e.g. "PCM/ICT", "PCB/Sub-Math", "HEG/ICT"
    val principalSubjects: String = "", // e.g. "Physics, Chemistry, Mathematics"
    val subsidiarySubjects: String = "General Paper, Subsidiary ICT", // General Paper is compulsory

    val specialNeeds: String = "None",
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)
