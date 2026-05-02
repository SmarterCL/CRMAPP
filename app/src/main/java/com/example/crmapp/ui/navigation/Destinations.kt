package com.example.crmapp.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface Destination : NavKey {
    @Serializable
    data object Dashboard : Destination
    
    @Serializable
    data object OpportunityList : Destination
    
    @Serializable
    data class OpportunityDetail(val opportunityId: String) : Destination
    
    @Serializable
    data object Proposals : Destination

    @Serializable
    data object Reports : Destination

    @Serializable
    data object CreateOpportunity : Destination
}
