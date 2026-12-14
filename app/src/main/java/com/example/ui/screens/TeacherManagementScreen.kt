package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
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
import com.example.data.model.Teacher
import com.example.ui.theme.UgandaGold
import com.example.ui.theme.UgandaGreenDark
import com.example.ui.theme.UgandaGreenPrimary

@Composable
fun TeacherManagementScreen(
  teachers: List<Teacher>,
  onSaveTeacher: (staffId: String, name: String, email: String, phone: String, dept: String, subjects: String, classes: String, qualifications: String) -> Unit,
  onDeleteTeacher: (Teacher) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  BackHandler(onBack = onBack)
  val context = LocalContext.current
  var showAddDialog by remember { mutableStateOf(false) }
  var searchQuery by remember { mutableStateOf("") }
  var selectedDepartment by remember { mutableStateOf("All") }

  val departments = listOf("All", "Sciences", "Mathematics", "Languages", "Humanities", "Vocational")

  val filteredTeachers = teachers.filter { teacher ->
    val matchesDept = selectedDepartment == "All" || teacher.department.contains(selectedDepartment, ignoreCase = true)
    val matchesSearch = searchQuery.isBlank() ||
        teacher.fullName.contains(searchQuery, ignoreCase = true) ||
        teacher.staffId.contains(searchQuery, ignoreCase = true) ||
        teacher.assignedSubjects.contains(searchQuery, ignoreCase = true)
    matchesDept && matchesSearch
  }

  Scaffold(
    floatingActionButton = {
      FloatingActionButton(
        onClick = { showAddDialog = true },
        containerColor = UgandaGreenPrimary,
        contentColor = Color.White,
        modifier = Modifier.testTag("fab_add_teacher")
      ) {
        Icon(Icons.Default.Add, contentDescription = "Add Teacher")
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
        modifier = Modifier.fillMaxWidth()
      ) {
        IconButton(onClick = onBack) {
          Icon(Icons.Default.ArrowBack, contentDescription = "Back")
        }
        Column {
          Text(
            text = "Teaching Staff Management",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = "Faculty Directory, Subject Allocations & Workload",
            fontSize = 11.sp,
            color = UgandaGreenPrimary,
            fontWeight = FontWeight.SemiBold
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Search Field
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = { Text("Search by teacher name, staff ID, or subject...") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { searchQuery = "" }) {
              Icon(Icons.Default.Close, contentDescription = "Clear search")
            }
          }
        },
        modifier = Modifier
          .fillMaxWidth()
          .testTag("teacher_search_input"),
        shape = RoundedCornerShape(12.dp),
        singleLine = true
      )

      Spacer(modifier = Modifier.height(10.dp))

      // Department Filter Chips
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(departments.size) { index ->
          val dept = departments[index]
          val isSelected = dept == selectedDepartment
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(10.dp))
              .background(if (isSelected) UgandaGreenPrimary else MaterialTheme.colorScheme.surfaceVariant)
              .clickable { selectedDepartment = dept }
              .padding(horizontal = 12.dp, vertical = 6.dp)
          ) {
            Text(
              text = if (dept == "All") "All Faculty" else dept,
              fontSize = 12.sp,
              color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = "Registered Teachers (${filteredTeachers.size})",
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      Spacer(modifier = Modifier.height(8.dp))

      LazyColumn(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        items(filteredTeachers.size) { index ->
          val teacher = filteredTeachers[index]
          TeacherCardItem(
            teacher = teacher,
            onDelete = { onDeleteTeacher(teacher) }
          )
        }

        item {
          Spacer(modifier = Modifier.height(72.dp))
        }
      }
    }
  }

  if (showAddDialog) {
    AddTeacherDialog(
      onDismiss = { showAddDialog = false },
      onConfirm = { staffId, name, email, phone, dept, subjects, classes, quals ->
        onSaveTeacher(staffId, name, email, phone, dept, subjects, classes, quals)
        showAddDialog = false
        Toast.makeText(context, "Teacher added to faculty register!", Toast.LENGTH_SHORT).show()
      }
    )
  }
}

@Composable
fun TeacherCardItem(
  teacher: Teacher,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    modifier = modifier
      .fillMaxWidth()
      .testTag("teacher_card_${teacher.id}"),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
              .size(44.dp)
              .clip(CircleShape)
              .background(UgandaGreenPrimary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = teacher.fullName.split(" ").mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString(""),
              color = UgandaGreenPrimary,
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(
              text = teacher.fullName,
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "Staff ID: ${teacher.staffId} • ${teacher.department}",
              fontSize = 11.sp,
              color = UgandaGreenDark,
              fontWeight = FontWeight.SemiBold
            )
          }
        }

        IconButton(onClick = onDelete) {
          Icon(Icons.Default.Delete, contentDescription = "Remove Teacher", tint = Color.Gray, modifier = Modifier.size(18.dp))
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Teaching Allocation Info
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(8.dp))
          .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
          .padding(8.dp)
      ) {
        Column {
          Row {
            Text("Subjects: ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UgandaGreenPrimary)
            Text(teacher.assignedSubjects, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
          }
          Spacer(modifier = Modifier.height(2.dp))
          Row {
            Text("Classes: ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UgandaGold)
            Text(teacher.assignedClasses, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
          }
          Spacer(modifier = Modifier.height(2.dp))
          Row {
            Text("Qualifications: ", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            Text(teacher.qualifications, fontSize = 10.sp, color = Color.Gray)
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.Email, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(13.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(teacher.email, fontSize = 10.sp, color = Color.Gray)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.Call, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(13.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(teacher.phone, fontSize = 10.sp, color = Color.Gray)
        }
      }
    }
  }
}

@Composable
fun AddTeacherDialog(
  onDismiss: () -> Unit,
  onConfirm: (staffId: String, name: String, email: String, phone: String, dept: String, subjects: String, classes: String, quals: String) -> Unit
) {
  var fullName by remember { mutableStateOf("") }
  var staffId by remember { mutableStateOf("STF-UG-${(1000..9999).random()}") }
  var email by remember { mutableStateOf("") }
  var phone by remember { mutableStateOf("+256 ") }
  var department by remember { mutableStateOf("Sciences") }
  var subjects by remember { mutableStateOf("Mathematics, Physics") }
  var classes by remember { mutableStateOf("S.1, S.2") }
  var qualifications by remember { mutableStateOf("B.Ed (Hons) Makerere University") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text("Register New Faculty Member", fontWeight = FontWeight.Bold, fontSize = 16.sp)
    },
    text = {
      Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        OutlinedTextField(
          value = fullName,
          onValueChange = { fullName = it },
          label = { Text("Teacher Full Name *") },
          modifier = Modifier.fillMaxWidth().testTag("add_teacher_name")
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = staffId,
            onValueChange = { staffId = it },
            label = { Text("Staff ID *") },
            modifier = Modifier.weight(1f)
          )
          OutlinedTextField(
            value = department,
            onValueChange = { department = it },
            label = { Text("Department") },
            modifier = Modifier.weight(1f)
          )
        }
        OutlinedTextField(
          value = email,
          onValueChange = { email = it },
          label = { Text("Email Address") },
          modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
          value = phone,
          onValueChange = { phone = it },
          label = { Text("Phone Number") },
          modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
          value = subjects,
          onValueChange = { subjects = it },
          label = { Text("Assigned Subjects (e.g. Maths, Physics)") },
          modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
          value = classes,
          onValueChange = { classes = it },
          label = { Text("Assigned Classes (e.g. S.1, S.2, P.7)") },
          modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
          value = qualifications,
          onValueChange = { qualifications = it },
          label = { Text("Academic Qualifications") },
          modifier = Modifier.fillMaxWidth()
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (fullName.isNotBlank()) {
            onConfirm(staffId, fullName, email, phone, department, subjects, classes, qualifications)
          }
        },
        colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenPrimary),
        modifier = Modifier.testTag("confirm_add_teacher")
      ) {
        Text("Save Teacher")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel")
      }
    }
  )
}
