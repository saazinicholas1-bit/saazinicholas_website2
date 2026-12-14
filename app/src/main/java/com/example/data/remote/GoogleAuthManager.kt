package com.example.data.remote

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

private const val TAG = "GoogleAuthManager"

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
  val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
    trySend(firebaseAuth.currentUser)
  }
  addAuthStateListener(listener)
  awaitClose { removeAuthStateListener(listener) }
}

sealed interface GoogleSignInOutcome {
  data class Success(val user: FirebaseUser) : GoogleSignInOutcome
  data object Cancelled : GoogleSignInOutcome
  data class Error(val message: String) : GoogleSignInOutcome
}

object GoogleAuthManager {

  /**
   * Explicit user-initiated Google Sign-In flow via Jetpack Credential Manager.
   * Uses a single GetSignInWithGoogleOption per GetCredentialRequest for responsive
   * bottom-sheet rendering and catches GetCredentialCancellationException separately.
   */
  suspend fun signInInteractiveWithGoogle(
    activityContext: Context,
    auth: FirebaseAuth = FirebaseAuth.getInstance()
  ): GoogleSignInOutcome {
    return try {
      val serverClientId = activityContext.getString(R.string.default_web_client_id)
      val credentialManager = CredentialManager.create(activityContext)

      val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(serverClientId)
        .build()

      val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInWithGoogleOption)
        .build()

      val result = credentialManager.getCredential(
        request = request,
        context = activityContext
      )

      exchangeCredentialForFirebaseAuth(result.credential, auth)
    } catch (e: CancellationException) {
      throw e
    } catch (e: GetCredentialCancellationException) {
      Log.w(TAG, "Interactive Google Sign-In cancelled or dismissed by Credential Manager", e)
      GoogleSignInOutcome.Cancelled
    } catch (e: NoCredentialException) {
      Log.w(TAG, "No Google account available on device", e)
      GoogleSignInOutcome.Error("No Google account found on this device. Please add a Google account in device settings.")
    } catch (e: GetCredentialException) {
      Log.e(TAG, "Credential Manager sign-in failed", e)
      GoogleSignInOutcome.Error(e.localizedMessage ?: "Google Sign-In failed.")
    } catch (e: Exception) {
      Log.e(TAG, "Unexpected Google Sign-In error", e)
      GoogleSignInOutcome.Error(e.localizedMessage ?: "Unexpected error during Google Sign-In.")
    }
  }

  /**
   * One-shot silent auto-login check using GetGoogleIdOption with a single option
   * in the request for authorized accounts. Falls back silently if no credential exists.
   */
  suspend fun attemptSilentGoogleSignIn(
    activityContext: Context,
    auth: FirebaseAuth = FirebaseAuth.getInstance()
  ): FirebaseUser? {
    if (auth.currentUser != null) return auth.currentUser
    return try {
      val serverClientId = activityContext.getString(R.string.default_web_client_id)
      val credentialManager = CredentialManager.create(activityContext)

      val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(serverClientId)
        .setAutoSelectEnabled(true)
        .build()

      val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

      val result = credentialManager.getCredential(
        request = request,
        context = activityContext
      )

      when (val outcome = exchangeCredentialForFirebaseAuth(result.credential, auth)) {
        is GoogleSignInOutcome.Success -> outcome.user
        else -> null
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: NoCredentialException) {
      null
    } catch (e: GetCredentialCancellationException) {
      Log.w(TAG, "Silent Google Sign-In dismissed", e)
      null
    } catch (e: GetCredentialException) {
      Log.w(TAG, "Silent Google Sign-In skipped: ${e.message}")
      null
    } catch (e: Exception) {
      Log.w(TAG, "Silent Google Sign-In failed", e)
      null
    }
  }

  private suspend fun exchangeCredentialForFirebaseAuth(
    credential: androidx.credentials.Credential,
    auth: FirebaseAuth
  ): GoogleSignInOutcome {
    if (credential !is CustomCredential ||
      credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
    ) {
      return GoogleSignInOutcome.Error("Unsupported credential type returned.")
    }

    return try {
      val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
      val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
      val authResult = auth.signInWithCredential(firebaseCredential).await()
      val firebaseUser = authResult.user
        ?: return GoogleSignInOutcome.Error("Firebase sign-in returned no user.")
      GoogleSignInOutcome.Success(firebaseUser)
    } catch (e: CancellationException) {
      throw e
    } catch (e: GoogleIdTokenParsingException) {
      Log.e(TAG, "Invalid Google ID token", e)
      GoogleSignInOutcome.Error("Received an invalid Google ID token.")
    } catch (e: Exception) {
      Log.e(TAG, "Firebase credential exchange failed", e)
      GoogleSignInOutcome.Error(e.localizedMessage ?: "Firebase authentication failed.")
    }
  }
}
