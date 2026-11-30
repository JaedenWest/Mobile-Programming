package com.lifesbudget.ui.vehiclescreen
//Jaeden West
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifesbudget.domain.BodyType
import com.lifesbudget.domain.ItemStatus
import com.lifesbudget.domain.MaintenanceItem
import com.lifesbudget.domain.MaintenanceSchedule
import com.lifesbudget.domain.MaintenanceStatus
import com.lifesbudget.domain.Status
import com.lifesbudget.domain.Vehicle
import com.lifesbudget.ui.addmaintenancescreen.milesLabel
import com.lifesbudget.ui.addmaintenancescreen.monthsLabel
import kotlin.math.roundToInt

@Composable
fun VehicleScreenRoot(
    viewModel: VehicleScreenViewModel = hiltViewModel(),
    onAddMaintenanceClick: (Int) -> Unit,
    onJobClick: (Int, Int) -> Unit,
    onTiresClick: (Int) -> Unit,
    onNavigateBack: () -> Unit
) {
    val vehicle by viewModel.vehicle.collectAsStateWithLifecycle()
    val items by viewModel.items.collectAsStateWithLifecycle()
    val checkIn by viewModel.checkIn.collectAsStateWithLifecycle()

    VehicleScreen(
        vehicle = vehicle,
        items = items,
        //the Root fills in which vehicle, so the screen doesn't need to know the id
        onAddMaintenanceClick = { onAddMaintenanceClick(viewModel.vehicleId) },
        onJobClick = { itemId -> onJobClick(viewModel.vehicleId, itemId) },
        onDeleteVehicle = { viewModel.deleteVehicle(onDeleted = onNavigateBack) },
        onConfirmEstimate = viewModel::confirmEstimate,
        checkIn = checkIn,
        onUpdateClick = viewModel::onUpdateClicked,
        onCheckInMilesChange = viewModel::onCheckInMilesChanged,
        onMilesPerMonthChange = viewModel::onMilesPerMonthChanged,
        onDismissCheckIn = viewModel::onDismissCheckIn,
        onSaveCheckIn = viewModel::saveCheckIn,
        onTiresClick = { onTiresClick(viewModel.vehicleId) },
        onNavigateBack = onNavigateBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleScreen(
    vehicle: Vehicle?,
    items: List<ItemStatus>,
    onAddMaintenanceClick: () -> Unit,
    onJobClick: (Int) -> Unit,
    onDeleteVehicle: () -> Unit,
    onConfirmEstimate: () -> Unit,
    checkIn: CheckInForm,
    onUpdateClick: () -> Unit,
    onCheckInMilesChange: (String) -> Unit,
    onMilesPerMonthChange: (Float) -> Unit,
    onDismissCheckIn: () -> Unit,
    onSaveCheckIn: () -> Unit,
    onTiresClick: () -> Unit,
    onNavigateBack: () -> Unit
) {

    var showDeleteConfirm by remember { mutableStateOf(false) }

    val worstTire =
        items.filter { MaintenanceSchedule.isTire(it.item.name) }.minByOrNull { it.fractionLeft }
    val rows =
        (items.filterNot { MaintenanceSchedule.isTire(it.item.name) } + listOfNotNull(worstTire))
            .sortedBy { it.fractionLeft }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(vehicle?.let { "${it.make} ${it.model}" } ?: "") },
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
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Vehicle"
                        )
                    }
                }
            )
        },

        floatingActionButton = {
            FloatingActionButton(onClick = onAddMaintenanceClick) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Maintenance")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            //the vehicle at the top (only once it has loaded)
            if (vehicle != null) {
                item { VehicleHeader(vehicle = vehicle) }
            }

            if (vehicle != null && MaintenanceStatus.needsCheckIn(vehicle)) {
                item {
                    CheckInBanner(
                        vehicle = vehicle,
                        onConfirm = onConfirmEstimate,
                        onUpdate = onUpdateClick
                    )
                }
            }

            item {
                Text("Maintenance (${rows.size})", style = MaterialTheme.typography.titleMedium)
            }

            if (rows.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No maintenance yet.\nTap + to add a job.")
                    }
                }
            } else {
                items(rows, key = { it.item.id }) { itemStatus ->
                    if (MaintenanceSchedule.isTire(itemStatus.item.name)) {
                        TiresCard(worstTire = itemStatus, onClick = onTiresClick)
                    } else {
                        MaintenanceItemCard(
                            itemStatus = itemStatus,
                            onClick = { onJobClick(itemStatus.item.id) }
                        )
                    }
                }
            }
        }
    }
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete this vehicle?") },
            text = { Text("This also deletes all of its jobs and history.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    onDeleteVehicle()
                }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (checkIn.showDialog && vehicle != null) {
        AlertDialog(
            onDismissRequest = onDismissCheckIn,
            title = { Text("Update mileage") },
            text = {
                Column {
                    OutlinedTextField(
                        value = checkIn.miles,
                        onValueChange = onCheckInMilesChange,
                        label = { Text("Odometer right now") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    //the comparison: what they drove vs. what they told us
                    if (checkIn.actualPerMonth != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "You drove about %,d mi/month. You had set %,d."
                                .format(checkIn.actualPerMonth, vehicle.milesPerMonth),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Miles per month: %,d".format(checkIn.milesPerMonth.roundToInt()),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Slider(
                        value = checkIn.milesPerMonth,
                        onValueChange = onMilesPerMonthChange,
                        valueRange = 0f..MAX_MILES_PER_MONTH
                    )

                    if (checkIn.errorMessage != null) {
                        Text(
                            text = checkIn.errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onSaveCheckIn) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = onDismissCheckIn) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun VehicleHeader(vehicle: Vehicle) {
    val bodyType = BodyType.fromName(vehicle.bodyType)

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${vehicle.year} ${vehicle.make} ${vehicle.model}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "About %,d miles".format(MaintenanceStatus.estimatedMiles(vehicle)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = bodyType.icon,
                contentDescription = bodyType.label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(56.dp)
            )
        }
    }
}

// with status color: //one job: its name, status color, and how often it's done
@Composable
fun MaintenanceItemCard(
    itemStatus: ItemStatus,
    onClick: () -> Unit = {}
) {
    val item = itemStatus.item

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = statusColor(itemStatus.status), //background
            contentColor = statusTextColor(itemStatus.status) //the text
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = MaintenanceStatus.message(itemStatus),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = intervalText(item),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
fun TiresCard(worstTire: ItemStatus, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = statusColor(worstTire.status),
            contentColor = statusTextColor(worstTire.status)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Tires",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "${MaintenanceSchedule.tireLabel(worstTire.item.name)}: ${
                    MaintenanceStatus.message(
                        worstTire
                    )
                }",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Tap to see all tires",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun CheckInBanner(vehicle: Vehicle, onConfirm: () -> Unit, onUpdate: () -> Unit) {
    val days = MaintenanceStatus.daysSince(vehicle.addedDate)
    val since = if (days >= 60) "${days / 30} months" else "$days days"

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Mileage check-in",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "It's been $since since you added this vehicle. " +
                        "We estimate about %,d miles. Does that look right?"
                            .format(MaintenanceStatus.estimatedMiles(vehicle)),
                style = MaterialTheme.typography.bodyMedium
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onUpdate) { Text("Update") }
                Button(onClick = onConfirm) { Text("Looks right") }
            }
        }
    }
}

fun statusColor(status: Status): Color = when (status) {
    Status.OVERDUE -> Color(0xFFE53935)    //red
    Status.DUE_SOON -> Color(0xFFFFC107)   //yellow
    Status.GOOD -> Color(0xFF43A047)       //green

}

fun statusTextColor(status: Status): Color = when (status) {
    Status.DUE_SOON -> Color.Black
    else -> Color.White
}

//"Every 5,000 mi or 6 months"  "Every 48 months"  "Every 40,000 mi"
private fun intervalText(item: MaintenanceItem): String {
    return when {
        item.intervalMiles != null && item.intervalMonths != null ->
            "Every ${milesLabel(item.intervalMiles)} or ${monthsLabel(item.intervalMonths)}"

        item.intervalMiles != null -> "Every ${milesLabel(item.intervalMiles)}"
        item.intervalMonths != null -> "Every ${monthsLabel(item.intervalMonths)}"
        else -> ""
    }
}

@Preview(showBackground = true)
@Composable
fun VehicleScreenPreview() {
    MaterialTheme {
        VehicleScreen(
            vehicle = Vehicle(1, "preview", 2018, "Toyota", "Camry", "SEDAN", 45210, 0L, 1200),
            items = listOf(
                MaintenanceStatus.statusFor(
                    MaintenanceItem(1, 1, "Oil change", 5000, 6, 40000, 1794390000000),
                    currentMiles = 45210
                ),
                MaintenanceStatus.statusFor(
                    MaintenanceItem(2, 1, "Battery", null, 48, 45210, 1794390000000),
                    currentMiles = 45210
                )
            ),
            onAddMaintenanceClick = {},
            onJobClick = {},
            onDeleteVehicle = {},
            onConfirmEstimate = {},
            checkIn = CheckInForm(),
            onUpdateClick = {},
            onCheckInMilesChange = {},
            onMilesPerMonthChange = {},
            onDismissCheckIn = {},
            onSaveCheckIn = {},
            onTiresClick = {},
            onNavigateBack = {}
        )
    }
}
