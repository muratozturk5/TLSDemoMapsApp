package com.muratozturk.tlsdemomapapp.data.repository

import com.google.android.gms.maps.model.LatLng
import com.muratozturk.tlsdemomapapp.common.networking.DataError
import com.muratozturk.tlsdemomapapp.data.source.remote.MapsService
import com.muratozturk.tlsdemomapapp.domain.model.Route
import com.muratozturk.tlsdemomapapp.domain.repository.MapRepository
import com.muratozturk.tlsdemomapapp.common.networking.Result
import com.muratozturk.tlsdemomapapp.common.networking.map
import com.muratozturk.tlsdemomapapp.common.networking.safeCall
import com.muratozturk.tlsdemomapapp.data.mappers.toDomain
import javax.inject.Inject

class MapRepositoryImpl @Inject constructor (private val mapsService: MapsService) : MapRepository {
    override suspend fun getDirections(
        origin: LatLng,
        destination: LatLng
    ): Result<Route, DataError.Remote> {
        val originArg = "${origin.latitude},${origin.longitude}"
        val destArg = "${destination.latitude},${destination.longitude}"

        return safeCall { mapsService.getDirections(originArg, destArg) }
            .map { dto -> dto.toDomain() }
    }
}