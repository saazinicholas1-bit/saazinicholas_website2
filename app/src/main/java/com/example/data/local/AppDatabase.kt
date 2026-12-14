package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.AssessmentRecordDao
import com.example.data.local.dao.LearnerDao
import com.example.data.local.dao.SubjectEntityDao
import com.example.data.local.entity.AssessmentRecordEntity
import com.example.data.local.entity.LearnerEntity
import com.example.data.local.entity.SubjectEntity
import com.example.data.model.AoIPerformanceRecord
import com.example.data.model.AoIRecord
import com.example.data.model.Assessment
import com.example.data.model.CurriculumAssessmentDao
import com.example.data.model.CurriculumCompetency
import com.example.data.model.CurriculumGradingConfig
import com.example.data.model.CurriculumSubject
import com.example.data.model.ExamRecord
import com.example.data.model.Student
import com.example.data.model.Subject
import com.example.data.model.Teacher
import com.example.data.model.TermScorePublishStatus
import com.example.data.model.UserAccount
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
  entities = [
    Student::class,
    Subject::class,
    AoIRecord::class,
    ExamRecord::class,
    Teacher::class,
    UserAccount::class,
    CurriculumSubject::class,
    CurriculumCompetency::class,
    AoIPerformanceRecord::class,
    LearnerEntity::class,
    SubjectEntity::class,
    AssessmentRecordEntity::class,
    TermScorePublishStatus::class,
    CurriculumGradingConfig::class,
    Assessment::class
  ],
  version = 12,
  exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

  abstract fun studentDao(): StudentDao
  abstract fun assessmentDao(): AssessmentDao
  abstract fun unifiedAssessmentDao(): UnifiedAssessmentDao
  abstract fun teacherDao(): TeacherDao
  abstract fun userAccountDao(): UserAccountDao
  abstract fun curriculumAssessmentDao(): CurriculumAssessmentDao
  abstract fun learnerDao(): LearnerDao
  abstract fun subjectEntityDao(): SubjectEntityDao
  abstract fun assessmentRecordDao(): AssessmentRecordDao
  abstract fun termScorePublishDao(): TermScorePublishDao
  abstract fun curriculumConfigDao(): CurriculumConfigDao

  companion object {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          AppDatabase::class.java,
          "edutrack_uganda.db"
        )
          .addCallback(DatabaseCallback(scope))
          .fallbackToDestructiveMigration()
          .build()
        INSTANCE = instance
        instance
      }
    }

    private class DatabaseCallback(
      private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
      override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        INSTANCE?.let { database ->
          scope.launch(Dispatchers.IO) {
            populateDatabase(database)
          }
        }
      }

      suspend fun populateDatabase(db: AppDatabase) {
        val studentDao = db.studentDao()
        val assessmentDao = db.assessmentDao()
        val teacherDao = db.teacherDao()
        val userAccountDao = db.userAccountDao()

        studentDao.insertSubjects(SeedData.getInitialSubjects())
        studentDao.insertStudents(SeedData.getInitialStudents())
        assessmentDao.insertAoIRecords(SeedData.getInitialAoIRecords())
        assessmentDao.insertExamRecords(SeedData.getInitialExamRecords())
        db.unifiedAssessmentDao().insertAssessments(SeedData.getInitialAssessments())
        teacherDao.insertTeachers(SeedData.getInitialTeachers())
        userAccountDao.insertUsers(SeedData.getInitialUserAccounts())

        val publishDao = db.termScorePublishDao()
        publishDao.insertOrUpdatePublishStatus(
          TermScorePublishStatus(
            term = "TERM_1",
            year = 2026,
            schoolLevel = "ALL",
            isPublished = false,
            publishedBy = "",
            publishedAtMillis = 0L,
            lockReason = "Open for teacher marks entry"
          )
        )

        val academicProgressRepo = com.example.data.repository.AcademicProgressRepository(
          db.learnerDao(),
          db.subjectEntityDao(),
          db.assessmentRecordDao()
        )
        academicProgressRepo.ensureSeeded()
        db.curriculumConfigDao().upsertConfig(CurriculumGradingConfig())
      }
    }
  }
}
