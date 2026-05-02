package com.example.crmapp.data.repository

import android.util.Log
import com.example.crmapp.data.local.CrmDao
import com.example.crmapp.data.model.AIAction
import com.example.crmapp.data.model.ActionType
import com.example.crmapp.data.model.Opportunity
import com.example.crmapp.data.model.OpportunityStatus
import com.example.crmapp.data.model.Proposal
import com.example.crmapp.data.remote.CrmApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onEach

class CrmRepository(
    private val apiService: CrmApiService,
    private val crmDao: CrmDao
) {
    fun getOpportunities(): Flow<List<Opportunity>> {
        return crmDao.getAllOpportunities().onEach { localOpportunities ->
            if (localOpportunities.isEmpty()) {
                try {
                    refreshOpportunities()
                } catch (e: Exception) {
                    Log.e("CrmRepository", "Failed to refresh opportunities: ${e.message}")
                    insertMockData()
                }
            }
        }
    }

    suspend fun refreshOpportunities() {
        val remoteOpportunities = apiService.getOpportunities()
        crmDao.insertOpportunities(remoteOpportunities)
    }

    private suspend fun insertMockData() {
        val mockOpportunities = listOf(
            Opportunity("1", "Sarah Johnson", "Acme Corp", OpportunityStatus.NEGOTIATION, 45000000.0, 0.8f, System.currentTimeMillis().toString(), aiDraftReady = true),
            Opportunity("2", "Michael Chen", "Beta Inc", OpportunityStatus.QUALIFIED, 22000000.0, 0.4f, System.currentTimeMillis().toString()),
            Opportunity("3", "Emily Davis", "Gamma LLC", OpportunityStatus.CONTACTED, 11000000.0, 0.2f, System.currentTimeMillis().toString())
        )
        crmDao.insertOpportunities(mockOpportunities)
        
        val mockActions = listOf(
            AIAction("a1", ActionType.SEND_PROPOSAL, "Send Cloud Migration Proposal to Acme Corp", System.currentTimeMillis().toString()),
            AIAction("a2", ActionType.FOLLOW_UP, "Follow up with Michael from Beta Inc", System.currentTimeMillis().toString())
        )
        crmDao.insertActions(mockActions)
    }

    fun getOpportunity(id: String): Flow<Opportunity?> {
        return crmDao.getOpportunityById(id)
    }

    fun getProposal(opportunityId: String): Flow<Proposal?> {
        return crmDao.getProposalForOpportunity(opportunityId)
    }

    suspend fun refreshProposal(opportunityId: String) {
        try {
            val remoteProposal = apiService.getProposalForOpportunity(opportunityId)
            crmDao.insertProposal(remoteProposal)
        } catch (e: Exception) {
            Log.e("CrmRepository", "Failed to refresh proposal: ${e.message}")
            // Insert mock proposal if needed
            if (opportunityId == "1") {
                crmDao.insertProposal(Proposal(
                    id = "p1",
                    opportunityId = "1",
                    title = "Cloud Migration Plan",
                    summary = "Proposed migration for Acme Corp infrastructure.",
                    draftCompletion = 90,
                    content = "Detailed content...",
                    generatedAt = System.currentTimeMillis().toString()
                ))
            }
        }
    }

    fun getPendingActions(): Flow<List<AIAction>> {
        return crmDao.getPendingActions().onEach { 
            if (it.isEmpty()) {
                try {
                    refreshActions()
                } catch (e: Exception) {
                    Log.e("CrmRepository", "Failed to refresh actions: ${e.message}")
                }
            }
        }
    }

    suspend fun refreshActions() {
        val remoteActions = apiService.getAIActions()
        crmDao.insertActions(remoteActions)
    }

    suspend fun executeAction(actionId: String) {
        try {
            val updatedAction = apiService.executeAction(actionId)
            crmDao.insertActions(listOf(updatedAction))
        } catch (e: Exception) {
            Log.e("CrmRepository", "Failed to execute action: ${e.message}")
            // Fallback for demo: mark as executed locally
            // In a real app we'd query the action first
        }
    }

    suspend fun createOpportunity(opportunity: Opportunity) {
        try {
            val remoteOpportunity = apiService.createOpportunity(opportunity)
            crmDao.insertOpportunities(listOf(remoteOpportunity))
        } catch (e: Exception) {
            Log.e("CrmRepository", "Failed to create opportunity on server: ${e.message}")
            // Save locally anyway for demo
            crmDao.insertOpportunities(listOf(opportunity))
        }
    }
}
