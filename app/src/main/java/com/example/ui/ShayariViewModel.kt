package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.PreferencesRepository
import com.example.data.Shayari
import com.example.data.ShayariRepository
import com.example.data.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class AppTab {
    DIWAN,
    FAVORITES,
    FINALE
}

sealed interface ShayariUiState {
    data object Loading : ShayariUiState
    data class Error(val message: String) : ShayariUiState
    data class Success(
        val allShayari: List<Shayari>,
        val filteredShayari: List<Shayari>,
        val favoriteShayari: List<Shayari>,
        val finaleShayari: Shayari?,
        val categories: List<String>,
        val categoryCounts: Map<String, Int>,
        val selectedCategory: String,
        val searchQuery: String,
        val favoriteIds: Set<Int>,
        val lastReadId: Int,
        val activeTab: AppTab,
        val themeMode: ThemeMode,
        val fontScale: Float,
        val readerStartId: Int?,
        val showJumpDialog: Boolean
    ) : ShayariUiState
}

class ShayariViewModel(
    private val repository: ShayariRepository,
    private val preferences: PreferencesRepository
) : ViewModel() {

    private val allShayariFlow = MutableStateFlow<List<Shayari>>(emptyList())
    private val loadErrorFlow = MutableStateFlow<String?>(null)
    private val isLoadingFlow = MutableStateFlow(true)
    private val selectedCategoryFlow = MutableStateFlow(Shayari.ALL_CATEGORY)
    private val searchQueryFlow = MutableStateFlow("")
    private val activeTabFlow = MutableStateFlow(AppTab.DIWAN)
    private val readerStartIdFlow = MutableStateFlow<Int?>(null)
    private val showJumpDialogFlow = MutableStateFlow(false)

    private val filterParamsFlow = combine(
        selectedCategoryFlow,
        searchQueryFlow,
        activeTabFlow,
        readerStartIdFlow,
        showJumpDialogFlow
    ) { category, query, tab, readerId, showJump ->
        FilterParams(category, query, tab, readerId, showJump)
    }

    private val prefParamsFlow = combine(
        preferences.favoriteIds,
        preferences.lastReadId,
        preferences.themeMode,
        preferences.fontScale
    ) { favIds, lastId, theme, fontScale ->
        PrefParams(favIds, lastId, theme, fontScale)
    }

    val uiState: StateFlow<ShayariUiState> = combine(
        allShayariFlow,
        isLoadingFlow,
        loadErrorFlow,
        filterParamsFlow,
        prefParamsFlow
    ) { all, loading, error, filter, prefs ->
        if (error != null) {
            ShayariUiState.Error(error)
        } else if (loading) {
            ShayariUiState.Loading
        } else {
            val trimmedQuery = filter.query.trim()
            val categories = buildList {
                add(Shayari.ALL_CATEGORY)
                addAll(all.map { it.category }.distinct())
            }
            val categoryCounts = buildMap {
                put(Shayari.ALL_CATEGORY, all.size)
                all.groupingBy { it.category }.eachCount().forEach { (cat, count) ->
                    put(cat, count)
                }
            }
            val filtered = all.filter { shayari ->
                val matchesCategory = filter.category == Shayari.ALL_CATEGORY ||
                    shayari.category == filter.category
                val matchesQuery = trimmedQuery.isEmpty() ||
                    shayari.text.contains(trimmedQuery, ignoreCase = true) ||
                    shayari.poet.contains(trimmedQuery, ignoreCase = true) ||
                    shayari.category.contains(trimmedQuery, ignoreCase = true) ||
                    shayari.id.toString() == trimmedQuery
                matchesCategory && matchesQuery
            }
            val favorites = all.filter { prefs.favoriteIds.contains(it.id) }
            val finale = all.lastOrNull()

            ShayariUiState.Success(
                allShayari = all,
                filteredShayari = filtered,
                favoriteShayari = favorites,
                finaleShayari = finale,
                categories = categories,
                categoryCounts = categoryCounts,
                selectedCategory = filter.category,
                searchQuery = filter.query,
                favoriteIds = prefs.favoriteIds,
                lastReadId = prefs.lastReadId,
                activeTab = filter.tab,
                themeMode = prefs.themeMode,
                fontScale = prefs.fontScale,
                readerStartId = filter.readerStartId,
                showJumpDialog = filter.showJump
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ShayariUiState.Loading
    )

    init {
        loadShayari()
    }

    fun loadShayari() {
        viewModelScope.launch {
            isLoadingFlow.value = true
            loadErrorFlow.value = null
            try {
                allShayariFlow.value = repository.getAllShayari()
                isLoadingFlow.value = false
            } catch (e: Exception) {
                loadErrorFlow.value = e.message ?: "شاعری لوڈ کرنے میں خرابی پیش آئی"
                isLoadingFlow.value = false
            }
        }
    }

    fun selectTab(tab: AppTab) {
        activeTabFlow.value = tab
    }

    fun selectCategory(category: String) {
        selectedCategoryFlow.value = category
    }

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun openReader(shayariId: Int) {
        readerStartIdFlow.value = shayariId.coerceIn(1, Shayari.TOTAL_SHAYARI_COUNT)
        viewModelScope.launch {
            preferences.setLastReadId(shayariId)
        }
    }

    fun openRandomShayari() {
        val total = allShayariFlow.value.size
        if (total > 0) {
            val randomId = allShayariFlow.value[Random.nextInt(total)].id
            openReader(randomId)
        }
    }

    fun openQamarZamanFinale() {
        val finaleId = allShayariFlow.value.lastOrNull()?.id ?: Shayari.TOTAL_SHAYARI_COUNT
        openReader(finaleId)
    }

    fun closeReader() {
        readerStartIdFlow.value = null
    }

    fun onReaderPageChanged(shayariId: Int) {
        viewModelScope.launch {
            preferences.setLastReadId(shayariId)
        }
    }

    fun toggleFavorite(shayariId: Int) {
        viewModelScope.launch {
            preferences.toggleFavorite(shayariId)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            preferences.setThemeMode(mode)
        }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch {
            preferences.setFontScale(scale)
        }
    }

    fun setShowJumpDialog(show: Boolean) {
        showJumpDialogFlow.value = show
    }

    private data class FilterParams(
        val category: String,
        val query: String,
        val tab: AppTab,
        val readerStartId: Int?,
        val showJump: Boolean
    )

    private data class PrefParams(
        val favoriteIds: Set<Int>,
        val lastReadId: Int,
        val themeMode: ThemeMode,
        val fontScale: Float
    )
}

class ShayariViewModelFactory(
    private val repository: ShayariRepository,
    private val preferences: PreferencesRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ShayariViewModel::class.java)) {
            return ShayariViewModel(repository, preferences) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
