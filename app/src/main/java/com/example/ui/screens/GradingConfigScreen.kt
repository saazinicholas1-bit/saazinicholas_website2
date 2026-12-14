package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CompetencyLevel
import com.example.data.model.CurriculumConfigPresets
import com.example.data.model.CurriculumGradingConfig
import com.example.data.model.SchoolLevel
import com.example.data.model.UgandaCurriculumHelper
import com.example.ui.components.CompetencyBadge
import com.example.ui.components.PrimaryGradeBadge
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicTeal
import com.example.ui.theme.BorderLight
import com.example.ui.theme.UgandaCrimson
import com.example.ui.theme.UgandaGold
import com.example.ui.theme.UgandaGoldDark
import com.example.ui.theme.UgandaGreenDark
import com.example.ui.theme.UgandaGreenPrimary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun GradingConfigScreen(
  currentConfig: CurriculumGradingConfig,
  initialSchoolLevel: SchoolLevel,
  onSaveConfig: (CurriculumGradingConfig, (Boolean, String) -> Unit) -> Unit,
  onResetDefault: ((Boolean, String) -> Unit) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  BackHandler(onBack = onBack)
  val context = LocalContext.current

  var selectedTab by remember(initialSchoolLevel) {
    mutableIntStateOf(if (initialSchoolLevel == SchoolLevel.PRIMARY) 1 else 0)
  }

  var draftConfig by remember { mutableStateOf(currentConfig) }
  LaunchedEffect(currentConfig) {
    draftConfig = currentConfig
  }

  val validation = remember(draftConfig) { draftConfig.validate() }
  val hasUnsavedChanges = draftConfig != currentConfig

  // Live simulator inputs
  var simAoiOutOf3 by remember { mutableFloatStateOf(2.4f) }
  var simExamPercent by remember { mutableFloatStateOf(76f) }
  var simProjectPercent by remember { mutableFloatStateOf(80f) }

  var simBotPercent by remember { mutableFloatStateOf(78f) }
  var simMotPercent by remember { mutableFloatStateOf(82f) }
  var simEotPercent by remember { mutableFloatStateOf(86f) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    // Top Header
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.testTag("button_grading_config_back")
        ) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
        }
        Column {
          Text(
            text = "Grading Scales & Weightings",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
          )
          Text(
            text = "Primary & New Lower Secondary Curriculum",
            fontSize = 11.sp,
            color = UgandaGreenPrimary,
            fontWeight = FontWeight.SemiBold
          )
        }
      }

      if (hasUnsavedChanges) {
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(UgandaGold.copy(alpha = 0.2f))
            .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
          Text(
            text = "UNSAVED",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = UgandaGoldDark
          )
        }
      }
    }

    // Curriculum Level Tabs
    TabRow(
      selectedTabIndex = selectedTab,
      containerColor = MaterialTheme.colorScheme.surface,
      contentColor = UgandaGreenPrimary,
      indicator = { tabPositions ->
        TabRowDefaults.SecondaryIndicator(
          modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
          color = UgandaGreenPrimary
        )
      }
    ) {
      Tab(
        selected = selectedTab == 0,
        onClick = { selectedTab = 0 },
        modifier = Modifier.testTag("tab_config_secondary"),
        text = {
          Text(
            text = "Lower Secondary (NCDC)",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
          )
        }
      )
      Tab(
        selected = selectedTab == 1,
        onClick = { selectedTab = 1 },
        modifier = Modifier.testTag("tab_config_primary"),
        text = {
          Text(
            text = "Primary (PLE / CA)",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
          )
        }
      )
    }

    // Scrollable Editor Body
    LazyColumn(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .padding(horizontal = 16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      item { Spacer(modifier = Modifier.height(4.dp)) }

      // Active Policy Summary Hero Card
      item {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
              Brush.linearGradient(listOf(UgandaGreenDark, UgandaGreenPrimary))
            )
            .padding(16.dp)
        ) {
          Column {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Tune, contentDescription = null, tint = UgandaGold, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "ACTIVE POLICY: ${draftConfig.presetName.uppercase()}",
                  color = UgandaGold,
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  letterSpacing = 0.8.sp
                )
              }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = if (selectedTab == 0)
                "Lower Secondary: ${draftConfig.secondaryWeightSummary}"
              else
                "Primary Weighting: ${draftConfig.primaryWeightSummary}",
              color = Color.White,
              fontSize = 15.sp,
              fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(3.dp))
            val auditInfo = if (currentConfig.updatedAtMillis > 0L) {
              val dateText = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
                .format(Date(currentConfig.updatedAtMillis))
              "Last saved by ${currentConfig.updatedBy} on $dateText"
            } else {
              "MoES & NCDC Uganda baseline configuration active"
            }
            Text(
              text = auditInfo,
              color = Color.White.copy(alpha = 0.8f),
              fontSize = 11.sp
            )
          }
        }
      }

      // Quick Presets Carousel
      item {
        Column {
          Text(
            text = "Curriculum Policy Presets",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
          )
          Spacer(modifier = Modifier.height(6.dp))
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(CurriculumConfigPresets.ALL.size) { index ->
              val preset = CurriculumConfigPresets.ALL[index]
              val isActive = draftConfig.presetName == preset.presetName &&
                draftConfig.secondaryAoiWeightPercent == preset.secondaryAoiWeightPercent &&
                draftConfig.secondaryExamWeightPercent == preset.secondaryExamWeightPercent &&
                draftConfig.primaryEotWeightPercent == preset.primaryEotWeightPercent &&
                draftConfig.primaryD1Min == preset.primaryD1Min
              Surface(
                modifier = Modifier
                  .clip(RoundedCornerShape(12.dp))
                  .clickable {
                    draftConfig = preset.copy(
                      updatedBy = draftConfig.updatedBy,
                      updatedAtMillis = draftConfig.updatedAtMillis
                    )
                  }
                  .testTag("preset_chip_$index"),
                shape = RoundedCornerShape(12.dp),
                color = if (isActive) UgandaGreenPrimary else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                  1.dp,
                  if (isActive) UgandaGreenPrimary else BorderLight
                )
              ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                  Text(
                    text = preset.presetName,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isActive) Color.White else MaterialTheme.colorScheme.onSurface
                  )
                  Text(
                    text = if (selectedTab == 0) preset.secondaryWeightSummary else preset.primaryWeightSummary,
                    fontSize = 10.sp,
                    color = if (isActive) UgandaGold else MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }
            }
          }
        }
      }

      // Validation Warning Card if any invalid weights or boundaries
      if (!validation.isValid) {
        item {
          Card(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("config_validation_error_card"),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = UgandaCrimson.copy(alpha = 0.1f)),
            border = BorderStroke(1.dp, UgandaCrimson.copy(alpha = 0.6f))
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.Top
            ) {
              Icon(Icons.Default.Warning, contentDescription = null, tint = UgandaCrimson, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Configuration Needs Adjustment", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = UgandaCrimson)
                validation.errors.forEach { err ->
                  Text("• $err", fontSize = 11.sp, color = UgandaCrimson)
                }
              }
            }
          }
        }
      }

      if (selectedTab == 0) {
        // ============================================================
        // LOWER SECONDARY (NCDC NEW CURRICULUM) CONFIGURATION
        // ============================================================
        item {
          SecondaryWeightingsCard(
            config = draftConfig,
            onConfigChange = { draftConfig = it.copy(presetName = "Custom Configuration") }
          )
        }

        item {
          SecondaryCompetencyScaleCard(
            config = draftConfig,
            onConfigChange = { draftConfig = it.copy(presetName = "Custom Configuration") }
          )
        }

        item {
          SecondarySimulatorCard(
            config = draftConfig,
            simAoi = simAoiOutOf3,
            simExam = simExamPercent,
            simProject = simProjectPercent,
            onSimAoiChange = { simAoiOutOf3 = it },
            onSimExamChange = { simExamPercent = it },
            onSimProjectChange = { simProjectPercent = it }
          )
        }
      } else {
        // ============================================================
        // PRIMARY CURRICULUM (PLE / CA) CONFIGURATION
        // ============================================================
        item {
          PrimaryWeightingsCard(
            config = draftConfig,
            onConfigChange = { draftConfig = it.copy(presetName = "Custom Configuration") }
          )
        }

        item {
          PrimaryGradingScaleCard(
            config = draftConfig,
            onConfigChange = { draftConfig = it.copy(presetName = "Custom Configuration") }
          )
        }

        item {
          PrimarySimulatorCard(
            config = draftConfig,
            simBot = simBotPercent,
            simMot = simMotPercent,
            simEot = simEotPercent,
            onSimBotChange = { simBotPercent = it },
            onSimMotChange = { simMotPercent = it },
            onSimEotChange = { simEotPercent = it }
          )
        }
      }

      item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    // Bottom Action Bar
    Surface(
      modifier = Modifier.fillMaxWidth(),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 6.dp,
      shadowElevation = 6.dp
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        OutlinedButton(
          onClick = {
            onResetDefault { ok, msg ->
              Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
          },
          modifier = Modifier
            .weight(0.9f)
            .height(48.dp)
            .testTag("button_reset_grading_defaults"),
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, BorderLight)
        ) {
          Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("MoES Default", fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }

        Button(
          onClick = {
            onSaveConfig(draftConfig) { ok, msg ->
              Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            }
          },
          enabled = validation.isValid,
          modifier = Modifier
            .weight(1.3f)
            .height(48.dp)
            .testTag("button_save_grading_config"),
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenPrimary)
        ) {
          Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(17.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Save Configuration", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
private fun SecondaryWeightingsCard(
  config: CurriculumGradingConfig,
  onConfigChange: (CurriculumGradingConfig) -> Unit
) {
  val total = config.secondaryWeightTotal
  val isBalanced = abs(total - 100f) <= 0.1f

  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, BorderLight)
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Assessment Component Weightings",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = "Define Formative AoI, Summative Exam, and Project shares (must equal 100%)",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isBalanced) UgandaGreenPrimary.copy(alpha = 0.14f) else UgandaCrimson.copy(alpha = 0.14f))
            .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
          Text(
            text = "Total: ${total.roundToInt()}%",
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (isBalanced) UgandaGreenPrimary else UgandaCrimson
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))
      LinearProgressIndicator(
        progress = { (total / 100f).coerceIn(0f, 1f) },
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
          .clip(RoundedCornerShape(3.dp)),
        color = if (isBalanced) UgandaGreenPrimary else UgandaCrimson,
        trackColor = MaterialTheme.colorScheme.surfaceVariant
      )

      Spacer(modifier = Modifier.height(14.dp))

      WeightSliderRow(
        label = "Formative Activities of Integration (AoI)",
        valuePercent = config.secondaryAoiWeightPercent,
        accentColor = UgandaGreenPrimary,
        maxPercent = 100f,
        testTag = "slider_secondary_aoi_weight",
        onValueChange = { newAoi ->
          val clamped = newAoi.roundToInt().toFloat().coerceIn(0f, 100f)
          onConfigChange(config.copy(secondaryAoiWeightPercent = clamped))
        }
      )

      Spacer(modifier = Modifier.height(10.dp))

      WeightSliderRow(
        label = "Summative End-of-Term / Year Exam",
        valuePercent = config.secondaryExamWeightPercent,
        accentColor = AcademicNavy,
        maxPercent = 100f,
        testTag = "slider_secondary_exam_weight",
        onValueChange = { newExam ->
          val clamped = newExam.roundToInt().toFloat().coerceIn(0f, 100f)
          onConfigChange(config.copy(secondaryExamWeightPercent = clamped))
        }
      )

      Spacer(modifier = Modifier.height(10.dp))

      WeightSliderRow(
        label = "Termly Project / Practical Work (Optional)",
        valuePercent = config.secondaryProjectWeightPercent,
        accentColor = AcademicTeal,
        maxPercent = 60f,
        testTag = "slider_secondary_project_weight",
        onValueChange = { newProj ->
          val clamped = newProj.roundToInt().toFloat().coerceIn(0f, 60f)
          onConfigChange(config.copy(secondaryProjectWeightPercent = clamped))
        }
      )

      if (!isBalanced) {
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(
          onClick = {
            val remainingExam = (100f - config.secondaryAoiWeightPercent - config.secondaryProjectWeightPercent)
              .coerceIn(0f, 100f)
            onConfigChange(config.copy(secondaryExamWeightPercent = remainingExam))
          },
          modifier = Modifier.testTag("button_balance_secondary_weights")
        ) {
          Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Auto-Balance Exam Weight to 100%", fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
private fun SecondaryCompetencyScaleCard(
  config: CurriculumGradingConfig,
  onConfigChange: (CurriculumGradingConfig) -> Unit
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, BorderLight)
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Text(
        text = "NCDC Competency Grading Scale (0.0 – 3.0)",
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold
      )
      Text(
        text = "Customize minimum scaled scores and descriptors for Level 3, Level 2, and Level 1.",
        fontSize = 11.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      // Level 3 Threshold
      ScaleThresholdStepper(
        title = "Level 3 (Outstanding) Minimum",
        valueText = "${UgandaCurriculumHelper.formatScore(config.secondaryLevel3MinScore, 2)} / 3.0 (${UgandaCurriculumHelper.formatScore(config.secondaryLevel3MinPercent, 1)}%)",
        accentColor = UgandaGreenPrimary,
        onDecrease = {
          val next = ((config.secondaryLevel3MinScore - 0.1f) * 10f).roundToInt() / 10f
          if (next > config.secondaryLevel2MinScore) {
            onConfigChange(config.copy(secondaryLevel3MinScore = next.coerceIn(1.0f, 3.0f)))
          }
        },
        onIncrease = {
          val next = ((config.secondaryLevel3MinScore + 0.1f) * 10f).roundToInt() / 10f
          onConfigChange(config.copy(secondaryLevel3MinScore = next.coerceIn(1.0f, 2.9f)))
        },
        minusTag = "button_sec_l3_minus",
        plusTag = "button_sec_l3_plus"
      )

      // Level 2 Threshold
      ScaleThresholdStepper(
        title = "Level 2 (Moderate) Minimum",
        valueText = "${UgandaCurriculumHelper.formatScore(config.secondaryLevel2MinScore, 2)} / 3.0 (${UgandaCurriculumHelper.formatScore(config.secondaryLevel2MinPercent, 1)}%)",
        accentColor = UgandaGoldDark,
        onDecrease = {
          val next = ((config.secondaryLevel2MinScore - 0.1f) * 10f).roundToInt() / 10f
          onConfigChange(config.copy(secondaryLevel2MinScore = next.coerceIn(0.5f, 2.5f)))
        },
        onIncrease = {
          val next = ((config.secondaryLevel2MinScore + 0.1f) * 10f).roundToInt() / 10f
          if (next < config.secondaryLevel3MinScore) {
            onConfigChange(config.copy(secondaryLevel2MinScore = next.coerceIn(0.5f, 2.5f)))
          }
        },
        minusTag = "button_sec_l2_minus",
        plusTag = "button_sec_l2_plus"
      )

      // Custom Descriptors
      OutlinedTextField(
        value = config.secondaryLevel3Label,
        onValueChange = { onConfigChange(config.copy(secondaryLevel3Label = it)) },
        label = { Text("Level 3 Label", fontSize = 11.sp) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
      )
      OutlinedTextField(
        value = config.secondaryLevel2Label,
        onValueChange = { onConfigChange(config.copy(secondaryLevel2Label = it)) },
        label = { Text("Level 2 Label", fontSize = 11.sp) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
      )
      OutlinedTextField(
        value = config.secondaryLevel1Label,
        onValueChange = { onConfigChange(config.copy(secondaryLevel1Label = it)) },
        label = { Text("Level 1 Label (Below Level 2)", fontSize = 11.sp) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
      )

      HorizontalDivider(color = BorderLight)

      ScaleThresholdStepper(
        title = "Pass / At-Risk Cutoff Benchmark",
        valueText = "${config.secondaryPassThresholdPercent.roundToInt()}%",
        accentColor = AcademicNavy,
        onDecrease = {
          onConfigChange(config.copy(secondaryPassThresholdPercent = (config.secondaryPassThresholdPercent - 5f).coerceIn(30f, 80f)))
        },
        onIncrease = {
          onConfigChange(config.copy(secondaryPassThresholdPercent = (config.secondaryPassThresholdPercent + 5f).coerceIn(30f, 80f)))
        },
        minusTag = "button_sec_pass_minus",
        plusTag = "button_sec_pass_plus"
      )
    }
  }
}

@Composable
private fun SecondarySimulatorCard(
  config: CurriculumGradingConfig,
  simAoi: Float,
  simExam: Float,
  simProject: Float,
  onSimAoiChange: (Float) -> Unit,
  onSimExamChange: (Float) -> Unit,
  onSimProjectChange: (Float) -> Unit
) {
  val simulated = UgandaCurriculumHelper.calculateSecondarySubjectResultWithPapers(
    subjectCode = "SIM",
    subjectName = "Preview",
    aoiScores = listOf(simAoi),
    singleExamFallback = simExam,
    schoolAoIWeight = config.secondaryAoiWeightPercent,
    schoolExamWeight = config.secondaryExamWeightPercent,
    schoolProjectWeight = config.secondaryProjectWeightPercent,
    projectScore = simProject,
    level3MinScore = config.secondaryLevel3MinScore,
    level2MinScore = config.secondaryLevel2MinScore
  )

  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = UgandaGreenPrimary.copy(alpha = 0.06f)),
    border = BorderStroke(1.dp, UgandaGreenPrimary.copy(alpha = 0.25f))
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Calculate, contentDescription = null, tint = UgandaGreenPrimary, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Live Grading Simulator (Lower Secondary)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = UgandaGreenDark)
      }
      Spacer(modifier = Modifier.height(8.dp))

      Text("Sample AoI: ${UgandaCurriculumHelper.formatScore(simAoi, 1)} / 3.0", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
      Slider(value = simAoi, onValueChange = onSimAoiChange, valueRange = 0f..3f)

      Text("Sample EoT Exam: ${simExam.roundToInt()}%", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
      Slider(value = simExam, onValueChange = onSimExamChange, valueRange = 0f..100f)

      if (config.secondaryProjectWeightPercent > 0f) {
        Text("Sample Project: ${simProject.roundToInt()}%", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        Slider(value = simProject, onValueChange = onSimProjectChange, valueRange = 0f..100f)
      }

      Spacer(modifier = Modifier.height(6.dp))
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .background(MaterialTheme.colorScheme.surface)
          .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Composite: ${UgandaCurriculumHelper.formatScore(simulated.compositePercentage)}% (${UgandaCurriculumHelper.formatScore(simulated.compositeScoreOutOf3, 2)}/3.0)",
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "AoI ${UgandaCurriculumHelper.formatScore(simulated.aoiContributionPercent)}% + Exam ${UgandaCurriculumHelper.formatScore(simulated.examContributionPercent)}%" +
              if (config.secondaryProjectWeightPercent > 0f) " + Proj ${UgandaCurriculumHelper.formatScore(simulated.projectContributionPercent)}%" else "",
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        CompetencyBadge(level = simulated.competencyLevel, compact = true)
      }
    }
  }
}

@Composable
private fun PrimaryWeightingsCard(
  config: CurriculumGradingConfig,
  onConfigChange: (CurriculumGradingConfig) -> Unit
) {
  val total = config.primaryWeightTotal
  val isBalanced = abs(total - 100f) <= 0.1f

  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, BorderLight)
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Primary Termly Weightings (BOT / MOT / EOT)", fontSize = 14.sp, fontWeight = FontWeight.Bold)
          Text(
            text = "Weight Beginning of Term, Mid-Term, and End of Term exams (total 100%)",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isBalanced) UgandaGreenPrimary.copy(alpha = 0.14f) else UgandaCrimson.copy(alpha = 0.14f))
            .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
          Text(
            text = "Total: ${total.roundToInt()}%",
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (isBalanced) UgandaGreenPrimary else UgandaCrimson
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))
      LinearProgressIndicator(
        progress = { (total / 100f).coerceIn(0f, 1f) },
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
          .clip(RoundedCornerShape(3.dp)),
        color = if (isBalanced) UgandaGreenPrimary else UgandaCrimson,
        trackColor = MaterialTheme.colorScheme.surfaceVariant
      )

      Spacer(modifier = Modifier.height(14.dp))

      WeightSliderRow(
        label = "BOT (Beginning of Term Assessment)",
        valuePercent = config.primaryBotWeightPercent,
        accentColor = UgandaGoldDark,
        maxPercent = 50f,
        testTag = "slider_primary_bot_weight",
        onValueChange = { onConfigChange(config.copy(primaryBotWeightPercent = it.roundToInt().toFloat().coerceIn(0f, 50f))) }
      )
      Spacer(modifier = Modifier.height(10.dp))

      WeightSliderRow(
        label = "MOT (Mid-Term Assessment)",
        valuePercent = config.primaryMotWeightPercent,
        accentColor = AcademicTeal,
        maxPercent = 50f,
        testTag = "slider_primary_mot_weight",
        onValueChange = { onConfigChange(config.copy(primaryMotWeightPercent = it.roundToInt().toFloat().coerceIn(0f, 50f))) }
      )
      Spacer(modifier = Modifier.height(10.dp))

      WeightSliderRow(
        label = "EOT (End of Term / Mock Exam)",
        valuePercent = config.primaryEotWeightPercent,
        accentColor = UgandaGreenPrimary,
        maxPercent = 100f,
        testTag = "slider_primary_eot_weight",
        onValueChange = { onConfigChange(config.copy(primaryEotWeightPercent = it.roundToInt().toFloat().coerceIn(0f, 100f))) }
      )

      if (!isBalanced) {
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(
          onClick = {
            val remainingEot = (100f - config.primaryBotWeightPercent - config.primaryMotWeightPercent)
              .coerceIn(0f, 100f)
            onConfigChange(config.copy(primaryEotWeightPercent = remainingEot))
          },
          modifier = Modifier.testTag("button_balance_primary_weights")
        ) {
          Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Auto-Balance EOT Weight to 100%", fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
private fun PrimaryGradingScaleCard(
  config: CurriculumGradingConfig,
  onConfigChange: (CurriculumGradingConfig) -> Unit
) {
  val rows = listOf(
    Triple("D1", 1, config.primaryD1Min to { v: Float -> config.copy(primaryD1Min = v) }),
    Triple("D2", 2, config.primaryD2Min to { v: Float -> config.copy(primaryD2Min = v) }),
    Triple("C3", 3, config.primaryC3Min to { v: Float -> config.copy(primaryC3Min = v) }),
    Triple("C4", 4, config.primaryC4Min to { v: Float -> config.copy(primaryC4Min = v) }),
    Triple("C5", 5, config.primaryC5Min to { v: Float -> config.copy(primaryC5Min = v) }),
    Triple("C6", 6, config.primaryC6Min to { v: Float -> config.copy(primaryC6Min = v) }),
    Triple("P7", 7, config.primaryP7Min to { v: Float -> config.copy(primaryP7Min = v) }),
    Triple("P8", 8, config.primaryP8Min to { v: Float -> config.copy(primaryP8Min = v) })
  )

  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, BorderLight)
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text("Primary Grading Scale Boundaries (D1 – F9)", fontSize = 14.sp, fontWeight = FontWeight.Bold)
      Text(
        text = "Adjust minimum % marks for Distinction (D1–D2), Credit (C3–C6), and Pass (P7–P8). Scores below P8 earn F9.",
        fontSize = 11.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      Spacer(modifier = Modifier.height(2.dp))

      rows.forEachIndexed { idx, (gradeLabel, aggPoint, pair) ->
        val minVal = pair.first
        val updater = pair.second
        val upperBound = if (idx == 0) 100 else (rows[idx - 1].third.first.roundToInt() - 1)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            PrimaryGradeBadge(gradeLabel = gradeLabel)
            Spacer(modifier = Modifier.width(8.dp))
            Column {
              Text(
                text = "Agg $aggPoint • >= ${minVal.roundToInt()}%",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = "Range: ${minVal.roundToInt()}% – ${upperBound.coerceAtLeast(minVal.roundToInt())}%",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = { onConfigChange(updater((minVal - 1f).coerceIn(1f, 99f))) },
              modifier = Modifier
                .size(36.dp)
                .testTag("button_primary_${gradeLabel}_minus")
            ) {
              Icon(Icons.Default.Remove, contentDescription = "Decrease $gradeLabel", modifier = Modifier.size(16.dp))
            }
            Text(
              text = "${minVal.roundToInt()}%",
              fontSize = 12.sp,
              fontWeight = FontWeight.ExtraBold,
              textAlign = TextAlign.Center,
              modifier = Modifier.width(38.dp)
            )
            IconButton(
              onClick = { onConfigChange(updater((minVal + 1f).coerceIn(1f, 99f))) },
              modifier = Modifier
                .size(36.dp)
                .testTag("button_primary_${gradeLabel}_plus")
            ) {
              Icon(Icons.Default.Add, contentDescription = "Increase $gradeLabel", modifier = Modifier.size(16.dp))
            }
          }
        }
      }

      // F9 Info Row
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .background(UgandaCrimson.copy(alpha = 0.08f))
          .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          PrimaryGradeBadge(gradeLabel = "F9")
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Agg 9 • Fail (Below ${config.primaryP8Min.roundToInt()}%)",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = UgandaCrimson
          )
        }
        Text("0% – ${(config.primaryP8Min.roundToInt() - 1).coerceAtLeast(0)}%", fontSize = 11.sp, color = UgandaCrimson)
      }

      HorizontalDivider(color = BorderLight)
      ScaleThresholdStepper(
        title = "Primary Pass Rate Cutoff",
        valueText = "${config.primaryPassThresholdPercent.roundToInt()}%",
        accentColor = AcademicNavy,
        onDecrease = {
          onConfigChange(config.copy(primaryPassThresholdPercent = (config.primaryPassThresholdPercent - 5f).coerceIn(30f, 80f)))
        },
        onIncrease = {
          onConfigChange(config.copy(primaryPassThresholdPercent = (config.primaryPassThresholdPercent + 5f).coerceIn(30f, 80f)))
        },
        minusTag = "button_primary_pass_minus",
        plusTag = "button_primary_pass_plus"
      )
    }
  }
}

