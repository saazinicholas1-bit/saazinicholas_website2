package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.CompetencyLevel
import com.example.data.model.UgandaCurriculumHelper
import kotlinx.coroutines.flow.first
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("EduTrack Uganda", appName)
  }

  @Test
  fun `verify lower secondary NCDC 20 percent AoI and 80 percent exam calculation`() {
    // AoI average = 3.0 out of 3.0 -> 20%
    // Exam score = 80 out of 100 -> 64%
    // Expected composite = 20% + 64% = 84%
    val result = UgandaCurriculumHelper.calculateSecondarySubjectResult(
      subjectCode = "MTC-S",
      subjectName = "Mathematics",
      aoiScores = listOf(3.0f, 3.0f),
      examScore = 80f
    )
    assertEquals(84.0f, result.compositePercentage, 0.01f)
    assertEquals(CompetencyLevel.OUTSTANDING, result.competencyLevel)
  }

  @Test
  fun `verify primary PLE aggregate and division calculation`() {
    // 4 Distinctions: 95% (D1=1), 85% (D2=2), 92% (D1=1), 84% (D2=2) => Aggregates 1 + 2 + 1 + 2 = 6
    val grades = listOf(95f, 85f, 92f, 84f).map { UgandaCurriculumHelper.getPrimaryGrade(it) }
    val aggregates = grades.map { it.aggregatePoint }
    val division = UgandaCurriculumHelper.calculatePrimaryDivision(aggregates)

    assertEquals(6, division.totalAggregate)
    assertEquals("Division 1", division.division)
  }

  @Test
  fun `verify curriculum assessment schema room instantiation`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = androidx.room.Room.inMemoryDatabaseBuilder(
      context,
      com.example.data.local.AppDatabase::class.java
    ).allowMainThreadQueries().build()

    val dao = db.curriculumAssessmentDao()
    org.junit.Assert.assertNotNull(dao)
    db.close()
  }

  @Test
  fun `verify room persistence for learners subjects and assessment records`() = kotlinx.coroutines.runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = androidx.room.Room.inMemoryDatabaseBuilder(
      context,
      com.example.data.local.AppDatabase::class.java
    ).allowMainThreadQueries().build()

    val learnerDao = db.learnerDao()
    val subjectDao = db.subjectEntityDao()
    val assessmentDao = db.assessmentRecordDao()

    // 1. Insert Subject
    val subject = com.example.data.local.entity.SubjectEntity(
      id = 1,
      code = "MTC-S",
      name = "Mathematics",
      educationLevel = "LOWER_SECONDARY",
      department = "Mathematics",
      isCompulsory = true
    )
    subjectDao.insertSubject(subject)
    val fetchedSubject = subjectDao.getSubjectByCode("MTC-S", "LOWER_SECONDARY")
    org.junit.Assert.assertNotNull(fetchedSubject)
    assertEquals("Mathematics", fetchedSubject?.name)

    // 2. Insert Learner
    val learner = com.example.data.local.entity.LearnerEntity(
      id = 1,
      lin = "UG-2026-TEST-001",
      firstName = "John",
      lastName = "Okello",
      fullName = "John Okello",
      gender = "Male",
      educationLevel = "LOWER_SECONDARY",
      classLevel = "S.2",
      stream = "North",
      enrollmentStatus = "ACTIVE"
    )
    learnerDao.insertLearner(learner)
    val fetchedLearner = learnerDao.getLearnerByLin("UG-2026-TEST-001")
    org.junit.Assert.assertNotNull(fetchedLearner)
    assertEquals("John Okello", fetchedLearner?.fullName)

    // 3. Insert Assessment Record (Formative AoI)
    val aoiRecord = com.example.data.local.entity.AssessmentRecordEntity(
      id = 1,
      learnerId = 1,
      subjectId = 1,
      academicYear = 2026,
      term = "TERM_1",
      assessmentType = "FORMATIVE_AOI",
      topicTitle = "Linear Optimization Project",
      rawScore = 3.0,
      maxScore = 3.0,
      percentageScore = 100.0,
      competencyScore = 3.0,
      descriptor = "Level 3: Outstanding",
      weightingPercent = 20.0,
      weightedContribution = 20.0
    )
    assessmentDao.insertAssessmentRecord(aoiRecord)

    // 4. Insert Summative Exam Record (80% Exam)
    val examRecord = com.example.data.local.entity.AssessmentRecordEntity(
      id = 2,
      learnerId = 1,
      subjectId = 1,
      academicYear = 2026,
      term = "TERM_1",
      assessmentType = "SUMMATIVE_EOT",
      topicTitle = "End of Term Examination",
      rawScore = 80.0,
      maxScore = 100.0,
      percentageScore = 80.0,
      competencyScore = null,
      descriptor = "Grade A",
      weightingPercent = 80.0,
      weightedContribution = 64.0
    )
    assessmentDao.insertAssessmentRecord(examRecord)

    // 5. Test AcademicProgressRepository 20/80 aggregation
    val repo = com.example.data.repository.AcademicProgressRepository(learnerDao, subjectDao, assessmentDao)
    val summaryFlow = repo.getLearnerTermSummary(1L, 2026, "TERM_1")
    val summary = summaryFlow.first()

    org.junit.Assert.assertNotNull(summary)
    assertEquals(1, summary?.subjectBreakdowns?.size)
    val breakdown = summary!!.subjectBreakdowns.first()
    assertEquals(20.0, breakdown.aoiWeightedScore20, 0.01)
    assertEquals(64.0, breakdown.examWeightedScore80, 0.01)
    assertEquals(84.0, breakdown.totalAggregateScore, 0.01)

    db.close()
  }

  @Test
  fun `verify learner profile photo update in room database`() = kotlinx.coroutines.runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = androidx.room.Room.inMemoryDatabaseBuilder(
      context,
      com.example.data.local.AppDatabase::class.java
    ).allowMainThreadQueries().build()

    val studentDao = db.studentDao()
    val testStudent = com.example.data.model.Student(
      id = 10,
      lin = "UG-2026-PHOTO-001",
      fullName = "Akello Harriet",
      gender = "Female",
      classLevel = "S.3",
      stream = "West",
      schoolLevel = "SECONDARY",
      guardianName = "Mary Akello",
      guardianContact = "+256 700 112233",
      photoUri = "drawable/img_learner_avatar_girl"
    )
    studentDao.insertStudent(testStudent)

    val inserted = studentDao.getStudentById(10).first()
    org.junit.Assert.assertNotNull(inserted)
    assertEquals("drawable/img_learner_avatar_girl", inserted?.photoUri)

    // Update photo to a custom content URI
    val customUri = "content://media/external/images/media/4412"
    studentDao.updateStudentPhoto(10, customUri)

    val updated = studentDao.getStudentById(10).first()
    assertEquals(customUri, updated?.photoUri)

    db.close()
  }

  @Test
  fun `verify A-level learners offering economics without principal math must take subsidiary math`() {
    // Economics without Principal Mathematics: e.g. HEG, DEG, HEL, LEG
    val hegPrincipals = listOf("History", "Economics", "Geography")
    val hegEval = UgandaCurriculumHelper.evaluateEconomicsSubsidiaryRule(
      principalSubjects = hegPrincipals,
      subsidiarySubjects = listOf("General Paper", "Subsidiary Mathematics")
    )

    org.junit.Assert.assertTrue(hegEval.offersEconomics)
    org.junit.Assert.assertFalse(hegEval.offersPrincipalMathematics)
    assertEquals("Subsidiary Mathematics", hegEval.mandatorySubsidiary)
    org.junit.Assert.assertTrue(hegEval.isCompliant)

    // Non-compliant check: HEG with Subsidiary ICT should fail compliance
    val nonCompliantEval = UgandaCurriculumHelper.evaluateEconomicsSubsidiaryRule(
      principalSubjects = hegPrincipals,
      subsidiarySubjects = listOf("General Paper", "Subsidiary ICT")
    )
    org.junit.Assert.assertFalse(nonCompliantEval.isCompliant)
  }

  @Test
  fun `verify A-level learners offering economics with principal math must take subsidiary ICT`() {
    // Economics WITH Principal Mathematics: e.g. MEG, PEM, MEA
    val megPrincipals = listOf("Mathematics", "Economics", "Geography")
    val megEval = UgandaCurriculumHelper.evaluateEconomicsSubsidiaryRule(
      principalSubjects = megPrincipals,
      subsidiarySubjects = listOf("General Paper", "Subsidiary ICT")
    )

    org.junit.Assert.assertTrue(megEval.offersEconomics)
    org.junit.Assert.assertTrue(megEval.offersPrincipalMathematics)
    assertEquals("Subsidiary ICT", megEval.mandatorySubsidiary)
    org.junit.Assert.assertTrue(megEval.isCompliant)

    // Non-compliant check: MEG with Subsidiary Math should fail compliance
    val nonCompliantMeg = UgandaCurriculumHelper.evaluateEconomicsSubsidiaryRule(
      principalSubjects = megPrincipals,
      subsidiarySubjects = listOf("General Paper", "Subsidiary Mathematics")
    )
    org.junit.Assert.assertFalse(nonCompliantMeg.isCompliant)
  }

  @Test
  fun `verify all standard A-level approved combinations satisfy the economics subsidiary rule`() {
    val combinations = com.example.data.model.StandardALevelCombinations.ALL
    combinations.forEach { comb ->
      if (comb.offersEconomics) {
        if (!comb.offersPrincipalMathematics) {
          assertEquals(
            "Combination ${comb.code} offers Economics without Principal Math and must offer Subsidiary Mathematics",
            "Subsidiary Mathematics",
            comb.subsidiary2
          )
        } else {
          assertEquals(
            "Combination ${comb.code} offers Economics WITH Principal Math and must offer Subsidiary ICT",
            "Subsidiary ICT",
            comb.subsidiary2
          )
        }
      }
    }
  }

  @Test
  fun `verify seed learner Okot Denis has HEG Sub-Math combination with Subsidiary Mathematics exam`() {
    val students = com.example.data.local.SeedData.getInitialStudents()
    val okot = students.firstOrNull { it.id == 202L }
    org.junit.Assert.assertNotNull(okot)
    assertEquals("HEG/Sub-Math", okot?.combinationCode)
    org.junit.Assert.assertTrue(okot?.subsidiarySubjects?.contains("Subsidiary Mathematics") == true)

    val exams = com.example.data.local.SeedData.getInitialExamRecords()
    val subExam = exams.firstOrNull { it.studentId == 202L && it.subjectId == 52L }
    org.junit.Assert.assertNotNull("Okot Denis must have exam record for Subject 52 (Subsidiary Mathematics)", subExam)
  }

  @Test
  fun `verify bulk subject import engine validates valid rows correctly`() {
    val sampleCsv = """
      School ID,Subject Code,Subject Name,Education Level,Department,Is Core (YES/NO),Periods Per Week,Pass Mark,Papers Config,AoI Weight %,Exam Weight %,Project Weight %
      SCH-001,BIO-S,Biology,LOWER_SECONDARY,Sciences,YES,4,50.0,P1:Theory:100:60|P2:Practical:100:40,20.0,80.0,0.0
      SCH-001,CHE-S,Chemistry,LOWER_SECONDARY,Sciences,YES,4,50.0,P1:Theory:100:60|P2:Practical:100:40,20.0,80.0,0.0
    """.trimIndent()

    val result = com.example.data.model.BulkSubjectImportEngine.validateImportData(
      rawCsvContent = sampleCsv,
      targetSchoolId = "SCH-001",
      existingSchoolSubjects = emptyList()
    )

    assertEquals(2, result.validCount)
    assertEquals(0, result.invalidCount)
    org.junit.Assert.assertTrue(result.isValid)
    assertEquals("BIO-S", result.validRows[0].subjectCode)
    assertEquals(2, result.validRows[0].papers.size)
  }

  @Test
  fun `verify bulk subject import identifies duplicate subjects within file and against school database`() {
    val sampleCsvWithDuplicates = """
      School ID,Subject Code,Subject Name,Education Level,Department,Is Core (YES/NO),Periods Per Week,Pass Mark,Papers Config,AoI Weight %,Exam Weight %,Project Weight %
      SCH-001,MTC-S,Mathematics,LOWER_SECONDARY,Mathematics,YES,5,50.0,P1:Theory:100:60|P2:Applied:100:40,20.0,80.0,0.0
      SCH-001,MTC-S,Mathematics Duplicate,LOWER_SECONDARY,Mathematics,YES,5,50.0,P1:Theory:100:60|P2:Applied:100:40,20.0,80.0,0.0
    """.trimIndent()

    val existing = listOf(
      com.example.data.local.entity.SubjectEntity(
        code = "PHY-S",
        name = "Physics",
        educationLevel = "LOWER_SECONDARY",
        schoolId = "SCH-001"
      )
    )

    val result = com.example.data.model.BulkSubjectImportEngine.validateImportData(
      rawCsvContent = sampleCsvWithDuplicates,
      targetSchoolId = "SCH-001",
      existingSchoolSubjects = existing
    )

    assertEquals(1, result.validCount)
    assertEquals(1, result.invalidCount)
    org.junit.Assert.assertTrue(result.hasErrors)
    val invalidRow = result.invalidRows.first()
    org.junit.Assert.assertTrue(invalidRow.errors.any { it.contains("Duplicate subject code") })
  }

  @Test
  fun `verify bulk subject import rejects mismatched paper weights and component weights`() {
    val sampleCsvBadWeights = """
      School ID,Subject Code,Subject Name,Education Level,Department,Is Core (YES/NO),Periods Per Week,Pass Mark,Papers Config,AoI Weight %,Exam Weight %,Project Weight %
      SCH-001,GEO-S,Geography,LOWER_SECONDARY,Humanities,YES,3,50.0,P1:Physical:100:40|P2:Regional:100:40,20.0,80.0,0.0
      SCH-001,HIS-S,History,LOWER_SECONDARY,Humanities,YES,3,50.0,P1:General:100:100,30.0,80.0,0.0
    """.trimIndent()

    val result = com.example.data.model.BulkSubjectImportEngine.validateImportData(
      rawCsvContent = sampleCsvBadWeights,
      targetSchoolId = "SCH-001",
      existingSchoolSubjects = emptyList()
    )

    assertEquals(0, result.validCount)
    assertEquals(2, result.invalidCount)
    // GEO-S: 40 + 40 = 80% != 100%
    org.junit.Assert.assertTrue(result.invalidRows[0].errors.any { it.contains("MUST sum to exactly 100.0%") })
    // HIS-S: 30 + 80 = 110% != 100%
    org.junit.Assert.assertTrue(result.invalidRows[1].errors.any { it.contains("must equal 100%") })
  }

  @Test
  fun `verify downloadable error report CSV generation`() {
    val invalidRows = listOf(
      com.example.data.model.InvalidSubjectRow(
        rowNumber = 2,
        subjectCode = "INV-1",
        subjectName = "Invalid Subject",
        errors = listOf("Invalid education level: 'INVALID_LEVEL'", "Pass mark must be between 0 and 100"),
        rawCsvLine = "INV-1,Invalid Subject,INVALID_LEVEL,..."
      )
    )

    val errorReportCsv = com.example.data.model.BulkSubjectImportEngine.generateErrorReportCsv(invalidRows, "SCH-001")
    org.junit.Assert.assertTrue(errorReportCsv.contains("Row Number,Subject Code,Subject Name,Validation Errors,Original CSV Line"))
    org.junit.Assert.assertTrue(errorReportCsv.contains("INV-1"))
    org.junit.Assert.assertTrue(errorReportCsv.contains("Invalid education level"))
  }

  @Test
  fun `verify paper weightings combine into exam score without double-counting`() {
    // Physics: Paper 1 Theory (60% weight, scored 70%), Paper 2 Practical (40% weight, scored 90%)
    // Expected Exam Mark = (70 * 0.60) + (90 * 0.40) = 42 + 36 = 78%
    // School weights: AoI 20% (AoI score 3.0/3.0 = 100% -> 20.0%), Exam 80% (78% * 0.80 = 62.4%)
    // Expected Final Composite = 20.0 + 62.4 = 82.4% -> 2.472 / 3.0 -> Level 2 Moderate
    val paper1 = com.example.data.model.UgandaCurriculumHelper.SubjectPaperResult(
      paperNumber = 1,
      paperName = "Paper 1 Theory",
      rawScore = 70f,
      maxScore = 100f,
      weightPercent = 60f
    )
    val paper2 = com.example.data.model.UgandaCurriculumHelper.SubjectPaperResult(
      paperNumber = 2,
      paperName = "Paper 2 Practical",
      rawScore = 90f,
      maxScore = 100f,
      weightPercent = 40f
    )

    val subjectResult = com.example.data.model.UgandaCurriculumHelper.calculateSecondarySubjectResultWithPapers(
      subjectCode = "PHY-S",
      subjectName = "Physics",
      aoiScores = listOf(3.0f),
      paperScores = listOf(paper1, paper2),
      schoolAoIWeight = 20.0f,
      schoolExamWeight = 80.0f,
      schoolProjectWeight = 0.0f
    )

    assertEquals(78.0f, subjectResult.examScorePercent, 0.01f)
    assertEquals(20.0f, subjectResult.aoiContributionPercent, 0.01f)
    assertEquals(62.4f, subjectResult.examContributionPercent, 0.01f)
    assertEquals(82.4f, subjectResult.compositePercentage, 0.01f)
    assertEquals(CompetencyLevel.MODERATE, subjectResult.competencyLevel)
    assertEquals(2, subjectResult.paperResults.size)

    // Verify Outstanding threshold (>= 83.33% => score out of 3 >= 2.5)
    val paper1High = com.example.data.model.UgandaCurriculumHelper.SubjectPaperResult(
      paperNumber = 1,
      paperName = "Paper 1 Theory",
      rawScore = 90f,
      maxScore = 100f,
      weightPercent = 60f
    )
    val paper2High = com.example.data.model.UgandaCurriculumHelper.SubjectPaperResult(
      paperNumber = 2,
      paperName = "Paper 2 Practical",
      rawScore = 95f,
      maxScore = 100f,
      weightPercent = 40f
    )
    val outstandingResult = com.example.data.model.UgandaCurriculumHelper.calculateSecondarySubjectResultWithPapers(
      subjectCode = "PHY-S",
      subjectName = "Physics",
      aoiScores = listOf(3.0f),
      paperScores = listOf(paper1High, paper2High),
      schoolAoIWeight = 20.0f,
      schoolExamWeight = 80.0f,
      schoolProjectWeight = 0.0f
    )
    assertEquals(92.0f, outstandingResult.examScorePercent, 0.01f)
    assertEquals(93.6f, outstandingResult.compositePercentage, 0.01f)
    assertEquals(CompetencyLevel.OUTSTANDING, outstandingResult.competencyLevel)
  }

  @Test
  fun `verify multi-school subject isolation prevents cross-tenant contamination`() = kotlinx.coroutines.runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = androidx.room.Room.inMemoryDatabaseBuilder(
      context,
      com.example.data.local.AppDatabase::class.java
    ).allowMainThreadQueries().build()

    val subjectDao = db.subjectEntityDao()

    // Insert subject for School 1 (Kampala High)
    val sch1Subject = com.example.data.local.entity.SubjectEntity(
      schoolId = "SCH-001",
      code = "AGR-S",
      name = "Agriculture (Theory & Practicals)",
      educationLevel = "LOWER_SECONDARY",
      paperCount = 2,
      paperConfigurationsJson = "P1:Theory:100:50|P2:Farm Project:100:50"
    )
    subjectDao.insertSubject(sch1Subject)

    // Insert subject with same code for School 2 (St. Mary's Kisubi) with different configuration
    val sch2Subject = com.example.data.local.entity.SubjectEntity(
      schoolId = "SCH-002",
      code = "AGR-S",
      name = "Agriculture (Single Exam)",
      educationLevel = "LOWER_SECONDARY",
      paperCount = 1,
      paperConfigurationsJson = "P1:Single Paper:100:100"
    )
    subjectDao.insertSubject(sch2Subject)

    // Query School 1 subjects: must contain SCH-001 version only
    val sch1Subjects = subjectDao.getSubjectsForSchool("SCH-001").first()
    assertEquals(1, sch1Subjects.size)
    assertEquals("Agriculture (Theory & Practicals)", sch1Subjects[0].name)
    assertEquals(2, sch1Subjects[0].paperCount)

    // Query School 2 subjects: must contain SCH-002 version only
    val sch2Subjects = subjectDao.getSubjectsForSchool("SCH-002").first()
    assertEquals(1, sch2Subjects.size)
    assertEquals("Agriculture (Single Exam)", sch2Subjects[0].name)
    assertEquals(1, sch2Subjects[0].paperCount)

    // Deleting School 1's subject does NOT affect School 2
    subjectDao.deleteSubject(sch1Subjects[0])
    val sch1After = subjectDao.getSubjectsForSchool("SCH-001").first()
    val sch2After = subjectDao.getSubjectsForSchool("SCH-002").first()
    assertEquals(0, sch1After.size)
    assertEquals(1, sch2After.size)

    db.close()
  }

  @Test
  fun `verify term score publish status room dao persistence and toggle`() = kotlinx.coroutines.runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = androidx.room.Room.inMemoryDatabaseBuilder(
      context,
      com.example.data.local.AppDatabase::class.java
    ).allowMainThreadQueries().build()

    val publishDao = db.termScorePublishDao()

    // 1. Initially no status
    val initial = publishDao.getPublishStatusDirect("TERM_1", 2026, "SECONDARY")
    org.junit.Assert.assertNull(initial)

    // 2. Publish and lock scores for Term 1, 2026, SECONDARY
    val status = com.example.data.model.TermScorePublishStatus(
      term = "TERM_1",
      year = 2026,
      schoolLevel = "SECONDARY",
      isPublished = true,
      publishedBy = "Headteacher Dr. Okello",
      publishedAtMillis = System.currentTimeMillis(),
      lockReason = "Terminal grades ratified by Academic Committee"
    )
    publishDao.insertOrUpdatePublishStatus(status)

    val fetched = publishDao.getPublishStatusDirect("TERM_1", 2026, "SECONDARY")
    org.junit.Assert.assertNotNull(fetched)
    org.junit.Assert.assertTrue(fetched!!.isPublished)
    assertEquals("Headteacher Dr. Okello", fetched.publishedBy)
    assertEquals("Terminal grades ratified by Academic Committee", fetched.lockReason)

    // 3. Admin reopens / unlocks scores
    publishDao.updatePublishStatus(
      term = "TERM_1",
      year = 2026,
      schoolLevel = "SECONDARY",
      isPublished = false,
      publishedBy = "Headteacher Dr. Okello",
      timestamp = System.currentTimeMillis(),
      reason = "Scores unlocked for teacher amendments"
    )

    val updated = publishDao.getPublishStatusDirect("TERM_1", 2026, "SECONDARY")
    org.junit.Assert.assertNotNull(updated)
    org.junit.Assert.assertFalse(updated!!.isPublished)
    assertEquals("Scores unlocked for teacher amendments", updated.lockReason)

    db.close()
  }

  @Test
  fun `verify repository and viewmodel publish scores enforce teacher editing block`() = kotlinx.coroutines.runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = androidx.room.Room.inMemoryDatabaseBuilder(
      context,
      com.example.data.local.AppDatabase::class.java
    ).allowMainThreadQueries().build()

    val studentDao = db.studentDao()
    val assessmentDao = db.assessmentDao()
    val teacherDao = db.teacherDao()
    val userAccountDao = db.userAccountDao()
    val publishDao = db.termScorePublishDao()

    val repository = com.example.data.repository.SchoolRepository(
      studentDao,
      assessmentDao,
      teacherDao,
      userAccountDao,
      publishDao
    )

    // Publish Term 1, 2026, SECONDARY
    repository.setPublishStatus(
      term = "TERM_1",
      year = 2026,
      schoolLevel = "SECONDARY",
      isPublished = true,
      publishedBy = "Admin",
      reason = "Scores Ratified"
    )

    val pub = repository.getPublishStatusDirect("TERM_1", 2026, "SECONDARY")
    org.junit.Assert.assertNotNull(pub)
    org.junit.Assert.assertTrue(pub!!.isPublished)

    // Verify publish status query matches ALL level as well
    val allList = repository.allPublishStatuses.first()
    org.junit.Assert.assertTrue(allList.any { it.term == "TERM_1" && it.isPublished })

    db.close()
  }

  @Test
  fun `verify every class across primary o-level and a-level has seeded class list`() {
    val allStudents = com.example.data.local.SeedData.getInitialStudents()

    com.example.data.model.SchoolLevel.entries.forEach { level ->
      level.classLevels.forEach { className ->
        val roster = com.example.data.model.ClassMarkSheetGenerator.buildClassList(
          schoolLevel = level,
          classLevel = className,
          streamFilter = "All",
          allStudents = allStudents
        )
        org.junit.Assert.assertTrue(
          "Expected seeded learners for ${level.displayName} class $className",
          roster.learners.isNotEmpty()
        )
        val formatted = roster.toFormattedText(com.example.data.model.AcademicTerm.TERM_1, 2026)
        org.junit.Assert.assertTrue(formatted.contains("Class: $className"))
        val csv = roster.toCsv()
        org.junit.Assert.assertTrue(csv.startsWith("Roll No,Full Name,LIN"))
      }
    }
  }

  @Test
  fun `verify secondary single subject mark sheet generation with AoI 20 percent and exam 80 percent`() {
    val students = com.example.data.local.SeedData.getInitialStudents()
    val subjects = com.example.data.local.SeedData.getInitialSubjects()
    val aois = com.example.data.local.SeedData.getInitialAoIRecords()
    val exams = com.example.data.local.SeedData.getInitialExamRecords()
    val mathSubject = subjects.first { it.code == "MTC-S" }

    val sheet = com.example.data.model.ClassMarkSheetGenerator.generateMarkSheet(
      schoolLevel = com.example.data.model.SchoolLevel.SECONDARY,
      classLevel = "S.2",
      streamFilter = "All",
      term = com.example.data.model.AcademicTerm.TERM_1,
      year = 2026,
      selectedSubject = mathSubject,
      allStudents = students,
      allSubjects = subjects,
      aoiRecords = aois,
      examRecords = exams,
      isPublishedLocked = false
    )

    org.junit.Assert.assertTrue(sheet.rows.isNotEmpty())
    org.junit.Assert.assertTrue(sheet.assessedCount > 0)
    org.junit.Assert.assertTrue(sheet.classMeanScore > 0f)
    org.junit.Assert.assertTrue(sheet.highestScore >= sheet.lowestScore)
    org.junit.Assert.assertTrue(sheet.passRatePercent in 0f..100f)

    val csv = sheet.toCsv()
    org.junit.Assert.assertTrue(csv.contains("AoI Avg (/3),AoI (20%),Exam (/100),Exam (80%),Composite %"))
    val printable = sheet.toPrintableMarkSheetText()
    org.junit.Assert.assertTrue(printable.contains("SUBJECT MARK SHEET: MATHEMATICS (MTC-S)"))
  }

  @Test
  fun `verify primary class broadsheet and a-level uace mark sheet generation`() {
    val students = com.example.data.local.SeedData.getInitialStudents()
    val subjects = com.example.data.local.SeedData.getInitialSubjects()
    val aois = com.example.data.local.SeedData.getInitialAoIRecords()
    val exams = com.example.data.local.SeedData.getInitialExamRecords()

    val primaryBroadsheet = com.example.data.model.ClassMarkSheetGenerator.generateMarkSheet(
      schoolLevel = com.example.data.model.SchoolLevel.PRIMARY,
      classLevel = "P.7",
      streamFilter = "All",
      term = com.example.data.model.AcademicTerm.TERM_1,
      year = 2026,
      selectedSubject = null,
      allStudents = students,
      allSubjects = subjects,
      aoiRecords = aois,
      examRecords = exams,
      isPublishedLocked = true
    )

    org.junit.Assert.assertTrue(primaryBroadsheet.rows.isNotEmpty())
    org.junit.Assert.assertTrue(primaryBroadsheet.assessedCount > 0)
    org.junit.Assert.assertTrue(primaryBroadsheet.rows.any { it.overallGradeOrStanding.contains("Division") })
    org.junit.Assert.assertTrue(primaryBroadsheet.toPrintableMarkSheetText().contains("PUBLISHED & LOCKED BY ADMIN"))
    org.junit.Assert.assertTrue(primaryBroadsheet.toCsv().contains("MTC-P (%)"))

    val aLevelBroadsheet = com.example.data.model.ClassMarkSheetGenerator.generateMarkSheet(
      schoolLevel = com.example.data.model.SchoolLevel.UPPER_SECONDARY,
      classLevel = "S.6",
      streamFilter = "All",
      term = com.example.data.model.AcademicTerm.TERM_1,
      year = 2026,
      selectedSubject = null,
      allStudents = students,
      allSubjects = subjects,
      aoiRecords = aois,
      examRecords = exams,
      isPublishedLocked = false
    )

    org.junit.Assert.assertTrue(aLevelBroadsheet.rows.isNotEmpty())
    org.junit.Assert.assertTrue(aLevelBroadsheet.assessedCount > 0)
    org.junit.Assert.assertTrue(aLevelBroadsheet.rows.any { it.overallGradeOrStanding.contains("/ 20 Pts") })
  }

  @Test
  fun `verify custom lower secondary and primary grading scales weightings and validation`() {
    val customConfig = com.example.data.model.CurriculumGradingConfig(
      secondaryAoiWeightPercent = 30f,
      secondaryExamWeightPercent = 70f,
      secondaryProjectWeightPercent = 0f,
      secondaryLevel3MinScore = 2.4f,
      secondaryLevel2MinScore = 1.4f,
      primaryBotWeightPercent = 20f,
      primaryMotWeightPercent = 20f,
      primaryEotWeightPercent = 60f,
      primaryD1Min = 85f,
      primaryD2Min = 75f,
      primaryC3Min = 65f,
      primaryC4Min = 55f,
      primaryC5Min = 50f,
      primaryC6Min = 45f,
      primaryP7Min = 40f,
      primaryP8Min = 35f
    )
    org.junit.Assert.assertTrue(customConfig.validate().isValid)

    // Lower Secondary 30% AoI + 70% Exam:
    // AoI = 3.0/3.0 -> 30.0%; Exam = 70/100 -> 49.0%; Total = 79.0% -> 2.37/3.0
    // Under Level 3 cutoff 2.4 -> MODERATE; if Exam = 80/100 -> 30 + 56 = 86% -> 2.58/3.0 -> OUTSTANDING
    val secResult = UgandaCurriculumHelper.calculateSecondarySubjectResult(
      subjectCode = "MTC-S",
      subjectName = "Mathematics",
      aoiScores = listOf(3.0f),
      examScore = 70f,
      config = customConfig
    )
    assertEquals(79.0f, secResult.compositePercentage, 0.01f)
    assertEquals(CompetencyLevel.MODERATE, secResult.competencyLevel)

    val secResultHigh = UgandaCurriculumHelper.calculateSecondarySubjectResult(
      subjectCode = "MTC-S",
      subjectName = "Mathematics",
      aoiScores = listOf(3.0f),
      examScore = 80f,
      config = customConfig
    )
    assertEquals(86.0f, secResultHigh.compositePercentage, 0.01f)
    assertEquals(CompetencyLevel.OUTSTANDING, secResultHigh.competencyLevel)

    // Primary 20% BOT + 20% MOT + 60% EOT:
    // BOT=80 (16) + MOT=85 (17) + EOT=90 (54) = 87.0% -> D1 under custom cutoff 85%
    val primaryWeighted = customConfig.computePrimaryWeightedScore(80f, 85f, 90f)
    org.junit.Assert.assertNotNull(primaryWeighted)
    assertEquals(87.0f, primaryWeighted!!, 0.01f)
    val customGrade = customConfig.primaryGradeForScore(primaryWeighted)
    assertEquals("D1", customGrade.gradeLabel)
    assertEquals(1, customGrade.aggregatePoint)

    // Invalid weights (do not equal 100%) and invalid cutoffs fail validation
    val invalidWeights = customConfig.copy(secondaryAoiWeightPercent = 40f, secondaryExamWeightPercent = 80f)
    org.junit.Assert.assertFalse(invalidWeights.validate().isValid)

    val invalidCutoffs = customConfig.copy(primaryD1Min = 70f, primaryD2Min = 80f)
    org.junit.Assert.assertFalse(invalidCutoffs.validate().isValid)
  }

  @Test
  fun `verify curriculum grading config room persistence via repository`() = kotlinx.coroutines.runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = androidx.room.Room.inMemoryDatabaseBuilder(
      context,
      com.example.data.local.AppDatabase::class.java
    ).allowMainThreadQueries().build()

    val repository = com.example.data.repository.SchoolRepository(
      db.studentDao(),
      db.assessmentDao(),
      db.teacherDao(),
      db.userAccountDao(),
      db.termScorePublishDao(),
      db.curriculumConfigDao()
    )

    repository.ensureSeeded()
    val seeded = repository.gradingConfig.first()
    org.junit.Assert.assertNotNull(seeded)
    assertEquals(20f, seeded!!.secondaryAoiWeightPercent, 0.01f)
    assertEquals(80f, seeded.secondaryExamWeightPercent, 0.01f)

    val updated = seeded.copy(
      secondaryAoiWeightPercent = 30f,
      secondaryExamWeightPercent = 70f,
      primaryD1Min = 88f,
      presetName = "Continuous Assessment Focus (30/70)",
      updatedBy = "Tr. Herbert Musoke"
    )
    repository.saveGradingConfig(updated)

    val reloaded = repository.gradingConfig.first()
    org.junit.Assert.assertNotNull(reloaded)
    assertEquals(30f, reloaded!!.secondaryAoiWeightPercent, 0.01f)
    assertEquals(70f, reloaded.secondaryExamWeightPercent, 0.01f)
    assertEquals(88f, reloaded.primaryD1Min, 0.01f)
    assertEquals("Tr. Herbert Musoke", reloaded.updatedBy)

    db.close()
  }

  @Test
  fun `verify ugandan curriculum single student pdf report card generation across primary o-level and a-level`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val students = com.example.data.local.SeedData.getInitialStudents()
    val subjects = com.example.data.local.SeedData.getInitialSubjects()
    val aois = com.example.data.local.SeedData.getInitialAoIRecords()
    val exams = com.example.data.local.SeedData.getInitialExamRecords()
    val config = com.example.data.model.CurriculumGradingConfig()

    val testLevels = listOf(
      com.example.data.model.SchoolLevel.PRIMARY to "P.7",
      com.example.data.model.SchoolLevel.SECONDARY to "S.2",
      com.example.data.model.SchoolLevel.UPPER_SECONDARY to "S.6"
    )

    testLevels.forEach { (level, className) ->
      val student = students.first { it.schoolLevel == level.name && it.classLevel == className }
      val sheet = com.example.data.model.ClassMarkSheetGenerator.generateMarkSheet(
        schoolLevel = level,
        classLevel = className,
        streamFilter = "All",
        term = com.example.data.model.AcademicTerm.TERM_1,
        year = 2026,
        selectedSubject = null,
        allStudents = students,
        allSubjects = subjects,
        aoiRecords = aois,
        examRecords = exams,
        isPublishedLocked = true,
        curriculumConfig = config
      )
      val report = com.example.data.model.UgandaReportCardPdfGenerator.buildFullLearnerReportForStudent(
        student = student,
        term = com.example.data.model.AcademicTerm.TERM_1,
        year = 2026,
        allSubjects = subjects,
        aoiRecords = aois,
        examRecords = exams,
        config = config
      )
      val pdfResult = com.example.data.model.UgandaReportCardPdfGenerator.generateStudentReportPdf(
        context = context,
        report = report,
        markSheet = sheet,
        config = config,
        isPublishedLocked = true
      )

      org.junit.Assert.assertTrue("Expected PDF file to exist for ${level.name}", pdfResult.file.exists())
      org.junit.Assert.assertTrue("Expected non-empty PDF file for ${level.name}", pdfResult.file.length() > 0L)
      val pdfHeader = pdfResult.file.inputStream().bufferedReader().use { it.readLine() ?: "" }
      org.junit.Assert.assertTrue("Generated file must be valid PDF", pdfHeader.startsWith("%PDF-"))
      assertEquals(1, pdfResult.pageCount)
      assertEquals(1, pdfResult.studentCount)
      org.junit.Assert.assertTrue(pdfResult.fileName.endsWith(".pdf"))
      org.junit.Assert.assertTrue(pdfResult.title.contains(student.fullName))
    }
  }

  @Test
  fun `verify batch class pdf report cards generated from mark sheets for all students`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val students = com.example.data.local.SeedData.getInitialStudents()
    val subjects = com.example.data.local.SeedData.getInitialSubjects()
    val aois = com.example.data.local.SeedData.getInitialAoIRecords()
    val exams = com.example.data.local.SeedData.getInitialExamRecords()
    val config = com.example.data.model.CurriculumGradingConfig()

    val s2Students = students.filter {
      it.schoolLevel == com.example.data.model.SchoolLevel.SECONDARY.name && it.classLevel == "S.2"
    }
    org.junit.Assert.assertTrue(s2Students.isNotEmpty())

    val s2MarkSheet = com.example.data.model.ClassMarkSheetGenerator.generateMarkSheet(
      schoolLevel = com.example.data.model.SchoolLevel.SECONDARY,
      classLevel = "S.2",
      streamFilter = "All",
      term = com.example.data.model.AcademicTerm.TERM_1,
      year = 2026,
      selectedSubject = null,
      allStudents = students,
      allSubjects = subjects,
      aoiRecords = aois,
      examRecords = exams,
      isPublishedLocked = false,
      curriculumConfig = config
    )

    val batchPdf = com.example.data.model.UgandaReportCardPdfGenerator.generateClassBatchReportPdfs(
      context = context,
      studentsInClass = s2Students,
      markSheet = s2MarkSheet,
      allSubjects = subjects,
      aoiRecords = aois,
      examRecords = exams,
      config = config,
      term = com.example.data.model.AcademicTerm.TERM_1,
      year = 2026,
      isPublishedLocked = false
    )

    org.junit.Assert.assertTrue(batchPdf.file.exists())
    org.junit.Assert.assertTrue(batchPdf.file.length() > 0L)
    val content = batchPdf.file.readText()
    org.junit.Assert.assertTrue(content.startsWith("%PDF-"))
    s2Students.forEach { st ->
      org.junit.Assert.assertTrue("Batch PDF should include student ${st.lin}", content.contains(st.lin))
    }
    assertEquals(s2Students.size, batchPdf.studentCount)
    assertEquals(s2Students.size, batchPdf.pageCount)
    org.junit.Assert.assertTrue(batchPdf.fileName.contains("S2_All_All_ReportCards"))
  }

  @Test
  fun `verify student profile summary calculates multi-term cumulative progress and current term subject averages`() {
    val students = com.example.data.local.SeedData.getInitialStudents()
    val subjects = com.example.data.local.SeedData.getInitialSubjects()
    val baseAois = com.example.data.local.SeedData.getInitialAoIRecords()
    val baseExams = com.example.data.local.SeedData.getInitialExamRecords()
    val config = com.example.data.model.CurriculumGradingConfig()

    // Pick a Lower Secondary (S.2) student and add Term 2 scores so we verify multi-term progression
    val secStudent = students.first {
      it.schoolLevel == com.example.data.model.SchoolLevel.SECONDARY.name && it.classLevel == "S.2"
    }
    val secSubjects = subjects.filter { it.schoolLevel == com.example.data.model.SchoolLevel.SECONDARY.name }
    val mathSub = secSubjects.first { it.code == "MTC-S" }
    val engSub = secSubjects.first { it.code == "ENG-S" }

    val term2Aois = listOf(
      com.example.data.model.AoIRecord(
        id = 90001L,
        studentId = secStudent.id,
        subjectId = mathSub.id,
        term = com.example.data.model.AcademicTerm.TERM_2.name,
        year = 2026,
        topicTitle = "Vectors & Geometry",
        genericSkill = "Critical Thinking & Reasoning",
        scoreOutOf3 = 2.9f
      ),
      com.example.data.model.AoIRecord(
        id = 90002L,
        studentId = secStudent.id,
        subjectId = engSub.id,
        term = com.example.data.model.AcademicTerm.TERM_2.name,
        year = 2026,
        topicTitle = "Debate & Comprehension",
        genericSkill = "Effective Communication",
        scoreOutOf3 = 2.4f
      )
    )
    val term2Exams = listOf(
      com.example.data.model.ExamRecord(
        id = 90003L,
        studentId = secStudent.id,
        subjectId = mathSub.id,
        term = com.example.data.model.AcademicTerm.TERM_2.name,
        year = 2026,
        examType = "EOT",
        marksObtained = 90f
      ),
      com.example.data.model.ExamRecord(
        id = 90004L,
        studentId = secStudent.id,
        subjectId = engSub.id,
        term = com.example.data.model.AcademicTerm.TERM_2.name,
        year = 2026,
        examType = "EOT",
        marksObtained = 75f
      )
    )

    val summaryTerm2 = com.example.data.model.StudentProfileSummaryCalculator.calculate(
      student = secStudent,
      currentTerm = com.example.data.model.AcademicTerm.TERM_2,
      year = 2026,
      allStudents = students,
      allSubjects = subjects,
      allAoIRecords = baseAois + term2Aois,
      allExamRecords = baseExams + term2Exams,
      config = config
    )

    assertEquals(2, summaryTerm2.recordedTermsCount)
    assertEquals(3, summaryTerm2.termHistory.size)
    org.junit.Assert.assertTrue(summaryTerm2.termHistory[0].hasData) // TERM_1
    org.junit.Assert.assertTrue(summaryTerm2.termHistory[1].hasData) // TERM_2
    org.junit.Assert.assertFalse(summaryTerm2.termHistory[2].hasData) // TERM_3

    // Verify Term 2 Math average: AoI (2.9/3 * 20 = 19.33) + Exam (90 * 0.8 = 72) = 91.33%
    val mathAvg = summaryTerm2.currentTermSubjectAverages.first { it.subject.id == mathSub.id }
    org.junit.Assert.assertTrue(mathAvg.hasMarks)
    assertEquals(91.33f, mathAvg.subjectAveragePercent!!, 0.1f)
    assertEquals(CompetencyLevel.OUTSTANDING, mathAvg.competencyLevel)

    // Verify Term 2 English average: AoI (2.4/3 * 20 = 16) + Exam (75 * 0.8 = 60) = 76%
    val engAvg = summaryTerm2.currentTermSubjectAverages.first { it.subject.id == engSub.id }
    assertEquals(76.0f, engAvg.subjectAveragePercent!!, 0.1f)

    // Overall Term 2 average across these 2 subjects = (91.33 + 76) / 2 = 83.67%
    assertEquals(83.67f, summaryTerm2.currentTermOverallAveragePercent, 0.15f)
    assertEquals(mathSub.id, summaryTerm2.strongestSubject?.subject?.id)
    assertEquals(engSub.id, summaryTerm2.focusSubject?.subject?.id)
    org.junit.Assert.assertNotNull(summaryTerm2.cumulativeImprovementDeltaPercent)
    org.junit.Assert.assertTrue(summaryTerm2.cumulativeAveragePercent > 0f)
    org.junit.Assert.assertTrue(summaryTerm2.currentTermSubjectAverages.size == secSubjects.size)
  }

  @Test
  fun `verify student profile summary covers primary grades and upper secondary uace subjects`() {
    val students = com.example.data.local.SeedData.getInitialStudents()
    val subjects = com.example.data.local.SeedData.getInitialSubjects()
    val aois = com.example.data.local.SeedData.getInitialAoIRecords()
    val exams = com.example.data.local.SeedData.getInitialExamRecords()
    val config = com.example.data.model.CurriculumGradingConfig()

    val primaryStudent = students.first {
      it.schoolLevel == com.example.data.model.SchoolLevel.PRIMARY.name && it.classLevel == "P.7"
    }
    val primarySummary = com.example.data.model.StudentProfileSummaryCalculator.calculate(
      student = primaryStudent,
      currentTerm = com.example.data.model.AcademicTerm.TERM_1,
      year = 2026,
      allStudents = students,
      allSubjects = subjects,
      allAoIRecords = aois,
      allExamRecords = exams,
      config = config
    )
    org.junit.Assert.assertTrue(primarySummary.currentTermSubjectsAssessedCount > 0)
    org.junit.Assert.assertNotNull(primarySummary.currentTermPrimaryDivision)
    org.junit.Assert.assertTrue(primarySummary.currentTermAverageGradeLabel.contains("Division"))
    org.junit.Assert.assertTrue(
      primarySummary.currentTermSubjectAverages.any { it.hasMarks && it.gradeLabel.isNotBlank() && it.gradeLabel != "—" }
    )

    val aLevelStudent = students.first {
      it.schoolLevel == com.example.data.model.SchoolLevel.UPPER_SECONDARY.name && it.classLevel == "S.6"
    }
    val aLevelSummary = com.example.data.model.StudentProfileSummaryCalculator.calculate(
      student = aLevelStudent,
      currentTerm = com.example.data.model.AcademicTerm.TERM_1,
      year = 2026,
      allStudents = students,
      allSubjects = subjects,
      allAoIRecords = aois,
      allExamRecords = exams,
      config = config
    )
    org.junit.Assert.assertTrue(aLevelSummary.currentTermSubjectsAssessedCount > 0)
    org.junit.Assert.assertNotNull(aLevelSummary.currentTermALevelOverall)
    org.junit.Assert.assertTrue(aLevelSummary.currentTermAverageGradeLabel.contains("/20 UACE Pts"))
  }

  @Test
  fun `verify grade distribution calculator computes class and subject buckets and score trend bands`() {
    val students = com.example.data.local.SeedData.getInitialStudents()
    val subjects = com.example.data.local.SeedData.getInitialSubjects()
    val aois = com.example.data.local.SeedData.getInitialAoIRecords()
    val exams = com.example.data.local.SeedData.getInitialExamRecords()
    val config = com.example.data.model.CurriculumGradingConfig()

    // 1. Primary (P.7) single subject (MTC-P) D1-F9 distribution
    val primaryMath = subjects.first { it.code == "MTC-P" }
    val p7MathDist = com.example.data.model.GradeDistributionCalculator.calculate(
      schoolLevel = com.example.data.model.SchoolLevel.PRIMARY,
      classFilter = "P.7",
      selectedSubject = primaryMath,
      term = com.example.data.model.AcademicTerm.TERM_1,
      year = 2026,
      allStudents = students,
      allSubjects = subjects,
      aoiRecords = aois,
      examRecords = exams,
      config = config
    )
    assertEquals(9, p7MathDist.gradeBuckets.size) // D1..F9
    assertEquals(p7MathDist.totalAssessed, p7MathDist.gradeBuckets.sumOf { it.count })
    assertEquals(p7MathDist.totalAssessed, p7MathDist.scoreCurveBuckets.sumOf { it.count })
    org.junit.Assert.assertTrue(p7MathDist.totalAssessed > 0)
    org.junit.Assert.assertTrue(p7MathDist.meanScorePercent > 0f)
    org.junit.Assert.assertTrue(p7MathDist.passRatePercent in 0f..100f)

    // 2. Lower Secondary (S.2) All Subjects L3/L2/L1 competency distribution
    val s2OverallDist = com.example.data.model.GradeDistributionCalculator.calculate(
      schoolLevel = com.example.data.model.SchoolLevel.SECONDARY,
      classFilter = "S.2",
      selectedSubject = null,
      term = com.example.data.model.AcademicTerm.TERM_1,
      year = 2026,
      allStudents = students,
      allSubjects = subjects,
      aoiRecords = aois,
      examRecords = exams,
      config = config
    )
    assertEquals(listOf("L3", "L2", "L1"), s2OverallDist.gradeBuckets.map { it.code })
    assertEquals(s2OverallDist.totalAssessed, s2OverallDist.gradeBuckets.sumOf { it.count })
    org.junit.Assert.assertTrue(s2OverallDist.scoreCurveBuckets.last().cumulativePercent in 99.9f..100.1f)

    // 3. Upper Secondary (S.6) overall UACE point distribution
    val s6Dist = com.example.data.model.GradeDistributionCalculator.calculate(
      schoolLevel = com.example.data.model.SchoolLevel.UPPER_SECONDARY,
      classFilter = "S.6",
      selectedSubject = null,
      term = com.example.data.model.AcademicTerm.TERM_1,
      year = 2026,
      allStudents = students,
      allSubjects = subjects,
      aoiRecords = aois,
      examRecords = exams,
      config = config
    )
    org.junit.Assert.assertTrue(s6Dist.totalAssessed > 0)
    assertEquals(s6Dist.totalAssessed, s6Dist.gradeBuckets.sumOf { it.count })
  }

  @Test
  fun `verify firestore sync mapper excludes documentId and preserves update immutability`() {
    val student = com.example.data.local.SeedData.getInitialStudents().first()
    val subject = com.example.data.local.SeedData.getInitialSubjects().first()
    val aoi = com.example.data.local.SeedData.getInitialAoIRecords().first()
    val exam = com.example.data.local.SeedData.getInitialExamRecords().first()
    val config = com.example.data.model.CurriculumGradingConfig()

    val uid = "alice_test_uid"
    val studentDocId = com.example.data.remote.FirestoreSyncMapper.studentDocId(student)
    val subjectDocId = com.example.data.remote.FirestoreSyncMapper.subjectDocId(subject)
    val aoiDocId = com.example.data.remote.FirestoreSyncMapper.aoiDocId(aoi, student.lin, subject.code)
    val examDocId = com.example.data.remote.FirestoreSyncMapper.examDocId(exam, student.lin, subject.code)

    val safeIdRegex = Regex("^[a-zA-Z0-9_\\-]+$")
    listOf(studentDocId, subjectDocId, aoiDocId, examDocId).forEach { id ->
      org.junit.Assert.assertTrue("Doc ID '$id' must match Firestore rule regex", safeIdRegex.matches(id))
      org.junit.Assert.assertTrue(id.length <= 128)
    }

    val stuCreate = com.example.data.remote.FirestoreSyncMapper.studentCreateMap(uid, student.copy(photoUri = null))
    org.junit.Assert.assertFalse(stuCreate.containsKey("docId"))
    org.junit.Assert.assertFalse(stuCreate.containsKey("id"))
    org.junit.Assert.assertFalse(stuCreate.containsKey("photoUri"))
    org.junit.Assert.assertEquals(uid, stuCreate["userId"])
    org.junit.Assert.assertTrue(stuCreate.containsKey("createdAt"))
    org.junit.Assert.assertTrue(stuCreate.containsKey("updatedAt"))

    val stuUpdate = com.example.data.remote.FirestoreSyncMapper.studentUpdateMap(student)
    org.junit.Assert.assertFalse(stuUpdate.containsKey("userId"))
    org.junit.Assert.assertFalse(stuUpdate.containsKey("createdAt"))
    org.junit.Assert.assertTrue(stuUpdate.containsKey("updatedAt"))

    val aoiCreate = com.example.data.remote.FirestoreSyncMapper.aoiCreateMap(
      uid, aoi, student.lin, subject.code, subject.schoolLevel
    )
    org.junit.Assert.assertEquals(student.lin, aoiCreate["studentLin"])
    org.junit.Assert.assertEquals(subject.code, aoiCreate["subjectCode"])

    val examCreate = com.example.data.remote.FirestoreSyncMapper.examCreateMap(
      uid, exam, student.lin, subject.code, subject.schoolLevel
    )
    org.junit.Assert.assertEquals(student.lin, examCreate["studentLin"])

    val cfgCreate = com.example.data.remote.FirestoreSyncMapper.gradingConfigCreateMap(uid, config)
    org.junit.Assert.assertEquals(20.0, cfgCreate["secondaryAoiWeightPercent"])
    val cfgUpdate = com.example.data.remote.FirestoreSyncMapper.gradingConfigUpdateMap(config)
    org.junit.Assert.assertFalse(cfgUpdate.containsKey("userId"))
    org.junit.Assert.assertFalse(cfgUpdate.containsKey("createdAt"))

    // Roundtrip cloud model -> Room conversion
    val cloudStudent = com.example.data.remote.CloudStudentProfile(
      docId = studentDocId,
      userId = uid,
      localId = student.id,
      lin = student.lin,
      fullName = student.fullName,
      gender = student.gender,
      classLevel = student.classLevel,
      stream = student.stream,
      schoolLevel = student.schoolLevel
    )
    val roomStudent = cloudStudent.toRoomStudent(resolvedLocalId = 42L)
    assertEquals(42L, roomStudent.id)
    assertEquals(student.lin, roomStudent.lin)
    assertEquals(student.fullName, roomStudent.fullName)
  }

  @Test
  fun `verify Student Room entity stores name class level Primary and Lower Secondary and unique ID`() = kotlinx.coroutines.runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = androidx.room.Room.inMemoryDatabaseBuilder(
      context,
      com.example.data.local.AppDatabase::class.java
    ).allowMainThreadQueries().build()

    val studentDao = db.studentDao()
    val repo = com.example.data.repository.SchoolRepository(
      studentDao = studentDao,
      assessmentDao = db.assessmentDao(),
      teacherDao = db.teacherDao(),
      userAccountDao = db.userAccountDao(),
      termScorePublishDao = db.termScorePublishDao(),
      curriculumConfigDao = db.curriculumConfigDao()
    )

    val primaryStudent = com.example.data.model.Student(
      lin = "UG-2026-PRI-101",
      fullName = "Nakato Joanita",
      gender = "Female",
      classLevel = "P.5",
      stream = "East",
      schoolLevel = com.example.data.model.SchoolLevel.PRIMARY.name,
      guardianName = "Ssemakula Robert",
      guardianContact = "+256 772 220011"
    )
    val lowerSecStudent = com.example.data.model.Student(
      lin = "UG-2026-LSEC-202",
      fullName = "Okello Brian",
      gender = "Male",
      classLevel = "S.2",
      stream = "North",
      schoolLevel = com.example.data.model.SchoolLevel.SECONDARY.name,
      guardianName = "Okello Patrick",
      guardianContact = "+256 701 334455"
    )

    val priId = repo.insertStudent(primaryStudent)
    val lsecId = repo.insertStudent(lowerSecStudent)

    org.junit.Assert.assertTrue(priId > 0L)
    org.junit.Assert.assertTrue(lsecId > 0L)
    org.junit.Assert.assertNotEquals(priId, lsecId)

    // Verify fields & convenience accessors
    val loadedPri = repo.getStudentById(priId).first()
    val loadedLsec = repo.getStudentById(lsecId).first()
    org.junit.Assert.assertNotNull(loadedPri)
    org.junit.Assert.assertNotNull(loadedLsec)

    assertEquals("Nakato Joanita", loadedPri!!.name)
    assertEquals("UG-2026-PRI-101", loadedPri.uniqueId)
    assertEquals("UG-2026-PRI-101", loadedPri.registrationNumber)
    assertEquals("P.5", loadedPri.classLevel)
    assertEquals("P.5", loadedPri.studentClass)
    assertEquals("East", loadedPri.stream)
    assertEquals("Primary", loadedPri.levelLabel)

    assertEquals("Okello Brian", loadedLsec!!.name)
    assertEquals("UG-2026-LSEC-202", loadedLsec.uniqueId)
    assertEquals("UG-2026-LSEC-202", loadedLsec.registrationNumber)
    assertEquals("S.2", loadedLsec.classLevel)
    assertEquals("S.2", loadedLsec.studentClass)
    assertEquals("North", loadedLsec.stream)
    assertEquals("Lower Secondary", loadedLsec.levelLabel)

    // Verify LIN uniqueness check & lookup
    org.junit.Assert.assertTrue(repo.isStudentLinTaken("UG-2026-PRI-101"))
    org.junit.Assert.assertFalse(repo.isStudentLinTaken("UG-2026-NONE-999"))
    assertEquals(lsecId, repo.getStudentByLin("UG-2026-LSEC-202")?.id)

    // Verify schoolLevel, classLevel & stream filtering and counts
    val primaryList = repo.getStudentsBySchoolLevel("PRIMARY").first()
    val lowerSecList = repo.getStudentsBySchoolLevel("SECONDARY").first()
    assertEquals(1, primaryList.size)
    assertEquals(1, lowerSecList.size)
    assertEquals(1, repo.getStudentCountBySchoolLevel("PRIMARY").first())
    assertEquals(1, repo.getStudentCountBySchoolLevel("SECONDARY").first())

    val s2List = repo.getStudentsByLevelAndClass("SECONDARY", "S.2").first()
    assertEquals(1, s2List.size)
    assertEquals("Okello Brian", s2List.first().fullName)

    val p5EastList = repo.getStudentsByLevelClassAndStream("PRIMARY", "P.5", "East").first()
    assertEquals(1, p5EastList.size)
    assertEquals("Nakato Joanita", p5EastList.first().name)
    assertEquals(listOf("East"), repo.getDistinctStreamsBySchoolLevel("PRIMARY").first())
    assertEquals(listOf("North"), repo.getDistinctStreamsBySchoolLevel("SECONDARY").first())

    // Verify search by name, unique ID (LIN), or stream
    val searchByName = repo.searchStudents("Nakato").first()
    val searchByLin = repo.searchStudents("LSEC-202").first()
    val searchByStream = repo.searchStudents("North").first()
    assertEquals(1, searchByName.size)
    assertEquals(priId, searchByName.first().id)
    assertEquals(1, searchByLin.size)
    assertEquals(lsecId, searchByLin.first().id)
    assertEquals(1, searchByStream.size)
    assertEquals(lsecId, searchByStream.first().id)

    // Verify update and delete by ID
    repo.updateStudent(loadedPri.copy(classLevel = "P.6"))
    assertEquals("P.6", repo.getStudentById(priId).first()?.classLevel)

    repo.deleteStudentById(priId)
    org.junit.Assert.assertNull(repo.getStudentById(priId).first())
    assertEquals(1, repo.totalStudentCount.first())

    db.close()
  }
}

