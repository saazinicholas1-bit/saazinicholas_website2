package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AcademicTerm
import com.example.data.model.AoIRecord
import com.example.data.model.ClassMarkSheetGenerator
import com.example.data.model.CompetencyLevel
import com.example.data.model.CurriculumGradingConfig
import com.example.data.model.ExamRecord
import com.example.data.model.GeneratedPdfResult
import com.example.data.model.SchoolLevel
import com.example.data.model.Student
import com.example.data.model.Subject
import com.example.data.model.UgandaCurriculumHelper
import com.example.data.model.UgandaReportCardPdfGenerator
import com.example.ui.components.CompetencyBadge
import com.example.ui.components.LearnerProfileAvatar
import com.example.ui.components.PdfReportPreviewDialog
import com.example.ui.components.PrimaryDivisionBadge
import com.example.ui.theme.UgandaCrimson
import com.example.ui.theme.UgandaGold
import com.example.ui.theme.UgandaGreenDark
import com.example.ui.theme.UgandaGreenPrimary
import com.example.ui.viewmodel.FullLearnerReport

@Composable
fun ReportCardScreen(
  report: FullLearnerReport?,
  allStudents: List<Student>,
  currentSchoolLevel: SchoolLevel,
  lowerSecondaryClassReport: UgandaCurriculumHelper.LowerSecondaryClassAggregateReport? = null,
  selectedClassFilter: String = "All",
  onClassFilterChanged: ((String) -> Unit)? = null,
  onSelectStudent: (Long) -> Unit,
  onBack: () -> Unit,
  allSubjects: List<Subject> = emptyList(),
  aoiRecords: List<AoIRecord> = emptyList(),
  examRecords: List<ExamRecord> = emptyList(),
  gradingConfig: CurriculumGradingConfig = CurriculumGradingConfig(),
  isScoresPublished: Boolean = false,
  modifier: Modifier = Modifier
) {
  BackHandler(onBack = onBack)
  val context = LocalContext.current
  var learnerMenuExpanded by remember { mutableStateOf(false) }
  var selectedTab by remember { mutableIntStateOf(0) } // 0: Learner Report Card, 1: Class 20/80 Broadsheet
  var pdfPreviewResult by remember { mutableStateOf<GeneratedPdfResult?>(null) }

  if (pdfPreviewResult != null) {
    PdfReportPreviewDialog(
      pdfResult = pdfPreviewResult!!,
      onDismiss = { pdfPreviewResult = null }
    )
  }

  val isSecondary = currentSchoolLevel == SchoolLevel.SECONDARY
  val relevantStudents = allStudents.filter { it.schoolLevel == currentSchoolLevel.name }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Top Bar
    item {
      Spacer(modifier = Modifier.height(8.dp))
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(onClick = onBack) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
          }
          Column {
            Text(
              text = if (selectedTab == 0) "Automated Learner Report Card" else "Lower Secondary 20/80 Broadsheet",
              fontSize = 17.sp,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = if (isSecondary) "NCDC Statutory Assessment: 20% AoI + 80% Examination" else "Official Uganda MoES Formatted Assessment Report",
              fontSize = 11.sp,
              color = UgandaGreenPrimary,
              fontWeight = FontWeight.SemiBold
            )
          }
        }

        // Action Share Button
        IconButton(
          onClick = {
            if (selectedTab == 1 && lowerSecondaryClassReport != null) {
              val broadsheetText = UgandaCurriculumHelper.formatLowerSecondaryBroadsheetShareText(lowerSecondaryClassReport)
              val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, broadsheetText)
                type = "text/plain"
              }
              context.startActivity(Intent.createChooser(sendIntent, "Share Lower Secondary Broadsheet"))
            } else if (report != null) {
              val shareText = buildShareReportSummary(report)
              val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, shareText)
                type = "text/plain"
              }
              context.startActivity(Intent.createChooser(sendIntent, "Share Learner Report Card"))
            }
          },
          modifier = Modifier.testTag("button_share_report")
        ) {
          Icon(Icons.Default.Share, contentDescription = "Share Report", tint = UgandaGreenPrimary)
        }
      }
    }

    // Secondary Tabs (Report Card vs Class 20/80 Broadsheet)
    if (isSecondary) {
      item {
        TabRow(
          selectedTabIndex = selectedTab,
          containerColor = Color.Transparent,
          contentColor = UgandaGreenPrimary,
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
            text = {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Learner Report Card", fontSize = 12.sp, fontWeight = FontWeight.Bold)
              }
            }
          )
          Tab(
            selected = selectedTab == 1,
            onClick = { selectedTab = 1 },
            text = {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Class 20/80 Broadsheet", fontSize = 12.sp, fontWeight = FontWeight.Bold)
              }
            }
          )
        }
      }
    }

    if (selectedTab == 1 && isSecondary) {
      // ==========================================
      // CLASS 20/80 BROADSHEET & AGGREGATE SUMMARY
      // ==========================================
      item {
        // Class Level Filters
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          listOf("All", "S.1", "S.2", "S.3", "S.4").forEach { cl ->
            FilterChip(
              selected = selectedClassFilter == cl,
              onClick = { onClassFilterChanged?.invoke(cl) },
              label = { Text(cl, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = UgandaGreenPrimary,
                selectedLabelColor = Color.White
              )
            )
          }
        }
      }

      if (lowerSecondaryClassReport == null || lowerSecondaryClassReport.rankedLearners.isEmpty()) {
        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Icon(Icons.Default.TableChart, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(40.dp))
              Spacer(modifier = Modifier.height(8.dp))
              Text("No Lower Secondary assessment records found for this class filter.", color = Color.Gray)
            }
          }
        }
      } else {
        // Class Metrics Summary Card
        item {
          Card(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("lower_sec_broadsheet_summary"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = UgandaGreenDark)
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column {
                  Text(
                    text = "LOWER SECONDARY STATUTORY AGGREGATES",
                    color = UgandaGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                  )
                  Text(
                    text = "${lowerSecondaryClassReport.classLevel} (${lowerSecondaryClassReport.term.displayName} ${lowerSecondaryClassReport.year})",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                  )
                }

                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(UgandaGold)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                  Text(
                    text = "Mean: ${UgandaCurriculumHelper.formatScore(lowerSecondaryClassReport.classMeanCompositePercent)}%",
                    color = Color.Black,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold
                  )
                }
              }

              Spacer(modifier = Modifier.height(14.dp))

              // Side-by-Side 20% AoI vs 80% Exam Mean Cards
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                Box(
                  modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.12f))
                    .padding(10.dp)
                ) {
                  Column {
                    Text("Formative AoI (20%)", fontSize = 10.sp, color = Color.White.copy(alpha = 0.85f))
                    Text(
                      text = "${UgandaCurriculumHelper.formatScore(lowerSecondaryClassReport.classMeanAoiContribution20)}% / 20%",
                      fontSize = 14.sp,
                      fontWeight = FontWeight.ExtraBold,
                      color = UgandaGold
                    )
                    Text(
                      text = "Mean: ${UgandaCurriculumHelper.formatScore(lowerSecondaryClassReport.classMeanAoiOutOf3)}/3.0",
                      fontSize = 10.sp,
                      color = Color.White.copy(alpha = 0.8f)
                    )
                  }
                }

                Box(
                  modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.12f))
                    .padding(10.dp)
                ) {
                  Column {
                    Text("Summative Exam (80%)", fontSize = 10.sp, color = Color.White.copy(alpha = 0.85f))
                    Text(
                      text = "${UgandaCurriculumHelper.formatScore(lowerSecondaryClassReport.classMeanExamContribution80)}% / 80%",
                      fontSize = 14.sp,
                      fontWeight = FontWeight.ExtraBold,
                      color = Color.White
                    )
                    Text(
                      text = "Mean Exam: ${UgandaCurriculumHelper.formatScore(lowerSecondaryClassReport.classMeanExamPercent)}%",
                      fontSize = 10.sp,
                      color = Color.White.copy(alpha = 0.8f)
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(12.dp))

              // UNEB Continuous Assessment Readiness Bar
              Text(
                text = "UNEB CA Continuous Assessment Verification Readiness:",
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.85f)
              )
              Spacer(modifier = Modifier.height(4.dp))
              LinearProgressIndicator(
                progress = { (lowerSecondaryClassReport.unebReadinessRate / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(8.dp)
                  .clip(RoundedCornerShape(4.dp)),
                color = UgandaGold,
                trackColor = Color.White.copy(alpha = 0.2f)
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "${UgandaCurriculumHelper.formatScore(lowerSecondaryClassReport.unebReadinessRate)}% of ${lowerSecondaryClassReport.totalLearners} candidates verified for UNEB submission",
                fontSize = 10.sp,
                color = UgandaGold
              )
            }
          }
        }

        // Competency Distribution Card
        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Text(
                text = "Class Competency Level Breakdown",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
              )
              Spacer(modifier = Modifier.height(8.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                BroadsheetLevelBadge(
                  label = "Level 3 (Outstanding)",
                  count = lowerSecondaryClassReport.level3Count,
                  total = lowerSecondaryClassReport.totalLearners,
                  color = Color(0xFF137333)
                )
                BroadsheetLevelBadge(
                  label = "Level 2 (Moderate)",
                  count = lowerSecondaryClassReport.level2Count,
                  total = lowerSecondaryClassReport.totalLearners,
                  color = Color(0xFFD97706)
                )
                BroadsheetLevelBadge(
                  label = "Level 1 (Basic)",
                  count = lowerSecondaryClassReport.level1Count,
                  total = lowerSecondaryClassReport.totalLearners,
                  color = UgandaCrimson
                )
              }
            }
          }
        }

        // Broadsheet Ranked Learners Table Header
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "CANDIDATE RANKING (20% AoI + 80% EXAM)",
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              color = UgandaGreenDark
            )
            Text(
              text = "${lowerSecondaryClassReport.rankedLearners.size} Learners",
              fontSize = 11.sp,
              color = Color.Gray
            )
          }
        }

        // Broadsheet Items
        itemsIndexed(lowerSecondaryClassReport.rankedLearners) { index, lr ->
          Card(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("broadsheet_learner_item_${lr.student.id}"),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
            border = CardDefaults.outlinedCardBorder().copy(
              brush = androidx.compose.ui.graphics.SolidColor(Color.LightGray.copy(alpha = 0.4f))
            )
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              // Rank Pill
              Box(
                modifier = Modifier
                  .size(32.dp)
                  .clip(CircleShape)
                  .background(
                    if (index == 0) UgandaGold
                    else if (index < 3) UgandaGreenPrimary.copy(alpha = 0.2f)
                    else Color(0xFFF1F5F9)
                  ),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = "#${index + 1}",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = if (index == 0) Color.Black else UgandaGreenDark
                )
              }

              Spacer(modifier = Modifier.width(8.dp))

              LearnerProfileAvatar(
                photoUri = lr.student.photoUri,
                fullName = lr.student.fullName,
                gender = lr.student.gender,
                size = 36.dp,
                shape = CircleShape,
                borderWidth = 1.dp
              )

              Spacer(modifier = Modifier.width(10.dp))

              // Learner Info
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = lr.student.fullName,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color.Black
                )
                Text(
                  text = "LIN: ${lr.student.lin} • ${lr.student.classLevel} (${lr.student.stream})",
                  fontSize = 10.sp,
                  color = Color.Gray
                )
                Row(modifier = Modifier.padding(top = 2.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Text(
                    text = "AoI (20%): ${UgandaCurriculumHelper.formatScore(lr.meanAoiContribution20)}%",
                    fontSize = 10.sp,
                    color = UgandaGold,
                    fontWeight = FontWeight.SemiBold
                  )
                  Text(
                    text = "Exam (80%): ${UgandaCurriculumHelper.formatScore(lr.meanExamContribution80)}%",
                    fontSize = 10.sp,
                    color = UgandaGreenDark,
                    fontWeight = FontWeight.SemiBold
                  )
                }
              }

              Spacer(modifier = Modifier.width(8.dp))

              // Score & Action
              Column(horizontalAlignment = Alignment.End) {
                Text(
                  text = "${UgandaCurriculumHelper.formatScore(lr.overallCompositePercent)}%",
                  fontSize = 15.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = UgandaGreenDark
                )
                Text(
                  text = "${UgandaCurriculumHelper.formatScore(lr.overallCompositeOutOf3)} / 3.0",
                  fontSize = 10.sp,
                  color = Color.DarkGray
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                  CompetencyBadge(level = lr.overallCompetencyLevel, compact = true)
                  Spacer(modifier = Modifier.width(6.dp))
                  IconButton(
                    onClick = {
                      onSelectStudent(lr.student.id)
                      selectedTab = 0
                    },
                    modifier = Modifier.size(24.dp)
                  ) {
                    Icon(
                      Icons.Default.Visibility,
                      contentDescription = "View Individual Report",
                      tint = UgandaGreenPrimary,
                      modifier = Modifier.size(18.dp)
                    )
                  }
                }
              }
            }
          }
        }

        // Subject Matrix Overview
        item {
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "SUBJECT-BY-SUBJECT 20/80 PERFORMANCE MATRIX",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = UgandaGreenDark
          )
        }

        itemsIndexed(lowerSecondaryClassReport.subjectBreakdowns) { _, sub ->
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAF8))
          ) {
            Column(modifier = Modifier.padding(10.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "${sub.subjectName} (${sub.subjectCode})",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color.Black
                )
                Text(
                  text = "Composite: ${UgandaCurriculumHelper.formatScore(sub.meanCompositePercent)}%",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = UgandaGreenDark
                )
              }
              Spacer(modifier = Modifier.height(4.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Text(
                  text = "AoI: ${UgandaCurriculumHelper.formatScore(sub.meanAoiOutOf3)}/3 (${UgandaCurriculumHelper.formatScore(sub.meanAoi20Percent)}%)",
                  fontSize = 10.sp,
                  color = Color.DarkGray
                )
                Text(
                  text = "Exam: ${UgandaCurriculumHelper.formatScore(sub.meanExamScore)}% (${UgandaCurriculumHelper.formatScore(sub.meanExam80Percent)}%)",
                  fontSize = 10.sp,
                  color = Color.DarkGray
                )
                Text(
                  text = "L3: ${sub.level3Count} | L2: ${sub.level2Count} | L1: ${sub.level1Count}",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = UgandaGreenDark
                )
              }
            }
          }
        }

        // Export Broadsheet & Class PDF Report Cards
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Button(
              onClick = {
                val targetClass = if (selectedClassFilter == "All") "S.2" else selectedClassFilter
                val sheet = ClassMarkSheetGenerator.generateMarkSheet(
                  schoolLevel = SchoolLevel.SECONDARY,
                  classLevel = targetClass,
                  streamFilter = "All",
                  term = lowerSecondaryClassReport.term,
                  year = lowerSecondaryClassReport.year,
                  selectedSubject = null,
                  allStudents = allStudents,
                  allSubjects = allSubjects,
                  aoiRecords = aoiRecords,
                  examRecords = examRecords,
                  isPublishedLocked = isScoresPublished,
                  curriculumConfig = gradingConfig
                )
                val classStudents = allStudents.filter {
                  it.schoolLevel == SchoolLevel.SECONDARY.name &&
                    (selectedClassFilter == "All" || it.classLevel == selectedClassFilter)
                }
                pdfPreviewResult = UgandaReportCardPdfGenerator.generateClassBatchReportPdfs(
                  context = context,
                  studentsInClass = classStudents,
                  markSheet = sheet,
                  allSubjects = allSubjects,
                  aoiRecords = aoiRecords,
                  examRecords = examRecords,
                  config = gradingConfig,
                  term = lowerSecondaryClassReport.term,
                  year = lowerSecondaryClassReport.year,
                  isPublishedLocked = isScoresPublished
                )
              },
              modifier = Modifier
                .weight(1f)
                .testTag("button_generate_class_pdf_report_cards"),
              colors = ButtonDefaults.buttonColors(containerColor = UgandaGold),
              shape = RoundedCornerShape(12.dp)
            ) {
              Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("All PDF Report Cards", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            Button(
              onClick = {
                val broadsheetText = UgandaCurriculumHelper.formatLowerSecondaryBroadsheetShareText(lowerSecondaryClassReport)
                val sendIntent = Intent().apply {
                  action = Intent.ACTION_SEND
                  putExtra(Intent.EXTRA_TEXT, broadsheetText)
                  type = "text/plain"
                }
                context.startActivity(Intent.createChooser(sendIntent, "Export Lower Secondary Broadsheet"))
              },
              modifier = Modifier
                .weight(1f)
                .testTag("button_export_lower_sec_broadsheet"),
              colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenPrimary),
              shape = RoundedCornerShape(12.dp)
            ) {
              Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Share Broadsheet", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    } else {
      // ==========================================
      // INDIVIDUAL LEARNER REPORT CARD
      // ==========================================

      // Learner Switcher Pill
      item {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(UgandaGreenPrimary.copy(alpha = 0.08f))
            .border(1.dp, UgandaGreenPrimary.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
            .clickable { learnerMenuExpanded = true }
            .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text(
                text = "Viewing Report For:",
                fontSize = 10.sp,
                color = UgandaGreenDark,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = report?.student?.fullName ?: "Select Learner",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
            }
            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = UgandaGreenPrimary)
          }

          DropdownMenu(
            expanded = learnerMenuExpanded,
            onDismissRequest = { learnerMenuExpanded = false }
          ) {
            relevantStudents.forEach { st ->
              DropdownMenuItem(
                text = {
                  Column {
                    Text(st.fullName, fontWeight = FontWeight.Bold)
                    Text("LIN: ${st.lin} • ${st.classLevel}", fontSize = 11.sp, color = Color.Gray)
                  }
                },
                onClick = {
                  onSelectStudent(st.id)
                  learnerMenuExpanded = false
                }
              )
            }
          }
        }
      }

      if (report == null) {
        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Icon(Icons.Default.School, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(40.dp))
              Spacer(modifier = Modifier.height(8.dp))
              Text("No student selected or data unavailable.", color = Color.Gray)
            }
          }
        }
      } else {
        // Official Report Card Canvas
        item {
          Card(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("official_report_card_view"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            border = CardDefaults.outlinedCardBorder().copy(
              brush = androidx.compose.ui.graphics.SolidColor(UgandaGreenPrimary.copy(alpha = 0.4f))
            )
          ) {
            Column(modifier = Modifier.padding(16.dp)) {

              // School Official Header
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Image(
                  painter = painterResource(id = R.drawable.ic_school_crest),
                  contentDescription = "School Crest",
                  modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .border(2.dp, UgandaGold, CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "KAMPALA MODEL ACADEMY & HIGH SCHOOL",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = UgandaGreenDark
                  )
                  Text(
                    text = "P.O. Box 7062, Kampala, Uganda • Tel: +256 414 123456",
                    fontSize = 9.sp,
                    color = Color.DarkGray
                  )
                  Text(
                    text = "MINISTRY OF EDUCATION AND SPORTS • UNEB CENTRE NO. U3284",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = UgandaGold
                  )
                }
              }

              Spacer(modifier = Modifier.height(10.dp))
              HorizontalDivider(color = UgandaGreenPrimary.copy(alpha = 0.3f), thickness = 1.dp)
              Spacer(modifier = Modifier.height(8.dp))

              // Report Title
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(6.dp))
                  .background(UgandaGreenDark)
                  .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = when (report.student.schoolLevel) {
                    SchoolLevel.UPPER_SECONDARY.name -> "UPPER SECONDARY (UACE) ADVANCED LEVEL REPORT CARD"
                    SchoolLevel.SECONDARY.name -> "LOWER SECONDARY CONTINUOUS ASSESSMENT & TERMINAL REPORT"
                    else -> "PRIMARY CONTINUOUS ASSESSMENT & PROGRESS REPORT"
                  },
                  color = Color.White,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  textAlign = TextAlign.Center
                )
              }

              Spacer(modifier = Modifier.height(12.dp))

              // Learner Bio Grid
              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF7FAF8))
              ) {
                Column(modifier = Modifier.padding(10.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    // Official UNEB Candidate Photo
                    Column(
                      horizontalAlignment = Alignment.CenterHorizontally,
                      modifier = Modifier.padding(end = 12.dp)
                    ) {
                      LearnerProfileAvatar(
                        photoUri = report.student.photoUri,
                        fullName = report.student.fullName,
                        gender = report.student.gender,
                        size = 64.dp,
                        shape = RoundedCornerShape(8.dp),
                        borderWidth = 1.5.dp,
                        borderColor = UgandaGreenDark
                      )
                      Spacer(modifier = Modifier.height(3.dp))
                      Box(
                        modifier = Modifier
                          .clip(RoundedCornerShape(3.dp))
                          .background(UgandaGreenPrimary.copy(alpha = 0.15f))
                          .padding(horizontal = 4.dp, vertical = 1.dp)
                      ) {
                        Text(
                          text = "CANDIDATE",
                          fontSize = 7.5.sp,
                          fontWeight = FontWeight.Bold,
                          color = UgandaGreenDark
                        )
                      }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                      BioField("LEARNER'S NAME", report.student.fullName)
                      BioField("LIN", report.student.lin)
                      BioField("GENDER", report.student.gender)
                      if (report.student.schoolLevel == SchoolLevel.UPPER_SECONDARY.name) {
                        BioField("COMBINATION", report.student.combinationCode.ifBlank { "A-LEVEL" })
                      }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                      BioField("CLASS & STREAM", "${report.student.classLevel} (${report.student.stream})")
                      BioField("TERM & YEAR", "${report.term.displayName} • ${report.year}")
                      BioField("PARENT/GUARDIAN", report.student.guardianName)
                      if (report.student.schoolLevel == SchoolLevel.UPPER_SECONDARY.name) {
                        BioField("SUBSIDIARIES", report.student.subsidiarySubjects.ifBlank { "General Paper + Elective" })
                      }
                    }
                  }
                }
              }

              Spacer(modifier = Modifier.height(14.dp))

              // Assessment Details Table
              if (report.student.schoolLevel == SchoolLevel.UPPER_SECONDARY.name) {
                // A-Level / UACE Table (3 Principals + 2 Subsidiaries)
                val principals = report.aLevelResults.filter { it.isPrincipal }
                val subsidiaries = report.aLevelResults.filter { !it.isPrincipal }

                // Principle Subjects Section
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "PRINCIPAL SUBJECTS (3 COMPULSORY)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = UgandaGreenDark
                  )
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(6.dp))
                      .background(UgandaGold.copy(alpha = 0.2f))
                      .padding(horizontal = 8.dp, vertical = 2.dp)
                  ) {
                    Text("Max 18 Pts (A=6 to E=2)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF78350F))
                  }
                }
                Spacer(modifier = Modifier.height(6.dp))

                // Table Header
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .background(UgandaGreenPrimary.copy(alpha = 0.15f))
                    .padding(vertical = 6.dp, horizontal = 4.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text("Subject", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(2f))
                  Text("Mark %", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                  Text("Grade", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                  Text("Points", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                  Text("Classification", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.8f), textAlign = TextAlign.Center)
                }

                principals.forEach { res ->
                  HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f), thickness = 0.5.dp)
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(vertical = 8.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Column(modifier = Modifier.weight(2f)) {
                      Text(res.subjectName, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                      Text(res.subjectCode, fontSize = 9.sp, color = Color.Gray)
                    }
                    Text("${res.marksObtained.toInt()}%", fontSize = 11.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, color = Color.Black)
                    Text(
                      text = res.grade.gradeLabel,
                      fontSize = 12.sp,
                      fontWeight = FontWeight.ExtraBold,
                      modifier = Modifier.weight(1f),
                      textAlign = TextAlign.Center,
                      color = if (res.grade.isPrincipalPass) UgandaGreenPrimary else UgandaCrimson
                    )
                    Text(
                      text = "${res.grade.points} pts",
                      fontSize = 11.sp,
                      fontWeight = FontWeight.Bold,
                      modifier = Modifier.weight(1f),
                      textAlign = TextAlign.Center,
                      color = UgandaGold
                    )
                    Box(modifier = Modifier.weight(1.8f), contentAlignment = Alignment.Center) {
                      Box(
                        modifier = Modifier
                          .clip(RoundedCornerShape(4.dp))
                          .background(
                            if (res.grade.isPrincipalPass) UgandaGreenPrimary.copy(alpha = 0.12f)
                            else if (res.grade.isSubsidiaryPass) UgandaGold.copy(alpha = 0.2f)
                            else UgandaCrimson.copy(alpha = 0.12f)
                          )
                          .padding(horizontal = 6.dp, vertical = 2.dp)
                      ) {
                        Text(
                          text = if (res.grade.isPrincipalPass) "Principal Pass" else if (res.grade.isSubsidiaryPass) "Sub Pass (O)" else "Fail (F)",
                          fontSize = 9.sp,
                          fontWeight = FontWeight.Bold,
                          color = if (res.grade.isPrincipalPass) UgandaGreenPrimary else if (res.grade.isSubsidiaryPass) Color(0xFF78350F) else UgandaCrimson
                        )
                      }
                    }
                  }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Subsidiary Subjects Section
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "SUBSIDIARY SUBJECTS (2 COMPULSORY)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = UgandaGreenDark
                  )
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(6.dp))
                      .background(UgandaGreenPrimary.copy(alpha = 0.12f))
                      .padding(horizontal = 8.dp, vertical = 2.dp)
                  ) {
                    Text("Max 2 Pts (Pass = 1 pt each)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = UgandaGreenDark)
                  }
                }
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .background(UgandaGold.copy(alpha = 0.15f))
                    .padding(vertical = 6.dp, horizontal = 4.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text("Subsidiary Subject", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(2.5f))
                  Text("Mark %", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                  Text("Grade", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.2f), textAlign = TextAlign.Center)
                  Text("Points", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                }

                subsidiaries.forEach { res ->
                  HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f), thickness = 0.5.dp)
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(vertical = 8.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Column(modifier = Modifier.weight(2.5f)) {
                      Text(res.subjectName, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                      val subLabel = if (res.isGeneralPaper) {
                        "Compulsory for all A-Level Learners"
                      } else {
                        val offersEconomics = report.student.principalSubjects.contains("Economics", ignoreCase = true)
                        val offersPrincipalMath = report.student.principalSubjects.contains("Mathematics", ignoreCase = true)
                        when {
                          offersEconomics && !offersPrincipalMath && res.subjectName.contains("Mathematics", ignoreCase = true) ->
                            "Mandatory: Economics without Principal Math (Sub-Math Required)"
                          offersEconomics && offersPrincipalMath && res.subjectName.contains("ICT", ignoreCase = true) ->
                            "Mandatory: Economics with Principal Math (Sub-ICT Required)"
                          else -> "Elective Subsidiary Subject"
                        }
                      }
                      Text(
                        text = subLabel,
                        fontSize = 9.sp,
                        color = if (res.isGeneralPaper) UgandaGold else if (subLabel.startsWith("Mandatory")) UgandaGreenDark else Color.Gray,
                        fontWeight = if (res.isGeneralPaper || subLabel.startsWith("Mandatory")) FontWeight.Bold else FontWeight.Normal
                      )
                    }
                    Text("${res.marksObtained.toInt()}%", fontSize = 11.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, color = Color.Black)
                    Text(
                      text = res.grade.gradeLabel,
                      fontSize = 11.sp,
                      fontWeight = FontWeight.Bold,
                      modifier = Modifier.weight(1.2f),
                      textAlign = TextAlign.Center,
                      color = if (res.grade.isSubsidiaryPass) UgandaGreenPrimary else UgandaCrimson
                    )
                    Text(
                      text = "${res.grade.points} pt",
                      fontSize = 11.sp,
                      fontWeight = FontWeight.Bold,
                      modifier = Modifier.weight(1f),
                      textAlign = TextAlign.Center,
                      color = if (res.grade.points > 0) UgandaGold else Color.Gray
                    )
                  }
                }
              } else if (report.student.schoolLevel == SchoolLevel.SECONDARY.name) {
                // ==========================================
                // NCDC LOWER SECONDARY CONTINUOUS ASSESSMENT (20% AoI + 80% EXAM)
                // ==========================================
                val secAgg = report.lowerSecondaryAggregate

                // Statutory Formula Explainer Banner
                Card(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                  shape = RoundedCornerShape(10.dp),
                  colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8F4)),
                  border = CardDefaults.outlinedCardBorder().copy(
                    brush = androidx.compose.ui.graphics.SolidColor(UgandaGreenPrimary.copy(alpha = 0.3f))
                  )
                ) {
                  Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Icon(
                      Icons.Default.Calculate,
                      contentDescription = null,
                      tint = UgandaGreenPrimary,
                      modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                      Text(
                        text = "NCDC STATUTORY WEIGHTING FORMULA (MoES UGANDA)",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = UgandaGreenDark
                      )
                      Text(
                        text = "Composite % = [AoI Avg / 3.0 × 20%] + [Exam / 100 × 80%] • Scaled out of 3.0",
                        fontSize = 10.sp,
                        color = Color.DarkGray
                      )
                    }
                  }
                }

                // 20% AoI and 80% Exam Aggregate Breakdown Cards
                if (secAgg != null) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                  ) {
                    // AoI Component Box
                    Box(
                      modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(UgandaGold.copy(alpha = 0.12f))
                        .border(1.dp, UgandaGold.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                        .padding(8.dp)
                    ) {
                      Column {
                        Text("AoI Component (20%)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF78350F))
                        Text(
                          text = "${UgandaCurriculumHelper.formatScore(secAgg.meanAoiContribution20)}% / 20%",
                          fontSize = 14.sp,
                          fontWeight = FontWeight.ExtraBold,
                          color = Color(0xFF78350F)
                        )
                        Text(
                          text = "AoI Mean: ${UgandaCurriculumHelper.formatScore(secAgg.meanAoiOutOf3)}/3.0",
                          fontSize = 9.sp,
                          color = Color.DarkGray
                        )
                      }
                    }

                    // Exam Component Box
                    Box(
                      modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(UgandaGreenPrimary.copy(alpha = 0.1f))
                        .border(1.dp, UgandaGreenPrimary.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                        .padding(8.dp)
                    ) {
                      Column {
                        Text("Exam Component (80%)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = UgandaGreenDark)
                        Text(
                          text = "${UgandaCurriculumHelper.formatScore(secAgg.meanExamContribution80)}% / 80%",
                          fontSize = 14.sp,
                          fontWeight = FontWeight.ExtraBold,
                          color = UgandaGreenDark
                        )
                        Text(
                          text = "Exam Mean: ${UgandaCurriculumHelper.formatScore(secAgg.meanExamPercent)}%",
                          fontSize = 9.sp,
                          color = Color.DarkGray
                        )
                      }
                    }

                    // Composite Score Box
                    Box(
                      modifier = Modifier
                        .weight(1.1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(UgandaGreenDark)
                        .padding(8.dp)
                    ) {
                      Column {
                        Text("Composite Aggregate", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = UgandaGold)
                        Text(
                          text = "${UgandaCurriculumHelper.formatScore(secAgg.overallCompositePercent)}%",
                          fontSize = 14.sp,
                          fontWeight = FontWeight.ExtraBold,
                          color = Color.White
                        )
                        Text(
                          text = "${UgandaCurriculumHelper.formatScore(secAgg.overallCompositeOutOf3)} / 3.0",
                          fontSize = 9.sp,
                          color = Color.White.copy(alpha = 0.85f)
                        )
                      }
                    }
                  }
                  Spacer(modifier = Modifier.height(12.dp))
                }

                // Table Header
                Text(
                  text = "NCDC COMPETENCY EVALUATION TABLE (20% AoI + 80% EXAM)",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  color = UgandaGreenDark
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .background(UgandaGreenPrimary.copy(alpha = 0.15f))
                    .padding(vertical = 6.dp, horizontal = 4.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text("Subject", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(2.2f))
                  Text("AoI /3 (20%)", fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.6f), textAlign = TextAlign.Center)
                  Text("Exam (80%)", fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.6f), textAlign = TextAlign.Center)
                  Text("Total %", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.2f), textAlign = TextAlign.Center)
                  Text("Score /3", fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.1f), textAlign = TextAlign.Center)
                  Text("Level", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.4f), textAlign = TextAlign.Center)
                }

                report.secondaryResults.forEach { res ->
                  HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f), thickness = 0.5.dp)
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(vertical = 8.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Column(modifier = Modifier.weight(2.2f)) {
                      Text(res.subjectName, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                      Text(res.subjectCode, fontSize = 9.sp, color = Color.Gray)
                    }
                    Text(
                      text = "${UgandaCurriculumHelper.formatScore(res.aoiAverageOutOf3)} (${UgandaCurriculumHelper.formatScore(res.aoiContributionPercent)}%)",
                      fontSize = 9.sp,
                      modifier = Modifier.weight(1.6f),
                      textAlign = TextAlign.Center,
                      color = Color(0xFF78350F)
                    )
                    Text(
                      text = "${UgandaCurriculumHelper.formatScore(res.examScorePercent)}% (${UgandaCurriculumHelper.formatScore(res.examContributionPercent)}%)",
                      fontSize = 9.sp,
                      modifier = Modifier.weight(1.6f),
                      textAlign = TextAlign.Center,
                      color = Color.Black
                    )
                    Text(
                      text = "${UgandaCurriculumHelper.formatScore(res.compositePercentage)}%",
                      fontSize = 11.sp,
                      fontWeight = FontWeight.Bold,
                      modifier = Modifier.weight(1.2f),
                      textAlign = TextAlign.Center,
                      color = UgandaGreenDark
                    )
                    Text(
                      text = UgandaCurriculumHelper.formatScore(res.compositeScoreOutOf3),
                      fontSize = 10.sp,
                      fontWeight = FontWeight.SemiBold,
                      modifier = Modifier.weight(1.1f),
                      textAlign = TextAlign.Center,
                      color = Color.DarkGray
                    )
                    Box(modifier = Modifier.weight(1.4f), contentAlignment = Alignment.Center) {
                      CompetencyBadge(level = res.competencyLevel, compact = true)
                    }
                  }

                  // Individual Papers breakdown & Teacher's Comments
                  if (res.paperResults.isNotEmpty() || res.teacherComment.isNotBlank()) {
                    Column(
                      modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp, end = 4.dp, bottom = 6.dp)
                        .background(Color(0xFFF8FAFC), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                      if (res.paperResults.isNotEmpty()) {
                        Row(
                          modifier = Modifier.fillMaxWidth(),
                          horizontalArrangement = Arrangement.spacedBy(6.dp),
                          verticalAlignment = Alignment.CenterVertically
                        ) {
                          Text(
                            text = "Papers:",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64748B)
                          )
                          res.paperResults.forEach { paper ->
                            Box(
                              modifier = Modifier
                                .background(Color(0xFFE2E8F0), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                              Text(
                                text = "P${paper.paperNumber}: ${UgandaCurriculumHelper.formatScore(paper.percentageScore)}% [${paper.weightPercent.toInt()}% wt]",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1E293B)
                              )
                            }
                          }
                        }
                      }
                      if (res.teacherComment.isNotBlank()) {
                        if (res.paperResults.isNotEmpty()) Spacer(modifier = Modifier.height(3.dp))
                        Text(
                          text = "Remarks: \"${res.teacherComment}\"",
                          fontSize = 8.5.sp,
                          fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                          color = Color(0xFF475569)
                        )
                      }
                    }
                  }
                }

                // Generic Skills Demonstrated
                if (secAgg != null && secAgg.genericSkillsAcquired.isNotEmpty()) {
                  Spacer(modifier = Modifier.height(10.dp))
                  Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFAFA)),
                    border = CardDefaults.outlinedCardBorder().copy(
                      brush = androidx.compose.ui.graphics.SolidColor(Color.LightGray.copy(alpha = 0.5f))
                    )
                  ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                      Text(
                        text = "21ST CENTURY GENERIC SKILLS DEMONSTRATED:",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = UgandaGreenDark
                      )
                      Spacer(modifier = Modifier.height(4.dp))
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                      ) {
                        secAgg.genericSkillsAcquired.forEach { skill ->
                          Box(
                            modifier = Modifier
                              .clip(RoundedCornerShape(6.dp))
                              .background(UgandaGreenPrimary.copy(alpha = 0.1f))
                              .padding(horizontal = 8.dp, vertical = 3.dp)
                          ) {
                            Text(skill, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = UgandaGreenDark)
                          }
                        }
                      }
                    }
                  }
                }

                // UNEB Continuous Assessment Verification Banner
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                      if (secAgg?.unebAssessmentReady == true) Color(0xFFDCFCE7) else Color(0xFFFEF3C7)
                    )
                    .border(
                      0.5.dp,
                      if (secAgg?.unebAssessmentReady == true) Color(0xFF16A34A) else Color(0xFFD97706),
                      RoundedCornerShape(8.dp)
                    )
                    .padding(10.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(
                    Icons.Default.Verified,
                    contentDescription = null,
                    tint = if (secAgg?.unebAssessmentReady == true) Color(0xFF16A34A) else Color(0xFFD97706),
                    modifier = Modifier.size(18.dp)
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Column {
                    Text(
                      text = if (secAgg?.unebAssessmentReady == true)
                        "UNEB CONTINUOUS ASSESSMENT: VERIFIED FOR SUBMISSION"
                      else
                        "UNEB CONTINUOUS ASSESSMENT: INCOMPLETE FORMAL AoI RECORDS",
                      fontSize = 10.sp,
                      fontWeight = FontWeight.Bold,
                      color = if (secAgg?.unebAssessmentReady == true) Color(0xFF14532D) else Color(0xFF78350F)
                    )
                    Text(
                      text = if (secAgg?.unebAssessmentReady == true)
                        "Statutory 20% formative scores validated across all required core curriculum subjects."
                      else
                        "Ensure formative AoI records are captured for at least 4 core subjects before national candidate transmission.",
                      fontSize = 9.sp,
                      color = Color.DarkGray
                    )
                  }
                }
              } else {
                // Primary Curriculum Table
                Text(
                  text = "PRIMARY EXAMINATION PERFORMANCE & AGGREGATES",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  color = UgandaGreenDark
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .background(UgandaGold.copy(alpha = 0.2f))
                    .padding(vertical = 6.dp, horizontal = 4.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text("Subject", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(2.2f))
                  Text("BOT", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                  Text("MOT", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                  Text("EOT", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                  Text("Final", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                  Text("Grade", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.2f), textAlign = TextAlign.Center)
                }

                report.primaryResults.forEach { res ->
                  HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f), thickness = 0.5.dp)
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(vertical = 8.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Text(res.subjectName, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(2.2f), color = Color.Black)
                    Text(res.botScore?.let { "${it.toInt()}%" } ?: "-", fontSize = 10.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, color = Color.Black)
                    Text(res.motScore?.let { "${it.toInt()}%" } ?: "-", fontSize = 10.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, color = Color.Black)
                    Text("${res.eotScore.toInt()}%", fontSize = 10.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, color = Color.Black)
                    Text("${res.finalPercentage.toInt()}%", fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, color = UgandaGreenDark)
                    Text("${res.grade.gradeLabel} (${res.grade.aggregatePoint})", fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.2f), textAlign = TextAlign.Center, color = UgandaGold)
                  }
                }
              }

              Spacer(modifier = Modifier.height(14.dp))
              HorizontalDivider(color = UgandaGreenPrimary.copy(alpha = 0.3f), thickness = 1.dp)
              Spacer(modifier = Modifier.height(10.dp))

              // Overall Summary Box
              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F7F3))
              ) {
                Column(modifier = Modifier.padding(12.dp)) {
                  if (report.aLevelOverallResult != null) {
                    // A-Level UACE Overall Summary
                    val uace = report.aLevelOverallResult
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically
                    ) {
                      Column {
                        Text(
                          text = "OVERALL UACE ADVANCED LEVEL POINTS:",
                          fontSize = 11.sp,
                          fontWeight = FontWeight.Bold,
                          color = UgandaGreenDark
                        )
                        Text(
                          text = "${uace.totalPoints} / 20 POINTS",
                          fontSize = 20.sp,
                          fontWeight = FontWeight.ExtraBold,
                          color = UgandaGold
                        )
                        Text(
                          text = uace.standingSummary,
                          fontSize = 11.sp,
                          fontWeight = FontWeight.SemiBold,
                          color = UgandaGreenDark
                        )
                      }

                      Box(
                        modifier = Modifier
                          .clip(RoundedCornerShape(8.dp))
                          .background(if (uace.universityEligible) UgandaGreenPrimary else UgandaCrimson)
                          .padding(horizontal = 10.dp, vertical = 6.dp)
                      ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                          Text(
                            text = if (uace.universityEligible) "UNIVERSITY ELIGIBLE" else "NO DIRECT ADMISSION",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                          )
                          Text(
                            text = "${uace.principalPassesCount} Principal Passes",
                            fontSize = 9.sp,
                            color = Color.White.copy(alpha = 0.9f)
                          )
                        }
                      }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                      text = "• 3 Principal Passes: ${uace.principalPassesCount}/3  |  Subsidiary Passes: ${uace.subsidiaryPassesCount}/2 (GP Compulsory)",
                      fontSize = 10.sp,
                      color = Color.DarkGray
                    )
                  } else {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically
                    ) {
                      Column {
                        Text(
                          text = "OVERALL TERMINAL STANDING:",
                          fontSize = 11.sp,
                          fontWeight = FontWeight.Bold,
                          color = UgandaGreenDark
                        )
                        Text(
                          text = "Composite Average: ${UgandaCurriculumHelper.formatScore(report.overallCompositePercent)}%",
                          fontSize = 14.sp,
                          fontWeight = FontWeight.ExtraBold,
                          color = UgandaGreenPrimary
                        )
                        if (report.student.schoolLevel == SchoolLevel.SECONDARY.name && report.lowerSecondaryAggregate != null) {
                          Text(
                            text = "Scale out of 3.0: ${UgandaCurriculumHelper.formatScore(report.lowerSecondaryAggregate.overallCompositeOutOf3)} / 3.0",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.DarkGray
                          )
                        }
                      }

                      if (report.overallCompetencyLevel != null) {
                        CompetencyBadge(level = report.overallCompetencyLevel)
                      } else if (report.primaryOverallDivision != null) {
                        PrimaryDivisionBadge(
                          division = report.primaryOverallDivision.division,
                          totalAggregate = report.primaryOverallDivision.totalAggregate
                        )
                      }
                    }
                  }
                }
              }

              Spacer(modifier = Modifier.height(14.dp))

              // Class Teacher's Remarks
              RemarkBlock(
                title = "Class Teacher's Continuous Assessment Remarks:",
                remark = report.classTeacherRemark,
                signee = "Tr. Musoke Herbert (B.Ed)",
                status = "Signed & Endorsed"
              )

              if (report.student.schoolLevel == SchoolLevel.SECONDARY.name && report.lowerSecondaryAggregate != null) {
                Spacer(modifier = Modifier.height(10.dp))
                // Director of Studies (DOS) Remarks
                RemarkBlock(
                  title = "Director of Studies (DOS) Assessment Certification:",
                  remark = report.lowerSecondaryAggregate.dosComment,
                  signee = "Mr. Kigozi Robert (M.Ed - Dean of Studies)",
                  status = "Verified for UNEB",
                  accentColor = Color(0xFF2563EB)
                )
              }

              Spacer(modifier = Modifier.height(10.dp))

              // Headteacher's Endorsement & Stamp
              RemarkBlock(
                title = "Headteacher's Formal Remarks & Next Term Notice:",
                remark = report.headteacherRemark,
                signee = "Br. Anthony Ssebunya (Headteacher)",
                status = "Official Stamp Affixed",
                accentColor = UgandaGold
              )

              Spacer(modifier = Modifier.height(10.dp))

              // Next Term Dates and Notice
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(8.dp))
                  .background(Color(0xFFFEF3C7))
                  .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(Icons.Default.Verified, contentDescription = null, tint = UgandaGold, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Next Term Begins: 18th May 2026 • Requirements: Clear 50% fees upon arrival.",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF78350F)
                )
              }
            }
          }
        }

        // PDF Report Card, Share & Print Action Buttons
        item {
          val computeStudentSheet = {
            if (allSubjects.isNotEmpty()) {
              ClassMarkSheetGenerator.generateMarkSheet(
                schoolLevel = currentSchoolLevel,
                classLevel = report.student.classLevel,
                streamFilter = "All",
                term = report.term,
                year = report.year,
                selectedSubject = null,
                allStudents = allStudents,
                allSubjects = allSubjects,
                aoiRecords = aoiRecords,
                examRecords = examRecords,
                isPublishedLocked = isScoresPublished,
                curriculumConfig = gradingConfig
              )
            } else null
          }

          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
              onClick = {
                val markSheet = computeStudentSheet()
                pdfPreviewResult = UgandaReportCardPdfGenerator.generateStudentReportPdf(
                  context = context,
                  report = report,
                  markSheet = markSheet,
                  config = gradingConfig,
                  isPublishedLocked = isScoresPublished
                )
              },
              modifier = Modifier
                .fillMaxWidth()
                .testTag("button_generate_student_pdf"),
              colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenPrimary),
              shape = RoundedCornerShape(12.dp)
            ) {
              Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("Generate Official Ugandan PDF Report Card", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              OutlinedButton(
                onClick = {
                  val shareText = buildShareReportSummary(report)
                  val sendIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_TEXT, shareText)
                    type = "text/plain"
                  }
                  val shareIntent = Intent.createChooser(sendIntent, "Send Report to Parent (${report.student.guardianName})")
                  context.startActivity(shareIntent)
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
              ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Summary", fontSize = 12.sp, fontWeight = FontWeight.Bold)
              }

              OutlinedButton(
                onClick = {
                  val markSheet = computeStudentSheet()
                  val pdf = UgandaReportCardPdfGenerator.generateStudentReportPdf(
                    context = context,
                    report = report,
                    markSheet = markSheet,
                    config = gradingConfig,
                    isPublishedLocked = isScoresPublished
                  )
                  UgandaReportCardPdfGenerator.printPdfDocument(context, pdf.file, pdf.fileName)
                },
                modifier = Modifier
                  .weight(1f)
                  .testTag("button_print_student_pdf"),
                shape = RoundedCornerShape(12.dp)
              ) {
                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Print PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }
    }

    item {
      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}

