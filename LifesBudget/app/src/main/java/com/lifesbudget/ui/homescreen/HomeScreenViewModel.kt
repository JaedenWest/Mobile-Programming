package com.lifesbudget.ui.homescreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifesbudget.data.auth.AuthRepository
import com.lifesbudget.data.local.VehicleRepository
import com.lifesbudget.domain.Vehicle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeScreenViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val vehicleRepository: VehicleRepository
) : ViewModel() {

    // The logged in user's vehicles
    // every time the user id changes, switch to THAT user's list.
    // Logged out (null) -> empty list.
    val vehicles: StateFlow<List<Vehicle>> = authRepository.currentUserId
        .flatMapLatest { userId ->
            if (userId != null) {
                vehicleRepository.getVehiclesByUser(userId)
            } else {
                flowOf(emptyList())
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
