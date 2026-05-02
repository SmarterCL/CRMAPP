package com.example.crmapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.crmapp.data.model.AIAction
import com.example.crmapp.data.model.Opportunity
import com.example.crmapp.data.model.Proposal
import kotlinx.coroutines.flow.Flow

@Dao
interface CrmDao {
    @Query("SELECT * FROM opportunities ORDER BY lastActivity DESC")
    fun getAllOpportunities(): Flow<List<Opportunity>>

    @Query("SELECT * FROM opportunities WHERE id = :id")
    fun getOpportunityById(id: String): Flow<Opportunity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOpportunities(opportunities: List<Opportunity>)

    @Query("SELECT * FROM proposals WHERE opportunityId = :opportunityId")
    fun getProposalForOpportunity(opportunityId: String): Flow<Proposal?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProposal(proposal: Proposal)

    @Query("SELECT * FROM ai_actions WHERE isExecuted = 0 ORDER BY suggestedAt DESC")
    fun getPendingActions(): Flow<List<AIAction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActions(actions: List<AIAction>)
}
