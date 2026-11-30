package com.lifesbudget.ui.vehiclescreen
//Jaeden West
import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifesbudget.data.local.MaintenanceRepository
import com.lifesbudget.data.local.VehicleRepository
import com.lifesbudget.domain.ItemStatus
import com.lifesbudget.domain.MaintenanceStatus
import com.lifesbudget.domain.Vehicle
import com.lifesbudget.util.CheckInAlarm
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.roundToInt


data class CheckInForm(
    val showDialog: Boolean = false,
    val miles: String = "",
    val milesPerMonth: Float = 0f,      //the slider
    val actualPerMonth: Int? = null,    //what they really drove, worked out from the miles typed
    val errorMessage: String? = null
)

//shows one vehicle and its maintenance jobs
@HiltViewModel
class VehicleScreenViewModel @Inject constructor(
    private val vehicleRepository: VehicleRepository,
    maintenanceRepository: MaintenanceRepository,
    savedStateHandle: SavedStateHandle,
    @ApplicationContext private val context: Context
) : ViewModel() {

    //which vehicle, from the route "vehicle/{vehicleId}"
    //(not private: the Root needs it to open Add Maintenance for this vehicle)
    val vehicleId: Int = checkNotNull(savedStateHandle["vehicleId"])

    //the vehicle itself, watched from Room so it updates after any save (null until loaded)
    val vehicle: StateFlow<Vehicle?> = vehicleRepository.getVehicleFlow(vehicleId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    private val _checkIn = MutableStateFlow(CheckInForm())
    val checkIn: StateFlow<CheckInForm> = _checkIn.asStateFlow()


    fun deleteVehicle(onDeleted: () -> Unit) {
        viewModelScope.launch {
            val vehicle = vehicle.value ?: return@launch
            CheckInAlarm.cancel(context, vehicle.id)
            vehicleRepository.deleteVehicle(vehicle)
            onDeleted()
        }
    }

    fun confirmEstimate() {
        viewModelScope.launch {
            val vehicle = vehicle.value ?: return@launch
            vehicleRepository.updateVehicle(
                vehicle.copy(
                    odometer = MaintenanceStatus.estimatedMiles(vehicle),
                    odometerDate = System.currentTimeMillis(),
                    checkInDone = true
                )
            )
        }
    }

    fun onUpdateClicked() {
        val vehicle = vehicle.value ?: return
        _checkIn.value = CheckInForm(
            showDialog = true,
            miles = MaintenanceStatus.estimatedMiles(vehicle).toString(),
            milesPerMonth = vehicle.milesPerMonth.toFloat()
        )
    }

    //as they type, work out what they actually drove and move the slider there
    fun onCheckInMilesChanged(value: String) {
        val vehicle = vehicle.value ?: return
        val actual = value.toIntOrNull()?.let { actualMilesPerMonth(vehicle, it) }
        _checkIn.update {
            it.copy(
                miles = value,
                actualPerMonth = actual,
                milesPerMonth = actual?.toFloat()?.coerceIn(0f, MAX_MILES_PER_MONTH)
                    ?: it.milesPerMonth,
                errorMessage = null
            )
        }
    }

    fun onMilesPerMonthChanged(value: Float) {
        _checkIn.update { it.copy(milesPerMonth = value) }
    }

    fun onDismissCheckIn() {
        _checkIn.value = CheckInForm()
    }

    //save the real reading and new miles per month; the check-in is finished
    fun saveCheckIn() {
        val vehicle = vehicle.value ?: return
        val miles = _checkIn.value.miles.toIntOrNull()

        if (miles == null || miles < vehicle.odometer) {
            _checkIn.update {
                it.copy(errorMessage = "Enter the odometer (at least %,d).".format(vehicle.odometer))
            }
            return
        }

        viewModelScope.launch {
            vehicleRepository.updateVehicle(
                vehicle.copy(
                    odometer = miles,
                    odometerDate = System.currentTimeMillis(),
                    milesPerMonth = _checkIn.value.milesPerMonth.roundToInt(),
                    checkInDone = true
                )
            )
            _checkIn.value = CheckInForm()
        }
    }

    //miles driven per month since the last reading
    private fun actualMilesPerMonth(vehicle: Vehicle, miles: Int): Int? {
        val days = MaintenanceStatus.daysSince(vehicle.odometerDate)
        if (days < 1 || miles < vehicle.odometer) return null
        return ((miles - vehicle.odometer) * 30.4 / days).roundToInt()
    }

    //a Flow so the list updates by itself after a job is saved
    val items: StateFlow<List<ItemStatus>> = combine(
        vehicle,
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
}

const val MAX_MILES_PER_MONTH = 10000f