package com.edricchan.studybuddy.core.auth.service.firebase

import android.content.Context
import android.util.Log
import androidx.annotation.UiContext
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.Credential
import androidx.credentials.CredentialManager
import androidx.credentials.CredentialOption
import androidx.credentials.CustomCredential
import androidx.credentials.PasswordCredential
import androidx.credentials.exceptions.ClearCredentialException
import com.edricchan.studybuddy.core.auth.credentials.asGoogleIdTokenCredential
import com.edricchan.studybuddy.core.auth.credentials.createPasswordCredential
import com.edricchan.studybuddy.core.auth.credentials.getCredential
import com.edricchan.studybuddy.core.auth.credentials.signInWithGoogleCredentials
import com.edricchan.studybuddy.core.auth.model.User
import com.edricchan.studybuddy.core.auth.model.firebase.collectAsAuthState
import com.edricchan.studybuddy.core.auth.model.firebase.toUser
import com.edricchan.studybuddy.core.auth.service.AuthService
import com.edricchan.studybuddy.exts.common.TAG
import com.edricchan.studybuddy.exts.firebase.auth.awaitCreateUserWithEmailAndPassword
import com.edricchan.studybuddy.exts.firebase.auth.awaitDelete
import com.edricchan.studybuddy.exts.firebase.auth.awaitSendPasswordResetEmail
import com.edricchan.studybuddy.exts.firebase.auth.awaitSignInWithEmailAndPassword
import com.edricchan.studybuddy.exts.firebase.auth.awaitSignInWithGoogle
import com.edricchan.studybuddy.exts.firebase.auth.awaitUpdateEmail
import com.edricchan.studybuddy.exts.firebase.auth.awaitUpdatePassword
import com.edricchan.studybuddy.exts.firebase.auth.awaitUpdateProfile
import com.edricchan.studybuddy.exts.firebase.auth.currentUserFlow
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** Implementation of [AuthService] backed by [FirebaseAuth]. */
class FirebaseAuthServiceImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val credentialManager: CredentialManager
) : AuthService {
    @Deprecated(
        "Use getCurrentUserFlow instead for a global StateFlow of the user data"
    )
    override val userFlow: Flow<User?> = auth.currentUserFlow.map { user -> user?.toUser() }
    override fun getCurrentUserFlow(scope: CoroutineScope): StateFlow<User?> =
        auth.currentUserFlow.map { user -> user?.toUser() }
            .stateIn(scope, SharingStarted.WhileSubscribed(), currentUser)

    override fun getUserAuthStateFlow(scope: CoroutineScope): StateFlow<User.AuthState> =
        auth.currentUserFlow.collectAsAuthState(scope = scope)

    override val currentUser: User?
        get() = auth.currentUser?.toUser()

    override val isSignedInFlow: Flow<Boolean> = userFlow.map { it != null }

    override suspend fun signOut() {
        auth.signOut()
        try {
            val clearRequest = ClearCredentialStateRequest()
            credentialManager.clearCredentialState(clearRequest)
        } catch (e: ClearCredentialException) {
            Log.e(
                this@FirebaseAuthServiceImpl.TAG,
                "Couldn't clear user credentials: ${e.localizedMessage}",
                e
            )
        }
    }

    override suspend fun signIn(email: String, password: String): Boolean =
        auth.awaitSignInWithEmailAndPassword(email, password).user != null

    context(@UiContext context: Context)
    override suspend fun signInWithGoogle(
        credentialOptions: List<CredentialOption>
    ): Boolean = auth.signInWithGoogleCredentials(
        context = context,
        credentialOptions = credentialOptions,
        credentialManager = credentialManager
    ).user != null

    context(@UiContext context: Context)
    override suspend fun signInWithCredentials(credentialOptions: List<CredentialOption>): Boolean {
        val response = context.getCredential(
            credentialOptions = credentialOptions,
            credentialManager = credentialManager
        )
        return signInWithCredential(response.credential)
    }

    override suspend fun signInWithCredential(credential: Credential): Boolean = when (credential) {
        is PasswordCredential -> signIn(email = credential.id, password = credential.password)

        is CustomCredential -> {
            if (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                return auth.awaitSignInWithGoogle(credential.asGoogleIdTokenCredential()).user != null
            }
            false
        }

        else -> false
    }

    context(@UiContext context: Context)
    override suspend fun register(email: String, password: String): Boolean {
        context.createPasswordCredential(
            email = email,
            password = password,
            credentialManager = credentialManager
        )
        return auth.awaitCreateUserWithEmailAndPassword(
            email = email,
            password = password
        ).user != null
    }

    private suspend inline fun updateProfile(updateFn: (FirebaseUser) -> Unit): AuthService.UpdateProfileResult {
        val user = auth.currentUser ?: return AuthService.UpdateProfileResult.NotSignedIn

        return try {
            updateFn(user)
            AuthService.UpdateProfileResult.Success
        } catch (e: Exception) {
            currentCoroutineContext().ensureActive()
            AuthService.UpdateProfileResult.Error(e)
        }
    }

    override suspend fun updateEmail(newEmail: String): AuthService.UpdateProfileResult =
        updateProfile { it.awaitUpdateEmail(newEmail) }

    override suspend fun updatePassword(newPassword: String): AuthService.UpdateProfileResult =
        updateProfile { it.awaitUpdatePassword(newPassword) }

    override suspend fun updateDisplayName(newName: String): AuthService.UpdateProfileResult =
        updateProfile { it.awaitUpdateProfile { displayName = newName } }

    override suspend fun requestDelete(): AuthService.UpdateProfileResult = updateProfile {
        it.awaitDelete()
    }

    override suspend fun requestPasswordReset(email: String) {
        auth.awaitSendPasswordResetEmail(email)
    }
}
