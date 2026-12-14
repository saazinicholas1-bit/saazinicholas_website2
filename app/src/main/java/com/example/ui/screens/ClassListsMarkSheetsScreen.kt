package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AcademicTerm
import com.example.data.model.AoIRecord
import com.example.data.model.ClassListRoster
import com.example.data.model.ClassMarkSheetGenerator
import com.example.data.model.CurriculumGradingConfig
import com.example.data.model.ExamRecord
import com.example.data.model.GeneratedMarkSheet
import com.example.data.model.GeneratedPdfResult
import com.example.data.model.GradeDistributionAnalysis
import com.example.data.model.GradeDistributionCalculator
import com.example.data.model.MarkSheetEntryRow
import com.example.data.model.SchoolLevel
import com.example.data.model.Student
import com.example.data.model.Subject
import com.example.data.model.UgandaCurriculumHelper
import com.example.data.model.UgandaReportCardPdfGenerator
import com.example.ui.components.GradeDistributionChartCard
import com.example.ui.components.LearnerProfileAvatar
import com.example.ui.components.PdfReportPreviewDialog
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicTeal
import com.example.ui.theme.BorderLight
import com.example.ui.theme.UgandaCrimson
import com.example.ui.theme.UgandaGold
import com.example.ui.theme.UgandaGoldDark
import com.example.ui.theme.UgandaGreenDark
import com.example.ui.theme.UgandaGreenPrimary

