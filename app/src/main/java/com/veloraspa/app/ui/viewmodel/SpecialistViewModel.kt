package com.veloraspa.app.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.veloraspa.app.data.local.Specialist
import com.veloraspa.app.data.local.VeloraDatabase
import com.veloraspa.app.data.repository.SpecialistRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SpecialistsUiState(
    val isLoading: Boolean = true,
    val specialists: List<Specialist> = emptyList(),
    val searchQuery: String = "",
    val message: String? = null
)

class SpecialistViewModel(
    private val repository: SpecialistRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SpecialistsUiState())
    val uiState: StateFlow<SpecialistsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
            repository.allSpecialists.collect { specialists ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        specialists = specialists
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onAddSpecialist(
        name: String,
        specialty: String,
        schedule: String,
        isActive: Boolean
    ) {
        viewModelScope.launch {
            repository.add(
                name = name,
                specialty = specialty,
                schedule = schedule,
                isActive = isActive
            )
            _uiState.update { it.copy(message = "$name added") }
        }
    }

    fun onEditSpecialist(
        specialist: Specialist,
        name: String,
        specialty: String,
        schedule: String,
        isActive: Boolean
    ) {
        viewModelScope.launch {
            repository.update(
                specialist.copy(
                    name = name,
                    specialty = specialty,
                    schedule = schedule,
                    isActive = isActive
                )
            )
            _uiState.update { it.copy(message = "$name updated") }
        }
    }

    fun onUpdateSchedule(specialist: Specialist, newSchedule: String) {
        viewModelScope.launch {
            repository.update(specialist.copy(schedule = newSchedule))
            _uiState.update { it.copy(message = "Schedule updated for ${specialist.name}") }
        }
    }

    fun onToggleStatus(specialist: Specialist) {
        viewModelScope.launch {
            val newStatus = !specialist.isActive
            repository.update(specialist.copy(isActive = newStatus))
            val statusLabel = if (newStatus) "Active" else "Away"
            _uiState.update { it.copy(message = "${specialist.name} is now $statusLabel") }
        }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(message = null) }
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val db = VeloraDatabase.getDatabase(context)
                    val repository = SpecialistRepository(db.specialistDao())
                    return SpecialistViewModel(repository) as T
                }
            }
    }
}