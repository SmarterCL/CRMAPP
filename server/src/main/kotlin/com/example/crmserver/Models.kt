package com.example.crmserver

import kotlinx.serialization.Serializable

@Serializable
data class Lead(
    val id: String? = null,
    val projectId: String,
    val userId: String,
    val name: String,
    val email: String? = null,
    val phone: String? = null,
    val status: String = "new",
    val odooId: Int? = null
)

@Serializable
data class DocumentMetadata(
    val id: String? = null,
    val leadId: String,
    val fileName: String,
    val filePath: String,
    val uploadedBy: String
)

@Serializable
data class ActivationRecord(
    val phone: String,
    val otp_code: String,
    val product_sku: String,
    val status: String = "pending"
)