@Composable
fun BroadsheetLevelBadge(label: String, count: Int, total: Int, color: Color) {
  val pct = if (total > 0) (count.toFloat() / total.toFloat()) * 100f else 0f
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = "$count (${UgandaCurriculumHelper.formatScore(pct, 0)}%)",
      fontSize = 13.sp,
      fontWeight = FontWeight.ExtraBold,
      color = color
    )
    Text(label, fontSize = 9.sp, color = Color.Gray)
  }
}

@Composable
fun BioField(label: String, value: String) {
  Row(modifier = Modifier.padding(vertical = 2.dp)) {
    Text(
      text = "$label: ",
      fontSize = 9.sp,
      fontWeight = FontWeight.Bold,
      color = Color.Gray
    )
    Text(
      text = value,
      fontSize = 10.sp,
      fontWeight = FontWeight.SemiBold,
      color = Color.Black
    )
  }
}

@Composable
fun RemarkBlock(
  title: String,
  remark: String,
  signee: String,
  status: String,
  accentColor: Color = UgandaGreenPrimary
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(8.dp))
      .background(Color(0xFFFAFAFA))
      .border(0.5.dp, Color.LightGray, RoundedCornerShape(8.dp))
      .padding(10.dp)
  ) {
    Text(
      text = title,
      fontSize = 11.sp,
      fontWeight = FontWeight.Bold,
      color = accentColor
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = "“$remark”",
      fontSize = 11.sp,
      color = Color(0xFF2D3748),
      fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
    )
    Spacer(modifier = Modifier.height(6.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = signee,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        color = Color.Black
      )
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = accentColor, modifier = Modifier.size(12.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = status,
          fontSize = 9.sp,
          fontWeight = FontWeight.SemiBold,
          color = accentColor
        )
      }
    }
  }
}

