package com.example.data.model

data class IdentificationResult(
    val objectName: String,
    val category: String = "General",
    val explanation: String,
    val uses: List<String>,
    val keyInfo: String,
    val funFacts: List<String> = emptyList(),
    val confidence: String, // "High", "Medium", "Low"
    val confidenceScore: Int = 90,
    val isUnclear: Boolean = false,
    val safetyWarning: String = ""
)
