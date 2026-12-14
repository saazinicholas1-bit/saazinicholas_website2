package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Student
import com.example.ui.theme.UgandaGold
import com.example.ui.theme.UgandaGreenDark
import com.example.ui.theme.UgandaGreenPrimary

/**
 * Detailed modal dialog displaying a comprehensive profile for a learner,
 * including their photo, UNEB LIN credentials, class placement, guardian details,
 * and quick access to photo replacement or report card generation.
 */
@Composable
fun LearnerProfileModal(
    student: Student,
    onDismiss: () -> Unit,
    onPhotoUpdated: (String?) -> Unit,
    onViewReportCard: (Long) -> Unit,
    onViewProfileSummary: ((Long) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier
            .fillMaxWidth()
            .testTag("learner_profile_modal"),
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Action Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(UgandaGreenPrimary.copy(alpha = 0.12f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "UNEB LIN VERIFIED",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = UgandaGreenDark
                            )
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Prominent Learner Photo with Camera Update badge
                LearnerProfileAvatar(
                    photoUri = student.photoUri,
                    fullName = student.fullName,
                    gender = student.gender,
                    size = 96.dp,
                    shape = RoundedCornerShape(18.dp),
                    borderWidth = 2.5.dp,
                    borderColor = UgandaGreenPrimary,
                    isEditable = true,
                    onPhotoSelected = { newUri ->
                        onPhotoUpdated(newUri)
                        Toast.makeText(context, "Learner profile photo updated!", Toast.LENGTH_SHORT).show()
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Full Name & Gender Pill
                Text(
                    text = student.fullName,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(UgandaGreenDark)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${student.classLevel} (${student.stream})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (student.gender.equals("Female", ignoreCase = true)) Color(0xFF9333EA).copy(alpha = 0.12f) else Color(0xFF2563EB).copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = student.gender,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (student.gender.equals("Female", ignoreCase = true)) Color(0xFF9333EA) else Color(0xFF2563EB)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF137333).copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF137333), modifier = Modifier.size(10.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Active", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF137333))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // LIN Banner
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("MoES Learner Identification No. (LIN)", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                            Text(student.lin, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = UgandaGreenDark)
                        }
                        IconButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("Learner LIN", student.lin))
                                Toast.makeText(context, "LIN copied to clipboard!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy LIN", tint = UgandaGreenPrimary, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Biographical Details
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("STUDENT IDENTITY & ACADEMIC PLACEMENT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = UgandaGreenDark)

                        ProfileInfoRow("Educational Level", when (student.schoolLevel) {
                            "UPPER_SECONDARY" -> "Upper Secondary (A'Level UACE)"
                            "SECONDARY" -> "Lower Secondary (NCDC CBC)"
                            else -> "Primary Education (PLE Standard)"
                        })

                        if (student.schoolLevel == "UPPER_SECONDARY" && student.combinationCode.isNotBlank()) {
                            ProfileInfoRow("Combination", student.combinationCode)
                            ProfileInfoRow("Principal Subjects", student.principalSubjects)
                            ProfileInfoRow("Subsidiary Electives", student.subsidiarySubjects)
                        }

                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.4f), thickness = 0.5.dp)

                        Text("GUARDIAN & EMERGENCY CONTACT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = UgandaGreenDark)
                        ProfileInfoRow("Parent / Guardian", student.guardianName)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Emergency Contact", fontSize = 10.sp, color = Color.Gray)
                                Text(student.guardianContact, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            }
                            if (student.guardianContact.isNotBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_DIAL).apply {
                                            data = Uri.parse("tel:${student.guardianContact.replace(" ", "")}")
                                        }
                                        context.startActivity(intent)
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(12.dp), tint = UgandaGreenPrimary)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Call", fontSize = 10.sp, color = UgandaGreenPrimary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Navigation & Action Buttons
                if (onViewProfileSummary != null) {
                    Button(
                        onClick = {
                            onDismiss()
                            onViewProfileSummary(student.id)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("modal_view_profile_summary_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenDark),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Analytics, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Cumulative Progress & Subject Grades", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Button(
                    onClick = {
                        onDismiss()
                        onViewReportCard(student.id)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("modal_view_report_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenPrimary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Inspect Academic Report Card", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {}
    )
}

@Composable
private fun ProfileInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 11.sp, color = Color.Gray)
        Text(value, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1E293B), textAlign = TextAlign.End)
    }
}
