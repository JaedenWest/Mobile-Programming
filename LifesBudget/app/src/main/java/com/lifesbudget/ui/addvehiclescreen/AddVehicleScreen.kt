package com.lifesbudget.ui.addvehiclescreen

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifesbudget.domain.BodyType
import com.lifesbudget.domain.VehicleCatalog
import com.lifesbudget.ui.components.DropdownField

@Composable
fun AddVehicleScreenRoot(
    viewModel: AddVehicleScreenViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AddVehicleScreen(
        uiState = uiState,
        onYearChange = viewModel::onYearChanged,
        onMakeChange = viewModel::onMakeChanged,
        onModelChange = viewModel::onModelChanged,
        onBodyTypeChange = viewModel::onBodyTypeChanged,
        onOdometerChange = viewModel::onOdometerChanged,
        onMilesPerMonthChange = viewModel::onMilesPerMonthChanged,
        // after saving, go back to the home screen
        onSave = { viewModel.saveVehicle(onSaved = onNavigateBack) },
        onNavigateBack = onNavigateBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddVehicleScreen(
    uiState: AddVehicleUiState,
    onYearChange: (String) -> Unit,
    onMakeChange: (String) -> Unit,
    onModelChange: (String) -> Unit,
    onBodyTypeChange: (BodyType) -> Unit,
    onOdometerChange: (String) -> Unit,
    onMilesPerMonthChange: (String) -> Unit,
    onSave: () -> Unit,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Vehicle") },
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
                .verticalScroll(rememberScrollState()) // so the keyboard can't hide the Save button
        ) {
            // Year and Make come from the built-in list, Model comes from NHTSA
            DropdownField(
                label = "Year",
                selected = uiState.year,
                options = VehicleCatalog.years,
                onSelected = onYearChange,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            DropdownField(
                label = "Make",
                selected = uiState.make,
                options = VehicleCatalog.makes,
                onSelected = onMakeChange,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            DropdownField(
                label = if (uiState.isLoadingModels) "Loading models..." else "Model",
                selected = uiState.model,
                // the models NHTSA sent back for this year + make
                options = uiState.modelOptions.map { it.name },
                onSelected = onModelChange,
                // greyed out until there are models to pick from
                enabled = uiState.modelOptions.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            )

            // spinner while waiting for NHTSA, or a note if something went wrong
            if (uiState.isLoadingModels) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            } else if (uiState.modelsNotice != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = uiState.modelsNotice,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Body type (picked for you, tap to change)", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(4.dp))

            // a row of chips, one per BodyType; the selected one is highlighted
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BodyType.entries.forEach { type ->
                    FilterChip(
                        selected = uiState.bodyType == type,
                        onClick = { onBodyTypeChange(type) },
                        label = { Text(type.label) },
                        leadingIcon = {
                            Icon(imageVector = type.icon, contentDescription = null)
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = uiState.odometer,
                onValueChange = onOdometerChange,
                label = { Text("Current miles on the car") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = uiState.milesPerMonth,
                onValueChange = onMilesPerMonthChange,
                label = { Text("About how many miles you drive each month") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
/**
            OutlinedTextField(
                value = uiState.year,
                onValueChange = onYearChange,
                label = { Text("Year") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = uiState.make,
                onValueChange = onMakeChange,
                label = { Text("Make") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = uiState.model,
                onValueChange = onModelChange,
                label = { Text("Model") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text("Body type", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(4.dp))

            // a row of chips, one per BodyType; the selected one is highlighted
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BodyType.entries.forEach { type ->
                    FilterChip(
                        selected = uiState.bodyType == type,
                        onClick = { onBodyTypeChange(type) },
                        label = { Text(type.label) },
                        leadingIcon = {
                            Icon(imageVector = type.icon, contentDescription = null)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = uiState.odometer,
                onValueChange = onOdometerChange,
                label = { Text("Current miles on the car") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = uiState.milesPerMonth,
                onValueChange = onMilesPerMonthChange,
                label = { Text("About how many miles you drive each month") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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
*/
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Vehicle")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddVehicleScreenPreview() {
    MaterialTheme {
        AddVehicleScreen(
            uiState = AddVehicleUiState(year = "2018", make = "Toyota", model = "Camry", odometer = "45210"),
            onYearChange = {}, onMakeChange = {}, onModelChange = {},
            onBodyTypeChange = {}, onOdometerChange = {}, onMilesPerMonthChange = {},
            onSave = {}, onNavigateBack = {}
        )
    }
}