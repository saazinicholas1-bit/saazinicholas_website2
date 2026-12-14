package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AcademicTerm
import com.example.data.model.SchoolLevel
import com.example.ui.theme.UgandaGold
import com.example.ui.theme.UgandaGreenDark
import com.example.ui.theme.UgandaGreenPrimary

@Composable
fun UgandaBannerCard(
  schoolLevel: SchoolLevel,
  selectedTerm: AcademicTerm,
  onLevelSelected: (SchoolLevel) -> Unit,
  onTermSelected: (AcademicTerm) -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    colors = CardDefaults.cardColors(containerColor = UgandaGreenDark)
  ) {
    Box(modifier = Modifier.fillMaxWidth()) {
      // Background Image
      Image(
        painter = painterResource(id = R.drawable.banner_uganda_school),
        contentDescription = "Uganda School Classroom",
        contentScale = ContentScale.Crop,
        modifier = Modifier
          .fillMaxWidth()
          .height(180.dp)
      )

      // Gradient overlay for high legibility
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(180.dp)
          .background(
            Brush.verticalGradient(
              colors = listOf(
                UgandaGreenDark.copy(alpha = 0.70f),
                UgandaGreenDark.copy(alpha = 0.95f)
              )
            )
          )
      )

      // Content inside banner
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp)
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth()
        ) {
          Image(
            painter = painterResource(id = R.drawable.ic_school_crest),
            contentDescription = "EduTrack Uganda Crest",
            modifier = Modifier
              .size(46.dp)
              .clip(CircleShape)
              .border(2.dp, UgandaGold, CircleShape)
          )
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "EDUTRACK UGANDA",
              color = UgandaGold,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = 1.sp
            )
            Text(
              text = when (schoolLevel) {
                SchoolLevel.UPPER_SECONDARY -> "Upper Secondary (A-Level UACE 20-Point System)"
                SchoolLevel.SECONDARY -> "New Lower Secondary Curriculum (NCDC)"
                SchoolLevel.PRIMARY -> "Primary Assessment & PLE Tracker"
              },
              color = Color.White,
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 1
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Level Switcher Tabs (3 levels: Primary, O-Level, A-Level)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.35f))
            .padding(3.dp),
          horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
          SchoolLevel.values().forEach { level ->
            val isSelected = level == schoolLevel
            val label = when (level) {
              SchoolLevel.PRIMARY -> "Primary"
              SchoolLevel.SECONDARY -> "O-Level"
              SchoolLevel.UPPER_SECONDARY -> "A-Level"
            }
            val subLabel = when (level) {
              SchoolLevel.PRIMARY -> "P.1-7"
              SchoolLevel.SECONDARY -> "S.1-4"
              SchoolLevel.UPPER_SECONDARY -> "S.5-6"
            }
            Box(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(9.dp))
                .background(if (isSelected) UgandaGold else Color.Transparent)
                .clickable { onLevelSelected(level) }
                .padding(vertical = 7.dp, horizontal = 2.dp),
              contentAlignment = Alignment.Center
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
              ) {
                Icon(
                  imageVector = Icons.Default.School,
                  contentDescription = null,
                  tint = if (isSelected) Color.Black else Color.White.copy(alpha = 0.8f),
                  modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Column(horizontalAlignment = Alignment.Start) {
                  Text(
                    text = label,
                    color = if (isSelected) Color.Black else Color.White,
                    fontSize = 11.sp,
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    maxLines = 1
                  )
                  Text(
                    text = subLabel,
                    color = if (isSelected) Color.Black.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.7f),
                    fontSize = 9.sp,
                    maxLines = 1
                  )
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Term Switcher Chips
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.CalendarMonth,
              contentDescription = null,
              tint = UgandaGold,
              modifier = Modifier.size(16.dp)
            )
            Text(
              text = "2026 Academic Year:",
              color = Color.White.copy(alpha = 0.85f),
              fontSize = 11.sp,
              fontWeight = FontWeight.Medium
            )
          }

          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AcademicTerm.values().forEach { term ->
              val isSelected = term == selectedTerm
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .background(
                    if (isSelected) UgandaGreenPrimary else Color.White.copy(alpha = 0.15f)
                  )
                  .border(
                    width = 1.dp,
                    color = if (isSelected) UgandaGold else Color.White.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp)
                  )
                  .clickable { onTermSelected(term) }
                  .padding(horizontal = 10.dp, vertical = 4.dp)
              ) {
                Text(
                  text = term.shortName,
                  color = if (isSelected) UgandaGold else Color.White,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }
        }
      }
    }
  }
}
