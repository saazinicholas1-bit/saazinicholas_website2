package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room Entity storing unified Assessment scores — Activity of Integration (AoI)
 * and End-of-Term Examination scores — for both Primary (P.1 - P.7) and
 * Lower Secondary (S.1 - S.4) Ugandan curricula.
 */
@Entity(
  tableName = "assessments",
  foreignKeys = [
    ForeignKey(
      entity = Student::class,
      parentColumns = ["id"],
      childColumns = ["studentId"],
      onDelete = ForeignKey.CASCADE
    ),
    ForeignKey(
      entity = Subject::class,
      parentColumns = ["id"],
      childColumns = ["subjectId"],
      onDelete = ForeignKey.CASCADE
    )
  ],
  indices = [
    Index(value = ["studentId"]),
    Index(value = ["subjectId"]),
    Index(value = ["curriculumLevel"]),
    Index(value = ["studentId", "subjectId", "term", "year"], unique = true)
  ]
)
data class Assessment(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val studentId: Long,
  val subjectId: Long,
  val curriculumLevel: String, // "PRIMARY" or "LOWER_SECONDARY" (also supports "SECONDARY"/"UPPER_SECONDARY")
  val term: String, // "TERM_1", "TERM_2", "TERM_3"
  val year: Int = 2026,
  val aoiScore: Float? = null, // Activity of Integration score (e.g. 1.0..3.0 NCDC rubric, or 0..100 for continuous assessment)
  val aoiMaxScore: Float = 3.0f, // 3.0f for Lower Secondary AoI rubric; 100.0f if entered out of 100
  val endOfTermExamScore: Float? = null, // End-of-Term exam mark (0..100)
  val examMaxScore: Float = 100f,
  val topicTitle: String = "",
  val genericSkill: String = "",
  val teacherRemarks: String = "",
  val updatedAtMillis: Long = System.currentTimeMillis()
)
