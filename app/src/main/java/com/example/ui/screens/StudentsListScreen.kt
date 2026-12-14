package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import com.example.data.model.SchoolLevel
import com.example.data.model.StandardALevelCombinations
import com.example.data.model.Student
import com.example.ui.components.LearnerProfileAvatar
import com.example.ui.components.LearnerProfileModal
import com.example.ui.theme.UgandaGold
import com.example.ui.theme.UgandaGreenDark
import com.example.ui.theme.UgandaGreenPrimary

@Composable
fun StudentsListScreen(
  schoolLevel: SchoolLevel,
  students: List<Student>,
  selectedClassFilter: String,
  searchQuery: String,
  onClassFilterChanged: (String) -> Unit,
  onSearchQueryChanged: (String) -> Unit,
  onSelectStudent: (Long) -> Unit,
  onRegisterStudent: (lin: String, name: String, gender: String, classLevel: String, stream: String, guardian: String, phone: String, combination: String, principals: String, subsidiaries: String, photoUri: String?, targetLevel: SchoolLevel) -> Unit,
  onUpdateStudentPhoto: ((Long, String?) -> Unit)? = null,
  onOpenClassMarkSheets: (() -> Unit)? = null,
  onOpenProfileSummary: ((Long) -> Unit)? = null,
  onLevelSelected: ((SchoolLevel) -> Unit)? = null,
  onBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  BackHandler(onBack = onBack)
  val context = LocalContext.current
  var showAddDialog by remember { mutableStateOf(false) }
  var selectedStudentForProfile by remember { mutableStateOf<Student?>(null) }

  Scaffold(
    floatingActionButton = {
      FloatingActionButton(
        onClick = { showAddDialog = true },
        containerColor = UgandaGreenPrimary,
        contentColor = Color.White,
        modifier = Modifier.testTag("fab_add_student")
      ) {
        Icon(Icons.Default.Add, contentDescription = "Add Learner")
      }
    }
  ) { padding ->
    Column(
      modifier = modifier
        .fillMaxSize()
        .padding(padding)
        .padding(horizontal = 16.dp)
    ) {
      Spacer(modifier = Modifier.height(8.dp))
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f)
        ) {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
          Column {
            Text(
              text = "Learners Register & Enrollment",
              fontSize = 17.sp,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = "${schoolLevel.displayName} • MoES",
              fontSize = 11.sp,
              color = UgandaGreenPrimary,
              fontWeight = FontWeight.SemiBold
            )
          }
        }
        if (onOpenClassMarkSheets != null) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(10.dp))
              .background(UgandaGreenPrimary.copy(alpha = 0.12f))
              .clickable(onClick = onOpenClassMarkSheets)
              .padding(horizontal = 10.dp, vertical = 7.dp)
              .testTag("button_open_class_mark_sheets")
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.TableChart, contentDescription = "Mark Sheets", tint = UgandaGreenPrimary, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Mark Sheets", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UgandaGreenPrimary)
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Search Field
      OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchQueryChanged,
        placeholder = { Text("Search by name or LIN...") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { onSearchQueryChanged("") }) {
              Icon(Icons.Default.Close, contentDescription = "Clear search")
            }
          }
        },
        modifier = Modifier
          .fillMaxWidth()
          .testTag("students_search_input"),
        shape = RoundedCornerShape(12.dp),
        singleLine = true
      )

      Spacer(modifier = Modifier.height(10.dp))

      // Education Tier Switcher (Primary vs Lower Secondary vs A-Level)
      if (onLevelSelected != null) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          listOf(
            SchoolLevel.PRIMARY to "Primary (P.1–P.7)",
            SchoolLevel.SECONDARY to "Lower Sec (S.1–S.4)",
            SchoolLevel.UPPER_SECONDARY to "A-Level"
          ).forEach { (lvl, label) ->
            val isActive = lvl == schoolLevel
            Box(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(if (isActive) UgandaGreenDark else MaterialTheme.colorScheme.surfaceVariant)
                .clickable { onLevelSelected(lvl) }
                .padding(horizontal = 8.dp, vertical = 8.dp)
                .testTag("students_level_tab_${lvl.name}"),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                color = if (isActive) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
      }

      // Class Filter Chips
      val classOptions = listOf("All") + schoolLevel.classLevels
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(classOptions.size) { index ->
          val cl = classOptions[index]
          val isSelected = cl == selectedClassFilter
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(10.dp))
              .background(if (isSelected) UgandaGreenPrimary else MaterialTheme.colorScheme.surfaceVariant)
              .clickable { onClassFilterChanged(cl) }
              .padding(horizontal = 12.dp, vertical = 6.dp)
          ) {
            Text(
              text = if (cl == "All") "All Classes" else "Class $cl",
              fontSize = 12.sp,
              color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = "Registered Learners (${students.size})",
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      Spacer(modifier = Modifier.height(8.dp))

      LazyColumn(
        modifier = Modifier
          .weight(1f)
          .testTag("students_directory_list"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        if (students.isEmpty()) {
          item {
            Card(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .testTag("students_empty_state"),
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Icon(Icons.Default.Person, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(36.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = "No matching learners found",
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "Tap the + button below to register a new Primary or Lower Secondary student.",
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        } else {
          items(students.size, key = { students[it].id }) { index ->
            val student = students[index]
            StudentDirectoryCard(
              student = student,
              onOpenProfile = { selectedStudentForProfile = student },
              onViewDetails = onOpenProfileSummary?.let { handler -> { handler(student.id) } },
              onViewReport = { onSelectStudent(student.id) },
              onUpdatePhoto = { newUri -> onUpdateStudentPhoto?.invoke(student.id, newUri) }
            )
          }
        }

        item {
          Spacer(modifier = Modifier.height(72.dp))
        }
      }
    }
  }

  // Learner Profile Modal dialog
  if (selectedStudentForProfile != null) {
    LearnerProfileModal(
      student = selectedStudentForProfile!!,
      onDismiss = { selectedStudentForProfile = null },
      onPhotoUpdated = { newUri ->
        onUpdateStudentPhoto?.invoke(selectedStudentForProfile!!.id, newUri)
        selectedStudentForProfile = selectedStudentForProfile!!.copy(photoUri = newUri)
      },
      onViewReportCard = { id ->
        selectedStudentForProfile = null
        onSelectStudent(id)
      },
      onViewProfileSummary = onOpenProfileSummary?.let { handler ->
        { id ->
          selectedStudentForProfile = null
          handler(id)
        }
      }
    )
  }

  if (showAddDialog) {
    AddStudentDialog(
      schoolLevel = schoolLevel,
      onDismiss = { showAddDialog = false },
      onConfirm = { lin, name, gender, classLevel, stream, guardian, phone, combination, principals, subsidiaries, photoUri, targetLevel ->
        onRegisterStudent(lin, name, gender, classLevel, stream, guardian, phone, combination, principals, subsidiaries, photoUri, targetLevel)
        showAddDialog = false
        Toast.makeText(context, "Learner registered in ${targetLevel.displayName}", Toast.LENGTH_SHORT).show()
      }
    )
  }
}

@Composable
fun StudentDirectoryCard(
  student: Student,
  onOpenProfile: () -> Unit,
  onViewReport: () -> Unit,
  onUpdatePhoto: (String?) -> Unit,
  onViewDetails: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  Card(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .clickable(onClick = onOpenProfile)
      .testTag("student_dir_item_${student.id}"),
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      LearnerProfileAvatar(
        photoUri = student.photoUri,
        fullName = student.fullName,
        gender = student.gender,
        size = 46.dp,
        shape = CircleShape,
        borderWidth = 1.5.dp,
        borderColor = UgandaGreenPrimary,
        isEditable = true,
        onPhotoSelected = onUpdatePhoto
      )

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = student.fullName,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "(${student.gender.take(1)})",
            fontSize = 12.sp,
            color = Color.Gray
          )
        }

        Text(
          text = "LIN: ${student.lin}",
          fontSize = 11.sp,
          fontWeight = FontWeight.SemiBold,
          color = UgandaGreenDark
        )

        Text(
          text = "Class ${student.classLevel} • Stream: ${student.stream} • Parent: ${student.guardianName}",
          fontSize = 11.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (student.combinationCode.isNotBlank()) {
          Spacer(modifier = Modifier.height(4.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(UgandaGold.copy(alpha = 0.2f))
                .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
              Text(
                text = "Comb: ${student.combinationCode}",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF78350F)
              )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = student.principalSubjects,
              fontSize = 10.sp,
              color = Color.DarkGray,
              maxLines = 1
            )
          }
        }
      }

      Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.End
      ) {
        if (onViewDetails != null) {
          Button(
            onClick = onViewDetails,
            colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenDark.copy(alpha = 0.12f)),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.testTag("student_dir_details_${student.id}")
          ) {
            Icon(
              Icons.Default.Analytics,
              contentDescription = "View Student Details",
              tint = UgandaGreenDark,
              modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Details", color = UgandaGreenDark, fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }
        }
        Button(
          onClick = onViewReport,
          colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenPrimary.copy(alpha = 0.1f)),
          contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier.testTag("student_dir_report_${student.id}")
        ) {
          Icon(
            Icons.Default.Description,
            contentDescription = "View Report Card",
            tint = UgandaGreenPrimary,
            modifier = Modifier.size(14.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text("Report", color = UgandaGreenPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddStudentDialog(
  schoolLevel: SchoolLevel,
  onDismiss: () -> Unit,
  onConfirm: (lin: String, name: String, gender: String, classLevel: String, stream: String, guardian: String, phone: String, combination: String, principals: String, subsidiaries: String, photoUri: String?, targetLevel: SchoolLevel) -> Unit
) {
  var selectedLevel by remember { mutableStateOf(schoolLevel) }
  var fullName by remember { mutableStateOf("") }
  var lin by remember { mutableStateOf("UG-2026-${(1000..9999).random()}") }
  var gender by remember { mutableStateOf("Male") }
  var photoUri by remember { mutableStateOf<String?>("drawable/img_learner_avatar_boy") }
  var classLevel by remember { mutableStateOf(schoolLevel.classLevels.first()) }
  var stream by remember { mutableStateOf(if (schoolLevel == SchoolLevel.UPPER_SECONDARY) "Sciences" else "North") }
  var guardianName by remember { mutableStateOf("") }
  var guardianPhone by remember { mutableStateOf("+256 ") }
  var validationError by remember { mutableStateOf<String?>(null) }

  // A-Level Combinations State
  var selectedCombination by remember {
    mutableStateOf(StandardALevelCombinations.ALL.first())
  }
  var combDropdownExpanded by remember { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = if (selectedLevel == SchoolLevel.UPPER_SECONDARY)
          "Register A-Level Candidate (S.5/S.6)"
        else
          "Register New Learner",
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp
      )
    },
    text = {
      Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
      ) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            LearnerProfileAvatar(
              photoUri = photoUri,
              fullName = fullName.ifBlank { "New Learner" },
              gender = gender,
              size = 68.dp,
              isEditable = true,
              onPhotoSelected = { photoUri = it }
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text("Tap camera badge to set photo", fontSize = 10.sp, color = Color.Gray)
          }
        }

        Text(
          text = "Education Level (Primary / Lower Secondary)",
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          color = UgandaGreenDark
        )
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          listOf(
            SchoolLevel.PRIMARY to "Primary",
            SchoolLevel.SECONDARY to "Lower Sec",
            SchoolLevel.UPPER_SECONDARY to "A-Level"
          ).forEach { (levelOption, shortLabel) ->
            val selected = selectedLevel == levelOption
            Box(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(8.dp))
                .background(if (selected) UgandaGreenPrimary else Color.LightGray.copy(alpha = 0.25f))
                .clickable {
                  selectedLevel = levelOption
                  classLevel = levelOption.classLevels.first()
                  if (levelOption == SchoolLevel.UPPER_SECONDARY && stream == "North") {
                    stream = "Sciences"
                  } else if (levelOption != SchoolLevel.UPPER_SECONDARY && stream == "Sciences") {
                    stream = "North"
                  }
                }
                .padding(vertical = 10.dp)
                .testTag("add_student_level_${levelOption.name}"),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = shortLabel,
                color = if (selected) Color.White else Color.Black,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
              )
            }
          }
        }

        OutlinedTextField(
          value = fullName,
          onValueChange = {
            fullName = it
            validationError = null
          },
          label = { Text("Full Learner Name *") },
          modifier = Modifier.fillMaxWidth().testTag("add_student_name")
        )
        OutlinedTextField(
          value = lin,
          onValueChange = {
            lin = it
            validationError = null
          },
          label = { Text("Unique Student ID (LIN) *") },
          modifier = Modifier.fillMaxWidth().testTag("add_student_lin")
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Box(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(8.dp))
              .background(if (gender == "Male") UgandaGreenPrimary else Color.LightGray.copy(alpha = 0.3f))
              .clickable {
                gender = "Male"
                if (photoUri == "drawable/img_learner_avatar_girl") {
                  photoUri = "drawable/img_learner_avatar_boy"
                }
              }
              .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
          ) {
            Text("Male", color = if (gender == "Male") Color.White else Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
          }
          Box(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(8.dp))
              .background(if (gender == "Female") UgandaGreenPrimary else Color.LightGray.copy(alpha = 0.3f))
              .clickable {
                gender = "Female"
                if (photoUri == "drawable/img_learner_avatar_boy") {
                  photoUri = "drawable/img_learner_avatar_girl"
                }
              }
              .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
          ) {
            Text("Female", color = if (gender == "Female") Color.White else Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
          }
        }

        // Quick class-level chips + custom Class & Stream
        Text(
          text = "Select Class Level (${selectedLevel.displayName})",
          fontSize = 11.sp,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          selectedLevel.classLevels.forEach { cls ->
            val selected = classLevel == cls
            Box(
              modifier = Modifier
                .testTag("add_student_class_$cls")
                .clip(RoundedCornerShape(8.dp))
                .background(if (selected) UgandaGreenPrimary else MaterialTheme.colorScheme.surfaceVariant)
                .clickable { classLevel = cls }
                .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
              Text(
                text = cls,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
              )
            }
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = classLevel,
            onValueChange = { classLevel = it },
            label = { Text("Class (${selectedLevel.classLevels.first()}–${selectedLevel.classLevels.last()})") },
            modifier = Modifier.weight(1f).testTag("add_student_class_input")
          )
          OutlinedTextField(
            value = stream,
            onValueChange = { stream = it },
            label = { Text("Stream") },
            modifier = Modifier.weight(1f).testTag("add_student_stream_input")
          )
        }

        // Upper Secondary Combination Selector
        if (selectedLevel == SchoolLevel.UPPER_SECONDARY) {
          Text(
            text = "A-Level Subject Combination (3 Principals + 2 Subsidiaries):",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = UgandaGreenDark
          )

          ExposedDropdownMenuBox(
            expanded = combDropdownExpanded,
            onExpandedChange = { combDropdownExpanded = !combDropdownExpanded }
          ) {
            OutlinedTextField(
              value = "${selectedCombination.code} — ${selectedCombination.name}",
              onValueChange = {},
              readOnly = true,
              label = { Text("Select Approved Combination") },
              trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = combDropdownExpanded) },
              modifier = Modifier.fillMaxWidth().menuAnchor()
            )
            ExposedDropdownMenu(
              expanded = combDropdownExpanded,
              onDismissRequest = { combDropdownExpanded = false }
            ) {
              StandardALevelCombinations.ALL.forEach { comb ->
                DropdownMenuItem(
                  text = {
                    Column {
                      Text("${comb.code} (${comb.category})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                      Text(comb.summaryText, fontSize = 10.sp, color = Color.Gray)
                    }
                  },
                  onClick = {
                    selectedCombination = comb
                    combDropdownExpanded = false
                  }
                )
              }
            }
          }

          // Combination detail card
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7))
          ) {
            Column(modifier = Modifier.padding(8.dp)) {
              Text("• 3 Principals: ${selectedCombination.principal1}, ${selectedCombination.principal2}, ${selectedCombination.principal3}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF78350F))
              Text("• 2 Subsidiaries: General Paper (Compulsory) + ${selectedCombination.subsidiary2}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF78350F))
            }
          }

          // UNEB Economics Subsidiary Policy Banner
          if (selectedCombination.offersEconomics) {
            Card(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(8.dp),
              colors = CardDefaults.cardColors(
                containerColor = if (!selectedCombination.offersPrincipalMathematics) Color(0xFFEFF6FF) else Color(0xFFF0FDF4)
              )
            ) {
              Column(modifier = Modifier.padding(8.dp)) {
                Text(
                  text = "📜 UNEB Policy: ${selectedCombination.economicsSubsidiaryPolicyNote}",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (!selectedCombination.offersPrincipalMathematics) Color(0xFF1E40AF) else Color(0xFF166534)
                )
                Text(
                  text = if (!selectedCombination.offersPrincipalMathematics)
                    "Learners taking Economics without Principal Math must offer Subsidiary Mathematics."
                  else
                    "Learners taking Economics with Principal Math must offer Subsidiary ICT.",
                  fontSize = 9.sp,
                  color = if (!selectedCombination.offersPrincipalMathematics) Color(0xFF1E3A8A) else Color(0xFF14532D)
                )
              }
            }
          }
        }

        OutlinedTextField(
          value = guardianName,
          onValueChange = { guardianName = it },
          label = { Text("Parent / Guardian Name") },
          modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
          value = guardianPhone,
          onValueChange = { guardianPhone = it },
          label = { Text("Parent Contact Phone") },
          modifier = Modifier.fillMaxWidth()
        )
        if (validationError != null) {
          Text(
            text = validationError!!,
            color = MaterialTheme.colorScheme.error,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          when {
            fullName.isBlank() -> validationError = "Please enter the learner's full name."
            lin.isBlank() -> validationError = "Please enter a unique Student ID (LIN)."
            else -> {
              val combCode = if (selectedLevel == SchoolLevel.UPPER_SECONDARY) selectedCombination.code else ""
              val principals = if (selectedLevel == SchoolLevel.UPPER_SECONDARY)
                "${selectedCombination.principal1}, ${selectedCombination.principal2}, ${selectedCombination.principal3}" else ""
              val subsidiaries = if (selectedLevel == SchoolLevel.UPPER_SECONDARY)
                "General Paper, ${selectedCombination.subsidiary2}" else ""

              onConfirm(
                lin.trim(),
                fullName.trim(),
                gender,
                classLevel.trim().ifBlank { selectedLevel.classLevels.first() },
                stream.trim().ifBlank { "North" },
                guardianName.trim(),
                guardianPhone.trim(),
                combCode,
                principals,
                subsidiaries,
                photoUri,
                selectedLevel
              )
            }
          }
        },
        colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenPrimary),
        modifier = Modifier.testTag("confirm_add_student")
      ) {
        Text("Register")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel")
      }
    }
  )
}
