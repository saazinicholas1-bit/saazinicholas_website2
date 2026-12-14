package com.example.ui.screens

import android.app.Application
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.local.AppDatabase
import com.example.data.remote.CloudStudentProfile
import com.example.data.remote.GoogleAuthManager
import com.example.data.remote.GoogleSignInOutcome
import com.example.data.remote.RoomFirestoreSyncService
import com.example.data.remote.authStateFlow
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicTeal
import com.example.ui.theme.BorderLight
import com.example.ui.theme.UgandaCrimson
import com.example.ui.theme.UgandaGold
import com.example.ui.theme.UgandaGoldDark
import com.example.ui.theme.UgandaGreenDark
import com.example.ui.theme.UgandaGreenPrimary
import com.example.ui.viewmodel.CloudSnapshotSummary
import com.example.ui.viewmodel.CloudStreamState
import com.example.ui.viewmodel.CloudSyncViewModel
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun CloudSyncScreen(
  localStudentsCount: Int,
  localSubjectsCount: Int,
  localAoICount: Int,
  localExamCount: Int,
  autoCloudSyncEnabled: Boolean,
  onToggleAutoSync: (Boolean) -> Unit,
  onSyncCompletedMessage: (String) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  BackHandler { onBack() }

  val auth = remember { FirebaseAuth.getInstance() }
  val currentFirebaseUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

  val user = currentFirebaseUser
  if (user == null) {
    CloudUnauthenticatedGate(
      localStudentsCount = localStudentsCount,
      localSubjectsCount = localSubjectsCount,
      localAoICount = localAoICount,
      localExamCount = localExamCount,
      onSignedIn = { signedInUser ->
        onSyncCompletedMessage("Connected Google account: ${signedInUser.email ?: signedInUser.displayName ?: "Authenticated"}")
      },
      onBack = onBack,
      modifier = modifier
    )
  } else {
    key(user.uid) {
      val syncViewModel: CloudSyncViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
          initializer {
            val app = checkNotNull(this[APPLICATION_KEY]) as Application
            val databaseId = app.getString(R.string.firestore_database_id)
            val firestore = FirebaseFirestore.getInstance(databaseId)
            val roomDb = AppDatabase.getDatabase(app, kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO))
            val syncService = RoomFirestoreSyncService(
              db = firestore,
              studentDao = roomDb.studentDao(),
              assessmentDao = roomDb.assessmentDao(),
              curriculumConfigDao = roomDb.curriculumConfigDao(),
              auth = auth
            )
            CloudSyncViewModel(
              syncService = syncService,
              currentUserId = user.uid,
              userDisplayName = user.displayName ?: "EduTrack Educator",
              userEmail = user.email
            )
          }
        }
      )

      CloudSyncAuthenticatedContent(
        user = user,
        syncViewModel = syncViewModel,
        localStudentsCount = localStudentsCount,
        localSubjectsCount = localSubjectsCount,
        localAoICount = localAoICount,
        localExamCount = localExamCount,
        autoCloudSyncEnabled = autoCloudSyncEnabled,
        onToggleAutoSync = onToggleAutoSync,
        onSyncCompletedMessage = onSyncCompletedMessage,
        onBack = onBack,
        modifier = modifier
      )
    }
  }
}

