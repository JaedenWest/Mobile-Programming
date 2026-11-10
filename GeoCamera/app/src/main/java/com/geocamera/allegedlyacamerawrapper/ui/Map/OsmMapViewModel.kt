package com.geocamera.allegedlyacamerawrapper.ui.Map

import android.annotation.SuppressLint
import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.geocamera.allegedlyacamerawrapper.data.local.Photo
import com.geocamera.allegedlyacamerawrapper.data.repository.PhotoRepository
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject


/**
 * Provides the list of saved photos
 * and saves new photos with the user's current location.
 */
@HiltViewModel
class OsmMapViewModel @Inject constructor(
    application: Application,
    private val repository: PhotoRepository
) : AndroidViewModel(application) {

    // used to get the current location.
    private val fusedLocationClient =
        LocationServices.getFusedLocationProviderClient(application)

    /**
     * All saved photos. Updates automatically whenever a photo is added,
     * so the map's markers stay in sync with the database.
     */
    val photos: StateFlow<List<Photo>> = repository.getAllPhotos()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    /**
     * Gets the current location, then saves the photo with that location,
     * the current time, and the user's description.
     *
     * Location permission must already be granted before calling this.
     *
     * imageUri where the camera saved the image.
     * description text the user entered about the photo.
     * onResult called with true if the photo was saved, false if the
     *                 location could not be found.
     */
    @SuppressLint("MissingPermission")
    fun savePhoto(imageUri: Uri, description: String, onResult: (Boolean) -> Unit) {
        val timestamp = System.currentTimeMillis()

        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            CancellationTokenSource().token
        ).addOnSuccessListener { location ->
            if (location == null) {
                onResult(false)
                return@addOnSuccessListener
            }
            viewModelScope.launch {
                repository.addPhoto(
                    Photo(
                        imageUri = imageUri.toString(),
                        latitude = location.latitude,
                        longitude = location.longitude,
                        timestamp = timestamp,
                        description = description
                    )
                )
                onResult(true)
            }
        }.addOnFailureListener {
            onResult(false)
        }
    }
}