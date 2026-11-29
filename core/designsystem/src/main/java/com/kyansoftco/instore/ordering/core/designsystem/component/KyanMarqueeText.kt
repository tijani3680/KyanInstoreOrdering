package com.kyansoftco.instore.ordering.core.designsystem.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.MarqueeAnimationMode
import androidx.compose.foundation.MarqueeSpacing
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

// =============================================================================
// 1. MODE
// =============================================================================

/** نوع حرکت متن وقتی در عرض موجود جا نمی‌شود. */
enum class KyanMarqueeMode {
    /**
     * از ابتدا تا انتهای متن حرکت می‌کند، در انتها مکث می‌کند، به ابتدا برمی‌گردد،
     * دوباره مکث می‌کند و از نو شروع می‌کند.
     */
    ScrollToEnd,

    /** چرخش پیوسته‌ی متن (همان `basicMarquee`): متن از طرف دیگر دوباره وارد می‌شود. */
    Loop,
}

// =============================================================================
// 2. MARQUEE TEXT (متن تک‌خطی متحرک)
// =============================================================================

/**
 * متن تک‌خطی که اگر در عرض موجود جا نشد، به‌جای سه‌نقطه یا شکستن خط حرکت می‌کند.
 * اگر جا شد، ثابت می‌ماند.
 *
 * @param text متن نمایشی.
 * @param modifier مدیفایر بیرونی. برای گرفتن عرض باقی‌مانده در Row از `Modifier.weight(1f)` استفاده کنید.
 * @param style استایل پایه‌ی متن؛ پیش‌فرض `bodyMedium` از تم.
 * @param color رنگ متن؛ اگر Unspecified باشد، از [style] و بعد از LocalContentColor خوانده می‌شود.
 * @param fontSize / [fontWeight] / [fontStyle] / [textAlign] / [letterSpacing]: override روی [style].
 * @param enabled اگر false باشد، حرکت خاموش می‌شود و متن با [disabledOverflow] بریده می‌شود.
 * @param disabledOverflow نوع بریدن متن وقتی [enabled] برابر false است.
 * @param maxLines فقط وقتی [enabled] برابر false است اعمال می‌شود؛ در حالت متحرک همیشه ۱ خط است.
 * @param mode [KyanMarqueeMode.ScrollToEnd] (پیش‌فرض) یا [KyanMarqueeMode.Loop].
 * @param iterations تعداد دفعات تکرار. پیش‌فرض بی‌نهایت.
 * @param delayMillis مکث در انتهای متن، قبل از برگشت به ابتدا (در Loop: مکث بین دو تکرار).
 * @param initialDelayMillis مکث در ابتدای متن، قبل از شروع هر دور حرکت.
 * @param velocity سرعت حرکت (dp بر ثانیه).
 * @param animationMode فقط برای [KyanMarqueeMode.Loop]: فوری یا فقط وقتی فوکوس دارد.
 * @param spacing فقط برای [KyanMarqueeMode.Loop]: فاصله‌ی بین انتهای متن و شروع تکرار بعدی.
 * @param onTextLayout گزارش layout متن.
 */
@Composable
fun KyanMarqueeText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = KyanMarqueeDefaults.textStyle,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    fontStyle: FontStyle? = null,
    textAlign: TextAlign? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    enabled: Boolean = true,
    disabledOverflow: TextOverflow = TextOverflow.Ellipsis,
    maxLines: Int = 1,
    mode: KyanMarqueeMode = KyanMarqueeDefaults.mode,
    iterations: Int = KyanMarqueeDefaults.ITERATIONS,
    delayMillis: Int = KyanMarqueeDefaults.DELAY_MILLIS,
    initialDelayMillis: Int = KyanMarqueeDefaults.INITIAL_DELAY_MILLIS,
    velocity: Dp = KyanMarqueeDefaults.velocity,
    animationMode: MarqueeAnimationMode = KyanMarqueeDefaults.animationMode,
    spacing: Dp = KyanMarqueeDefaults.spacing,
    onTextLayout: (TextLayoutResult) -> Unit = {},
) {
    Text(
        text = text,
        modifier = modifier.kyanMarquee(
            enabled = enabled,
            mode = mode,
            iterations = iterations,
            delayMillis = delayMillis,
            initialDelayMillis = initialDelayMillis,
            velocity = velocity,
            animationMode = animationMode,
            spacing = spacing,
        ),
        color = color,
        fontSize = fontSize,
        fontStyle = fontStyle,
        fontWeight = fontWeight,
        letterSpacing = letterSpacing,
        textAlign = textAlign,
        overflow = if (enabled) TextOverflow.Clip else disabledOverflow,
        softWrap = !enabled,
        maxLines = if (enabled) 1 else maxLines,
        onTextLayout = onTextLayout,
        style = style,
    )
}

