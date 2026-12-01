package com.lifesbudget.ui.addmaintenancescreen
//Jaeden West
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifesbudget.data.local.MaintenanceRepository
import com.lifesbudget.data.local.ServiceRecordRepository
import com.lifesbudget.data.local.VehicleRepository
import com.lifesbudget.domain.BodyType
import com.lifesbudget.domain.MaintenanceItem
import com.lifesbudget.domain.MaintenanceSchedule
import com.lifesbudget.domain.MaintenanceStatus
import com.lifesbudget.domain.ServiceRecord
import com.lifesbudget.domain.Vehicle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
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
    val errorMessage: String? = null,
    val cost: String = "",
    val existingJobs: List<MaintenanceItem> = emptyList()
)

@HiltViewModel
class AddMaintenanceScreenViewModel @Inject constructor(
    private val maintenanceRepository: MaintenanceRepository,
    private val vehicleRepository: VehicleRepository,
    private val serviceRecordRepository: ServiceRecordRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    //which vehicle is this job for
    private val vehicleId: Int = checkNotNull(savedStateHandle["vehicleId"])

    private val _uiState = MutableStateFlow(AddMaintenanceUiState())
    val uiState: StateFlow<AddMaintenanceUiState> = _uiState.asStateFlow()

    private var vehicle: Vehicle? = null


    //runs after viewmodel is created
    //load the vehicle
    init {
        viewModelScope.launch {
            vehicle = vehicleRepository.getVehicleById(vehicleId)
            val vehicle = vehicle
            if (vehicle != null) {
                _uiState.update {
                    it.copy(
                        vehicleName = "${vehicle.year} ${vehicle.make} ${vehicle.model}",
                        bodyType = BodyType.fromName(vehicle.bodyType),
                        lastDoneMiles = MaintenanceStatus.estimatedMiles(vehicle).toString()
                    )
                }
            }

            //the jobs this car already has
            val jobs = maintenanceRepository.getItemsForVehicle(vehicleId).first()
            _uiState.update { it.copy(existingJobs = jobs) }
        }
    }

    private fun findExisting(name: String): MaintenanceItem? {
        return _uiState.value.existingJobs.find { it.name.equals(name.trim(), ignoreCase = true) }
    }

    private fun estimatedMilesText(date: Long): String? {
        return vehicle?.let {
            MaintenanceStatus.estimatedMiles(it, now = date).coerceAtLeast(0).toString()
        }
    }

    fun onJobNameChanged(value: String) {
        //this is the maintenance job that we will be adjusting info for
        val existing = findExisting(value)
        val default = MaintenanceSchedule.findDefault(_uiState.value.bodyType, value)
        _uiState.update {
            if (existing != null) {
                it.copy(
                    jobName = value,
                    intervalMiles = existing.intervalMiles,
                    intervalMonths = existing.intervalMonths,
                    lastDoneMiles = estimatedMilesText(it.lastDoneDate) ?: it.lastDoneMiles,
                    errorMessage = null
                )
            } else {
                it.copy(
                    jobName = value,
                    intervalMiles = default?.intervalMiles ?: it.intervalMiles,
                    intervalMonths = default?.intervalMonths ?: it.intervalMonths,
                    lastDoneMiles = estimatedMilesText(it.lastDoneDate) ?: it.lastDoneMiles,
                    errorMessage = null
                )
            }
        }
    }

    fun onCostChanged(value: String) {
        _uiState.update { it.copy(cost = value, errorMessage = null) }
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
        val estimate = vehicle?.let {
            MaintenanceStatus.estimatedMiles(it, now = value).coerceAtLeast(0)
        }
        _uiState.update {
            it.copy(
                lastDoneDate = value,
                lastDoneMiles = estimate?.toString() ?: it.lastDoneMiles,
                errorMessage = null
            )
        }
    }

    fun saveMaintenance(onSaved: () -> Unit) {
        val state = _uiState.value

        val name = if (state.jobName == CUSTOM_JOB) state.customName.trim() else state.jobName
        val lastDoneMiles = state.lastDoneMiles.toIntOrNull()
        val cost = state.cost.toDoubleOrNull()

        val error = when {
            name.isBlank() -> "Pick a job (or type a custom name)."
            state.intervalMiles == null && state.intervalMonths == null ->
                "Pick how often: miles, months, or both."

            lastDoneMiles == null || lastDoneMiles < 0 -> "Enter the miles when it was last serviced"
            state.cost.isNotBlank() && cost == null -> "Cost must be a number, like 20.00"
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(errorMessage = error) }
            return
        }
        val miles = lastDoneMiles!!

        viewModelScope.launch {
            val existing = findExisting(name)

            if (existing != null) {
                serviceRecordRepository.insertRecord(
                    ServiceRecord(
                        itemId = existing.id,
                        miles = miles,
                        date = state.lastDoneDate,
                        cost = cost
                    )
                )
                val newest = serviceRecordRepository.getRecordsForItem(existing.id).first()
                    .maxByOrNull { it.date }
                maintenanceRepository.updateItem(
                    existing.copy(
                        intervalMiles = state.intervalMiles,
                        intervalMonths = state.intervalMonths,
                        lastDoneMiles = newest?.miles ?: miles,
                        lastDoneDate = newest?.date ?: state.lastDoneDate
                    )
                )
            } else {
                val newItemId = maintenanceRepository.insertItem(
                    MaintenanceItem(
                        vehicleId = vehicleId,
                        name = name,
                        intervalMiles = state.intervalMiles,
                        intervalMonths = state.intervalMonths,
                        lastDoneMiles = miles,
                        lastDoneDate = state.lastDoneDate
                    )
                ).toInt()
                serviceRecordRepository.insertRecord(
                    ServiceRecord(
                        itemId = newItemId,
                        miles = miles,
                        date = state.lastDoneDate,
                        cost = cost
                    )
                )
            }

            val vehicle = vehicleRepository.getVehicleById(vehicleId)
            if (vehicle != null && miles > vehicle.odometer) {
                vehicleRepository.updateVehicle(
                    vehicle.copy(odometer = miles, odometerDate = state.lastDoneDate)
                )
            }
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


