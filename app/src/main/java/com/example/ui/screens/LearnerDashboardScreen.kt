package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.model.AoIRecord
import com.example.data.model.CompetencyLevel
import com.example.data.model.ExamRecord
import com.example.data.model.SchoolLevel
import com.example.data.model.Student
import com.example.data.model.Subject
import com.example.data.model.UgandaCurriculumHelper
import com.example.ui.components.CompetencyBadge
import com.example.ui.components.LearnerProfileAvatar
import com.example.ui.components.PrimaryDivisionBadge
import com.example.ui.theme.UgandaCrimson
import com.example.ui.theme.UgandaGold
import com.example.ui.theme.UgandaGreenDark
import com.example.ui.theme.UgandaGreenPrimary
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.StudentAcademicSummary

@Composable
fun LearnerDashboardScreen(
  student: Student?,
  selectedTerm: AcademicTerm,
  academicSummary: StudentAcademicSummary?,
  aoiRecords: List<AoIRecord>,
  examRecords: List<ExamRecord>,
  subjects: List<Subject>,
  onViewReportCard: () -> Unit,
  onLogout: () -> Unit,
  onUpdatePhoto: ((String?) -> Unit)? = null,
  onViewProfileSummary: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  var selectedTab by remember { mutableIntStateOf(0) }

  val myAois = aoiRecords.filter { it.studentId == student?.id && it.term == selectedTerm.name }
  val myExams = examRecords.filter { it.studentId == student?.id && it.term == selectedTerm.name }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    item {
      Spacer(modifier = Modifier.height(8.dp))
      // Learner Profile Banner
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("learner_profile_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = UgandaGreenDark),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            LearnerProfileAvatar(
              photoUri = student?.photoUri,
              fullName = student?.fullName ?: "Learner",
              gender = student?.gender ?: "Male",
              size = 56.dp,
              shape = CircleShape,
              borderWidth = 2.dp,
              borderColor = UgandaGold,
              isEditable = true,
              onPhotoSelected = onUpdatePhoto
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = student?.fullName ?: "Learner Name",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
              )
              Text(
                text = "LIN: ${student?.lin ?: "UG-2024-XXXX"}",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = UgandaGold
              )
              Text(
                text = "Class ${student?.classLevel ?: "S.2"} • Stream ${student?.stream ?: "North"} • ${selectedTerm.displayName} 2026",
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.85f)
              )
              if (!student?.combinationCode.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "Combination: ${student?.combinationCode} (${student?.principalSubjects})",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = UgandaGold
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Overall Performance Box
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(Color.Black.copy(alpha = 0.3f))
              .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text(
                text = if (academicSummary?.aLevelOverall != null) "UACE Total Points (UNEB):" else "Terminal Composite Mark:",
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.85f)
              )
              Text(
                text = if (academicSummary?.aLevelOverall != null)
                  "${academicSummary.aLevelOverall.totalPoints} / 20 POINTS"
                else
                  "${UgandaCurriculumHelper.formatScore(academicSummary?.compositeScorePercent ?: 0f)}%",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = UgandaGold
              )
            }

            if (academicSummary?.aLevelOverall != null) {
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .background(if (academicSummary.aLevelOverall.universityEligible) UgandaGreenPrimary else UgandaGold)
                  .padding(horizontal = 10.dp, vertical = 6.dp)
              ) {
                Text(
                  text = if (academicSummary.aLevelOverall.universityEligible) "Degree Qualified" else "Diploma Tier",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (academicSummary.aLevelOverall.universityEligible) Color.White else Color.Black
                )
              }
            } else if (academicSummary?.competencyLevel != null) {
              CompetencyBadge(level = academicSummary.competencyLevel)
            } else if (academicSummary?.primaryDivision != null) {
              PrimaryDivisionBadge(
                division = academicSummary.primaryDivision.division,
                totalAggregate = academicSummary.primaryDivision.totalAggregate
              )
            }
          }
        }
      }
    }

    // Tabs for Learner views
    item {
      TabRow(
        selectedTabIndex = selectedTab,
        containerColor = MaterialTheme.colorScheme.surface,
        indicator = { tabPositions ->
          TabRowDefaults.SecondaryIndicator(
            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
            color = UgandaGreenPrimary
          )
        }
      ) {
        Tab(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          text = { Text("My AoIs (${myAois.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
        )
        Tab(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          text = { Text("My Exams (${myExams.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
        )
        Tab(
          selected = selectedTab == 2,
          onClick = { selectedTab = 2 },
          text = { Text("Attendance", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
        )
      }
    }

    // Tab Content
    if (selectedTab == 0) {
      // Activities of Integration Tab
      if (myAois.isEmpty()) {
        item {
          EmptyStateCard("No Activity of Integration tasks recorded yet for this term.")
        }
      } else {
        items(myAois.size) { index ->
          val aoi = myAois[index]
          val subject = subjects.firstOrNull { it.id == aoi.subjectId }
          LearnerAoICard(aoi = aoi, subjectName = subject?.name ?: "Subject")
        }
      }
    } else if (selectedTab == 1) {
      // Examinations Tab
      if (myExams.isEmpty()) {
        item {
          EmptyStateCard("No examination results published yet for this term.")
        }
      } else {
        items(myExams.size) { index ->
          val exam = myExams[index]
          val subject = subjects.firstOrNull { it.id == exam.subjectId }
          LearnerExamCard(exam = exam, subjectName = subject?.name ?: "Subject")
        }
      }
    } else {
      // Attendance & Conduct Tab
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text("Term 1 Attendance Record", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text("School Days Present:", fontSize = 12.sp)
              Text("62 / 64 Days (96.8%)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = UgandaGreenPrimary)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text("Conduct & Discipline:", fontSize = 12.sp)
              Text("Exemplary (Prefect / Class Captain)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = UgandaGold)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text("Co-Curricular Participation:", fontSize = 12.sp)
              Text("Debating Society, School Choir", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
          }
        }
      }
    }

    // Cumulative Profile & Official Report Card Shortcut Buttons
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (onViewProfileSummary != null) {
          Button(
            onClick = onViewProfileSummary,
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("button_view_my_profile_summary"),
            colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenDark),
            shape = RoundedCornerShape(14.dp)
          ) {
            Icon(Icons.Default.Analytics, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("View Cumulative Progress & Subject Averages", fontSize = 13.sp, fontWeight = FontWeight.Bold)
          }
        }

        Button(
          onClick = onViewReportCard,
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("button_view_my_report_card"),
          colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenPrimary),
          shape = RoundedCornerShape(14.dp)
        ) {
          Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text("View Official MoES Report Card", fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
      }
    }

    item {
      Spacer(modifier = Modifier.height(28.dp))
    }
  }
}

@Composable
fun LearnerAoICard(aoi: AoIRecord, subjectName: String) {
  val level = CompetencyLevel.fromScore(aoi.scoreOutOf3)
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(subjectName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = UgandaGreenDark)
        CompetencyBadge(level = level, compact = true)
      }
      Spacer(modifier = Modifier.height(6.dp))
      Text("Task: ${aoi.topicTitle}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
      Spacer(modifier = Modifier.height(4.dp))
      Text("Skill Evaluated: ${aoi.genericSkill}", fontSize = 11.sp, color = UgandaGold)
      if (aoi.teacherRemarks.isNotBlank()) {
        Spacer(modifier = Modifier.height(6.dp))
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(8.dp)
        ) {
          Text("Teacher's Feedback: “${aoi.teacherRemarks}”", fontSize = 11.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
        }
      }
    }
  }
}

@Composable
fun LearnerExamCard(exam: ExamRecord, subjectName: String) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column {
        Text(subjectName, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text("${exam.examType} Exam", fontSize = 11.sp, color = Color.Gray)
      }
      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = "${UgandaCurriculumHelper.formatScore(exam.marksObtained)}%",
          fontSize = 16.sp,
          fontWeight = FontWeight.ExtraBold,
          color = UgandaGreenPrimary
        )
        val isSubsidiary = subjectName.contains("General Paper", ignoreCase = true) || subjectName.contains("Subsidiary", ignoreCase = true)
        if (isSubsidiary) {
          val subGrade = UgandaCurriculumHelper.getALevelSubsidiaryGrade(exam.marksObtained, subjectName.contains("General Paper", ignoreCase = true))
          Text(
            text = "${subGrade.gradeLabel} (${subGrade.points} pt)",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = UgandaGold
          )
        } else {
          val pGrade = UgandaCurriculumHelper.getALevelPrincipalGrade(exam.marksObtained)
          Text(
            text = "Grade ${pGrade.gradeLabel} (${pGrade.points} pts)",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = if (pGrade.isPrincipalPass) UgandaGreenPrimary else UgandaCrimson
          )
        }
      }
    }
  }
}

@Composable
fun EmptyStateCard(message: String) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
  ) {
    Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
      Text(message, fontSize = 12.sp, color = Color.Gray)
    }
  }
}
