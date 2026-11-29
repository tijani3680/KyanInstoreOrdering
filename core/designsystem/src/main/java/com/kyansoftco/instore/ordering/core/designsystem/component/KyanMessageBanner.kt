package com.kyansoftco.instore.ordering.core.designsystem.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons.Filled
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.selects.onTimeout
import kotlinx.coroutines.selects.select
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Duration.Companion.milliseconds

private const val DEFAULT_AUTO_DISMISS_MS = 4_500L

/** نوع پیغام؛ رنگ کادر/آیکون بر همین اساس در [kioskMessageVisuals] انتخاب می‌شود. */
enum class KioskMessageType {
    Success,
    Error,
    Warning,
    Info,
}

data class KioskMessage(
    val text: String,
    val type: KioskMessageType = KioskMessageType.Info,
    val durationMs: Long = DEFAULT_AUTO_DISMISS_MS,
)

@Stable
class KioskMessageHostState {

    var currentMessage by mutableStateOf<KioskMessage?>(null)
        private set

    private val mutex = Mutex()
    private val manualDismiss = Channel<Unit>(Channel.CONFLATED)

    /**
     * پیغام را نشان می‌دهد و تا پایان `durationMs` یا صدا زده‌شدنِ [dismiss] معلق می‌ماند.
     * اگر همزمان چند پیغام صدا زده شود، به‌خاطر `mutex` به نوبت (صف‌وار) نمایش داده می‌شوند —
     * نه این‌که جدیدترین فوراً جایگزین قبلی شود.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    suspend fun showMessage(
        text: String,
        type: KioskMessageType = KioskMessageType.Info,
        durationMs: Long = DEFAULT_AUTO_DISMISS_MS,
    ) {
        mutex.withLock {
            manualDismiss.tryReceive()
            currentMessage = KioskMessage(text, type, durationMs)

            try {
                // منتظر ماندن برای پایان زمان یا بستن دستی
                select<Unit> {
                    onTimeout(durationMs.milliseconds) {}
                    manualDismiss.onReceive {}
                }
            } finally {
                // بلاک finally تضمین می‌کند که حتی در صورت Cancel شدن Coroutine (مثلاً Navigation)،
                // استیت پیام حتما پاک و null می‌شود.
                currentMessage = null
            }
        }
    }

    suspend fun showError(text: String, durationMs: Long = DEFAULT_AUTO_DISMISS_MS) =
        showMessage(text, KioskMessageType.Error, durationMs)

    suspend fun showSuccess(text: String, durationMs: Long = DEFAULT_AUTO_DISMISS_MS) =
        showMessage(text, KioskMessageType.Success, durationMs)

    suspend fun showWarning(text: String, durationMs: Long = DEFAULT_AUTO_DISMISS_MS) =
        showMessage(text, KioskMessageType.Warning, durationMs)

    suspend fun showInfo(text: String, durationMs: Long = DEFAULT_AUTO_DISMISS_MS) =
        showMessage(text, KioskMessageType.Info, durationMs)

    fun dismiss() {
        manualDismiss.trySend(Unit)
        if (mutex.isLocked.not()) {
            currentMessage = null
        }
    }
}

@Composable
fun rememberKioskMessageHostState(): KioskMessageHostState = remember { KioskMessageHostState() }

val LocalKioskMessageHostState = staticCompositionLocalOf<KioskMessageHostState> {
    error("No KioskMessageHostState found in CompositionLocal")
}

@Composable
fun KioskMessageHost(
    modifier: Modifier = Modifier,
    hostState: KioskMessageHostState = rememberKioskMessageHostState(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalKioskMessageHostState provides hostState) {
        Box(modifier = modifier) {
            content()
            KyanMessageBanner(
                hostState = hostState,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
    }
}

@Composable
fun KyanMessageBanner(
    hostState: KioskMessageHostState,
    modifier: Modifier = Modifier,
) {
    val message = hostState.currentMessage

    // FIX: قبلاً `error?.let { ... }` مستقیم روی state فعلی بود، پس همان لحظه‌ای که
    // currentMessage به null می‌شد (شروع انیمیشن خروج)، محتوای بنر هم بلافاصله از
    // کامپوزیشن حذف می‌شد — یعنی متن/آیکون/progress-bar پرش‌وار ناپدید می‌شدند، نه
    // این‌که با fadeOut/slideOutVertically محو شوند. با نگه‌داشتن آخرین پیغامِ
    // غیر-null جداگانه، محتوا در طول کل انیمیشن خروج در دسترس می‌ماند.
    var lastMessage by remember { mutableStateOf<KioskMessage?>(null) }
    LaunchedEffect(message) {
        if (message != null) lastMessage = message
    }

    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn(tween(200)) + slideInVertically(
            initialOffsetY = { -it },
            animationSpec = tween(250),
        ),
        exit = fadeOut(tween(200)) + slideOutVertically(
            targetOffsetY = { -it },
            animationSpec = tween(200),
        ),
        modifier = modifier
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(top = KyanTheme.dimens.paddingMedium),
    ) {
        lastMessage?.let {
            KioskMessageBannerContent(
                message = it,
                onDismiss = hostState::dismiss,
            )
        }
    }
}

/**
 * مقادیرِ responsive این بنر، مستقیماً از سیستمِ ۴سطحیِ اندازه‌ی صفحه‌ی خودِ اپ
 * ([AppDimensions] → `Compact`/`Medium`/`Expanded`/`LargeFormat`) گرفته می‌شود، نه از یک
 * breakpoint موازیِ اختصاصی برای این کامپوننت — چون آن سیستم از قبل با دقت برای هر
 * دسته‌ی دستگاه تنظیم شده (مثلاً `defaultButtonHeight` در Compact با وجود صفحه‌ی
 * کوچیک‌تر از Medium هم بزرگ‌تر است، چون POS دستی به تاچ‌تارگتِ بزرگ‌تری نیاز دارد؛
 * یک ضریبِ ثابتِ ساده مثل «روی صفحه‌ی بزرگ‌تر ×۱.۲ کن» این nuance را نقض می‌کرد).
 */
private data class KyanMessageResponsiveSpec(
    val maxBannerWidth: Dp,
    val horizontalMargin: Dp,
    val iconSize: Dp,
    val closeButtonSize: Dp,
    val progressHeight: Dp,
)

@Composable
private fun rememberKyanMessageResponsiveSpec(): KyanMessageResponsiveSpec {
    val dimens = KyanTheme.dimens
    return remember(dimens) {
        KyanMessageResponsiveSpec(
            // بنر لازم نیست به‌اندازه‌ی کل ستونِ محتوای اصلی (که maxContentWidth برایش
            // تعریف شده) پهن شود؛ آن مقدار را فقط به‌عنوان سقفِ بالایی می‌گیریم و با
            // ۶۴۰dp هم مقایسه می‌کنیم تا روی LargeFormat (که maxContentWidth=۱۱۰۰dp
            // است) بنر به شکلی کشیده و نامتناسب درنیاید.
            maxBannerWidth = minOf(dimens.maxContentWidth, 640.dp),
            horizontalMargin = dimens.paddingLarge,
            iconSize = dimens.iconSizeMedium,
            closeButtonSize = dimens.defaultButtonHeight,
            // progressIndicatorStrokeWidth از قبل دقیقاً همین بازه (۳/۴/۶/۷dp) را برای
            // این ۴ سطح دارد؛ نیازی به مقدار جداگانه نبود.
            progressHeight = dimens.progressIndicatorStrokeWidth,
        )
    }
}

/** رنگ کادر/متن/آیکون و رنگ نوار پیشرفت، بر اساس [KioskMessageType]. */
private data class KioskMessageVisuals(
    val container: Color,
    val onContainer: Color,
    val progressAccent: Color,
    val icon: ImageVector,
)

@Composable
private fun kioskMessageVisuals(type: KioskMessageType): KioskMessageVisuals {
    val extendedColors = KyanTheme.extendedColors

    return when (type) {
        KioskMessageType.Error -> KioskMessageVisuals(
            container = extendedColors.messageError.container,
            onContainer = extendedColors.messageError.onContainer,
            progressAccent = extendedColors.messageError.accent,
            icon = Filled.ErrorOutline,
        )

        KioskMessageType.Success -> KioskMessageVisuals(
            container = extendedColors.messageSuccess.container,
            onContainer = extendedColors.messageSuccess.onContainer,
            progressAccent = extendedColors.messageSuccess.accent,
            icon = Filled.CheckCircle,
        )

        KioskMessageType.Warning -> KioskMessageVisuals(
            container = extendedColors.messageWarning.container,
            onContainer = extendedColors.messageWarning.onContainer,
            progressAccent = extendedColors.messageWarning.accent,
            icon = Filled.Warning,
        )

        KioskMessageType.Info -> KioskMessageVisuals(
            container = extendedColors.messageInfo.container,
            onContainer = extendedColors.messageInfo.onContainer,
            progressAccent = extendedColors.messageInfo.accent,
            icon = Filled.Info,
        )
    }
}

@Composable
private fun KioskMessageBannerContent(
    message: KioskMessage,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val shape: Shape = RoundedCornerShape(dimens.radiusMedium)
    val visuals = kioskMessageVisuals(message.type)
    val spec = rememberKyanMessageResponsiveSpec()

    val progress = remember(message) { Animatable(1f) }

    // جلوگیری از Overflow احتمالی زمان
    val safeDuration = remember(message.durationMs) {
        message.durationMs.coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
    }

    LaunchedEffect(message) {
        progress.snapTo(1f)
        progress.animateTo(
            targetValue = 0f,
            animationSpec = tween(
                durationMillis = safeDuration,
                easing = LinearEasing,
            ),
        )
    }

    // متنِ فارسی راست‌چین شد؛ ولی بدون این، ترتیبِ چیدمانِ Row (آیکون → متن → دکمه‌ی
    // بستن) همچنان چپ‌به‌راست می‌ماند — یعنی آیکون سمت چپ و دکمه‌ی بستن سمت راست ظاهر
    // می‌شود، که برعکسِ چیدمانِ طبیعیِ یک بنر فارسی است. با اجباری کردنِ جهت به Rtl
    // فقط برای همین زیردرخت (بدون دست‌زدن به جهتِ کلیِ اپ)، ترتیب به‌صورت خودکار برعکس
    // می‌شود: آیکون سمت راست، دکمه‌ی بستن سمت چپ، و نوارِ پیشرفت هم از راست به چپ خالی
    // می‌شود — بدون نیاز به تغییرِ کدِ خودِ Row/Box.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Surface(
            modifier = modifier
                .padding(horizontal = spec.horizontalMargin)
                // سقفِ عرضِ responsive از dimens.maxContentWidth گرفته می‌شود (با کف ۶۴۰dp)؛
                // روی Compact عملاً بی‌اثر است چون ۴۸۰dp از عرضِ واقعیِ گوشی هم کمتره، ولی
                // روی Expanded/LargeFormat بنر را از یک نقطه به بعد محدود و (به‌لطفِ align
                // در KioskMessageHost) وسط‌چین نگه می‌دارد.
                .widthIn(max = spec.maxBannerWidth)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null, // عدم نمایش ریپل غیرضروری روی کل بنر
                    role = Role.Button,
                    onClick = onDismiss,
                ),
            shape = shape,
            color = visuals.container,
            shadowElevation = ERROR_BANNER_ELEVATION,
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = dimens.paddingMedium,
                            vertical = dimens.paddingSmall,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = visuals.icon,
                        contentDescription = null,
                        tint = visuals.onContainer,
                        modifier = Modifier.size(spec.iconSize),
                    )

                    Text(
                        text = message.text,
                        // KyanTheme.typography هم مثل dimens سطح‌بندی‌شده است (از طریق
                        // LocalAppTypography → Compact/Medium/Expanded/LargeFormat)، پس
                        // bodyMedium همین الان خودکار responsive است: ۱۳sp روی Compact تا
                        // ۲۶sp روی LargeFormat.
                        style = KyanTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = visuals.onContainer,
                        textAlign = TextAlign.Right,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = dimens.paddingSmall),
                    )

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(spec.closeButtonSize), // حداقل ابعاد استاندار Touch Target، متناسب با اندازه‌ی صفحه
                    ) {
                        Icon(
                            imageVector = AppIcons.Close,
                            contentDescription = "بستن پیام",
                            tint = visuals.onContainer,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(spec.progressHeight)
                        .clip(
                            RoundedCornerShape(
                                bottomStart = dimens.radiusMedium,
                                bottomEnd = dimens.radiusMedium,
                            ),
                        ),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.value)
                            .height(spec.progressHeight)
                            .background(visuals.progressAccent),
                    )
                }
            }
        }
    }
}

