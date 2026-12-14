package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AcademicTerm
import com.example.data.model.AoIRecord
import com.example.data.model.Assessment
import com.example.data.model.ClassMarkSheetGenerator
import com.example.data.model.CompetencyLevel
import com.example.data.model.CurriculumGradingConfig
import com.example.data.model.CurrentTermSubjectAverage
import com.example.data.model.ExamRecord
import com.example.data.model.GeneratedPdfResult
import com.example.data.model.SchoolLevel
import com.example.data.model.Student
import com.example.data.model.StudentCumulativeProfileSummary
import com.example.data.model.StudentProfileSummaryCalculator
import com.example.data.model.Subject
import com.example.data.model.TermProgressPoint
import com.example.data.model.UgandaCurriculumHelper
import com.example.data.model.UgandaReportCardPdfGenerator
import com.example.data.service.StudentTermWeightedResult
import com.example.data.service.TermBarChartPoint
import com.example.data.service.UgandanGradeCalculatorService
import com.example.ui.components.CompetencyBadge
import com.example.ui.components.LearnerProfileAvatar
import com.example.ui.components.PdfReportPreviewDialog
import com.example.ui.components.PrimaryDivisionBadge
import com.example.ui.components.PrimaryGradeBadge
import com.example.ui.components.StudentMultiTermBarChartCard
import com.example.ui.theme.AcademicIndigo
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicTeal
import com.example.ui.theme.BorderLight
import com.example.ui.theme.SurfaceVariantLight
import com.example.ui.theme.UgandaCrimson
import com.example.ui.theme.UgandaGold
import com.example.ui.theme.UgandaGoldDark
import com.example.ui.theme.UgandaGreenDark
import com.example.ui.theme.UgandaGreenLight
import com.example.ui.theme.UgandaGreenPrimary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentProfileSummaryScreen(
  student: Student?,
  allStudents: List<Student>,
  allSubjects: List<Subject>,
  aoiRecords: List<AoIRecord>,
  examRecords: List<ExamRecord>,
  selectedTerm: AcademicTerm,
  selectedYear: Int = 2026,
  gradingConfig: CurriculumGradingConfig = CurriculumGradingConfig(),
  assessments: List<Assessment> = emptyList(),
  isScoresPublished: Boolean = false,
  onSelectStudent: (Long) -> Unit,
  onTermSelected: (AcademicTerm) -> Unit,
  onUpdateStudentPhoto: ((Long, String?) -> Unit)? = null,
  onOpenReportCard: (Long) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  BackHandler(onBack = onBack)
  val context = LocalContext.current
  var switcherExpanded by remember { mutableStateOf(false) }
  var pdfPreviewResult by remember { mutableStateOf<GeneratedPdfResult?>(null) }

  if (pdfPreviewResult != null) {
    PdfReportPreviewDialog(
      pdfResult = pdfPreviewResult!!,
      onDismiss = { pdfPreviewResult = null }
    )
  }

  val activeStudent = student ?: allStudents.firstOrNull()

  val levelPeers = remember(activeStudent, allStudents) {
    val lvl = activeStudent?.schoolLevel ?: SchoolLevel.SECONDARY.name
    allStudents.filter { it.schoolLevel == lvl }.sortedBy { it.fullName }
  }

  val summary: StudentCumulativeProfileSummary? = remember(
    activeStudent,
    selectedTerm,
    selectedYear,
    allStudents,
    allSubjects,
    aoiRecords,
    examRecords,
    gradingConfig
  ) {
    activeStudent?.let {
      StudentProfileSummaryCalculator.calculate(
        student = it,
        currentTerm = selectedTerm,
        year = selectedYear,
        allStudents = allStudents,
        allSubjects = allSubjects,
        allAoIRecords = aoiRecords,
        allExamRecords = examRecords,
        config = gradingConfig
      )
    }
  }

  val mergedAssessments: List<Assessment> = remember(
    activeStudent,
    assessments,
    aoiRecords,
    examRecords
  ) {
    activeStudent?.let {
      UgandanGradeCalculatorService.mergeAssessmentsAndLegacyRecords(
        student = it,
        assessments = assessments,
        aoiRecords = aoiRecords,
        examRecords = examRecords
      )
    } ?: emptyList()
  }

  val weightedGradeSummary: StudentTermWeightedResult? = remember(
    activeStudent,
    mergedAssessments,
    allSubjects,
    selectedTerm,
    selectedYear,
    gradingConfig
  ) {
    activeStudent?.let {
      val useConfiguredSecondary = it.schoolLevel == SchoolLevel.SECONDARY.name
      val aoiW = if (useConfiguredSecondary) gradingConfig.secondaryAoiWeightPercent else UgandanGradeCalculatorService.DEFAULT_AOI_WEIGHT_PERCENT
      val examW = if (useConfiguredSecondary) gradingConfig.secondaryExamWeightPercent else UgandanGradeCalculatorService.DEFAULT_EXAM_WEIGHT_PERCENT
      UgandanGradeCalculatorService.calculateStudentTermResult(
        student = it,
        assessments = mergedAssessments,
        subjects = allSubjects,
        term = selectedTerm,
        year = selectedYear,
        aoiWeightPercent = aoiW,
        examWeightPercent = examW,
        config = gradingConfig
      )
    }
  }

  val multiTermBarPoints: List<TermBarChartPoint> = remember(
    activeStudent,
    mergedAssessments,
    allSubjects,
    selectedYear,
    gradingConfig
  ) {
    activeStudent?.let {
      val useConfiguredSecondary = it.schoolLevel == SchoolLevel.SECONDARY.name
      val aoiW = if (useConfiguredSecondary) gradingConfig.secondaryAoiWeightPercent else UgandanGradeCalculatorService.DEFAULT_AOI_WEIGHT_PERCENT
      val examW = if (useConfiguredSecondary) gradingConfig.secondaryExamWeightPercent else UgandanGradeCalculatorService.DEFAULT_EXAM_WEIGHT_PERCENT
      UgandanGradeCalculatorService.calculateMultiTermBarData(
        student = it,
        assessments = mergedAssessments,
        subjects = allSubjects,
        year = selectedYear,
        aoiWeightPercent = aoiW,
        examWeightPercent = examW,
        config = gradingConfig
      )
    } ?: emptyList()
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 720.dp)
        .padding(horizontal = 16.dp)
        .testTag("student_profile_summary_list"),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      // Top Navigation Bar
      item {
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
          ) {
            IconButton(
              onClick = onBack,
              modifier = Modifier.testTag("profile_summary_back_button")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back"
              )
            }
            Column {
              Text(
                text = "Student Profile Summary",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
              )
              Text(
                text = "Cumulative Progress & ${selectedTerm.displayName} Subject Averages",
                fontSize = 11.sp,
                color = UgandaGreenPrimary,
                fontWeight = FontWeight.SemiBold
              )
            }
          }

          if (summary != null) {
            IconButton(
              onClick = {
                val shareBody = buildProfileSummaryShareText(summary)
                val intent = Intent(Intent.ACTION_SEND).apply {
                  action = Intent.ACTION_SEND
                  putExtra(Intent.EXTRA_TEXT, shareBody)
                  type = "text/plain"
                }
                context.startActivity(Intent.createChooser(intent, "Share Student Profile Summary"))
              },
              modifier = Modifier.testTag("profile_summary_share_button")
            ) {
              Icon(Icons.Default.Share, contentDescription = "Share Profile Summary", tint = UgandaGreenPrimary)
            }
          }
        }
      }

      // Learner Selector Bar (Switch any learner in this school level)
      if (levelPeers.isNotEmpty() && activeStudent != null) {
        item {
          Box(modifier = Modifier.fillMaxWidth()) {
            Card(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { switcherExpanded = true }
                .testTag("profile_summary_learner_selector"),
              shape = RoundedCornerShape(12.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = CardDefaults.outlinedCardBorder().copy(
                brush = androidx.compose.ui.graphics.SolidColor(BorderLight)
              )
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "INSPECTING LEARNER PROFILE",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = UgandaGreenPrimary,
                    letterSpacing = 0.6.sp
                  )
                  Text(
                    text = "${activeStudent.fullName} • ${activeStudent.classLevel} (${activeStudent.stream})",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
                Icon(Icons.Default.ArrowDropDown, contentDescription = "Switch Learner", tint = UgandaGreenPrimary)
              }
            }

            DropdownMenu(
              expanded = switcherExpanded,
              onDismissRequest = { switcherExpanded = false }
            ) {
              levelPeers.forEach { peer ->
                DropdownMenuItem(
                  text = {
                    Column {
                      Text(peer.fullName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                      Text(
                        "${peer.classLevel} (${peer.stream}) • LIN: ${peer.lin}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                      )
                    }
                  },
                  onClick = {
                    onSelectStudent(peer.id)
                    switcherExpanded = false
                  }
                )
              }
            }
          }
        }
      }

      if (summary == null) {
        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Icon(Icons.Default.School, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(40.dp))
              Spacer(modifier = Modifier.height(8.dp))
              Text("No student record selected.", fontWeight = FontWeight.SemiBold, color = Color.Gray)
            }
          }
        }
      } else {
        // 1. Hero Student Identity & Current-Term Standing Card
        item {
          StudentHeroSummaryCard(
            summary = summary,
            onUpdatePhoto = { newUri -> onUpdateStudentPhoto?.invoke(summary.student.id, newUri) }
          )
        }

        // 2. Ugandan Curriculum 20% AoI / 80% Exam Weighted Grade Card
        if (weightedGradeSummary != null) {
          item {
            WeightedCurriculumGradeCard(weighted = weightedGradeSummary)
          }
        }

        // 3. Recharts-style Multi-Term Grade Trend Bar Chart (Term 1 / Term 2 / Term 3)
        if (multiTermBarPoints.isNotEmpty()) {
          item {
            StudentMultiTermBarChartCard(
              termBars = multiTermBarPoints,
              selectedTerm = selectedTerm,
              onTermSelected = onTermSelected
            )
          }
        }

        // 4. Cumulative Progress KPI Strip (2x2 Grid)
        item {
          CumulativeKpiGrid(summary = summary)
        }

        // 5. Multi-Term Cumulative Progress Trajectory Chart Card
        item {
          CumulativeProgressChartCard(
            summary = summary,
            onTermSelected = onTermSelected
          )
        }

        // 4. Current Term Highlights (Strongest Subject & Focus Subject)
        if (summary.strongestSubject != null) {
          item {
            SubjectHighlightsRow(
              strongest = summary.strongestSubject,
              focus = summary.focusSubject
            )
          }
        }

        // 5. Current Term Average Grades Across All Subjects Header
        item {
          Column(modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "${summary.currentTerm.displayName} Average Grades Across All Subjects",
                  fontSize = 15.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                  text = summary.gradingFormulaSummary,
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(10.dp))
                  .background(UgandaGreenPrimary.copy(alpha = 0.12f))
                  .padding(horizontal = 10.dp, vertical = 5.dp)
              ) {
                Text(
                  text = "${summary.currentTermSubjectsAssessedCount}/${summary.currentTermTotalSubjectsCount} Graded",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = UgandaGreenPrimary
                )
              }
            }
          }
        }

        // 6. All Subjects Breakdown Cards
        items(
          items = summary.currentTermSubjectAverages,
          key = { it.subject.id }
        ) { subjectAvg ->
          SubjectAverageGradeCard(
            item = subjectAvg,
            schoolLevel = summary.student.schoolLevel
          )
        }

        // 7. Generic Skills & Competencies Acquired Card
        if (summary.acquiredSkills.isNotEmpty()) {
          item {
            Card(
              modifier = Modifier
                .fillMaxWidth()
                .testTag("profile_summary_skills_card"),
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = CardDefaults.outlinedCardBorder().copy(
                brush = androidx.compose.ui.graphics.SolidColor(BorderLight)
              )
            ) {
              Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Default.Psychology,
                    contentDescription = null,
                    tint = AcademicIndigo,
                    modifier = Modifier.size(18.dp)
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = "Cumulative Generic Skills & Competencies",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                  )
                }
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  summary.acquiredSkills.forEach { skill ->
                    Surface(
                      shape = RoundedCornerShape(20.dp),
                      color = AcademicIndigo.copy(alpha = 0.1f)
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                      ) {
                        Icon(
                          Icons.Default.CheckCircle,
                          contentDescription = null,
                          tint = AcademicIndigo,
                          modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                          text = skill,
                          fontSize = 11.sp,
                          fontWeight = FontWeight.SemiBold,
                          color = AcademicIndigo
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }

        // 8. Action Footer (Inspect Report Card & Generate Official PDF Report)
        item {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
              onClick = { onOpenReportCard(summary.student.id) },
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("profile_summary_open_report_card_button"),
              colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenPrimary),
              shape = RoundedCornerShape(12.dp)
            ) {
              Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("Open Official Terminal Report Card", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
              onClick = {
                val fullReport = StudentProfileSummaryCalculator.buildFullLearnerReport(
                  student = summary.student,
                  term = summary.currentTerm,
                  year = summary.year,
                  allSubjects = allSubjects,
                  allAoIRecords = aoiRecords,
                  allExamRecords = examRecords,
                  config = gradingConfig
                )
                val levelEnum = SchoolLevel.entries.firstOrNull { it.name == summary.student.schoolLevel }
                  ?: SchoolLevel.SECONDARY
                val markSheet = if (allSubjects.isNotEmpty()) {
                  ClassMarkSheetGenerator.generateMarkSheet(
                    schoolLevel = levelEnum,
                    classLevel = summary.student.classLevel,
                    streamFilter = "All",
                    term = summary.currentTerm,
                    year = summary.year,
                    selectedSubject = null,
                    allStudents = allStudents,
                    allSubjects = allSubjects,
                    aoiRecords = aoiRecords,
                    examRecords = examRecords,
                    isPublishedLocked = isScoresPublished,
                    curriculumConfig = gradingConfig
                  )
                } else null

                pdfPreviewResult = UgandaReportCardPdfGenerator.generateStudentReportPdf(
                  context = context,
                  report = fullReport,
                  markSheet = markSheet,
                  config = gradingConfig,
                  isPublishedLocked = isScoresPublished
                )
              },
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("profile_summary_generate_pdf_button"),
              shape = RoundedCornerShape(12.dp),
              border = androidx.compose.foundation.BorderStroke(1.2.dp, UgandaGreenPrimary)
            ) {
              Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = UgandaGreenPrimary, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("Generate Ugandan PDF Report Card", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = UgandaGreenPrimary)
            }
          }
        }

        item {
          Spacer(modifier = Modifier.height(24.dp))
        }
      }
    }
  }
}

