package com.kyansoftco.instore.ordering.core.designsystem.theme

import androidx.compose.ui.graphics.Color

// --- ۱. رنگ‌های اصلی برند و اکشن (Brand & Action Colors) ---
val BrandPrimary = Color(0xFFF08A24) // نارنجی: دکمه اصلی مرحله فعلی، خط زیر نوار و عمل اصلی
val BrandPrimaryLight = Color(0xFFFFB35C) // نارنجی روشن: ابتدای شیب دکمه نارنجی و زمینه اطلاعات
val BrandPrimaryPressed = Color(0xFFD97716) // حالت فشرده نارنجی اصلی
val BrandSubtle = Color(0xFFFDE9D0) // کرم نارنجی: در انتظار پرداخت، جدید و هشدار

val BrandNavy = Color(0xFF14275A) // سرمه‌ای: متن، قاب دکمه ناوبری، عمل مهم دوم و مرحله انجام‌شده
val BrandRoyalBlue = Color(0xFF2D63C8) // آبی سلطنتی: ابتدای شیب دکمه اصلی / رنگ پایه
val BrandBlue = Color(0xFF1A74B5) // آبی: انتخاب تخفیف در حال پرداخت و حاشیه مورد انتخاب‌شده / قابل ویرایش
val BrandLightBlue = Color(0xFFDCEBF7) // آبی روشن: تگ قابل ویرایش و نوار اطلاعات

// --- ۲. سطوح، پس‌زمینه و حاشیه‌ها (Surfaces, Backgrounds & Borders) ---
val SurfaceCanvasWarm = Color(0xFFF9F6EE) // شروع پس‌زمینه صفحه
val SurfaceCanvasWarmEnd = Color(0xFFF2EEE2) // پایان شیب پس‌زمینه صفحه
val SurfaceCardWhite = Color(0xFFFFFFFF) // کارت معمولی / سطح محتوا
val SurfaceCardLocked = Color(0xFFF6F2E7) // کارت قفل‌شده (فروشنده دیگر / فقط خواندنی)
val SurfaceDisabledColor = Color(0xFFECE9E4) // سطوح و دکمه‌های غیرفعال

val BorderCard = Color(0xFFE3DBC8) // حاشیه کارت معمولی
val BorderPixel = Color(0xFFD8D4CD) // مرز یک‌پیکسلی
val DividerColor = Color(0xFFDDD5C2) // جداکننده

val ScrimDarkBlue = Color(0x9E0C1838) // پرده دیالوگ و کشو: rgba(12, 24, 56, 0.62)

// --- ۳. رنگ‌های متن (Text Colors) ---
val TextMain = Color(0xFF14275A) // متن اصلی (سرمه‌ای تیره مطابق هویت سند)
val TextSub = Color(0xFF56627F) // متن کم‌رنگ / پشتیبان و اطلاعات جانبی
val TextOnOrangeCream = Color(0xFF7A3A04) // قهوه‌ای: متن روی کرم نارنجی
val TextOnPrimary = Color(0xFFFFFFFF) // متن روی دکمه‌های پرشده نارنجی / سرمه‌ای / آبی

// --- ۴. وضعیت سفارش و پیام‌ها (Order Status & Semantic Colors) ---
// توجه: در سند، وضعیت سفارش سه رنگ مجزا دارد (در انتظار پرداخت: کرم/نارنجی، در حال پرداخت: آبی، پرداخت‌شده: سرمه‌ای)
val OrderPendingCream = Color(0xFFFDE9D0) // وضعیت در انتظار پرداخت (کرم / نارنجی)
val OrderPayingBlue = Color(0xFF1A74B5) // وضعیت در حال پرداخت (آبی)
val OrderPaidNavy = Color(0xFF14275A) // وضعیت پرداخت‌شده (سرمه‌ای - هرگز نارنجی نیست)

val StatusGreenAvailable = Color(0xFF39724F) // وضعیت موجود و متصل
val StatusAmberLow = Color(0xFFF08A24) // وضعیت منتظر اقدام / هشدار نارنجی
val StatusRedError = Color(0xFFBC342B) // خطا و خروج

val DeleteRed = Color(0xFFE24A24) // قرمز حذف (در متن PDF به‌صورت #E2A24 ثبت شده؛ در صورت نیاز به کد دقیق‌تر بررسی شود)
val DeleteRedContainer = Color(0xFFF6DAD6) // زمینه قرمز حذف

internal val Success = Color(0xFF4CAF50)
internal val Warning = Color(0xFFFF9800)
internal val Green = Color(0xFF18B451)
internal val Red = Color(0xFFE31E24)

internal val SuccessGreenContainer = Color(0xFFDCF5E3)
internal val OnSuccessGreenContainer = Color(0xFF0B4020)

internal val ErrorRedContainer = Color(0xFFFDE1DE)
internal val OnErrorRedContainer = Color(0xFF5C0F0C)

internal val WarningAmber = Color(0xFFF5A623)
internal val WarningAmberContainer = Color(0xFFFFF1D6)
internal val OnWarningAmberContainer = Color(0xFF5C3D06)

internal val InfoBlue = Color(0xFF3B82F6)
internal val InfoBlueContainer = Color(0xFFE1EEFF)
internal val OnInfoBlueContainer = Color(0xFF0B3A75)

val SurfaceCardCustomWarm = Color(0xFFECE8E1)
val SurfaceCardLight = Color(0xFFD8D4CD)

// --- ۵. گرادیان‌ها و سایه‌ها (Gradients & Shadows) ---
val KyanGradientTop = Color(0xFFF9F6EE)
val KyanGradientBottom = Color(0xFFF2EEE2)
val KyanGradientContainer = Color(0xFFF6F2E7)

val ShadowCardNavy = Color(0x1C14275A) // ~rgba(20, 39, 90, 0.11)
val ShadowCardNavySubtle = Color(0x0F14275A) // ~rgba(20, 39, 90, 0.06)
val ShadowButtonPrimaryNavy = Color(0x5914275A) // ~rgba(20, 39, 90, 0.35)
val ShadowOrangeGlow = Color(0x4DF08A24) // ~rgba(240, 138, 36, 0.30)
val ShadowButtonOrange = Color(0x73F08A24) // ~rgba(240, 138, 36, 0.45)
val ShadowBlueSelection = Color(0x4D1A74B5) // ~rgba(26, 116, 181, 0.30)
