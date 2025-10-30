package com.muratozturk.tlsdemomapapp.presentation.map

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.muratozturk.tlsdemomapapp.common.MVIBaseViewModel
import com.muratozturk.tlsdemomapapp.common.networking.onError
import com.muratozturk.tlsdemomapapp.common.networking.onSuccess
import com.muratozturk.tlsdemomapapp.domain.repository.MapRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MapViewModel @Inject constructor(
    private val mapRepository: MapRepository,
    s: SavedStateHandle
) : MVIBaseViewModel<MapState, MapEvent, MapEffect>(s) {

    override fun initialState(savedStateHandle: SavedStateHandle) = MapState()

    override fun handleEvent(event: MapEvent) {
        when (event) {
            MapEvent.ClearMap -> {
                updateState {
                    copy(
                        routeCoordinates = emptyList(),
                        originLatLng = null,
                        destinationLatLng = null,
                        currentStep = CurrentStep.SetOriginCoordinates
                    )
                }
            }

            MapEvent.DrawRoute -> {
                getRoutePath()
            }

            is MapEvent.SetCoordinates -> {
                when (uiState.value.currentStep) {
                    CurrentStep.SetOriginCoordinates -> {
                        updateState {
                            copy(
                                originLatLng = event.coordinates,
                                currentStep = CurrentStep.SetDestinationCoordinates
                            )
                        }
                    }

                    CurrentStep.SetDestinationCoordinates -> {
                        updateState {
                            copy(
                                destinationLatLng = event.coordinates,
                                currentStep = CurrentStep.DrawPath
                            )
                        }
                    }

                    else -> {}
                }
            }
        }
    }

    private fun getRoutePath() {

        if (uiState.value.originLatLng == null || uiState.value.destinationLatLng == null) {
            return
        }

        viewModelScope.launch {
            updateState { copy(isLoading = true) }
            val pathResult = mapRepository.getDirections(
                origin = uiState.value.originLatLng!!,
                destination = uiState.value.destinationLatLng!!
            )

            pathResult.onSuccess { route ->
                updateState {
                    copy(
                        routeCoordinates = route.routePoints,
                        currentStep = null,
                        isLoading = false
                    )
                }
            }.onError { error ->
                sendEffect(MapEffect.ShowErrorAlert("Error Occurred While Get Directions"))
                updateState { copy(isLoading = false) }

            }

        }
    }

}