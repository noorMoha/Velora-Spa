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
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ServiceDetailsUiState(
    val isLoading: Boolean = true,
    val service: ServiceEntity? = null,
    val isFavorite: Boolean = false,
    val errorMessage: String? = null
)

class ServiceDetailsViewModel(
    private val serviceId: String,
    private val userId: Int,
    private val serviceRepository: ServiceRepository,
    private val favoriteRepository: FavoriteRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(ServiceDetailsUiState())
    val uiState: StateFlow<ServiceDetailsUiState> = _uiState.asStateFlow()

    init {
        loadServiceDetails()
        observeFavoriteState()
    }

    fun loadServiceDetails() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val foundService = serviceRepository.getServiceById(serviceId)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        service = foundService,
                        errorMessage = if (foundService == null) "Service not found" else null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Failed to load service details"
                    )
                }
            }
        }
    }

    private fun observeFavoriteState() {
        val numericId = serviceId.toIntOrNull() ?: return
        val favRepo = favoriteRepository ?: return
        if (userId <= 0) return

        viewModelScope.launch {
            favRepo.isFavorite(userId = userId, itemId = numericId, itemType = Favorite.TYPE_SERVICE)
                .collect { fav ->
                    _uiState.update { it.copy(isFavorite = fav) }
                }
        }
    }

    fun onToggleFavorite() {
        val numericId = serviceId.toIntOrNull()
        val favRepo = favoriteRepository
        if (numericId != null && favRepo != null && userId > 0) {
            viewModelScope.launch {
                favRepo.toggleFavorite(
                    userId = userId,
                    itemId = numericId,
                    itemType = Favorite.TYPE_SERVICE
                )
            }
        } else {
            _uiState.update { it.copy(isFavorite = !it.isFavorite) }
        }
    }

    class Factory(
        private val serviceId: String,
        private val userId: Int,
        private val serviceRepository: ServiceRepository,
        private val favoriteRepository: FavoriteRepository? = null
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ServiceDetailsViewModel::class.java)) {
                return ServiceDetailsViewModel(
                    serviceId = serviceId,
                    userId = userId,
                    serviceRepository = serviceRepository,
                    favoriteRepository = favoriteRepository
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}