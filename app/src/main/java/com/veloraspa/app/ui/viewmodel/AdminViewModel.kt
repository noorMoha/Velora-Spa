package com.veloraspa.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.veloraspa.app.data.repository.DashboardRepository
import com.veloraspa.app.data.repository.DashboardStats
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class AdminViewModel(
    private val dashboardRepository: DashboardRepository
) : ViewModel() {

    val dashboardStats: StateFlow<DashboardStats> =
        dashboardRepository.getDashboardStats()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = DashboardStats()
            )

    class Factory(
        private val dashboardRepository: DashboardRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AdminViewModel::class.java)) {
                return AdminViewModel(dashboardRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}