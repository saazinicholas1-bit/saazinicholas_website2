package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import android.widget.Toast
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.UserRole
import com.example.ui.screens.AdminAnalyticsScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AoIAssessmentScreen
import com.example.ui.screens.ClassListsMarkSheetsScreen
import com.example.ui.screens.CloudSyncScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GradingConfigScreen
import com.example.ui.screens.LearnerDashboardScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MarksEntryScreen
import com.example.ui.screens.PasswordRecoveryScreen
import com.example.ui.screens.ReportCardScreen
import com.example.ui.screens.StudentProfileSummaryScreen
import com.example.ui.screens.StudentsListScreen
import com.example.ui.screens.SubjectManagementScreen
import com.example.ui.screens.TeacherManagementScreen
import com.example.ui.theme.EduTrackTheme
import com.example.ui.theme.UgandaCrimson
import com.example.ui.theme.UgandaGold
import com.example.ui.theme.UgandaGreenDark
import com.example.ui.theme.UgandaGreenPrimary
import com.example.data.remote.authStateFlow
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.SchoolViewModel
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {

  private val viewModel: SchoolViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      EduTrackTheme {
        EduTrackApp(viewModel = viewModel)
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EduTrackApp(viewModel: SchoolViewModel) {
  val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
  val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
  val schoolLevel by viewModel.schoolLevel.collectAsStateWithLifecycle()
  val selectedTerm by viewModel.selectedTerm.collectAsStateWithLifecycle()
  val selectedYear by viewModel.selectedYear.collectAsStateWithLifecycle()
  val selectedStudentId by viewModel.selectedStudentId.collectAsStateWithLifecycle()
  val selectedClassFilter by viewModel.selectedClassFilter.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val recoveryTargetUser by viewModel.recoveryTargetUser.collectAsStateWithLifecycle()

  val allStudents by viewModel.allStudents.collectAsStateWithLifecycle()
  val filteredStudents by viewModel.filteredStudents.collectAsStateWithLifecycle()
  val allSubjects by viewModel.allSubjects.collectAsStateWithLifecycle()
  val currentSubjects by viewModel.currentLevelSubjects.collectAsStateWithLifecycle()
  val allAoIs by viewModel.allAoIRecords.collectAsStateWithLifecycle()
  val allExams by viewModel.allExamRecords.collectAsStateWithLifecycle()
  val allAssessments by viewModel.allAssessments.collectAsStateWithLifecycle()
  val allTeachers by viewModel.allTeachers.collectAsStateWithLifecycle()
  val academicSummaries by viewModel.academicSummaries.collectAsStateWithLifecycle()
  val currentReportCard by viewModel.currentReportCard.collectAsStateWithLifecycle()
  val activeSchool by viewModel.activeSchool.collectAsStateWithLifecycle()
  val allSchools by viewModel.allSchools.collectAsStateWithLifecycle()
  val schoolSubjects by viewModel.schoolSubjects.collectAsStateWithLifecycle()

  val isScoresPublished by viewModel.isCurrentTermScoresPublished.collectAsStateWithLifecycle()
  val publishDetails by viewModel.currentTermPublishDetails.collectAsStateWithLifecycle()
  val gradingConfig by viewModel.gradingConfig.collectAsStateWithLifecycle()
  val autoCloudSyncEnabled by viewModel.autoCloudSyncEnabled.collectAsStateWithLifecycle()
  val firebaseAuth = remember { FirebaseAuth.getInstance() }
  val firebaseUser by firebaseAuth.authStateFlow().collectAsStateWithLifecycle(initialValue = firebaseAuth.currentUser)
  val context = LocalContext.current

  LaunchedEffect(Unit) {
    viewModel.toastMessage.collect { msg ->
      Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
    }
  }

  var showRoleSwitcherDialog by remember { mutableStateOf(false) }

  // Check if we are on an auth screen
  val isAuthScreen = currentScreen == AppScreen.LOGIN || currentScreen == AppScreen.PASSWORD_RECOVERY

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    topBar = {
      if (!isAuthScreen && currentUser != null) {
        TopAppBar(
          title = {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.clickable { showRoleSwitcherDialog = true }
            ) {
              Box(
                modifier = Modifier
                  .size(32.dp)
                  .clip(CircleShape)
                  .background(
                    when (currentUser?.role) {
                      UserRole.ADMIN.name -> UgandaGreenPrimary
                      UserRole.TEACHER.name -> UgandaGold
                      else -> Color(0xFF2B6CB0)
                    }
                  ),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = when (currentUser?.role) {
                    UserRole.ADMIN.name -> Icons.Default.AdminPanelSettings
                    UserRole.TEACHER.name -> Icons.Default.School
                    else -> Icons.Default.Person
                  },
                  contentDescription = null,
                  tint = if (currentUser?.role == UserRole.TEACHER.name) Color.Black else Color.White,
                  modifier = Modifier.size(18.dp)
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Column {
                Text(
                  text = currentUser?.displayName ?: "User",
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1
                )
                Text(
                  text = "${currentUser?.role} • Tap to switch role",
                  fontSize = 10.sp,
                  color = UgandaGold
                )
              }
            }
          },
          actions = {
            if (isScoresPublished) {
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .background(UgandaCrimson.copy(alpha = 0.15f))
                  .border(1.dp, UgandaCrimson.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                  .padding(horizontal = 6.dp, vertical = 3.dp)
                  .testTag("appbar_scores_locked_badge"),
                contentAlignment = Alignment.Center
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Scores Locked",
                    tint = UgandaCrimson,
                    modifier = Modifier.size(12.dp)
                  )
                  Spacer(modifier = Modifier.width(3.dp))
                  Text(
                    text = "SCORES LOCKED",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = UgandaCrimson
                  )
                }
              }
              Spacer(modifier = Modifier.width(4.dp))
            }
            IconButton(
              onClick = { viewModel.navigateTo(AppScreen.CLOUD_SYNC) },
              modifier = Modifier.testTag("button_cloud_sync")
            ) {
              Icon(
                imageVector = if (firebaseUser != null) Icons.Default.CloudDone else Icons.Default.CloudSync,
                contentDescription = if (firebaseUser != null) "Cloud Sync Connected" else "Cloud Sync Setup",
                tint = if (firebaseUser != null) UgandaGreenPrimary else UgandaGold
              )
            }
            IconButton(
              onClick = { showRoleSwitcherDialog = true },
              modifier = Modifier.testTag("button_switch_role")
            ) {
              Icon(Icons.Default.SwapHoriz, contentDescription = "Switch Role", tint = UgandaGreenPrimary)
            }
            IconButton(
              onClick = { viewModel.logout() },
              modifier = Modifier.testTag("button_logout")
            ) {
              Icon(Icons.Default.Logout, contentDescription = "Log Out", tint = Color.Gray)
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface
          )
        )
      }
    },
    bottomBar = {
      if (!isAuthScreen && currentUser != null) {
        val userRole = currentUser?.role

        val navItems = when (userRole) {
          UserRole.ADMIN.name -> listOf(
            Triple(AppScreen.ADMIN_DASHBOARD, Icons.Default.AdminPanelSettings, "Admin"),
            Triple(AppScreen.TEACHER_MANAGEMENT, Icons.Default.School, "Teachers"),
            Triple(AppScreen.STUDENTS, Icons.Default.People, "Learners"),
            Triple(AppScreen.REPORT_CARD, Icons.Default.Description, "Reports"),
            Triple(AppScreen.ADMIN_ANALYTICS, Icons.Default.Analytics, "Analytics")
          )
          UserRole.LEARNER.name -> listOf(
            Triple(AppScreen.LEARNER_DASHBOARD, Icons.Default.Person, "My Portal"),
            Triple(AppScreen.AOI_ASSESSMENT, Icons.Default.EditNote, "AoI Tasks"),
            Triple(AppScreen.MARKS_ENTRY, Icons.Default.Assignment, "My Marks"),
            Triple(AppScreen.REPORT_CARD, Icons.Default.Description, "Report Card")
          )
          else -> listOf(
            Triple(AppScreen.DASHBOARD, Icons.Default.Dashboard, "Home"),
            Triple(AppScreen.AOI_ASSESSMENT, Icons.Default.EditNote, "AoI Tasks"),
            Triple(AppScreen.MARKS_ENTRY, Icons.Default.Assignment, "Marks"),
            Triple(AppScreen.STUDENTS, Icons.Default.People, "Learners"),
            Triple(AppScreen.REPORT_CARD, Icons.Default.Description, "Reports"),
            Triple(AppScreen.TEACHER_MANAGEMENT, Icons.Default.School, "Faculty")
          )
        }

        NavigationBar(
          containerColor = MaterialTheme.colorScheme.surface,
          tonalElevation = 6.dp
        ) {
          navItems.forEach { (screen, icon, label) ->
            val isSelected = currentScreen == screen
            NavigationBarItem(
              selected = isSelected,
              onClick = { viewModel.navigateTo(screen) },
              icon = {
                Icon(
                  imageVector = icon,
                  contentDescription = label,
                  modifier = Modifier.size(20.dp)
                )
              },
              label = {
                Text(
                  text = label,
                  fontSize = 10.sp,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
              },
              colors = NavigationBarItemDefaults.colors(
                selectedIconColor = UgandaGreenPrimary,
                selectedTextColor = UgandaGreenPrimary,
                indicatorColor = UgandaGold.copy(alpha = 0.25f),
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
              ),
              modifier = Modifier.testTag("nav_${screen.name.lowercase()}")
            )
          }
        }
      }
    }
  ) { innerPadding ->
    AnimatedContent(
      targetState = currentScreen,
      transitionSpec = { fadeIn() togetherWith fadeOut() },
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      label = "screen_transition"
    ) { screen ->
      when (screen) {
        AppScreen.LOGIN -> {
          LoginScreen(
            onLogin = { id, pass, cb -> viewModel.login(id, pass, cb) },
            onQuickLogin = { role -> viewModel.quickLoginAs(role) },
            onForgotPassword = { viewModel.navigateTo(AppScreen.PASSWORD_RECOVERY) }
          )
        }

        AppScreen.PASSWORD_RECOVERY -> {
          PasswordRecoveryScreen(
            targetUser = recoveryTargetUser,
            onFindUser = { id, cb -> viewModel.initiatePasswordRecovery(id, cb) },
            onResetPassword = { ans, newPass, cb -> viewModel.completePasswordRecovery(ans, newPass, cb) },
            onBackToLogin = { viewModel.navigateTo(AppScreen.LOGIN) }
          )
        }

        AppScreen.ADMIN_DASHBOARD -> {
          AdminDashboardScreen(
            currentUser = currentUser,
            schoolLevel = schoolLevel,
            selectedTerm = selectedTerm,
            students = allStudents,
            teachers = allTeachers,
            academicSummaries = academicSummaries,
            isScoresPublished = isScoresPublished,
            publishDetails = publishDetails,
            onPublishScores = { term, yr, lvl, remarks ->
              viewModel.publishScores(term, yr, lvl, currentUser?.displayName ?: "School Administrator", remarks)
            },
            onUnpublishScores = { term, yr, lvl ->
              viewModel.unpublishScores(term, yr, lvl)
            },
            onLevelSelected = { viewModel.setSchoolLevel(it) },
            onTermSelected = { viewModel.setSelectedTerm(it) },
            onNavigate = { viewModel.navigateTo(it) },
            onLogout = { viewModel.logout() }
          )
        }

        AppScreen.LEARNER_DASHBOARD -> {
          val activeStudent = allStudents.firstOrNull { it.id == selectedStudentId }
            ?: allStudents.firstOrNull()
          val learnerSummary = academicSummaries.firstOrNull { it.student.id == activeStudent?.id }

          LearnerDashboardScreen(
            student = activeStudent,
            selectedTerm = selectedTerm,
            academicSummary = learnerSummary,
            aoiRecords = allAoIs,
            examRecords = allExams,
            subjects = currentSubjects,
            onViewReportCard = { viewModel.navigateTo(AppScreen.REPORT_CARD) },
            onViewProfileSummary = {
              activeStudent?.id?.let { viewModel.selectStudent(it) }
              viewModel.navigateTo(AppScreen.STUDENT_PROFILE_SUMMARY)
            },
            onLogout = { viewModel.logout() },
            onUpdatePhoto = { newPhotoUri ->
              activeStudent?.id?.let { id ->
                viewModel.updateStudentPhoto(id, newPhotoUri)
              }
            }
          )
        }

        AppScreen.TEACHER_MANAGEMENT -> {
          TeacherManagementScreen(
            teachers = allTeachers,
            onSaveTeacher = { staffId, name, email, phone, dept, subjects, classes, quals ->
              viewModel.saveTeacher(0, staffId, name, email, phone, dept, subjects, classes, quals)
            },
            onDeleteTeacher = { viewModel.deleteTeacher(it) },
            onBack = {
              if (currentUser?.role == UserRole.ADMIN.name) {
                viewModel.navigateTo(AppScreen.ADMIN_DASHBOARD)
              } else {
                viewModel.navigateTo(AppScreen.DASHBOARD)
              }
            }
          )
        }

        AppScreen.DASHBOARD -> {
          DashboardScreen(
            schoolLevel = schoolLevel,
            selectedTerm = selectedTerm,
            academicSummaries = academicSummaries,
            gradingConfig = gradingConfig,
            onLevelSelected = { viewModel.setSchoolLevel(it) },
            onTermSelected = { viewModel.setSelectedTerm(it) },
            onNavigate = { viewModel.navigateTo(it) },
            onSelectStudent = {
              viewModel.selectStudent(it)
            }
          )
        }

        AppScreen.AOI_ASSESSMENT -> {
          AoIAssessmentScreen(
            schoolLevel = schoolLevel,
            selectedTerm = selectedTerm,
            students = filteredStudents,
            subjects = currentSubjects,
            aoiRecords = allAoIs,
            isScoresPublished = isScoresPublished,
            userRole = currentUser?.role,
            gradingConfig = gradingConfig,
            onSaveAoI = { studentId, subjectId, topic, skill, score, remarks ->
              viewModel.saveAoIRecord(studentId, subjectId, topic, skill, score, remarks)
            },
            onDeleteAoI = { viewModel.deleteAoIRecord(it) },
            onBack = {
              when (currentUser?.role) {
                UserRole.ADMIN.name -> viewModel.navigateTo(AppScreen.ADMIN_DASHBOARD)
                UserRole.LEARNER.name -> viewModel.navigateTo(AppScreen.LEARNER_DASHBOARD)
                else -> viewModel.navigateTo(AppScreen.DASHBOARD)
              }
            }
          )
        }

        AppScreen.MARKS_ENTRY -> {
          MarksEntryScreen(
            schoolLevel = schoolLevel,
            selectedTerm = selectedTerm,
            students = filteredStudents,
            subjects = currentSubjects,
            aoiRecords = allAoIs,
            examRecords = allExams,
            isScoresPublished = isScoresPublished,
            userRole = currentUser?.role,
            gradingConfig = gradingConfig,
            onSaveExam = { studentId, subjectId, examType, marks ->
              viewModel.saveExamRecord(studentId, subjectId, examType, marks)
            },
            onDeleteExam = { viewModel.deleteExamRecord(it) },
            onBack = {
              when (currentUser?.role) {
                UserRole.ADMIN.name -> viewModel.navigateTo(AppScreen.ADMIN_DASHBOARD)
                UserRole.LEARNER.name -> viewModel.navigateTo(AppScreen.LEARNER_DASHBOARD)
                else -> viewModel.navigateTo(AppScreen.DASHBOARD)
              }
            }
          )
        }

        AppScreen.STUDENTS -> {
          StudentsListScreen(
            schoolLevel = schoolLevel,
            students = filteredStudents,
            selectedClassFilter = selectedClassFilter,
            searchQuery = searchQuery,
            onClassFilterChanged = { viewModel.setSelectedClassFilter(it) },
            onSearchQueryChanged = { viewModel.setSearchQuery(it) },
            onSelectStudent = { studentId ->
              viewModel.selectStudent(studentId)
              viewModel.navigateTo(AppScreen.REPORT_CARD)
            },
            onRegisterStudent = { lin, name, gender, classLevel, stream, guardian, phone, combination, principals, subsidiaries, photoUri, targetLevel ->
              viewModel.registerStudent(
                lin = lin,
                fullName = name,
                gender = gender,
                classLevel = classLevel,
                stream = stream,
                guardianName = guardian,
                guardianContact = phone,
                combinationCode = combination,
                principalSubjects = principals,
                subsidiarySubjects = subsidiaries,
                photoUri = photoUri,
                targetSchoolLevel = targetLevel
              )
            },
            onUpdateStudentPhoto = { studentId, newPhotoUri ->
              viewModel.updateStudentPhoto(studentId, newPhotoUri)
            },
            onOpenClassMarkSheets = {
              viewModel.navigateTo(AppScreen.CLASS_MARK_SHEETS)
            },
            onOpenProfileSummary = { studentId ->
              viewModel.selectStudent(studentId)
              viewModel.navigateTo(AppScreen.STUDENT_PROFILE_SUMMARY)
            },
            onLevelSelected = { viewModel.setSchoolLevel(it) },
            onBack = {
              if (currentUser?.role == UserRole.ADMIN.name) {
                viewModel.navigateTo(AppScreen.ADMIN_DASHBOARD)
              } else {
                viewModel.navigateTo(AppScreen.DASHBOARD)
              }
            }
          )
        }

        AppScreen.CLASS_MARK_SHEETS -> {
          ClassListsMarkSheetsScreen(
            schoolLevel = schoolLevel,
            selectedTerm = selectedTerm,
            allStudents = allStudents,
            allSubjects = allSubjects,
            aoiRecords = allAoIs,
            examRecords = allExams,
            isScoresPublished = isScoresPublished,
            gradingConfig = gradingConfig,
            initialClassFilter = selectedClassFilter,
            onLevelSelected = { viewModel.setSchoolLevel(it) },
            onTermSelected = { viewModel.setSelectedTerm(it) },
            onSelectStudent = { studentId ->
              viewModel.selectStudent(studentId)
              viewModel.navigateTo(AppScreen.REPORT_CARD)
            },
            onBack = {
              when (currentUser?.role) {
                UserRole.ADMIN.name -> viewModel.navigateTo(AppScreen.ADMIN_DASHBOARD)
                UserRole.LEARNER.name -> viewModel.navigateTo(AppScreen.LEARNER_DASHBOARD)
                else -> viewModel.navigateTo(AppScreen.DASHBOARD)
              }
            }
          )
        }

        AppScreen.REPORT_CARD -> {
          val lowerSecReport by viewModel.lowerSecondaryClassReport.collectAsStateWithLifecycle()
          ReportCardScreen(
            report = currentReportCard,
            allStudents = allStudents,
            currentSchoolLevel = schoolLevel,
            lowerSecondaryClassReport = lowerSecReport,
            selectedClassFilter = selectedClassFilter,
            onClassFilterChanged = { viewModel.setSelectedClassFilter(it) },
            onSelectStudent = { viewModel.selectStudent(it) },
            allSubjects = allSubjects,
            aoiRecords = allAoIs,
            examRecords = allExams,
            gradingConfig = gradingConfig,
            isScoresPublished = isScoresPublished,
            onBack = {
              when (currentUser?.role) {
                UserRole.ADMIN.name -> viewModel.navigateTo(AppScreen.ADMIN_DASHBOARD)
                UserRole.LEARNER.name -> viewModel.navigateTo(AppScreen.LEARNER_DASHBOARD)
                else -> viewModel.navigateTo(AppScreen.DASHBOARD)
              }
            }
          )
        }

        AppScreen.ADMIN_ANALYTICS -> {
          AdminAnalyticsScreen(
            schoolLevel = schoolLevel,
            selectedTerm = selectedTerm,
            academicSummaries = academicSummaries,
            subjects = currentSubjects,
            examRecords = allExams,
            allStudents = allStudents,
            aoiRecords = allAoIs,
            gradingConfig = gradingConfig,
            selectedYear = selectedYear,
            onLevelSelected = { viewModel.setSchoolLevel(it) },
            onTermSelected = { viewModel.setSelectedTerm(it) },
            onBack = {
              if (currentUser?.role == UserRole.ADMIN.name) {
                viewModel.navigateTo(AppScreen.ADMIN_DASHBOARD)
              } else {
                viewModel.navigateTo(AppScreen.DASHBOARD)
              }
            }
          )
        }

        AppScreen.SUBJECT_MANAGEMENT -> {
          SubjectManagementScreen(
            activeSchool = activeSchool,
            allSchools = allSchools,
            schoolSubjects = schoolSubjects,
            onSelectSchool = { viewModel.selectSchool(it) },
            onSaveSubject = { viewModel.saveSchoolSubject(it) },
            onDeleteSubject = { viewModel.deleteSchoolSubject(it) },
            onBulkImportCommit = { rows, onComplete ->
              viewModel.commitBulkSubjectImport(rows, onComplete)
            },
            onUpdateAssessmentWeights = { aoi, exam, proj ->
              viewModel.updateSchoolAssessmentWeights(aoi, exam, proj)
            },
            onNavigateBack = {
              if (currentUser?.role == UserRole.ADMIN.name) {
                viewModel.navigateTo(AppScreen.ADMIN_DASHBOARD)
              } else {
                viewModel.navigateTo(AppScreen.DASHBOARD)
              }
            }
          )
        }

        AppScreen.GRADING_CONFIG -> {
          GradingConfigScreen(
            currentConfig = gradingConfig,
            initialSchoolLevel = schoolLevel,
            onSaveConfig = { updatedConfig, cb ->
              viewModel.saveGradingConfig(updatedConfig, cb)
            },
            onResetDefault = { cb ->
              viewModel.resetGradingConfigToDefault(cb)
            },
            onBack = {
              when (currentUser?.role) {
                UserRole.ADMIN.name -> viewModel.navigateTo(AppScreen.ADMIN_DASHBOARD)
                UserRole.LEARNER.name -> viewModel.navigateTo(AppScreen.LEARNER_DASHBOARD)
                else -> viewModel.navigateTo(AppScreen.DASHBOARD)
              }
            }
          )
        }

        AppScreen.STUDENT_PROFILE_SUMMARY -> {
          val targetStudent = allStudents.firstOrNull { it.id == selectedStudentId }
            ?: allStudents.firstOrNull { it.schoolLevel == schoolLevel.name }
            ?: allStudents.firstOrNull()

          StudentProfileSummaryScreen(
            student = targetStudent,
            allStudents = allStudents,
            allSubjects = allSubjects,
            aoiRecords = allAoIs,
            examRecords = allExams,
            selectedTerm = selectedTerm,
            selectedYear = selectedYear,
            gradingConfig = gradingConfig,
            assessments = allAssessments,
            isScoresPublished = isScoresPublished,
            onSelectStudent = { id -> viewModel.selectStudent(id) },
            onTermSelected = { term -> viewModel.setSelectedTerm(term) },
            onUpdateStudentPhoto = { id, uri -> viewModel.updateStudentPhoto(id, uri) },
            onOpenReportCard = { id ->
              viewModel.selectStudent(id)
              viewModel.navigateTo(AppScreen.REPORT_CARD)
            },
            onBack = {
              when (currentUser?.role) {
                UserRole.ADMIN.name -> viewModel.navigateTo(AppScreen.ADMIN_DASHBOARD)
                UserRole.LEARNER.name -> viewModel.navigateTo(AppScreen.LEARNER_DASHBOARD)
                else -> viewModel.navigateTo(AppScreen.DASHBOARD)
              }
            }
          )
        }

        AppScreen.CLOUD_SYNC -> {
          CloudSyncScreen(
            localStudentsCount = allStudents.size,
            localSubjectsCount = allSubjects.size,
            localAoICount = allAoIs.size,
            localExamCount = allExams.size,
            autoCloudSyncEnabled = autoCloudSyncEnabled,
            onToggleAutoSync = { viewModel.setAutoCloudSyncEnabled(it) },
            onSyncCompletedMessage = { viewModel.emitToast(it) },
            onBack = {
              when (currentUser?.role) {
                UserRole.ADMIN.name -> viewModel.navigateTo(AppScreen.ADMIN_DASHBOARD)
                UserRole.LEARNER.name -> viewModel.navigateTo(AppScreen.LEARNER_DASHBOARD)
                else -> viewModel.navigateTo(AppScreen.DASHBOARD)
              }
            }
          )
        }
      }
    }
  }

  // Role Switcher Dialog for quick testing
  if (showRoleSwitcherDialog) {
    AlertDialog(
      onDismissRequest = { showRoleSwitcherDialog = false },
      title = {
        Text("Switch Active School Role", fontWeight = FontWeight.Bold, fontSize = 16.sp)
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            "Select a role to preview the application as an Administrator, Teacher, or Learner:",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )

          RoleChoiceButton(
            roleName = "School Administrator (Headteacher)",
            icon = Icons.Default.AdminPanelSettings,
            accentColor = UgandaGreenPrimary,
            isActive = currentUser?.role == UserRole.ADMIN.name,
            onClick = {
              viewModel.quickLoginAs(UserRole.ADMIN)
              showRoleSwitcherDialog = false
            }
          )

          RoleChoiceButton(
            roleName = "Class Teacher (Tr. Herbert Musoke)",
            icon = Icons.Default.School,
            accentColor = UgandaGold,
            isActive = currentUser?.role == UserRole.TEACHER.name,
            onClick = {
              viewModel.quickLoginAs(UserRole.TEACHER)
              showRoleSwitcherDialog = false
            }
          )

          RoleChoiceButton(
            roleName = "Learner / Student (Kato Ivan Mukasa)",
            icon = Icons.Default.Person,
            accentColor = Color(0xFF2B6CB0),
            isActive = currentUser?.role == UserRole.LEARNER.name,
            onClick = {
              viewModel.quickLoginAs(UserRole.LEARNER)
              showRoleSwitcherDialog = false
            }
          )
        }
      },
      confirmButton = {
        TextButton(onClick = { showRoleSwitcherDialog = false }) {
          Text("Close")
        }
      }
    )
  }
}

@Composable
fun RoleChoiceButton(
  roleName: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  accentColor: Color,
  isActive: Boolean,
  onClick: () -> Unit
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .background(if (isActive) accentColor.copy(alpha = 0.15f) else Color.Transparent)
      .border(
        width = if (isActive) 2.dp else 1.dp,
        color = if (isActive) accentColor else Color.LightGray.copy(alpha = 0.4f),
        shape = RoundedCornerShape(12.dp)
      )
      .clickable(onClick = onClick)
      .padding(12.dp)
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier = Modifier
          .size(36.dp)
          .clip(CircleShape)
          .background(accentColor.copy(alpha = 0.2f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
      }
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = roleName,
        fontSize = 12.sp,
        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurface
      )
    }
  }
}
