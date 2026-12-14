package com.example.data.model

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * =========================================================================================
 * UGANDAN CURRICULUM ASSESSMENT ROOM DATABASE SCHEMA
 * Fully aligned with the National Curriculum Development Centre (NCDC) Lower Secondary & UNEB
 * Framework (20% Formative Activity of Integration + Competency-Based Assessment System).
 * =========================================================================================
 */

/**
 * 1. SUBJECTS TABLE (`curriculum_subjects`)
 * Represents Ugandan primary and secondary subjects with curriculum metadata.
 */
@Entity(
  tableName = "curriculum_subjects",
  indices = [
    Index(value = ["subjectCode", "schoolLevel"], unique = true),
    Index(value = ["department"])
  ]
)
data class CurriculumSubject(
  @PrimaryKey(autoGenerate = true)
  val id: Long = 0,

  val subjectCode: String, // e.g. "MTC-S", "ENG-S", "PHY-S", "BIO-S", "CHE-S", "GEO-S"
  val subjectName: String, // e.g. "Mathematics", "Physics", "English Language"
  val schoolLevel: String, // "SECONDARY" (S.1 - S.4) or "PRIMARY" (P.1 - P.7)
  val department: String, // "Sciences", "Languages", "Humanities", "Vocational"
  val isCore: Boolean = true, // Core or Elective
  val periodsPerWeek: Int = 4, // Weekly timetable allocation
  val ncdcSyllabusReference: String = "NCDC-UCE-2020", // Official syllabus reference
  val description: String = ""
)

/**
 * 2. COMPETENCIES TABLE (`curriculum_competencies`)
 * Captures specific learning outcomes and competency strands per subject/topic per NCDC guidelines.
 */
@Entity(
  tableName = "curriculum_competencies",
  foreignKeys = [
    ForeignKey(
      entity = CurriculumSubject::class,
      parentColumns = ["id"],
      childColumns = ["subjectId"],
      onDelete = ForeignKey.CASCADE
    )
  ],
  indices = [
    Index(value = ["subjectId"]),
    Index(value = ["competencyCode"], unique = true),
    Index(value = ["classLevel", "subjectId"])
  ]
)
data class CurriculumCompetency(
  @PrimaryKey(autoGenerate = true)
  val id: Long = 0,

  val subjectId: Long, // FK to curriculum_subjects
  val competencyCode: String, // e.g. "COMP-MTC-S2-T1-01"
  val classLevel: String, // "S.1", "S.2", "S.3", "S.4", "P.6", "P.7"
  val topicStrand: String, // e.g. "Linear Programming & Agricultural Optimization"
  val competencyStatement: String, // Description of expected learner ability
  val primaryGenericSkill: String, // "Critical Thinking", "Problem Solving", "Collaboration", "Communication", "ICT", "Creativity"
  val secondaryGenericSkills: String = "", // Additional generic skills developed
  val learningOutcomes: String = "", // Specific observable outputs
  val level3Descriptor: String = "Exceptional mastery, innovative application, and independent critical analysis.",
  val level2Descriptor: String = "Good competence and meets core requirements with occasional guidance.",
  val level1Descriptor: String = "Basic awareness; requires remedial assistance and continuous coaching."
)

/**
 * 3. ACTIVITY OF INTEGRATION (AoI) PERFORMANCE RECORDS TABLE (`aoi_performance_records`)
 * Records learner continuous formative assessment performance on topic-level practical integration tasks.
 * Scored on the standardized NCDC 1.0 to 3.0 rubric scale, carrying 20% weighting towards UNEB UCE.
 */
