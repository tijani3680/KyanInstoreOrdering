package com.kyansoftco.instore.ordering.core.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme

object KyanIconTileDefaults {
    /** Set this to the corner radius your design uses for icon tiles. */
    val CornerRadius: Dp = 12.dp

    /** Outer tile size: the icon keeps `iconSizeExtraLarge`, with [contentPadding] around it. */
    val size: Dp
        @Composable get() = KyanTheme.dimens.iconTileSize + contentPadding * 2

    val contentPadding: Dp
        @Composable get() = KyanTheme.dimens.paddingSmall
}

/**
 * A rounded, colored square with an icon centered inside it. This is the core overload;
 * the [iconRes] and [imageVector] overloads below just build a [Painter] and call it.
 *
 * @param contentDescription Pass null when the icon is decorative (e.g. a text label already sits
 * next to it), so screen readers don't announce the same thing twice.
 * @param size Outer tile size (width = height). The icon area is `size - 2 * contentPadding`.
 * @param contentPadding Space between the tile edge and the icon.
 * @param colorFilter Optional tint applied to the icon.
 */
@Composable
fun KyanIconTile(
    painter: Painter,
    contentDescription: String?,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = KyanIconTileDefaults.size,
    contentPadding: Dp = KyanIconTileDefaults.contentPadding,
    cornerRadius: Dp = KyanIconTileDefaults.CornerRadius,
    contentScale: ContentScale = ContentScale.Fit,
    colorFilter: ColorFilter? = null,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(backgroundColor),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painter,
            contentDescription = contentDescription,
            contentScale = contentScale,
            colorFilter = colorFilter,
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
        )
    }
}

/**
 * Tile for a drawable resource.
 *
 * @param tint Leave as [Color.Unspecified] to draw the drawable in its own colors. When set, EVERY
 * pixel is recolored, so use it only for single-color icons (e.g. a monochrome vector drawable),
 * not for multi-color images.
 */
@Composable
fun KyanIconTile(
    @DrawableRes iconRes: Int,
    contentDescription: String?,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
    size: Dp = KyanIconTileDefaults.size,
    contentPadding: Dp = KyanIconTileDefaults.contentPadding,
    cornerRadius: Dp = KyanIconTileDefaults.CornerRadius,
    contentScale: ContentScale = ContentScale.Fit,
) {
    KyanIconTile(
        painter = painterResource(id = iconRes),
        contentDescription = contentDescription,
        backgroundColor = backgroundColor,
        modifier = modifier,
        size = size,
        contentPadding = contentPadding,
        cornerRadius = cornerRadius,
        contentScale = contentScale,
        colorFilter = tint.toTintFilterOrNull(),
    )
}

/** Tile for an [ImageVector] (e.g. `AppIcons.QrCodeScanner`). [tint] works like the drawable overload. */
@Composable
fun KyanIconTile(
    imageVector: ImageVector,
    contentDescription: String?,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
    size: Dp = KyanIconTileDefaults.size,
    contentPadding: Dp = KyanIconTileDefaults.contentPadding,
    cornerRadius: Dp = KyanIconTileDefaults.CornerRadius,
    contentScale: ContentScale = ContentScale.Fit,
) {
    KyanIconTile(
        painter = rememberVectorPainter(imageVector),
        contentDescription = contentDescription,
        backgroundColor = backgroundColor,
        modifier = modifier,
        size = size,
        contentPadding = contentPadding,
        cornerRadius = cornerRadius,
        contentScale = contentScale,
        colorFilter = tint.toTintFilterOrNull(),
    )
}

private fun Color.toTintFilterOrNull(): ColorFilter? =
    if (isSpecified) ColorFilter.tint(this) else null
