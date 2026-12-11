package com.veloraspa.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.veloraspa.app.data.local.ServiceEntity
import com.veloraspa.app.data.repository.ServiceRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val activeServices: List<ServiceEntity> = emptyList()
)

class HomeViewModel(
    serviceRepository: ServiceRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> =
        serviceRepository.activeServices
            .map { services -> HomeUiState(activeServices = services) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = HomeUiState()
            )

    class Factory(
        private val serviceRepository: ServiceRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
                return HomeViewModel(serviceRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}