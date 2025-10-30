package com.muratozturk.tlsdemomapapp.presentation.map.components

import android.widget.ProgressBar
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight.Companion.SemiBold
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muratozturk.tlsdemomapapp.R
import com.muratozturk.tlsdemomapapp.common.click
import com.muratozturk.tlsdemomapapp.presentation.map.CurrentStep
import com.muratozturk.tlsdemomapapp.presentation.theme.Green
import com.muratozturk.tlsdemomapapp.presentation.theme.Purple
import com.muratozturk.tlsdemomapapp.presentation.theme.Red

@Composable
fun MapActionButton(
    modifier: Modifier = Modifier,
    currentStep: CurrentStep?,
    isLoading: Boolean? = false,
    onClick: () -> Unit
) {
    val backgroundColor = when (currentStep) {
        CurrentStep.SetOriginCoordinates -> Green
        CurrentStep.SetDestinationCoordinates -> Red
        CurrentStep.DrawPath -> Purple
        null -> Red
    }

    val title = when (currentStep) {
        CurrentStep.SetOriginCoordinates -> R.string.set_origin
        CurrentStep.SetDestinationCoordinates -> R.string.set_destination
        CurrentStep.DrawPath -> R.string.draw_path
        null -> R.string.clear_map
    }

    val icon = when (currentStep) {
        CurrentStep.SetOriginCoordinates, CurrentStep.SetDestinationCoordinates -> R.drawable.location_pin
        CurrentStep.DrawPath -> R.drawable.two_way_direction
        null -> R.drawable.delete
    }

    Row(
        modifier = modifier
            .click(onClick)
            .padding(16.dp)
            .background(backgroundColor, RoundedCornerShape(35.dp))
            .padding(vertical = 14.dp, horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (isLoading == true) {
            CircularProgressIndicator(
                modifier = Modifier
                    .padding(end = 10.dp)
                    .size(22.dp),
                color = White,
                strokeWidth = 2.5.dp
            )
        } else {
            Icon(
                modifier = Modifier.padding(end = 10.dp)
                    .size(22.dp),
                painter = painterResource(icon),
                contentDescription = "",
                tint = White
            )
        }

        Text(
            text =
                stringResource(title), color = White,
            fontWeight = SemiBold,
            fontSize = 15.sp
        )
    }
}