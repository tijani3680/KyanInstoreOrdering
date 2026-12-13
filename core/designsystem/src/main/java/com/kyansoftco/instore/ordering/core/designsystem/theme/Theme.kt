package com.kyansoftco.instore.ordering.core.designsystem.theme

import android.os.Build.VERSION
import android.os.Build.VERSION_CODES
import androidx.annotation.ChecksSdkIntAtLeast
import androidx.annotation.VisibleForTesting
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

/**
 * Light default theme color scheme (هماهنگ با سیستم طراحی اپ ثبت سفارش)
 *
 * رنگ اصلی اپ: سرمه‌ای (BrandNavy) → primary
 * رنگ تأکیدی/برند ثانویه: نارنجی (BrandPrimary) → secondary
 */
@VisibleForTesting
val LightDefaultColorScheme = lightColorScheme(
    primary = BrandNavy,
    onPrimary = TextOnPrimary,
    primaryContainer = BrandLightBlue,
    onPrimaryContainer = BrandNavy,
    secondary = BrandPrimary,
    onSecondary = TextOnPrimary,
    secondaryContainer = BrandSubtle,
    onSecondaryContainer = TextOnOrangeCream,
    tertiary = BrandBlue,
    onTertiary = TextOnPrimary,
    error = DeleteRed,
    onError = TextOnPrimary,
    errorContainer = DeleteRedContainer,
    onErrorContainer = StatusRedError,
    background = SurfaceCanvasWarm,
    onBackground = TextMain,
    surface = SurfaceCardWhite,
    onSurface = TextMain,
    surfaceVariant = SurfaceCardLocked,
    onSurfaceVariant = TextSub,
    outline = BorderCard,
    outlineVariant = DividerColor,
    scrim = ScrimDarkBlue,
)

/**
 * Dark default theme color scheme
 */
@VisibleForTesting
val DarkDefaultColorScheme = darkColorScheme(
    primary = BrandNavy,
    onPrimary = TextOnPrimary,
    primaryContainer = BrandLightBlue,
    onPrimaryContainer = BrandNavy,
    secondary = BrandPrimary,
    onSecondary = TextOnPrimary,
    secondaryContainer = BrandSubtle,
    onSecondaryContainer = TextOnOrangeCream,
    tertiary = BrandBlue,
    onTertiary = TextOnPrimary,
    error = DeleteRed,
    onError = TextOnPrimary,
    errorContainer = DeleteRedContainer,
    onErrorContainer = StatusRedError,
    background = SurfaceCanvasWarm,
    onBackground = TextMain,
    surface = SurfaceCardWhite,
    onSurface = TextMain,
    surfaceVariant = SurfaceCardLocked,
    onSurfaceVariant = TextSub,
    outline = BorderCard,
    outlineVariant = DividerColor,
    scrim = ScrimDarkBlue,
)

/**
 * Project theme.
 *
 * @param colorSchemeOverride اگر null نباشد، به‌جای ساختن اسکیمای رنگ از روی [darkTheme] و
 * [disableDynamicTheming]، همین اسکیما استفاده می‌شود. کاربرد اصلی: پنجره‌های جداگانه
 * (مثل Dialog) که باید دقیقاً رنگ‌های صفحه‌ی صدازننده را بگیرند و تم را با پارامترهای
 * پیش‌فرض از نو نسازند.
 */
@Composable
fun KyanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    androidTheme: Boolean = false,
    disableDynamicTheming: Boolean = true,
    detectionStrategy: DetectionStrategy = DetectionStrategy.STANDARD_DP,
    colorSchemeOverride: ColorScheme? = null,
    content: @Composable () -> Unit,
) {
    val colorScheme = colorSchemeOverride ?: when {
        !disableDynamicTheming && supportsDynamicTheming() -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        else -> if (darkTheme) DarkDefaultColorScheme else LightDefaultColorScheme
    }

    val gradientColors = defaultKyanGradientColors

    val defaultBackgroundTheme = BackgroundTheme(
        color = colorScheme.background,
        tonalElevation = 0.dp,
    )

    val tintTheme = TintTheme(colorScheme.primary)

    // هماهنگ‌سازی رنگ‌های وضعیت ExtendedColors با سیستم طراحی اپ ثبت سفارش
    val defaultExtendedColors = ExtendedColors(
        cardWarm = SurfaceCardLocked,
        cardLight = SurfaceCardCustomWarm,
        shadowColor = ShadowCardNavy,
        success = Success,
        warning = Warning,
        messageSuccess = MessageTypeColors(
            container = SuccessGreenContainer,
            onContainer = OnSuccessGreenContainer,
            accent = Green,
        ),
        messageError = MessageTypeColors(
            container = DeleteRedContainer,
            onContainer = OnErrorRedContainer,
            accent = DeleteRed,
        ),
        messageWarning = MessageTypeColors(
            container = BrandSubtle,
            onContainer = TextOnOrangeCream,
            accent = BrandPrimary,
        ),
        messageInfo = MessageTypeColors(
            container = BrandLightBlue,
            onContainer = BrandNavy,
            accent = BrandBlue,
        ),
    )

    val currentDensity = LocalDensity.current
    val effectiveDensity = remember(currentDensity, detectionStrategy) {
        when (detectionStrategy) {
            DetectionStrategy.KIOSK_HARDWARE -> Density(density = 1.0f, fontScale = 1.0f)

            DetectionStrategy.STANDARD_DP -> Density(
                density = currentDensity.density,
                fontScale = 1.0f,
            )
        }
    }

    CompositionLocalProvider(
        LocalDensity provides effectiveDensity,
        LocalGradientColors provides gradientColors,
        LocalBackgroundTheme provides defaultBackgroundTheme,
        LocalTintTheme provides tintTheme,
        LocalExtendedColors provides defaultExtendedColors,
    ) {
        ProvideDeviceConfiguration(strategy = detectionStrategy) {
            MaterialTheme(
                colorScheme = colorScheme,
                typography = LocalAppTypography.current,
                content = content,
            )
        }
    }
}

/**
 * برای دسترسی سریع به Dimens، Typography و ScreenSize در تمامی اسکرین‌ها
 */
object KyanTheme {

    val colors: ColorScheme
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme

    val dimens: AppDimensions
        @Composable
        @ReadOnlyComposable
        get() = LocalAppDimensions.current

    val typography
        @Composable
        @ReadOnlyComposable
        get() = LocalAppTypography.current

    val appScreenSize: AppScreenSize
        @Composable
        @ReadOnlyComposable
        get() = LocalScreenSize.current

    val extendedColors: ExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalExtendedColors.current
}

@ChecksSdkIntAtLeast(api = VERSION_CODES.S)
fun supportsDynamicTheming() = VERSION.SDK_INT >= VERSION_CODES.S
