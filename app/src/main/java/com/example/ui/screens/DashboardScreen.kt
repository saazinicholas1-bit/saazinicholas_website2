package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddModerator
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AcademicTerm
import com.example.data.model.CurriculumGradingConfig
import com.example.data.model.SchoolLevel
import com.example.data.model.UgandaCurriculumHelper
import com.example.ui.components.CompetencyBadge
import com.example.ui.components.PrimaryDivisionBadge
import com.example.ui.components.UgandaBannerCard
import com.example.ui.theme.AcademicIndigo
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicTeal
import com.example.ui.theme.BorderLight
import com.example.ui.theme.UgandaCrimson
import com.example.ui.theme.UgandaGold
import com.example.ui.theme.UgandaGoldDark
import com.example.ui.theme.UgandaGreenDark
import com.example.ui.theme.UgandaGreenLight
import com.example.ui.theme.UgandaGreenPrimary
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.StudentAcademicSummary

enum class LearnerFilterTab(val label: String) {
  ALL("All Learners"),
  TOP_PERFORMERS("Outstanding / Top"),
  AT_RISK("Needs Support")
}

@Composable
fun DashboardScreen(
  schoolLevel: SchoolLevel,
  selectedTerm: AcademicTerm,
  academicSummaries: List<StudentAcademicSummary>,
  gradingConfig: CurriculumGradingConfig = CurriculumGradingConfig(),
  onLevelSelected: (SchoolLevel) -> Unit,
  onTermSelected: (AcademicTerm) -> Unit,
  onNavigate: (AppScreen) -> Unit,
  onSelectStudent: (Long) -> Unit,
  modifier: Modifier = Modifier
) {
  val currentLevelSummaries = academicSummaries.filter { it.student.schoolLevel == schoolLevel.name }
  val totalLearners = currentLevelSummaries.size
  val totalAoIs = currentLevelSummaries.sumOf { it.aoiCount }
  val avgScore = if (currentLevelSummaries.isNotEmpty()) {
    currentLevelSummaries.map { it.compositeScorePercent }.average().toFloat()
  } else 0f
  val atRiskCount = currentLevelSummaries.count { it.atRisk }

  val aLevelSummaries = currentLevelSummaries.mapNotNull { it.aLevelOverall }
  val aLevelAvgPoints = if (aLevelSummaries.isNotEmpty()) aLevelSummaries.map { it.totalPoints.toFloat() }.average().toFloat() else 0f
  val univEligibleCount = aLevelSummaries.count { it.universityEligible }
  val univEligiblePct = if (aLevelSummaries.isNotEmpty()) (univEligibleCount.toFloat() / aLevelSummaries.size.toFloat()) * 100f else 0f

  var selectedFilterTab by remember { mutableStateOf(LearnerFilterTab.ALL) }

  val displayedSummaries = when (selectedFilterTab) {
    LearnerFilterTab.ALL -> currentLevelSummaries
    LearnerFilterTab.TOP_PERFORMERS -> currentLevelSummaries.filter {
      (it.aLevelOverall != null && it.aLevelOverall.totalPoints >= 15) ||
          it.compositeScorePercent >= 75f ||
          it.primaryDivision?.division == "Division 1"
    }
    LearnerFilterTab.AT_RISK -> currentLevelSummaries.filter { it.atRisk }
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    item {
      Spacer(modifier = Modifier.height(8.dp))
      UgandaBannerCard(
        schoolLevel = schoolLevel,
        selectedTerm = selectedTerm,
        onLevelSelected = onLevelSelected,
        onTermSelected = onTermSelected
      )
    }

    // Modern Academic Term Cadence & Progress Bar
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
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
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(28.dp)
                  .clip(CircleShape)
                  .background(UgandaGreenPrimary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.TrendingUp,
                  contentDescription = null,
                  tint = UgandaGreenPrimary,
                  modifier = Modifier.size(16.dp)
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Column {
                Text(
                  text = "2026 Academic Term Progress",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = "${selectedTerm.label} • Continuous Formative Assessment Phase",
                  fontSize = 10.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }

            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(UgandaGold.copy(alpha = 0.15f))
                .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
              Text(
                text = "Week 8 of 12",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = UgandaGoldDark
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))
          LinearProgressIndicator(
            progress = { 0.67f },
            modifier = Modifier
              .fillMaxWidth()
              .height(6.dp)
              .clip(RoundedCornerShape(3.dp)),
            color = UgandaGreenPrimary,
            trackColor = UgandaGreenPrimary.copy(alpha = 0.12f)
          )
        }
      }
    }

    // Modern Curriculum Highlights Box
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
          containerColor = when (schoolLevel) {
            SchoolLevel.UPPER_SECONDARY -> Color(0xFFFEF9C3).copy(alpha = 0.7f)
            SchoolLevel.SECONDARY -> Color(0xFFEBF7F0).copy(alpha = 0.8f)
            SchoolLevel.PRIMARY -> Color(0xFFFFFBEB).copy(alpha = 0.8f)
          }
        ),
        border = CardDefaults.outlinedCardBorder().copy(
          brush = androidx.compose.ui.graphics.SolidColor(
            when (schoolLevel) {
              SchoolLevel.UPPER_SECONDARY -> UgandaGold.copy(alpha = 0.4f)
              SchoolLevel.SECONDARY -> UgandaGreenPrimary.copy(alpha = 0.3f)
              SchoolLevel.PRIMARY -> UgandaGold.copy(alpha = 0.4f)
            }
          )
        )
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.Top
        ) {
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(CircleShape)
              .background(
                when (schoolLevel) {
                  SchoolLevel.UPPER_SECONDARY -> UgandaGold.copy(alpha = 0.25f)
                  SchoolLevel.SECONDARY -> UgandaGreenPrimary.copy(alpha = 0.15f)
                  SchoolLevel.PRIMARY -> UgandaGold.copy(alpha = 0.25f)
                }
              ),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = when (schoolLevel) {
                SchoolLevel.UPPER_SECONDARY -> Icons.Default.CheckCircle
                SchoolLevel.SECONDARY -> Icons.Default.AddModerator
                SchoolLevel.PRIMARY -> Icons.Default.CheckCircle
              },
              contentDescription = null,
              tint = when (schoolLevel) {
                SchoolLevel.UPPER_SECONDARY -> Color(0xFF92400E)
                SchoolLevel.SECONDARY -> UgandaGreenPrimary
                SchoolLevel.PRIMARY -> UgandaGoldDark
              },
              modifier = Modifier.size(20.dp)
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(
              text = when (schoolLevel) {
                SchoolLevel.UPPER_SECONDARY -> "UACE Advanced Level 20-Point System Active"
                SchoolLevel.SECONDARY -> "NCDC Lower Secondary Guidelines Active"
                SchoolLevel.PRIMARY -> "UNEB Primary Grading Active"
              },
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp,
              color = when (schoolLevel) {
                SchoolLevel.UPPER_SECONDARY -> Color(0xFF78350F)
                SchoolLevel.SECONDARY -> UgandaGreenDark
                SchoolLevel.PRIMARY -> Color(0xFF744210)
              }
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = when (schoolLevel) {
                SchoolLevel.UPPER_SECONDARY -> "3 Principal subjects (max 18 pts) + 2 Subsidiary subjects (GP + Sub-ICT/Maths, max 2 pts). University admission requires 2+ Principal passes."
                SchoolLevel.SECONDARY -> "Active weighting: ${gradingConfig.secondaryWeightSummary}. Level 3 >= ${UgandaCurriculumHelper.formatScore(gradingConfig.secondaryLevel3MinScore, 1)}/3.0, Level 2 >= ${UgandaCurriculumHelper.formatScore(gradingConfig.secondaryLevel2MinScore, 1)}/3.0."
                SchoolLevel.PRIMARY -> "Active weighting: ${gradingConfig.primaryWeightSummary}. Custom D1 (${gradingConfig.primaryD1Min.toInt()}%+) – F9 grading with Aggregate 4 - 36 PLE mapping."
              },
              fontSize = 11.sp,
              lineHeight = 15.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }
    }

    // Modern Metric Summary Grid (KPIs)
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        ModernMetricTile(
          title = "Enrolled",
          value = "$totalLearners",
          subtitle = "Active Learners",
          icon = Icons.Default.People,
          accentColor = UgandaGreenPrimary,
          containerColor = UgandaGreenPrimary.copy(alpha = 0.08f),
          modifier = Modifier.weight(1f)
        )
        ModernMetricTile(
          title = when (schoolLevel) {
            SchoolLevel.UPPER_SECONDARY -> "Mean Points"
            SchoolLevel.SECONDARY -> "AoI Tasks"
            SchoolLevel.PRIMARY -> "Assessments"
          },
          value = when (schoolLevel) {
            SchoolLevel.UPPER_SECONDARY -> "${UgandaCurriculumHelper.formatScore(aLevelAvgPoints)} / 20"
            SchoolLevel.SECONDARY -> "$totalAoIs"
            SchoolLevel.PRIMARY -> "$totalAoIs"
          },
          subtitle = when (schoolLevel) {
            SchoolLevel.UPPER_SECONDARY -> "Out of 20 Points"
            SchoolLevel.SECONDARY -> "Recorded (${gradingConfig.secondaryAoiWeightPercent.toInt()}%)"
            SchoolLevel.PRIMARY -> "Recorded"
          },
          icon = Icons.Default.Assignment,
          accentColor = UgandaGold,
          containerColor = UgandaGold.copy(alpha = 0.12f),
          modifier = Modifier.weight(1f)
        )
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        ModernMetricTile(
          title = if (schoolLevel == SchoolLevel.UPPER_SECONDARY) "Degree Pass Rate" else "Class Mean",
          value = if (schoolLevel == SchoolLevel.UPPER_SECONDARY)
            "${UgandaCurriculumHelper.formatScore(univEligiblePct)}%"
          else
            "${UgandaCurriculumHelper.formatScore(avgScore)}%",
          subtitle = if (schoolLevel == SchoolLevel.UPPER_SECONDARY) "2+ Principals Qualified" else "Overall Performance",
          icon = Icons.Default.Analytics,
          accentColor = AcademicNavy,
          containerColor = AcademicNavy.copy(alpha = 0.08f),
          modifier = Modifier.weight(1f)
        )
        ModernMetricTile(
          title = "At-Risk",
          value = "$atRiskCount",
          subtitle = if (schoolLevel == SchoolLevel.UPPER_SECONDARY) "< 2 Principals" else "Needs Remediation",
          icon = Icons.Default.Warning,
          accentColor = UgandaCrimson,
          containerColor = UgandaCrimson.copy(alpha = 0.08f),
          modifier = Modifier.weight(1f)
        )
      }
    }

    // Modern Quick Assessment Actions
    item {
      Column {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Academic Quick Actions",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
          )
          Text(
            text = "Workflow Tools",
            fontSize = 11.sp,
            color = UgandaGreenPrimary,
            fontWeight = FontWeight.SemiBold
          )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          ModernActionCard(
            title = "Record AoI",
            subtitle = "Formative ${gradingConfig.secondaryAoiWeightPercent.toInt()}%",
            icon = Icons.Default.EditNote,
            color = UgandaGreenPrimary,
            onClick = { onNavigate(AppScreen.AOI_ASSESSMENT) },
            testTag = "action_record_aoi",
            modifier = Modifier.weight(1f)
          )
          ModernActionCard(
            title = "Enter Marks",
            subtitle = if (schoolLevel == SchoolLevel.PRIMARY) "EOT ${gradingConfig.primaryEotWeightPercent.toInt()}%" else "Summative ${gradingConfig.secondaryExamWeightPercent.toInt()}%",
            icon = Icons.Default.Assignment,
            color = UgandaGoldDark,
            onClick = { onNavigate(AppScreen.MARKS_ENTRY) },
            testTag = "action_enter_marks",
            modifier = Modifier.weight(1f)
          )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          ModernActionCard(
            title = "Report Cards",
            subtitle = "Terminal Reports",
            icon = Icons.Default.Description,
            color = AcademicNavy,
            onClick = { onNavigate(AppScreen.REPORT_CARD) },
            testTag = "action_report_cards",
            modifier = Modifier.weight(1f)
          )
          ModernActionCard(
            title = "Broadsheet",
            subtitle = "Rankings & Trends",
            icon = Icons.Default.Analytics,
            color = AcademicIndigo,
            onClick = { onNavigate(AppScreen.ADMIN_ANALYTICS) },
            testTag = "action_broadsheet",
            modifier = Modifier.weight(1f)
          )
        }
        Spacer(modifier = Modifier.height(10.dp))
        ModernActionCard(
          title = "Class Lists & Mark Sheets",
          subtitle = "Registers for Every Class (P.1–S.6) • Generate & Export Mark Sheets",
          icon = Icons.Default.TableChart,
          color = AcademicTeal,
          onClick = { onNavigate(AppScreen.CLASS_MARK_SHEETS) },
          testTag = "action_class_mark_sheets",
          modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))
        ModernActionCard(
          title = "Grading Scales & Weightings",
          subtitle = "Configure Primary & Lower Secondary Scales (${gradingConfig.secondaryWeightSummary})",
          icon = Icons.Default.Tune,
          color = UgandaGreenDark,
          onClick = { onNavigate(AppScreen.GRADING_CONFIG) },
          testTag = "action_grading_config",
          modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))
        ModernActionCard(
          title = "Student Profile Summaries",
          subtitle = "Cumulative term progress & average grades across all subjects",
          icon = Icons.Default.Leaderboard,
          color = AcademicNavy,
          onClick = { onNavigate(AppScreen.STUDENT_PROFILE_SUMMARY) },
          testTag = "action_student_profile_summary",
          modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))
        ModernActionCard(
          title = "Cloud Sync & Storage (Firestore)",
          subtitle = "Back up & synchronize student profiles and grades with Google Cloud",
          icon = Icons.Default.CloudSync,
          color = AcademicTeal,
          onClick = { onNavigate(AppScreen.CLOUD_SYNC) },
          testTag = "action_cloud_sync",
          modifier = Modifier.fillMaxWidth()
        )
      }
    }

    // Learners Performance Directory Header & Filter Chips
    item {
      Column {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Learners Academic Directory",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
          )
          Text(
            text = "View All (${currentLevelSummaries.size})",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = UgandaGreenPrimary,
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .clickable { onNavigate(AppScreen.STUDENTS) }
              .padding(4.dp)
          )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Filter Pills Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          LearnerFilterTab.values().forEach { tab ->
            val isSelected = tab == selectedFilterTab
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(
                  if (isSelected) UgandaGreenPrimary else MaterialTheme.colorScheme.surface
                )
                .border(
                  width = 1.dp,
                  color = if (isSelected) UgandaGreenPrimary else BorderLight,
                  shape = RoundedCornerShape(20.dp)
                )
                .clickable { selectedFilterTab = tab }
                .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
              Text(
                text = tab.label,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      }
    }

    if (displayedSummaries.isEmpty()) {
      item {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Icon(
              imageVector = Icons.Default.Info,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.outline,
              modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = "No learners found in this category",
              fontSize = 13.sp,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "Try switching filters to view all enrolled students.",
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }
    } else {
      items(count = displayedSummaries.size) { index ->
        val summary = displayedSummaries[index]
        ModernLearnerSummaryCard(
          summary = summary,
          rank = index + 1,
          onClick = {
            onSelectStudent(summary.student.id)
            onNavigate(AppScreen.STUDENT_PROFILE_SUMMARY)
          },
          onOpenReportCard = {
            onSelectStudent(summary.student.id)
            onNavigate(AppScreen.REPORT_CARD)
          }
        )
      }
    }

    item {
      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}

@Composable
fun ModernMetricTile(
  title: String,
  value: String,
  subtitle: String,
  icon: ImageVector,
  accentColor: Color,
  containerColor: Color,
  modifier: Modifier = Modifier
) {
  Card(
    modifier = modifier,
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = CardDefaults.outlinedCardBorder().copy(
      brush = androidx.compose.ui.graphics.SolidColor(BorderLight)
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(containerColor),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(18.dp)
          )
        }

        Box(
          modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(accentColor)
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      Text(
        text = value,
        fontSize = 20.sp,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.onSurface
      )
      Text(
        text = title,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Text(
        text = subtitle,
        fontSize = 10.sp,
        color = MaterialTheme.colorScheme.outline
      )
    }
  }
}

@Composable
fun ModernActionCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  color: Color,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier
) {
  Card(
    modifier = modifier
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .testTag(testTag),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = CardDefaults.outlinedCardBorder().copy(
      brush = androidx.compose.ui.graphics.SolidColor(BorderLight)
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(color.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = color,
          modifier = Modifier.size(22.dp)
        )
      }
      Spacer(modifier = Modifier.width(10.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = subtitle,
          fontSize = 10.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
      Icon(
        imageVector = Icons.Default.ArrowForward,
        contentDescription = null,
        tint = color.copy(alpha = 0.6f),
        modifier = Modifier.size(16.dp)
      )
    }
  }
}

@Composable
fun ModernLearnerSummaryCard(
  summary: StudentAcademicSummary,
  rank: Int,
  onClick: () -> Unit,
  onOpenReportCard: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  Card(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .testTag("student_card_${summary.student.id}"),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = CardDefaults.outlinedCardBorder().copy(
      brush = androidx.compose.ui.graphics.SolidColor(BorderLight)
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      // Rank / Avatar Circle
      Box(
        modifier = Modifier
          .size(42.dp)
          .clip(CircleShape)
          .background(
            if (rank <= 3) UgandaGold.copy(alpha = 0.18f) else UgandaGreenPrimary.copy(alpha = 0.10f)
          )
          .border(
            width = if (rank <= 3) 1.5.dp else 1.dp,
            color = if (rank <= 3) UgandaGold else UgandaGreenPrimary.copy(alpha = 0.3f),
            shape = CircleShape
          ),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = summary.student.fullName.take(2).uppercase(),
          color = if (rank <= 3) UgandaGoldDark else UgandaGreenPrimary,
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = summary.student.fullName,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
          )

          if (summary.atRisk) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(UgandaCrimson.copy(alpha = 0.12f))
                .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
              Text(
                text = "Needs Support",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = UgandaCrimson
              )
            }
          }
        }

        Text(
          text = "${summary.student.classLevel} • ${summary.student.stream} • LIN: ${summary.student.lin}",
          fontSize = 11.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          if (summary.aLevelOverall != null) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(UgandaGold.copy(alpha = 0.18f))
                .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
              Text(
                text = "${summary.aLevelOverall.totalPoints}/20 Pts (${summary.student.combinationCode})",
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF78350F)
              )
            }
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(
                  if (summary.aLevelOverall.universityEligible) UgandaGreenPrimary.copy(alpha = 0.12f)
                  else UgandaCrimson.copy(alpha = 0.12f)
                )
                .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
              Text(
                text = if (summary.aLevelOverall.universityEligible) "Univ. Qualified" else "Diploma Tier",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (summary.aLevelOverall.universityEligible) UgandaGreenPrimary else UgandaCrimson
              )
            }
          } else if (summary.competencyLevel != null) {
            CompetencyBadge(level = summary.competencyLevel, compact = true)
          } else if (summary.primaryDivision != null) {
            PrimaryDivisionBadge(
              division = summary.primaryDivision.division,
              totalAggregate = summary.primaryDivision.totalAggregate
            )
          }

          if (summary.aLevelOverall == null && summary.compositeScorePercent > 0f) {
            Text(
              text = "Score: ${UgandaCurriculumHelper.formatScore(summary.compositeScorePercent)}%",
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface
            )
          }
        }
      }

      Spacer(modifier = Modifier.width(6.dp))

      Box(
        modifier = Modifier
          .size(36.dp)
          .clip(CircleShape)
          .background(UgandaGreenPrimary.copy(alpha = 0.08f))
          .clickable { (onOpenReportCard ?: onClick)() },
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.Description,
          contentDescription = "View Report Card",
          tint = UgandaGreenPrimary,
          modifier = Modifier.size(16.dp)
        )
      }
    }
  }
}
