package com.muratozturk.tlsdemomapapp.presentation.map

import com.google.android.gms.maps.model.LatLng

sealed interface MapEvent {
    object DrawRoute : MapEvent
    object ClearMap : MapEvent
    data class SetCoordinates(val coordinates: LatLng?) : MapEvent
}
