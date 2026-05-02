package com.example.crmapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.crmapp.CrmApplication
import com.example.crmapp.data.model.Opportunity
import com.example.crmapp.data.model.OpportunityStatus
import com.example.crmapp.data.repository.CrmRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.util.UUID

class OpportunityViewModel(private val repository: CrmRepository) : ViewModel() {
    private val _opportunities = MutableStateFlow<List<Opportunity>>(emptyList())
    val opportunities: StateFlow<List<Opportunity>> = _opportunities.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        loadOpportunities()
    }

    fun loadOpportunities() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getOpportunities()
                .onEach { 
                    _opportunities.value = it
                    _isLoading.value = false
                }
                .catch { e ->
                    _error.value = e.message
                    _isLoading.value = false
                }
                .launchIn(viewModelScope)
        }
    }

    fun refreshOpportunities() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.refreshOpportunities()
                _error.value = null
            } catch (e: Exception) {
                _error.value = "Failed to refresh: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createOpportunity(contactName: String, companyName: String, value: Double) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val newOpp = Opportunity(
                    id = UUID.randomUUID().toString(),
                    contactName = contactName,
                    companyName = companyName,
                    status = OpportunityStatus.LEAD,
                    value = value,
                    closeProbability = 0.1f,
                    lastActivity = System.currentTimeMillis().toString()
                )
                repository.createOpportunity(newOpp)
                _error.value = null
            } catch (e: Exception) {
                _error.value = "Failed to create: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as CrmApplication)
                OpportunityViewModel(application.container.repository)
            }
        }
    }
}