@Composable
fun ClassListsMarkSheetsScreen(
  schoolLevel: SchoolLevel,
  selectedTerm: AcademicTerm,
  allStudents: List<Student>,
  allSubjects: List<Subject>,
  aoiRecords: List<AoIRecord>,
  examRecords: List<ExamRecord>,
  isScoresPublished: Boolean,
  gradingConfig: CurriculumGradingConfig = CurriculumGradingConfig(),
  initialClassFilter: String = "All",
  onLevelSelected: (SchoolLevel) -> Unit,
  onTermSelected: (AcademicTerm) -> Unit,
  onSelectStudent: (Long) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  BackHandler(onBack = onBack)
  val context = LocalContext.current

  // Ensure a concrete class is always selected so every class P.1-S.6 has a dedicated register & mark sheet
  val levelClasses = schoolLevel.classLevels
  var selectedClass by remember(schoolLevel) {
    mutableStateOf(
      if (initialClassFilter != "All" && levelClasses.contains(initialClassFilter)) {
        initialClassFilter
      } else {
        levelClasses.firstOrNull() ?: "S.2"
      }
    )
  }
  var selectedStream by remember(schoolLevel, selectedClass) { mutableStateOf("All") }
  var searchQuery by remember { mutableStateOf("") }
  var activeTab by remember { mutableIntStateOf(0) } // 0 = Class Lists, 1 = Mark Sheets
  var selectedSubjectForSheet by remember(schoolLevel) { mutableStateOf<Subject?>(null) } // null = Full Class Broadsheet

  var generatedPreviewTitle by remember { mutableStateOf<String?>(null) }
  var generatedPreviewText by remember { mutableStateOf<String?>(null) }
  var generatedPreviewCsv by remember { mutableStateOf<String?>(null) }
  var pdfPreviewResult by remember { mutableStateOf<GeneratedPdfResult?>(null) }

  if (pdfPreviewResult != null) {
    PdfReportPreviewDialog(
      pdfResult = pdfPreviewResult!!,
      onDismiss = { pdfPreviewResult = null }
    )
  }

  val classRoster = remember(schoolLevel, selectedClass, selectedStream, allStudents, searchQuery) {
    ClassMarkSheetGenerator.buildClassList(
      schoolLevel = schoolLevel,
      classLevel = selectedClass,
      streamFilter = selectedStream,
      allStudents = allStudents,
      searchQuery = searchQuery
    )
  }

  val markSheet = remember(
    schoolLevel,
    selectedClass,
    selectedStream,
    selectedTerm,
    selectedSubjectForSheet,
    allStudents,
    allSubjects,
    aoiRecords,
    examRecords,
    isScoresPublished,
    gradingConfig
  ) {
    ClassMarkSheetGenerator.generateMarkSheet(
      schoolLevel = schoolLevel,
      classLevel = selectedClass,
      streamFilter = selectedStream,
      term = selectedTerm,
      year = 2026,
      selectedSubject = selectedSubjectForSheet,
      allStudents = allStudents,
      allSubjects = allSubjects,
      aoiRecords = aoiRecords,
      examRecords = examRecords,
      isPublishedLocked = isScoresPublished,
      curriculumConfig = gradingConfig
    )
  }

  val levelSubjects = remember(schoolLevel, allSubjects) {
    allSubjects.filter { it.schoolLevel == schoolLevel.name }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    // Top Header
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("button_class_sheets_back")) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
        }
        Column {
          Text(
            text = "Class Lists & Mark Sheets",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
          )
          Text(
            text = "${schoolLevel.displayName} • ${selectedTerm.displayName} 2026",
            fontSize = 11.sp,
            color = UgandaGreenPrimary,
            fontWeight = FontWeight.SemiBold
          )
        }
      }

      if (isScoresPublished) {
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(UgandaCrimson.copy(alpha = 0.12f))
            .border(1.dp, UgandaCrimson.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Lock, contentDescription = null, tint = UgandaCrimson, modifier = Modifier.size(12.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("LOCKED", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = UgandaCrimson)
          }
        }
      }
    }

    // Education Level Switcher (Primary, O-Level, A-Level)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(MaterialTheme.colorScheme.surfaceVariant)
        .padding(4.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      SchoolLevel.values().forEach { level ->
        val isSelected = level == schoolLevel
        val title = when (level) {
          SchoolLevel.PRIMARY -> "Primary (P.1–P.7)"
          SchoolLevel.SECONDARY -> "O-Level (S.1–S.4)"
          SchoolLevel.UPPER_SECONDARY -> "A-Level (S.5–S.6)"
        }
        Box(
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(9.dp))
            .background(if (isSelected) UgandaGreenPrimary else Color.Transparent)
            .clickable { onLevelSelected(level) }
            .padding(vertical = 8.dp),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Every Class Selector Pills (P.1 .. P.7 / S.1 .. S.4 / S.5 .. S.6) with enrollment count
    LazyRow(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      items(levelClasses.size) { index ->
        val className = levelClasses[index]
        val isSelected = className == selectedClass
        val countInClass = allStudents.count { it.schoolLevel == schoolLevel.name && it.classLevel == className }
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) UgandaGold else MaterialTheme.colorScheme.surface)
            .border(
              width = 1.dp,
              color = if (isSelected) UgandaGold else BorderLight,
              shape = RoundedCornerShape(10.dp)
            )
            .clickable { selectedClass = className }
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag("class_chip_$className")
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = className,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(
              modifier = Modifier
                .clip(CircleShape)
                .background(if (isSelected) Color.Black.copy(alpha = 0.15f) else UgandaGreenPrimary.copy(alpha = 0.12f))
                .padding(horizontal = 6.dp, vertical = 1.dp)
            ) {
              Text(
                text = "$countInClass",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color.Black else UgandaGreenPrimary
              )
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    // Primary Tab Switcher: Class Lists vs Mark Sheets
    TabRow(
      selectedTabIndex = activeTab,
      containerColor = MaterialTheme.colorScheme.surface,
      contentColor = UgandaGreenPrimary,
      indicator = { tabPositions ->
        TabRowDefaults.SecondaryIndicator(
          modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab]),
          color = UgandaGreenPrimary
        )
      }
    ) {
      Tab(
        selected = activeTab == 0,
        onClick = { activeTab = 0 },
        modifier = Modifier.testTag("tab_class_lists"),
        text = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("$selectedClass Class List", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
        }
      )
      Tab(
        selected = activeTab == 1,
        onClick = { activeTab = 1 },
        modifier = Modifier.testTag("tab_mark_sheets"),
        text = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("$selectedClass Mark Sheet", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
        }
      )
    }

    // Stream & Term Filter Bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      LazyRow(
        modifier = Modifier.weight(1f),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        items(classRoster.availableStreams.size) { index ->
          val stream = classRoster.availableStreams[index]
          val isSelected = stream == selectedStream
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(16.dp))
              .background(if (isSelected) AcademicNavy else MaterialTheme.colorScheme.surface)
              .border(1.dp, if (isSelected) AcademicNavy else BorderLight, RoundedCornerShape(16.dp))
              .clickable { selectedStream = stream }
              .padding(horizontal = 10.dp, vertical = 5.dp)
          ) {
            Text(
              text = if (stream == "All") "All Streams" else stream,
              fontSize = 11.sp,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }

      Spacer(modifier = Modifier.width(8.dp))

      Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        AcademicTerm.values().forEach { term ->
          val isTermSelected = term == selectedTerm
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(if (isTermSelected) UgandaGreenPrimary else MaterialTheme.colorScheme.surfaceVariant)
              .clickable { onTermSelected(term) }
              .padding(horizontal = 8.dp, vertical = 5.dp)
          ) {
            Text(
              text = term.shortName,
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              color = if (isTermSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }
    }

    val generateClassPdfAction: () -> Unit = {
      val batchResult = UgandaReportCardPdfGenerator.generateClassBatchReportPdfs(
        context = context,
        studentsInClass = classRoster.learners,
        markSheet = markSheet,
        allSubjects = allSubjects,
        aoiRecords = aoiRecords,
        examRecords = examRecords,
        config = gradingConfig,
        term = selectedTerm,
        year = 2026,
        isPublishedLocked = isScoresPublished
      )
      pdfPreviewResult = batchResult
      Toast.makeText(
        context,
        "Generated ${batchResult.studentCount} Ugandan PDF report card(s) for ${markSheet.classLevel}!",
        Toast.LENGTH_SHORT
      ).show()
    }

    val generateStudentPdfAction: (Student) -> Unit = { student ->
      val learnerReport = UgandaReportCardPdfGenerator.buildFullLearnerReportForStudent(
        student = student,
        term = selectedTerm,
        year = 2026,
        allSubjects = allSubjects,
        aoiRecords = aoiRecords,
        examRecords = examRecords,
        config = gradingConfig
      )
      pdfPreviewResult = UgandaReportCardPdfGenerator.generateStudentReportPdf(
        context = context,
        report = learnerReport,
        markSheet = markSheet,
        config = gradingConfig,
        isPublishedLocked = isScoresPublished
      )
    }

    if (activeTab == 0) {
      // ============================================
      // TAB 0: OFFICIAL CLASS LIST REGISTER
      // ============================================
      ClassListTabContent(
        roster = classRoster,
        term = selectedTerm,
        searchQuery = searchQuery,
        onSearchQueryChange = { searchQuery = it },
        onSelectStudent = onSelectStudent,
        onGenerateStudentPdf = generateStudentPdfAction,
        onGenerateAllPdfs = generateClassPdfAction,
        onPreviewClassList = {
          generatedPreviewTitle = "${classRoster.classLevel} Official Class List (${classRoster.stream})"
          generatedPreviewText = classRoster.toFormattedText(selectedTerm, 2026)
          generatedPreviewCsv = classRoster.toCsv()
        },
        onShareCsv = {
          val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "${classRoster.classLevel} Class List CSV")
            putExtra(Intent.EXTRA_TEXT, classRoster.toCsv())
          }
          context.startActivity(Intent.createChooser(intent, "Export ${classRoster.classLevel} Class List (CSV)"))
        }
      )
    } else {
      // ============================================
      // TAB 1: AUTOMATIC MARK SHEET GENERATOR
      // ============================================
      val sheetDistribution = remember(
        schoolLevel,
        selectedClass,
        selectedSubjectForSheet,
        selectedTerm,
        allStudents,
        allSubjects,
        aoiRecords,
        examRecords,
        gradingConfig
      ) {
        GradeDistributionCalculator.calculate(
          schoolLevel = schoolLevel,
          classFilter = selectedClass,
          selectedSubject = selectedSubjectForSheet,
          term = selectedTerm,
          year = 2026,
          allStudents = allStudents,
          allSubjects = allSubjects,
          aoiRecords = aoiRecords,
          examRecords = examRecords,
          config = gradingConfig
        )
      }

      MarkSheetTabContent(
        markSheet = markSheet,
        gradeDistribution = sheetDistribution,
        levelSubjects = levelSubjects,
        selectedSubject = selectedSubjectForSheet,
        onSelectSubject = { selectedSubjectForSheet = it },
        onGenerateOfficialSheet = {
          val titlePrefix = if (selectedSubjectForSheet != null) {
            "${markSheet.classLevel} ${selectedSubjectForSheet!!.name} Mark Sheet"
          } else {
            "${markSheet.classLevel} Composite Class Mark Sheet"
          }
          generatedPreviewTitle = titlePrefix
          generatedPreviewText = markSheet.toPrintableMarkSheetText()
          generatedPreviewCsv = markSheet.toCsv()
          Toast.makeText(context, "Mark sheet generated for ${markSheet.classLevel}!", Toast.LENGTH_SHORT).show()
        },
        onShareCsv = {
          val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "${markSheet.classLevel} Mark Sheet CSV")
            putExtra(Intent.EXTRA_TEXT, markSheet.toCsv())
          }
          context.startActivity(Intent.createChooser(intent, "Export ${markSheet.classLevel} Mark Sheet (CSV)"))
        },
        onGenerateAllPdfs = generateClassPdfAction,
        onGenerateStudentPdf = generateStudentPdfAction,
        onSelectStudent = onSelectStudent
      )
    }
  }

  // Generated Official Preview & Export Modal
  if (generatedPreviewText != null && generatedPreviewTitle != null) {
    AlertDialog(
      onDismissRequest = {
        generatedPreviewText = null
        generatedPreviewTitle = null
        generatedPreviewCsv = null
      },
      title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.Print, contentDescription = null, tint = UgandaGreenPrimary)
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = generatedPreviewTitle ?: "Generated Sheet",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
          )
        }
      },
      text = {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 420.dp)
            .verticalScroll(rememberScrollState())
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .background(Color(0xFFF8FAFC))
              .border(1.dp, BorderLight, RoundedCornerShape(10.dp))
              .horizontalScroll(rememberScrollState())
              .padding(10.dp)
          ) {
            Text(
              text = generatedPreviewText ?: "",
              fontFamily = FontFamily.Monospace,
              fontSize = 10.sp,
              lineHeight = 14.sp,
              color = Color(0xFF0F172A)
            )
          }
        }
      },
      confirmButton = {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = {
              val csvData = generatedPreviewCsv ?: generatedPreviewText ?: ""
              val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "${generatedPreviewTitle} (CSV)")
                putExtra(Intent.EXTRA_TEXT, csvData)
              }
              context.startActivity(Intent.createChooser(intent, "Export CSV"))
            }
          ) {
            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("CSV", fontSize = 11.sp)
          }

          Button(
            onClick = {
              val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, generatedPreviewTitle)
                putExtra(Intent.EXTRA_TEXT, generatedPreviewText ?: "")
              }
              context.startActivity(Intent.createChooser(intent, "Share Official Sheet"))
            },
            colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenPrimary)
          ) {
            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Share", fontSize = 11.sp)
          }
        }
      },
      dismissButton = {
        TextButton(
          onClick = {
            generatedPreviewText = null
            generatedPreviewTitle = null
            generatedPreviewCsv = null
          }
        ) {
          Text("Close")
        }
      }
    )
  }
}

