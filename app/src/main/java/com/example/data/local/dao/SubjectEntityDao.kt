package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.local.entity.SubjectEntity
import com.example.data.local.entity.SubjectWithAssessments
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) for the academic_subjects table.
 * Supports school-specific multi-tenant isolation.
 */
@Dao
interface SubjectEntityDao {

    @Query("SELECT * FROM academic_subjects ORDER BY educationLevel ASC, isCompulsory DESC, name ASC")
    fun getAllSubjects(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM academic_subjects WHERE schoolId = :schoolId ORDER BY educationLevel ASC, isCompulsory DESC, name ASC")
    fun getSubjectsForSchool(schoolId: String): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM academic_subjects WHERE schoolId = :schoolId AND educationLevel = :educationLevel ORDER BY isCompulsory DESC, name ASC")
    fun getSubjectsForSchoolAndLevel(schoolId: String, educationLevel: String): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM academic_subjects WHERE educationLevel = :educationLevel ORDER BY isCompulsory DESC, name ASC")
    fun getSubjectsByEducationLevel(educationLevel: String): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM academic_subjects WHERE educationLevel = :educationLevel AND isCompulsory = 1 ORDER BY name ASC")
    fun getCoreSubjectsByLevel(educationLevel: String): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM academic_subjects WHERE id = :id LIMIT 1")
    fun getSubjectById(id: Long): Flow<SubjectEntity?>

    @Query("SELECT * FROM academic_subjects WHERE schoolId = :schoolId AND code = :code AND educationLevel = :educationLevel LIMIT 1")
    suspend fun getSubjectByCodeInSchool(schoolId: String, code: String, educationLevel: String): SubjectEntity?

    @Query("SELECT * FROM academic_subjects WHERE code = :code AND educationLevel = :educationLevel LIMIT 1")
    suspend fun getSubjectByCode(code: String, educationLevel: String): SubjectEntity?

    @Query("SELECT COUNT(*) FROM academic_subjects WHERE schoolId = :schoolId")
    fun getSubjectCountForSchool(schoolId: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM academic_subjects")
    fun getTotalSubjectCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(subject: SubjectEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubjects(subjects: List<SubjectEntity>)

    @Update
    suspend fun updateSubject(subject: SubjectEntity)

    @Delete
    suspend fun deleteSubject(subject: SubjectEntity)

    @Query("DELETE FROM academic_subjects WHERE schoolId = :schoolId")
    suspend fun deleteSubjectsForSchool(schoolId: String)

    @Transaction
    @Query("SELECT * FROM academic_subjects WHERE id = :subjectId")
    fun getSubjectWithAssessments(subjectId: Long): Flow<SubjectWithAssessments?>
}
