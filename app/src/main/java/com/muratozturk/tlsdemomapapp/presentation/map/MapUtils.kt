package com.muratozturk.tlsdemomapapp.presentation.map

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import kotlin.math.*
import androidx.core.graphics.createBitmap

internal fun linearInterpolate(a: LatLng, b: LatLng, t: Double): LatLng {
    return LatLng(
        a.latitude + (b.latitude - a.latitude) * t,
        a.longitude + (b.longitude - a.longitude) * t
    )
}

internal fun haversineDistanceMeters(a: LatLng, b: LatLng): Double {
    val R = 6371000.0
    val dLat = Math.toRadians(b.latitude - a.latitude)
    val dLon = Math.toRadians(b.longitude - a.longitude)
    val lat1 = Math.toRadians(a.latitude)
    val lat2 = Math.toRadians(b.latitude)
    val h = sin(dLat / 2).pow(2) + cos(lat1) * cos(lat2) * sin(dLon / 2).pow(2)
    return 2 * R * asin(sqrt(h))
}

internal fun computeBearing(a: LatLng, b: LatLng): Float {
    val lat1 = Math.toRadians(a.latitude)
    val lat2 = Math.toRadians(b.latitude)
    val dLon = Math.toRadians(b.longitude - a.longitude)
    val y = sin(dLon) * cos(lat2)
    val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
    val brng = (Math.toDegrees(atan2(y, x)) + 360.0) % 360.0
    return brng.toFloat()
}

fun bitmapDescriptorFromVector(
    context: Context,
    @DrawableRes vectorResId: Int,
    targetWidthPx: Int? = null,
    targetHeightPx: Int? = null
): BitmapDescriptor {
    val drawable: Drawable =
        ContextCompat.getDrawable(context, vectorResId)
            ?: return BitmapDescriptorFactory.defaultMarker()

    val width = targetWidthPx ?: drawable.intrinsicWidth
    val height = targetHeightPx ?: drawable.intrinsicHeight

    drawable.setBounds(0, 0, width, height)

    val bm = createBitmap(width, height)
    val canvas = Canvas(bm)
    drawable.draw(canvas)

    return BitmapDescriptorFactory.fromBitmap(bm)
}

fun smoothPolyline(points: List<LatLng>, factor: Int = 10): List<LatLng> {
    if (points.size < 2) return points
    val smoothed = mutableListOf<LatLng>()
    for (i in 0 until points.lastIndex) {
        val a = points[i]
        val b = points[i + 1]
        // add interpolated points
        for (j in 0..factor) {
            val t = j / factor.toDouble()
            smoothed.add(linearInterpolate(a, b, t))
        }
    }
    smoothed.add(points.last())
    return smoothed
}
