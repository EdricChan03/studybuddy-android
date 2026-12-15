package com.edricchan.studybuddy.core.auth.credentials

import android.content.Context
import android.content.MutableContextWrapper
import androidx.annotation.UiContext
import androidx.credentials.CredentialManager
import androidx.credentials.CredentialOption
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import kotlinx.coroutines.coroutineScope

/**
 * Retrieve a credential with the given [credentialOptions].
 *
 * This is equivalent to calling [CredentialManager.getCredential].
 * @receiver A [Context] that is attached to a user interface such as an activity -
 * this value is passed to [CredentialManager.getCredential].
 */
suspend fun @receiver:UiContext Context.getCredential(
    credentialOptions: List<CredentialOption>,
    credentialManager: CredentialManager = CredentialManager.create(this)
): GetCredentialResponse = coroutineScope {
    val request = GetCredentialRequest(
        credentialOptions = credentialOptions
    )
    val context = MutableContextWrapper(this@getCredential)

    credentialManager.getCredential(context, request)
}
