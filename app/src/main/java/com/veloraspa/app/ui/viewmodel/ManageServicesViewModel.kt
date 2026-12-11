package com.veloraspa.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.veloraspa.app.data.local.ServiceEntity
import com.veloraspa.app.data.repository.ServiceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ManageServicesUiState(
    val isLoading: Boolean = true,
    val services: List<ServiceEntity> = emptyList(),
    val searchQuery: String = "",
    val isProcessing: Boolean = false,
    val errorMessage: String? = null
) {
    val filteredServices: List<ServiceEntity>
        get() {
            val trimmed = searchQuery.trim()
            if (trimmed.isEmpty()) return services
            return services.filter { service ->
                service.name.contains(trimmed, ignoreCase = true) ||
                        service.category.contains(trimmed, ignoreCase = true) ||
                        service.description.contains(trimmed, ignoreCase = true)
            }
        }
}

class ManageServicesViewModel(
    private val serviceRepository: ServiceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ManageServicesUiState())
    val uiState: StateFlow<ManageServicesUiState> = _uiState.asStateFlow()

    init {
        observeServices()
    }

    private fun observeServices() {
        viewModelScope.launch {
            serviceRepository.allServices
                .catch { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.localizedMessage ?: "Failed to load services"
                        )
                    }
                }
                .collect { list ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            services = list,
                            errorMessage = null
                        )
                    }
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onToggleServiceActive(service: ServiceEntity, isActive: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true, errorMessage = null) }
            try {
                serviceRepository.setServiceActiveStatus(
                    serviceId = service.id,
                    isActive = isActive
                )
                _uiState.update { it.copy(isProcessing = false) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isProcessing = false,
                        errorMessage = e.localizedMessage ?: "Failed to update service status"
                    )
                }
            }
        }
    }

    fun onDeleteService(service: ServiceEntity) {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true, errorMessage = null) }
            try {
                serviceRepository.deleteService(service)
                _uiState.update { it.copy(isProcessing = false) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isProcessing = false,
                        errorMessage = e.localizedMessage ?: "Failed to delete service"
                    )
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    class Factory(
        private val serviceRepository: ServiceRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ManageServicesViewModel::class.java)) {
                return ManageServicesViewModel(serviceRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}