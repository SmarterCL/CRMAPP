package com.example.crmapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.crmapp.CrmApplication
import com.example.crmapp.data.model.Opportunity
import com.example.crmapp.data.model.Proposal
import com.example.crmapp.data.repository.CrmRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class OpportunityDetailViewModel(private val repository: CrmRepository) : ViewModel() {
    private val _opportunity = MutableStateFlow<Opportunity?>(null)
    val opportunity: StateFlow<Opportunity?> = _opportunity.asStateFlow()

    private val _proposal = MutableStateFlow<Proposal?>(null)
    val proposal: StateFlow<Proposal?> = _proposal.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun loadOpportunity(id: String) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getOpportunity(id)
                .onEach { 
                    _opportunity.value = it
                    if (it != null) {
                        loadProposal(it.id)
                    }
                    _isLoading.value = false
                }
                .catch { e ->
                    _error.value = e.message
                    _isLoading.value = false
                }
                .launchIn(viewModelScope)
        }
    }

    private fun loadProposal(opportunityId: String) {
        repository.getProposal(opportunityId)
            .onEach { _proposal.value = it }
            .catch { /* handle silently or log */ }
            .launchIn(viewModelScope)
    }

    fun refreshProposal(opportunityId: String) {
        viewModelScope.launch {
            try {
                repository.refreshProposal(opportunityId)
            } catch (e: Exception) {
                _error.value = "Failed to refresh proposal: ${e.message}"
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as CrmApplication)
                OpportunityDetailViewModel(application.container.repository)
            }
        }
    }
}
