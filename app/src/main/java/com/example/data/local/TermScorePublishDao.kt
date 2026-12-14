package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.TermScorePublishStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface TermScorePublishDao {

  @Query("SELECT * FROM term_score_publish_status")
  fun getAllPublishStatuses(): Flow<List<TermScorePublishStatus>>

  @Query("SELECT * FROM term_score_publish_status WHERE term = :term AND year = :year AND (schoolLevel = :schoolLevel OR schoolLevel = 'ALL') LIMIT 1")
  fun getPublishStatus(term: String, year: Int, schoolLevel: String): Flow<TermScorePublishStatus?>

  @Query("SELECT * FROM term_score_publish_status WHERE term = :term AND year = :year AND (schoolLevel = :schoolLevel OR schoolLevel = 'ALL') LIMIT 1")
  suspend fun getPublishStatusDirect(term: String, year: Int, schoolLevel: String): TermScorePublishStatus?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOrUpdatePublishStatus(status: TermScorePublishStatus): Long

  @Query("UPDATE term_score_publish_status SET isPublished = :isPublished, publishedBy = :publishedBy, publishedAtMillis = :timestamp, lockReason = :reason WHERE term = :term AND year = :year AND schoolLevel = :schoolLevel")
  suspend fun updatePublishStatus(
    term: String,
    year: Int,
    schoolLevel: String,
    isPublished: Boolean,
    publishedBy: String,
    timestamp: Long,
    reason: String
  ): Int

  @Query("DELETE FROM term_score_publish_status WHERE term = :term AND year = :year AND schoolLevel = :schoolLevel")
  suspend fun deletePublishStatus(term: String, year: Int, schoolLevel: String)
}
