package com.example.crmapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "ai_actions")
@Serializable
data class AIAction(
    @PrimaryKey val id: String,
    val type: ActionType,
    val description: String,
    val suggestedAt: String,
    val isExecuted: Boolean = false
)

@Serializable
enum class ActionType {
    FOLLOW_UP, PREPARE_DEMO, SEND_PROPOSAL, UPDATE_STATUS, OTHER
}
