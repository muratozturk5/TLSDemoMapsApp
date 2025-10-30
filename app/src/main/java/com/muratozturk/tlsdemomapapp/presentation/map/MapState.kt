package com.muratozturk.tlsdemomapapp.presentation.map

import com.google.android.gms.maps.model.LatLng


data class MapState(
    val routeCoordinates: List<List<LatLng>> = emptyList(),
    val originLatLng: LatLng? = null,
    val destinationLatLng: LatLng? = null,
    val isLoading: Boolean? = false,
    val currentStep: CurrentStep? = CurrentStep.SetOriginCoordinates
)

enum class CurrentStep {
    SetOriginCoordinates,
    SetDestinationCoordinates,
    DrawPath
}