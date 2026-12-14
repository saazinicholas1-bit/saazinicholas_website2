package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.remote.CloudAoIRecord
import com.example.data.remote.CloudExamRecord
import com.example.data.remote.CloudStudentProfile
import com.example.data.remote.CloudSubject
import com.example.data.remote.CloudUserSyncProfile
import com.example.data.remote.RoomFirestoreSyncService
import com.example.data.remote.SyncExecutionReport
import com.example.data.remote.unwrapFirestoreErrorMessage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface CloudStreamState<out T> {
  data object Loading : CloudStreamState<Nothing>
  data class Ready<T>(val data: T) : CloudStreamState<T>
  data class Error(val message: String) : CloudStreamState<Nothing>
}

data class CloudSnapshotSummary(
  val syncProfile: CloudUserSyncProfile?,
  val students: List<CloudStudentProfile>,
  val subjects: List<CloudSubject>,
  val aoiRecords: List<CloudAoIRecord>,
  val examRecords: List<CloudExamRecord>
)

class CloudSyncViewModel(
  private val syncService: RoomFirestoreSyncService,
  private val currentUserId: String,
  private val userDisplayName: String,
  private val userEmail: String?
) : ViewModel() {

  val cloudSnapshotState: StateFlow<CloudStreamState<CloudSnapshotSummary>> = combine(
    syncService.observeUserSyncProfile(currentUserId),
    syncService.observeCloudStudents(currentUserId),
    syncService.observeCloudSubjects(currentUserId),
    syncService.observeCloudAoIRecords(currentUserId),
    syncService.observeCloudExamRecords(currentUserId)
  ) { profile, students, subjects, aois, exams ->
    CloudSnapshotSummary(
      syncProfile = profile,
      students = students,
      subjects = subjects,
      aoiRecords = aois,
      examRecords = exams
    )
  }
    .map<CloudSnapshotSummary, CloudStreamState<CloudSnapshotSummary>> { CloudStreamState.Ready(it) }
    .catch { error ->
      val firestoreError = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
      if (firestoreError == null && error is CancellationException) throw error
      emit(CloudStreamState.Error(unwrapFirestoreErrorMessage(error, "Failed to observe cloud records.")))
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = CloudStreamState.Loading
    )

  private val _isSyncing = MutableStateFlow(false)
  val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

  private val _lastSyncReport = MutableStateFlow<SyncExecutionReport?>(null)
  val lastSyncReport: StateFlow<SyncExecutionReport?> = _lastSyncReport.asStateFlow()

  private val _syncErrorMessage = MutableStateFlow<String?>(null)
  val syncErrorMessage: StateFlow<String?> = _syncErrorMessage.asStateFlow()

  fun pushRoomToCloud(onComplete: ((Boolean, String) -> Unit)? = null) {
    if (_isSyncing.value) return
    viewModelScope.launch {
      _isSyncing.value = true
      _syncErrorMessage.value = null
      val result = syncService.pushRoomToFirestore(
        userId = currentUserId,
        displayName = userDisplayName,
        email = userEmail
      )
      _isSyncing.value = false
      result.fold(
        onSuccess = { report ->
          _lastSyncReport.value = report
          onComplete?.invoke(true, report.summaryLine)
        },
        onFailure = { err ->
          val msg = unwrapFirestoreErrorMessage(err, "Cloud upload failed.")
          _syncErrorMessage.value = msg
          onComplete?.invoke(false, msg)
        }
      )
    }
  }

  fun pullCloudToRoom(onComplete: ((Boolean, String) -> Unit)? = null) {
    if (_isSyncing.value) return
    viewModelScope.launch {
      _isSyncing.value = true
      _syncErrorMessage.value = null
      val result = syncService.pullFirestoreToRoom(userId = currentUserId)
      _isSyncing.value = false
      result.fold(
        onSuccess = { report ->
          _lastSyncReport.value = report
          onComplete?.invoke(true, report.summaryLine)
        },
        onFailure = { err ->
          val msg = unwrapFirestoreErrorMessage(err, "Cloud restore failed.")
          _syncErrorMessage.value = msg
          onComplete?.invoke(false, msg)
        }
      )
    }
  }

  fun syncTwoWay(onComplete: ((Boolean, String) -> Unit)? = null) {
    if (_isSyncing.value) return
    viewModelScope.launch {
      _isSyncing.value = true
      _syncErrorMessage.value = null
      val result = syncService.syncBidirectional(
        userId = currentUserId,
        displayName = userDisplayName,
        email = userEmail
      )
      _isSyncing.value = false
      result.fold(
        onSuccess = { report ->
          _lastSyncReport.value = report
          onComplete?.invoke(true, report.summaryLine)
        },
        onFailure = { err ->
          val msg = unwrapFirestoreErrorMessage(err, "Two-way cloud sync failed.")
          _syncErrorMessage.value = msg
          onComplete?.invoke(false, msg)
        }
      )
    }
  }

  fun clearError() {
    _syncErrorMessage.value = null
  }

  fun signOutGoogle(auth: FirebaseAuth = FirebaseAuth.getInstance(), onDone: () -> Unit = {}) {
    viewModelScope.launch {
      withContext(NonCancellable) {
        auth.signOut()
      }
      onDone()
    }
  }

  private companion object {
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
