package com.lifesbudget.ui.tirescreen
//Jaeden West
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifesbudget.domain.BodyType
import com.lifesbudget.domain.ItemStatus
import com.lifesbudget.domain.MaintenanceSchedule
import com.lifesbudget.domain.ServiceRecord
import com.lifesbudget.ui.vehiclescreen.statusColor
import com.lifesbudget.ui.vehiclescreen.statusTextColor
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@Composable
fun TireScreenRoot(
    viewModel: TireScreenViewModel = hiltViewModel(),
    onRecordClick: (Int, Int) -> Unit,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TireScreen(
        uiState = uiState,
        onTireClick = viewModel::onTireClicked,
        onReplaceClick = viewModel::onReplaceClicked,
        onMilesChange = viewModel::onMilesChanged,
        onCostChange = viewModel::onCostChanged,
        onDismissDialog = viewModel::onDismissDialog,
        onSaveReplace = viewModel::saveReplace,
        onRecordClick = { itemId -> uiState.vehicle?.let { onRecordClick(it.id, itemId) } },
        onNavigateBack = onNavigateBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TireScreen(
    uiState: TireUiState,
    onTireClick: (Int) -> Unit,
    onReplaceClick: () -> Unit,
    onMilesChange: (String) -> Unit,
    onCostChange: (String) -> Unit,
    onDismissDialog: () -> Unit,
    onSaveReplace: () -> Unit,
    onRecordClick: (Int) -> Unit,
    onNavigateBack: () -> Unit
) {
    val isMotorcycle = uiState.vehicle?.bodyType == BodyType.MotorCycle.name
    //look up by name so each tire box finds its own tire
    val tiresByName = uiState.tires.associateBy { it.item.name }
    val namesById = uiState.tires.associate { it.item.id to it.item.name }
    val selectedCount = uiState.selectedIds.size

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tires") },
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Text(
                    text = "Tap tires to select them",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Front", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(8.dp))

                    if (isMotorcycle) {
                        TireBox(
                            tiresByName[MaintenanceSchedule.TIRE_FRONT],
                            uiState.selectedIds,
                            onTireClick
                        )
                        Spacer(modifier = Modifier.height(48.dp))
                        TireBox(
                            tiresByName[MaintenanceSchedule.TIRE_REAR],
                            uiState.selectedIds,
                            onTireClick
                        )
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(80.dp)) {
                            TireBox(
                                tiresByName[MaintenanceSchedule.TIRE_FRONT_LEFT],
                                uiState.selectedIds,
                                onTireClick
                            )
                            TireBox(
                                tiresByName[MaintenanceSchedule.TIRE_FRONT_RIGHT],
                                uiState.selectedIds,
                                onTireClick
                            )
                        }
                        Spacer(modifier = Modifier.height(64.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(80.dp)) {
                            TireBox(
                                tiresByName[MaintenanceSchedule.TIRE_REAR_LEFT],
                                uiState.selectedIds,
                                onTireClick
                            )
                            TireBox(
                                tiresByName[MaintenanceSchedule.TIRE_REAR_RIGHT],
                                uiState.selectedIds,
                                onTireClick
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Rear", style = MaterialTheme.typography.labelLarge)
                }
            }

            item {
                Button(
                    onClick = onReplaceClick,
                    enabled = selectedCount > 0,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (selectedCount == 0) "Replace selected" else "Replace selected ($selectedCount)")
                }
            }

            item {
                Text(
                    text = "History (${uiState.records.size})",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (uiState.records.isEmpty()) {
                item {
                    Text(
                        text = "No tires replaced yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                items(uiState.records, key = { it.id }) { record ->
                    TireRecordRow(record = record, tireName = namesById[record.itemId] ?: "", onClick = {onRecordClick(record.itemId)})
                }
            }
        }
    }

    if (uiState.form.showDialog) {
        AlertDialog(
            onDismissRequest = onDismissDialog,
            title = { Text(if (selectedCount == 1) "Replace 1 tire" else "Replace $selectedCount tires") },
            text = {
                Column {
                    OutlinedTextField(
                        value = uiState.form.miles,
                        onValueChange = onMilesChange,
                        label = { Text("Miles when replaced") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = uiState.form.cost,
                        onValueChange = onCostChange,
                        label = { Text("Cost per tire (optional)") },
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
                TextButton(onClick = onSaveReplace) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = onDismissDialog) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun TireBox(itemStatus: ItemStatus?, selectedIds: Set<Int>, onTireClick: (Int) -> Unit) {
    val shape = RoundedCornerShape(16.dp)

    if (itemStatus == null) {
        Spacer(modifier = Modifier.size(width = 72.dp, height = 120.dp))
        return
    }

    val selected = itemStatus.item.id in selectedIds
    val percent = (itemStatus.fractionLeft * 100).roundToInt().coerceIn(0, 100)

    Box(
        modifier = Modifier
            .size(width = 72.dp, height = 120.dp)
            .clip(shape)
            .background(statusColor(itemStatus.status))
            .then(
                if (selected) Modifier.border(4.dp, MaterialTheme.colorScheme.onSurface, shape)
                else Modifier
            )
            .clickable { onTireClick(itemStatus.item.id) },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = shortLabel(itemStatus.item.name),
                color = statusTextColor(itemStatus.status),
                style = MaterialTheme.typography.labelLarge
            )
            Text(
                text = "$percent%",
                color = statusTextColor(itemStatus.status),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun TireRecordRow(record: ServiceRecord, tireName: String, onClick: () -> Unit) {
    val costText = if (record.cost != null) " · $%.2f".format(record.cost) else ""

    Card(onClick = onClick,modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = MaintenanceSchedule.tireLabel(tireName),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "${formatDate(record.date)} · %,d mi$costText".format(record.miles),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

private fun shortLabel(name: String): String =
    MaintenanceSchedule.tireLabel(name).split(" ").joinToString("") { it.first().uppercase() }

private fun formatDate(millis: Long): String {
    return Instant.ofEpochMilli(millis)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("MMM d, yyyy"))
}