@Composable
private fun WeightedCurriculumGradeCard(
  weighted: StudentTermWeightedResult
) {
  val aoiPct = weighted.aoiWeightPercent.toInt()
  val examPct = weighted.examWeightPercent.toInt()
  val total = weighted.overallWeightedPercent.coerceIn(0f, 100f)

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("profile_summary_weighted_grade_card"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = CardDefaults.outlinedCardBorder().copy(
      brush = androidx.compose.ui.graphics.SolidColor(BorderLight)
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Ugandan Curriculum Grade ($aoiPct% AoI + $examPct% Exam)",
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "${weighted.term.displayName} ${weighted.year} • ${weighted.assessedSubjectsCount} Subject(s)",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(UgandaGreenPrimary.copy(alpha = 0.14f))
            .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
          Text(
            text = if (weighted.assessedSubjectsCount > 0) {
              "${UgandaCurriculumHelper.formatScore(total)}%"
            } else "—",
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = UgandaGreenDark,
            modifier = Modifier.testTag("weighted_grade_total_percent")
          )
        }
      }

      // Visual 20% AoI + 80% Exam Stacked Proportion Bar
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(10.dp)
          .clip(RoundedCornerShape(6.dp))
          .background(SurfaceVariantLight)
      ) {
        val aoiFraction = (weighted.meanAoiWeightedContribution / 100f).coerceIn(0f, 1f)
        val examFraction = (weighted.meanExamWeightedContribution / 100f).coerceIn(0f, (1f - aoiFraction).coerceAtLeast(0f))
        if (aoiFraction > 0f) {
          Box(
            modifier = Modifier
              .weight(aoiFraction.coerceAtLeast(0.001f))
              .height(10.dp)
              .background(UgandaGold)
          )
        }
        if (examFraction > 0f) {
          Box(
            modifier = Modifier
              .weight(examFraction.coerceAtLeast(0.001f))
              .height(10.dp)
              .background(UgandaGreenPrimary)
          )
        }
        val rem = (1f - aoiFraction - examFraction).coerceAtLeast(0f)
        if (rem > 0.001f) {
          Spacer(modifier = Modifier.weight(rem))
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        WeightedComponentBox(
          label = "AoI ($aoiPct%)",
          rawDetail = "Raw ${UgandaCurriculumHelper.formatScore(weighted.meanAoiNormalizedPercent)}%",
          contribution = "${UgandaCurriculumHelper.formatScore(weighted.meanAoiWeightedContribution)} / $aoiPct",
          accentColor = UgandaGoldDark,
          modifier = Modifier.weight(1f)
        )
        WeightedComponentBox(
          label = "Exam ($examPct%)",
          rawDetail = "Raw ${UgandaCurriculumHelper.formatScore(weighted.meanExamNormalizedPercent)}%",
          contribution = "${UgandaCurriculumHelper.formatScore(weighted.meanExamWeightedContribution)} / $examPct",
          accentColor = UgandaGreenPrimary,
          modifier = Modifier.weight(1f)
        )
        WeightedComponentBox(
          label = "Final Grade",
          rawDetail = if (weighted.assessedSubjectsCount > 0) "${UgandaCurriculumHelper.formatScore(weighted.overallNcdcOutOf3)}/3.0" else "Pending",
          contribution = weighted.overallGradeLabel,
          accentColor = AcademicIndigo,
          modifier = Modifier.weight(1.2f)
        )
      }

      Text(
        text = weighted.overallRemark,
        fontSize = 11.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        lineHeight = 15.sp
      )
    }
  }
}

