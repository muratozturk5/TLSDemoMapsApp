package com.muratozturk.tlsdemomapapp.domain.repository

import com.google.android.gms.maps.model.LatLng
import com.muratozturk.tlsdemomapapp.common.networking.DataError
import com.muratozturk.tlsdemomapapp.domain.model.Route
import com.muratozturk.tlsdemomapapp.common.networking.Result


interface MapRepository {
    suspend fun getDirections(origin: LatLng, destination: LatLng): Result<Route, DataError.Remote>
}