package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.SeedData
import com.example.data.model.AcademicTerm
import com.example.data.model.Assessment
import com.example.data.model.CompetencyLevel
import com.example.data.model.SchoolLevel
import com.example.data.model.Student
import com.example.data.model.Subject
import com.example.data.repository.SchoolRepository
import com.example.data.service.UgandanGradeCalculatorService
import com.example.ui.screens.StudentProfileSummaryScreen
import com.example.ui.screens.StudentsListScreen
import com.example.ui.theme.EduTrackTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StudentWorkflowRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `verify Assessment Room entity stores AoI and Exam scores for Primary and Lower Secondary`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
      .allowMainThreadQueries()
      .build()

    val studentDao = db.studentDao()
    val assessmentDao = db.unifiedAssessmentDao()
    val repo = SchoolRepository(
      studentDao = studentDao,
      assessmentDao = db.assessmentDao(),
      teacherDao = db.teacherDao(),
      userAccountDao = db.userAccountDao(),
      termScorePublishDao = db.termScorePublishDao(),
      curriculumConfigDao = db.curriculumConfigDao(),
      unifiedAssessmentDao = assessmentDao
    )

    studentDao.insertSubjects(
      listOf(
        Subject(id = 1, code = "MTC-P", name = "Mathematics", schoolLevel = "PRIMARY"),
        Subject(id = 10, code = "MTC-S", name = "Mathematics", schoolLevel = "SECONDARY")
      )
    )
    val priStudentId = repo.insertStudent(
      Student(
        lin = "UG-PRI-001",
        fullName = "Nakato Joanita",
        gender = "Female",
        classLevel = "P.6",
        stream = "East",
        schoolLevel = SchoolLevel.PRIMARY.name,
        guardianName = "Robert",
        guardianContact = "+256772111222"
      )
    )
    val secStudentId = repo.insertStudent(
      Student(
        lin = "UG-LSEC-001",
        fullName = "Kato Ivan",
        gender = "Male",
        classLevel = "S.2",
        stream = "North",
        schoolLevel = SchoolLevel.SECONDARY.name,
        guardianName = "Peter",
        guardianContact = "+256701333444"
      )
    )

    val priAssessment = Assessment(
      studentId = priStudentId,
      subjectId = 1,
      curriculumLevel = "PRIMARY",
      term = AcademicTerm.TERM_1.name,
      year = 2026,
      aoiScore = 2.7f,
      aoiMaxScore = 3.0f,
      endOfTermExamScore = 88f,
      topicTitle = "Fractions & Decimals"
    )
    val secAssessment = Assessment(
      studentId = secStudentId,
      subjectId = 10,
      curriculumLevel = "LOWER_SECONDARY",
      term = AcademicTerm.TERM_2.name,
      year = 2026,
      aoiScore = 2.85f,
      aoiMaxScore = 3.0f,
      endOfTermExamScore = 90f,
      topicTitle = "Linear Optimization",
      genericSkill = "Problem Solving"
    )

    val priRowId = repo.saveAssessment(priAssessment)
    val secRowId = repo.saveAssessment(secAssessment)
    assertTrue(priRowId > 0L)
    assertTrue(secRowId > 0L)

    val priLoaded = repo.getAssessmentsForStudent(priStudentId).first()
    val secLoaded = repo.getAssessmentsForStudentByTerm(secStudentId, AcademicTerm.TERM_2.name, 2026).first()
    assertEquals(1, priLoaded.size)
    assertEquals(2.7f, priLoaded.first().aoiScore ?: 0f, 0.01f)
    assertEquals(88f, priLoaded.first().endOfTermExamScore ?: 0f, 0.01f)
    assertEquals("PRIMARY", priLoaded.first().curriculumLevel)

    assertEquals(1, secLoaded.size)
    assertEquals(2.85f, secLoaded.first().aoiScore ?: 0f, 0.01f)
    assertEquals(90f, secLoaded.first().endOfTermExamScore ?: 0f, 0.01f)
    assertEquals("LOWER_SECONDARY", secLoaded.first().curriculumLevel)

    val byLevel = assessmentDao.getAssessmentsByCurriculumLevel("LOWER_SECONDARY").first()
    assertEquals(1, byLevel.size)

    db.close()
  }

  @Test
  fun `verify UgandanGradeCalculatorService 20 percent AoI and 80 percent Exam calculation and multi-term bars`() {
    val student = SeedData.getInitialStudents().first { it.id == 1L }
    val subjects = SeedData.getInitialSubjects()
    val assessments = SeedData.getInitialAssessments().filter { it.studentId == 1L }

    // Direct 20/80 formula verification: AoI 2.7/3.0 (90% -> 18.0) + Exam 85% (68.0) = 86.0%
    val single = UgandanGradeCalculatorService.calculateFromRawScores(
      aoiScore = 2.7f,
      aoiMaxScore = 3.0f,
      examScore = 85f,
      examMaxScore = 100f,
      curriculumLevel = "LOWER_SECONDARY",
      subjectCode = "MTC-S",
      subjectName = "Mathematics"
    )
    assertEquals(18.0f, single.aoiWeightedContribution, 0.01f)
    assertEquals(68.0f, single.examWeightedContribution, 0.01f)
    assertEquals(86.0f, single.finalWeightedPercent, 0.01f)
    assertEquals(CompetencyLevel.OUTSTANDING, single.competencyLevel)

    // Multi-term weighted summary & bar data across Term 1, Term 2, Term 3
    val term1Summary = UgandanGradeCalculatorService.calculateStudentTermResult(
      student = student,
      assessments = assessments,
      subjects = subjects,
      term = AcademicTerm.TERM_1,
      year = 2026
    )
    assertTrue(term1Summary.assessedSubjectsCount >= 5)
    assertTrue(term1Summary.overallWeightedPercent > 75f)
    assertTrue(term1Summary.meanAoiWeightedContribution > 15f)
    assertTrue(term1Summary.meanExamWeightedContribution > 60f)

    val barPoints = UgandanGradeCalculatorService.calculateMultiTermBarData(
      student = student,
      assessments = assessments,
      subjects = subjects,
      year = 2026
    )
    assertEquals(3, barPoints.size)
    assertTrue(barPoints.all { it.hasData })
    assertTrue(barPoints[2].totalWeightedPercent > barPoints[0].totalWeightedPercent)
  }

  @Test
  fun `verify StudentsListScreen displays students and FAB registers a new student`() {
    val students = SeedData.getInitialStudents().filter { it.schoolLevel == SchoolLevel.SECONDARY.name }
    var registeredName = ""
    var registeredLin = ""
    var registeredClass = ""
    var registeredLevel: SchoolLevel? = null

    composeTestRule.setContent {
      EduTrackTheme {
        StudentsListScreen(
          schoolLevel = SchoolLevel.SECONDARY,
          students = students,
          selectedClassFilter = "All",
          searchQuery = "",
          onClassFilterChanged = {},
          onSearchQueryChanged = {},
          onSelectStudent = {},
          onRegisterStudent = { lin, name, _, classLevel, _, _, _, _, _, _, _, targetLevel ->
            registeredLin = lin
            registeredName = name
            registeredClass = classLevel
            registeredLevel = targetLevel
          },
          onLevelSelected = {},
          onBack = {}
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Kato Ivan Mukasa").assertIsDisplayed()
    composeTestRule.onNodeWithTag("fab_add_student").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()

    // Select Primary level & enter student details inside AddStudentDialog
    composeTestRule.onNodeWithTag("add_student_level_PRIMARY").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("add_student_name").performScrollTo().performTextInput("Ssemwogerere Paul")
    composeTestRule.onNodeWithTag("add_student_lin").performScrollTo().performTextReplacement("UG-2026-CUSTOM")
    composeTestRule.onNodeWithTag("add_student_class_P.4").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("confirm_add_student").performClick()
    composeTestRule.waitForIdle()

    assertEquals("Ssemwogerere Paul", registeredName)
    assertEquals("UG-2026-CUSTOM", registeredLin)
    assertEquals("P.4", registeredClass)
    assertEquals(SchoolLevel.PRIMARY, registeredLevel)
  }

  @Test
  fun `verify StudentProfileSummaryScreen displays 20_80 weighted grade card and multi-term bar chart`() {
    val students = SeedData.getInitialStudents()
    val student = students.first { it.id == 1L }
    val subjects = SeedData.getInitialSubjects()
    val assessments = SeedData.getInitialAssessments()
    var lastSelectedTerm: AcademicTerm? = null

    composeTestRule.setContent {
      EduTrackTheme {
        StudentProfileSummaryScreen(
          student = student,
          allStudents = students,
          allSubjects = subjects,
          aoiRecords = SeedData.getInitialAoIRecords(),
          examRecords = SeedData.getInitialExamRecords(),
          selectedTerm = AcademicTerm.TERM_1,
          selectedYear = 2026,
          assessments = assessments,
          onSelectStudent = {},
          onTermSelected = { lastSelectedTerm = it },
          onOpenReportCard = {},
          onBack = {}
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("student_profile_summary_list")
      .performScrollToNode(hasTestTag("profile_summary_weighted_grade_card"))
    composeTestRule.onNodeWithTag("profile_summary_weighted_grade_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("weighted_grade_total_percent").assertIsDisplayed()

    composeTestRule.onNodeWithTag("student_profile_summary_list")
      .performScrollToNode(hasTestTag("student_multi_term_bar_chart_card"))
    composeTestRule.onNodeWithTag("student_multi_term_bar_chart_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("student_multi_term_bar_canvas").assertIsDisplayed()
    composeTestRule.onNodeWithTag("student_barchart_tooltip").assertIsDisplayed()

    // Toggle bar chart mode and select Term 2 via X-axis label
    composeTestRule.onNodeWithTag("student_profile_summary_list")
      .performScrollToNode(hasTestTag("student_barchart_xaxis_TERM_2"))
    composeTestRule.onNodeWithTag("student_barchart_mode_total").performClick()
    composeTestRule.onNodeWithTag("student_barchart_xaxis_TERM_2").performClick()
    composeTestRule.waitForIdle()

    assertEquals(AcademicTerm.TERM_2, lastSelectedTerm)
  }
}
