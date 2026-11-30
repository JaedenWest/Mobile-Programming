package com.lifesbudget.domain
//Jaeden West
//this will hold the 6 body types of a car with a label and icon
//example(sedan, coupe)
//this way as the application expands I can add on easily

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirportShuttle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DirectionsCarFilled
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.ui.graphics.vector.ImageVector

enum class BodyType(val label: String, val icon: ImageVector) {
    SEDAN("Sedan", Icons.Filled.DirectionsCar),
    COUPE("Coupe", Icons.Filled.DirectionsCar),
    SUV("SUV", Icons.Filled.DirectionsCarFilled),
    TRUCK("Truck", Icons.Filled.LocalShipping),
    VAN("Van", Icons.Filled.AirportShuttle),
    MotorCycle("Motorcycle", Icons.Filled.TwoWheeler);

    companion object {
        //Room saves the body type as text and then turns it into a body type
        fun fromName(name: String): BodyType =
            entries.find { it.name == name } ?: SEDAN
    }

}