package com.pixel.callreminderprototype.feature.todo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixel.callreminderprototype.domain.model.TodoItem
import com.pixel.callreminderprototype.domain.model.TodoProgressSummary
import com.pixel.callreminderprototype.domain.policy.TodoDomainPolicy
import com.pixel.callreminderprototype.domain.repository.AppNotifier
import com.pixel.callreminderprototype.domain.repository.ReminderScheduler
import com.pixel.callreminderprototype.domain.repository.TodoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TodoUiState(
    val todos: List<TodoItem> = emptyList(),
    val activeTodos: List<TodoItem> = emptyList(),
    val progressSummary: TodoProgressSummary = TodoProgressSummary(emptyList(), emptyList(), emptyList()),
)

@HiltViewModel
class TodoViewModel @Inject constructor(
    private val todoRepository: TodoRepository,
    private val callScheduler: ReminderScheduler,
    private val notificationHelper: AppNotifier,
) : ViewModel() {

    val uiState: StateFlow<TodoUiState> = todoRepository.todos
        .map { list -> buildState(list) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = buildState(todoRepository.todos.value),
        )

    private fun buildState(list: List<TodoItem>): TodoUiState {
        return TodoUiState(
            todos = list,
            activeTodos = list.filter { !it.completed && !it.missed },
            progressSummary = TodoDomainPolicy.classifyProgress(list),
        )
    }

    fun addTodo(title: String, dueAt: Long?, hasScheduledTime: Boolean = false) {
        viewModelScope.launch {
            todoRepository.addTodo(title, dueAt, hasScheduledTime)
            callScheduler.rescheduleAllSuspending()
        }
    }

    fun updateTodo(id: String, title: String, dueAt: Long?, hasScheduledTime: Boolean) {
        viewModelScope.launch {
            todoRepository.updateTodo(id, title, dueAt, hasScheduledTime)
            notificationHelper.cancelNotification(id)
            callScheduler.rescheduleAllSuspending()
        }
    }

    fun markTodoCompleted(id: String) {
        viewModelScope.launch {
            todoRepository.markTodoCompleted(id)
            notificationHelper.cancelNotification(id)
            callScheduler.rescheduleAllSuspending()
        }
    }

    fun markTodoMissed(id: String) {
        viewModelScope.launch {
            todoRepository.markTodoMissed(id)
            notificationHelper.cancelNotification(id)
            callScheduler.rescheduleAllSuspending()
        }
    }

    fun deleteTodo(id: String) {
        viewModelScope.launch {
            todoRepository.deleteTodo(id)
            notificationHelper.cancelNotification(id)
            callScheduler.rescheduleAllSuspending()
        }
    }
}
