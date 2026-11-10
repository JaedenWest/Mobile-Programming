package com.lifesbudget.ui.addvehiclescreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifesbudget.data.auth.AuthRepository
import com.lifesbudget.data.local.VehicleRepository
import com.lifesbudget.domain.BodyType
import com.lifesbudget.domain.Vehicle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddVehicleUiState(
    val year: String = "",
    val make: String = "",
    val model: String = "",
    val bodyType: BodyType = BodyType.SEDAN,
    val odometer: String = "",
    val milesPerMonth: String = "",
    val errorMessage: String? = null
)

@HiltViewModel
class AddVehicleScreenViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val vehicleRepository: VehicleRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddVehicleUiState())
    val uiState: StateFlow<AddVehicleUiState> = _uiState.asStateFlow()

    // one function per field; each also clears any old error message
    fun onYearChanged(value: String) {
        _uiState.update { it.copy(year = value, errorMessage = null) }
    }

    fun onMakeChanged(value: String) {
        _uiState.update { it.copy(make = value, errorMessage = null) }
    }

    fun onModelChanged(value: String) {
        _uiState.update { it.copy(model = value, errorMessage = null) }
    }

    fun onBodyTypeChanged(value: BodyType) {
        _uiState.update { it.copy(bodyType = value, errorMessage = null) }
    }

    fun onOdometerChanged(value: String) {
        _uiState.update { it.copy(odometer = value, errorMessage = null) }
    }

    fun onMilesPerMonthChanged(value: String) {
        _uiState.update { it.copy(milesPerMonth = value, errorMessage = null) }
    }

    /**
     * Checks the form, then saves the vehicle for the logged in user.
     * onSaved() is called afterwards so the screen can go back to home.
     */
    fun saveVehicle(onSaved: () -> Unit) {
        val state = _uiState.value

        // toIntOrNull() gives null instead of crashing when the text isn't a number
        val year = state.year.toIntOrNull()
        val odometer = state.odometer.toIntOrNull()
        val milesPerMonth = state.milesPerMonth.toIntOrNull()

        val error = when {
            year == null || year < 1950 || year > 2030 -> "Enter a year between 1950 and 2030."
            state.make.isBlank() -> "Enter the make (e.g. Toyota)."
            state.model.isBlank() -> "Enter the model (e.g. Camry)."
            odometer == null || odometer < 0 -> "Enter the current miles on the car."
            milesPerMonth == null || milesPerMonth <= 0 -> "Enter about how many miles you drive each month."
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(errorMessage = error) }
            return
        }

        viewModelScope.launch {
            // who is logged in? (if nobody, don't save)
            val userId = authRepository.getCurrentUserId() ?: return@launch

            vehicleRepository.insertVehicle(
                Vehicle(
                    userId = userId,
                    year = year!!,
                    make = state.make.trim(),
                    model = state.model.trim(),
                    bodyType = state.bodyType.name,
                    odometer = odometer!!,
                    odometerDate = System.currentTimeMillis(),
                    milesPerMonth = milesPerMonth!!
                )
            )
            onSaved()
        }
    }
}
