package com.example.crmapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.crmapp.CrmApplication
import com.example.crmapp.data.model.Opportunity
import com.example.crmapp.data.repository.CrmRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class DashboardViewModel(private val repository: CrmRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadOpportunities()
    }

    private fun loadOpportunities() {
        repository.getOpportunities().onEach { opportunities ->
            _uiState.value = _uiState.value.copy(
                opportunities = opportunities,
                closeRate = calculateCloseRate(opportunities),
                newLeadsCount = opportunities.count { it.status.name == "LEAD" }
            )
        }.launchIn(viewModelScope)
    }

    fun refreshData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                repository.refreshOpportunities()
                repository.refreshActions()
            } catch (e: Exception) {
                // Handle error
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    private fun calculateCloseRate(opportunities: List<Opportunity>): Int {
        if (opportunities.isEmpty()) return 0
        val closed = opportunities.count { it.status.name.startsWith("CLOSED") }
        val won = opportunities.count { it.status.name == "CLOSED_WON" }
        return if (closed > 0) (won * 100 / closed) else 80 // Default for demo
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as CrmApplication)
                DashboardViewModel(application.container.repository)
            }
        }
    }
}

data class DashboardUiState(
    val isLoading: Boolean = false,
    val opportunities: List<Opportunity> = emptyList(),
    val closeRate: Int = 80,
    val newLeadsCount: Int = 15,
    val topProposalCompany: String = "Acme Corp"
)
