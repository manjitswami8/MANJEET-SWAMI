package com.example.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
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
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val TAG = "Auth"

sealed interface SignInResult {
    data object Success : SignInResult
    data object Cancelled : SignInResult
    data class NoAccountsFound(val message: String) : SignInResult
    data class Error(val message: String) : SignInResult
}

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope,
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return
    }
    val clientId = try {
        activity.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    scope.launch {
        try {
            val activeManager = CredentialManager.create(activity)
            val cred = activeManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onResult: (SignInResult) -> Unit,
    scope: CoroutineScope,
) {
    val activity = context.findActivity() ?: run {
        onResult(SignInResult.Error("Unable to launch Google Sign-In without an Activity context."))
        return
    }
    val clientId = try {
        activity.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onResult(SignInResult.Error("Google Sign-In configuration missing: default_web_client_id not found."))
        return
    }

    // Use Activity-bound CredentialManager so account picker sheet attaches reliably across Android 12-16+.
    val activeManager = CredentialManager.create(activity)

    // Request 1 (strictly 1 option per request): Interactive Sign in with Google button flow.
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val primaryRequest = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    // Request 2 (fallback, strictly 1 option per request): Fetch ALL Google accounts saved on the phone.
    val allAccountsOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(false)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(false)
        .build()
    val fallbackRequest = GetCredentialRequest.Builder()
        .addCredentialOption(allAccountsOption)
        .build()

    scope.launch {
        try {
            val primaryResult = try {
                activeManager.getCredential(activity, primaryRequest)
            } catch (e: GetCredentialCancellationException) {
                Log.w(TAG, "Google Sign-In cancelled or dismissed: ${e.message}", e)
                onResult(SignInResult.Cancelled)
                return@launch
            } catch (e: CancellationException) {
                throw e
            } catch (e: GetCredentialException) {
                Log.w(TAG, "Primary SignInWithGoogle option failed (${e.javaClass.simpleName}: ${e.message}); trying all-accounts picker")
                // Fallback request lists all Google email accounts currently present on the device.
                activeManager.getCredential(activity, fallbackRequest)
            }

            val cred = primaryResult.credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
                Firebase.auth.signInWithCredential(
                    GoogleAuthProvider.getCredential(googleCred.idToken, null)
                ).await()
                onResult(SignInResult.Success)
            } else {
                onResult(SignInResult.Error("Unexpected credential type returned by Google Sign-In."))
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google Sign-In fallback cancelled or dismissed: ${e.message}", e)
            onResult(SignInResult.Cancelled)
        } catch (e: CancellationException) {
            throw e
        } catch (e: NoCredentialException) {
            Log.w(TAG, "No Google accounts found via Credential Manager", e)
            onResult(
                SignInResult.NoAccountsFound(
                    "No Google account could be loaded on this device. Please add a Google email in Settings or check that Google Play services is enabled."
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "Google Sign-In failed", e)
            val detail = e.localizedMessage?.takeIf { it.isNotBlank() }
                ?: "Sign-in failed. Please try again."
            onResult(SignInResult.Error(detail))
        }
    }
}

fun signOut(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {},
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}
