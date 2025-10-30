package com.muratozturk.tlsdemomapapp.presentation.map

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontWeight.Companion.SemiBold
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.JointType
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.RoundCap
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerInfoWindow
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import com.muratozturk.tlsdemomapapp.R
import com.muratozturk.tlsdemomapapp.presentation.map.components.IconButton
import com.muratozturk.tlsdemomapapp.presentation.map.components.MapActionButton
import com.muratozturk.tlsdemomapapp.presentation.theme.Blue
import com.muratozturk.tlsdemomapapp.presentation.theme.Green
import com.muratozturk.tlsdemomapapp.presentation.theme.Red
import kotlinx.coroutines.delay
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun MapScreen(
    viewModel: MapViewModel = hiltViewModel<MapViewModel>()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackBarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is MapEffect.ShowErrorAlert -> {
                    snackBarHostState.showSnackbar(
                        message = effect.errorMessage,
                        duration = SnackbarDuration.Short
                    )
                }
            }
        }
    }

    MapScreenContent(uiState, { viewModel.handleEvent(it) })
}

@Composable
fun MapScreenContent(
    uiState: MapState,
    onEvent: (MapEvent) -> Unit
) {

    Box(modifier = Modifier.fillMaxSize()) {
        val cityCenter = LatLng(40.18348212683254, 29.061688427796803)
        val cameraPositionState = rememberCameraPositionState {
            position = CameraPosition.fromLatLngZoom(cityCenter, 15f)
        }
        val markerState = rememberUpdatedMarkerState(position = cameraPositionState.position.target)

        val carStart = uiState.originLatLng ?: cityCenter
        val carMarkerState = remember { MarkerState(position = carStart) }
        var isSimulating by remember { mutableStateOf(false) }
        var keepCameraOnCar by remember { mutableStateOf(true) }
        var showCarInfo by remember { mutableStateOf(false) }
        val context = androidx.compose.ui.platform.LocalContext.current
        val carIcon = remember {
            bitmapDescriptorFromVector(context, R.drawable.user_location)
        }

        LaunchedEffect(isSimulating, uiState.routeCoordinates) {
            if (!isSimulating) return@LaunchedEffect
            val polylines = uiState.routeCoordinates
            if (polylines.isEmpty()) return@LaunchedEffect

            val path = buildList {
                polylines.forEach { addAll(it) }
            }.distinct()

            if (path.size < 2) return@LaunchedEffect

            carMarkerState.position = path.first()
            if (keepCameraOnCar) {
                cameraPositionState.animate(
                    update = CameraUpdateFactory.newLatLngZoom(
                        path.first(),
                        16f
                    )
                )
            }

            val speedMetersPerSec = 12.0          // ~43 km/h.
            val stepTimeMs = 16L                   // ~60 FPS updates
            val stepMeters = speedMetersPerSec * (stepTimeMs / 1000.0)

            outer@ for (i in 0 until path.size - 1) {
                val a = path[i]
                val b = path[i + 1]
                val segLen = haversineDistanceMeters(a, b)
                if (segLen <= 0.01) continue

                val steps = max(1, (segLen / stepMeters).roundToInt())

                for (s in 1..steps) {
                    val t = s / steps.toDouble()
                    val p = linearInterpolate(a, b, t)
                    carMarkerState.position = p


                    if (keepCameraOnCar) {
                        cameraPositionState.move(
                            CameraUpdateFactory.newLatLng(p)
                        )
                    }
                    delay(stepTimeMs)
                    if (!isSimulating) break@outer
                }
            }

            isSimulating = false
        }


        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
        ) {
            when (uiState.currentStep) {
                CurrentStep.SetOriginCoordinates, CurrentStep.SetDestinationCoordinates -> {
                    Marker(state = markerState)
                }

                else -> {}
            }

            uiState.originLatLng?.let {
                Marker(
                    title = stringResource(R.string.origin),
                    state = MarkerState(position = it)
                )
            }

            uiState.destinationLatLng?.let {
                Marker(
                    title = stringResource(R.string.destination),
                    state = MarkerState(position = it)
                )
            }

            if (uiState.routeCoordinates.isNotEmpty()) {
                uiState.routeCoordinates.forEach { segment ->
                    Polyline(
                        points = smoothPolyline(segment, factor = 15),
                        color = Blue,
                        width = 30f,
                        jointType = JointType.ROUND,
                        startCap = RoundCap(),
                        endCap = RoundCap()
                    )
                }

                MarkerInfoWindow(
                    state = carMarkerState,
                    icon = carIcon,
                    onClick = { marker ->
                        showCarInfo = !marker.isInfoWindowShown
                        if (showCarInfo) marker.showInfoWindow() else marker.hideInfoWindow()
                        true
                    }
                ) { _ ->

                    Box {

                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = White),
                            border = BorderStroke(3.dp, Green),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            modifier = Modifier.background(Color.Transparent)
                        ) {
                            Column(
                                Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    stringResource(R.string.user),
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    stringResource(R.string.user_name)
                                )
                            }
                        }

                    }

                }

            }

        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {

            MapActionButton(
                modifier = Modifier.align(Alignment.BottomCenter),
                uiState.currentStep,
                isLoading = uiState.isLoading
            ) {
                when (uiState.currentStep) {
                    CurrentStep.SetOriginCoordinates, CurrentStep.SetDestinationCoordinates -> {
                        onEvent(
                            MapEvent.SetCoordinates(
                                coordinates = cameraPositionState.position.target
                            )
                        )
                    }

                    CurrentStep.DrawPath -> onEvent(MapEvent.DrawRoute)
                    null -> onEvent(MapEvent.ClearMap)
                }
            }

            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
                    .background(
                        White.copy(alpha = 0.9f),
                        RoundedCornerShape(16.dp)
                    )
                    .border(3.dp, White, RoundedCornerShape(16.dp))
                    .padding(10.dp)
            ) {
                Text(
                    text =
                        stringResource(R.string.app_name),
                    fontWeight = SemiBold,
                    textAlign = TextAlign.Center,
                    fontSize = 15.sp,
                )

                if (uiState.routeCoordinates.isNotEmpty()) {

                    Row {
                        IconButton(
                            modifier = Modifier
                                .weight(1f),
                            title = if (isSimulating) R.string.stop_ride else R.string.start_ride,
                            icon = R.drawable.car,
                            backgroundColor = if (isSimulating) Red else Green
                        ) {
                            isSimulating = !isSimulating
                        }

                        IconButton(
                            modifier = Modifier
                                .weight(1f),
                            title = if (keepCameraOnCar) R.string.free_camera else R.string.follow_user
                        ) {
                            keepCameraOnCar = !keepCameraOnCar
                        }
                    }


                }
            }


        }

    }
}


