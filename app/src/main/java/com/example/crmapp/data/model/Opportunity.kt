package com.example.crmapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "opportunities")
@Serializable
data class Opportunity(
    @PrimaryKey val id: String,
    val contactName: String,
    val companyName: String,
    val status: OpportunityStatus,
    val value: Double,
    val closeProbability: Float,
    val lastActivity: String, // ISO 8601 date string
    val nextStep: String? = null,
    val aiDraftReady: Boolean = false
)

@Serializable
enum class OpportunityStatus {
    LEAD, CONTACTED, QUALIFIED, NEGOTIATION, CLOSED_WON, CLOSED_LOST
}
