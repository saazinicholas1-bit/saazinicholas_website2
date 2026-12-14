package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import com.example.data.model.AoIRecord
import com.example.data.model.CompetencyLevel
import com.example.data.model.CurriculumGradingConfig
import com.example.data.model.GenericSkill
import com.example.data.model.SchoolLevel
import com.example.data.model.Student
import com.example.data.model.Subject
import com.example.data.model.UgandaCurriculumHelper
import com.example.data.model.UserRole
import com.example.ui.components.CompetencyBadge
import com.example.ui.theme.UgandaCrimson
import com.example.ui.theme.UgandaGold
import com.example.ui.theme.UgandaGreenDark
import com.example.ui.theme.UgandaGreenPrimary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AoIAssessmentScreen(
  schoolLevel: SchoolLevel,
  selectedTerm: AcademicTerm,
  students: List<Student>,
  subjects: List<Subject>,
  aoiRecords: List<AoIRecord>,
  onSaveAoI: (studentId: Long, subjectId: Long, topic: String, skill: String, score: Float, remarks: String) -> Unit,
  onDeleteAoI: (AoIRecord) -> Unit,
  onBack: () -> Unit,
  isScoresPublished: Boolean = false,
  userRole: String? = null,
  gradingConfig: CurriculumGradingConfig = CurriculumGradingConfig(),
  modifier: Modifier = Modifier
) {
  BackHandler(onBack = onBack)
  val context = LocalContext.current
  val isLockedForTeacher = isScoresPublished && userRole != UserRole.ADMIN.name

  val relevantStudents = students.filter { it.schoolLevel == schoolLevel.name }
  val relevantSubjects = subjects.filter { it.schoolLevel == schoolLevel.name }

  var selectedStudent by remember(relevantStudents) {
    mutableStateOf(relevantStudents.firstOrNull())
  }
  var selectedSubject by remember(relevantSubjects) {
    mutableStateOf(relevantSubjects.firstOrNull())
  }
  var topicTitle by remember {
    mutableStateOf("Linear Programming: Optimizing Farming Plot Allocation")
  }
  var selectedSkill by remember {
    mutableStateOf(GenericSkill.PROBLEM_SOLVING)
  }
  var scoreOutOf3 by remember {
    mutableFloatStateOf(2.5f)
  }
  var teacherRemarks by remember {
    mutableStateOf("Demonstrates solid grasp of constraint inequalities and neat graphical representation.")
  }

  var studentDropdownExpanded by remember { mutableStateOf(false) }
  var subjectDropdownExpanded by remember { mutableStateOf(false) }

  // Topic presets according to Ugandan NCDC Curriculum
  val ncdcTopicPresets = listOf(
    "Linear Programming: Optimizing Farming Plot Allocation",
    "Designing a Simple Hydraulic Lift using Recycled Syringes",
    "Investigating Hardness of Water from Local Borehole",
    "Constructing a Model of the Human Alimentary Canal",
    "Public Debate: Regulating Plastic Bags (Kaveera) in Uganda",
    "Developing a Simple Cashbook & Balance Sheet for School Canteen",
    "Designing a Solar Water Purification Unit for Rural Clinics"
  )

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    item {
      Spacer(modifier = Modifier.height(8.dp))
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
      ) {
        IconButton(onClick = onBack) {
          Icon(Icons.Default.ArrowBack, contentDescription = "Back")
        }
        Column {
          Text(
            text = "Activity of Integration (AoI)",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
          )
          Text(
            text = "NCDC Lower Secondary 20% Formative Assessment Tracker",
            fontSize = 12.sp,
            color = UgandaGreenPrimary,
            fontWeight = FontWeight.SemiBold
          )
        }
      }
    }

    if (isScoresPublished) {
      item {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("aoi_lock_banner"),
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(
            containerColor = if (isLockedForTeacher) UgandaCrimson.copy(alpha = 0.12f) else UgandaGreenPrimary.copy(alpha = 0.12f)
          ),
          border = androidx.compose.foundation.BorderStroke(
            1.5.dp,
            if (isLockedForTeacher) UgandaCrimson else UgandaGreenPrimary
          )
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(if (isLockedForTeacher) UgandaCrimson else UgandaGreenPrimary),
              contentAlignment = Alignment.Center
            ) {
              Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = if (isLockedForTeacher) "Scores Published & Locked by Administration" else "Administrative View (Results Published)",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (isLockedForTeacher) UgandaCrimson else UgandaGreenDark
              )
              Text(
                text = if (isLockedForTeacher)
                  "Official marks for ${selectedTerm.label} are published. Teachers cannot record, amend, or delete AoI assessments."
                else
                  "Scores are locked for teaching staff. You are viewing in Administrative Override mode.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface
              )
            }
          }
        }
      }
    }

    // Assessment Entry Card
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
          containerColor = if (isLockedForTeacher) MaterialTheme.colorScheme.surface.copy(alpha = 0.7f) else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = if (isLockedForTeacher) "AoI Performance Entry (Locked - Read Only)" else "Capture New AoI Performance",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = if (isLockedForTeacher) Color.Gray else MaterialTheme.colorScheme.onSurface
          )

          Spacer(modifier = Modifier.height(14.dp))

          // Student Picker Dropdown
          ExposedDropdownMenuBox(
            expanded = studentDropdownExpanded,
            onExpandedChange = { studentDropdownExpanded = !studentDropdownExpanded }
          ) {
            OutlinedTextField(
              value = selectedStudent?.let { "${it.fullName} (${it.classLevel} - ${it.stream})" } ?: "Select Learner",
              onValueChange = {},
              readOnly = true,
              label = { Text("Learner (LIN & Class)") },
              trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = studentDropdownExpanded) },
              modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
                .testTag("aoi_student_dropdown")
            )
            ExposedDropdownMenu(
              expanded = studentDropdownExpanded,
              onDismissRequest = { studentDropdownExpanded = false }
            ) {
              relevantStudents.forEach { student ->
                DropdownMenuItem(
                  text = {
                    Column {
                      Text(student.fullName, fontWeight = FontWeight.Bold)
                      Text("LIN: ${student.lin} • ${student.classLevel}", fontSize = 11.sp, color = Color.Gray)
                    }
                  },
                  onClick = {
                    selectedStudent = student
                    studentDropdownExpanded = false
                  }
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          // Subject Picker Dropdown
          ExposedDropdownMenuBox(
            expanded = subjectDropdownExpanded,
            onExpandedChange = { subjectDropdownExpanded = !subjectDropdownExpanded }
          ) {
            OutlinedTextField(
              value = selectedSubject?.name ?: "Select Subject",
              onValueChange = {},
              readOnly = true,
              label = { Text("Subject") },
              trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subjectDropdownExpanded) },
              modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
                .testTag("aoi_subject_dropdown")
            )
            ExposedDropdownMenu(
              expanded = subjectDropdownExpanded,
              onDismissRequest = { subjectDropdownExpanded = false }
            ) {
              relevantSubjects.forEach { subject ->
                DropdownMenuItem(
                  text = { Text("${subject.name} (${subject.code})") },
                  onClick = {
                    selectedSubject = subject
                    subjectDropdownExpanded = false
                  }
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          // Topic Title Input
          OutlinedTextField(
            value = topicTitle,
            onValueChange = { topicTitle = it },
            label = { Text("Topic / Integration Task Title") },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("aoi_topic_input")
          )

          Spacer(modifier = Modifier.height(8.dp))

          // Quick Topic Chips
          Text(
            text = "Suggested Curriculum Tasks:",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Spacer(modifier = Modifier.height(4.dp))
          LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(ncdcTopicPresets.size) { i ->
              val preset = ncdcTopicPresets[i]
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .background(MaterialTheme.colorScheme.surfaceVariant)
                  .clickable { topicTitle = preset }
                  .padding(horizontal = 8.dp, vertical = 4.dp)
              ) {
                Text(preset, fontSize = 10.sp, maxLines = 1)
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Generic Skill Selector
          Text(
            text = "Generic Skill Evaluated:",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
          )
          Spacer(modifier = Modifier.height(6.dp))
          LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(GenericSkill.values().size) { idx ->
              val skill = GenericSkill.values()[idx]
              val isSelected = skill == selectedSkill
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(10.dp))
                  .background(if (isSelected) UgandaGreenPrimary else MaterialTheme.colorScheme.surfaceVariant)
                  .clickable { selectedSkill = skill }
                  .padding(horizontal = 10.dp, vertical = 6.dp)
              ) {
                Text(
                  text = skill.label,
                  fontSize = 11.sp,
                  color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(18.dp))

          // NCDC Rubric Score Selector (1.0 to 3.0 scale)
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
              containerColor = UgandaGreenPrimary.copy(alpha = 0.05f)
            ),
            border = CardDefaults.outlinedCardBorder().copy(
              brush = androidx.compose.ui.graphics.SolidColor(UgandaGreenPrimary.copy(alpha = 0.2f))
            )
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "NCDC Criterion Score (Out of 3.0):",
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold
                )
                Text(
                  text = UgandaCurriculumHelper.formatScore(scoreOutOf3),
                  fontSize = 20.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = UgandaGreenPrimary
                )
              }

              Spacer(modifier = Modifier.height(6.dp))

              Slider(
                value = scoreOutOf3,
                onValueChange = { scoreOutOf3 = Math.round(it * 10f) / 10f },
                valueRange = 1.0f..3.0f,
                steps = 19, // steps every 0.1
                colors = SliderDefaults.colors(
                  thumbColor = UgandaGreenPrimary,
                  activeTrackColor = UgandaGreenPrimary,
                  inactiveTrackColor = UgandaGreenPrimary.copy(alpha = 0.2f)
                ),
                modifier = Modifier.testTag("aoi_score_slider")
              )

              // Quick Score Buttons
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                listOf(1.0f to "1.0 Basic", 2.0f to "2.0 Moderate", 2.5f to "2.5 High", 3.0f to "3.0 Outst.").forEach { (s, label) ->
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(6.dp))
                      .background(if (scoreOutOf3 == s) UgandaGold else Color.Transparent)
                      .border(1.dp, UgandaGold, RoundedCornerShape(6.dp))
                      .clickable { scoreOutOf3 = s }
                      .padding(horizontal = 6.dp, vertical = 2.dp)
                  ) {
                    Text(
                      text = label,
                      fontSize = 10.sp,
                      color = if (scoreOutOf3 == s) Color.Black else UgandaGreenDark,
                      fontWeight = FontWeight.Bold
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(8.dp))

              val currentLevel = gradingConfig.competencyLevelForOutOf3(scoreOutOf3)
              CompetencyBadge(level = currentLevel)
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = currentLevel.genericDescription,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Teacher Remarks Input
          OutlinedTextField(
            value = teacherRemarks,
            onValueChange = { if (!isLockedForTeacher) teacherRemarks = it },
            readOnly = isLockedForTeacher,
            label = { Text("Teacher Qualitative Formative Remarks") },
            maxLines = 3,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("aoi_remarks_input")
          )

          Spacer(modifier = Modifier.height(16.dp))

          // Save Button
          Button(
            onClick = {
              if (isLockedForTeacher) {
                Toast.makeText(context, "Cannot save: Scores for ${selectedTerm.label} are published by Administration.", Toast.LENGTH_LONG).show()
                return@Button
              }
              val student = selectedStudent
              val subject = selectedSubject
              if (student == null || subject == null) {
                Toast.makeText(context, "Please select learner and subject", Toast.LENGTH_SHORT).show()
                return@Button
              }
              if (topicTitle.isBlank()) {
                Toast.makeText(context, "Please enter an AoI task title", Toast.LENGTH_SHORT).show()
                return@Button
              }
              onSaveAoI(
                student.id,
                subject.id,
                topicTitle.trim(),
                selectedSkill.label,
                scoreOutOf3,
                teacherRemarks.trim()
              )
              Toast.makeText(context, "Activity of Integration saved successfully!", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("save_aoi_button"),
            enabled = !isLockedForTeacher,
            colors = ButtonDefaults.buttonColors(
              containerColor = if (isLockedForTeacher) Color.DarkGray else UgandaGreenPrimary,
              disabledContainerColor = Color.DarkGray.copy(alpha = 0.5f),
              disabledContentColor = Color.White.copy(alpha = 0.7f)
            ),
            shape = RoundedCornerShape(12.dp)
          ) {
            Icon(
              if (isLockedForTeacher) Icons.Default.Lock else Icons.Default.Check,
              contentDescription = null,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = if (isLockedForTeacher) "Locked (Results Published)" else "Save AoI Assessment",
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold
            )
          }
        }
      }
    }

    // Recorded AoIs list
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Recorded AoI Tasks (${aoiRecords.size})",
          fontSize = 16.sp,
          fontWeight = FontWeight.Bold
        )
        Text(
          text = "${selectedTerm.displayName} • 2026",
          fontSize = 12.sp,
          color = UgandaGreenPrimary,
          fontWeight = FontWeight.Bold
        )
      }
    }

    if (aoiRecords.isEmpty()) {
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Icon(Icons.Default.Info, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text("No Activities of Integration recorded yet for this term.", fontSize = 13.sp, color = Color.Gray)
          }
        }
      }
    } else {
      items(aoiRecords.size) { index ->
        val record = aoiRecords[index]
        val student = students.firstOrNull { it.id == record.studentId }
        val subject = subjects.firstOrNull { it.id == record.subjectId }
        AoIRecordItemCard(
          record = record,
          studentName = student?.fullName ?: "Unknown Student",
          studentClass = student?.classLevel ?: "",
          subjectName = subject?.name ?: "Subject",
          isLocked = isLockedForTeacher,
          onDelete = { onDeleteAoI(record) }
        )
      }
    }

    item {
      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}

