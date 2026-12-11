package com.veloraspa.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.veloraspa.app.data.local.Favorite
import com.veloraspa.app.data.local.ServiceEntity
import com.veloraspa.app.data.repository.FavoriteRepository
import com.veloraspa.app.data.repository.ServiceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BrowseServicesUiState(
    val isLoading: Boolean = true,
    val services: List<ServiceEntity> = emptyList(),
    val filteredServices: List<ServiceEntity> = emptyList(),
    val categories: List<String> = listOf("All"),
    val selectedCategory: String = "All",
    val searchQuery: String = "",
    val bookmarkedServiceIds: Set<String> = emptySet(),
    val errorMessage: String? = null
)

class BrowseServicesViewModel(
    private val userId: Int,
    private val serviceRepository: ServiceRepository,
    private val favoriteRepository: FavoriteRepository? = null
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow("All")
    private val _localBookmarks = MutableStateFlow<Set<String>>(emptySet())

    private val _uiState = MutableStateFlow(BrowseServicesUiState())
    val uiState: StateFlow<BrowseServicesUiState> = _uiState.asStateFlow()

    init {
        observeServicesAndFilters()
    }

    private fun observeServicesAndFilters() {
        val favoritesFlow = if (favoriteRepository != null && userId > 0) {
            favoriteRepository.getFavoriteServices(userId)
                .catch { emit(emptyList()) }
        } else {
            flowOf(emptyList())
        }

        viewModelScope.launch {
            combine(
                serviceRepository.activeServices,
                _searchQuery,
                _selectedCategory,
                favoritesFlow,
                _localBookmarks
            ) { activeServices, query, category, dbFavorites, localIds ->
                val categoriesList = listOf("All") + activeServices
                    .map { it.category.trim() }
                    .filter { it.isNotBlank() }
                    .distinct()

                val effectiveCategory = if (category in categoriesList) category else "All"
                if (effectiveCategory != category) {
                    _selectedCategory.value = effectiveCategory
                }

                val filtered = activeServices.filter { service ->
                    val matchesCategory = effectiveCategory == "All" ||
                            service.category.equals(effectiveCategory, ignoreCase = true)

                    val trimmedQuery = query.trim()
                    val matchesQuery = trimmedQuery.isEmpty() ||
                            service.name.contains(trimmedQuery, ignoreCase = true) ||
                            service.description.contains(trimmedQuery, ignoreCase = true) ||
                            service.category.contains(trimmedQuery, ignoreCase = true)

                    matchesCategory && matchesQuery
                }

                val bookmarkedIds = if (favoriteRepository != null && userId > 0) {
                    dbFavorites.map { it.itemId.toString() }.toSet()
                } else {
                    localIds
                }

                BrowseServicesUiState(
                    isLoading = false,
                    services = activeServices,
                    filteredServices = filtered,
                    categories = categoriesList,
                    selectedCategory = effectiveCategory,
                    searchQuery = query,
                    bookmarkedServiceIds = bookmarkedIds,
                    errorMessage = null
                )
            }
                .catch { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.localizedMessage ?: "Failed to load services"
                        )
                    }
                }
                .collect { newState ->
                    _uiState.value = newState
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onClearSearch() {
        _searchQuery.value = ""
    }

    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
    }

    fun onToggleBookmark(serviceId: String) {
        val numericId = serviceId.toIntOrNull()
        val favRepo = favoriteRepository

        if (numericId != null && favRepo != null && userId > 0) {
            viewModelScope.launch {
                try {
                    favRepo.toggleFavorite(
                        userId = userId,
                        itemId = numericId,
                        itemType = Favorite.TYPE_SERVICE
                    )
                } catch (e: Exception) {
                    _uiState.update {
                        it.copy(errorMessage = e.localizedMessage ?: "Failed to update bookmark")
                    }
                }
            }
        } else {
            _localBookmarks.update { current ->
                if (serviceId in current) current - serviceId else current + serviceId
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    class Factory(
        private val userId: Int,
        private val serviceRepository: ServiceRepository,
        private val favoriteRepository: FavoriteRepository? = null
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(BrowseServicesViewModel::class.java)) {
                return BrowseServicesViewModel(
                    userId = userId,
                    serviceRepository = serviceRepository,
                    favoriteRepository = favoriteRepository
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
