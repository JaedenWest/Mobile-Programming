package com.lifesbudget.ui.addmaintenancescreen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifesbudget.ui.addmaintenancescreen.AddMaintenanceScreen
import com.lifesbudget.ui.addmaintenancescreen.AddMaintenanceScreenViewModel

@Composable
fun AddMaintenanceScreenRoot(
    viewModel: AddMaintenanceScreenViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AddMaintenanceScreen(
        uiState = uiState,
        jobName = viewModel::jobName,
        intervalMiles = viewModel::onIntervalMiles,
        intervalMonths = viewModel::onIntervalMonths,
        lastDoneMiles = viewModel::onLastDoneMiles,
        lastDoneDate = viewModel::onLastDoneDate,
        errorMessage = viewModel::onErrorMessage,
        // after saving, go back to the home screen
        onSave = { viewModel.saveMaintenance(vehicleId, onSaved = onNavigateBack) },
        onNavigateBack = onNavigateBack
    )
}
