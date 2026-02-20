package com.carlos.oceanscleanct.ui.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carlos.oceanscleanct.models.Task
import com.carlos.oceanscleanct.repository.TaskRepository
import com.carlos.oceanscleanct.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel(private val repository: TaskRepository): ViewModel() {
    private val _uiState: MutableStateFlow<UiState> = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        fetchTasks() // Fetch the tasks immediately when view model is created
    }

    fun fetchTasks() {
        viewModelScope.launch {
            val tasks = repository.loadTasks()
            _uiState.update {
                it.copy(listOfTasks = tasks)
            }
        }
    }

    fun addTask(newTask: Task) {
        _uiState.update {
            it.copy(listOfTasks = it.listOfTasks + newTask)
        }
    }
}