package com.edricchan.studybuddy.features.tasks.domain.detail

import com.edricchan.studybuddy.features.tasks.domain.model.TaskItem

sealed interface TaskDetailResult {
    data class Success(val item: TaskItem) : TaskDetailResult
    data object NotFound : TaskDetailResult
}
