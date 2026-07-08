package com.example.protodatastorecodelab.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.protodatastorecodelab.UserPreferences
import com.example.protodatastorecodelab.UserPreferences.SortOrder
import com.example.protodatastorecodelab.data.Task
import com.example.protodatastorecodelab.data.TasksRepository
import com.example.protodatastorecodelab.data.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Date

data class TasksUiState(
    val tasks: List<Task> = emptyList(),
    val showCompleted: Boolean = false,
    val sortOrder: SortOrder = SortOrder.NONE
)

class TasksViewModel(
    private val repository: UserPreferencesRepository
) : ViewModel() {

    // Combina as tarefas com as preferências num único estado de UI
    val uiState = combine(
        TasksRepository.tasks,
        repository.userPreferencesFlow
    ) { tasks, prefs ->
        TasksUiState(
            tasks = filterAndSort(tasks, prefs.showCompleted, prefs.sortOrder),
            showCompleted = prefs.showCompleted,
            sortOrder = prefs.sortOrder
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TasksUiState()
    )

    fun showCompletedTasks(show: Boolean) {
        viewModelScope.launch { repository.updateShowCompleted(show) }
    }

    fun enableSortByDeadline(enable: Boolean) {
        viewModelScope.launch { repository.enableSortByDeadline(enable) }
    }

    fun enableSortByPriority(enable: Boolean) {
        viewModelScope.launch { repository.enableSortByPriority(enable) }
    }

    private fun filterAndSort(
        tasks: List<Task>,
        showCompleted: Boolean,
        sortOrder: SortOrder
    ): List<Task> {
        val filtered = if (showCompleted) tasks else tasks.filter { !it.completed }
        return when (sortOrder) {
            SortOrder.UNSPECIFIED, SortOrder.NONE -> filtered
            SortOrder.BY_DEADLINE -> filtered.sortedBy { it.deadline }
            SortOrder.BY_PRIORITY -> filtered.sortedBy { it.priority }
            SortOrder.BY_DEADLINE_AND_PRIORITY ->
                filtered.sortedWith(compareBy({ it.deadline }, { it.priority }))
            else -> filtered
        }
    }
}