@Composable
private fun ClassListTabContent(
  roster: ClassListRoster,
  term: AcademicTerm,
  searchQuery: String,
  onSearchQueryChange: (String) -> Unit,
  onSelectStudent: (Long) -> Unit,
  onGenerateStudentPdf: (Student) -> Unit,
  onGenerateAllPdfs: () -> Unit,
  onPreviewClassList: () -> Unit,
  onShareCsv: () -> Unit
) {
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    // Summary Card + Export Buttons
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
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
                text = "CLASS REGISTER: ${roster.classLevel}",
                color = UgandaGold,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
              )
              Text(
                text = "${roster.learners.size} Enrolled Learners",
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold
              )
              Text(
                text = "Male: ${roster.maleCount}  •  Female: ${roster.femaleCount}  •  Stream: ${roster.stream}",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 11.sp
              )
            }

            Box(
              modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(UgandaGold.copy(alpha = 0.2f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(Icons.Default.Groups, contentDescription = null, tint = UgandaGold, modifier = Modifier.size(24.dp))
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Button(
              onClick = onPreviewClassList,
              modifier = Modifier
                .weight(1f)
                .testTag("button_generate_class_list"),
              colors = ButtonDefaults.buttonColors(containerColor = UgandaGold),
              shape = RoundedCornerShape(10.dp)
            ) {
              Icon(Icons.Default.Print, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Generate Register", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
              onClick = onShareCsv,
              modifier = Modifier
                .weight(1f)
                .testTag("button_export_class_list_csv"),
              shape = RoundedCornerShape(10.dp),
              border = androidx.compose.foundation.BorderStroke(1.dp, UgandaGold.copy(alpha = 0.6f))
            ) {
              Icon(Icons.Default.Download, contentDescription = null, tint = UgandaGold, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Export CSV", color = UgandaGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          Button(
            onClick = onGenerateAllPdfs,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("button_class_list_batch_pdf"),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
            shape = RoundedCornerShape(10.dp)
          ) {
            Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = UgandaGreenDark, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Produce PDF Report Cards (${roster.learners.size} Learners)",
              color = UgandaGreenDark,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold
            )
          }
        }
      }
    }

    // Search within Class List
    item {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchQueryChange,
        placeholder = { Text("Filter ${roster.classLevel} learners by name or LIN...", fontSize = 12.sp) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { onSearchQueryChange("") }) {
              Icon(Icons.Default.Close, contentDescription = "Clear", modifier = Modifier.size(18.dp))
            }
          }
        },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        singleLine = true
      )
    }

    if (roster.learners.isEmpty()) {
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Icon(Icons.Default.Groups, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(36.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text("No learners enrolled in ${roster.classLevel} (${roster.stream})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text("Enroll learners via the Learners Register to populate this class list.", fontSize = 11.sp, color = Color.Gray)
          }
        }
      }
    } else {
      items(count = roster.learners.size) { index ->
        val student = roster.learners[index]
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onSelectStudent(student.id) }
            .testTag("class_list_row_${student.id}"),
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(BorderLight)
          )
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(UgandaGreenPrimary.copy(alpha = 0.1f)),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "%02d".format(index + 1),
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = UgandaGreenPrimary
              )
            }

            Spacer(modifier = Modifier.width(10.dp))

            LearnerProfileAvatar(
              photoUri = student.photoUri,
              fullName = student.fullName,
              size = 40.dp
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = student.fullName,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = "LIN: ${student.lin}",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "${student.gender} • ${student.stream}",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = UgandaGreenPrimary
                )
                if (student.combinationCode.isNotBlank()) {
                  Text(
                    text = "• ${student.combinationCode}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = UgandaGoldDark
                  )
                }
              }
            }

            IconButton(
              onClick = { onGenerateStudentPdf(student) },
              modifier = Modifier.testTag("button_pdf_student_${student.id}")
            ) {
              Icon(
                imageVector = Icons.Default.PictureAsPdf,
                contentDescription = "Generate PDF Report Card",
                tint = UgandaCrimson,
                modifier = Modifier.size(18.dp)
              )
            }

            IconButton(onClick = { onSelectStudent(student.id) }) {
              Icon(
                imageVector = Icons.Default.Description,
                contentDescription = "Open Report Card",
                tint = UgandaGreenPrimary,
                modifier = Modifier.size(18.dp)
              )
            }
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(24.dp)) }
  }
}