fun buildShareReportSummary(report: FullLearnerReport): String {
  if (report.student.schoolLevel == SchoolLevel.SECONDARY.name && report.lowerSecondaryAggregate != null) {
    return UgandaCurriculumHelper.formatLowerSecondaryReportShareText(
      agg = report.lowerSecondaryAggregate,
      term = report.term,
      year = report.year
    )
  }

  val sb = StringBuilder()
  sb.appendLine("==========================================")
  sb.appendLine("KAMPALA MODEL ACADEMY & HIGH SCHOOL")
  sb.appendLine("OFFICIAL ACADEMIC PROGRESS REPORT")
  sb.appendLine("==========================================")
  sb.appendLine("Learner: ${report.student.fullName}")
  sb.appendLine("LIN: ${report.student.lin}")
  sb.appendLine("Class: ${report.student.classLevel} (${report.student.stream})")
  sb.appendLine("Term: ${report.term.displayName} • ${report.year}")
  sb.appendLine("Parent/Guardian: ${report.student.guardianName}")
  sb.appendLine("------------------------------------------")

  if (report.student.schoolLevel == SchoolLevel.UPPER_SECONDARY.name) {
    sb.appendLine("UPPER SECONDARY (UACE A-LEVEL 20-POINT SYSTEM):")
    sb.appendLine("Combination: ${report.student.combinationCode}")
    sb.appendLine("Principal Subjects (3 Compulsory):")
    report.aLevelResults.filter { it.isPrincipal }.forEach { r ->
      sb.appendLine("• ${r.subjectName} (${r.subjectCode}): ${r.marksObtained.toInt()}% - Grade ${r.grade.gradeLabel} (${r.grade.points} pts) [${if (r.grade.isPrincipalPass) "Principal Pass" else "Subsidiary Pass"}]")
    }
    sb.appendLine("Subsidiary Subjects (2 Compulsory):")
    report.aLevelResults.filter { !it.isPrincipal }.forEach { r ->
      sb.appendLine("• ${r.subjectName}: ${r.marksObtained.toInt()}% - ${r.grade.gradeLabel} (${r.grade.points} pt)")
    }
    sb.appendLine("------------------------------------------")
    val uace = report.aLevelOverallResult
    if (uace != null) {
      sb.appendLine("TOTAL UACE SCORE: ${uace.totalPoints} / 20 POINTS")
      sb.appendLine("Principal Passes: ${uace.principalPassesCount}/3 | Subsidiary Passes: ${uace.subsidiaryPassesCount}/2")
      sb.appendLine("University Status: ${if (uace.universityEligible) "QUALIFIED FOR DIRECT UNIVERSITY ADMISSION" else "NOT DIRECTLY ELIGIBLE (<2 PRINCIPALS)"}")
      sb.appendLine("Standing: ${uace.standingSummary}")
    }
  } else if (report.student.schoolLevel == SchoolLevel.SECONDARY.name) {
    sb.appendLine("LOWER SECONDARY (NCDC 20% AoI + 80% EXAM):")
    report.secondaryResults.forEach { r ->
      sb.appendLine("${r.subjectName} (${r.subjectCode}): AoI ${UgandaCurriculumHelper.formatScore(r.aoiAverageOutOf3)}/3 | Exam ${UgandaCurriculumHelper.formatScore(r.examScorePercent)}% | Total ${UgandaCurriculumHelper.formatScore(r.compositePercentage)}% [${r.competencyLevel.descriptor}]")
    }
    sb.appendLine("------------------------------------------")
    sb.appendLine("Overall Standing: ${UgandaCurriculumHelper.formatScore(report.overallCompositePercent)}% - ${report.overallCompetencyLevel?.descriptor}")
  } else {
    sb.appendLine("PRIMARY PLE AGGREGATES & EXAM RESULTS:")
    report.primaryResults.forEach { r ->
      sb.appendLine("${r.subjectName}: ${r.finalPercentage.toInt()}% - ${r.grade.gradeLabel} (Agg ${r.grade.aggregatePoint})")
    }
    sb.appendLine("------------------------------------------")
    sb.appendLine("Overall: ${report.primaryOverallDivision?.division} (Total Aggregates: ${report.primaryOverallDivision?.totalAggregate})")
  }

  sb.appendLine("Class Teacher: ${report.classTeacherRemark}")
  sb.appendLine("Headteacher: ${report.headteacherRemark}")
  sb.appendLine("Next Term Begins: 18th May 2026")
  sb.appendLine("==========================================")
  return sb.toString()
}
