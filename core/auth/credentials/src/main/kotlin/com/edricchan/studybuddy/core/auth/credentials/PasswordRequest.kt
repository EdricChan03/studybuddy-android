package com.edricchan.studybuddy.core.auth.credentials

import android.content.Context
import android.content.MutableContextWrapper
import androidx.annotation.UiContext
import androidx.credentials.CreateCredentialResponse
import androidx.credentials.CreatePasswordRequest
import androidx.credentials.CredentialManager
import kotlinx.coroutines.coroutineScope

/**
 * Creates a [androidx.credentials.PasswordCredential] with the given arguments.
 * @param email Email to be used.
 * @param password Password to be used, in plain-text.
 * @param credentialManager [CredentialManager] to be used to create the password credential.
 * @receiver A [Context] that is attached to a user interface such as an activity - this
 * value is passed to [CredentialManager.createCredential].
 */
suspend fun @receiver:UiContext Context.createPasswordCredential(
    email: String, password: String,
    credentialManager: CredentialManager = CredentialManager.create(this)
): CreateCredentialResponse = coroutineScope {
    val createPasswordRequest = CreatePasswordRequest(id = email, password = password)

    val context = MutableContextWrapper(this@createPasswordCredential)

    credentialManager.createCredential(
        context = context,
        request = createPasswordRequest
    )
}
