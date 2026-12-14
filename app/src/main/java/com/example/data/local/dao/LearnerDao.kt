package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.local.entity.LearnerEntity
import com.example.data.local.entity.LearnerWithAssessments
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) for the learners table.
 * Provides observable Flows for UI consumption and suspend functions for CRUD operations.
 */
@Dao
interface LearnerDao {

    @Query("SELECT * FROM learners ORDER BY classLevel ASC, lastName ASC, firstName ASC")
    fun getAllLearners(): Flow<List<LearnerEntity>>

    @Query("SELECT * FROM learners WHERE enrollmentStatus = 'ACTIVE' ORDER BY classLevel ASC, lastName ASC, firstName ASC")
    fun getActiveLearners(): Flow<List<LearnerEntity>>

    @Query("SELECT * FROM learners WHERE educationLevel = :educationLevel ORDER BY classLevel ASC, lastName ASC")
    fun getLearnersByEducationLevel(educationLevel: String): Flow<List<LearnerEntity>>

    @Query("SELECT * FROM learners WHERE classLevel = :classLevel AND enrollmentStatus = 'ACTIVE' ORDER BY lastName ASC, firstName ASC")
    fun getLearnersByClass(classLevel: String): Flow<List<LearnerEntity>>

    @Query("SELECT * FROM learners WHERE id = :id LIMIT 1")
    fun getLearnerById(id: Long): Flow<LearnerEntity?>

    @Query("SELECT * FROM learners WHERE lin = :lin LIMIT 1")
    suspend fun getLearnerByLin(lin: String): LearnerEntity?

    @Query("""
        SELECT * FROM learners 
        WHERE fullName LIKE '%' || :query || '%' 
           OR lin LIKE '%' || :query || '%' 
        ORDER BY lastName ASC, firstName ASC
    """)
    fun searchLearners(query: String): Flow<List<LearnerEntity>>

    @Query("SELECT COUNT(*) FROM learners")
    fun getTotalLearnerCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM learners WHERE enrollmentStatus = 'ACTIVE'")
    fun getActiveLearnerCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLearner(learner: LearnerEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLearners(learners: List<LearnerEntity>)

    @Update
    suspend fun updateLearner(learner: LearnerEntity)

    @Delete
    suspend fun deleteLearner(learner: LearnerEntity)

    @Query("UPDATE learners SET enrollmentStatus = :status, updatedAtMillis = :timestamp WHERE id = :learnerId")
    suspend fun updateEnrollmentStatus(learnerId: Long, status: String, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE learners SET photoUri = :photoUri, updatedAtMillis = :timestamp WHERE id = :learnerId")
    suspend fun updatePhoto(learnerId: Long, photoUri: String?, timestamp: Long = System.currentTimeMillis())

    @Transaction
    @Query("SELECT * FROM learners WHERE id = :learnerId")
    fun getLearnerWithAssessments(learnerId: Long): Flow<LearnerWithAssessments?>

    @Transaction
    @Query("SELECT * FROM learners WHERE classLevel = :classLevel AND enrollmentStatus = 'ACTIVE'")
    fun getClassLearnersWithAssessments(classLevel: String): Flow<List<LearnerWithAssessments>>
}
