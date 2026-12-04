package com.edricchan.studybuddy.features.tasks.domain.detail

import com.edricchan.studybuddy.features.tasks.domain.repo.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetTaskDetailUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    operator fun invoke(taskId: String): Flow<TaskDetailResult> =
        repository.observeTaskById(taskId)
            .map {
                if (it == null) return@map TaskDetailResult.NotFound
                TaskDetailResult.Success(it)
            }
}
