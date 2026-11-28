package com.kyansoftco.instore.ordering.core.designsystem.theme

import android.content.Context
import android.os.Build
import android.util.Size
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.kyansoftco.instore.ordering.core.designsystem.theme.AppDimensions
import kotlin.math.sqrt

enum class AppScreenSize {
    COMPACT,
    MEDIUM,
    EXPANDED,
    LARGE_FORMAT,
    ;

    val dimensions: AppDimensions
        get() = when (this) {
            COMPACT -> CompactDimensions
            MEDIUM -> MediumDimensions
            EXPANDED -> ExpandedDimensions
            LARGE_FORMAT -> LargeFormatDimensions
        }

    val typography
        get() = when (this) {
            COMPACT -> CompactTypography
            MEDIUM -> MediumTypography
            EXPANDED -> ExpandedTypography
            LARGE_FORMAT -> LargeFormatTypography
        }
}

/** Strategy used to classify the current device into an [AppScreenSize]. */
enum class DetectionStrategy {
    /** General-purpose apps: classifies by density-independent width (smallestScreenWidthDp). */
    STANDARD_DP,

    /** Industrial kiosks: classifies by physical screen size in inches + raw pixel fallback. */
    KIOSK_HARDWARE,
}

val LocalScreenSize = staticCompositionLocalOf { AppScreenSize.EXPANDED }

@Composable
fun ProvideDeviceConfiguration(
    strategy: DetectionStrategy = DetectionStrategy.KIOSK_HARDWARE,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current

    val screenSize = remember(configuration, strategy) {
        when (strategy) {
            DetectionStrategy.STANDARD_DP -> calculateStandardScreenSize(
                swDp = configuration.smallestScreenWidthDp,
            )

            DetectionStrategy.KIOSK_HARDWARE -> {
                val windowSize = getRawScreenPixels(context)
                calculateKioskScreenSize(
                    context = context,
                    widthPixels = windowSize.width,
                    heightPixels = windowSize.height,
                    swDp = configuration.smallestScreenWidthDp,
                )
            }
        }
    }

    CompositionLocalProvider(
        LocalScreenSize provides screenSize,
        LocalAppDimensions provides screenSize.dimensions,
        LocalAppTypography provides screenSize.typography,
        content = content,
    )
}

// -----------------------------------------------------------------------------
// HELPER FUNCTIONS
// -----------------------------------------------------------------------------

/** Standard Android classification, based on smallestScreenWidthDp. */
private fun calculateStandardScreenSize(swDp: Int): AppScreenSize {
    val validSwDp = swDp.takeIf { it > 0 } ?: 600
    return when {
        validSwDp < 360 -> AppScreenSize.COMPACT
        validSwDp < 600 -> AppScreenSize.MEDIUM
        validSwDp < 900 -> AppScreenSize.EXPANDED
        else -> AppScreenSize.LARGE_FORMAT
    }
}

/**
 * Hybrid Industrial-kiosk classification.
 * Handles both standard hardware and uncalibrated Chinese Kiosk boards where xdpi/ydpi
 * are invalid, preventing a 21"+ Kiosk from wrongly falling back to COMPACT.
 */
private fun calculateKioskScreenSize(
    context: Context,
    widthPixels: Int,
    heightPixels: Int,
    swDp: Int,
): AppScreenSize {
    val minPixels = minOf(widthPixels, heightPixels)
    val maxPixels = maxOf(widthPixels, heightPixels)
    val diagonalInches = physicalDiagonalInches(context, widthPixels, heightPixels)

    // 1. Safeguard against uncalibrated hardware boards (e.g. 1080x1920 Kiosk reporting ~6.8 inches)
    // If screen min dimension is Full HD (>= 1000px), it CANNOT be a small 5-6" POS PDA.
    if (minPixels >= 1000 && diagonalInches < 11.0) {
        return when {
            maxPixels >= 2160 || minPixels >= 1400 -> AppScreenSize.LARGE_FORMAT

            // 4K or 27"+ Kiosk
            maxPixels >= 1920 || minPixels >= 1080 -> AppScreenSize.EXPANDED

            // 15.6" - 21.5" Full HD Kiosk
            else -> AppScreenSize.MEDIUM
        }
    }

    // 2. Normal physical diagonal classification when xdpi/ydpi are reliable
    return when {
        diagonalInches < 7.0 -> AppScreenSize.COMPACT

        // <7" POS/PDA
        diagonalInches < 11.0 -> AppScreenSize.MEDIUM

        // 7-10" Tablet Kiosk
        diagonalInches < 19.0 -> AppScreenSize.EXPANDED

        // 11-18" Standalone Kiosk
        else -> AppScreenSize.LARGE_FORMAT // 19"+ Large Storefront Kiosk
    }
}

/**
 * Computes physical diagonal screen size in inches using display metrics.
 */
private fun physicalDiagonalInches(context: Context, widthPixels: Int, heightPixels: Int): Double {
    val metrics = context.resources.displayMetrics

    // Filter out corrupted/uncalibrated xdpi & ydpi reported by cheap RK3288/RK3399 boards
    val xdpi = metrics.xdpi.takeIf { it in 100f..500f } ?: metrics.densityDpi.toFloat().takeIf { it > 0f } ?: 160f
    val ydpi = metrics.ydpi.takeIf { it in 100f..500f } ?: metrics.densityDpi.toFloat().takeIf { it > 0f } ?: 160f

    val widthInches = widthPixels / xdpi
    val heightInches = heightPixels / ydpi
    return sqrt((widthInches * widthInches + heightInches * heightInches).toDouble())
}

/** Real physical screen resolution in pixels, independent of density scaling. */
private fun getRawScreenPixels(context: Context): Size {
    val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        val bounds = windowManager.currentWindowMetrics.bounds
        Size(bounds.width(), bounds.height())
    } else {
        @Suppress("DEPRECATION")
        val display = windowManager.defaultDisplay
        val realMetrics = android.util.DisplayMetrics()
        @Suppress("DEPRECATION")
        display.getRealMetrics(realMetrics)
        Size(realMetrics.widthPixels, realMetrics.heightPixels)
    }
}
