package com.edricchan.studybuddy.core.auth.service

import android.content.Context
import androidx.annotation.UiContext
import androidx.credentials.Credential
import androidx.credentials.CredentialOption
import androidx.credentials.GetPasswordOption
import com.edricchan.studybuddy.core.auth.credentials.googleIdOption
import com.edricchan.studybuddy.core.auth.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface AuthService {
    /** The currently signed-in [User] data as an observable [Flow], or `null` if not signed in. */
    @Deprecated(
        "Use getCurrentUserFlow instead for a global StateFlow of the user data"
    )
    val userFlow: Flow<User?>

    /**
     * The currently signed-in [User] data (or `null` if not signed in) as
     * an observable [StateFlow].
     */
    fun getCurrentUserFlow(scope: CoroutineScope): StateFlow<User?>

    /** The currently signed-in user's [User.AuthState] as an observable [StateFlow]. */
    fun getUserAuthStateFlow(scope: CoroutineScope): StateFlow<User.AuthState>

    /** The current signed-in [User] data, or `null` if not signed in. */
    val currentUser: User?

    /** Whether the user is signed in. */
    val isSignedIn: Boolean get() = currentUser != null

    /** Whether the user is signed in, as a observable [Flow]. */
    val isSignedInFlow: Flow<Boolean>

    /** Signs out the current user. */
    suspend fun signOut()

    /**
     * Signs in the user with the given [email] and [password].
     * @return Whether the operation was successful.
     */
    suspend fun signIn(email: String, password: String): Boolean

    /**
     * Signs in the user using Google OAuth with the provided [credentialOptions].
     * @receiver A UI [Context] for showing the sign in dialog.
     * @return Whether the operation was successful.
     */
    context(@UiContext context: Context)
    suspend fun signInWithGoogle(
        credentialOptions: List<CredentialOption>
    ): Boolean

    /**
     * Retrieves a credential to be used with the given [credentialOptions]
     * to [sign in with][signInWithCredential].
     */
    context(@UiContext context: Context)
    suspend fun signInWithCredentials(
        credentialOptions: List<CredentialOption> = getDefaultCredentialOptions(context)
    ): Boolean

    /** Signs in the user via the given Credential Manager's [credential]. */
    suspend fun signInWithCredential(
        credential: Credential
    ): Boolean

    /**
     * Registers a user with the given [email] and [password].
     * @return Whether the operation was successful.
     */
    context(@UiContext context: Context)
    suspend fun register(email: String, password: String): Boolean

    //#region Update operations
    /**
     * Interface used to represent the possible result of an update profile operation.
     * @see updateEmail
     * @see updatePassword
     * @see updateDisplayName
     */
    sealed interface UpdateProfileResult {
        /** The update operation succeeded. */
        data object Success : UpdateProfileResult

        /** There is no currently signed-in user. */
        data object NotSignedIn : UpdateProfileResult

        /** An error occurred when attempting to perform the update operation. */
        data class Error(val error: Throwable) : UpdateProfileResult
    }

    /**
     * Updates the currently signed-in user's email to the specified [newEmail].
     *
     * Note that reauthentication may be required to perform this operation -
     * check [UpdateProfileResult.Error] accordingly.
     */
    suspend fun updateEmail(newEmail: String): UpdateProfileResult

    /**
     * Updates the currently signed-in user's password to the specified [newPassword].
     *
     * Note that reauthentication may be required to perform this operation -
     * check [UpdateProfileResult.Error] accordingly.
     */
    suspend fun updatePassword(newPassword: String): UpdateProfileResult

    /**
     * Updates the currently signed-in user's display name to the specified [newName].
     *
     * Note that reauthentication may be required to perform this operation -
     * check [UpdateProfileResult.Error] accordingly.
     */
    suspend fun updateDisplayName(newName: String): UpdateProfileResult
    //#endregion

    //#region Nuclear operations
    /**
     * Requests for the user's account to be deleted.
     *
     * Note that reauthentication may be required to perform this operation -
     * check [UpdateProfileResult.Error] accordingly.
     */
    suspend fun requestDelete(): UpdateProfileResult

    /** Requests for a password reset for the given [email]. */
    suspend fun requestPasswordReset(email: String)
    //#endregion

    companion object {
        fun getDefaultCredentialOptions(context: Context) = listOf(
            context.googleIdOption,
            GetPasswordOption()
        )
    }
}
