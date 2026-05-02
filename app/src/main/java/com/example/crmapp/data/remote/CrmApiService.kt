package com.example.crmapp.data.remote

import com.example.crmapp.data.model.AIAction
import com.example.crmapp.data.model.Opportunity
import com.example.crmapp.data.model.Proposal
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface CrmApiService {
    @GET("opportunities")
    suspend fun getOpportunities(): List<Opportunity>

    @GET("opportunities/{id}")
    suspend fun getOpportunity(@Path("id") id: String): Opportunity

    @POST("opportunities")
    suspend fun createOpportunity(@Body opportunity: Opportunity): Opportunity

    @GET("proposals/{opportunityId}")
    suspend fun getProposalForOpportunity(@Path("opportunityId") opportunityId: String): Proposal

    @GET("actions")
    suspend fun getAIActions(): List<AIAction>

    @POST("actions/{id}/execute")
    suspend fun executeAction(@Path("id") id: String): AIAction
}
