package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.local.entity.AssessmentRecordEntity
import com.example.data.local.entity.AssessmentRecordWithDetails
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) for the academic_assessment_records table.
 * Handles both formative Activities of Integration (AoI) and summative examinations (EoT).
 */
@Dao
interface AssessmentRecordDao {

    @Query("SELECT * FROM academic_assessment_records ORDER BY recordedAtMillis DESC")
    fun getAllAssessmentRecords(): Flow<List<AssessmentRecordEntity>>

    @Query("SELECT * FROM academic_assessment_records WHERE learnerId = :learnerId ORDER BY recordedAtMillis DESC")
    fun getAssessmentsForLearner(learnerId: Long): Flow<List<AssessmentRecordEntity>>

    @Query("""
        SELECT * FROM academic_assessment_records 
        WHERE learnerId = :learnerId 
          AND academicYear = :year 
          AND term = :term 
        ORDER BY recordedAtMillis DESC
    """)
    fun getAssessmentsForLearnerAndTerm(learnerId: Long, year: Int, term: String): Flow<List<AssessmentRecordEntity>>

    @Query("""
        SELECT * FROM academic_assessment_records 
        WHERE learnerId = :learnerId 
          AND subjectId = :subjectId 
          AND academicYear = :year 
          AND term = :term
    """)
    fun getAssessmentsForLearnerSubjectAndTerm(
        learnerId: Long,
        subjectId: Long,
        year: Int,
        term: String
    ): Flow<List<AssessmentRecordEntity>>

    @Query("SELECT * FROM academic_assessment_records WHERE subjectId = :subjectId AND academicYear = :year AND term = :term")
    fun getAssessmentsForSubjectAndTerm(subjectId: Long, year: Int, term: String): Flow<List<AssessmentRecordEntity>>

    @Query("SELECT * FROM academic_assessment_records WHERE assessmentType = :assessmentType ORDER BY recordedAtMillis DESC")
    fun getAssessmentsByType(assessmentType: String): Flow<List<AssessmentRecordEntity>>

    @Query("SELECT * FROM academic_assessment_records WHERE academicYear = :year AND term = :term")
    fun getAssessmentsForTerm(year: Int, term: String): Flow<List<AssessmentRecordEntity>>

    @Query("SELECT * FROM academic_assessment_records WHERE id = :id LIMIT 1")
    fun getAssessmentById(id: Long): Flow<AssessmentRecordEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssessmentRecord(record: AssessmentRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssessmentRecords(records: List<AssessmentRecordEntity>)

    @Update
    suspend fun updateAssessmentRecord(record: AssessmentRecordEntity)

    @Delete
    suspend fun deleteAssessmentRecord(record: AssessmentRecordEntity)

    @Query("UPDATE academic_assessment_records SET unebStatus = :status WHERE id = :recordId")
    suspend fun updateUnebStatus(recordId: Long, status: String)

    @Query("UPDATE academic_assessment_records SET unebStatus = :status WHERE id IN (:recordIds)")
    suspend fun batchUpdateUnebStatus(recordIds: List<Long>, status: String)

    // --- Relational Queries ---
    @Transaction
    @Query("SELECT * FROM academic_assessment_records ORDER BY recordedAtMillis DESC")
    fun getAllAssessmentsWithDetails(): Flow<List<AssessmentRecordWithDetails>>

    @Transaction
    @Query("""
        SELECT * FROM academic_assessment_records 
        WHERE learnerId = :learnerId 
          AND academicYear = :year 
          AND term = :term 
        ORDER BY recordedAtMillis DESC
    """)
    fun getAssessmentsWithDetailsForLearner(
        learnerId: Long,
        year: Int,
        term: String
    ): Flow<List<AssessmentRecordWithDetails>>

    @Transaction
    @Query("SELECT * FROM academic_assessment_records WHERE id = :id LIMIT 1")
    fun getAssessmentWithDetailById(id: Long): Flow<AssessmentRecordWithDetails?>

    @Transaction
    @Query("""
        SELECT * FROM academic_assessment_records 
        WHERE assessmentType = 'FORMATIVE_AOI' 
          AND academicYear = :year 
          AND term = :term 
        ORDER BY recordedAtMillis DESC
    """)
    fun getAoIPerformancesWithDetailsForTerm(year: Int, term: String): Flow<List<AssessmentRecordWithDetails>>
}
