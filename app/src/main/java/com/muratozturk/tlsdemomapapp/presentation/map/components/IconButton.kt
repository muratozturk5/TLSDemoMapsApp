package com.muratozturk.tlsdemomapapp.presentation.map.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight.Companion.SemiBold
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muratozturk.tlsdemomapapp.common.click
import com.muratozturk.tlsdemomapapp.presentation.theme.Purple

@Composable
fun IconButton(
    modifier: Modifier = Modifier,
    @StringRes title: Int,
    @DrawableRes icon: Int? = null,
    backgroundColor: Color = Purple,
    onClick: () -> Unit
) {

    Row(
        modifier = modifier
            .click(onClick)
            .padding(5.dp)
            .background(backgroundColor, RoundedCornerShape(35.dp))
            .padding(vertical = 14.dp, horizontal = 14.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        icon?.let {
            Icon(
                modifier = Modifier.padding(end = 10.dp),
                painter = painterResource(icon),
                contentDescription = "",
                tint = White
            )
        }

        Text(
            text =
                stringResource(title), color = White,
            fontWeight = SemiBold,
            textAlign = TextAlign.Center,
            fontSize = 15.sp
        )
    }
}