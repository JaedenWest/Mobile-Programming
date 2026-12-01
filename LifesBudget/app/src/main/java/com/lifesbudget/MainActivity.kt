package com.lifesbudget
//Jaeden West
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.lifesbudget.ui.addmaintenancescreen.AddMaintenanceScreenRoot
import com.lifesbudget.ui.addvehiclescreen.AddVehicleScreenRoot
import com.lifesbudget.ui.authscreen.AuthScreenRoot
import com.lifesbudget.ui.homescreen.HomeScreenRoot
import com.lifesbudget.ui.jobscreen.JobScreenRoot
import com.lifesbudget.ui.theme.LifesBudgetTheme
import com.lifesbudget.ui.tirescreen.TireScreenRoot
import com.lifesbudget.ui.vehiclescreen.VehicleScreenRoot
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LifesBudgetTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    LifesBudgetNavigation()
                }
            }
        }
    }
}


@Composable
fun LifesBudgetNavigation(
    mainViewModel: MainViewModel = hiltViewModel()
) {
    val navController = rememberNavController()

    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { }
    )
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val currentUserId by mainViewModel.currentUserId.collectAsStateWithLifecycle()

    // Automatically move between login and home whenever the user logs in or out
    LaunchedEffect(currentUserId) {
        if (currentUserId == null) {
            navController.navigate("auth") {
                popUpTo(0) { inclusive = true } // wipe the back stack when logged out
            }
        } else if (navController.currentDestination?.route == "auth") {
            navController.navigate("home") {
                popUpTo("auth") { inclusive = true } // so "back" doesn't return to login
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = if (currentUserId != null) "home" else "auth"
    ) {
        composable("auth") {
            AuthScreenRoot(
                onAuthSuccess = {
                    navController.navigate("home") {
                        popUpTo("auth") { inclusive = true }
                    }
                }
            )
        }

        composable("home") {
            HomeScreenRoot(
                onAddVehicleClick = { navController.navigate("add_vehicle") },
                onVehicleClick = { vehicleId -> navController.navigate("vehicle/$vehicleId") }
            )
        }

        composable("add_vehicle") {
            AddVehicleScreenRoot(
                //popBackStack = go back to the screen before
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "vehicle/{vehicleId}",
            arguments = listOf(navArgument("vehicleId") { type = NavType.IntType })
        ) {
            VehicleScreenRoot(
                onAddMaintenanceClick = { vehicleId -> navController.navigate("add_maintenance/$vehicleId") },
                onJobClick = { vehicleId, itemId -> navController.navigate("job/$vehicleId/$itemId") },
                onTiresClick = { vehicleId -> navController.navigate("tires/$vehicleId") },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "tires/{vehicleId}",
            arguments = listOf(navArgument("vehicleId") { type = NavType.IntType })
        ) {
            TireScreenRoot(
                onRecordClick = {vehicleId, itemId -> navController.navigate("job/$vehicleId/$itemId")},
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "job/{vehicleId}/{itemId}",
            arguments = listOf(
                navArgument("vehicleId") { type = NavType.IntType },
                navArgument("itemId") { type = NavType.IntType }
            )
        ) {
            JobScreenRoot(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "add_maintenance/{vehicleId}",
            arguments = listOf(navArgument("vehicleId") { type = NavType.IntType })
        ) {
            AddMaintenanceScreenRoot(
                onNavigateBack = { navController.popBackStack() }
            )
        }

    }
}