@Entity(
  tableName = "aoi_performance_records",
  foreignKeys = [
    ForeignKey(
      entity = Student::class,
      parentColumns = ["id"],
      childColumns = ["studentId"],
      onDelete = ForeignKey.CASCADE
    ),
    ForeignKey(
      entity = CurriculumSubject::class,
      parentColumns = ["id"],
      childColumns = ["subjectId"],
      onDelete = ForeignKey.CASCADE
    ),
    ForeignKey(
      entity = CurriculumCompetency::class,
      parentColumns = ["id"],
      childColumns = ["competencyId"],
      onDelete = ForeignKey.CASCADE
    )
  ],
  indices = [
    Index(value = ["studentId"]),
    Index(value = ["subjectId"]),
    Index(value = ["competencyId"]),
    Index(value = ["studentId", "subjectId", "term", "academicYear"]),
    Index(value = ["unebSubmissionStatus"])
  ]
)
data class AoIPerformanceRecord(
  @PrimaryKey(autoGenerate = true)
  val id: Long = 0,

  val studentId: Long, // FK to students table
  val subjectId: Long, // FK to curriculum_subjects table
  val competencyId: Long, // FK to curriculum_competencies table
  val term: String, // "TERM_1", "TERM_2", "TERM_3"
  val academicYear: Int = 2026,

  // AoI Task Specification
  val aoiTaskTitle: String, // e.g. "Constructing a Solar Water Dryer for Local Fish Preservation"
  val scenarioContext: String, // Real-life problem description given to the learner
  val genericSkillEvaluated: String, // Generic skill emphasized during task execution

  // Performance Evaluation & NCDC Rubric Scores
  val scoreOutOf3: Float, // Standardized 1.0 - 3.0 score (e.g. 2.8f)
  val competencyLevel: String, // "Level 3: Outstanding", "Level 2: Moderate", "Level 1: Basic"
  val aoiWeightContributionPercent: Float = 20.0f, // 20% Formative weight per MoES/NCDC policy

  // Qualitative Formative Assessment
  val teacherFormativeRemarks: String = "", // Constructive feedback for remediation or enrichment
  val assessedByTeacherStaffId: String = "", // Staff ID of the examining teacher

  // UNEB e-Portal Submission Readiness
  val unebSubmissionStatus: String = "PENDING", // "PENDING", "VERIFIED", "SUBMITTED_TO_UNEB"
  val unebSubmissionBatchId: String? = null, // Batch submission reference ID for UNEB EMIS
  val dateRecordedMillis: Long = System.currentTimeMillis()
)

/**
 * =========================================================================================
 * ROOM RELATIONAL MODELS & COMPOSITE QUERY DATA CLASSES
 * =========================================================================================
 */

/**
 * Subject with all associated NCDC curriculum competencies.
 */
data class SubjectWithCompetencies(
  @Embedded
  val subject: CurriculumSubject,

  @Relation(
    parentColumn = "id",
    entityColumn = "subjectId"
  )
  val competencies: List<CurriculumCompetency>
)

/**
 * Competency with all learner AoI performance records.
 */
data class CompetencyWithAoIPerformances(
  @Embedded
  val competency: CurriculumCompetency,

  @Relation(
    parentColumn = "id",
    entityColumn = "competencyId"
  )
  val performances: List<AoIPerformanceRecord>
)

/**
 * Full details of an AoI performance with embedded relations.
 */
data class AoIPerformanceFullDetail(
  @Embedded
  val performance: AoIPerformanceRecord,

  @Relation(
    parentColumn = "studentId",
    entityColumn = "id"
  )
  val student: Student,

  @Relation(
    parentColumn = "subjectId",
    entityColumn = "id"
  )
  val subject: CurriculumSubject,

  @Relation(
    parentColumn = "competencyId",
    entityColumn = "id"
  )
  val competency: CurriculumCompetency
)

/**
 * Summary DTO for UNEB continuous assessment submission rosters.
 */
data class UnebContinuousAssessmentSubmissionSummary(
  val subjectCode: String,
  val subjectName: String,
  val classLevel: String,
  val totalLearnersAssessed: Int,
  val meanAoIScoreOutOf3: Float,
  val verifiedCount: Int,
  val pendingCount: Int
)

/**
 * =========================================================================================
 * DATA ACCESS OBJECT (DAO) FOR UGANDAN CURRICULUM ASSESSMENT SCHEMA
 * =========================================================================================
 */
@Dao
interface CurriculumAssessmentDao {

  // --- Curriculum Subjects ---
  @Query("SELECT * FROM curriculum_subjects ORDER BY isCore DESC, subjectName ASC")
  fun getAllSubjects(): Flow<List<CurriculumSubject>>

