package com.kyansoftco.instore.ordering.core.designsystem.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class AppDimensions(
    val paddingExtraSmall: Dp = 4.dp,
    val paddingSmall: Dp = 8.dp,
    val paddingMedium: Dp = 16.dp,
    val paddingLarge: Dp = 24.dp,
    val paddingExtraLarge: Dp = 32.dp,

    val radiusSmall: Dp = 8.dp,
    val radiusMedium: Dp = 12.dp,
    val radiusLarge: Dp = 18.dp,
    val radiusExtraLarge: Dp = 24.dp,

    val cardElevation: Dp = 4.dp,
    // ضخامت حاشیه‌ها (border) و خط‌چین‌ها
    val borderWidth: Dp = 1.dp,

    // Thin brand accent along the top edge of the dialog (clipped by the card's shape).

    val edgeDialogWidth: Dp = 4.dp,

    val topBarHeight: Dp = 64.dp,
    val minTouchTargetSize: Dp = 46.dp,
    val defaultButtonHeight: Dp = 48.dp,
    val isScrollableByDefault: Boolean = false,
    val maxContentWidth: Dp = 580.dp,
    val maxBottomSheetWidth: Dp = 580.dp,
    val maxImageSliderWidth: Dp = 580.dp,
    // نسبت عرض به ارتفاع اسلایدر تصویر محصول (عرض / ارتفاع). عدد بزرگ‌تر یعنی
    // اسلایدر کوتاه‌تر و عریض‌تر؛ نزدیک به ۱ یعنی تقریباً مربع.
    val imageSliderAspectRatio: Float = 1.1f,

    // حداکثر عرض فرم‌های تک‌ستونه (مثل لاگین) تا روی صفحه‌های بزرگ بیش‌ازحد کشیده نشوند.
    val formMaxWidth: Dp = 480.dp,

    val iconSizeExtraSmall: Dp = 18.dp,
    val iconSizeSmall: Dp = 24.dp,
    val iconSizeMedium: Dp = 28.dp,
    val iconSizeExtraLarge: Dp = 38.dp,
    val iconTileSize: Dp = 35.dp,

    val progressIndicatorSize: Dp = 54.dp,
    val progressIndicatorStrokeWidth: Dp = 4.dp,
    val progressOverlayIndicatorSize: Dp = 68.dp,
    val progressOverlayStrokeWidth: Dp = 5.dp,

    val overlayLoadingContainerSize: Dp = 50.dp,

    val drawerWidth: Dp = 300.dp,

    val tabRowCornerRadius: Dp = 28.dp,
    val tabIndicatorCornerRadius: Dp = 24.dp,

    val badgeContentPadding: Dp = 6.dp,

    // ---- جدید: StepIndicator ----
    // قطر دایره‌ی شماره‌ی هر مرحله
    val stepIndicatorCircleSize: Dp = 28.dp,
    // اندازه‌ی آیکون تیک برای مرحله‌های تمام‌شده (باید از stepIndicatorCircleSize کوچک‌تر باشد)
    val stepIndicatorCheckIconSize: Dp = 16.dp,

    // ---- جدید: OrderingToolbar ----
    // ضخامت خط رنگی پایین تولبار
    val toolbarBottomBorderWidth: Dp = 2.dp,
    // حداکثر کسری از عرض تولبار که بلوک «نام اپراتور / نام فروشگاه» می‌تواند بگیرد
    val toolbarInfoMaxWidthFraction: Float = 0.35f,
)

// Compact screens (دستگاه‌های PDA دستی و پوزهای کوچک با قابلیت اسکن بالا)
val CompactDimensions = AppDimensions(
    paddingExtraSmall = 2.dp,
    paddingSmall = 6.dp,
    paddingMedium = 12.dp,
    paddingLarge = 16.dp,
    paddingExtraLarge = 24.dp,
    radiusSmall = 6.dp,
    radiusMedium = 8.dp,
    radiusLarge = 14.dp,

    cardElevation = 4.dp,
    borderWidth = 1.dp,
    edgeDialogWidth = 4.dp,

    radiusExtraLarge = 16.dp,
    topBarHeight = 56.dp,
    minTouchTargetSize = 40.dp,
    defaultButtonHeight = 42.dp,
    isScrollableByDefault = true,

    maxContentWidth = 580.dp,
    maxBottomSheetWidth = 580.dp,
    maxImageSliderWidth = 580.dp,
    // صفحه کوچیک → اسلایدر عریض‌تر و کوتاه‌تر تا ارتفاع کمتری از صفحه بگیره
    imageSliderAspectRatio = 1.6f,

    formMaxWidth = 480.dp,

    iconSizeExtraSmall = 18.dp,
    iconSizeSmall = 24.dp,
    iconSizeMedium = 28.dp,
    iconSizeExtraLarge = 38.dp,
    iconTileSize = 35.dp,

    progressIndicatorSize = 54.dp,
    progressIndicatorStrokeWidth = 4.dp,
    progressOverlayIndicatorSize = 68.dp,
    progressOverlayStrokeWidth = 5.dp,

    overlayLoadingContainerSize = 50.dp,

    drawerWidth = 260.dp,

    tabRowCornerRadius = 28.dp,
    tabIndicatorCornerRadius = 24.dp,

    badgeContentPadding = 6.dp,

    stepIndicatorCircleSize = 24.dp,
    stepIndicatorCheckIconSize = 14.dp,

    toolbarBottomBorderWidth = 2.dp,
    toolbarInfoMaxWidthFraction = 0.35f,
)