@Composable
private fun MarkSheetTabContent(
  markSheet: GeneratedMarkSheet,
  gradeDistribution: GradeDistributionAnalysis,
  levelSubjects: List<Subject>,
  selectedSubject: Subject?,
  onSelectSubject: (Subject?) -> Unit,
  onGenerateOfficialSheet: () -> Unit,
  onShareCsv: () -> Unit,
  onGenerateAllPdfs: () -> Unit,
  onGenerateStudentPdf: (Student) -> Unit,
  onSelectStudent: (Long) -> Unit
) {
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    // Subject Scope Filter Pills
    item {
      Text(
        text = "Select Mark Sheet Scope:",
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Spacer(modifier = Modifier.height(6.dp))
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
          val isAll = selectedSubject == null
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(10.dp))
              .background(if (isAll) UgandaGreenPrimary else MaterialTheme.colorScheme.surface)
              .border(1.dp, if (isAll) UgandaGreenPrimary else BorderLight, RoundedCornerShape(10.dp))
              .clickable { onSelectSubject(null) }
              .padding(horizontal = 12.dp, vertical = 7.dp)
              .testTag("mark_sheet_subject_all")
          ) {
            Text(
              text = "All Subjects (Class Broadsheet)",
              fontSize = 11.sp,
              fontWeight = if (isAll) FontWeight.Bold else FontWeight.Medium,
              color = if (isAll) Color.White else MaterialTheme.colorScheme.onSurface
            )
          }
        }

        items(count = levelSubjects.size) { index ->
          val sub = levelSubjects[index]
          val isSelected = selectedSubject?.id == sub.id
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(10.dp))
              .background(if (isSelected) AcademicNavy else MaterialTheme.colorScheme.surface)
              .border(1.dp, if (isSelected) AcademicNavy else BorderLight, RoundedCornerShape(10.dp))
              .clickable { onSelectSubject(sub) }
              .padding(horizontal = 12.dp, vertical = 7.dp)
              .testTag("mark_sheet_subject_${sub.code}")
          ) {
            Text(
              text = "${sub.name} (${sub.code})",
              fontSize = 11.sp,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
            )
          }
        }
      }
    }

    // Mark Sheet Summary KPI Card + Generate Buttons
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = UgandaGreenDark)
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = if (selectedSubject != null)
              "${markSheet.classLevel} • ${selectedSubject.name.uppercase()} MARK SHEET"
            else
              "${markSheet.classLevel} • FULL CLASS MARK SHEET",
            color = UgandaGold,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
          )
          Spacer(modifier = Modifier.height(8.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            MarkSheetMiniStat(
              label = "Class Mean",
              value = "${UgandaCurriculumHelper.formatScore(markSheet.classMeanScore)}%",
              modifier = Modifier.weight(1f)
            )
            MarkSheetMiniStat(
              label = "Highest",
              value = "${UgandaCurriculumHelper.formatScore(markSheet.highestScore)}%",
              modifier = Modifier.weight(1f)
            )
            MarkSheetMiniStat(
              label = "Lowest",
              value = "${UgandaCurriculumHelper.formatScore(markSheet.lowestScore)}%",
              modifier = Modifier.weight(1f)
            )
            MarkSheetMiniStat(
              label = "Pass Rate",
              value = "${UgandaCurriculumHelper.formatScore(markSheet.passRatePercent, 0)}%",
              modifier = Modifier.weight(1f)
            )
          }

          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Button(
              onClick = onGenerateOfficialSheet,
              modifier = Modifier
                .weight(1f)
                .testTag("button_generate_mark_sheet"),
              colors = ButtonDefaults.buttonColors(containerColor = UgandaGold),
              shape = RoundedCornerShape(10.dp)
            ) {
              Icon(Icons.Default.Assessment, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Generate Mark Sheet", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
              onClick = onShareCsv,
              modifier = Modifier
                .weight(1f)
                .testTag("button_export_mark_sheet_csv"),
              shape = RoundedCornerShape(10.dp),
              border = androidx.compose.foundation.BorderStroke(1.dp, UgandaGold.copy(alpha = 0.6f))
            ) {
              Icon(Icons.Default.Download, contentDescription = null, tint = UgandaGold, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Export CSV", color = UgandaGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          Button(
            onClick = onGenerateAllPdfs,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("button_batch_pdf_report_cards"),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
            shape = RoundedCornerShape(10.dp)
          ) {
            Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = UgandaGreenDark, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Produce All Student PDF Report Cards (${markSheet.rows.size})",
              color = UgandaGreenDark,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold
            )
          }
        }
      }
    }

    // Grade Distribution & Performance Trend Chart for the selected class/subject
    item {
      GradeDistributionChartCard(
        analysis = gradeDistribution,
        availableSubjects = levelSubjects,
        selectedSubject = selectedSubject,
        onSubjectFilterChanged = onSelectSubject
      )
    }

    // Mark Sheet Data Table Card (Scrollable Matrix)
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder().copy(
          brush = androidx.compose.ui.graphics.SolidColor(BorderLight)
        )
      ) {
        if (markSheet.rows.isEmpty()) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Icon(Icons.Default.TableChart, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(34.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text("No learners found in ${markSheet.classLevel}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
          }
        } else {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState())
              .padding(12.dp)
          ) {
            // Table Header Row
            MarkSheetTableHeader(
              schoolLevel = markSheet.schoolLevel,
              selectedSubject = selectedSubject,
              columnsSubjects = markSheet.columnsSubjects
            )
            HorizontalDivider(color = BorderLight, thickness = 1.dp)

            // Table Body Rows
            markSheet.rows.forEachIndexed { idx, row ->
              MarkSheetTableRow(
                row = row,
                isEven = idx % 2 == 0,
                schoolLevel = markSheet.schoolLevel,
                selectedSubject = selectedSubject,
                columnsSubjects = markSheet.columnsSubjects,
                onGeneratePdf = { onGenerateStudentPdf(row.student) },
                onClick = { onSelectStudent(row.student.id) }
              )
              if (idx < markSheet.rows.lastIndex) {
                HorizontalDivider(color = BorderLight.copy(alpha = 0.5f), thickness = 0.5.dp)
              }
            }
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(24.dp)) }
  }
}

