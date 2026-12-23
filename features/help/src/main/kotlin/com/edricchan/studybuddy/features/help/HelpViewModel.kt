package com.edricchan.studybuddy.features.help

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edricchan.studybuddy.features.help.data.HelpRepository
import com.edricchan.studybuddy.features.help.ui.HelpArticlesState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.measureTimedValue

@HiltViewModel
class HelpViewModel @Inject constructor(
    private val repository: HelpRepository
) : ViewModel() {
    /** The current list of help articles. */
    val helpArticles: StateFlow<HelpArticlesState>
        field = MutableStateFlow<HelpArticlesState>(HelpArticlesState.Loading)

    init {
        viewModelScope.launch {
            refreshHelpArticles()
        }
    }

    /** Refreshes the list of help articles. */
    suspend fun refreshHelpArticles() {
        helpArticles.value = HelpArticlesState.Loading
        withContext(Dispatchers.IO) {
            helpArticles.value = try {
                // Ensure a delay of at least 500ms to prevent an instantaneous loading otherwise
                (val value, val duration) =
                    measureTimedValue { repository.fetchHelpArticles().filterNot { it.isHidden } }
                delay((0.5.seconds - duration).coerceAtLeast(Duration.ZERO))

                HelpArticlesState.Success(value)
            } catch (e: Exception) {
                HelpArticlesState.Error(e)
            }
        }
    }
}