  @Query("SELECT * FROM curriculum_subjects WHERE schoolLevel = :schoolLevel ORDER BY isCore DESC, subjectName ASC")
  fun getSubjectsByLevel(schoolLevel: String): Flow<List<CurriculumSubject>>

  @Query("SELECT * FROM curriculum_subjects WHERE id = :id LIMIT 1")
  fun getSubjectById(id: Long): Flow<CurriculumSubject?>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSubject(subject: CurriculumSubject): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSubjects(subjects: List<CurriculumSubject>)

  @Update
  suspend fun updateSubject(subject: CurriculumSubject)

  @Delete
  suspend fun deleteSubject(subject: CurriculumSubject)

  // --- Curriculum Competencies ---
  @Query("SELECT * FROM curriculum_competencies WHERE subjectId = :subjectId AND classLevel = :classLevel ORDER BY competencyCode ASC")
  fun getCompetenciesForSubjectAndClass(subjectId: Long, classLevel: String): Flow<List<CurriculumCompetency>>

  @Query("SELECT * FROM curriculum_competencies WHERE subjectId = :subjectId ORDER BY classLevel ASC, competencyCode ASC")
  fun getCompetenciesForSubject(subjectId: Long): Flow<List<CurriculumCompetency>>

  @Query("SELECT * FROM curriculum_competencies WHERE id = :id LIMIT 1")
  fun getCompetencyById(id: Long): Flow<CurriculumCompetency?>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCompetency(competency: CurriculumCompetency): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCompetencies(competencies: List<CurriculumCompetency>)

  @Update
  suspend fun updateCompetency(competency: CurriculumCompetency)

  @Delete
  suspend fun deleteCompetency(competency: CurriculumCompetency)

  // --- AoI Performance Records ---
  @Query("SELECT * FROM aoi_performance_records ORDER BY dateRecordedMillis DESC")
  fun getAllAoIPerformances(): Flow<List<AoIPerformanceRecord>>

  @Query("SELECT * FROM aoi_performance_records WHERE studentId = :studentId AND term = :term AND academicYear = :year ORDER BY dateRecordedMillis DESC")
  fun getAoIPerformancesForStudent(studentId: Long, term: String, year: Int): Flow<List<AoIPerformanceRecord>>

  @Query("SELECT * FROM aoi_performance_records WHERE subjectId = :subjectId AND term = :term AND academicYear = :year")
  fun getAoIPerformancesForSubject(subjectId: Long, term: String, year: Int): Flow<List<AoIPerformanceRecord>>

  @Query("SELECT * FROM aoi_performance_records WHERE competencyId = :competencyId")
  fun getAoIPerformancesForCompetency(competencyId: Long): Flow<List<AoIPerformanceRecord>>

  @Query("SELECT * FROM aoi_performance_records WHERE unebSubmissionStatus = :status")
  fun getAoIPerformancesByUnebStatus(status: String): Flow<List<AoIPerformanceRecord>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAoIPerformance(record: AoIPerformanceRecord): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAoIPerformances(records: List<AoIPerformanceRecord>)

  @Update
  suspend fun updateAoIPerformance(record: AoIPerformanceRecord)

  @Delete
  suspend fun deleteAoIPerformance(record: AoIPerformanceRecord)

  @Query("UPDATE aoi_performance_records SET unebSubmissionStatus = :newStatus, unebSubmissionBatchId = :batchId WHERE id IN (:recordIds)")
  suspend fun updateUnebSubmissionBatch(recordIds: List<Long>, newStatus: String, batchId: String)

  // --- Complex Relational Queries ---
  @Transaction
  @Query("SELECT * FROM curriculum_subjects WHERE id = :subjectId")
  fun getSubjectWithCompetencies(subjectId: Long): Flow<SubjectWithCompetencies?>

  @Transaction
  @Query("SELECT * FROM curriculum_competencies WHERE id = :competencyId")
  fun getCompetencyWithPerformances(competencyId: Long): Flow<CompetencyWithAoIPerformances?>

  @Transaction
  @Query("SELECT * FROM aoi_performance_records WHERE studentId = :studentId ORDER BY dateRecordedMillis DESC")
  fun getStudentAoIPerformancesWithDetails(studentId: Long): Flow<List<AoIPerformanceFullDetail>>
}
