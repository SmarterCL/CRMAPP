package com.example.crmapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.crmapp.CrmApplication
import com.example.crmapp.data.model.AIAction
import com.example.crmapp.data.repository.CrmRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class AIActionViewModel(private val repository: CrmRepository) : ViewModel() {
    private val _actions = MutableStateFlow<List<AIAction>>(emptyList())
    val actions: StateFlow<List<AIAction>> = _actions.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        loadActions()
    }

    fun loadActions() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getPendingActions()
                .onEach { 
                    _actions.value = it
                    _isLoading.value = false
                }
                .catch { e ->
                    _error.value = e.message
                    _isLoading.value = false
                }
                .launchIn(viewModelScope)
        }
    }

    fun executeAction(action: AIAction) {
        viewModelScope.launch {
            try {
                repository.executeAction(action.id)
                // The list will update automatically via Flow if DB changes
            } catch (e: Exception) {
                _error.value = "Failed to execute action: ${e.message}"
            }
        }
    }

    fun refreshActions() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.refreshActions()
                _error.value = null
            } catch (e: Exception) {
                _error.value = "Failed to refresh actions: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as CrmApplication)
                AIActionViewModel(application.container.repository)
            }
        }
    }
}
