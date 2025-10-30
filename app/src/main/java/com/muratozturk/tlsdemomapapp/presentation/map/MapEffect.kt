package com.muratozturk.tlsdemomapapp.presentation.map

sealed interface MapEffect {
    data class ShowErrorAlert(val errorMessage: String) : MapEffect
}