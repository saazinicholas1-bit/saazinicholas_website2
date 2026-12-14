package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.ui.theme.UgandaGold
import com.example.ui.theme.UgandaGreenDark
import com.example.ui.theme.UgandaGreenPrimary

/**
 * Standard learner avatar component supporting:
 * 1. Custom photo picked via Android Photo Picker (content:// URI).
 * 2. Bundled authentic Ugandan school uniform portraits (boy / girl presets).
 * 3. Graceful fallback to gender-based portraits and student initials.
 * 4. Interactive camera badge for quick photo updates.
 */
@Composable
fun LearnerProfileAvatar(
    photoUri: String?,
    fullName: String,
    gender: String = "Male",
    size: Dp = 48.dp,
    shape: Shape = CircleShape,
    borderWidth: Dp = 1.5.dp,
    borderColor: Color = UgandaGreenPrimary,
    isEditable: Boolean = false,
    onPhotoSelected: ((String?) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showPhotoPickerChoiceDialog by remember { mutableStateOf(false) }

    // Android zero-permission Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            onPhotoSelected?.invoke(uri.toString())
        }
    }

    val isFemale = gender.equals("Female", ignoreCase = true)
    val defaultPresetResId = if (isFemale) R.drawable.img_learner_avatar_girl else R.drawable.img_learner_avatar_boy

    Box(
        modifier = modifier
            .size(size)
            .then(
                if (isEditable && onPhotoSelected != null) {
                    Modifier.clickable { showPhotoPickerChoiceDialog = true }
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .border(borderWidth, borderColor, shape)
                .background(UgandaGreenPrimary.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center
        ) {
            when {
                // Preset male avatar
                photoUri == "drawable/img_learner_avatar_boy" || photoUri == "preset_boy" -> {
                    Image(
                        painter = painterResource(id = R.drawable.img_learner_avatar_boy),
                        contentDescription = "Profile photo of $fullName",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                // Preset female avatar
                photoUri == "drawable/img_learner_avatar_girl" || photoUri == "preset_girl" -> {
                    Image(
                        painter = painterResource(id = R.drawable.img_learner_avatar_girl),
                        contentDescription = "Profile photo of $fullName",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                // Custom device image URI (from Photo Picker / File storage)
                !photoUri.isNullOrBlank() -> {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(photoUri)
                            .crossfade(true)
                            .build(),
                        placeholder = painterResource(id = defaultPresetResId),
                        error = painterResource(id = defaultPresetResId),
                        contentDescription = "Profile photo of $fullName",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                // Default fallback portrait based on learner gender
                else -> {
                    Image(
                        painter = painterResource(id = defaultPresetResId),
                        contentDescription = "Profile photo of $fullName",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }

        // Camera overlay badge when editable
        if (isEditable && onPhotoSelected != null) {
            val badgeSize = (size.value * 0.32f).coerceIn(20f, 34f).dp
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 2.dp, y = 2.dp)
                    .size(badgeSize)
                    .clip(CircleShape)
                    .background(UgandaGold)
                    .border(1.5.dp, Color.White, CircleShape)
                    .clickable { showPhotoPickerChoiceDialog = true }
                    .testTag("avatar_camera_badge"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "Change photo",
                    tint = Color.Black,
                    modifier = Modifier.size(badgeSize * 0.58f)
                )
            }
        }
    }

    // Photo Selection Options Dialog
    if (showPhotoPickerChoiceDialog) {
        AlertDialog(
            onDismissRequest = { showPhotoPickerChoiceDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, tint = UgandaGreenPrimary, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Learner Profile Photo", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Choose a photo source for $fullName:",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    // 1. Pick from Gallery
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                showPhotoPickerChoiceDialog = false
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(UgandaGreenPrimary.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = UgandaGreenPrimary, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Upload From Gallery / Files", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("Select passport photo from device", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // 2. Preset Boy Uniform Avatar
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                onPhotoSelected?.invoke("drawable/img_learner_avatar_boy")
                                showPhotoPickerChoiceDialog = false
                            },
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_learner_avatar_boy),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Ugandan Boy School Uniform", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("Standard student ID passport portrait", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // 3. Preset Girl Uniform Avatar
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                onPhotoSelected?.invoke("drawable/img_learner_avatar_girl")
                                showPhotoPickerChoiceDialog = false
                            },
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_learner_avatar_girl),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Ugandan Girl School Uniform", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("Standard student ID passport portrait", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }

                    // 4. Remove / Reset Option
                    if (!photoUri.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(
                            onClick = {
                                onPhotoSelected?.invoke(null)
                                showPhotoPickerChoiceDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Reset to Default Avatar", color = Color.Red, fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPhotoPickerChoiceDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
