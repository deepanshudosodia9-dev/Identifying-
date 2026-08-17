package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "identified_things")
data class ThingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val objectName: String,
    val category: String,
    val explanation: String,
    val uses: List<String>,
    val keyInfo: String,
    val funFacts: List<String>,
    val confidence: String,
    val confidenceScore: Int,
    val isUnclear: Boolean,
    val safetyWarning: String,
    val imageUri: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false
)
