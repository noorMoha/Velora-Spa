package com.veloraspa.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.veloraspa.app.data.local.ServiceEntity
import com.veloraspa.app.data.repository.ServiceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class EditAddServiceUiState(
    val serviceId: String? = null,
    val isEditMode: Boolean = false,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val name: String = "",
    val category: String = "",
    val priceText: String = "",
    val duration: String = "",
    val description: String = "",
    val isActive: Boolean = true,
    val isFeatured: Boolean = false,
    val selectedSpecialist: String = "Any Available Specialist",
    val errorMessage: String? = null
)

class EditAddServiceViewModel(
    private val serviceId: String?,
    private val serviceRepository: ServiceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        EditAddServiceUiState(
            serviceId = serviceId,
            isEditMode = !serviceId.isNullOrBlank(),
            isLoading = !serviceId.isNullOrBlank()
        )
    )
    val uiState: StateFlow<EditAddServiceUiState> = _uiState.asStateFlow()

    init {
        if (!serviceId.isNullOrBlank()) {
            loadService(serviceId)
        }
    }

    private fun loadService(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val existing = serviceRepository.getServiceById(id)
                if (existing != null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isEditMode = true,
                            serviceId = existing.id,
                            name = existing.name,
                            category = existing.category,
                            priceText = existing.price.toString(),
                            duration = existing.duration,
                            description = existing.description,
                            isActive = existing.isActive
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isEditMode = false,
                            serviceId = null
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage
                    )
                }
            }
        }
    }

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, errorMessage = null) }
    }

    fun onPriceChange(value: String) {
        _uiState.update { it.copy(priceText = value, errorMessage = null) }
    }

    fun onDurationChange(value: String) {
        _uiState.update { it.copy(duration = value, errorMessage = null) }
    }

    fun onCategoryChange(value: String) {
        _uiState.update { it.copy(category = value, errorMessage = null) }
    }

    fun onDescriptionChange(value: String) {
        _uiState.update { it.copy(description = value, errorMessage = null) }
    }

    fun onFeaturedChange(value: Boolean) {
        _uiState.update { it.copy(isFeatured = value) }
    }

    fun onActiveChange(value: Boolean) {
        _uiState.update { it.copy(isActive = value) }
    }

    fun onSpecialistChange(value: String) {
        _uiState.update { it.copy(selectedSpecialist = value) }
    }

    fun saveService() {
        val current = _uiState.value
        val trimmedName = current.name.trim()
        val trimmedCategory = current.category.trim()
        val trimmedDuration = current.duration.trim()
        val trimmedDescription = current.description.trim()
        val parsedPrice = current.priceText.trim().toDoubleOrNull()

        if (trimmedName.isBlank() || trimmedCategory.isBlank() || trimmedDuration.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please fill in all required fields.") }
            return
        }

        if (parsedPrice == null || parsedPrice <= 0.0) {
            _uiState.update { it.copy(errorMessage = "Please enter a valid price.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            try {
                val targetId = current.serviceId?.takeIf { it.isNotBlank() }
                    ?: UUID.randomUUID().toString()

                val entity = ServiceEntity(
                    id = targetId,
                    name = trimmedName,
                    category = trimmedCategory,
                    price = parsedPrice,
                    duration = trimmedDuration,
                    description = trimmedDescription,
                    isActive = current.isActive
                )

                if (current.isEditMode && !current.serviceId.isNullOrBlank()) {
                    serviceRepository.updateService(entity)
                } else {
                    serviceRepository.insertService(entity)
                }

                _uiState.update {
                    it.copy(
                        isSaving = false,
                        isSaved = true,
                        serviceId = targetId
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = e.localizedMessage
                    )
                }
            }
        }
    }

    fun consumeSavedEvent() {
        _uiState.update { it.copy(isSaved = false) }
    }

    class Factory(
        private val serviceId: String?,
        private val serviceRepository: ServiceRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(EditAddServiceViewModel::class.java)) {
                return EditAddServiceViewModel(serviceId, serviceRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}