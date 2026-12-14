package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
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
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AcademicTerm
import com.example.data.model.AoIRecord
import com.example.data.model.CompetencyLevel
import com.example.data.model.CurriculumGradingConfig
import com.example.data.model.ExamRecord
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarksEntryScreen(
  schoolLevel: SchoolLevel,
  selectedTerm: AcademicTerm,
  students: List<Student>,
  subjects: List<Subject>,
  aoiRecords: List<AoIRecord>,
  examRecords: List<ExamRecord>,
  onSaveExam: (studentId: Long, subjectId: Long, examType: String, marks: Float) -> Unit,
  onDeleteExam: (ExamRecord) -> Unit,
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
  var selectedExamType by remember {
    mutableStateOf("EOT") // Default End of Term
  }
  var marksInput by remember {
    mutableStateOf("75")
  }

  var studentDropdownExpanded by remember { mutableStateOf(false) }
  var subjectDropdownExpanded by remember { mutableStateOf(false) }

  val parsedMarks = marksInput.toFloatOrNull() ?: 0f

  // Calculate live composite preview for Secondary
  val studentAois = remember(selectedStudent, selectedSubject, aoiRecords, selectedTerm) {
    aoiRecords.filter {
      it.studentId == selectedStudent?.id &&
          it.subjectId == selectedSubject?.id &&
          it.term == selectedTerm.name
    }
  }

  val aoiAvg = if (studentAois.isNotEmpty()) studentAois.map { it.scoreOutOf3 }.average().toFloat() else 0f
  val aoi20Percent = (aoiAvg / 3.0f).coerceIn(0f, 1f) * gradingConfig.secondaryAoiWeightPercent
  val exam80Percent = (parsedMarks / 100f).coerceIn(0f, 1f) * gradingConfig.secondaryExamWeightPercent
  val compositeTotal = (aoi20Percent + exam80Percent).coerceIn(0f, 100f)
  val previewLevel = gradingConfig.competencyLevelForOutOf3((compositeTotal / 100f) * 3f)

  // Primary preview
  val primaryGrade = gradingConfig.primaryGradeForScore(parsedMarks)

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
            text = "Examinations & Marks Entry",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
          )
          Text(
            text = if (schoolLevel == SchoolLevel.SECONDARY)
              "End of Term (EOT) & End of Year (EOY) — ${gradingConfig.secondaryExamWeightPercent.toInt()}% Weight"
            else
              "Primary (${gradingConfig.primaryWeightSummary}) & PLE Grading",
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
            .testTag("exam_lock_banner"),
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
                text = if (isLockedForTeacher) "Examinations Published & Locked by Administration" else "Administrative View (Results Published)",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (isLockedForTeacher) UgandaCrimson else UgandaGreenDark
              )
              Text(
                text = if (isLockedForTeacher)
                  "Official terminal marks for ${selectedTerm.label} are ratified and published. Mark entry and modifications are locked for teachers."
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

    // Entry Form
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
            text = if (isLockedForTeacher) "Examination Score Entry (Locked - Read Only)" else "Record Examination Score",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = if (isLockedForTeacher) Color.Gray else UgandaGreenDark
          )

          Spacer(modifier = Modifier.height(14.dp))

          // Student Dropdown
          ExposedDropdownMenuBox(
            expanded = studentDropdownExpanded,
            onExpandedChange = { studentDropdownExpanded = !studentDropdownExpanded }
          ) {
            OutlinedTextField(
              value = selectedStudent?.let { "${it.fullName} (${it.classLevel})" } ?: "Select Learner",
              onValueChange = {},
              readOnly = true,
              label = { Text("Learner") },
              trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = studentDropdownExpanded) },
              modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
                .testTag("exam_student_dropdown")
            )
            ExposedDropdownMenu(
              expanded = studentDropdownExpanded,
              onDismissRequest = { studentDropdownExpanded = false }
            ) {
              relevantStudents.forEach { student ->
                DropdownMenuItem(
                  text = { Text("${student.fullName} (${student.classLevel})") },
                  onClick = {
                    selectedStudent = student
                    studentDropdownExpanded = false
                  }
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          // Subject Dropdown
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
                .testTag("exam_subject_dropdown")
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

          // Exam Type Selector Chips
          Text(
            text = "Exam Category / Assessment Stage:",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
          )
          Spacer(modifier = Modifier.height(6.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
              "EOT" to "End of Term (EOT)",
              "EOY" to "End of Year (EOY)",
              "BOT" to "Beginning (BOT)",
              "MOT" to "Mid-Term (MOT)"
            ).forEach { (type, label) ->
              val isSelected = selectedExamType == type
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .background(if (isSelected) UgandaGreenPrimary else MaterialTheme.colorScheme.surfaceVariant)
                  .clickable { selectedExamType = type }
                  .padding(horizontal = 10.dp, vertical = 6.dp)
              ) {
                Text(
                  text = label,
                  fontSize = 11.sp,
                  color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Marks Input
          OutlinedTextField(
            value = marksInput,
            onValueChange = { input ->
              if (!isLockedForTeacher && (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d*$")))) {
                marksInput = input
              }
            },
            readOnly = isLockedForTeacher,
            label = { Text("Marks Obtained (Out of 100)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("exam_marks_input")
          )

          Spacer(modifier = Modifier.height(12.dp))

          // Live Calculation Preview Card
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
              containerColor = if (schoolLevel == SchoolLevel.SECONDARY)
                UgandaGreenPrimary.copy(alpha = 0.06f)
              else
                UgandaGold.copy(alpha = 0.08f)
            )
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text(
                text = "Live Curriculum Calculation Preview:",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = UgandaGreenDark
              )
              Spacer(modifier = Modifier.height(6.dp))

              if (schoolLevel == SchoolLevel.UPPER_SECONDARY) {
                val isGP = selectedSubject?.code == "GP-A" || selectedSubject?.name?.contains("General Paper", ignoreCase = true) == true
                if (selectedSubject?.isPrincipal == true) {
                  val principalGrade = UgandaCurriculumHelper.getALevelPrincipalGrade(parsedMarks)
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Text(
                      text = "Principal Grade: ${principalGrade.gradeLabel} (${principalGrade.points} Pts)",
                      fontSize = 14.sp,
                      fontWeight = FontWeight.ExtraBold,
                      color = if (principalGrade.isPrincipalPass) UgandaGreenPrimary else UgandaCrimson
                    )
                    Box(
                      modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (principalGrade.isPrincipalPass) UgandaGreenPrimary.copy(alpha = 0.15f) else UgandaCrimson.copy(alpha = 0.15f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                      Text(
                        text = if (principalGrade.isPrincipalPass) "Principal Pass (A-E)" else if (principalGrade.isSubsidiaryPass) "Sub Pass (O)" else "Fail (F)",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (principalGrade.isPrincipalPass) UgandaGreenPrimary else UgandaCrimson
                      )
                    }
                  }
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = "• ${principalGrade.remark} (Contributes up to 6 pts towards the 20-pt UACE total)",
                    fontSize = 11.sp,
                    color = Color.DarkGray
                  )
                } else {
                  val subGrade = UgandaCurriculumHelper.getALevelSubsidiaryGrade(parsedMarks, isGP)
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Text(
                      text = "Subsidiary: ${subGrade.gradeLabel} (${subGrade.points} Pt)",
                      fontSize = 14.sp,
                      fontWeight = FontWeight.Bold,
                      color = if (subGrade.isSubsidiaryPass) UgandaGold else Color.Gray
                    )
                    Text(
                      text = if (isGP) "General Paper (Compulsory)" else "Elective Subsidiary",
                      fontSize = 10.sp,
                      fontWeight = FontWeight.Bold,
                      color = UgandaGreenDark
                    )
                  }
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = "• ${subGrade.remark} (Pass mark is 40% = 1 point towards total 20 pts)",
                    fontSize = 11.sp,
                    color = Color.DarkGray
                  )
                }
              } else if (schoolLevel == SchoolLevel.SECONDARY) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Text(
                    text = "AoI Formative (${gradingConfig.secondaryAoiWeightPercent.toInt()}%): ${UgandaCurriculumHelper.formatScore(aoi20Percent)}% (Avg ${UgandaCurriculumHelper.formatScore(aoiAvg)}/3)",
                    fontSize = 11.sp
                  )
                  Text(
                    text = "Exam (${gradingConfig.secondaryExamWeightPercent.toInt()}%): ${UgandaCurriculumHelper.formatScore(exam80Percent)}%",
                    fontSize = 11.sp
                  )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "Composite: ${UgandaCurriculumHelper.formatScore(compositeTotal)}%",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = UgandaGreenPrimary
                  )
                  CompetencyBadge(level = previewLevel, compact = true)
                }
              } else {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "Grade: ${primaryGrade.gradeLabel} (${primaryGrade.aggregatePoint} Aggregate pt)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = UgandaGreenDark
                  )
                  Text(
                    text = primaryGrade.remark,
                    fontSize = 11.sp,
                    color = Color.Gray
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          // Submit Button
          Button(
            onClick = {
              if (isLockedForTeacher) {
                Toast.makeText(context, "Cannot save: Scores for ${selectedTerm.label} are published by Administration.", Toast.LENGTH_LONG).show()
                return@Button
              }
              val student = selectedStudent
              val subject = selectedSubject
              if (student == null || subject == null) {
                Toast.makeText(context, "Select learner and subject", Toast.LENGTH_SHORT).show()
                return@Button
              }
              if (parsedMarks < 0 || parsedMarks > 100) {
                Toast.makeText(context, "Score must be between 0 and 100", Toast.LENGTH_SHORT).show()
                return@Button
              }
              onSaveExam(student.id, subject.id, selectedExamType, parsedMarks)
              Toast.makeText(context, "Examination mark saved successfully!", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("save_exam_button"),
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
              text = if (isLockedForTeacher) "Locked (Results Published)" else "Save Examination Mark",
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold
            )
          }
        }
      }
    }

    // Recent Exam Records
    item {
      Text(
        text = "Recorded Examination Marks (${examRecords.size})",
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold
      )
    }

    items(examRecords.size) { index ->
      val record = examRecords[index]
      val student = students.firstOrNull { it.id == record.studentId }
      val subject = subjects.firstOrNull { it.id == record.subjectId }

      ExamRecordItemCard(
        record = record,
        studentName = student?.fullName ?: "Learner",
        studentClass = student?.classLevel ?: "",
        subjectName = subject?.name ?: "Subject",
        schoolLevel = schoolLevel,
        gradingConfig = gradingConfig,
        isLocked = isLockedForTeacher,
        onDelete = { onDeleteExam(record) }
      )
    }

    item {
      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}

@Composable
fun ExamRecordItemCard(
  record: ExamRecord,
  studentName: String,
  studentClass: String,
  subjectName: String,
  schoolLevel: SchoolLevel,
  gradingConfig: CurriculumGradingConfig = CurriculumGradingConfig(),
  isLocked: Boolean = false,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    modifier = modifier.fillMaxWidth(),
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
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = studentName,
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = "$subjectName • ${record.examType} Exam • Class $studentClass",
          fontSize = 11.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = "${UgandaCurriculumHelper.formatScore(record.marksObtained)}%",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = UgandaGreenPrimary
          )
          if (schoolLevel == SchoolLevel.UPPER_SECONDARY) {
            val isSubsidiary = subjectName.contains("General Paper", ignoreCase = true) || subjectName.contains("Subsidiary", ignoreCase = true)
            if (isSubsidiary) {
              val subGrade = UgandaCurriculumHelper.getALevelSubsidiaryGrade(record.marksObtained, subjectName.contains("General Paper", ignoreCase = true))
              Text(
                text = "${subGrade.gradeLabel} (${subGrade.points} pt)",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = UgandaGold
              )
            } else {
              val principalGrade = UgandaCurriculumHelper.getALevelPrincipalGrade(record.marksObtained)
              Text(
                text = "Grade ${principalGrade.gradeLabel} (${principalGrade.points} pts)",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (principalGrade.isPrincipalPass) UgandaGreenPrimary else UgandaCrimson
              )
            }
          } else if (schoolLevel == SchoolLevel.PRIMARY) {
            val grade = gradingConfig.primaryGradeForScore(record.marksObtained)
            Text(
              text = "${grade.gradeLabel} (Agg ${grade.aggregatePoint})",
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              color = UgandaGold
            )
          }
        }
        Spacer(modifier = Modifier.width(8.dp))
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
              contentDescription = "Locked Mark",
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
              contentDescription = "Delete Exam",
              tint = Color.Gray,
              modifier = Modifier.size(16.dp)
            )
          }
        }
      }
    }
  }
}
