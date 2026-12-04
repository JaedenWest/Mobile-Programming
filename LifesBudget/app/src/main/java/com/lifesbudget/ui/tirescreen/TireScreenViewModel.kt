package com.lifesbudget.ui.tirescreen
//Jaeden West

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifesbudget.data.local.MaintenanceRepository
import com.lifesbudget.data.local.ServiceRecordRepository
import com.lifesbudget.data.local.VehicleRepository
import com.lifesbudget.domain.ItemStatus
import com.lifesbudget.domain.MaintenanceSchedule
import com.lifesbudget.domain.MaintenanceStatus
import com.lifesbudget.domain.ServiceRecord
import com.lifesbudget.domain.Vehicle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReplaceTiresForm(
    val showDialog: Boolean = false,
    val miles: String = "",
    val cost: String = "",
    val errorMessage: String? = null
)

data class TireUiState(
    val vehicle: Vehicle? = null,
    val tires: List<ItemStatus> = emptyList(),
    val records: List<ServiceRecord> = emptyList(),
    val selectedIds: Set<Int> = emptySet(),
    val form: ReplaceTiresForm = ReplaceTiresForm()
)

@HiltViewModel
class TireScreenViewModel @Inject constructor(
    private val vehicleRepository: VehicleRepository,
    private val maintenanceRepository: MaintenanceRepository,
    private val serviceRecordRepository: ServiceRecordRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val vehicleId: Int = checkNotNull(savedStateHandle["vehicleId"])

    private val _selectedIds = MutableStateFlow<Set<Int>>(emptySet())
    private val _form = MutableStateFlow(ReplaceTiresForm())
//watches the car, its job, its tire history, the selected tires, and the pop-up only tire jobs are kept
    val uiState: StateFlow<TireUiState> = combine(
        vehicleRepository.getVehicleFlow(vehicleId),
        maintenanceRepository.getItemsForVehicle(vehicleId),
        serviceRecordRepository.getTireRecordsForVehicle(vehicleId),
        _selectedIds,
        _form
    ) { vehicle, items, records, selectedIds, form ->
        val tires = if (vehicle == null) {
            emptyList()
        } else {
            val currentMiles = MaintenanceStatus.estimatedMiles(vehicle)
            items.filter { MaintenanceSchedule.isTire(it.name) }
                .map { MaintenanceStatus.statusFor(it, currentMiles) }
        }
        TireUiState(vehicle, tires, records, selectedIds, form)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TireUiState()
    )

    fun onTireClicked(itemId: Int) {
        _selectedIds.update { if (itemId in it) it - itemId else it + itemId }
    }

    fun onReplaceClicked() {
        val vehicle = uiState.value.vehicle ?: return
        if (_selectedIds.value.isEmpty()) return
        _form.value = ReplaceTiresForm(
            showDialog = true,
            miles = MaintenanceStatus.estimatedMiles(vehicle).toString()
        )
    }

    fun onMilesChanged(value: String) {
        _form.update { it.copy(miles = value, errorMessage = null) }
    }

    fun onCostChanged(value: String) {
        _form.update { it.copy(cost = value, errorMessage = null) }
    }

    fun onDismissDialog() {
        _form.value = ReplaceTiresForm()
    }

    fun saveReplace() {
        val form = _form.value
        val miles = form.miles.toIntOrNull()
        val cost = form.cost.toDoubleOrNull()

        if (miles == null || miles < 0) {
            _form.update { it.copy(errorMessage = "Enter the miles when they were replaced.") }
            return
        }
        if (form.cost.isNotBlank() && cost == null) {
            _form.update { it.copy(errorMessage = "Cost must be a number, like 120.00") }
            return
        }

        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val vehicle = vehicleRepository.getVehicleById(vehicleId) ?: return@launch
//each tire gets its own history
            for (itemId in _selectedIds.value) {
                val item = maintenanceRepository.getItemById(itemId) ?: continue
                serviceRecordRepository.insertRecord(
                    ServiceRecord(itemId = itemId, miles = miles, date = now, cost = cost)
                )
                maintenanceRepository.updateItem(
                    item.copy(lastDoneMiles = miles, lastDoneDate = now, lastNotifiedStatus = null)
                )
            }

            if (miles > vehicle.odometer) {
                vehicleRepository.updateVehicle(vehicle.copy(odometer = miles, odometerDate = now))
            }

            _selectedIds.value = emptySet()
            _form.value = ReplaceTiresForm()
        }
    }
}