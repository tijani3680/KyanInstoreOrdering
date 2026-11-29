package com.kyansoftco.instore.ordering.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import coil.compose.AsyncImage
import coil.request.ImageRequest.Builder
import coil.size.Precision
import coil.size.Scale

/**
 * مقادیر پیش‌فرض [KyanBlurredBackdrop].
 */
object KyanBlurredBackdropDefaults {
    /** اندازه‌ی دیکد تصویر (پیکسل). عدد کمتر = بلور قوی‌تر. */
    const val DECODE_SIZE_PX: Int = 75

    /** ضریب saturation؛ ۱.۰ یعنی بدون تغییر. */
    const val SATURATION: Float = 1.15f

    /** آلفای اسکریم در بالا و پایین. */
    const val SCRIM_EDGE_ALPHA: Float = 0.45f

    /** آلفای اسکریم در وسط. */
    const val SCRIM_CENTER_ALPHA: Float = 0.65f
}

/**
 * بک‌دراپ بلورشده‌ی تصویر؛ روی همه‌ی نسخه‌های اندروید (API 24+) یکسان.
 *
 * روش: تصویر در اندازه‌ی کوچک ([decodeSizePx]) دیکد و با فیلتر bilinear تا اندازه‌ی
 * کامل بزرگ می‌شود. این کار بلور نرم می‌دهد، بدون RenderEffect و بدون هزینه‌ی GPU،
 * و حافظه‌ی مصرفی بیتمپ هم ناچیز است. روی آن یک افزایش ملایم saturation و یک
 * اسکریم گرادینتی عمودی اعمال می‌شود.
 *
 * کاربرد معمول: لایه‌ی زیرین یک تصویر با `ContentScale.Fit` برای پر کردن فضای خالی کناره‌ها.
 *
 * نکات:
 * - [model] باید داده‌ی خام تصویر باشد (URL، Uri، File، منبع drawable و ...)،
 *   نه یک `ImageRequest` آماده، چون خود کامپوننت درخواست را می‌سازد.
 * - در Preview (`LocalInspectionMode`) چیزی رندر نمی‌شود، چون Coil آنجا کار نمی‌کند.
 * - این کامپوننت placeholder و indicator ندارد؛ تا لود شدن تصویر فقط پس‌زمینه‌ی والد دیده می‌شود.
 *
 * @param model داده‌ی تصویر.
 * @param decodeSizePx اندازه‌ی دیکد (پیکسل)؛ باید بزرگ‌تر از صفر باشد.
 * @param saturation ضریب saturation.
 * @param scrimColor رنگ اسکریم؛ پیش‌فرض رنگ `surface` تم.
 * @param scrimEdgeAlpha آلفای اسکریم در بالا و پایین (۰..۱).
 * @param scrimCenterAlpha آلفای اسکریم در وسط (۰..۱).
 * @param crossfade اگر true باشد، ظاهر شدن تصویر با crossfade انجام می‌شود.
 */
@Composable
fun KyanBlurredBackdrop(
    model: Any?,
    modifier: Modifier = Modifier,
    decodeSizePx: Int = KyanBlurredBackdropDefaults.DECODE_SIZE_PX,
    saturation: Float = KyanBlurredBackdropDefaults.SATURATION,
    scrimColor: Color = MaterialTheme.colorScheme.surface,
    scrimEdgeAlpha: Float = KyanBlurredBackdropDefaults.SCRIM_EDGE_ALPHA,
    scrimCenterAlpha: Float = KyanBlurredBackdropDefaults.SCRIM_CENTER_ALPHA,
    crossfade: Boolean = true,
) {
    require(decodeSizePx > 0) { "decodeSizePx must be > 0, was $decodeSizePx" }

    if (LocalInspectionMode.current) return

    val context = LocalContext.current

    val request = remember(model, context, decodeSizePx, crossfade) {
        Builder(context)
            .data(model)
            .size(decodeSizePx)
            .scale(Scale.FILL)
            .precision(Precision.INEXACT)
            .crossfade(crossfade)
            .build()
    }

    val colorFilter = remember(saturation) {
        ColorFilter.colorMatrix(
            ColorMatrix().apply { setToSaturation(saturation) },
        )
    }

    val scrim = remember(scrimColor, scrimEdgeAlpha, scrimCenterAlpha) {
        Brush.verticalGradient(
            colors = listOf(
                scrimColor.copy(alpha = scrimEdgeAlpha),
                scrimColor.copy(alpha = scrimCenterAlpha),
                scrimColor.copy(alpha = scrimEdgeAlpha),
            ),
        )
    }

    Box(modifier = modifier) {
        AsyncImage(
            model = request,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            colorFilter = colorFilter,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(scrim),
        )
    }
}