// Standard mobile phone dimensions (موبایل‌های استاندارد)
val MediumDimensions = AppDimensions(
    paddingExtraSmall = 4.dp,
    paddingSmall = 8.dp,
    paddingMedium = 16.dp,
    paddingLarge = 24.dp,
    paddingExtraLarge = 32.dp,
    radiusSmall = 8.dp,
    radiusMedium = 12.dp,
    radiusLarge = 18.dp,
    radiusExtraLarge = 24.dp,

    cardElevation = 6.dp,
    borderWidth = 1.dp,

    topBarHeight = 64.dp,
    minTouchTargetSize = 45.dp,
    defaultButtonHeight = 48.dp,

    isScrollableByDefault = true,

    maxContentWidth = 650.dp,
    maxBottomSheetWidth = 650.dp,
    maxImageSliderWidth = 650.dp,
    imageSliderAspectRatio = 1.5f,

    formMaxWidth = 520.dp,

    iconSizeExtraSmall = 18.dp,
    iconSizeSmall = 26.dp,
    iconSizeMedium = 30.dp,
    iconSizeExtraLarge = 40.dp,

    iconTileSize = 35.dp,

    progressIndicatorSize = 68.dp,
    progressIndicatorStrokeWidth = 5.5.dp,
    progressOverlayIndicatorSize = 90.dp,
    progressOverlayStrokeWidth = 7.dp,

    overlayLoadingContainerSize = 55.dp,

    drawerWidth = 260.dp,

    tabRowCornerRadius = 30.dp,
    tabIndicatorCornerRadius = 26.dp,
    badgeContentPadding = 8.dp,

    stepIndicatorCircleSize = 28.dp,
    stepIndicatorCheckIconSize = 16.dp,

    toolbarBottomBorderWidth = 2.dp,
    toolbarInfoMaxWidthFraction = 0.35f,
)

// Expanded screens (تبلت‌ها و کیوسک‌های فروشگاهی)
val ExpandedDimensions = AppDimensions(
    paddingExtraSmall = 4.dp,
    paddingSmall = 8.dp,
    paddingMedium = 24.dp,
    paddingLarge = 32.dp,
    paddingExtraLarge = 48.dp,
    radiusSmall = 10.dp,
    radiusMedium = 16.dp,
    radiusLarge = 28.dp,
    radiusExtraLarge = 32.dp,

    cardElevation = 8.dp,
    borderWidth = 1.5.dp,
    edgeDialogWidth = 6.dp,

    topBarHeight = 84.dp,
    minTouchTargetSize = 55.dp,
    defaultButtonHeight = 60.dp,

    isScrollableByDefault = true,

    maxContentWidth = 1100.dp,
    maxBottomSheetWidth = 1300.dp,
    maxImageSliderWidth = 1100.dp,
    imageSliderAspectRatio = 1.1f,

    formMaxWidth = 560.dp,

    iconSizeExtraSmall = 18.dp,
    iconSizeSmall = 28.dp,
    iconSizeMedium = 32.dp,
    iconSizeExtraLarge = 42.dp,
    iconTileSize = 45.dp,

    progressIndicatorSize = 80.dp,
    progressIndicatorStrokeWidth = 7.dp,
    progressOverlayIndicatorSize = 112.dp,
    progressOverlayStrokeWidth = 9.dp,

    overlayLoadingContainerSize = 55.dp,

    drawerWidth = 380.dp,

    tabRowCornerRadius = 32.dp,
    tabIndicatorCornerRadius = 28.dp,
    badgeContentPadding = 9.dp,

    stepIndicatorCircleSize = 38.dp,
    stepIndicatorCheckIconSize = 22.dp,

    toolbarBottomBorderWidth = 3.dp,
    toolbarInfoMaxWidthFraction = 0.3f,
)

val LargeFormatDimensions = AppDimensions(
    paddingExtraSmall = 4.dp,
    paddingSmall = 8.dp,
    paddingMedium = 24.dp,
    paddingLarge = 32.dp,
    paddingExtraLarge = 48.dp,
    radiusSmall = 12.dp,
    radiusMedium = 16.dp,
    radiusLarge = 30.dp,
    radiusExtraLarge = 32.dp,

    cardElevation = 10.dp,
    borderWidth = 2.dp,
    edgeDialogWidth = 8.dp,

    topBarHeight = 96.dp,
    minTouchTargetSize = 60.dp,
    defaultButtonHeight = 65.dp,
    isScrollableByDefault = false,

    maxContentWidth = 1000.dp,
    maxBottomSheetWidth = 1100.dp,
    maxImageSliderWidth = 1000.dp,
    imageSliderAspectRatio = 1.3f,

    formMaxWidth = 640.dp,

    iconSizeExtraSmall = 22.dp,
    iconSizeSmall = 34.dp,
    iconSizeMedium = 40.dp,
    iconSizeExtraLarge = 52.dp,
    iconTileSize = 55.dp,

    progressIndicatorSize = 96.dp,
    progressIndicatorStrokeWidth = 8.dp,
    progressOverlayIndicatorSize = 132.dp,
    progressOverlayStrokeWidth = 11.dp,

    overlayLoadingContainerSize = 60.dp,

    drawerWidth = 380.dp,

    tabRowCornerRadius = 36.dp,
    tabIndicatorCornerRadius = 30.dp,

    badgeContentPadding = 10.dp,

    stepIndicatorCircleSize = 48.dp,
    stepIndicatorCheckIconSize = 28.dp,

    toolbarBottomBorderWidth = 4.dp,
    toolbarInfoMaxWidthFraction = 0.25f,
)

val LocalAppDimensions = staticCompositionLocalOf { MediumDimensions }