private val ERROR_BANNER_ELEVATION = 6.dp

// =============================================================================
// 5. PREVIEWS
// =============================================================================

@ThemePreviews
@Composable
private fun KioskMessageBannerPreview() {
    val dimens = KyanTheme.dimens

    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier.padding(dimens.paddingMedium),
                verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
            ) {
                // ۱. حالت خطا (Error)
                KioskMessageBannerContent(
                    message = KioskMessage(
                        text = "خطا در برقراری ارتباط با دستگاه کارتخوان",
                        type = KioskMessageType.Error,
                    ),
                    onDismiss = {},
                )

                // ۲. حالت موفقیت (Success)
                KioskMessageBannerContent(
                    message = KioskMessage(
                        text = "تراکنش با موفقیت انجام شد و رسید چاپ گردید",
                        type = KioskMessageType.Success,
                    ),
                    onDismiss = {},
                )

                // ۳. حالت هشدار (Warning)
                KioskMessageBannerContent(
                    message = KioskMessage(
                        text = "کاغذ پرینتر رو به اتمام است، لطفاً آن را بررسی کنید",
                        type = KioskMessageType.Warning,
                    ),
                    onDismiss = {},
                )

                // ۴. حالت اطلاع‌رسانی (Info)
                KioskMessageBannerContent(
                    message = KioskMessage(
                        text = "لطفاً کارت خود را وارد کرده و رمز را بزنید",
                        type = KioskMessageType.Info,
                    ),
                    onDismiss = {},
                )
            }
        }
    }
}
