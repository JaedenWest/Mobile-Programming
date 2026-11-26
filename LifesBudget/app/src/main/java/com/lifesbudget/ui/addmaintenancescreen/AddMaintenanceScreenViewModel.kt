package com.lifesbudget.ui.addmaintenancescreen

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifesbudget.data.local.MaintenanceRepository
import com.lifesbudget.data.local.VehicleRepository
import com.lifesbudget.domain.BodyType
import com.lifesbudget.domain.MaintenanceItem
import com.lifesbudget.domain.MaintenanceSchedule
import com.lifesbudget.domain.MaintenanceStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

const val CUSTOM_JOB = "Custom"

data class AddMaintenanceUiState(
    val vehicleName: String = "",
    val bodyType: BodyType = BodyType.SEDAN,
    val jobName: String = "",
    val customName: String = "",
    val intervalMiles: Int? = null,
    val intervalMonths: Int? = null,
    val lastDoneMiles: String = "",
    val lastDoneDate: Long = System.currentTimeMillis(), //starts as today
    val errorMessage: String? = null
)

@HiltViewModel
class AddMaintenanceScreenViewModel @Inject constructor(
    private val maintenanceRepository: MaintenanceRepository,
    private val vehicleRepository: VehicleRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    //which vehicle is this job for
    private val vehicleId: Int = checkNotNull(savedStateHandle["vehicleId"])

    private val _uiState = MutableStateFlow(AddMaintenanceUiState())
    val uiState: StateFlow<AddMaintenanceUiState> = _uiState.asStateFlow()


    //runs after viewmodel is created
    //load the vehicle
    init {
        viewModelScope.launch {
            val vehicle = vehicleRepository.getVehicleById(vehicleId)
            if (vehicle != null) {
                _uiState.update {
                    it.copy(
                        vehicleName = "${vehicle.year} ${vehicle.make} ${vehicle.model}",
                        bodyType = BodyType.fromName(vehicle.bodyType),
                        lastDoneMiles = MaintenanceStatus.estimatedMiles(vehicle).toString()
                    )
                }
            }
        }
    }

    fun onJobNameChanged(value: String) {
        //this is the maintenance job that we will be adjusting info for
        val default = MaintenanceSchedule.findDefault(_uiState.value.bodyType, value)
        _uiState.update {
            it.copy(
                jobName = value,
                intervalMiles = default?.intervalMiles ?: it.intervalMiles,
                intervalMonths = default?.intervalMonths ?: it.intervalMonths,
                errorMessage = null
            )
        }
    }

    fun onCustomNameChanged(value: String) {
        _uiState.update { it.copy(customName = value, errorMessage = null) }
    }

    fun onIntervalMilesChanged(label: String) {
        //this is after how many miles should this service be changed
        _uiState.update {
            it.copy(
                intervalMiles = label.filter { c -> c.isDigit() }.toIntOrNull(),
                errorMessage = null
            )
        }
    }

    fun onIntervalMonthsChanged(label: String) {
        //this is how many months this service should be changed
        _uiState.update {
            it.copy(
                intervalMonths = label.filter { c -> c.isDigit() }.toIntOrNull(),
                errorMessage = null
            )
        }
    }

    fun onLastDoneMilesChanged(value: String) {
        _uiState.update { it.copy(lastDoneMiles = value, errorMessage = null) }
    }

    fun onLastDoneDateChanged(value: Long) {
        _uiState.update { it.copy(lastDoneDate = value, errorMessage = null) }
    }

    fun saveMaintenance(onSaved: () -> Unit) {
        val state = _uiState.value

        val name = if (state.jobName == CUSTOM_JOB) state.customName.trim() else state.jobName
        val lastDoneMiles = state.lastDoneMiles.toIntOrNull()

        val error = when {
            name.isBlank() -> "Pick a job (or type a custom name)."
            state.intervalMiles == null && state.intervalMonths == null ->
                "Pick how often: miles, months, or both."
            lastDoneMiles == null || lastDoneMiles < 0 -> "Enter the miles when it was last serviced"
            else -> null
        }
        if(error != null) {
            _uiState.update {it.copy(errorMessage = error) }
            return
        }

        viewModelScope.launch {
            maintenanceRepository.insertItem(
                MaintenanceItem(
                    vehicleId = vehicleId,
                    name = name,
                    intervalMiles = state.intervalMiles,
                    intervalMonths = state.intervalMonths,
                    lastDoneMiles = lastDoneMiles!!,
                    lastDoneDate = state.lastDoneDate
                )
            )
            onSaved()
        }
    }
}
fun milesLabel(miles: Int?): String = if (miles == null) "None" else "%,d mi".format(miles)
fun monthsLabel(months: Int?): String = when (months) {
    null -> "None"
    1 -> "1 month"
    else -> "$months months"
}


