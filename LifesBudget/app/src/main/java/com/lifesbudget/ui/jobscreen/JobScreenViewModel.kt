package com.lifesbudget.ui.jobscreen

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifesbudget.data.local.MaintenanceRepository
import com.lifesbudget.data.local.ServiceRecordRepository
import com.lifesbudget.data.local.VehicleRepository
import com.lifesbudget.domain.ItemStatus
import com.lifesbudget.domain.MaintenanceStatus
import com.lifesbudget.domain.ServiceRecord
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


data class MarkDoneForm(
    val showDialog: Boolean = false,
    val miles: String = "",
    val cost: String = "",
    val errorMessage: String? = null
)

//everything the job screen shows
data class JobUiState(
    val itemStatus: ItemStatus? = null,
    val records: List<ServiceRecord> = emptyList(),  //history, newest first
    val form: MarkDoneForm = MarkDoneForm()
)

@HiltViewModel
class JobScreenViewModel @Inject constructor(
    private val maintenanceRepository: MaintenanceRepository,
    private val serviceRecordRepository: ServiceRecordRepository,
    private val vehicleRepository: VehicleRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val vehicleId: Int = checkNotNull(savedStateHandle["vehicleId"])
    private val itemId: Int = checkNotNull(savedStateHandle["itemId"])

    private val _form = MutableStateFlow(MarkDoneForm())

    //watch the car, the job, its history and the pop-up; rebuild the screen when any change
    val uiState: StateFlow<JobUiState> = combine(
        vehicleRepository.getVehicleFlow(vehicleId),
        maintenanceRepository.getItemFlow(itemId),
        serviceRecordRepository.getRecordsForItem(itemId),
        _form
    ) { vehicle, item, records, form ->
        val itemStatus = if (vehicle != null && item != null) {
            MaintenanceStatus.statusFor(item, MaintenanceStatus.estimatedMiles(vehicle))
        } else null
        JobUiState(itemStatus = itemStatus, records = records, form = form)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = JobUiState()
    )



    //open it, with the miles prefilled to the car's estimate
    fun onMarkDoneClicked() {
        viewModelScope.launch {
            val vehicle = vehicleRepository.getVehicleById(vehicleId) ?: return@launch
            _form.value = MarkDoneForm(
                showDialog = true,
                miles = MaintenanceStatus.estimatedMiles(vehicle).toString()
            )
        }
    }

    fun onDismissDialog() {
        _form.value = MarkDoneForm()
    }

    fun onMilesChanged(value: String) {
        _form.update { it.copy(miles = value, errorMessage = null) }
    }

    fun onCostChanged(value: String) {
        _form.update { it.copy(cost = value, errorMessage = null) }
    }

    //save: add history, update the job, and update the car if these miles are newer
    fun saveMarkDone() {
        val form = _form.value
        val miles = form.miles.toIntOrNull()
        val cost = form.cost.toDoubleOrNull()   //blank or not a number -> null (cost is optional)

        if (miles == null || miles < 0) {
            _form.update { it.copy(errorMessage = "Enter the miles when it was done.") }
            return
        }
        if (form.cost.isNotBlank() && cost == null) {
            _form.update { it.copy(errorMessage = "Cost must be a number, like 45.99") }
            return
        }

        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val item = maintenanceRepository.getItemById(itemId) ?: return@launch
            val vehicle = vehicleRepository.getVehicleById(vehicleId) ?: return@launch

            // history: one new row for this service
            serviceRecordRepository.insertRecord(
                ServiceRecord(itemId = itemId, miles = miles, date = now, cost = cost)
            )

            // the job: its countdown restarts from this service
            maintenanceRepository.updateItem(
                item.copy(lastDoneMiles = miles, lastDoneDate = now)
            )

            // the car: these miles are a real reading, so use them if they're newer
            if (miles > vehicle.odometer) {
                vehicleRepository.updateVehicle(
                    vehicle.copy(odometer = miles, odometerDate = now)
                )
            }

            _form.value = MarkDoneForm()
        }
    }
}