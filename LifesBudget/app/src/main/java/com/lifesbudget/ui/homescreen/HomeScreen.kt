package com.lifesbudget.ui.homescreen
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifesbudget.domain.BodyType
import com.lifesbudget.domain.MaintenanceStatus
import com.lifesbudget.domain.Vehicle
import com.lifesbudget.domain.VehicleWithStatus
import com.lifesbudget.ui.vehiclescreen.statusColor
import kotlinx.coroutines.launch

// "Root" = connects the ViewModel to the screen
@Composable
fun HomeScreenRoot(
    viewModel: HomeScreenViewModel = hiltViewModel(),
    onAddVehicleClick: () -> Unit,
    onVehicleClick: (Int) -> Unit
) {
    val vehicles by viewModel.vehicles.collectAsStateWithLifecycle()

    HomeScreen(
        vehicles = vehicles,
        onAddVehicleClick = onAddVehicleClick,
        onSignOut = { viewModel.logout() },
        onVehicleClick = onVehicleClick

    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    vehicles: List<VehicleWithStatus>,
    onAddVehicleClick: () -> Unit,
    onSignOut: () -> Unit,
    onVehicleClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // side menu that slides out from the left
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text(
                    text = "Account & Settings",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(16.dp)
                )
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))

                NavigationDrawerItem(
                    label = { Text("Sign Out") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onSignOut()
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Sign Out"
                        )
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Life's Budget") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Open Navigation Drawer"
                            )
                        }
                    }
                )
            },
            //add vehicle button
            floatingActionButton = {
                FloatingActionButton(onClick = onAddVehicleClick) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Vehicle"
                    )
                }
            }
        ) { paddingValues ->
            if (vehicles.isEmpty()) {
                // nothing saved yet -> friendly message instead of a blank screen
                Box(
                    modifier = modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No vehicles yet.\nTap + to add your first one.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else {
                // LazyColumn = a scrolling list that only draws what's on screen
                LazyColumn(
                    modifier = modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "My Vehicles",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    items(vehicles, key = { it.vehicle.id }) { vehicleWithStatus ->
                        VehicleCard(
                            vehicleWithStatus = vehicleWithStatus,
                            onClick = { onVehicleClick(vehicleWithStatus.vehicle.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VehicleCard(
    vehicleWithStatus: VehicleWithStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val vehicle = vehicleWithStatus.vehicle
    val mostUrgent = vehicleWithStatus.mostUrgent
    val bodyType = BodyType.fromName(vehicle.bodyType)

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // left side: words
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${vehicle.make} ${vehicle.model}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${vehicle.year} · ${bodyType.label}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "About %,d miles".format(MaintenanceStatus.estimatedMiles(vehicle)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (mostUrgent != null) {
                    Text(
                        text = "Next: ${mostUrgent.item.name} · ${
                            MaintenanceStatus.message(
                                mostUrgent
                            )
                        }",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = statusColor(mostUrgent.status)

                    )
                }
            }
            // right side: picture of the body type
            Icon(
                imageVector = bodyType.icon,
                contentDescription = bodyType.label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(56.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    MaterialTheme {
        HomeScreen(
            vehicles = listOf(
                VehicleWithStatus(
                    Vehicle(
                        1,
                        "preview",
                        2018,
                        "Toyota",
                        "Camry",
                        "SEDAN",
                        45210,
                        0L,
                        1200
                    ), null
                ),
                VehicleWithStatus(
                    Vehicle(
                        2,
                        "preview",
                        2021,
                        "Ford",
                        "F-150",
                        "TRUCK",
                        30100,
                        0L,
                        1500
                    ), null
                )
            ),
            onAddVehicleClick = {},
            onSignOut = {},
            onVehicleClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenEmptyPreview() {
    MaterialTheme {
        HomeScreen(
            vehicles = emptyList(),
            onAddVehicleClick = {},
            onSignOut = {},
            onVehicleClick = {})
    }
}
