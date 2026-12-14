package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AcademicTerm
import com.example.data.model.AoIRecord
import com.example.data.model.CompetencyLevel
import com.example.data.model.CurriculumGradingConfig
import com.example.data.model.ExamRecord
import com.example.data.model.GradeDistributionCalculator
import com.example.data.model.SchoolLevel
import com.example.data.model.Student
import com.example.data.model.Subject
import com.example.data.model.UgandaCurriculumHelper
import com.example.ui.components.CompetencyBadge
import com.example.ui.components.GradeDistributionChartCard
import com.example.ui.components.UgandaBannerCard
import com.example.ui.theme.UgandaCrimson
import com.example.ui.theme.UgandaGold
import com.example.ui.theme.UgandaGreenDark
import com.example.ui.theme.UgandaGreenPrimary
import com.example.ui.viewmodel.StudentAcademicSummary

@Composable
fun AdminAnalyticsScreen(
  schoolLevel: SchoolLevel,
  selectedTerm: AcademicTerm,
  academicSummaries: List<StudentAcademicSummary>,
  subjects: List<Subject>,
  examRecords: List<ExamRecord>,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
  allStudents: List<Student> = emptyList(),
  aoiRecords: List<AoIRecord> = emptyList(),
  gradingConfig: CurriculumGradingConfig = CurriculumGradingConfig(),
  selectedYear: Int = 2026,
  onLevelSelected: ((SchoolLevel) -> Unit)? = null,
  onTermSelected: ((AcademicTerm) -> Unit)? = null
) {
  BackHandler(onBack = onBack)
  val context = LocalContext.current

  var selectedClassFilter by remember(schoolLevel) { mutableStateOf("All") }
  var selectedSubjectFilter by remember(schoolLevel) { mutableStateOf<Subject?>(null) }

  val effectiveStudents = remember(allStudents, academicSummaries) {
    allStudents.ifEmpty { academicSummaries.map { it.student } }
  }
  val levelSubjects = remember(subjects, schoolLevel) {
    subjects.filter { it.schoolLevel == schoolLevel.name }
  }
  val distributionAnalysis = remember(
    schoolLevel,
    selectedClassFilter,
    selectedSubjectFilter,
    selectedTerm,
    selectedYear,
    effectiveStudents,
    levelSubjects,
    aoiRecords,
    examRecords,
    gradingConfig
  ) {
    GradeDistributionCalculator.calculate(
      schoolLevel = schoolLevel,
      classFilter = selectedClassFilter,
      selectedSubject = selectedSubjectFilter,
      term = selectedTerm,
      year = selectedYear,
      allStudents = effectiveStudents,
      allSubjects = levelSubjects,
      aoiRecords = aoiRecords,
      examRecords = examRecords,
      config = gradingConfig
    )
  }

  val currentSummaries = academicSummaries.filter { it.student.schoolLevel == schoolLevel.name }
  val totalLearners = currentSummaries.size
  val avgPerformance = if (currentSummaries.isNotEmpty()) {
    currentSummaries.map { it.compositeScorePercent }.average().toFloat()
  } else 0f

  // Upper Secondary A-Level Metrics
  val aLevelSummaries = currentSummaries.mapNotNull { it.aLevelOverall }
  val aLevelAvgPoints = if (aLevelSummaries.isNotEmpty()) aLevelSummaries.map { it.totalPoints.toFloat() }.average().toFloat() else 0f
  val uace18To20Count = aLevelSummaries.count { it.totalPoints in 18..20 }
  val uace12To17Count = aLevelSummaries.count { it.totalPoints in 12..17 }
  val uace6To11Count = aLevelSummaries.count { it.totalPoints in 6..11 }
  val uaceBelow6Count = aLevelSummaries.count { it.totalPoints < 6 }
  val uaceUnivEligibleCount = aLevelSummaries.count { it.universityEligible }
  val uaceUnivRate = if (aLevelSummaries.isNotEmpty()) (uaceUnivEligibleCount.toFloat() / aLevelSummaries.size.toFloat()) * 100f else 0f

  // Competency or Division breakdown
  val level3Count = currentSummaries.count { it.competencyLevel == CompetencyLevel.OUTSTANDING }
  val level2Count = currentSummaries.count { it.competencyLevel == CompetencyLevel.MODERATE }
  val level1Count = currentSummaries.count { it.competencyLevel == CompetencyLevel.BASIC }

  val div1Count = currentSummaries.count { it.primaryDivision?.division == "Division 1" }
  val div2Count = currentSummaries.count { it.primaryDivision?.division == "Division 2" }
  val div3Count = currentSummaries.count { it.primaryDivision?.division == "Division 3" }
  val div4Count = currentSummaries.count { it.primaryDivision?.division in listOf("Division 4", "Division U") }

  // Gender breakdown
  val maleSummaries = currentSummaries.filter { it.student.gender.equals("Male", ignoreCase = true) }
  val femaleSummaries = currentSummaries.filter { it.student.gender.equals("Female", ignoreCase = true) }
  val maleAvg = if (maleSummaries.isNotEmpty()) maleSummaries.map { it.compositeScorePercent }.average().toFloat() else 0f
  val femaleAvg = if (femaleSummaries.isNotEmpty()) femaleSummaries.map { it.compositeScorePercent }.average().toFloat() else 0f

  // AoI compliance rate (% of learners with at least 1 AoI recorded this term)
  val aoiCompliantCount = currentSummaries.count { it.aoiCount >= 1 }
  val aoiComplianceRate = if (totalLearners > 0) (aoiCompliantCount.toFloat() / totalLearners.toFloat()) * 100f else 0f

  val secAvgAoiOutOf3 = if (currentSummaries.isNotEmpty()) currentSummaries.map { it.averageAoIScore }.average().toFloat() else 0f
  val secAvgAoiContribution20 = (secAvgAoiOutOf3 / 3f).coerceIn(0f, 1f) * 20f
  val secAvgExamPercent = if (currentSummaries.isNotEmpty()) currentSummaries.map { it.averageExamScore }.average().toFloat() else 0f
  val secAvgExamContribution80 = (secAvgExamPercent / 100f).coerceIn(0f, 1f) * 80f

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Header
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
              text = "Academic Broadsheet & Analytics",
              fontSize = 17.sp,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = "Administrative & DOS Reporting Digest",
              fontSize = 11.sp,
              color = UgandaGreenPrimary,
              fontWeight = FontWeight.SemiBold
            )
          }
        }

        IconButton(
          onClick = {
            val summaryText = buildAdminBroadsheetText(
              schoolLevel = schoolLevel,
              term = selectedTerm,
              summaries = currentSummaries,
              avgPerformance = if (schoolLevel == SchoolLevel.UPPER_SECONDARY) aLevelAvgPoints else avgPerformance,
              maleAvg = maleAvg,
              femaleAvg = femaleAvg,
              aoiCompliance = aoiComplianceRate,
              uaceUnivRate = uaceUnivRate,
              secAoi20 = secAvgAoiContribution20,
              secExam80 = secAvgExamContribution80
            )
            val intent = Intent().apply {
              action = Intent.ACTION_SEND
              putExtra(Intent.EXTRA_TEXT, summaryText)
              type = "text/plain"
            }
            context.startActivity(Intent.createChooser(intent, "Export School Academic Broadsheet"))
          },
          modifier = Modifier.testTag("button_export_broadsheet")
        ) {
          Icon(Icons.Default.Share, contentDescription = "Share Broadsheet", tint = UgandaGreenPrimary)
        }
      }
    }

    if (onLevelSelected != null && onTermSelected != null) {
      item {
        UgandaBannerCard(
          schoolLevel = schoolLevel,
          selectedTerm = selectedTerm,
          onLevelSelected = onLevelSelected,
          onTermSelected = onTermSelected
        )
      }
    }

    // Top Summary Banner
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
                text = "${selectedTerm.displayName} 2026 PERFORMANCE DIGEST",
                color = UgandaGold,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
              )
              Text(
                text = "${schoolLevel.displayName}",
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
                text = if (schoolLevel == SchoolLevel.UPPER_SECONDARY)
                  "Mean: ${UgandaCurriculumHelper.formatScore(aLevelAvgPoints)}/20 Pts"
                else
                  "Mean: ${UgandaCurriculumHelper.formatScore(avgPerformance)}%",
                color = Color.Black,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Performance / Readiness Indicator
          if (schoolLevel == SchoolLevel.UPPER_SECONDARY) {
            Text(
              text = "Direct University Admission Rate (2+ Principal Passes):",
              fontSize = 11.sp,
              color = Color.White.copy(alpha = 0.85f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
              progress = { (uaceUnivRate / 100f).coerceIn(0f, 1f) },
              modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
              color = UgandaGold,
              trackColor = Color.White.copy(alpha = 0.2f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "$uaceUnivEligibleCount of $totalLearners candidates degree eligible (${UgandaCurriculumHelper.formatScore(uaceUnivRate)}%)",
              fontSize = 10.sp,
              color = UgandaGold
            )
          } else if (schoolLevel == SchoolLevel.SECONDARY) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Box(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(8.dp))
                  .background(Color.White.copy(alpha = 0.12f))
                  .padding(8.dp)
              ) {
                Column {
                  Text("AoI Component (20%)", fontSize = 9.sp, color = Color.White.copy(alpha = 0.85f))
                  Text("${UgandaCurriculumHelper.formatScore(secAvgAoiContribution20)}% / 20%", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = UgandaGold)
                  Text("Mean: ${UgandaCurriculumHelper.formatScore(secAvgAoiOutOf3)}/3.0", fontSize = 9.sp, color = Color.White.copy(alpha = 0.8f))
                }
              }
              Box(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(8.dp))
                  .background(Color.White.copy(alpha = 0.12f))
                  .padding(8.dp)
              ) {
                Column {
                  Text("Exam Component (80%)", fontSize = 9.sp, color = Color.White.copy(alpha = 0.85f))
                  Text("${UgandaCurriculumHelper.formatScore(secAvgExamContribution80)}% / 80%", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                  Text("Mean: ${UgandaCurriculumHelper.formatScore(secAvgExamPercent)}%", fontSize = 9.sp, color = Color.White.copy(alpha = 0.8f))
                }
              }
            }

            Text(
              text = "UNEB Continuous Assessment (AoI) Submission Readiness:",
              fontSize = 11.sp,
              color = Color.White.copy(alpha = 0.85f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
              progress = { (aoiComplianceRate / 100f).coerceIn(0f, 1f) },
              modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
              color = UgandaGold,
              trackColor = Color.White.copy(alpha = 0.2f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "$aoiCompliantCount of $totalLearners learners ready (${UgandaCurriculumHelper.formatScore(aoiComplianceRate)}% completed)",
              fontSize = 10.sp,
              color = UgandaGold
            )
          }
        }
      }
    }

    // Interactive Grade Distribution & Performance Trends Chart
    item {
      GradeDistributionChartCard(
        analysis = distributionAnalysis,
        availableClasses = schoolLevel.classLevels,
        selectedClassFilter = selectedClassFilter,
        onClassFilterChanged = { selectedClassFilter = it },
        availableSubjects = levelSubjects,
        selectedSubject = selectedSubjectFilter,
        onSubjectFilterChanged = { selectedSubjectFilter = it }
      )
    }

    // Competency / Points Distribution
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = when (schoolLevel) {
              SchoolLevel.UPPER_SECONDARY -> "UACE Total Points Standing (20-Point System)"
              SchoolLevel.SECONDARY -> "NCDC Competency Level Distribution"
              SchoolLevel.PRIMARY -> "Primary Leaving Examination (PLE) Division Standing"
            },
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
          )

          Spacer(modifier = Modifier.height(12.dp))

          if (schoolLevel == SchoolLevel.UPPER_SECONDARY) {
            DistributionBar(label = "18 - 20 Points (Govt Sponsorship Tier)", count = uace18To20Count, total = totalLearners, color = Color(0xFF137333))
            Spacer(modifier = Modifier.height(6.dp))
            DistributionBar(label = "12 - 17 Points (Degree Entry Tier)", count = uace12To17Count, total = totalLearners, color = Color(0xFF2563EB))
            Spacer(modifier = Modifier.height(6.dp))
            DistributionBar(label = "6 - 11 Points (Diploma / Certificate Tier)", count = uace6To11Count, total = totalLearners, color = Color(0xFFD97706))
            Spacer(modifier = Modifier.height(6.dp))
            DistributionBar(label = "0 - 5 Points (At-Risk / Substantial Remediation)", count = uaceBelow6Count, total = totalLearners, color = UgandaCrimson)
          } else if (schoolLevel == SchoolLevel.SECONDARY) {
            DistributionBar(label = "Level 3: Outstanding (70%+)", count = level3Count, total = totalLearners, color = Color(0xFF137333))
            Spacer(modifier = Modifier.height(8.dp))
            DistributionBar(label = "Level 2: Moderate (40% - 69%)", count = level2Count, total = totalLearners, color = Color(0xFFD97706))
            Spacer(modifier = Modifier.height(8.dp))
            DistributionBar(label = "Level 1: Basic (< 40%)", count = level1Count, total = totalLearners, color = UgandaCrimson)
          } else {
            DistributionBar(label = "Division 1 (Agg 4 - 12)", count = div1Count, total = totalLearners, color = Color(0xFF137333))
            Spacer(modifier = Modifier.height(6.dp))
            DistributionBar(label = "Division 2 (Agg 13 - 23)", count = div2Count, total = totalLearners, color = Color(0xFF2563EB))
            Spacer(modifier = Modifier.height(6.dp))
            DistributionBar(label = "Division 3 (Agg 24 - 29)", count = div3Count, total = totalLearners, color = Color(0xFFD97706))
            Spacer(modifier = Modifier.height(6.dp))
            DistributionBar(label = "Division 4 & U (Agg 30 - 36)", count = div4Count, total = totalLearners, color = UgandaCrimson)
          }
        }
      }
    }

    // Gender Performance Analysis
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "Gender Parity & Academic Performance",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
          )

          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            GenderStatCard(
              gender = "Female Learners",
              count = femaleSummaries.size,
              average = femaleAvg,
              accent = Color(0xFFD53F8C),
              modifier = Modifier.weight(1f)
            )
            GenderStatCard(
              gender = "Male Learners",
              count = maleSummaries.size,
              average = maleAvg,
              accent = Color(0xFF3182CE),
              modifier = Modifier.weight(1f)
            )
          }
        }
      }
    }

    // At-Risk Remediation Section
    val atRiskLearners = currentSummaries.filter { it.atRisk }
    if (atRiskLearners.isNotEmpty()) {
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF5F5)),
          border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(UgandaCrimson.copy(alpha = 0.4f))
          )
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.Warning, contentDescription = null, tint = UgandaCrimson, modifier = Modifier.size(20.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Learners Flagged for Academic Intervention (${atRiskLearners.size})",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = UgandaCrimson
              )
            }
            Spacer(modifier = Modifier.height(8.dp))
            atRiskLearners.forEach { summary ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "${summary.student.fullName} (${summary.student.classLevel})",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.SemiBold
                )
                Text(
                  text = "Score: ${UgandaCurriculumHelper.formatScore(summary.compositeScorePercent)}%",
                  fontSize = 11.sp,
                  color = UgandaCrimson,
                  fontWeight = FontWeight.Bold
                )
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
fun DistributionBar(
  label: String,
  count: Int,
  total: Int,
  color: Color
) {
  val percent = if (total > 0) (count.toFloat() / total.toFloat()) * 100f else 0f
  Column {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
      Text("$count ($percent%)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color)
    }
    Spacer(modifier = Modifier.height(4.dp))
    LinearProgressIndicator(
      progress = { (percent / 100f).coerceIn(0f, 1f) },
      modifier = Modifier
        .fillMaxWidth()
        .height(7.dp)
        .clip(RoundedCornerShape(4.dp)),
      color = color,
      trackColor = Color.LightGray.copy(alpha = 0.25f)
    )
  }
}

