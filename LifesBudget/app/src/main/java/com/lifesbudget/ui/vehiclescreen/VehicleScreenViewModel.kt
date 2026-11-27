package com.lifesbudget.ui.vehiclescreen

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifesbudget.data.local.MaintenanceRepository
import com.lifesbudget.data.local.VehicleRepository
import com.lifesbudget.domain.Vehicle
import com.lifesbudget.domain.ItemStatus
import com.lifesbudget.domain.MaintenanceStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

//shows one vehicle and its maintenance jobs
@HiltViewModel
class VehicleScreenViewModel @Inject constructor(
    private val vehicleRepository: VehicleRepository,
    maintenanceRepository: MaintenanceRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    //which vehicle, from the route "vehicle/{vehicleId}"
    //(not private: the Root needs it to open Add Maintenance for this vehicle)
    val vehicleId: Int = checkNotNull(savedStateHandle["vehicleId"])

    //the vehicle itself (null until it finishes loading)
    private val _vehicle = MutableStateFlow<Vehicle?>(null)
    val vehicle: StateFlow<Vehicle?> = _vehicle.asStateFlow()


    fun deleteVehicle(onDeleted: () -> Unit) {
        viewModelScope.launch{
            val vehicle = _vehicle.value ?: return@launch
            vehicleRepository.deleteVehicle(vehicle)
            onDeleted()
        }
    }
    //a Flow so the list updates by itself after a job is saved
    val items: StateFlow<List<ItemStatus>> = combine(
        _vehicle,
        maintenanceRepository.getItemsForVehicle(vehicleId)
    ) { vehicle, jobs ->
        if (vehicle == null) {
            emptyList()
        } else {
            val currentMiles = MaintenanceStatus.estimatedMiles(vehicle)
            jobs.map { MaintenanceStatus.statusFor(it, currentMiles) }
                .sortedBy { it.fractionLeft }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
        )

    //runs once: load the vehicle for the header
    init {
        viewModelScope.launch {
            _vehicle.value = vehicleRepository.getVehicleById(vehicleId)
        }
    }
}
