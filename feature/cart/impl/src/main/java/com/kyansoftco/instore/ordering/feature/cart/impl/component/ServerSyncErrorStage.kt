package com.kyansoftco.instore.ordering.feature.cart.impl.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButton
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButtonDefaults
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppDimensions
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppTypography
import com.kyansoftco.instore.ordering.core.ui.util.DevicePreviews
import com.kyansoftco.instore.ordering.feature.cart.api.R

private const val ERROR_ICON_CONTAINER_ALPHA = 0.12f
private const val ERROR_CARD_BORDER_ALPHA = 0.35f
private const val ERROR_ICON_TO_TILE_RATIO = 0.55f

@Composable
internal fun ServerSyncErrorStage(
    message: String,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current
    val colorScheme = MaterialTheme.colorScheme
    val iconTileSize = dimens.iconTileSize
    val iconSize = iconTileSize * ERROR_ICON_TO_TILE_RATIO

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(dimens.radiusLarge),
            color = colorScheme.surfaceContainerLow,
            border = BorderStroke(
                width = dimens.borderWidth,
                color = colorScheme.error.copy(alpha = ERROR_CARD_BORDER_ALPHA),
            ),
            modifier = Modifier
                .widthIn(max = dimens.maxContentWidth)
                .fillMaxWidth()
                .padding(horizontal = dimens.paddingSmall),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimens.paddingLarge),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
            ) {
                Box(
                    modifier = Modifier
                        .size(iconTileSize)
                        .background(
                            color = colorScheme.error.copy(alpha = ERROR_ICON_CONTAINER_ALPHA),
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = AppIcons.Warning,
                        contentDescription = null,
                        tint = colorScheme.error,
                        modifier = Modifier.size(iconSize),
                    )
                }

                Text(
                    text = stringResource(R.string.feature_cart_api_server_sync_error_title),
                    style = typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )

                if (message.isNotBlank()) {
                    Text(
                        text = message,
                        style = typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }

                Spacer(modifier = Modifier.height(dimens.paddingExtraSmall))

                KyanButton(
                    onClick = onRetryClick,
                    container = KyanButtonDefaults.orangeGradient(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimens.defaultButtonHeight),
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
                        ) {
                            Icon(
                                imageVector = AppIcons.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(dimens.iconSizeSmall),
                            )
                            Text(
                                text = stringResource(R.string.feature_cart_api_retry),
                                style = typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    },
                )
            }
        }
    }
}

@DevicePreviews
@Composable
private fun ServerSyncErrorStagePreview() {
    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(KyanTheme.dimens.paddingMedium),
            ) {
                ServerSyncErrorStage(
                    message = "اتصال با سرور برقرار نشد. لطفاً دوباره تلاش کنید.",
                    onRetryClick = {},
                )
            }
        }
    }
}
