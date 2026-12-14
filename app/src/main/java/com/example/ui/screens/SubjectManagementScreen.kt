package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.SubjectEntity
import com.example.data.model.BulkImportResult
import com.example.data.model.BulkSubjectImportEngine
import com.example.data.model.InvalidSubjectRow
import com.example.data.model.SchoolProfile
import com.example.data.model.StandardSchools
import com.example.data.model.SubjectPaperConfig
import com.example.data.model.ValidatedSubjectRow
import com.example.ui.theme.UgandaGold
import com.example.ui.theme.UgandaGreenDark
import com.example.ui.theme.UgandaGreenPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectManagementScreen(
    activeSchool: SchoolProfile,
    allSchools: List<SchoolProfile>,
    schoolSubjects: List<SubjectEntity>,
    onSelectSchool: (SchoolProfile) -> Unit,
    onSaveSubject: (SubjectEntity) -> Unit,
    onDeleteSubject: (SubjectEntity) -> Unit,
    onBulkImportCommit: (List<ValidatedSubjectRow>, () -> Unit) -> Unit,
    onUpdateAssessmentWeights: (Double, Double, Double) -> Unit,
    onNavigateBack: () -> Unit
) {
    BackHandler { onNavigateBack() }
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Subjects & Papers, 1: Bulk Import, 2: Assessment Rules

    // School switcher state
    var schoolDropdownExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Subject & Paper Management", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(
                            text = "${activeSchool.name} (${activeSchool.code} • Center ${activeSchool.centerNumber})",
                            fontSize = 11.sp,
                            color = UgandaGold
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("subject_mgr_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    // School Selector in Top Bar
                    Box(modifier = Modifier.padding(end = 8.dp)) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.2f))
                                .clickable { schoolDropdownExpanded = true }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.School, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(activeSchool.code, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        if (schoolDropdownExpanded) {
                            AlertDialog(
                                onDismissRequest = { schoolDropdownExpanded = false },
                                title = { Text("Select School (Multi-School Tenant)", fontWeight = FontWeight.Bold, fontSize = 15.sp) },
                                text = {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            "Subject configurations, papers, and assessment weights are isolated per school.",
                                            fontSize = 12.sp,
                                            color = Color.Gray
                                        )
                                        allSchools.forEach { school ->
                                            Card(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        onSelectSchool(school)
                                                        schoolDropdownExpanded = false
                                                        Toast.makeText(context, "Switched to ${school.name}", Toast.LENGTH_SHORT).show()
                                                    },
                                                shape = RoundedCornerShape(8.dp),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = if (school.id == activeSchool.id) UgandaGreenPrimary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface
                                                ),
                                                border = if (school.id == activeSchool.id) androidx.compose.foundation.BorderStroke(1.5.dp, UgandaGreenPrimary) else null
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp)) {
                                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                        Text(school.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                        Text(school.code, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp, color = UgandaGreenDark)
                                                    }
                                                    Text("${school.district} • Center ${school.centerNumber}", fontSize = 11.sp, color = Color.Gray)
                                                }
                                            }
                                        }
                                    }
                                },
                                confirmButton = {
                                    TextButton(onClick = { schoolDropdownExpanded = false }) {
                                        Text("Close")
                                    }
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = UgandaGreenDark)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Multi-School Status Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFE6F4EA))
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.School, contentDescription = null, tint = UgandaGreenDark, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "School Tenant: ${activeSchool.name} | Data Isolation: Active | Center: ${activeSchool.centerNumber}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = UgandaGreenDark
                    )
                }
            }

            // Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = UgandaGreenPrimary
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Subjects (${schoolSubjects.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Bulk Import (Excel)", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Assessment Rules", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }

            when (selectedTab) {
                0 -> ConfiguredSubjectsTab(
                    activeSchool = activeSchool,
                    subjects = schoolSubjects,
                    onSaveSubject = onSaveSubject,
                    onDeleteSubject = onDeleteSubject,
                    onSwitchToImport = { selectedTab = 1 }
                )
                1 -> BulkSubjectImportTab(
                    activeSchool = activeSchool,
                    existingSubjects = schoolSubjects,
                    onCommitImport = onBulkImportCommit
                )
                2 -> SchoolAssessmentRulesTab(
                    activeSchool = activeSchool,
                    onUpdateWeights = onUpdateAssessmentWeights
                )
            }
        }
    }
}

