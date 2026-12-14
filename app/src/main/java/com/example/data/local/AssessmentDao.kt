package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AoIRecord
import com.example.data.model.ExamRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface AssessmentDao {

  // ==========================================
  // AOI (ACTIVITY OF INTEGRATION) QUERIES
  // ==========================================

  @Query("SELECT * FROM aoi_records ORDER BY dateMillis DESC")
  fun getAllAoIRecords(): Flow<List<AoIRecord>>

  @Query("SELECT * FROM aoi_records WHERE studentId = :studentId AND term = :term AND year = :year")
  fun getAoIRecordsForStudent(studentId: Long, term: String, year: Int): Flow<List<AoIRecord>>

  @Query("SELECT * FROM aoi_records WHERE studentId = :studentId")
  fun getAllAoIRecordsForStudent(studentId: Long): Flow<List<AoIRecord>>

  @Query("SELECT * FROM aoi_records WHERE subjectId = :subjectId AND term = :term AND year = :year")
  fun getAoIRecordsForSubject(subjectId: Long, term: String, year: Int): Flow<List<AoIRecord>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAoIRecord(record: AoIRecord): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAoIRecords(records: List<AoIRecord>)

  @Update
  suspend fun updateAoIRecord(record: AoIRecord)

  @Delete
  suspend fun deleteAoIRecord(record: AoIRecord)

  // ==========================================
  // EXAM RECORD QUERIES
  // ==========================================

  @Query("SELECT * FROM exam_records ORDER BY dateMillis DESC")
  fun getAllExamRecords(): Flow<List<ExamRecord>>

  @Query("SELECT * FROM exam_records WHERE studentId = :studentId AND term = :term AND year = :year")
  fun getExamRecordsForStudent(studentId: Long, term: String, year: Int): Flow<List<ExamRecord>>

  @Query("SELECT * FROM exam_records WHERE studentId = :studentId")
  fun getAllExamRecordsForStudent(studentId: Long): Flow<List<ExamRecord>>

  @Query("SELECT * FROM exam_records WHERE subjectId = :subjectId AND term = :term AND year = :year")
  fun getExamRecordsForSubject(subjectId: Long, term: String, year: Int): Flow<List<ExamRecord>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertExamRecord(record: ExamRecord): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertExamRecords(records: List<ExamRecord>)

  @Update
  suspend fun updateExamRecord(record: ExamRecord)

  @Delete
  suspend fun deleteExamRecord(record: ExamRecord)
}
