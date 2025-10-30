package com.muratozturk.tlsdemomapapp.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.muratozturk.tlsdemomapapp.presentation.map.MapScreen
import com.muratozturk.tlsdemomapapp.presentation.theme.TLSDemoMapAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            TLSDemoMapAppTheme {
                MapScreen()
            }

        }
    }

}