@Composable
private fun CloudUnauthenticatedGate(
  localStudentsCount: Int,
  localSubjectsCount: Int,
  localAoICount: Int,
  localExamCount: Int,
  onSignedIn: (FirebaseUser) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  var isSigningIn by remember { mutableStateOf(false) }
  var authFeedback by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(Unit) {
    val silentUser = GoogleAuthManager.attemptSilentGoogleSignIn(context)
    if (silentUser != null) {
      onSignedIn(silentUser)
    }
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    item {
      Spacer(modifier = Modifier.height(8.dp))
      CloudSyncHeader(
        title = "Cloud Sync (Firestore)",
        subtitle = "Secure multi-device backup for learners & grades",
        isConnected = false,
        onBack = onBack
      )
    }

    item {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("cloud_unauth_gate_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = CardDefaults.outlinedCardBorder().copy(
          brush = androidx.compose.ui.graphics.SolidColor(UgandaGold.copy(alpha = 0.45f))
        )
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Box(
            modifier = Modifier
              .size(64.dp)
              .clip(CircleShape)
              .background(UgandaGreenPrimary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.CloudSync,
              contentDescription = "Cloud Sync",
              tint = UgandaGreenPrimary,
              modifier = Modifier.size(34.dp)
            )
          }

          Spacer(modifier = Modifier.height(14.dp))

          Text(
            text = "Connect Google Account to Sync",
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold,
            color = UgandaGreenDark
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Authenticate with Google to synchronize your local Room database ($localStudentsCount learners, $localSubjectsCount subjects, ${localAoICount + localExamCount} grade records) with encrypted Cloud Firestore storage.",
            fontSize = 12.sp,
            lineHeight = 17.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )

          if (authFeedback != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(UgandaCrimson.copy(alpha = 0.10f))
                .padding(10.dp)
            ) {
              Text(
                text = authFeedback ?: "",
                fontSize = 12.sp,
                color = UgandaCrimson,
                fontWeight = FontWeight.Medium
              )
            }
          }

          Spacer(modifier = Modifier.height(18.dp))

          Button(
            onClick = {
              if (isSigningIn) return@Button
              isSigningIn = true
              authFeedback = null
              coroutineScope.launch {
                when (val outcome = GoogleAuthManager.signInInteractiveWithGoogle(context)) {
                  is GoogleSignInOutcome.Success -> {
                    isSigningIn = false
                    onSignedIn(outcome.user)
                  }
                  is GoogleSignInOutcome.Cancelled -> {
                    isSigningIn = false
                    authFeedback = "Sign-in was cancelled. Select a Google account to enable Cloud Firestore sync."
                  }
                  is GoogleSignInOutcome.Error -> {
                    isSigningIn = false
                    authFeedback = outcome.message
                  }
                }
              }
            },
            enabled = !isSigningIn,
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("button_google_sign_in"),
            colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenPrimary),
            shape = RoundedCornerShape(12.dp)
          ) {
            if (isSigningIn) {
              CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(10.dp))
              Text("Signing in...", fontWeight = FontWeight.Bold)
            } else {
              Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("Sign in with Google", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }

    item {
      LocalRoomSnapshotCard(
        localStudentsCount = localStudentsCount,
        localSubjectsCount = localSubjectsCount,
        localAoICount = localAoICount,
        localExamCount = localExamCount
      )
    }
  }
}

