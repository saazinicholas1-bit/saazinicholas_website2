package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.example.data.model.AcademicTerm
import com.example.data.model.SchoolLevel
import com.example.data.model.Student
import com.example.data.model.Teacher
import com.example.data.model.TermScorePublishStatus
import com.example.data.model.UserAccount
import com.example.ui.components.UgandaBannerCard
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicTeal
import com.example.ui.theme.UgandaCrimson
import com.example.ui.theme.UgandaGold
import com.example.ui.theme.UgandaGreenDark
import com.example.ui.theme.UgandaGreenPrimary
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.StudentAcademicSummary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminDashboardScreen(
  currentUser: UserAccount?,
  schoolLevel: SchoolLevel,
  selectedTerm: AcademicTerm,
  students: List<Student>,
  teachers: List<Teacher>,
  academicSummaries: List<StudentAcademicSummary>,
  isScoresPublished: Boolean = false,
  publishDetails: TermScorePublishStatus? = null,
  onPublishScores: ((term: AcademicTerm, year: Int, schoolLevel: SchoolLevel, remarks: String) -> Unit)? = null,
  onUnpublishScores: ((term: AcademicTerm, year: Int, schoolLevel: SchoolLevel) -> Unit)? = null,
  onLevelSelected: (SchoolLevel) -> Unit,
  onTermSelected: (AcademicTerm) -> Unit,
  onNavigate: (AppScreen) -> Unit,
  onLogout: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  var showPublishModal by remember { mutableStateOf(false) }
  var showUnlockModal by remember { mutableStateOf(false) }
  var publishRemarksInput by remember {
    mutableStateOf("Official terminal grades ratified and locked by School Administration.")
  }

  val totalStudents = students.size
  val activeTeachers = teachers.count { it.isActive }
  val aoiSubmissions = academicSummaries.sumOf { it.aoiCount }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    item {
      Spacer(modifier = Modifier.height(8.dp))
      // Scholastic Banner
      UgandaBannerCard(
        schoolLevel = schoolLevel,
        selectedTerm = selectedTerm,
        onLevelSelected = onLevelSelected,
        onTermSelected = onTermSelected
      )
    }

    // Administrator Hero Banner
    item {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("admin_hero_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(48.dp)
              .clip(CircleShape)
              .background(UgandaGreenPrimary.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              Icons.Default.AdminPanelSettings,
              contentDescription = null,
              tint = UgandaGreenPrimary,
              modifier = Modifier.size(28.dp)
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "School Administrator Dashboard",
              fontSize = 15.sp,
              fontWeight = FontWeight.Bold,
              color = UgandaGreenDark
            )
            Text(
              text = "Logged in as: ${currentUser?.displayName ?: "Headteacher"}",
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .background(UgandaGold.copy(alpha = 0.2f))
              .padding(horizontal = 8.dp, vertical = 4.dp)
          ) {
            Text(
              text = "Admin Mode",
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              color = UgandaGreenDark
            )
          }
        }
      }
    }

    // Key Administrative Metrics Grid
    item {
      Text(
        text = "Institutional Performance Indicators",
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold
      )
      Spacer(modifier = Modifier.height(8.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        AdminMetricCard(
          title = "Teaching Staff",
          value = "$activeTeachers Active",
          subtitle = "All Departments",
          icon = Icons.Default.Badge,
          color = UgandaGreenPrimary,
          onClick = { onNavigate(AppScreen.TEACHER_MANAGEMENT) },
          modifier = Modifier.weight(1f)
        )
        AdminMetricCard(
          title = "Learners Enrolled",
          value = "$totalStudents",
          subtitle = "Active Enrollment",
          icon = Icons.Default.Groups,
          color = Color(0xFF2B6CB0),
          onClick = { onNavigate(AppScreen.STUDENTS) },
          modifier = Modifier.weight(1f)
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        AdminMetricCard(
          title = "AoI Submissions",
          value = "$aoiSubmissions Recorded",
          subtitle = "20% CA UNEB Ready",
          icon = Icons.Default.AssignmentTurnedIn,
          color = UgandaGold,
          onClick = { onNavigate(AppScreen.AOI_ASSESSMENT) },
          modifier = Modifier.weight(1f)
        )
        AdminMetricCard(
          title = "Broadsheet",
          value = "Terminal Digest",
          subtitle = "Class Rankings",
          icon = Icons.Default.Analytics,
          color = Color(0xFF4A5568),
          onClick = { onNavigate(AppScreen.ADMIN_ANALYTICS) },
          modifier = Modifier.weight(1f)
        )
      }
    }

    // Administrative Quick Action Hub
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "Administrative Operations",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = UgandaGreenDark
          )

          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Button(
              onClick = { onNavigate(AppScreen.TEACHER_MANAGEMENT) },
              modifier = Modifier
                .weight(1f)
                .testTag("admin_action_teachers"),
              colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenPrimary),
              shape = RoundedCornerShape(10.dp)
            ) {
              Icon(Icons.Default.School, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Manage Teachers", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            Button(
              onClick = { onNavigate(AppScreen.STUDENTS) },
              modifier = Modifier
                .weight(1f)
                .testTag("admin_action_enroll_learner"),
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2B6CB0)),
              shape = RoundedCornerShape(10.dp)
            ) {
              Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Enroll Learner", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Button(
              onClick = { onNavigate(AppScreen.REPORT_CARD) },
              modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_action_inspect_reports"),
              colors = ButtonDefaults.buttonColors(containerColor = UgandaGold),
              shape = RoundedCornerShape(10.dp)
            ) {
              Icon(Icons.Default.Description, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Inspect Official Terminal Reports", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Button(
            onClick = { onNavigate(AppScreen.CLASS_MARK_SHEETS) },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("admin_action_class_mark_sheets"),
            colors = ButtonDefaults.buttonColors(containerColor = AcademicTeal),
            shape = RoundedCornerShape(10.dp)
          ) {
            Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Class Lists & Mark Sheets (All Classes)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }

          Spacer(modifier = Modifier.height(10.dp))

          Button(
            onClick = { onNavigate(AppScreen.SUBJECT_MANAGEMENT) },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("admin_action_subjects_papers"),
            colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenDark),
            shape = RoundedCornerShape(10.dp)
          ) {
            Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Subject & Paper Settings (Excel Bulk Import)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }

          Spacer(modifier = Modifier.height(10.dp))

          Button(
            onClick = { onNavigate(AppScreen.GRADING_CONFIG) },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("admin_action_grading_config"),
            colors = ButtonDefaults.buttonColors(containerColor = AcademicNavy),
            shape = RoundedCornerShape(10.dp)
          ) {
            Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Grading Scales & Curriculum Weightings", fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }

          Spacer(modifier = Modifier.height(10.dp))

          Button(
            onClick = { onNavigate(AppScreen.STUDENT_PROFILE_SUMMARY) },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("admin_action_student_profile_summary"),
            colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenPrimary),
            shape = RoundedCornerShape(10.dp)
          ) {
            Icon(Icons.Default.Analytics, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Student Profile Summaries (Cumulative & Term Grades)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }

          Spacer(modifier = Modifier.height(10.dp))

          Button(
            onClick = { onNavigate(AppScreen.CLOUD_SYNC) },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("admin_action_cloud_sync"),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E4E8C)),
            shape = RoundedCornerShape(10.dp)
          ) {
            Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Cloud Sync & Backup (Room ↔ Firestore)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
    }

    // Dedicated Score Publishing & Results Lock Command Hub
    item {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("admin_score_publish_command_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
          containerColor = if (isScoresPublished) UgandaGreenDark else MaterialTheme.colorScheme.surface
        ),
        border = if (isScoresPublished) null else androidx.compose.foundation.BorderStroke(1.5.dp, UgandaGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(if (isScoresPublished) UgandaGold else UgandaCrimson.copy(alpha = 0.12f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                if (isScoresPublished) Icons.Default.Lock else Icons.Default.LockOpen,
                contentDescription = null,
                tint = if (isScoresPublished) Color.Black else UgandaCrimson,
                modifier = Modifier.size(24.dp)
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Score Publishing & Lock Command",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = if (isScoresPublished) Color.White else UgandaGreenDark
              )
              Text(
                text = "Scope: ${selectedTerm.label} • ${schoolLevel.displayName} (2026)",
                fontSize = 12.sp,
                color = if (isScoresPublished) UgandaGold else MaterialTheme.colorScheme.onSurfaceVariant
              )
            }

            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(
                  if (isScoresPublished) Color(0xFF137333) else UgandaGold.copy(alpha = 0.25f)
                )
                .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
              Text(
                text = if (isScoresPublished) "LOCKED" else "OPEN FOR ENTRY",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (isScoresPublished) Color.White else Color(0xFF7A5800)
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Descriptive status note
          if (isScoresPublished) {
            Text(
              text = "Results for this term are officially ratified and published. All teachers are strictly prevented from editing marks, AoIs, or summative scores.",
              fontSize = 12.sp,
              color = Color.White.copy(alpha = 0.9f),
              lineHeight = 16.sp
            )
            if (publishDetails != null && publishDetails.publishedAtMillis > 0) {
              Spacer(modifier = Modifier.height(4.dp))
              val dateStr = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
                .format(Date(publishDetails.publishedAtMillis))
              Text(
                text = "Published by: ${publishDetails.publishedBy.ifBlank { "Administrator" }} on $dateStr",
                fontSize = 11.sp,
                color = UgandaGold
              )
            }
          } else {
            Text(
              text = "Scores are currently open for teacher input. Once you publish scores, teachers will be restricted to read-only access.",
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              lineHeight = 16.sp
            )
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Command button
          if (isScoresPublished) {
            OutlinedButton(
              onClick = { showUnlockModal = true },
              modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_command_unlock_scores"),
              shape = RoundedCornerShape(10.dp),
              colors = ButtonDefaults.outlinedButtonColors(
                contentColor = UgandaGold
              ),
              border = androidx.compose.foundation.BorderStroke(1.dp, UgandaGold)
            ) {
              Icon(Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("Re-open / Unlock Scores for Teacher Edits", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
          } else {
            Button(
              onClick = { showPublishModal = true },
              modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_command_publish_scores"),
              shape = RoundedCornerShape(10.dp),
              colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenPrimary)
            ) {
              Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("Publish Scores & Lock Results", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }

    // Academic Departments Overview
    item {
      Text(
        text = "Academic Departments Faculty Allocation",
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold
      )
      Spacer(modifier = Modifier.height(8.dp))

      listOf(
        "Sciences & Mathematics" to Pair("3 Teachers", "Physics, Chemistry, Biology, Mathematics"),
        "Languages & Literature" to Pair("1 Teacher", "English Language, Literature in English"),
        "Humanities & Social Studies" to Pair("1 Teacher", "History & Political Educ, SST, CRE"),
        "Vocational & Practical Skills" to Pair("1 Teacher", "ICT, Agriculture, Entrepreneurship")
      ).forEach { (dept, info) ->
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(dept, fontSize = 13.sp, fontWeight = FontWeight.Bold)
              Text(info.second, fontSize = 11.sp, color = Color.Gray)
            }
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(UgandaGreenPrimary.copy(alpha = 0.1f))
                .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
              Text(info.first, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UgandaGreenPrimary)
            }
          }
        }
      }
    }

    item {
      Spacer(modifier = Modifier.height(28.dp))
    }
  }

  // Publishing Confirmation Dialog
  if (showPublishModal) {
    AlertDialog(
      onDismissRequest = { showPublishModal = false },
      icon = {
        Icon(Icons.Default.Lock, contentDescription = null, tint = UgandaGreenPrimary, modifier = Modifier.size(32.dp))
      },
      title = {
        Text("Publish Scores & Lock Results?", fontWeight = FontWeight.Bold, fontSize = 16.sp)
      },
      text = {
        Column {
          Text(
            text = "Are you sure you want to publish scores for ${selectedTerm.label} - ${schoolLevel.displayName}?",
            fontSize = 13.sp
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = "Consequences:\n• Teachers can NO LONGER enter, update, or delete marks\n• Report cards and transcripts will be locked as official\n• Learner portals will display final ratified competencies",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Spacer(modifier = Modifier.height(12.dp))
          OutlinedTextField(
            value = publishRemarksInput,
            onValueChange = { publishRemarksInput = it },
            label = { Text("Publish Remarks / Ratification Note", fontSize = 11.sp) },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 2
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            showPublishModal = false
            onPublishScores?.invoke(selectedTerm, 2026, schoolLevel, publishRemarksInput)
          },
          colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenPrimary),
          modifier = Modifier.testTag("confirm_publish_button")
        ) {
          Text("Publish & Lock")
        }
      },
      dismissButton = {
        TextButton(onClick = { showPublishModal = false }) {
          Text("Cancel")
        }
      }
    )
  }

  // Unpublish / Unlock Confirmation Dialog
  if (showUnlockModal) {
    AlertDialog(
      onDismissRequest = { showUnlockModal = false },
      icon = {
        Icon(Icons.Default.Warning, contentDescription = null, tint = UgandaCrimson, modifier = Modifier.size(32.dp))
      },
      title = {
        Text("Unlock Scores for Teacher Edits?", fontWeight = FontWeight.Bold, fontSize = 16.sp)
      },
      text = {
        Text(
          text = "Reopening this term will allow teaching staff to amend and resubmit scores for ${selectedTerm.label}. Are you sure you wish to grant edit permissions again?",
          fontSize = 13.sp
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showUnlockModal = false
            onUnpublishScores?.invoke(selectedTerm, 2026, schoolLevel)
          },
          colors = ButtonDefaults.buttonColors(containerColor = UgandaCrimson),
          modifier = Modifier.testTag("confirm_unlock_button")
        ) {
          Text("Unlock for Edits")
        }
      },
      dismissButton = {
        TextButton(onClick = { showUnlockModal = false }) {
          Text("Cancel")
        }
      }
    )
  }
}

@Composable
fun AdminMetricCard(
  title: String,
  value: String,
  subtitle: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  color: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    modifier = modifier
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.15f)),
          contentAlignment = Alignment.Center
        ) {
          Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
        }
        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = color.copy(alpha = 0.6f), modifier = Modifier.size(14.dp))
      }
      Spacer(modifier = Modifier.height(10.dp))
      Text(value, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
      Text(title, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Text(subtitle, fontSize = 10.sp, color = Color.Gray)
    }
  }
}
