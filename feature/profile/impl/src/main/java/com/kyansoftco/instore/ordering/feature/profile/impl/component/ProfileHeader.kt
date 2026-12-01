package com.kyansoftco.instore.ordering.feature.profile.impl.component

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanMarqueeText
import com.kyansoftco.instore.ordering.core.designsystem.component.kyanPrimaryGradientBrush
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.ui.VectorUserAvatar
import com.kyansoftco.instore.ordering.core.ui.util.DevicePreviews
import com.kyansoftco.instore.ordering.feature.profile.api.R

private const val HEADER_GREETING_ALPHA = 0.85f

// اندازه‌ی آواتار = iconSizeExtraLarge × این ضریب
private const val AVATAR_SIZE_FACTOR = 1.35f

/** لبه‌ی پایینی هدر: قوسی که وسط آن به اندازه‌ی [curveDepth] بالاتر از کناره‌هاست. */
private class HeaderArchShape(private val curveDepth: Dp) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val depth = with(density) { curveDepth.toPx() }
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width, size.height)
            // نقطه‌ی کنترل دو برابر عمق است تا رأس منحنی دقیقاً به اندازه‌ی depth بالا بیاید
            quadraticTo(size.width / 2f, size.height - depth * 2f, 0f, size.height)
            close()
        }
        return Outline.Generic(path)
    }
}

/** هدر پروفایل: آواتار، خوش‌آمدگویی، نام کاربر و منوی عملیات روی گرادیانت برند با لبه‌ی قوسی. */
@Composable
internal fun ProfileHeader(
    userName: String,
    isLoggingOut: Boolean,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val colorScheme = MaterialTheme.colorScheme

    // عمق قوس پایین هدر با شعاع گوشه‌های دستگاه مقیاس می‌گیرد
    val curveDepth = dimens.radiusExtraLarge
    val headerShape = remember(curveDepth) { HeaderArchShape(curveDepth) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(brush = kyanPrimaryGradientBrush(), shape = headerShape),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = dimens.maxContentWidth)
                .fillMaxWidth()
                .padding(horizontal = dimens.paddingLarge)
                .padding(
                    top = dimens.paddingLarge,
                    bottom = curveDepth + dimens.paddingLarge,
                ),
            verticalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                // در چیدمان راست‌به‌چپ، اولین فرزند سمت راست قرار می‌گیرد
                Row(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
                ) {
                    VectorUserAvatar(
                        modifier = Modifier.size(dimens.iconSizeExtraLarge * AVATAR_SIZE_FACTOR),
                    )

                    Column(
                        modifier = Modifier.weight(1f, fill = false),
                        horizontalAlignment = Alignment.Start,
                    ) {
                        Text(
                            text = stringResource(R.string.feature_profile_api_welcome),
                            style = MaterialTheme.typography.bodyLarge,
                            color = colorScheme.onPrimary.copy(alpha = HEADER_GREETING_ALPHA),
                        )
                        Spacer(Modifier.height(dimens.paddingExtraSmall))
                        KyanMarqueeText(
                            text = userName,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = colorScheme.onPrimary,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                ProfileActionsMenu(
                    isLoggingOut = isLoggingOut,
                    onLogoutClick = onLogoutClick,
                    modifier = Modifier.padding(start = dimens.paddingMedium),
                )
            }
        }
    }
}

@DevicePreviews
@Composable
private fun ProfileHeaderPreview() {
    KyanTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            ProfileHeader(
                userName = "رضا نوری",
                isLoggingOut = false,
                onLogoutClick = {},
            )
        }
    }
}

@DevicePreviews
@Composable
private fun ProfileHeaderLongNamePreview() {
    KyanTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            ProfileHeader(
                userName = "محمدرضا عبدالهی‌نژاد فروشنده‌ی ارشد شعبه‌ی مرکزی",
                isLoggingOut = true,
                onLogoutClick = {},
            )
        }
    }
}