@Composable
private fun PrimarySimulatorCard(
  config: CurriculumGradingConfig,
  simBot: Float,
  simMot: Float,
  simEot: Float,
  onSimBotChange: (Float) -> Unit,
  onSimMotChange: (Float) -> Unit,
  onSimEotChange: (Float) -> Unit
) {
  val weighted = config.computePrimaryWeightedScore(simBot, simMot, simEot) ?: simEot
  val grade = config.primaryGradeForScore(weighted)

  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = UgandaGold.copy(alpha = 0.08f)),
    border = BorderStroke(1.dp, UgandaGold.copy(alpha = 0.35f))
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Calculate, contentDescription = null, tint = UgandaGoldDark, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Live Grading Simulator (Primary)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = UgandaGoldDark)
      }
      Spacer(modifier = Modifier.height(8.dp))

      Text("Sample BOT: ${simBot.roundToInt()}%  •  MOT: ${simMot.roundToInt()}%  •  EOT: ${simEot.roundToInt()}%", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
      Slider(value = simBot, onValueChange = onSimBotChange, valueRange = 0f..100f)
      Slider(value = simMot, onValueChange = onSimMotChange, valueRange = 0f..100f)
      Slider(value = simEot, onValueChange = onSimEotChange, valueRange = 0f..100f)

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .background(MaterialTheme.colorScheme.surface)
          .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "Final Weighted Score: ${UgandaCurriculumHelper.formatScore(weighted)}%",
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold
          )
          Text(
            text = "${grade.remark} (Agg ${grade.aggregatePoint})",
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        PrimaryGradeBadge(gradeLabel = grade.gradeLabel)
      }
    }
  }
}

