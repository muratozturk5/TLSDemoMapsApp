package com.muratozturk.tlsdemomapapp.data.mappers

import com.muratozturk.tlsdemomapapp.data.dto.DirectionsDto
import com.muratozturk.tlsdemomapapp.domain.model.Route

fun DirectionsDto.toDomain(): Route {
    val polyLinePoints = try {
        this.routes[0].legs[0].steps.map { step ->
            step.polyline.decodePolyline(step.polyline.points)
        }
    } catch (e: Exception) {
        emptyList()
    }

    return Route(routePoints = polyLinePoints)
}