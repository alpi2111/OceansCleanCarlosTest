package com.carlos.oceanscleanct.ui.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.carlos.oceanscleanct.repository.TaskRepository

@Suppress("UNCHECKED_CAST")
class MainViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            return MainViewModel(TaskRepository()) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}