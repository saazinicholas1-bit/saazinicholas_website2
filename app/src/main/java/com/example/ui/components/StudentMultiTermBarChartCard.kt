package com.example.ui.components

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.StackedBarChart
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AcademicTerm
import com.example.data.model.UgandaCurriculumHelper
import com.example.data.service.TermBarChartPoint
import com.example.ui.theme.AcademicIndigo
import com.example.ui.theme.BorderLight
import com.example.ui.theme.SurfaceVariantLight
import com.example.ui.theme.UgandaCrimson
import com.example.ui.theme.UgandaGold
import com.example.ui.theme.UgandaGoldDark
import com.example.ui.theme.UgandaGreenDark
import com.example.ui.theme.UgandaGreenPrimary

/**
 * Recharts-style Multi-Term Bar Chart Card for the Student Detail View.
 * Visualizes a learner's weighted grade trend across Term 1, Term 2, and Term 3,
 * supporting both Total Grade bars and Stacked 20% AoI + 80% Exam bars,
 * dashed gridlines, animated bar transitions, and interactive tap tooltips.
 */
@Composable
fun StudentMultiTermBarChartCard(
  termBars: List<TermBarChartPoint>,
  selectedTerm: AcademicTerm,
  onTermSelected: (AcademicTerm) -> Unit,
  modifier: Modifier = Modifier
) {
  // 0 = Stacked 20% AoI + 80% Exam Bars, 1 = Overall Total % Bars
  var stackedMode by remember { mutableIntStateOf(0) }
  val initialSelected = remember(selectedTerm, termBars) {
    val idx = termBars.indexOfFirst { it.term == selectedTerm }
    if (idx >= 0) idx else 0
  }
  var highlightedIndex by remember(termBars, selectedTerm) {
    mutableIntStateOf(initialSelected)
  }

  val recorded = termBars.filter { it.hasData }
  val deltaPercent = if (recorded.size >= 2) {
    recorded.last().totalWeightedPercent - recorded[recorded.size - 2].totalWeightedPercent
  } else null

  val trendLabel = when {
    recorded.isEmpty() -> "No Data"
    deltaPercent == null -> "Single Term"
    deltaPercent >= 2f -> "+${UgandaCurriculumHelper.formatScore(deltaPercent)}% Improving"
    deltaPercent <= -2f -> "${UgandaCurriculumHelper.formatScore(deltaPercent)}% Dip"
    else -> "Steady Trajectory"
  }
  val trendColor = when {
    deltaPercent == null -> AcademicIndigo
    deltaPercent >= 0f -> UgandaGreenPrimary
    else -> UgandaCrimson
  }

  Card(
    modifier = modifier
      .fillMaxWidth()
      .testTag("student_multi_term_bar_chart_card"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = CardDefaults.outlinedCardBorder().copy(
      brush = androidx.compose.ui.graphics.SolidColor(BorderLight)
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      // Header + Chart Mode Toggle
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.BarChart,
              contentDescription = null,
              tint = UgandaGreenPrimary,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Multi-Term Grade Trend (Bar Chart)",
              fontSize = 14.sp,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.onSurface
            )
          }
          Spacer(modifier = Modifier.height(2.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = trendColor.copy(alpha = 0.14f)
            ) {
              Text(
                text = trendLabel,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = trendColor,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
              )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Tap a bar to inspect term",
              fontSize = 10.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        // Stacked 20/80 vs Total Bar Toggle
        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(SurfaceVariantLight)
            .padding(3.dp),
          horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
          BarModePill(
            icon = Icons.Default.StackedBarChart,
            label = "20/80",
            selected = stackedMode == 0,
            onClick = { stackedMode = 0 },
            testTag = "student_barchart_mode_stacked"
          )
          BarModePill(
            icon = Icons.Default.BarChart,
            label = "Total",
            selected = stackedMode == 1,
            onClick = { stackedMode = 1 },
            testTag = "student_barchart_mode_total"
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Recharts-style Active Tooltip Banner
      val activePoint = termBars.getOrNull(highlightedIndex)
      if (activePoint != null) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF0F172A))
            .border(1.dp, UgandaGold.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp)
            .testTag("student_barchart_tooltip")
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "${activePoint.term.displayName} (${activePoint.year})",
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
              )
              Text(
                text = if (activePoint.hasData) {
                  "AoI (20%): ${UgandaCurriculumHelper.formatScore(activePoint.aoiContribution20)}% • Exam (80%): ${UgandaCurriculumHelper.formatScore(activePoint.examContribution80)}%"
                } else {
                  "No AoI or Exam scores recorded for this term"
                },
                fontSize = 10.sp,
                color = Color.White.copy(alpha = 0.78f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
            Column(horizontalAlignment = Alignment.End) {
              Text(
                text = if (activePoint.hasData) {
                  "${UgandaCurriculumHelper.formatScore(activePoint.totalWeightedPercent)}%"
                } else "—",
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = UgandaGold
              )
              Text(
                text = activePoint.gradeLabel,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White.copy(alpha = 0.85f),
                maxLines = 1
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Bar Chart Canvas with Y-Axis + Dashed Cartesian Gridlines
      val animatedTotals = termBars.map { point ->
        val target = if (point.hasData) (point.totalWeightedPercent / 100f).coerceIn(0f, 1f) else 0f
        val state by animateFloatAsState(
          targetValue = target,
          animationSpec = tween(durationMillis = 350),
          label = "term_bar_total_${point.term.name}"
        )
        state
      }
      val animatedAois = termBars.map { point ->
        val target = if (point.hasData) (point.aoiContribution20 / 100f).coerceIn(0f, 0.4f) else 0f
        val state by animateFloatAsState(
          targetValue = target,
          animationSpec = tween(durationMillis = 350),
          label = "term_bar_aoi_${point.term.name}"
        )
        state
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(170.dp),
        verticalAlignment = Alignment.Bottom
      ) {
        // Y-Axis percentage scale (100%, 50%, 0%)
        Column(
          modifier = Modifier
            .width(34.dp)
            .height(160.dp),
          verticalArrangement = Arrangement.SpaceBetween,
          horizontalAlignment = Alignment.End
        ) {
          Text("100%", fontSize = 9.sp, color = MaterialTheme.colorScheme.outline)
          Text("50%", fontSize = 9.sp, color = MaterialTheme.colorScheme.outline)
          Text("0%", fontSize = 9.sp, color = MaterialTheme.colorScheme.outline)
        }

        Spacer(modifier = Modifier.width(8.dp))

        Canvas(
          modifier = Modifier
            .weight(1f)
            .height(160.dp)
            .pointerInput(termBars) {
              detectTapGestures { offset ->
                if (termBars.isNotEmpty()) {
                  val slotW = size.width / termBars.size.toFloat()
                  val idx = (offset.x / slotW).toInt().coerceIn(0, termBars.lastIndex)
                  highlightedIndex = idx
                  onTermSelected(termBars[idx].term)
                }
              }
            }
            .testTag("student_multi_term_bar_canvas")
        ) {
          val chartW = size.width
          val chartH = size.height
          val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)

          // Recharts-style dashed horizontal reference grid
          listOf(0f, 0.25f, 0.5f, 0.75f, 1f).forEach { fraction ->
            val y = chartH - (chartH * fraction)
            drawLine(
              color = Color(0xFFCBD5E1),
              start = Offset(0f, y),
              end = Offset(chartW, y),
              strokeWidth = if (fraction == 0f) 2f else 1.4f,
              pathEffect = if (fraction > 0f) dashEffect else null
            )
          }

          val count = termBars.size.coerceAtLeast(1)
          val slotW = chartW / count
          val barW = (slotW * 0.44f).coerceIn(28f, 78f)

          termBars.forEachIndexed { idx, point ->
            val x = idx * slotW + (slotW - barW) / 2f
            val totalFrac = animatedTotals[idx]
            val aoiFrac = animatedAois[idx].coerceAtMost(totalFrac)
            val totalBarH = if (point.hasData) (totalFrac * (chartH - 10f)).coerceAtLeast(8f) else 4f
            val topY = chartH - totalBarH
            val isSelected = idx == highlightedIndex

            if (!point.hasData) {
              drawRoundRect(
                color = Color(0xFFE2E8F0),
                topLeft = Offset(x, chartH - 6f),
                size = Size(barW, 6f),
                cornerRadius = CornerRadius(4f, 4f)
              )
            } else if (stackedMode == 0) {
              // Stacked 20% AoI (bottom, Gold/Indigo) + 80% Exam (top, UgandaGreen)
              val aoiH = (aoiFrac * (chartH - 10f)).coerceIn(0f, totalBarH)
              val examH = (totalBarH - aoiH).coerceAtLeast(0f)

              // Top slice: Exam (80%)
              if (examH > 0f) {
                drawRoundRect(
                  brush = Brush.verticalGradient(
                    colors = listOf(UgandaGreenPrimary, UgandaGreenDark),
                    startY = topY,
                    endY = topY + examH
                  ),
                  topLeft = Offset(x, topY),
                  size = Size(barW, examH),
                  cornerRadius = CornerRadius(10f, 10f)
                )
              }
              // Bottom slice: AoI (20%)
              if (aoiH > 0f) {
                drawRoundRect(
                  color = UgandaGold,
                  topLeft = Offset(x, chartH - aoiH),
                  size = Size(barW, aoiH),
                  cornerRadius = CornerRadius(6f, 6f)
                )
              }
            } else {
              // Single composite grade bar colored by score tier
              val barColor = when {
                point.totalWeightedPercent >= 75f -> UgandaGreenPrimary
                point.totalWeightedPercent >= 50f -> AcademicIndigo
                else -> UgandaCrimson
              }
              drawRoundRect(
                brush = Brush.verticalGradient(
                  colors = listOf(barColor, barColor.copy(alpha = 0.72f)),
                  startY = topY,
                  endY = chartH
                ),
                topLeft = Offset(x, topY),
                size = Size(barW, totalBarH),
                cornerRadius = CornerRadius(10f, 10f)
              )
            }

            if (isSelected && point.hasData) {
              drawRoundRect(
                color = UgandaGoldDark,
                topLeft = Offset(x - 3f, topY - 3f),
                size = Size(barW + 6f, totalBarH + 4f),
                cornerRadius = CornerRadius(12f, 12f),
                style = Stroke(width = 3.5f)
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      // Interactive X-Axis Term Labels
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 42.dp)
      ) {
        termBars.forEachIndexed { idx, point ->
          val isSelected = idx == highlightedIndex
          Column(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(8.dp))
              .background(if (isSelected) UgandaGreenPrimary.copy(alpha = 0.1f) else Color.Transparent)
              .clickable {
                highlightedIndex = idx
                onTermSelected(point.term)
              }
              .padding(vertical = 4.dp)
              .testTag("student_barchart_xaxis_${point.term.name}"),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text(
              text = point.term.displayName,
              fontSize = 11.sp,
              fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
              color = if (isSelected) UgandaGreenDark else MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = if (point.hasData) "${UgandaCurriculumHelper.formatScore(point.totalWeightedPercent)}%" else "Pending",
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              color = if (point.hasData) UgandaGreenPrimary else Color.Gray
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))
      HorizontalDivider(color = BorderLight, thickness = 0.6.dp)
      Spacer(modifier = Modifier.height(8.dp))

      // Recharts-style Legend
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        if (stackedMode == 0) {
          LegendDot(color = UgandaGold, label = "AoI Contribution (20%)")
          LegendDot(color = UgandaGreenPrimary, label = "Exam Contribution (80%)")
        } else {
          LegendDot(color = UgandaGreenPrimary, label = "≥75% Mastery")
          LegendDot(color = AcademicIndigo, label = "50–74% Pass")
          LegendDot(color = UgandaCrimson, label = "<50% Support")
        }
      }
    }
  }
}

@Composable
private fun BarModePill(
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
      .padding(horizontal = 8.dp, vertical = 5.dp)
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
private fun LegendDot(color: Color, label: String) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(
      modifier = Modifier
        .size(9.dp)
        .clip(CircleShape)
        .background(color)
    )
    Spacer(modifier = Modifier.width(5.dp))
    Text(
      text = label,
      fontSize = 10.sp,
      fontWeight = FontWeight.SemiBold,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )
  }
}
