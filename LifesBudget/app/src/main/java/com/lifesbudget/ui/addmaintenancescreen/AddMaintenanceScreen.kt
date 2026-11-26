package com.lifesbudget.ui.addmaintenancescreen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifesbudget.domain.MaintenanceSchedule
import com.lifesbudget.ui.components.DropdownField
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@Composable
fun AddMaintenanceScreenRoot(
    viewModel: AddMaintenanceScreenViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AddMaintenanceScreen(
        uiState = uiState,
        onCostChange = viewModel::onCostChanged,
        onJobNameChange = viewModel::onJobNameChanged,
        onCustomNameChange = viewModel::onCustomNameChanged,
        onIntervalMilesChange = viewModel::onIntervalMilesChanged,
        onIntervalMonthsChange = viewModel::onIntervalMonthsChanged,
        onLastDoneMilesChange = viewModel::onLastDoneMilesChanged,
        onLastDoneDateChange = viewModel::onLastDoneDateChanged,
        // after saving, go back to the previous screen
        onSave = { viewModel.saveMaintenance( onSaved = onNavigateBack) },
        onNavigateBack = onNavigateBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMaintenanceScreen(
    uiState: AddMaintenanceUiState,
    onCostChange: (String) -> Unit,
    onJobNameChange: (String) -> Unit,
    onCustomNameChange: (String) -> Unit,
    onIntervalMilesChange: (String) -> Unit,
    onIntervalMonthsChange: (String) -> Unit,
    onLastDoneMilesChange: (String) -> Unit,
    onLastDoneDateChange: (Long) -> Unit,
    onSave: () -> Unit,
    onNavigateBack: () -> Unit
) {
    //is the calendar open? only this screen cares, so it's remembered here (like DropdownField's "expanded")
    var showDatePicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Maintenance") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            //which vehicle this job is for
            Text(text = uiState.vehicleName, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))

            //---------- the job ----------
            DropdownField(
                label = "Job",
                selected = uiState.jobName,
                //this body type's standard jobs, plus "Custom" at the end
                options = MaintenanceSchedule.jobNamesFor(uiState.bodyType) + CUSTOM_JOB,
                onSelected = onJobNameChange,
                modifier = Modifier.fillMaxWidth()
            )

            val alreadyOnCar = uiState.existingJobs.any {
                it.name.equals(uiState.jobName.trim(), ignoreCase = true)
            }
            if (alreadyOnCar) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Already on this vehicle. Saving adds this service to its history.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            //only show the name box when "Custom" is picked
            if (uiState.jobName == CUSTOM_JOB) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = uiState.customName,
                    onValueChange = onCustomNameChange,
                    label = { Text("Job name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text("How often (whichever comes first)", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))

            DropdownField(
                label = "Every (miles)",
                selected = milesLabel(uiState.intervalMiles),
                options = listOf("None") + MaintenanceSchedule.mileOptions.map { milesLabel(it) },
                onSelected = onIntervalMilesChange,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            DropdownField(
                label = "Every (months)",
                selected = monthsLabel(uiState.intervalMonths),
                options = listOf("None") + MaintenanceSchedule.monthOptions.map { monthsLabel(it) },
                onSelected = onIntervalMonthsChange,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))
            Text("Last done", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.lastDoneMiles,
                onValueChange = onLastDoneMilesChange,
                label = { Text("Miles at the time") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))

            //looks like a field, opens the calendar when tapped
            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(imageVector = Icons.Filled.CalendarMonth, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(formatDate(uiState.lastDoneDate))
            }

            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = uiState.cost,
                onValueChange = onCostChange,
                label = {Text("Cost (optional)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
                )
            if (uiState.errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = uiState.errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
                Text("Save Job")
            }
        }
    }

    //the calendar pop-up
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = localToPickerMillis(uiState.lastDoneDate)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { picked ->
                        onLastDoneDateChange(pickerToLocalMillis(picked))
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

    private fun localToPickerMillis(millis: Long): Long {
        val day = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
        return day.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }

    private fun pickerToLocalMillis(millis: Long): Long {
        val day = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
        return day.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    //1794390000000 -> "Nov 22, 2026"
    private fun formatDate(millis: Long): String {
        return Instant.ofEpochMilli(millis)
            .atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("MMM d, yyyy"))
    }

    @Preview(showBackground = true)
    @Composable
    fun AddMaintenanceScreenPreview() {
        MaterialTheme {
            AddMaintenanceScreen(
                uiState = AddMaintenanceUiState(
                    vehicleName = "2018 Toyota Camry",
                    jobName = "Oil change",
                    intervalMiles = 5000,
                    intervalMonths = 6,
                    lastDoneMiles = "45210"
                ),
                onCostChange = {}, onJobNameChange = {}, onCustomNameChange = {}, onIntervalMilesChange = {},
                onIntervalMonthsChange = {}, onLastDoneMilesChange = {}, onLastDoneDateChange = {},
                onSave = {}, onNavigateBack = {}
            )
        }
    }