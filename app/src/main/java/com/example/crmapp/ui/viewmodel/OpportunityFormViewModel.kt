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
import kotlinx.coroutines.launch
import java.util.UUID

class OpportunityFormViewModel(private val repository: CrmRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(OpportunityFormUiState())
    val uiState: StateFlow<OpportunityFormUiState> = _uiState.asStateFlow()

    fun onContactNameChange(name: String) {
        _uiState.value = _uiState.value.copy(contactName = name)
    }

    fun onCompanyNameChange(name: String) {
        _uiState.value = _uiState.value.copy(companyName = name)
    }

    fun onValueChange(value: String) {
        _uiState.value = _uiState.value.copy(value = value)
    }

    fun saveOpportunity(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true)
            try {
                val valueDouble = _uiState.value.value.toDoubleOrNull() ?: 0.0
                val newOpp = Opportunity(
                    id = UUID.randomUUID().toString(),
                    contactName = _uiState.value.contactName,
                    companyName = _uiState.value.companyName,
                    status = OpportunityStatus.LEAD,
                    value = valueDouble,
                    closeProbability = 0.1f,
                    lastActivity = System.currentTimeMillis().toString()
                )
                repository.createOpportunity(newOpp)
                onSuccess()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            } finally {
                _uiState.value = _uiState.value.copy(isSaving = false)
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as CrmApplication)
                OpportunityFormViewModel(application.container.repository)
            }
        }
    }
}

data class OpportunityFormUiState(
    val contactName: String = "",
    val companyName: String = "",
    val value: String = "",
    val isSaving: Boolean = false,
    val error: String? = null
)
