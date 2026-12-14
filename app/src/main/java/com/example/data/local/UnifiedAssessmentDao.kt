package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.Assessment
import kotlinx.coroutines.flow.Flow

@Dao
interface UnifiedAssessmentDao {

  @Query("SELECT * FROM assessments ORDER BY year DESC, term ASC, updatedAtMillis DESC")
  fun getAllAssessments(): Flow<List<Assessment>>

  @Query("SELECT * FROM assessments WHERE studentId = :studentId ORDER BY year ASC, term ASC, subjectId ASC")
  fun getAssessmentsForStudent(studentId: Long): Flow<List<Assessment>>

  @Query("SELECT * FROM assessments WHERE studentId = :studentId AND term = :term AND year = :year ORDER BY subjectId ASC")
  fun getAssessmentsForStudentByTerm(studentId: Long, term: String, year: Int): Flow<List<Assessment>>

  @Query("SELECT * FROM assessments WHERE curriculumLevel = :curriculumLevel ORDER BY term ASC, studentId ASC")
  fun getAssessmentsByCurriculumLevel(curriculumLevel: String): Flow<List<Assessment>>

  @Query("SELECT * FROM assessments WHERE studentId = :studentId AND subjectId = :subjectId AND term = :term AND year = :year LIMIT 1")
  suspend fun getAssessmentForStudentSubjectTerm(
    studentId: Long,
    subjectId: Long,
    term: String,
    year: Int
  ): Assessment?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAssessment(assessment: Assessment): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAssessments(assessments: List<Assessment>)

  @Update
  suspend fun updateAssessment(assessment: Assessment)

  @Delete
  suspend fun deleteAssessment(assessment: Assessment)

  @Query("DELETE FROM assessments WHERE id = :assessmentId")
  suspend fun deleteAssessmentById(assessmentId: Long)
}