@Composable
private fun WeightedComponentBox(
  label: String,
  rawDetail: String,
  contribution: String,
  accentColor: Color,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(10.dp))
      .background(accentColor.copy(alpha = 0.08f))
      .border(1.dp, accentColor.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
      .padding(horizontal = 8.dp, vertical = 8.dp)
  ) {
    Column {
      Text(
        text = label,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        color = accentColor
      )
      Text(
        text = contribution,
        fontSize = 12.sp,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Text(
        text = rawDetail,
        fontSize = 9.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
private fun StudentHeroSummaryCard(
  summary: StudentCumulativeProfileSummary,
  onUpdatePhoto: (String?) -> Unit
) {
  val student = summary.student
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(22.dp))
      .background(
        brush = Brush.linearGradient(
          colors = listOf(UgandaGreenDark, UgandaGreenPrimary, Color(0xFF145A40))
        )
      )
      .border(1.dp, UgandaGold.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
      .padding(18.dp)
      .testTag("profile_summary_hero_card")
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        LearnerProfileAvatar(
          photoUri = student.photoUri,
          fullName = student.fullName,
          gender = student.gender,
          size = 64.dp,
          shape = CircleShape,
          borderWidth = 2.dp,
          borderColor = UgandaGold,
          isEditable = true,
          onPhotoSelected = onUpdatePhoto
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = student.fullName,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = "LIN: ${student.lin} • ${student.gender}",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = UgandaGold
          )
          Text(
            text = "Class ${student.classLevel} (${student.stream}) • ${student.guardianName}",
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.85f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          if (student.combinationCode.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(UgandaGold.copy(alpha = 0.22f))
                .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
              Text(
                text = "Comb: ${student.combinationCode}",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = UgandaGold
              )
            }
          }
        }
      }

      // Current Term Overall Standing Panel
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(Color.Black.copy(alpha = 0.28f))
          .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "${summary.currentTerm.displayName.uppercase()} ${summary.year} AVERAGE",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.78f),
            letterSpacing = 0.6.sp
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = if (summary.currentTermSubjectsAssessedCount > 0) {
              "${UgandaCurriculumHelper.formatScore(summary.currentTermOverallAveragePercent)}%"
            } else {
              "—"
            },
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            color = UgandaGold,
            modifier = Modifier.testTag("profile_summary_current_avg_value")
          )
          Text(
            text = summary.currentTermAverageGradeLabel,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
          )
        }

        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
          if (summary.currentTermRankInClass != null) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(UgandaGold)
                .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
              Text(
                text = "Rank #${summary.currentTermRankInClass} of ${summary.currentTermClassSize}",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Black
              )
            }
          }

          if (summary.currentTermCompetencyLevel != null) {
            CompetencyBadge(level = summary.currentTermCompetencyLevel, compact = true)
          } else if (summary.currentTermPrimaryDivision != null) {
            PrimaryDivisionBadge(
              division = summary.currentTermPrimaryDivision.division,
              totalAggregate = summary.currentTermPrimaryDivision.totalAggregate
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CumulativeKpiGrid(summary: StudentCumulativeProfileSummary) {
  val delta = summary.cumulativeImprovementDeltaPercent
  val trendText = when {
    delta == null -> "Baseline"
    delta >= 0f -> "+${UgandaCurriculumHelper.formatScore(delta)}%"
    else -> "${UgandaCurriculumHelper.formatScore(delta)}%"
  }
  val trendSubtitle = when {
    delta == null -> "Single recorded term"
    delta >= 0f -> "Up from prior term"
    else -> "Below prior term"
  }
  val trendColor = when {
    delta == null -> AcademicNavy
    delta >= 0f -> UgandaGreenPrimary
    else -> UgandaCrimson
  }

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      ProfileStatTile(
        title = "Cumulative Average",
        value = if (summary.recordedTermsCount > 0) "${UgandaCurriculumHelper.formatScore(summary.cumulativeAveragePercent)}%" else "—",
        subtitle = "Across ${summary.recordedTermsCount} recorded term(s)",
        icon = Icons.Default.Assessment,
        accentColor = UgandaGreenPrimary,
        modifier = Modifier.weight(1f)
      )
      ProfileStatTile(
        title = "Term Trend",
        value = trendText,
        subtitle = trendSubtitle,
        icon = if (delta != null && delta < 0f) Icons.AutoMirrored.Filled.TrendingDown else Icons.AutoMirrored.Filled.TrendingUp,
        accentColor = trendColor,
        modifier = Modifier.weight(1f)
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      ProfileStatTile(
        title = "Best Term Score",
        value = if (summary.recordedTermsCount > 0) "${UgandaCurriculumHelper.formatScore(summary.cumulativeBestTermScore)}%" else "—",
        subtitle = "Peak in ${summary.cumulativeBestTermLabel}",
        icon = Icons.Default.EmojiEvents,
        accentColor = UgandaGoldDark,
        modifier = Modifier.weight(1f)
      )
      ProfileStatTile(
        title = "Cumulative Records",
        value = "${summary.totalAoiTasksCompleted + summary.totalExamsCompleted}",
        subtitle = "${summary.totalAoiTasksCompleted} AoI • ${summary.totalExamsCompleted} Exams",
        icon = Icons.Default.Leaderboard,
        accentColor = AcademicIndigo,
        modifier = Modifier.weight(1f)
      )
    }
  }
}

@Composable
private fun ProfileStatTile(
  title: String,
  value: String,
  subtitle: String,
  icon: ImageVector,
  accentColor: Color,
  modifier: Modifier = Modifier
) {
  Card(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = CardDefaults.outlinedCardBorder().copy(
      brush = androidx.compose.ui.graphics.SolidColor(BorderLight)
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(accentColor.copy(alpha = 0.12f)),
          contentAlignment = Alignment.Center
        ) {
          Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
        }
        Box(
          modifier = Modifier
            .size(7.dp)
            .clip(CircleShape)
            .background(accentColor)
        )
      }
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = value,
        fontSize = 19.sp,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.onSurface
      )
      Text(
        text = title,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Text(
        text = subtitle,
        fontSize = 10.sp,
        color = MaterialTheme.colorScheme.outline,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
private fun CumulativeProgressChartCard(
  summary: StudentCumulativeProfileSummary,
  onTermSelected: (AcademicTerm) -> Unit
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("profile_summary_cumulative_chart_card"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = CardDefaults.outlinedCardBorder().copy(
      brush = androidx.compose.ui.graphics.SolidColor(BorderLight)
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "Cumulative Term-by-Term Progress (${summary.year})",
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "Tap any term card below to view its subject breakdown",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = UgandaGold, modifier = Modifier.size(20.dp))
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Canvas Line + Area Chart for Term 1 -> Term 2 -> Term 3
      val points = summary.termHistory
      Canvas(
        modifier = Modifier
          .fillMaxWidth()
          .height(120.dp)
          .padding(horizontal = 18.dp, vertical = 8.dp)
      ) {
        val chartW = size.width
        val chartH = size.height

        // Horizontal reference grid lines (0%, 50%, 100%)
        val gridLevels = listOf(0.25f, 0.5f, 0.75f, 1.0f)
        gridLevels.forEach { lvl ->
          val y = chartH - (chartH * lvl)
          drawLine(
            color = Color(0xFFE2E8F0),
            start = Offset(0f, y),
            end = Offset(chartW, y),
            strokeWidth = 2f
          )
        }

        val count = points.size.coerceAtLeast(1)
        val stepX = if (count > 1) chartW / (count - 1) else chartW / 2f

        val recordedCoords = points.mapIndexedNotNull { idx, p ->
          if (!p.hasData) null
          else {
            val x = if (count > 1) idx * stepX else chartW / 2f
            val clamped = (p.averageScorePercent / 100f).coerceIn(0f, 1f)
            val y = chartH - (clamped * chartH)
            Offset(x, y)
          }
        }

        if (recordedCoords.size >= 2) {
          val areaPath = Path().apply {
            moveTo(recordedCoords.first().x, chartH)
            recordedCoords.forEach { lineTo(it.x, it.y) }
            lineTo(recordedCoords.last().x, chartH)
            close()
          }
          drawPath(
            path = areaPath,
            brush = Brush.verticalGradient(
              colors = listOf(UgandaGreenPrimary.copy(alpha = 0.25f), Color.Transparent)
            )
          )

          val linePath = Path().apply {
            moveTo(recordedCoords.first().x, recordedCoords.first().y)
            for (i in 1 until recordedCoords.size) {
              lineTo(recordedCoords[i].x, recordedCoords[i].y)
            }
          }
          drawPath(
            path = linePath,
            color = UgandaGreenPrimary,
            style = Stroke(width = 6f, cap = StrokeCap.Round)
          )
        }

        points.forEachIndexed { idx, p ->
          val x = if (count > 1) idx * stepX else chartW / 2f
          if (p.hasData) {
            val clamped = (p.averageScorePercent / 100f).coerceIn(0f, 1f)
            val y = chartH - (clamped * chartH)
            val isCurrent = p.term == summary.currentTerm
            drawCircle(
              color = if (isCurrent) UgandaGold else UgandaGreenPrimary,
              radius = if (isCurrent) 13f else 9f,
              center = Offset(x, y)
            )
            drawCircle(
              color = Color.White,
              radius = if (isCurrent) 6f else 4f,
              center = Offset(x, y)
            )
          } else {
            drawCircle(
              color = Color(0xFFCBD5E1),
              radius = 6f,
              center = Offset(x, chartH - 8f)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Term-by-Term Comparison Pills
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        points.forEach { point ->
          TermSnapshotPill(
            point = point,
            isSelected = point.term == summary.currentTerm,
            onClick = { onTermSelected(point.term) },
            modifier = Modifier.weight(1f)
          )
        }
      }
    }
  }
}

@Composable
private fun TermSnapshotPill(
  point: TermProgressPoint,
  isSelected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val bgColor = when {
    isSelected -> UgandaGreenPrimary.copy(alpha = 0.12f)
    point.hasData -> SurfaceVariantLight
    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
  }
  val borderColor = if (isSelected) UgandaGreenPrimary else BorderLight

  Box(
    modifier = modifier
      .clip(RoundedCornerShape(12.dp))
      .background(bgColor)
      .border(width = if (isSelected) 1.5.dp else 1.dp, color = borderColor, shape = RoundedCornerShape(12.dp))
      .clickable(onClick = onClick)
      .padding(10.dp)
      .testTag("term_progress_pill_${point.term.name}")
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
      Text(
        text = point.term.displayName,
        fontSize = 11.sp,
        fontWeight = FontWeight.ExtraBold,
        color = if (isSelected) UgandaGreenPrimary else MaterialTheme.colorScheme.onSurface
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = if (point.hasData) "${UgandaCurriculumHelper.formatScore(point.averageScorePercent)}%" else "Pending",
        fontSize = 15.sp,
        fontWeight = FontWeight.ExtraBold,
        color = if (point.hasData) UgandaGreenDark else Color.Gray
      )
      Text(
        text = if (point.hasData) point.gradeLabel else "No Marks",
        fontSize = 9.sp,
        fontWeight = FontWeight.SemiBold,
        color = if (point.hasData) UgandaGoldDark else Color.Gray,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      if (point.hasData) {
        Text(
          text = "${point.assessedSubjectsCount} subj • ${point.totalAssessmentsCount} recs",
          fontSize = 9.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1
        )
      }
    }
  }
}

@Composable
private fun SubjectHighlightsRow(
  strongest: CurrentTermSubjectAverage,
  focus: CurrentTermSubjectAverage?
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    Card(
      modifier = Modifier
        .weight(1f)
        .testTag("strongest_subject_card"),
      shape = RoundedCornerShape(14.dp),
      colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5)),
      border = CardDefaults.outlinedCardBorder().copy(
        brush = androidx.compose.ui.graphics.SolidColor(Color(0xFFA7F3D0))
      )
    ) {
      Column(modifier = Modifier.padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFF065F46), modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("TOP SUBJECT", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF065F46))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = strongest.subject.name,
          fontSize = 13.sp,
          fontWeight = FontWeight.ExtraBold,
          color = Color(0xFF064E3B),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = "${UgandaCurriculumHelper.formatScore(strongest.subjectAveragePercent ?: 0f)}% (${strongest.gradeLabel})",
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF047857)
        )
      }
    }

    if (focus != null && focus.subject.id != strongest.subject.id) {
      val needsAttention = (focus.subjectAveragePercent ?: 0f) < 55f
      val bg = if (needsAttention) Color(0xFFFEF2F2) else Color(0xFFFFFBEB)
      val border = if (needsAttention) Color(0xFFFECACA) else Color(0xFFFDE68A)
      val tint = if (needsAttention) Color(0xFF991B1B) else Color(0xFF92400E)

      Card(
        modifier = Modifier
          .weight(1f)
          .testTag("focus_subject_card"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = bg),
        border = CardDefaults.outlinedCardBorder().copy(
          brush = androidx.compose.ui.graphics.SolidColor(border)
        )
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Flag, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (needsAttention) "FOCUS AREA" else "LOWEST SUBJECT",
              fontSize = 9.sp,
              fontWeight = FontWeight.ExtraBold,
              color = tint
            )
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = focus.subject.name,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = "${UgandaCurriculumHelper.formatScore(focus.subjectAveragePercent ?: 0f)}% (${focus.gradeLabel})",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = tint
          )
        }
      }
    }
  }
}