@Composable
fun AoIRecordItemCard(
  record: AoIRecord,
  studentName: String,
  studentClass: String,
  subjectName: String,
  isLocked: Boolean = false,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier
) {
  val level = CompetencyLevel.fromScore(record.scoreOutOf3)
  val dateFormatted = remember(record.dateMillis) {
    SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(record.dateMillis))
  }

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = studentName,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "$subjectName • Class $studentClass • $dateFormatted",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          CompetencyBadge(level = level, compact = true)
          Spacer(modifier = Modifier.width(6.dp))
          if (isLocked) {
            Box(
              modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(UgandaGold.copy(alpha = 0.15f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                Icons.Default.Lock,
                contentDescription = "Locked Record",
                tint = UgandaGold,
                modifier = Modifier.size(15.dp)
              )
            }
          } else {
            IconButton(
              onClick = onDelete,
              modifier = Modifier.size(32.dp)
            ) {
              Icon(
                Icons.Default.Delete,
                contentDescription = "Delete AoI",
                tint = Color.Gray,
                modifier = Modifier.size(16.dp)
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = "Task: ${record.topicTitle}",
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = UgandaGreenDark
      )

      Spacer(modifier = Modifier.height(4.dp))

      Text(
        text = "Skill: ${record.genericSkill}",
        fontSize = 11.sp,
        color = UgandaGold
      )

      if (record.teacherRemarks.isNotBlank()) {
        Spacer(modifier = Modifier.height(6.dp))
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(8.dp)
        ) {
          Text(
            text = "“${record.teacherRemarks}”",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
          )
        }
      }
    }
  }
}
