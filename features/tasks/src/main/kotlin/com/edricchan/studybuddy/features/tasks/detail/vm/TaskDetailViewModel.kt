package com.edricchan.studybuddy.features.tasks.detail.vm

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edricchan.studybuddy.core.settings.tasks.repo.TasksSettingsRepository
import com.edricchan.studybuddy.features.tasks.R
import com.edricchan.studybuddy.features.tasks.detail.data.TaskDetailData
import com.edricchan.studybuddy.features.tasks.detail.data.state.TaskDetailState
import com.edricchan.studybuddy.features.tasks.domain.detail.GetTaskDetailUseCase
import com.edricchan.studybuddy.features.tasks.domain.detail.TaskDetailResult
import com.edricchan.studybuddy.features.tasks.domain.model.TaskItem
import com.edricchan.studybuddy.features.tasks.domain.repo.TaskRepository
import com.edricchan.studybuddy.features.tasks.domain.repo.setCompletion
import com.edricchan.studybuddy.features.tasks.domain.repo.toggleArchived
import com.edricchan.studybuddy.features.tasks.domain.repo.toggleCompleted
import com.edricchan.studybuddy.ui.common.SnackBarData
import com.edricchan.studybuddy.ui.common.snackbar.SnackBarController
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = TaskDetailViewModel.Factory::class)
class TaskDetailViewModel @AssistedInject constructor(
    private val repo: TaskRepository,
    private val settingsRepo: TasksSettingsRepository,
    @Assisted selectedTaskId: String,
    getTaskDetail: GetTaskDetailUseCase,
    snackBarController: SnackBarController
) : ViewModel(), TaskDetailData, SnackBarController by snackBarController {
    @AssistedFactory
    fun interface Factory {
        fun create(selectedTaskId: String): TaskDetailViewModel
    }

    private companion object {
        private const val TAG = "TaskDetailViewModel"
    }

    override val currentTaskId: String = selectedTaskId

    override val currentTaskStateFlow: StateFlow<TaskDetailState> = getTaskDetail(currentTaskId)
        .map {
            when (it) {
                TaskDetailResult.NotFound -> TaskDetailState.NoData
                is TaskDetailResult.Success -> TaskDetailState.Success(it.item)
            }
        }
        .catch { emit(TaskDetailState.Error(it)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(),
            initialValue = TaskDetailState.Loading
        )

    suspend fun toggleCompleted(item: TaskItem) {
        repo.toggleCompleted(item)
    }

    fun onToggleComplete() {
        viewModelScope.launch {
            val task = currentTask()
            try {
                toggleCompleted(task)
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                showSnackBar(
                    if (!task.isCompleted) R.string.task_done_fail_msg
                    else R.string.task_undone_fail_msg,
                    SnackBarData.Duration.Long
                )
                Log.e(
                    TAG,
                    "An error occurred while marking the task as " +
                        if (!task.isCompleted) "done" else "undone",
                    e
                )
            }
        }
    }

    fun onCompletedChange(isCompleted: Boolean) {
        viewModelScope.launch {
            repo.setCompletion(currentTaskId, isCompleted)
        }
    }

    var hasPendingDelete by mutableStateOf(false)
        private set

    suspend fun deleteTask() {
        repo.deleteTaskById(currentTaskId)
    }

    fun onDeleteTask() {
        viewModelScope.launch {
            try {
                // We use a StateFlow here to store a pending deletion instead of showing the
                // snack-bar directly after the deleteTask() call as the fragment's
                // setTaskData method would have triggered immediately with an emitted NoData
                // state after the task is deleted, which would navigate away before it
                // could ever trigger
                hasPendingDelete = true
                deleteTask()
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                showSnackBar(
                    R.string.task_delete_fail_msg,
                    SnackBarData.Duration.Long
                )
                Log.e(
                    TAG,
                    "onDeleteTask: An error occurred while deleting the task.",
                    e
                )
            }
        }
    }

    suspend fun toggleArchived(item: TaskItem) {
        repo.toggleArchived(item)
    }

    fun onToggleArchived() {
        viewModelScope.launch {
            val task = currentTask()
            try {
                toggleArchived(task)
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                showSnackBar(
                    if (task.isArchived) R.string.task_archive_fail_msg
                    else R.string.task_unarchive_fail_msg,
                    SnackBarData.Duration.Long
                )
                Log.e(
                    TAG,
                    "An error occurred while attempting to archive the task:",
                    e
                )
            }
        }
    }

    //#region UI state logic
    var isConfirmDeleteDialogShown by mutableStateOf(false)
        private set

    fun showConfirmDeleteDialog() {
        isConfirmDeleteDialogShown = true
    }

    fun dismissConfirmDeleteDialog() {
        isConfirmDeleteDialogShown = false
    }

    fun requestDelete() {
        if (!settingsRepo.confirmOptions.value.onDelete) return onDeleteTask()
        showConfirmDeleteDialog()
    }
    //#endregion
}