/** نسخه‌ی [AnnotatedString] برای متن‌های چندرنگ/چندوزنه. */
@Composable
fun KyanMarqueeText(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    style: TextStyle = KyanMarqueeDefaults.textStyle,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    fontStyle: FontStyle? = null,
    textAlign: TextAlign? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    enabled: Boolean = true,
    disabledOverflow: TextOverflow = TextOverflow.Ellipsis,
    maxLines: Int = 1,
    mode: KyanMarqueeMode = KyanMarqueeDefaults.mode,
    iterations: Int = KyanMarqueeDefaults.ITERATIONS,
    delayMillis: Int = KyanMarqueeDefaults.DELAY_MILLIS,
    initialDelayMillis: Int = KyanMarqueeDefaults.INITIAL_DELAY_MILLIS,
    velocity: Dp = KyanMarqueeDefaults.velocity,
    animationMode: MarqueeAnimationMode = KyanMarqueeDefaults.animationMode,
    spacing: Dp = KyanMarqueeDefaults.spacing,
    onTextLayout: (TextLayoutResult) -> Unit = {},
) {
    Text(
        text = text,
        modifier = modifier.kyanMarquee(
            enabled = enabled,
            mode = mode,
            iterations = iterations,
            delayMillis = delayMillis,
            initialDelayMillis = initialDelayMillis,
            velocity = velocity,
            animationMode = animationMode,
            spacing = spacing,
        ),
        color = color,
        fontSize = fontSize,
        fontStyle = fontStyle,
        fontWeight = fontWeight,
        letterSpacing = letterSpacing,
        textAlign = textAlign,
        overflow = if (enabled) TextOverflow.Clip else disabledOverflow,
        softWrap = !enabled,
        maxLines = if (enabled) 1 else maxLines,
        onTextLayout = onTextLayout,
        style = style,
    )
}

// =============================================================================
// 3. MODIFIER (برای استفاده روی هر Text یا کامپوننت دیگر)
// =============================================================================

/**
 * رفتار مارکی را به‌صورت Modifier می‌دهد تا روی هر Text یا کامپوننت دیگری هم قابل استفاده باشد.
 * وقتی [enabled] برابر false است هیچ تغییری نمی‌دهد.
 *
 * نکته: مدیفایر باید عرض محدود داشته باشد (مثلاً `fillMaxWidth()` یا `weight(1f)` قبل از آن)،
 * وگرنه محتوا هیچ‌وقت سرریز نمی‌شود و حرکتی هم اتفاق نمی‌افتد.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Modifier.kyanMarquee(
    enabled: Boolean = true,
    mode: KyanMarqueeMode = KyanMarqueeDefaults.mode,
    iterations: Int = KyanMarqueeDefaults.ITERATIONS,
    delayMillis: Int = KyanMarqueeDefaults.DELAY_MILLIS,
    initialDelayMillis: Int = KyanMarqueeDefaults.INITIAL_DELAY_MILLIS,
    velocity: Dp = KyanMarqueeDefaults.velocity,
    animationMode: MarqueeAnimationMode = KyanMarqueeDefaults.animationMode,
    spacing: Dp = KyanMarqueeDefaults.spacing,
): Modifier = when {
    !enabled -> this

    mode == KyanMarqueeMode.Loop -> basicMarquee(
        iterations = iterations,
        animationMode = animationMode,
        repeatDelayMillis = delayMillis,
        initialDelayMillis = initialDelayMillis,
        spacing = MarqueeSpacing(spacing),
        velocity = velocity,
    )

    else -> scrollToEndMarquee(
        iterations = iterations,
        startDelayMillis = initialDelayMillis,
        endDelayMillis = delayMillis,
        velocity = velocity,
    )
}

/**
 * پیاده‌سازی [KyanMarqueeMode.ScrollToEnd] با ScrollState:
 * مکث ابتدا ← حرکت خطی تا انتهای متن ← مکث انتها ← پرش به ابتدا ← از نو.
 * اسکرول دستی کاربر خاموش است. جهت (RTL/LTR) را خودِ horizontalScroll رعایت می‌کند.
 */
