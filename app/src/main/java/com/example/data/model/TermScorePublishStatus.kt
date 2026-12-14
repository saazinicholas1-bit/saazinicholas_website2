package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity tracking whether examination and continuous assessment (AoI) scores
 * for a specific academic term and school level have been officially published
 * and locked by school administrators against teacher edits.
 */
@Entity(
  tableName = "term_score_publish_status",
  indices = [Index(value = ["term", "year", "schoolLevel"], unique = true)]
)
data class TermScorePublishStatus(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val term: String, // "TERM_1", "TERM_2", "TERM_3"
  val year: Int = 2026,
  val schoolLevel: String = "ALL", // "ALL", "PRIMARY", "SECONDARY", "UPPER_SECONDARY"
  val isPublished: Boolean = false,
  val publishedBy: String = "",
  val publishedAtMillis: Long = 0L,
  val lockReason: String = "Official scores published by administration"
)