@Composable
private fun MarkSheetMiniStat(
  label: String,
  value: String,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(10.dp))
      .background(Color.White.copy(alpha = 0.1f))
      .padding(horizontal = 8.dp, vertical = 6.dp)
  ) {
    Column {
      Text(label, fontSize = 9.sp, color = Color.White.copy(alpha = 0.75f))
      Text(value, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
    }
  }
}

@Composable
private fun MarkSheetTableHeader(
  schoolLevel: SchoolLevel,
  selectedSubject: Subject?,
  columnsSubjects: List<Subject>
) {
  Row(
    modifier = Modifier
      .background(UgandaGreenPrimary.copy(alpha = 0.08f))
      .padding(vertical = 8.dp, horizontal = 6.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Text("Pos", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UgandaGreenDark, modifier = Modifier.width(38.dp))
    Text("Learner Name", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UgandaGreenDark, modifier = Modifier.width(155.dp))

    if (selectedSubject != null) {
      when (schoolLevel) {
        SchoolLevel.SECONDARY -> {
          Text("AoI/3", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UgandaGreenDark, textAlign = TextAlign.Center, modifier = Modifier.width(56.dp))
          Text("AoI 20%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UgandaGreenDark, textAlign = TextAlign.Center, modifier = Modifier.width(64.dp))
          Text("Exam%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UgandaGreenDark, textAlign = TextAlign.Center, modifier = Modifier.width(58.dp))
          Text("Ex 80%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UgandaGreenDark, textAlign = TextAlign.Center, modifier = Modifier.width(62.dp))
          Text("Total%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UgandaGreenDark, textAlign = TextAlign.Center, modifier = Modifier.width(62.dp))
          Text("Level", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UgandaGreenDark, textAlign = TextAlign.Center, modifier = Modifier.width(66.dp))
        }
        SchoolLevel.PRIMARY -> {
          Text("BOT%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UgandaGreenDark, textAlign = TextAlign.Center, modifier = Modifier.width(58.dp))
          Text("MOT%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UgandaGreenDark, textAlign = TextAlign.Center, modifier = Modifier.width(58.dp))
          Text("EOT%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UgandaGreenDark, textAlign = TextAlign.Center, modifier = Modifier.width(58.dp))
          Text("Grade", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UgandaGreenDark, textAlign = TextAlign.Center, modifier = Modifier.width(62.dp))
          Text("Agg", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UgandaGreenDark, textAlign = TextAlign.Center, modifier = Modifier.width(46.dp))
        }
        SchoolLevel.UPPER_SECONDARY -> {
          Text("Comb.", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UgandaGreenDark, textAlign = TextAlign.Center, modifier = Modifier.width(88.dp))
          Text("Mark%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UgandaGreenDark, textAlign = TextAlign.Center, modifier = Modifier.width(62.dp))
          Text("Grade", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UgandaGreenDark, textAlign = TextAlign.Center, modifier = Modifier.width(62.dp))
          Text("Pts", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UgandaGreenDark, textAlign = TextAlign.Center, modifier = Modifier.width(46.dp))
        }
      }
    } else {
      columnsSubjects.forEach { sub ->
        Text(
          text = sub.code.substringBefore("-"),
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          color = UgandaGreenDark,
          textAlign = TextAlign.Center,
          modifier = Modifier.width(58.dp)
        )
      }
      Text("Mean%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UgandaGreenDark, textAlign = TextAlign.Center, modifier = Modifier.width(64.dp))
      Text("Standing", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UgandaGreenDark, textAlign = TextAlign.Center, modifier = Modifier.width(105.dp))
    }
    Text("PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UgandaGreenDark, textAlign = TextAlign.Center, modifier = Modifier.width(44.dp))
  }
}

@Composable
private fun MarkSheetTableRow(
  row: MarkSheetEntryRow,
  isEven: Boolean,
  schoolLevel: SchoolLevel,
  selectedSubject: Subject?,
  columnsSubjects: List<Subject>,
  onGeneratePdf: () -> Unit,
  onClick: () -> Unit
) {
  Row(
    modifier = Modifier
      .background(if (isEven) Color.Transparent else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
      .clickable(onClick = onClick)
      .padding(vertical = 9.dp, horizontal = 6.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Text(
      text = if (row.hasAnyMarks) "#${row.position}" else "-",
      fontSize = 11.sp,
      fontWeight = FontWeight.Bold,
      color = if (row.position <= 3 && row.hasAnyMarks) UgandaGoldDark else MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.width(38.dp)
    )
    Column(modifier = Modifier.width(155.dp)) {
      Text(
        text = row.student.fullName,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Text(
        text = row.student.lin,
        fontSize = 9.sp,
        color = MaterialTheme.colorScheme.outline,
        maxLines = 1
      )
    }

    if (selectedSubject != null) {
      val cell = row.subjectCells[selectedSubject.id]
      when (schoolLevel) {
        SchoolLevel.SECONDARY -> {
          Text(cell?.aoiAverageOutOf3?.let { UgandaCurriculumHelper.formatScore(it) } ?: "-", fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.width(56.dp))
          Text(cell?.aoiContribution20?.let { UgandaCurriculumHelper.formatScore(it) } ?: "-", fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.width(64.dp))
          Text(cell?.eotScore?.let { UgandaCurriculumHelper.formatScore(it, 0) } ?: "-", fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.width(58.dp))
          Text(cell?.examContribution80?.let { UgandaCurriculumHelper.formatScore(it) } ?: "-", fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.width(62.dp))
          Text(cell?.finalScorePercent?.let { "${UgandaCurriculumHelper.formatScore(it)}%" } ?: "-", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UgandaGreenPrimary, textAlign = TextAlign.Center, modifier = Modifier.width(62.dp))
          Text(cell?.gradeLabel ?: "-", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, modifier = Modifier.width(66.dp))
        }
        SchoolLevel.PRIMARY -> {
          Text(cell?.botScore?.let { UgandaCurriculumHelper.formatScore(it, 0) } ?: "-", fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.width(58.dp))
          Text(cell?.motScore?.let { UgandaCurriculumHelper.formatScore(it, 0) } ?: "-", fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.width(58.dp))
          Text(cell?.eotScore?.let { UgandaCurriculumHelper.formatScore(it, 0) } ?: "-", fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.width(58.dp))
          Text(cell?.gradeLabel ?: "-", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UgandaGreenPrimary, textAlign = TextAlign.Center, modifier = Modifier.width(62.dp))
          Text(cell?.aggregateOrPoints?.toString() ?: "-", fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(46.dp))
        }
        SchoolLevel.UPPER_SECONDARY -> {
          Text(row.student.combinationCode.ifBlank { "-" }, fontSize = 10.sp, textAlign = TextAlign.Center, maxLines = 1, modifier = Modifier.width(88.dp))
          Text(cell?.finalScorePercent?.let { "${UgandaCurriculumHelper.formatScore(it, 0)}%" } ?: "-", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UgandaGreenPrimary, textAlign = TextAlign.Center, modifier = Modifier.width(62.dp))
          Text(cell?.gradeLabel ?: "-", fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(62.dp))
          Text(cell?.aggregateOrPoints?.toString() ?: "-", fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(46.dp))
        }
      }
    } else {
      columnsSubjects.forEach { sub ->
        val cell = row.subjectCells[sub.id]
        Text(
          text = cell?.finalScorePercent?.let { UgandaCurriculumHelper.formatScore(it, 0) } ?: "-",
          fontSize = 11.sp,
          fontWeight = if (cell != null) FontWeight.Medium else FontWeight.Normal,
          color = if (cell != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
          textAlign = TextAlign.Center,
          modifier = Modifier.width(58.dp)
        )
      }
      Text(
        text = if (row.hasAnyMarks) "${UgandaCurriculumHelper.formatScore(row.overallMeanPercent)}%" else "-",
        fontSize = 11.sp,
        fontWeight = FontWeight.ExtraBold,
        color = UgandaGreenPrimary,
        textAlign = TextAlign.Center,
        modifier = Modifier.width(64.dp)
      )
      Text(
        text = row.overallGradeOrStanding,
        fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold,
        color = AcademicNavy,
        textAlign = TextAlign.Center,
        maxLines = 1,
        modifier = Modifier.width(105.dp)
      )
    }

    IconButton(
      onClick = onGeneratePdf,
      modifier = Modifier
        .width(44.dp)
        .testTag("button_marksheet_pdf_${row.student.id}")
    ) {
      Icon(
        imageVector = Icons.Default.PictureAsPdf,
        contentDescription = "Generate PDF Report Card for ${row.student.fullName}",
        tint = UgandaCrimson,
        modifier = Modifier.size(18.dp)
      )
    }
  }
}