@Composable
private fun Modifier.scrollToEndMarquee(
    iterations: Int,
    startDelayMillis: Int,
    endDelayMillis: Int,
    velocity: Dp,
): Modifier {
    val scrollState = rememberScrollState()
    val velocityPx = with(LocalDensity.current) { velocity.toPx() }.coerceAtLeast(1f)

    // قبل از اولین layout مقدار maxValue برابر Int.MAX_VALUE است؛ با تغییر متن یا
    // عرض، مقدار عوض می‌شود و افکت از نو شروع می‌شود.
    val maxValue = scrollState.maxValue

    LaunchedEffect(maxValue, iterations, startDelayMillis, endDelayMillis, velocityPx) {
        scrollState.scrollTo(0)
        if (maxValue <= 0 || maxValue == Int.MAX_VALUE) return@LaunchedEffect

        val durationMillis = (maxValue / velocityPx * 1000f).toInt().coerceAtLeast(1)

        var completed = 0
        while (completed < iterations) {
            delay(startDelayMillis.toLong().milliseconds)
            scrollState.animateScrollTo(
                value = maxValue,
                animationSpec = tween(durationMillis = durationMillis, easing = LinearEasing),
            )
            delay(endDelayMillis.toLong().milliseconds)
            scrollState.scrollTo(0)
            completed++
        }
    }

    return horizontalScroll(state = scrollState, enabled = false)
}

// =============================================================================
// 4. DEFAULTS
// =============================================================================

object KyanMarqueeDefaults {
    /** بی‌نهایت. */
    const val ITERATIONS = Int.MAX_VALUE

    /** مکث در انتهای متن، قبل از برگشت به ابتدا. */
    const val DELAY_MILLIS = 3_500

    /** مکث در ابتدای متن، قبل از شروع هر دور حرکت. */
    const val INITIAL_DELAY_MILLIS = 5_000

    val mode: KyanMarqueeMode = KyanMarqueeMode.Loop

    val animationMode: MarqueeAnimationMode = MarqueeAnimationMode.Immediately

    /** فقط برای حالت Loop. */
    val spacing: Dp = 32.dp

    val velocity: Dp = 30.dp

    val textStyle: TextStyle
        @Composable
        get() = MaterialTheme.typography.bodyMedium
}

// =============================================================================
// 5. PREVIEWS
// =============================================================================

@ThemePreviews
@Composable
private fun KyanMarqueeTextPreview() {
    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // جا می‌شود: ثابت می‌ماند
                KyanMarqueeText(text = "شعبه مرکزی", modifier = Modifier.fillMaxWidth())

                // جا نمی‌شود: تا انتها می‌رود، مکث می‌کند، برمی‌گردد
                KyanMarqueeText(
                    text = "فروشگاه بسیار بزرگ و طولانی شعبه شمال شرق شهر تهران، خیابان اصلی",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(160.dp),
                )

                // حالت چرخش پیوسته
                KyanMarqueeText(
                    text = "فروشگاه بسیار بزرگ و طولانی شعبه شمال شرق شهر تهران، خیابان اصلی",
                    mode = KyanMarqueeMode.Loop,
                    modifier = Modifier.width(160.dp),
                )

                // غیرفعال: با سه‌نقطه بریده می‌شود
                KyanMarqueeText(
                    text = "فروشگاه بسیار بزرگ و طولانی شعبه شمال شرق شهر تهران، خیابان اصلی",
                    enabled = false,
                    modifier = Modifier.width(160.dp),
                )
            }
        }
    }
}
