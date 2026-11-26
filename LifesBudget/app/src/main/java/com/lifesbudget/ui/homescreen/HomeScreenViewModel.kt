package com.lifesbudget.ui.homescreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifesbudget.data.auth.AuthRepository
import com.lifesbudget.data.local.MaintenanceRepository
import com.lifesbudget.domain.MaintenanceStatus
import com.lifesbudget.domain.VehicleWithStatus
import com.lifesbudget.data.local.VehicleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeScreenViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val vehicleRepository: VehicleRepository,
    private val maintenanceRepository: MaintenanceRepository

) : ViewModel() {

    // The logged in user's vehicles
    // every time the user id changes, switch to THAT user's list.
    // Logged out (null) -> empty list.
    val vehicles: StateFlow<List<VehicleWithStatus>> = authRepository.currentUserId
        .flatMapLatest { userId ->
            if (userId == null) {
                flowOf(emptyList())
            }
            else{
                combine(
                    vehicleRepository.getVehiclesByUser(userId),
                    maintenanceRepository.getItemsForUser(userId)
                ) { vehicles, jobs  ->
                    vehicles.map { vehicle ->
                        val currentMiles = MaintenanceStatus.estimatedMiles(vehicle)
                        val mostUrgent = jobs
                            .filter { it.vehicleId == vehicle.id }
                            .map { MaintenanceStatus.statusFor(it, currentMiles) }
                            .minByOrNull { it.fractionLeft }
                        VehicleWithStatus (vehicle, mostUrgent)
                    }
                        .sortedBy { it.mostUrgent?. fractionLeft ?: Double.MAX_VALUE }
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }
}