@Composable
private fun SubjectAverageGradeCard(
  item: CurrentTermSubjectAverage,
  schoolLevel: String
) {
  val avg = item.subjectAveragePercent ?: 0f
  val barColor = when {
    !item.hasMarks -> Color.LightGray
    avg >= 75f -> UgandaGreenPrimary
    avg >= 50f -> UgandaGold
    else -> UgandaCrimson
  }

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("subject_average_card_${item.subject.code}"),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = CardDefaults.outlinedCardBorder().copy(
      brush = androidx.compose.ui.graphics.SolidColor(BorderLight)
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = item.subject.name,
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "(${item.subject.code})",
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.outline,
              fontWeight = FontWeight.SemiBold
            )
          }
          val roleTag = when (schoolLevel) {
            SchoolLevel.UPPER_SECONDARY.name -> if (item.isPrincipal) "Principal Subject" else "Subsidiary Subject"
            else -> if (item.subject.isCore) "Core Compulsory" else "Elective"
          }
          Text(
            text = roleTag,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        // Grade / Competency Pill
        if (!item.hasMarks) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .background(MaterialTheme.colorScheme.surfaceVariant)
              .padding(horizontal = 8.dp, vertical = 4.dp)
          ) {
            Text("Pending", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
          }
        } else if (item.competencyLevel != null) {
          CompetencyBadge(level = item.competencyLevel, compact = true)
        } else if (schoolLevel == SchoolLevel.PRIMARY.name) {
          PrimaryGradeBadge(gradeLabel = item.gradeLabel)
        } else {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .background(barColor.copy(alpha = 0.14f))
              .border(1.dp, barColor.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
              .padding(horizontal = 8.dp, vertical = 4.dp)
          ) {
            Text(
              text = item.gradeLabel,
              fontSize = 11.sp,
              fontWeight = FontWeight.ExtraBold,
              color = barColor
            )
          }
        }
      }

      if (item.hasMarks) {
        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Term Average: ${UgandaCurriculumHelper.formatScore(avg)}%",
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            color = barColor
          )

          if (item.classSubjectMeanPercent != null) {
            val diff = avg - item.classSubjectMeanPercent
            val diffPrefix = if (diff >= 0f) "+" else ""
            Text(
              text = "Class Avg: ${UgandaCurriculumHelper.formatScore(item.classSubjectMeanPercent)}% ($diffPrefix${UgandaCurriculumHelper.formatScore(diff)}%)",
              fontSize = 10.sp,
              fontWeight = FontWeight.SemiBold,
              color = if (diff >= 0f) AcademicTeal else UgandaCrimson
            )
          }
        }

        Spacer(modifier = Modifier.height(6.dp))

        LinearProgressIndicator(
          progress = { (avg / 100f).coerceIn(0f, 1f) },
          modifier = Modifier
            .fillMaxWidth()
            .height(7.dp)
            .clip(RoundedCornerShape(4.dp)),
          color = barColor,
          trackColor = barColor.copy(alpha = 0.14f)
        )

        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(color = BorderLight, thickness = 0.6.dp)
        Spacer(modifier = Modifier.height(8.dp))

        // Component scores row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          when (schoolLevel) {
            SchoolLevel.PRIMARY.name -> {
              MetricChip("BOT", item.botScore?.let { "${UgandaCurriculumHelper.formatScore(it, 0)}%" } ?: "—", Modifier.weight(1f))
              MetricChip("MOT", item.motScore?.let { "${UgandaCurriculumHelper.formatScore(it, 0)}%" } ?: "—", Modifier.weight(1f))
              MetricChip("EOT", item.eotScore?.let { "${UgandaCurriculumHelper.formatScore(it, 0)}%" } ?: "—", Modifier.weight(1f))
            }
            SchoolLevel.SECONDARY.name -> {
              MetricChip("AoI (${item.aoiCount})", item.aoiAverageOutOf3?.let { "${UgandaCurriculumHelper.formatScore(it)}/3" } ?: "—", Modifier.weight(1f))
              MetricChip("Exam %", item.examAveragePercent?.let { "${UgandaCurriculumHelper.formatScore(it)}%" } ?: "—", Modifier.weight(1f))
              MetricChip("Avg / 3", "${UgandaCurriculumHelper.formatScore((avg / 100f) * 3f)}/3", Modifier.weight(1f))
            }
            else -> {
              MetricChip("Exam Score", "${UgandaCurriculumHelper.formatScore(avg)}%", Modifier.weight(1f))
              MetricChip("UACE Pts", "${item.aggregateOrPoints ?: 0} pts", Modifier.weight(1f))
            }
          }
        }
      } else {
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = item.remark,
          fontSize = 11.sp,
          color = MaterialTheme.colorScheme.outline
        )
      }
    }
  }
}

