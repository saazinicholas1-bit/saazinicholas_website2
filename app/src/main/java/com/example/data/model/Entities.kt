package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "students",
  indices = [
    Index(value = ["lin"], unique = true),
    Index(value = ["schoolLevel"]),
    Index(value = ["classLevel"]),
    Index(value = ["stream"])
  ]
)
data class Student(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val lin: String, // Learner Identification Number (Uganda MoES unique ID)
  val fullName: String,
  val gender: String, // "Male" or "Female"
  val classLevel: String, // "P.1" - "P.7", "S.1" - "S.4", or "S.5" - "S.6"
  val stream: String, // e.g. "Stream A", "North", "Blue"
  val schoolLevel: String, // "PRIMARY", "SECONDARY" (Lower Secondary), or "UPPER_SECONDARY"
  val guardianName: String,
  val guardianContact: String,
  val combinationCode: String = "", // e.g. "PCM/ICT", "PCB/Sub-Math", "HEG/ICT"
  val principalSubjects: String = "", // e.g. "Physics, Chemistry, Mathematics"
  val subsidiarySubjects: String = "General Paper, Subsidiary ICT", // General Paper is compulsory for all
  val photoUri: String? = null,
  val createdAtMillis: Long = System.currentTimeMillis()
) {
  val uniqueId: String
    get() = lin

  val registrationNumber: String
    get() = lin

  val name: String
    get() = fullName

  val studentClass: String
    get() = classLevel

  val levelLabel: String
    get() = when (schoolLevel) {
      "PRIMARY" -> "Primary"
      "SECONDARY" -> "Lower Secondary"
      "UPPER_SECONDARY" -> "Upper Secondary"
      else -> schoolLevel
    }
}

@Entity(
  tableName = "subjects",
  indices = [Index(value = ["code", "schoolLevel"], unique = true)]
)
data class Subject(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val code: String,
  val name: String,
  val schoolLevel: String, // "PRIMARY", "SECONDARY", or "UPPER_SECONDARY"
  val isCore: Boolean = true,
  val isPrincipal: Boolean = false, // A-Level 3 Principle subjects
  val isSubsidiary: Boolean = false // A-Level 2 Subsidiary subjects (GP compulsory)
)

@Entity(
  tableName = "aoi_records",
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
    Index(value = ["studentId", "subjectId", "term", "year"])
  ]
)
data class AoIRecord(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val studentId: Long,
  val subjectId: Long,
  val term: String, // "TERM_1", "TERM_2", "TERM_3"
  val year: Int = 2026,
  val topicTitle: String, // e.g. "Investigating Water Purification Techniques"
  val genericSkill: String, // e.g. "Critical Thinking & Reasoning"
  val scoreOutOf3: Float, // 1.0 to 3.0 (Uganda NCDC Rubric Scale)
  val teacherRemarks: String = "",
  val dateMillis: Long = System.currentTimeMillis()
)

@Entity(
  tableName = "exam_records",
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
    Index(value = ["studentId", "subjectId", "term", "year", "examType"])
  ]
)
data class ExamRecord(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val studentId: Long,
  val subjectId: Long,
  val term: String, // "TERM_1", "TERM_2", "TERM_3"
  val year: Int = 2026,
  val examType: String, // "EOT" (End of Term), "EOY" (End of Year), "BOT" (Beginning of Term), "MOT" (Mid Term)
  val marksObtained: Float, // 0 to 100
  val totalMarks: Float = 100f,
  val dateMillis: Long = System.currentTimeMillis()
)

@Entity(
  tableName = "teachers",
  indices = [Index(value = ["staffId"], unique = true)]
)
data class Teacher(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val staffId: String, // e.g. "STF-UG-0101"
  val fullName: String,
  val email: String,
  val phone: String,
  val department: String, // "Sciences", "Mathematics", "Languages", "Humanities", "Vocational"
  val assignedSubjects: String, // e.g. "Mathematics, Physics"
  val assignedClasses: String, // e.g. "S.1, S.2"
  val qualifications: String = "B.Ed (Hons) Makerere University",
  val dateJoined: String = "Feb 2022",
  val isActive: Boolean = true
)

enum class UserRole(val displayName: String) {
  ADMIN("School Administrator"),
  TEACHER("Teacher"),
  LEARNER("Learner / Student")
}

@Entity(
  tableName = "user_accounts",
  indices = [Index(value = ["username"], unique = true)]
)
data class UserAccount(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val username: String,
  val email: String,
  val password: String,
  val role: String, // "ADMIN", "TEACHER", "LEARNER"
  val displayName: String,
  val linkedId: Long? = null, // Teacher.id or Student.id
  val securityQuestion: String = "What was your school registration PIN?",
  val securityAnswer: String = "2026"
)
