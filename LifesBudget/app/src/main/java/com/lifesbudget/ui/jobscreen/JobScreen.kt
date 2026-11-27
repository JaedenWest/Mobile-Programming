package com.lifesbudget.ui.jobscreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifesbudget.domain.ServiceRecord
import com.lifesbudget.ui.vehiclescreen.MaintenanceItemCard
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import androidx.compose.foundation.layout.Row
@Composable
fun JobScreenRoot(
    viewModel: JobScreenViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    JobScreen(
        uiState = uiState,
        onMarkDoneClick = viewModel::onMarkDoneClicked,
        onDismissDialog = viewModel::onDismissDialog,
        onMilesChange = viewModel::onMilesChanged,
        onCostChange = viewModel::onCostChanged,
        onSaveMarkDone = viewModel::saveMarkDone,
        onRecordClick = viewModel::onRecordClicked,
        onEditMilesChange = viewModel::onEditMilesChanged,
        onEditCostChange = viewModel::onEditCostChanged,
        onDismissEdit = viewModel::onDismissEdit,
        onSaveEdit = viewModel::saveEditRecord,
        onDeleteRecord = viewModel::deleteRecord,
        onDeleteJob = { viewModel.deleteJob(onDeleted = onNavigateBack) },
        onNavigateBack = onNavigateBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobScreen(
    uiState: JobUiState,
    onMarkDoneClick: () -> Unit,
    onDismissDialog: () -> Unit,
    onMilesChange: (String) -> Unit,
    onCostChange: (String) -> Unit,
    onSaveMarkDone: () -> Unit,
    onRecordClick: (ServiceRecord) -> Unit,
    onEditMilesChange: (String) -> Unit,
    onEditCostChange: (String) -> Unit,
    onDismissEdit: () -> Unit,
    onSaveEdit: () -> Unit,
    onDeleteRecord: () -> Unit,
    onDeleteJob: () -> Unit,
    onNavigateBack: () -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(uiState.itemStatus?.item?.name ?: "") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete job")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            //the same colored status card as the vehicle screen
            val itemStatus = uiState.itemStatus
            if (itemStatus != null) {
                item { MaintenanceItemCard(itemStatus = itemStatus) }
            }

            item {
                Button(onClick = onMarkDoneClick, modifier = Modifier.fillMaxWidth()) {
                    Text("Mark as done")
                }
            }

            item {
                Text(
                    text = "History (${uiState.records.size})",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (uiState.records.isEmpty()) {
                item {
                    Text(
                        text = "No history yet. Tap Mark as done after the next service.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(uiState.records, key = { it.id }) { record ->
                    RecordRow(record = record, onClick = { onRecordClick(record) })
                }
            }
        }
    }

    //the "Mark as done" pop-up
    if (uiState.form.showDialog) {
        AlertDialog(
            onDismissRequest = onDismissDialog,
            title = { Text("Mark as done") },
            text = {
                Column {
                    OutlinedTextField(
                        value = uiState.form.miles,
                        onValueChange = onMilesChange,
                        label = { Text("Miles when it was done") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = uiState.form.cost,
                        onValueChange = onCostChange,
                        label = { Text("Cost (optional)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (uiState.form.errorMessage != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = uiState.form.errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onSaveMarkDone) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = onDismissDialog) { Text("Cancel") }
            }
        )
    }
        if (uiState.editForm.record != null) {
            AlertDialog(
                onDismissRequest = onDismissEdit,
                title = { Text("Edit history") },
                text = {
                    Column {
                        OutlinedTextField(
                            value = uiState.editForm.miles,
                            onValueChange = onEditMilesChange,
                            label = { Text("Miles when it was done") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = uiState.editForm.cost,
                            onValueChange = onEditCostChange,
                            label = { Text("Cost (optional)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (uiState.editForm.errorMessage != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = uiState.editForm.errorMessage,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = onSaveEdit) { Text("Save") }
                },
                dismissButton = {
                    Row {
                        TextButton(onClick = onDeleteRecord) {
                            Text("Delete", color = MaterialTheme.colorScheme.error)
                        }
                        TextButton(onClick = onDismissEdit) { Text("Cancel") }
                    }
                }
            )
        }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete this job?") },
            text = { Text("This also deletes its history.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    onDeleteJob()
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
    }

    //one row of history; tap it to edit
    @Composable
    fun RecordRow(record: ServiceRecord, onClick: () -> Unit = {}) {
        val costText = if (record.cost != null) " · $%.2f".format(record.cost) else ""

        Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "${formatDate(record.date)} · %,d mi$costText".format(record.miles),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(16.dp)
            )
        }
    }

//1794390000000 -> "Nov 22, 2026"
private fun formatDate(millis: Long): String {
    return Instant.ofEpochMilli(millis)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("MMM d, yyyy"))
}