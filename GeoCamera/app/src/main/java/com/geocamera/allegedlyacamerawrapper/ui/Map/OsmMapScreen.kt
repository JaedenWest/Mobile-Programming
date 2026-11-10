package com.geocamera.allegedlyacamerawrapper.ui.Map

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.geocamera.allegedlyacamerawrapper.data.local.Photo
import com.geocamera.allegedlyacamerawrapper.util.createImageUri
import org.osmdroid.util.GeoPoint
import androidx.compose.foundation.layout.Column
import java.text.DateFormat
import java.util.Date


@Composable
fun OsmMapScreen(
    viewModel: OsmMapViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val photos by viewModel.photos.collectAsStateWithLifecycle()

    var tempUri by remember { mutableStateOf<Uri?>(null) }
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var selectedPhoto by remember { mutableStateOf<Photo?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (!granted) {
            Toast.makeText(context, "Permission was denied.", Toast.LENGTH_SHORT).show()
        }
    }

    // Initial check on launch
    LaunchedEffect(Unit) {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            photoUri = tempUri
        }
    }

    val markers = remember(photos) {
        photos.map { photo ->
            OsmMarkerData(
                id = photo.id.toString(),
                position = GeoPoint(photo.latitude, photo.longitude),
                onClick = { selectedPhoto = photo }
            )
        }
    }

    OsmMapScreenContent(
        markers = markers,
        onTakePhotoClick = {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            if (hasPermission) {
                val uri = createImageUri(context)
                tempUri = uri
                cameraLauncher.launch(uri)
            } else {
                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }
    )

    // Ask for a description after a photo is taken
    photoUri?.let { uri ->
        var description by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { photoUri = null },
            title = { Text("Describe this photo") },
            text = {
                OutlinedTextField(value = description, onValueChange = { description = it })
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.savePhoto(uri, description) { saved ->
                        if (!saved) {
                            Toast.makeText(context, "Couldn't get location", Toast.LENGTH_SHORT).show()
                        }
                    }
                    photoUri = null
                }) { Text("Save") }
            }
        )
    }

    // Show the photo and description when a marker is tapped
    selectedPhoto?.let { photo ->
        AlertDialog(
            onDismissRequest = { selectedPhoto = null },
            title = { Text(photo.description) },
            text = {
                Column {
                    AsyncImage(
                        model = photo.imageUri,
                        contentDescription = "Captured Photo",
                        modifier = Modifier.fillMaxWidth().height(250.dp),
                        contentScale = ContentScale.Fit
                    )
                    Text(DateFormat.getDateTimeInstance().format(Date(photo.timestamp)))
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedPhoto = null }) { Text("Close") }
            }
        )
    }
}

// 2. Stateless Content Composable
@Composable
fun OsmMapScreenContent(
    markers: List<OsmMarkerData>,
    onTakePhotoClick: () -> Unit
) {
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onTakePhotoClick) {
                Icon(
                    imageVector = Icons.Default.AddAPhoto,
                    contentDescription = "Take Photo"
                )
            }
        }
    ) { innerPadding ->
        OsmMapView(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            zoomLevel = 14.0,
            markers = markers,
            followUserLocation = true
        )
    }
}