package com.muratozturk.tlsdemomapapp.data.source.remote

import com.muratozturk.tlsdemomapapp.BuildConfig
import com.muratozturk.tlsdemomapapp.common.Constants
import com.muratozturk.tlsdemomapapp.data.dto.DirectionsDto
import retrofit2.Response
import retrofit2.http.POST
import retrofit2.http.Query


interface MapsService {

    @POST(Constants.EndPoints.DIRECTIONS)
    suspend fun getDirections(
        @Query("origin") originLatLng: String,
        @Query("destination") destinationLatLang: String,
        @Query("key") apiKey: String = BuildConfig.MAPS_API_KEY
    ): Response<DirectionsDto>

}