@Composable
private fun WeightSliderRow(
  label: String,
  valuePercent: Float,
  accentColor: Color,
  maxPercent: Float,
  testTag: String,
  onValueChange: (Float) -> Unit
) {
  Column {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = { onValueChange((valuePercent - 5f).coerceIn(0f, maxPercent)) },
          modifier = Modifier.size(32.dp)
        ) {
          Icon(Icons.Default.Remove, contentDescription = "Decrease $label", modifier = Modifier.size(14.dp))
        }
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(accentColor.copy(alpha = 0.14f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
          Text(
            text = "${valuePercent.roundToInt()}%",
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = accentColor
          )
        }
        IconButton(
          onClick = { onValueChange((valuePercent + 5f).coerceIn(0f, maxPercent)) },
          modifier = Modifier.size(32.dp)
        ) {
          Icon(Icons.Default.Add, contentDescription = "Increase $label", modifier = Modifier.size(14.dp))
        }
      }
    }
    Slider(
      value = valuePercent.coerceIn(0f, maxPercent),
      onValueChange = onValueChange,
      valueRange = 0f..maxPercent,
      colors = SliderDefaults.colors(
        thumbColor = accentColor,
        activeTrackColor = accentColor
      ),
      modifier = Modifier.testTag(testTag)
    )
  }
}

@Composable
private fun ScaleThresholdStepper(
  title: String,
  valueText: String,
  accentColor: Color,
  onDecrease: () -> Unit,
  onIncrease: () -> Unit,
  minusTag: String,
  plusTag: String
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(10.dp))
      .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
      .padding(horizontal = 10.dp, vertical = 6.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold)
      Text(valueText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = accentColor)
    }
    Row {
      IconButton(
        onClick = onDecrease,
        modifier = Modifier
          .size(40.dp)
          .testTag(minusTag)
      ) {
        Icon(Icons.Default.Remove, contentDescription = "Decrease $title", modifier = Modifier.size(16.dp))
      }
      IconButton(
        onClick = onIncrease,
        modifier = Modifier
          .size(40.dp)
          .testTag(plusTag)
      ) {
        Icon(Icons.Default.Add, contentDescription = "Increase $title", modifier = Modifier.size(16.dp))
      }
    }
  }
}