@Composable
private fun CloudSyncAuthenticatedContent(
  user: FirebaseUser,
  syncViewModel: CloudSyncViewModel,
  localStudentsCount: Int,
  localSubjectsCount: Int,
  localAoICount: Int,
  localExamCount: Int,
  autoCloudSyncEnabled: Boolean,
  onToggleAutoSync: (Boolean) -> Unit,
  onSyncCompletedMessage: (String) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  val streamState by syncViewModel.cloudSnapshotState.collectAsStateWithLifecycle()
  val isSyncing by syncViewModel.isSyncing.collectAsStateWithLifecycle()
  val lastReport by syncViewModel.lastSyncReport.collectAsStateWithLifecycle()
  val syncError by syncViewModel.syncErrorMessage.collectAsStateWithLifecycle()

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    item {
      Spacer(modifier = Modifier.height(8.dp))
      CloudSyncHeader(
        title = "Cloud Sync (Firestore)",
        subtitle = "Connected: ${user.email ?: user.displayName ?: user.uid}",
        isConnected = true,
        onBack = onBack
      )
    }

    // Connected Account & Auto-Sync Toggle
    item {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("cloud_account_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder().copy(
          brush = androidx.compose.ui.graphics.SolidColor(UgandaGreenPrimary.copy(alpha = 0.25f))
        )
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(UgandaGreenPrimary.copy(alpha = 0.14f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.CloudDone,
                contentDescription = "Google Account Connected",
                tint = UgandaGreenPrimary,
                modifier = Modifier.size(22.dp)
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = user.displayName ?: "Authenticated Educator",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = user.email ?: "UID: ${user.uid.take(10)}...",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
            OutlinedButton(
              onClick = {
                syncViewModel.signOutGoogle {
                  onSyncCompletedMessage("Disconnected Google Cloud Sync account.")
                }
              },
              modifier = Modifier.testTag("button_cloud_sign_out"),
              shape = RoundedCornerShape(10.dp)
            ) {
              Icon(Icons.Default.Logout, contentDescription = "Sign Out", modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Sign Out", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
          HorizontalDivider(color = BorderLight)
          Spacer(modifier = Modifier.height(8.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Auto-Sync Local Edits to Cloud",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = "Automatically upload new learners, marks, and grading settings to Firestore",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
              checked = autoCloudSyncEnabled,
              onCheckedChange = onToggleAutoSync,
              modifier = Modifier.testTag("switch_auto_cloud_sync"),
              colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = UgandaGreenPrimary
              )
            )
          }
        }
      }
    }

    // Room vs Firestore Counts & Action Panel
    item {
      val cloudSummary: CloudSnapshotSummary? = (streamState as? CloudStreamState.Ready)?.data
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "Room ↔ Cloud Firestore Synchronization",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = UgandaGreenDark
          )
          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            SyncMetricColumn(
              label = "Students",
              localCount = localStudentsCount,
              cloudCount = cloudSummary?.students?.size,
              modifier = Modifier.weight(1f)
            )
            SyncMetricColumn(
              label = "Subjects",
              localCount = localSubjectsCount,
              cloudCount = cloudSummary?.subjects?.size,
              modifier = Modifier.weight(1f)
            )
            SyncMetricColumn(
              label = "AoI Grades",
              localCount = localAoICount,
              cloudCount = cloudSummary?.aoiRecords?.size,
              modifier = Modifier.weight(1f)
            )
            SyncMetricColumn(
              label = "Exam Marks",
              localCount = localExamCount,
              cloudCount = cloudSummary?.examRecords?.size,
              modifier = Modifier.weight(1f)
            )
          }

          val cloudProfile = cloudSummary?.syncProfile
          val displayTimestamp = cloudProfile?.updatedAt ?: cloudProfile?.createdAt
          if (cloudProfile != null || lastReport != null) {
            Spacer(modifier = Modifier.height(12.dp))
            val dateText = displayTimestamp?.toDate()?.let { date ->
              SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(date)
            } ?: SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format((Timestamp.now()).toDate())
            val summaryText = lastReport?.summaryLine ?: cloudProfile?.lastSyncSummary ?: "Cloud profile active"
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(UgandaGreenPrimary.copy(alpha = 0.08f))
                .padding(10.dp)
            ) {
              Column {
                Text(
                  text = summaryText,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = UgandaGreenDark
                )
                Text(
                  text = "Last Cloud Activity: $dateText",
                  fontSize = 10.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }

          if (syncError != null || streamState is CloudStreamState.Error) {
            val errMsg = syncError ?: (streamState as? CloudStreamState.Error)?.message ?: "Cloud error"
            Spacer(modifier = Modifier.height(10.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(UgandaCrimson.copy(alpha = 0.10f))
                .padding(10.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = UgandaCrimson, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = errMsg,
                fontSize = 11.sp,
                color = UgandaCrimson,
                fontWeight = FontWeight.Medium
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          Button(
            onClick = {
              syncViewModel.syncTwoWay { _, msg -> onSyncCompletedMessage(msg) }
            },
            enabled = !isSyncing,
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("button_sync_two_way"),
            colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenPrimary),
            shape = RoundedCornerShape(12.dp)
          ) {
            if (isSyncing) {
              CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("Synchronizing...", fontWeight = FontWeight.Bold)
            } else {
              Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("Sync Room ↔ Firestore Now", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            OutlinedButton(
              onClick = {
                syncViewModel.pushRoomToCloud { _, msg -> onSyncCompletedMessage(msg) }
              },
              enabled = !isSyncing,
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("button_sync_push"),
              shape = RoundedCornerShape(12.dp)
            ) {
              Icon(Icons.Default.CloudUpload, contentDescription = null, tint = AcademicNavy, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Push to Cloud", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AcademicNavy)
            }

            OutlinedButton(
              onClick = {
                syncViewModel.pullCloudToRoom { _, msg -> onSyncCompletedMessage(msg) }
              },
              enabled = !isSyncing,
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("button_sync_pull"),
              shape = RoundedCornerShape(12.dp)
            ) {
              Icon(Icons.Default.CloudDownload, contentDescription = null, tint = AcademicTeal, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Restore Local", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AcademicTeal)
            }
          }
        }
      }
    }

    // Cloud Student Directory Preview
    when (val state = streamState) {
      is CloudStreamState.Loading -> {
        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically
            ) {
              CircularProgressIndicator(modifier = Modifier.size(20.dp), color = UgandaGreenPrimary, strokeWidth = 2.dp)
              Spacer(modifier = Modifier.width(12.dp))
              Text("Loading cloud student directory...", fontSize = 12.sp)
            }
          }
        }
      }
      is CloudStreamState.Error -> Unit
      is CloudStreamState.Ready -> {
        item {
          Text(
            text = "Cloud Student Profiles (${state.data.students.size})",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = UgandaGreenDark
          )
        }
        if (state.data.students.isEmpty()) {
          item {
            Card(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Text(
                  text = "No cloud student profiles yet",
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "Tap 'Sync Room ↔ Firestore Now' above to back up all $localStudentsCount learners and their grades to Firestore.",
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        } else {
          items(state.data.students.take(15), key = { it.docId.ifBlank { it.lin } }) { cloudStudent ->
            CloudStudentRowCard(student = cloudStudent)
          }
        }
      }
    }

    item {
      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}

@Composable
private fun CloudSyncHeader(
  title: String,
  subtitle: String,
  isConnected: Boolean,
  onBack: () -> Unit
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically
  ) {
    IconButton(
      onClick = onBack,
      modifier = Modifier.testTag("button_cloud_sync_back")
    ) {
      Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(title, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = UgandaGreenDark)
      Text(
        text = subtitle,
        fontSize = 11.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
    Box(
      modifier = Modifier
        .clip(RoundedCornerShape(8.dp))
        .background(
          if (isConnected) UgandaGreenPrimary.copy(alpha = 0.14f) else UgandaGold.copy(alpha = 0.22f)
        )
        .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = if (isConnected) Icons.Default.CloudDone else Icons.Default.CloudOff,
          contentDescription = null,
          tint = if (isConnected) UgandaGreenPrimary else UgandaGoldDark,
          modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = if (isConnected) "ONLINE" else "OFFLINE",
          fontSize = 10.sp,
          fontWeight = FontWeight.Bold,
          color = if (isConnected) UgandaGreenPrimary else UgandaGoldDark
        )
      }
    }
  }
}

@Composable
private fun SyncMetricColumn(
  label: String,
  localCount: Int,
  cloudCount: Int?,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(10.dp))
      .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
      .padding(8.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(modifier = Modifier.height(4.dp))
    Text("$localCount", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = AcademicNavy)
    Text("Room", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = cloudCount?.toString() ?: "—",
      fontSize = 13.sp,
      fontWeight = FontWeight.Bold,
      color = UgandaGreenPrimary
    )
    Text("Cloud", fontSize = 9.sp, color = UgandaGreenPrimary)
  }
}

@Composable
private fun LocalRoomSnapshotCard(
  localStudentsCount: Int,
  localSubjectsCount: Int,
  localAoICount: Int,
  localExamCount: Int
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = CardDefaults.outlinedCardBorder().copy(
      brush = androidx.compose.ui.graphics.SolidColor(BorderLight)
    )
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Text(
        text = "Local Room Records Ready for Cloud Sync",
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold
      )
      Spacer(modifier = Modifier.height(10.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        SyncMetricColumn("Students", localStudentsCount, null, Modifier.weight(1f))
        SyncMetricColumn("Subjects", localSubjectsCount, null, Modifier.weight(1f))
        SyncMetricColumn("AoI Tasks", localAoICount, null, Modifier.weight(1f))
        SyncMetricColumn("Exam Marks", localExamCount, null, Modifier.weight(1f))
      }
    }
  }
}

@Composable
private fun CloudStudentRowCard(student: CloudStudentProfile) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = CardDefaults.outlinedCardBorder().copy(
      brush = androidx.compose.ui.graphics.SolidColor(BorderLight)
    )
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
          .background(UgandaGreenPrimary.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = student.fullName.take(2).uppercase(),
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = UgandaGreenPrimary
        )
      }
      Spacer(modifier = Modifier.width(10.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(student.fullName, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text(
          text = "${student.classLevel} (${student.stream.ifBlank { "Main" }}) • LIN: ${student.lin}",
          fontSize = 11.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(6.dp))
          .background(UgandaGold.copy(alpha = 0.18f))
          .padding(horizontal = 7.dp, vertical = 3.dp)
      ) {
        Text(
          text = "Synced",
          fontSize = 10.sp,
          fontWeight = FontWeight.Bold,
          color = UgandaGoldDark
        )
      }
    }
  }
}
