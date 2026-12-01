package com.kyansoftco.instore.ordering.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.kyansoftco.instore.ordering.core.designsystem.R.drawable

@Composable
fun KyanLogo(
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(drawable.core_designsystem_kyan_logo_white),
        contentDescription = null,
        modifier = modifier,
        contentScale = ContentScale.Fit,
    )
}