/**
 * Tab 0: Configured Subjects & Papers for this school.
 */
@Composable
fun ConfiguredSubjectsTab(
    activeSchool: SchoolProfile,
    subjects: List<SubjectEntity>,
    onSaveSubject: (SubjectEntity) -> Unit,
    onDeleteSubject: (SubjectEntity) -> Unit,
    onSwitchToImport: () -> Unit
) {
    val context = LocalContext.current
    var selectedLevelFilter by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    val filteredSubjects = subjects.filter { sub ->
        val matchesLevel = selectedLevelFilter == "All" || sub.educationLevel.equals(selectedLevelFilter, ignoreCase = true)
        val matchesQuery = searchQuery.isBlank() ||
                sub.name.contains(searchQuery, ignoreCase = true) ||
                sub.code.contains(searchQuery, ignoreCase = true) ||
                sub.department.contains(searchQuery, ignoreCase = true)
        matchesLevel && matchesQuery
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            // Header Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Configured Subjects & Papers", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("Strictly isolated to ${activeSchool.name}", fontSize = 11.sp, color = Color.Gray)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onSwitchToImport,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Bulk Import", fontSize = 11.sp)
                    }
                    Button(
                        onClick = { showAddDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenPrimary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Subject", fontSize = 11.sp)
                    }
                }
            }
        }

        item {
            // Search & Filter
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search subjects by code, name, department...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("All", "LOWER_SECONDARY", "PRIMARY", "UPPER_SECONDARY").forEach { level ->
                    val isSelected = selectedLevelFilter == level
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) UgandaGreenPrimary else Color.LightGray.copy(alpha = 0.25f))
                            .clickable { selectedLevelFilter = level }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (level == "LOWER_SECONDARY") "Lower Secondary" else if (level == "UPPER_SECONDARY") "Upper Sec" else level,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else Color.Black
                        )
                    }
                }
            }
        }

        if (filteredSubjects.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.MenuBook, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(36.dp))
                        Text("No subjects found for ${activeSchool.name}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Import a batch from Excel/CSV or add subjects manually for this school.", fontSize = 11.sp, color = Color.Gray, textAlign = TextAlign.Center)
                        Button(onClick = onSwitchToImport, colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenPrimary)) {
                            Text("Open Bulk Subject Importer")
                        }
                    }
                }
            }
        } else {
            items(filteredSubjects, key = { it.id }) { subject ->
                SubjectCardItem(
                    subject = subject,
                    onDelete = {
                        onDeleteSubject(subject)
                        Toast.makeText(context, "Deleted ${subject.code} from ${activeSchool.name}", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }

    if (showAddDialog) {
        AddSingleSubjectDialog(
            activeSchoolId = activeSchool.id,
            onDismiss = { showAddDialog = false },
            onConfirm = { newSubject ->
                onSaveSubject(newSubject)
                showAddDialog = false
                Toast.makeText(context, "Added ${newSubject.name} (${newSubject.code})", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
fun SubjectCardItem(
    subject: SubjectEntity,
    onDelete: () -> Unit
) {
    val papers = SubjectPaperConfig.parseListFromString(subject.paperConfigurationsJson)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(UgandaGreenPrimary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(subject.code.take(3), fontWeight = FontWeight.ExtraBold, fontSize = 11.sp, color = UgandaGreenPrimary)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(subject.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(
                            text = "${subject.code} • ${subject.educationLevel} • ${subject.department}",
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (subject.isCompulsory) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFFEF3C7))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("CORE", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF78350F))
                        }
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Subject", tint = Color.LightGray, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Papers Breakdown Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFFF9FAFB))
                    .padding(8.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Configured Papers (${if (papers.isNotEmpty()) papers.size else 1}):",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.DarkGray
                        )
                        Text(
                            text = "Pass Mark: ${subject.passMark.toInt()}% | ${subject.periodsPerWeek} Periods/Wk",
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    if (papers.isNotEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            papers.forEach { p ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color.White)
                                        .border(1.dp, Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "P${p.paperNumber}: ${p.name} (wt: ${p.weightPercent.toInt()}%)",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.DarkGray
                                    )
                                }
                            }
                        }
                    } else {
                        Text(subject.papersDescription, fontSize = 10.sp, color = Color.Gray)
                    }

                    if (subject.educationLevel == "LOWER_SECONDARY") {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Assessment Weights: ${subject.formativeAoIWeight.toInt()}% Formative AoI + ${subject.summativeExamWeight.toInt()}% Summative Exam",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = UgandaGreenDark
                        )
                    }
                }
            }
        }
    }
}

