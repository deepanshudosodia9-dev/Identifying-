package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import com.example.data.local.PreferencesManager
import com.example.data.local.ThingDao
import com.example.data.model.IdentificationResult
import com.example.data.model.ThingEntity
import com.example.data.remote.GeminiApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class ThingRepository(
    private val context: Context,
    private val thingDao: ThingDao,
    private val preferencesManager: PreferencesManager
) {
    val allThings: Flow<List<ThingEntity>> = thingDao.getAllThings()
    val favoriteThings: Flow<List<ThingEntity>> = thingDao.getFavoriteThings()

    fun searchThings(query: String): Flow<List<ThingEntity>> {
        return thingDao.searchThings(query)
    }

    suspend fun identifyObject(
        bitmap: Bitmap,
        sampleHint: String? = null
    ): IdentificationResult {
        val apiKey = preferencesManager.getEffectiveApiKey()
        val isMock = preferencesManager.isMockModeEnabled()
        return GeminiApiClient.identifyImage(
            bitmap = bitmap,
            apiKey = apiKey,
            isMockMode = isMock,
            sampleHint = sampleHint
        )
    }

    suspend fun saveIdentifiedThing(
        bitmap: Bitmap,
        result: IdentificationResult
    ): Long = withContext(Dispatchers.IO) {
        val imagePath = saveBitmapLocally(bitmap)
        val entity = ThingEntity(
            objectName = result.objectName,
            category = result.category,
            explanation = result.explanation,
            uses = result.uses,
            keyInfo = result.keyInfo,
            funFacts = result.funFacts,
            confidence = result.confidence,
            confidenceScore = result.confidenceScore,
            isUnclear = result.isUnclear,
            safetyWarning = result.safetyWarning,
            imageUri = imagePath,
            timestamp = System.currentTimeMillis(),
            isFavorite = false
        )
        thingDao.insertThing(entity)
    }

    suspend fun toggleFavorite(id: Long, currentStatus: Boolean) {
        thingDao.updateFavoriteStatus(id, !currentStatus)
    }

    suspend fun deleteThing(thing: ThingEntity) = withContext(Dispatchers.IO) {
        // Delete image file if exists
        try {
            val file = File(thing.imageUri)
            if (file.exists()) file.delete()
        } catch (e: Exception) {
            // ignore
        }
        thingDao.deleteThing(thing)
    }

    suspend fun deleteThingById(id: Long, imageUri: String?) = withContext(Dispatchers.IO) {
        imageUri?.let {
            try {
                val file = File(it)
                if (file.exists()) file.delete()
            } catch (e: Exception) {
                // ignore
            }
        }
        thingDao.deleteThingById(id)
    }

    suspend fun clearAll() = withContext(Dispatchers.IO) {
        thingDao.clearAll()
    }

    private fun saveBitmapLocally(bitmap: Bitmap): String {
        val filename = "thing_${System.currentTimeMillis()}.jpg"
        val file = File(context.filesDir, filename)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
        }
        return file.absolutePath
    }
}
