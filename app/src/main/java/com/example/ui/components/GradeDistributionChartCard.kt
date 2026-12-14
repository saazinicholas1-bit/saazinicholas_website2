package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GradeDistributionAnalysis
import com.example.data.model.GradeDistributionBucket
import com.example.data.model.ScoreBandPoint
import com.example.data.model.Subject
import com.example.data.model.UgandaCurriculumHelper
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.BorderLight
import com.example.ui.theme.SurfaceVariantLight
import com.example.ui.theme.UgandaCrimson
import com.example.ui.theme.UgandaGold
import com.example.ui.theme.UgandaGoldDark
import com.example.ui.theme.UgandaGreenDark
import com.example.ui.theme.UgandaGreenPrimary
import kotlin.math.roundToInt

/**
 * Interactive Grade Distribution & Performance Trends Chart Card.
 * Built natively with Jetpack Compose Canvas & Material 3 (Bar distribution & Area trend curve modes)
 * with class/subject filters, dashed gridlines, animated bars/curves, and interactive tap tooltips.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GradeDistributionChartCard(
  analysis: GradeDistributionAnalysis,
  availableClasses: List<String> = emptyList(),
  selectedClassFilter: String = analysis.classFilter,
  onClassFilterChanged: ((String) -> Unit)? = null,
  availableSubjects: List<Subject> = emptyList(),
  selectedSubject: Subject? = analysis.subjectFilter,
  onSubjectFilterChanged: ((Subject?) -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  // 0 = Grade Tiers Bar Chart, 1 = Score Trend Area Curve
  var chartMode by remember { mutableIntStateOf(0) }
  var selectedBarIndex by remember(analysis) {
    val peakIdx = analysis.gradeBuckets.indexOfFirst { it.count > 0 && it.code == analysis.modalBucketLabel }
    mutableIntStateOf(if (peakIdx >= 0) peakIdx else -1)
  }
  var selectedCurveIndex by remember(analysis) {
    val peakBand = analysis.scoreCurveBuckets.indices.maxByOrNull { analysis.scoreCurveBuckets[it].count } ?: -1
    mutableIntStateOf(if (analysis.totalAssessed > 0) peakBand else -1)
  }

  val trendBadgeColor = when (analysis.trendDirectionTag) {
    "Strong Mastery" -> UgandaGreenPrimary
    "Steady Cohort" -> AcademicNavy
    "Mixed Spread" -> UgandaGoldDark
    "Intervention Needed" -> UgandaCrimson
    else -> Color.Gray
  }

  Card(
    modifier = modifier
      .fillMaxWidth()
      .testTag("grade_distribution_chart_card"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = CardDefaults.outlinedCardBorder().copy(
      brush = androidx.compose.ui.graphics.SolidColor(BorderLight)
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      // Title & Chart Mode Toggle
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.TrendingUp,
              contentDescription = null,
              tint = UgandaGreenPrimary,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Grade Distribution & Trends",
              fontSize = 15.sp,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.onSurface
            )
          }
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "${if (selectedClassFilter == "All") analysis.schoolLevel.displayName else "Class $selectedClassFilter"} • ${selectedSubject?.name ?: "All Subjects"} • ${analysis.term.displayName} ${analysis.year}",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Segmented Chart Type Toggle (Bar vs Area Curve)
        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(SurfaceVariantLight)
            .padding(3.dp),
          horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
          ChartTypeTogglePill(
            icon = Icons.Default.BarChart,
            label = "Bars",
            selected = chartMode == 0,
            onClick = { chartMode = 0 },
            testTag = "chart_mode_bars"
          )
          ChartTypeTogglePill(
            icon = Icons.Default.ShowChart,
            label = "Curve",
            selected = chartMode == 1,
            onClick = { chartMode = 1 },
            testTag = "chart_mode_curve"
          )
        }
      }

      // Optional Inline Class Selector Chips
      if (availableClasses.isNotEmpty() && onClassFilterChanged != null) {
        Spacer(modifier = Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          val classOptions = listOf("All") + availableClasses
          items(classOptions.size) { idx ->
            val cl = classOptions[idx]
            val active = cl.equals(selectedClassFilter, ignoreCase = true)
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(if (active) UgandaGreenPrimary else SurfaceVariantLight)
                .clickable { onClassFilterChanged(cl) }
                .padding(horizontal = 10.dp, vertical = 5.dp)
                .testTag("chart_class_chip_$cl")
            ) {
              Text(
                text = if (cl == "All") "All Classes" else cl,
                fontSize = 11.sp,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
              )
            }
          }
        }
      }

      // Optional Inline Subject Selector Chips
      if (availableSubjects.isNotEmpty() && onSubjectFilterChanged != null) {
        Spacer(modifier = Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          item {
            val allSelected = selectedSubject == null
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(if (allSelected) AcademicNavy else SurfaceVariantLight)
                .clickable { onSubjectFilterChanged(null) }
                .padding(horizontal = 10.dp, vertical = 5.dp)
                .testTag("chart_subject_chip_all")
            ) {
              Text(
                text = "All Subjects",
                fontSize = 11.sp,
                fontWeight = if (allSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (allSelected) Color.White else MaterialTheme.colorScheme.onSurface
              )
            }
          }
          items(availableSubjects.size) { idx ->
            val sub = availableSubjects[idx]
            val active = selectedSubject?.id == sub.id
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(if (active) AcademicNavy else SurfaceVariantLight)
                .clickable { onSubjectFilterChanged(sub) }
                .padding(horizontal = 10.dp, vertical = 5.dp)
                .testTag("chart_subject_chip_${sub.code}")
            ) {
              Text(
                text = sub.name,
                fontSize = 11.sp,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      if (analysis.totalAssessed == 0) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceVariantLight.copy(alpha = 0.6f)),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
            Icon(Icons.Default.BarChart, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "No recorded marks in this class/subject filter",
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
              text = "Record marks or choose another class/subject to inspect grade distribution.",
              fontSize = 10.sp,
              color = Color.Gray,
              textAlign = TextAlign.Center
            )
          }
        }
      } else {
        // Active Tooltip Banner (Recharts-style dynamic detail box)
        AnimatedVisibility(visible = true) {
          if (chartMode == 0 && selectedBarIndex in analysis.gradeBuckets.indices) {
            val bucket = analysis.gradeBuckets[selectedBarIndex]
            BucketTooltipBanner(bucket = bucket, totalAssessed = analysis.totalAssessed)
          } else if (chartMode == 1 && selectedCurveIndex in analysis.scoreCurveBuckets.indices) {
            val band = analysis.scoreCurveBuckets[selectedCurveIndex]
            ScoreBandTooltipBanner(band = band, totalAssessed = analysis.totalAssessed)
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (chartMode == 0) {
          GradeDistributionBarChart(
            buckets = analysis.gradeBuckets,
            selectedIndex = selectedBarIndex,
            onSelectBucket = { idx -> selectedBarIndex = idx }
          )
        } else {
          ScoreTrendAreaChart(
            points = analysis.scoreCurveBuckets,
            meanScorePercent = analysis.meanScorePercent,
            selectedIndex = selectedCurveIndex,
            onSelectPoint = { idx -> selectedCurveIndex = idx }
          )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Compact Legend Row
        if (chartMode == 0) {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            analysis.gradeBuckets.filter { it.count > 0 }.forEach { b ->
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Color(b.colorHex))
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = "${b.label}: ${b.count} (${b.percentage.roundToInt()}%)",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
      HorizontalDivider(color = BorderLight, thickness = 0.8.dp)
      Spacer(modifier = Modifier.height(12.dp))

      // 4-Stat Cohort Trend Summary Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        TrendMiniStat(
          label = "Mean",
          value = if (analysis.totalAssessed > 0) "${UgandaCurriculumHelper.formatScore(analysis.meanScorePercent)}%" else "—",
          modifier = Modifier.weight(1f)
        )
        TrendMiniStat(
          label = "Median",
          value = if (analysis.totalAssessed > 0) "${UgandaCurriculumHelper.formatScore(analysis.medianScorePercent)}%" else "—",
          modifier = Modifier.weight(1f)
        )
        TrendMiniStat(
          label = "Pass Rate",
          value = if (analysis.totalAssessed > 0) "${analysis.passRatePercent.roundToInt()}%" else "—",
          modifier = Modifier.weight(1f)
        )
        TrendMiniStat(
          label = "Peak Tier",
          value = analysis.modalBucketLabel,
          modifier = Modifier.weight(1f)
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Automatic Performance Trend Insight Box
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .background(trendBadgeColor.copy(alpha = 0.08f))
          .border(1.dp, trendBadgeColor.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
          .padding(10.dp)
          .testTag("chart_trend_insight_box")
      ) {
        Column {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = trendBadgeColor
            ) {
              Text(
                text = analysis.trendDirectionTag.uppercase(),
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
              )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "${analysis.totalAssessed}/${analysis.totalInCohort} Learners Evaluated",
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              color = trendBadgeColor
            )
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = analysis.trendSummary,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurface,
            lineHeight = 15.sp
          )
        }
      }
    }
  }
}

@Composable
private fun ChartTypeTogglePill(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String
) {
  Row(
    modifier = Modifier
      .clip(RoundedCornerShape(8.dp))
      .background(if (selected) UgandaGreenPrimary else Color.Transparent)
      .clickable(onClick = onClick)
      .padding(horizontal = 8.dp, vertical = 4.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.size(14.dp)
    )
    Spacer(modifier = Modifier.width(3.dp))
    Text(
      text = label,
      fontSize = 10.sp,
      fontWeight = FontWeight.Bold,
      color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    )
  }
}

@Composable
private fun BucketTooltipBanner(
  bucket: GradeDistributionBucket,
  totalAssessed: Int
) {
  val accent = Color(bucket.colorHex)
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(10.dp))
      .background(Color(0xFF0F172A))
      .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
      .padding(horizontal = 12.dp, vertical = 8.dp)
      .testTag("chart_active_tooltip"),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(9.dp)
            .clip(CircleShape)
            .background(accent)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "${bucket.label} (${bucket.rangeDescription})",
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = Color.White
        )
      }
      if (bucket.studentNames.isNotEmpty()) {
        val sample = bucket.studentNames.take(3).joinToString(", ") +
          if (bucket.studentNames.size > 3) " +${bucket.studentNames.size - 3} more" else ""
        Text(
          text = sample,
          fontSize = 10.sp,
          color = Color.White.copy(alpha = 0.75f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }
    Column(horizontalAlignment = Alignment.End) {
      Text(
        text = "${bucket.count} / $totalAssessed",
        fontSize = 13.sp,
        fontWeight = FontWeight.ExtraBold,
        color = UgandaGold
      )
      Text(
        text = "${UgandaCurriculumHelper.formatScore(bucket.percentage)}%",
        fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold,
        color = Color.White.copy(alpha = 0.85f)
      )
    }
  }
}

@Composable
private fun ScoreBandTooltipBanner(
  band: ScoreBandPoint,
  totalAssessed: Int
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(10.dp))
      .background(Color(0xFF0F172A))
      .border(1.dp, UgandaGold.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
      .padding(horizontal = 12.dp, vertical = 8.dp)
      .testTag("chart_active_tooltip"),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Column {
      Text(
        text = "Score Band: ${band.bandLabel}",
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White
      )
      Text(
        text = "Cumulative cohort share up to ${band.bandLabel}: ${UgandaCurriculumHelper.formatScore(band.cumulativePercent)}%",
        fontSize = 10.sp,
        color = Color.White.copy(alpha = 0.75f)
      )
    }
    Column(horizontalAlignment = Alignment.End) {
      Text(
        text = "${band.count} / $totalAssessed",
        fontSize = 13.sp,
        fontWeight = FontWeight.ExtraBold,
        color = UgandaGold
      )
      Text(
        text = "${UgandaCurriculumHelper.formatScore(band.percentage)}%",
        fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold,
        color = Color.White.copy(alpha = 0.85f)
      )
    }
  }
}

@Composable
private fun GradeDistributionBarChart(
  buckets: List<GradeDistributionBucket>,
  selectedIndex: Int,
  onSelectBucket: (Int) -> Unit
) {
  val maxCount = (buckets.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1)
  val animatedFractions = buckets.map { bucket ->
    val target = bucket.count.toFloat() / maxCount.toFloat()
    val state by animateFloatAsState(
      targetValue = target,
      animationSpec = tween(durationMillis = 300),
      label = "bar_anim_${bucket.code}"
    )
    state
  }

  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(165.dp),
      verticalAlignment = Alignment.Bottom
    ) {
      // Y-Axis Labels
      Column(
        modifier = Modifier
          .width(26.dp)
          .height(155.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.End
      ) {
        Text("$maxCount", fontSize = 9.sp, color = MaterialTheme.colorScheme.outline)
        Text("${(maxCount / 2f).roundToInt()}", fontSize = 9.sp, color = MaterialTheme.colorScheme.outline)
        Text("0", fontSize = 9.sp, color = MaterialTheme.colorScheme.outline)
      }

      Spacer(modifier = Modifier.width(6.dp))

      Canvas(
        modifier = Modifier
          .weight(1f)
          .height(155.dp)
          .pointerInput(buckets) {
            detectTapGestures { offset ->
              if (buckets.isNotEmpty()) {
                val slotWidth = size.width / buckets.size.toFloat()
                val idx = (offset.x / slotWidth).toInt().coerceIn(0, buckets.lastIndex)
                onSelectBucket(idx)
              }
            }
          }
          .testTag("grade_distribution_bar_canvas")
      ) {
        val chartW = size.width
        val chartH = size.height
        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)

        // Dashed horizontal grid lines (like Recharts CartesianGrid)
        listOf(0f, 0.5f, 1f).forEach { fraction ->
          val y = chartH - (chartH * fraction)
          drawLine(
            color = Color(0xFFCBD5E1),
            start = Offset(0f, y),
            end = Offset(chartW, y),
            strokeWidth = 1.5f,
            pathEffect = if (fraction > 0f) dashEffect else null
          )
        }

        val count = buckets.size.coerceAtLeast(1)
        val slotW = chartW / count
        val barW = (slotW * 0.62f).coerceIn(14f, 64f)

        buckets.forEachIndexed { idx, bucket ->
          val frac = animatedFractions[idx]
          val barH = (frac * (chartH - 12f)).coerceAtLeast(if (bucket.count > 0) 6f else 2f)
          val x = idx * slotW + (slotW - barW) / 2f
          val y = chartH - barH
          val barColor = Color(bucket.colorHex)
          val isSelected = idx == selectedIndex

          drawRoundRect(
            brush = Brush.verticalGradient(
              colors = listOf(barColor, barColor.copy(alpha = 0.72f)),
              startY = y,
              endY = chartH
            ),
            topLeft = Offset(x, y),
            size = Size(barW, barH),
            cornerRadius = CornerRadius(10f, 10f)
          )

          if (isSelected) {
            drawRoundRect(
              color = UgandaGold,
              topLeft = Offset(x - 2f, y - 2f),
              size = Size(barW + 4f, barH + 2f),
              cornerRadius = CornerRadius(12f, 12f),
              style = Stroke(width = 4f)
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    // X-Axis Interactive Grade Labels & Counts
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 32.dp)
    ) {
      buckets.forEachIndexed { idx, bucket ->
        val isSelected = idx == selectedIndex
        Column(
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(6.dp))
            .background(if (isSelected) UgandaGold.copy(alpha = 0.18f) else Color.Transparent)
            .clickable { onSelectBucket(idx) }
            .padding(vertical = 3.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
            text = bucket.label,
            fontSize = if (buckets.size > 6) 9.sp else 10.sp,
            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = if (isSelected) UgandaGreenDark else MaterialTheme.colorScheme.onSurface,
            maxLines = 1
          )
          Text(
            text = "${bucket.count}",
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = Color(bucket.colorHex)
          )
        }
      }
    }
  }
}

@Composable
private fun ScoreTrendAreaChart(
  points: List<ScoreBandPoint>,
  meanScorePercent: Float,
  selectedIndex: Int,
  onSelectPoint: (Int) -> Unit
) {
  val maxCount = (points.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1)

  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(165.dp),
      verticalAlignment = Alignment.Bottom
    ) {
      Column(
        modifier = Modifier
          .width(26.dp)
          .height(155.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.End
      ) {
        Text("$maxCount", fontSize = 9.sp, color = MaterialTheme.colorScheme.outline)
        Text("${(maxCount / 2f).roundToInt()}", fontSize = 9.sp, color = MaterialTheme.colorScheme.outline)
        Text("0", fontSize = 9.sp, color = MaterialTheme.colorScheme.outline)
      }

      Spacer(modifier = Modifier.width(6.dp))

      Canvas(
        modifier = Modifier
          .weight(1f)
          .height(155.dp)
          .pointerInput(points) {
            detectTapGestures { offset ->
              if (points.size > 1) {
                val step = size.width / (points.size - 1).toFloat()
                val idx = ((offset.x / step).roundToInt()).coerceIn(0, points.lastIndex)
                onSelectPoint(idx)
              }
            }
          }
          .testTag("grade_distribution_curve_canvas")
      ) {
        val chartW = size.width
        val chartH = size.height
        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)

        listOf(0f, 0.5f, 1f).forEach { fraction ->
          val y = chartH - (chartH * fraction)
          drawLine(
            color = Color(0xFFCBD5E1),
            start = Offset(0f, y),
            end = Offset(chartW, y),
            strokeWidth = 1.5f,
            pathEffect = if (fraction > 0f) dashEffect else null
          )
        }

        if (points.size >= 2) {
          val stepX = chartW / (points.size - 1).toFloat()
          val coords = points.mapIndexed { idx, p ->
            val x = idx * stepX
            val frac = p.count.toFloat() / maxCount.toFloat()
            val y = chartH - (frac * (chartH - 16f)) - 4f
            Offset(x, y)
          }

          val areaPath = Path().apply {
            moveTo(coords.first().x, chartH)
            lineTo(coords.first().x, coords.first().y)
            for (i in 1 until coords.size) {
              val prev = coords[i - 1]
              val curr = coords[i]
              val ctrlX = (prev.x + curr.x) / 2f
              cubicTo(ctrlX, prev.y, ctrlX, curr.y, curr.x, curr.y)
            }
            lineTo(coords.last().x, chartH)
            close()
          }

          drawPath(
            path = areaPath,
            brush = Brush.verticalGradient(
              colors = listOf(UgandaGreenPrimary.copy(alpha = 0.34f), UgandaGreenPrimary.copy(alpha = 0.03f))
            )
          )

          val strokePath = Path().apply {
            moveTo(coords.first().x, coords.first().y)
            for (i in 1 until coords.size) {
              val prev = coords[i - 1]
              val curr = coords[i]
              val ctrlX = (prev.x + curr.x) / 2f
              cubicTo(ctrlX, prev.y, ctrlX, curr.y, curr.x, curr.y)
            }
          }

          drawPath(
            path = strokePath,
            color = UgandaGreenPrimary,
            style = Stroke(width = 5f, cap = StrokeCap.Round)
          )

          // Vertical Mean Benchmark Line
          val meanBandFloat = ((meanScorePercent - 30f) / 70f).coerceIn(0f, 1f)
          val meanX = meanBandFloat * chartW
          drawLine(
            color = UgandaGoldDark,
            start = Offset(meanX, 4f),
            end = Offset(meanX, chartH),
            strokeWidth = 2.5f,
            pathEffect = dashEffect
          )

          coords.forEachIndexed { idx, pt ->
            val isSelected = idx == selectedIndex
            drawCircle(
              color = if (isSelected) UgandaGold else UgandaGreenPrimary,
              radius = if (isSelected) 12f else 8f,
              center = pt
            )
            drawCircle(
              color = Color.White,
              radius = if (isSelected) 5.5f else 3.5f,
              center = pt
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 32.dp)
    ) {
      points.forEachIndexed { idx, pt ->
        val isSelected = idx == selectedIndex
        Column(
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(6.dp))
            .background(if (isSelected) UgandaGold.copy(alpha = 0.18f) else Color.Transparent)
            .clickable { onSelectPoint(idx) }
            .padding(vertical = 3.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
            text = pt.bandLabel,
            fontSize = 8.sp,
            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
            color = if (isSelected) UgandaGreenDark else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
          )
        }
      }
    }
  }
}

@Composable
private fun TrendMiniStat(
  label: String,
  value: String,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(10.dp))
      .background(SurfaceVariantLight)
      .padding(horizontal = 6.dp, vertical = 7.dp),
    contentAlignment = Alignment.Center
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(label, fontSize = 9.sp, color = MaterialTheme.colorScheme.outline, fontWeight = FontWeight.SemiBold)
      Text(
        text = value,
        fontSize = 12.sp,
        fontWeight = FontWeight.ExtraBold,
        color = UgandaGreenDark,
        maxLines = 1
      )
    }
  }
}