@Composable
fun GenderStatCard(
  gender: String,
  count: Int,
  average: Float,
  accent: Color,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(12.dp))
      .background(accent.copy(alpha = 0.08f))
      .border(1.dp, accent.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
      .padding(12.dp)
  ) {
    Column {
      Text(gender, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = accent)
      Spacer(modifier = Modifier.height(4.dp))
      Text("Enrolled: $count", fontSize = 11.sp, color = Color.Gray)
      Text("Average: ${UgandaCurriculumHelper.formatScore(average)}%", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
    }
  }
}

fun buildAdminBroadsheetText(
  schoolLevel: SchoolLevel,
  term: AcademicTerm,
  summaries: List<StudentAcademicSummary>,
  avgPerformance: Float,
  maleAvg: Float,
  femaleAvg: Float,
  aoiCompliance: Float,
  uaceUnivRate: Float = 0f,
  secAoi20: Float = 0f,
  secExam80: Float = 0f
): String {
  val sb = StringBuilder()
  sb.appendLine("==========================================")
  sb.appendLine("KAMPALA MODEL ACADEMY & HIGH SCHOOL")
  sb.appendLine("ADMINISTRATIVE ACADEMIC BROADSHEET DIGEST")
  sb.appendLine("==========================================")
  sb.appendLine("Curriculum: ${schoolLevel.displayName}")
  sb.appendLine("Term: ${term.displayName} 2026")
  sb.appendLine("Total Enrolled: ${summaries.size}")
  if (schoolLevel == SchoolLevel.UPPER_SECONDARY) {
    sb.appendLine("UACE Points Mean: ${UgandaCurriculumHelper.formatScore(avgPerformance)} / 20 Points")
    sb.appendLine("Direct University Admission Rate: ${UgandaCurriculumHelper.formatScore(uaceUnivRate)}% (>=2 Principal Passes)")
  } else if (schoolLevel == SchoolLevel.SECONDARY) {
    sb.appendLine("NCDC Statutory Weighting: 20% Formative AoI + 80% Summative Examination")
    sb.appendLine("Mean AoI Share (20%): ${UgandaCurriculumHelper.formatScore(secAoi20)}% / 20%")
    sb.appendLine("Mean Exam Share (80%): ${UgandaCurriculumHelper.formatScore(secExam80)}% / 80%")
    sb.appendLine("Class Composite Mean: ${UgandaCurriculumHelper.formatScore(avgPerformance)}%")
    sb.appendLine("AoI Submission Compliance: ${UgandaCurriculumHelper.formatScore(aoiCompliance)}%")
  } else {
    sb.appendLine("Overall Mean Performance: ${UgandaCurriculumHelper.formatScore(avgPerformance)}%")
    sb.appendLine("PLE Examination Compliance: 100%")
  }
  sb.appendLine("Female Average: ${UgandaCurriculumHelper.formatScore(femaleAvg)}% | Male Average: ${UgandaCurriculumHelper.formatScore(maleAvg)}%")
  sb.appendLine("------------------------------------------")
  sb.appendLine("LEARNER SUMMARY ROSTER:")
  summaries.forEachIndexed { i, s ->
    if (s.aLevelOverall != null) {
      sb.appendLine("${i + 1}. ${s.student.fullName} (${s.student.classLevel} - Comb: ${s.student.combinationCode}): ${s.aLevelOverall.totalPoints}/20 Points [${s.aLevelOverall.principalPassesCount} Principals, ${s.aLevelOverall.subsidiaryPassesCount} Subsidiaries] - ${if (s.aLevelOverall.universityEligible) "Degree Eligible" else "Diploma Tier"}")
    } else {
      sb.appendLine("${i + 1}. ${s.student.fullName} (${s.student.classLevel} - ${s.student.stream}): ${UgandaCurriculumHelper.formatScore(s.compositeScorePercent)}% - ${s.competencyLevel?.descriptor ?: s.primaryDivision?.division}")
    }
  }
  sb.appendLine("==========================================")
  return sb.toString()
}