@Composable
private fun MetricChip(label: String, value: String, modifier: Modifier = Modifier) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(8.dp))
      .background(SurfaceVariantLight)
      .padding(horizontal = 8.dp, vertical = 5.dp),
    contentAlignment = Alignment.Center
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(label, fontSize = 9.sp, color = MaterialTheme.colorScheme.outline, fontWeight = FontWeight.SemiBold)
      Text(value, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
  }
}

private fun buildProfileSummaryShareText(summary: StudentCumulativeProfileSummary): String {
  val sb = StringBuilder()
  sb.appendLine("STUDENT PROFILE SUMMARY — EDUTRACK UGANDA")
  sb.appendLine("Learner: ${summary.student.fullName} (LIN: ${summary.student.lin})")
  sb.appendLine("Class: ${summary.student.classLevel} (${summary.student.stream}) | Term: ${summary.currentTerm.displayName} ${summary.year}")
  sb.appendLine("Current Term Overall Avg: ${UgandaCurriculumHelper.formatScore(summary.currentTermOverallAveragePercent)}% (${summary.currentTermAverageGradeLabel})")
  if (summary.currentTermRankInClass != null) {
    sb.appendLine("Class Rank: #${summary.currentTermRankInClass} of ${summary.currentTermClassSize}")
  }
  sb.appendLine("Cumulative Multi-Term Average: ${UgandaCurriculumHelper.formatScore(summary.cumulativeAveragePercent)}% (${summary.recordedTermsCount} terms recorded)")
  sb.appendLine("--------------------------------------------------")
  sb.appendLine("CURRENT TERM SUBJECT AVERAGES:")
  summary.currentTermSubjectAverages.forEach { s ->
    if (s.hasMarks) {
      sb.appendLine("• ${s.subject.name}: ${UgandaCurriculumHelper.formatScore(s.subjectAveragePercent ?: 0f)}% [${s.gradeLabel}]")
    } else {
      sb.appendLine("• ${s.subject.name}: Pending")
    }
  }
  return sb.toString()
}
