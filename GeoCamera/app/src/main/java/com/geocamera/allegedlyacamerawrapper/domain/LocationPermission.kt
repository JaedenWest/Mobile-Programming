package com.geocamera.allegedlyacamerawrapper.domain

//permissions
sealed interface LocationPermissionState {
    // Haven't checked or asked yet.
    data object Initial : LocationPermissionState

    // The user allowed location access.
    data object Granted : LocationPermissionState

    // The user denied location access.
    data object PermissionDenied : LocationPermissionState
}