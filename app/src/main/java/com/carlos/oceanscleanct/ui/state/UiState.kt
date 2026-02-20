package com.carlos.oceanscleanct.ui.state

import com.carlos.oceanscleanct.models.Task

data class UiState(
    val listOfTasks: List<Task> = emptyList()
)