/**
 * Tab 1: Bulk Subject & Paper Import using Excel / CSV template.
 */
@Composable
fun BulkSubjectImportTab(
    activeSchool: SchoolProfile,
    existingSubjects: List<SubjectEntity>,
    onCommitImport: (List<ValidatedSubjectRow>, () -> Unit) -> Unit
) {
    val context = LocalContext.current
    var csvText by remember { mutableStateOf(BulkSubjectImportEngine.generateTemplateCsv(activeSchool.id)) }
    var importResult by remember { mutableStateOf<BulkImportResult?>(null) }
    var isProcessing by remember { mutableStateOf(false) }
    var showConfirmDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Step 1: Download Excel / CSV Template
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("1. Download Excel / CSV Subject Template", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = UgandaGreenDark)
                            Text("Pre-configured with ${activeSchool.name} columns and sample papers.", fontSize = 10.sp, color = Color.Gray)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = {
                                    val template = BulkSubjectImportEngine.generateTemplateCsv(activeSchool.id)
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("Subject Template", template))
                                    Toast.makeText(context, "Template CSV copied to clipboard!", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Copy Template", fontSize = 10.sp)
                            }

                            Button(
                                onClick = {
                                    val template = BulkSubjectImportEngine.generateTemplateCsv(activeSchool.id)
                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, template)
                                        putExtra(Intent.EXTRA_TITLE, "subjects_import_template_${activeSchool.code.lowercase()}.csv")
                                        type = "text/csv"
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Share / Download Template"))
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenPrimary),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Download Template", fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }

        // Step 2: Upload or Paste Completed Template
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("2. Enter or Paste Completed Template Data", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Paste comma-separated spreadsheet rows or load quick sample presets below:", fontSize = 10.sp, color = Color.Gray)

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = {
                                csvText = BulkSubjectImportEngine.generateTemplateCsv(activeSchool.id)
                                importResult = null
                                Toast.makeText(context, "Loaded Standard 12-Subject Preset", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("Standard Preset", fontSize = 10.sp)
                        }

                        OutlinedButton(
                            onClick = {
                                csvText = BulkSubjectImportEngine.generateTestSampleWithErrors(activeSchool.id)
                                importResult = null
                                Toast.makeText(context, "Loaded Test Sample with Errors & Duplicates", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("Test With Errors", fontSize = 10.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = csvText,
                        onValueChange = {
                            csvText = it
                            importResult = null
                        },
                        label = { Text("CSV Spreadsheet Data (${csvText.lines().filter { it.isNotBlank() }.size} lines)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        textStyle = androidx.compose.ui.text.TextStyle(fontFamily = FontFamily.Monospace, fontSize = 10.sp),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Validate Button
                    Button(
                        onClick = {
                            isProcessing = true
                            importResult = BulkSubjectImportEngine.validateImportData(
                                rawCsvContent = csvText,
                                targetSchoolId = activeSchool.id,
                                existingSchoolSubjects = existingSubjects
                            )
                            isProcessing = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E40AF)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Validate Template File", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }

        // Step 3: Validation Results & Error Reporting
        importResult?.let { res ->
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (res.hasErrors) Color(0xFFFEF2F2) else Color(0xFFF0FDF4)
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (res.hasErrors) Icons.Default.Warning else Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = if (res.hasErrors) Color(0xFFDC2626) else UgandaGreenPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (res.hasErrors) "Validation Identified Issues (${res.invalidCount} rows)" else "Validation Passed Completely!",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (res.hasErrors) Color(0xFF991B1B) else UgandaGreenDark
                                    )
                                    Text(
                                        text = "${res.validCount} valid subjects ready to import • ${res.invalidCount} rejected",
                                        fontSize = 11.sp,
                                        color = Color.DarkGray
                                    )
                                }
                            }

                            // Download Error Report Button if errors exist
                            if (res.hasErrors) {
                                Button(
                                    onClick = {
                                        val errorCsv = BulkSubjectImportEngine.generateErrorReportCsv(res.invalidRows, activeSchool.id)
                                        val sendIntent = Intent().apply {
                                            action = Intent.ACTION_SEND
                                            putExtra(Intent.EXTRA_TEXT, errorCsv)
                                            putExtra(Intent.EXTRA_TITLE, "subject_import_errors_${activeSchool.code.lowercase()}.csv")
                                            type = "text/csv"
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, "Download / Share Error Report"))
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Download Error Report", fontSize = 10.sp)
                                }
                            }
                        }

                        // Duplicates Banner
                        if (res.duplicateCount > 0) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFFEF3C7))
                                    .padding(6.dp)
                            ) {
                                Text(
                                    text = "⚠️ Duplicate subjects identified: ${res.duplicateCodesInFile.joinToString(", ")} (in file) and ${res.existingDuplicatesInSchool.joinToString(", ")} (already in ${activeSchool.name}). Duplicates will NOT overwrite existing records.",
                                    fontSize = 10.sp,
                                    color = Color(0xFF78350F),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // List of Invalid Rows (with errors)
            if (res.invalidRows.isNotEmpty()) {
                item {
                    Text("Rejected Rows & Detailed Error Descriptions:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF991B1B))
                }

                items(res.invalidRows) { invalidRow ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFCA5A5))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Row ${invalidRow.rowNumber}: ${invalidRow.subjectCode} — ${invalidRow.subjectName}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFFFEE2E2))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("REJECTED", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB91C1C))
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            invalidRow.errors.forEach { err ->
                                Row(modifier = Modifier.padding(vertical = 1.dp)) {
                                    Text("• ", color = Color(0xFFB91C1C), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text(err, color = Color(0xFF991B1B), fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }

            // List of Valid Rows
            if (res.validRows.isNotEmpty()) {
                item {
                    Text("Validated Subjects Approved for Import (${res.validRows.size}):", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = UgandaGreenDark)
                }

                items(res.validRows) { validRow ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBBF7D0))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("${validRow.subjectCode}: ${validRow.subjectName}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(validRow.educationLevel, fontSize = 10.sp, color = Color.Gray)
                                }
                                Text(
                                    text = "Papers: ${validRow.papers.joinToString(", ") { "${it.name} (${it.weightPercent.toInt()}%)" }}",
                                    fontSize = 10.sp,
                                    color = Color.DarkGray
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFFDCFCE7))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("VALID", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                            }
                        }
                    }
                }

                // Step 4: Confirm Import Action
                item {
                    Button(
                        onClick = { showConfirmDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenPrimary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Confirm & Import ${res.validRows.size} Valid Subjects to ${activeSchool.name}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }

    if (showConfirmDialog && importResult != null) {
        val valid = importResult!!.validRows
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Confirm Bulk Subject Import", fontWeight = FontWeight.Bold, fontSize = 15.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "You are about to import ${valid.size} validated subjects and their paper weightings into ${activeSchool.name} (${activeSchool.id}).",
                        fontSize = 12.sp
                    )
                    Text(
                        text = "• Tenant Security: These records will belong strictly to ${activeSchool.name} and will not affect any other school.",
                        fontSize = 11.sp,
                        color = UgandaGreenDark,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "• Duplicates skipped: ${importResult!!.duplicateCount} duplicate codes identified were omitted.",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCommitImport(valid) {
                            showConfirmDialog = false
                            importResult = null
                            Toast.makeText(context, "Successfully imported ${valid.size} subjects to ${activeSchool.name}!", Toast.LENGTH_LONG).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenPrimary)
                ) {
                    Text("Confirm Import")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

/**
 * Tab 2: School Assessment Rules & Paper Weightings configuration.
 */
@Composable
fun SchoolAssessmentRulesTab(
    activeSchool: SchoolProfile,
    onUpdateWeights: (Double, Double, Double) -> Unit
) {
    val context = LocalContext.current
    var aoiWeight by remember { mutableStateOf(activeSchool.lowerSecondaryAoIWeight.toString()) }
    var examWeight by remember { mutableStateOf(activeSchool.lowerSecondaryExamWeight.toString()) }
    var projectWeight by remember { mutableStateOf(activeSchool.lowerSecondaryProjectWeight.toString()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Tune, contentDescription = null, tint = Color(0xFF1E40AF), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("School Assessment Weighting Policy", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1E40AF))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Configure assessment component weights for ${activeSchool.name}. Each school independently sets its assessment rules and paper calculations.",
                        fontSize = 11.sp,
                        color = Color.DarkGray
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Lower Secondary Assessment Weightings (Must total 100%):", fontWeight = FontWeight.Bold, fontSize = 13.sp)

                    OutlinedTextField(
                        value = aoiWeight,
                        onValueChange = { aoiWeight = it },
                        label = { Text("Activity of Integration (AoI) Weight % [Default 20%]") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )

                    OutlinedTextField(
                        value = examWeight,
                        onValueChange = { examWeight = it },
                        label = { Text("Summative Examination Weight % [Default 80%]") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )

                    OutlinedTextField(
                        value = projectWeight,
                        onValueChange = { projectWeight = it },
                        label = { Text("Continuous Project Weight % [Default 0%]") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )

                    val aoiVal = aoiWeight.toDoubleOrNull() ?: 0.0
                    val examVal = examWeight.toDoubleOrNull() ?: 0.0
                    val projVal = projectWeight.toDoubleOrNull() ?: 0.0
                    val total = aoiVal + examVal + projVal

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total Combined Weight: ${total.toInt()}%",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (total == 100.0) UgandaGreenDark else Color.Red
                        )

                        Button(
                            onClick = {
                                if (total != 100.0) {
                                    Toast.makeText(context, "Weights must sum to 100% (currently ${total.toInt()}%)", Toast.LENGTH_SHORT).show()
                                } else {
                                    onUpdateWeights(aoiVal, examVal, projVal)
                                    Toast.makeText(context, "Assessment rules updated for ${activeSchool.name}!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            enabled = total == 100.0,
                            colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenPrimary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Save Weights")
                        }
                    }
                }
            }
        }

        // Anti-Double-Counting Safeguards card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("🛡️ Anti-Double-Counting Safeguards", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF78350F))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "1. Paper Weightings: Individual paper scores combine strictly into the summative examination component (e.g. Paper 1 60% + Paper 2 40% = 100% Exam).\n" +
                                "2. Component Weightings: The exam component is then combined with Formative AoI (20%) and optional Projects according to the school's configured percentage.\n" +
                                "3. Raw marks are never added directly to totals, preventing score inflation or duplicate assessment counting.",
                        fontSize = 11.sp,
                        color = Color(0xFF78350F)
                    )
                }
            }
        }
    }
}

@Composable
fun AddSingleSubjectDialog(
    activeSchoolId: String,
    onDismiss: () -> Unit,
    onConfirm: (SubjectEntity) -> Unit
) {
    var code by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var educationLevel by remember { mutableStateOf("LOWER_SECONDARY") }
    var department by remember { mutableStateOf("Sciences") }
    var isCompulsory by remember { mutableStateOf(true) }
    var passMark by remember { mutableStateOf("50.0") }
    var papersConfig by remember { mutableStateOf("P1:Theory:100:60|P2:Practical:100:40") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Configure New Subject ($activeSchoolId)", fontWeight = FontWeight.Bold, fontSize = 15.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it.uppercase() },
                    label = { Text("Subject Code (e.g. BIO-S)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Subject Name (e.g. Biology)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = department,
                    onValueChange = { department = it },
                    label = { Text("Department") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = papersConfig,
                    onValueChange = { papersConfig = it },
                    label = { Text("Papers (P1:Name:Max:Weight|...)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = passMark,
                    onValueChange = { passMark = it },
                    label = { Text("Pass Mark %") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (code.isNotBlank() && name.isNotBlank()) {
                        val parsedPapers = SubjectPaperConfig.parseListFromString(papersConfig)
                        val subject = SubjectEntity(
                            schoolId = activeSchoolId,
                            code = code,
                            name = name,
                            educationLevel = educationLevel,
                            department = department,
                            isCompulsory = isCompulsory,
                            passMark = passMark.toDoubleOrNull() ?: 50.0,
                            papersDescription = if (parsedPapers.isNotEmpty()) parsedPapers.joinToString(", ") { "${it.name} (${it.weightPercent.toInt()}%)" } else "Paper 1 (100%)",
                            paperCount = parsedPapers.size.coerceAtLeast(1),
                            paperConfigurationsJson = papersConfig
                        )
                        onConfirm(subject)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenPrimary)
            ) {
                Text("Save Subject")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
