package com.example.crmapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "proposals")
@Serializable
data class Proposal(
    @PrimaryKey val id: String,
    val opportunityId: String,
    val title: String,
    val summary: String,
    val draftCompletion: Int, // Percentage 0-100
    val content: String,
    val generatedAt: String // ISO 8601 date string
)
