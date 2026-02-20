package com.carlos.oceanscleanct.repository

import com.carlos.oceanscleanct.models.Task
import kotlinx.coroutines.delay

class TaskRepository {
    suspend fun loadTasks(): List<Task> {
        delay(1000) // Simulate network call
        return listOf(
            Task(title = "Buy groceries"), Task(title = "Walk the dog"), Task(title = "Finish project")
        )
    }
}