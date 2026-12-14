package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.Student
import com.example.data.model.Subject
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {

  @Query("SELECT * FROM students ORDER BY classLevel ASC, fullName ASC")
  fun getAllStudents(): Flow<List<Student>>

  @Query("SELECT * FROM students WHERE schoolLevel = :schoolLevel ORDER BY classLevel ASC, fullName ASC")
  fun getStudentsBySchoolLevel(schoolLevel: String): Flow<List<Student>>

  @Query("SELECT * FROM students WHERE classLevel = :classLevel ORDER BY fullName ASC")
  fun getStudentsByClass(classLevel: String): Flow<List<Student>>

  @Query("SELECT * FROM students WHERE schoolLevel = :schoolLevel AND classLevel = :classLevel ORDER BY fullName ASC")
  fun getStudentsByLevelAndClass(schoolLevel: String, classLevel: String): Flow<List<Student>>

  @Query(
    "SELECT * FROM students WHERE schoolLevel = :schoolLevel AND classLevel = :classLevel AND stream = :stream ORDER BY fullName ASC"
  )
  fun getStudentsByLevelClassAndStream(
    schoolLevel: String,
    classLevel: String,
    stream: String
  ): Flow<List<Student>>

  @Query("SELECT DISTINCT stream FROM students WHERE schoolLevel = :schoolLevel AND stream != '' ORDER BY stream ASC")
  fun getDistinctStreamsBySchoolLevel(schoolLevel: String): Flow<List<String>>

  @Query(
    """
    SELECT * FROM students 
    WHERE fullName LIKE '%' || :query || '%' 
       OR lin LIKE '%' || :query || '%' 
       OR classLevel LIKE '%' || :query || '%'
       OR stream LIKE '%' || :query || '%'
    ORDER BY classLevel ASC, fullName ASC
    """
  )
  fun searchStudents(query: String): Flow<List<Student>>

  @Query("SELECT * FROM students WHERE id = :id LIMIT 1")
  fun getStudentById(id: Long): Flow<Student?>

  @Query("SELECT * FROM students WHERE lin = :lin LIMIT 1")
  fun getStudentByLinFlow(lin: String): Flow<Student?>

  @Query("SELECT * FROM students WHERE lin = :lin LIMIT 1")
  suspend fun getStudentByLin(lin: String): Student?

  @Query("SELECT EXISTS(SELECT 1 FROM students WHERE lin = :lin)")
  suspend fun existsByLin(lin: String): Boolean

  @Query("SELECT COUNT(*) FROM students")
  fun getStudentCount(): Flow<Int>

  @Query("SELECT COUNT(*) FROM students WHERE schoolLevel = :schoolLevel")
  fun getStudentCountBySchoolLevel(schoolLevel: String): Flow<Int>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertStudent(student: Student): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertStudents(students: List<Student>)

  @Update
  suspend fun updateStudent(student: Student)

  @Query("UPDATE students SET photoUri = :photoUri WHERE id = :studentId")
  suspend fun updateStudentPhoto(studentId: Long, photoUri: String?)

  @Delete
  suspend fun deleteStudent(student: Student)

  @Query("DELETE FROM students WHERE id = :studentId")
  suspend fun deleteStudentById(studentId: Long)

  // Subject operations
  @Query("SELECT * FROM subjects WHERE schoolLevel = :schoolLevel ORDER BY isCore DESC, name ASC")
  fun getSubjectsBySchoolLevel(schoolLevel: String): Flow<List<Subject>>

  @Query("SELECT * FROM subjects ORDER BY schoolLevel ASC, name ASC")
  fun getAllSubjects(): Flow<List<Subject>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSubjects(subjects: List<Subject>)
}
