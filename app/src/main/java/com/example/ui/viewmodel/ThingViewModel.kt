package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesManager
import com.example.data.model.IdentificationResult
import com.example.data.model.ThingEntity
import com.example.data.repository.ThingRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ThingViewModel(application: Application) : AndroidViewModel(application) {
    val preferencesManager = PreferencesManager(application)
    private val database = AppDatabase.getDatabase(application)
    val repository = ThingRepository(application, database.thingDao(), preferencesManager)

    val allThings: StateFlow<List<ThingEntity>> = repository.allThings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val favoriteThings: StateFlow<List<ThingEntity>> = repository.favoriteThings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow<String?>(null)
    val selectedCategoryFilter: StateFlow<String?> = _selectedCategoryFilter.asStateFlow()

    private val _showOnlyFavorites = MutableStateFlow(false)
    val showOnlyFavorites: StateFlow<Boolean> = _showOnlyFavorites.asStateFlow()

    // Filtered items list
    val filteredHistory: StateFlow<List<ThingEntity>> = combine(
        allThings,
        _searchQuery,
        _selectedCategoryFilter,
        _showOnlyFavorites
    ) { items, query, category, onlyFavs ->
        items.filter { item ->
            val matchesQuery = query.isBlank() ||
                    item.objectName.contains(query, ignoreCase = true) ||
                    item.category.contains(query, ignoreCase = true) ||
                    item.explanation.contains(query, ignoreCase = true)
            val matchesCategory = category == null || item.category.equals(category, ignoreCase = true)
            val matchesFav = !onlyFavs || item.isFavorite
            matchesQuery && matchesCategory && matchesFav
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Current Scan State
    private val _currentBitmap = MutableStateFlow<Bitmap?>(null)
    val currentBitmap: StateFlow<Bitmap?> = _currentBitmap.asStateFlow()

    private val _currentResult = MutableStateFlow<IdentificationResult?>(null)
    val currentResult: StateFlow<IdentificationResult?> = _currentResult.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    private val _analysisStep = MutableStateFlow("Initializing AI engine...")
    val analysisStep: StateFlow<String> = _analysisStep.asStateFlow()

    private val _isCurrentSaved = MutableStateFlow(false)
    val isCurrentSaved: StateFlow<Boolean> = _isCurrentSaved.asStateFlow()

    private val _selectedDetailItem = MutableStateFlow<ThingEntity?>(null)
    val selectedDetailItem: StateFlow<ThingEntity?> = _selectedDetailItem.asStateFlow()

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategoryFilter(category: String?) {
        _selectedCategoryFilter.value = category
    }

    fun toggleFavoritesOnly() {
        _showOnlyFavorites.value = !_showOnlyFavorites.value
    }

    fun openDetail(item: ThingEntity) {
        _selectedDetailItem.value = item
    }

    fun closeDetail() {
        _selectedDetailItem.value = null
    }

    fun startIdentification(bitmap: Bitmap, sampleHint: String? = null, onComplete: () -> Unit) {
        _currentBitmap.value = bitmap
        _currentResult.value = null
        _isCurrentSaved.value = false
        _isAnalyzing.value = true

        viewModelScope.launch {
            _analysisStep.value = "Analyzing visual textures and geometry..."
            delay(400)
            _analysisStep.value = "Scanning with Gemini Vision AI..."
            delay(500)
            _analysisStep.value = "Extracting specifications and usage guide..."

            val result = repository.identifyObject(bitmap, sampleHint)
            _currentResult.value = result
            _isAnalyzing.value = false
            onComplete()
        }
    }

    fun saveCurrentResult(onSaved: () -> Unit = {}) {
        val bitmap = _currentBitmap.value
        val result = _currentResult.value
        if (bitmap != null && result != null && !_isCurrentSaved.value) {
            viewModelScope.launch {
                repository.saveIdentifiedThing(bitmap, result)
                _isCurrentSaved.value = true
                onSaved()
            }
        }
    }

    fun toggleFavorite(id: Long, currentStatus: Boolean) {
        viewModelScope.launch {
            repository.toggleFavorite(id, currentStatus)
            // Update detail modal if opened
            _selectedDetailItem.value?.let { current ->
                if (current.id == id) {
                    _selectedDetailItem.value = current.copy(isFavorite = !currentStatus)
                }
            }
        }
    }

    fun deleteThing(thing: ThingEntity) {
        viewModelScope.launch {
            repository.deleteThing(thing)
            if (_selectedDetailItem.value?.id == thing.id) {
                _selectedDetailItem.value = null
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }
}
