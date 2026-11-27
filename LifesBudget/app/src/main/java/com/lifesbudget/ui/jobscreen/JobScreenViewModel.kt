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
import kotlinx.coroutines.flow.first


data class MarkDoneForm(
    val showDialog: Boolean = false,
    val miles: String = "",
    val cost: String = "",
    val errorMessage: String? = null
)

data class EditRecordForm(
    val record: ServiceRecord? = null,
    val miles: String = "",
    val cost: String = "",
    val errorMessage: String? = null
)

//everything the job screen shows
data class JobUiState(
    val itemStatus: ItemStatus? = null,
    val records: List<ServiceRecord> = emptyList(),  //history, newest first
    val form: MarkDoneForm = MarkDoneForm(),
    val editForm: EditRecordForm = EditRecordForm()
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

    private val _editForm = MutableStateFlow(EditRecordForm())

    //watch the car, the job, its history and the pop-up; rebuild the screen when any change
    val uiState: StateFlow<JobUiState> = combine(
        vehicleRepository.getVehicleFlow(vehicleId),
        maintenanceRepository.getItemFlow(itemId),
        serviceRecordRepository.getRecordsForItem(itemId),
        _form,
        _editForm
    ) { vehicle, item, records, form, editForm ->
        val itemStatus = if (vehicle != null && item != null) {
            MaintenanceStatus.statusFor(item, MaintenanceStatus.estimatedMiles(vehicle))
        } else null
        JobUiState(itemStatus = itemStatus, records = records, form = form, editForm = editForm)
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


    fun deleteJob(onDeleted: () -> Unit) {
        viewModelScope.launch {
            val item = maintenanceRepository.getItemById(itemId) ?: return@launch
            maintenanceRepository.deleteItem(item)
            onDeleted()
        }
    }
        fun deleteRecord() {
            val record = _editForm.value.record ?: return
            viewModelScope.launch {
                serviceRecordRepository.deleteRecord(record)
                resyncJob()
                _editForm.value = EditRecordForm()
            }
        }

        private suspend fun resyncJob() {
            val item = maintenanceRepository.getItemById(itemId) ?: return
            val records = serviceRecordRepository.getRecordsForItem(itemId).first()
            val newest = records.maxByOrNull { it.miles } ?: return
            maintenanceRepository.updateItem(
                item.copy(lastDoneMiles = newest.miles, lastDoneDate = newest.date)
            )
        }
    fun onRecordClicked(record: ServiceRecord) {
        _editForm.value = EditRecordForm(
            record = record,
            miles = record.miles.toString(),
            cost = record.cost?.let { "%.2f".format(it) } ?: ""
        )
    }

    fun onEditMilesChanged(value: String) {
        _editForm.update { it.copy(miles = value, errorMessage = null) }
    }

    fun onEditCostChanged(value: String) {
        _editForm.update { it.copy(cost = value, errorMessage = null) }
    }

    fun onDismissEdit() {
        _editForm.value = EditRecordForm()
    }

    fun saveEditRecord() {
        val form = _editForm.value
        val record = form.record ?: return
        val miles = form.miles.toIntOrNull()
        val cost = form.cost.toDoubleOrNull()

        if (miles == null || miles < 0) {
            _editForm.update { it.copy(errorMessage = "Enter the miles when it was done.") }
            return
        }
        if (form.cost.isNotBlank() && cost == null) {
            _editForm.update { it.copy(errorMessage = "Cost must be a number, like 45.99") }
            return
        }

        viewModelScope.launch {
            serviceRecordRepository.updateRecord(record.copy(miles = miles, cost = cost))
            resyncJob()
            _editForm.value = EditRecordForm()
        }
    }
}