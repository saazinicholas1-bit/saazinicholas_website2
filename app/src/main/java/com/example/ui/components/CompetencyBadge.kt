package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CompetencyLevel
import com.example.ui.theme.Level1BasicBg
import com.example.ui.theme.Level1BasicText
import com.example.ui.theme.Level2ModerateBg
import com.example.ui.theme.Level2ModerateText
import com.example.ui.theme.Level3OutstandingBg
import com.example.ui.theme.Level3OutstandingText

@Composable
fun CompetencyBadge(
  level: CompetencyLevel,
  modifier: Modifier = Modifier,
  compact: Boolean = false
) {
  val (bgColor, textColor, icon, label) = when (level) {
    CompetencyLevel.OUTSTANDING -> Quad(
      Level3OutstandingBg,
      Level3OutstandingText,
      Icons.Default.Star,
      if (compact) "L3 Outstanding" else "Level 3: Outstanding"
    )
    CompetencyLevel.MODERATE -> Quad(
      Level2ModerateBg,
      Level2ModerateText,
      Icons.Default.CheckCircle,
      if (compact) "L2 Moderate" else "Level 2: Moderate"
    )
    CompetencyLevel.BASIC -> Quad(
      Level1BasicBg,
      Level1BasicText,
      Icons.Default.Info,
      if (compact) "L1 Basic" else "Level 1: Basic"
    )
  }

  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = modifier
      .clip(RoundedCornerShape(12.dp))
      .background(bgColor)
      .border(1.dp, textColor.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
      .padding(horizontal = 8.dp, vertical = 4.dp)
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = textColor,
      modifier = Modifier.size(14.dp)
    )
    Spacer(modifier = Modifier.width(4.dp))
    Text(
      text = label,
      color = textColor,
      fontSize = 11.sp,
      fontWeight = FontWeight.Bold
    )
  }
}

@Composable
fun PrimaryDivisionBadge(
  division: String,
  totalAggregate: Int,
  modifier: Modifier = Modifier
) {
  val (bgColor, textColor) = when (division) {
    "Division 1" -> Pair(Color(0xFFE6F4EA), Color(0xFF137333))
    "Division 2" -> Pair(Color(0xFFE8F0FE), Color(0xFF1A73E8))
    "Division 3" -> Pair(Color(0xFFFEF7E0), Color(0xFFB06000))
    "Division 4" -> Pair(Color(0xFFFFF0D4), Color(0xFFC05621))
    else -> Pair(Color(0xFFFCE8E6), Color(0xFFC5221F))
  }

  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = modifier
      .clip(RoundedCornerShape(12.dp))
      .background(bgColor)
      .border(1.dp, textColor.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
      .padding(horizontal = 8.dp, vertical = 4.dp)
  ) {
    Box(
      modifier = Modifier
        .size(8.dp)
        .clip(CircleShape)
        .background(textColor)
    )
    Spacer(modifier = Modifier.width(6.dp))
    Text(
      text = "$division (Agg $totalAggregate)",
      color = textColor,
      fontSize = 11.sp,
      fontWeight = FontWeight.Bold
    )
  }
}

@Composable
fun PrimaryGradeBadge(
  gradeLabel: String,
  modifier: Modifier = Modifier
) {
  val (bgColor, textColor) = when {
    gradeLabel.startsWith("D") -> Pair(Color(0xFFE6F4EA), Color(0xFF137333))
    gradeLabel.startsWith("C") -> Pair(Color(0xFFE8F0FE), Color(0xFF1A73E8))
    gradeLabel.startsWith("P") -> Pair(Color(0xFFFEF7E0), Color(0xFFB06000))
    else -> Pair(Color(0xFFFCE8E6), Color(0xFFC5221F))
  }

  Box(
    contentAlignment = Alignment.Center,
    modifier = modifier
      .clip(RoundedCornerShape(8.dp))
      .background(bgColor)
      .border(1.dp, textColor.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
      .padding(horizontal = 8.dp, vertical = 4.dp)
  ) {
    Text(
      text = gradeLabel,
      color = textColor,
      fontSize = 11.sp,
      fontWeight = FontWeight.ExtraBold
    )
  }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
