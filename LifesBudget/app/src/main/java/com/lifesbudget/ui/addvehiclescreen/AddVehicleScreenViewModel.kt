package com.lifesbudget.ui.addvehiclescreen
//Jaeden West
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifesbudget.data.auth.AuthRepository
import com.lifesbudget.data.local.MaintenanceRepository
import com.lifesbudget.data.local.VehicleRepository
import com.lifesbudget.data.remote.VehicleInfoRepository
import com.lifesbudget.domain.BodyType
import com.lifesbudget.domain.CatalogModel
import com.lifesbudget.domain.MaintenanceItem
import com.lifesbudget.domain.MaintenanceSchedule
import com.lifesbudget.domain.Vehicle
import com.lifesbudget.domain.VehicleCatalog
import com.lifesbudget.util.CheckInAlarm
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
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
    val errorMessage: String? = null,
    // the models offered in the Model dropdown (from NHTSA, or the backup list)
    val modelOptions: List<CatalogModel> = emptyList(),
    // true while we wait for NHTSA to answer (shows a spinner)
    val isLoadingModels: Boolean = false,
    // a note under the Model dropdown, e.g. "No internet, showing the built-in list"
    val modelsNotice: String? = null
)

@HiltViewModel
class AddVehicleScreenViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val vehicleRepository: VehicleRepository,
    private val vehicleInfoRepository: VehicleInfoRepository,
    private val maintenanceRepository: MaintenanceRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddVehicleUiState())
    val uiState: StateFlow<AddVehicleUiState> = _uiState.asStateFlow()

    private var loadModelsJob: Job? = null

    // one function per field; each also clears any old error message
    fun onYearChanged(value: String) {
        _uiState.update { it.copy(year = value, errorMessage = null) }
        loadModels()
    }

    fun onMakeChanged(value: String) {
        _uiState.update { it.copy(make = value, errorMessage = null) }
        loadModels()
    }

    private fun loadModels() {
        val state = _uiState.value
        val year = state.year.toIntOrNull()
        if (year == null || state.make.isBlank()) return

        loadModelsJob?.cancel()
        loadModelsJob = viewModelScope.launch {
            _uiState.update {
                it.copy(isLoadingModels = true, modelOptions = emptyList(), modelsNotice = null)
            }

            val result = vehicleInfoRepository.getModels(state.make, year)

            result.onSuccess { models ->
                _uiState.update {
                    it.copy(
                        isLoadingModels = false,
                        modelOptions = models,
                        modelsNotice = if (models.isEmpty()) "No gas models found for $year ${state.make}." else null
                    )
                }
            }.onFailure {
                //if theres no internet do built in list
                _uiState.update {
                    it.copy(
                        isLoadingModels = false,
                        modelOptions = VehicleCatalog.modelsFor(state.make),
                        modelsNotice = "Couldn't reach NHTSA, showing the built-in list."
                    )
                }
            }
        }
    }

    fun onModelChanged(value: String) {
        val picked = _uiState.value.modelOptions.find { it.name == value }
        _uiState.update {
            it.copy(model = value, bodyType = picked?.bodyType ?: it.bodyType, errorMessage = null)
        }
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
            val now = System.currentTimeMillis()

            //save the vehicle:room gives back the row id
            val newVehicleId = vehicleRepository.insertVehicle(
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
            ).toInt()
            //give the new vehicle its body types standards job
            //start counting from today and current miles
            val defaultJobs = MaintenanceSchedule.defaultsFor(state.bodyType).map { default ->
                MaintenanceItem(
                    vehicleId = newVehicleId,
                    name = default.name,
                    intervalMiles = default.intervalMiles,
                    intervalMonths = default.intervalMonths,
                    lastDoneMiles = odometer,
                    lastDoneDate = now
                )
            }
            maintenanceRepository.insertItems(defaultJobs)
            CheckInAlarm.schedule(
                context,
                newVehicleId,
                "${state.make.trim()} ${state.model.trim()}"
            )

            onSaved()
        }
    }
}
