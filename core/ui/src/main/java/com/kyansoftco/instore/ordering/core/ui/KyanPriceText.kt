package com.kyansoftco.instore.ordering.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material.icons.Icons.Filled
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyansoftco.instore.ordering.core.designsystem.component.ThemePreviews
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.ui.util.JalaliCalendarConverter
import com.kyansoftco.instore.ordering.core.ui.util.toCleanString
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

private val CurrencySpacing = 4.dp
private val DiscountInfoTopSpacing = 2.dp
private val StrikethroughWidth = 1.5.dp
private val DiscountInfoShape = RoundedCornerShape(10.dp)
private val DiscountInfoHorizontalPadding = 10.dp
private val DiscountInfoVerticalPadding = 4.dp
private val DiscountInfoIconSize = 14.dp
private const val DISCOUNT_ICON_ID = "discount_tag_icon"

/**
 * نمایش قیمت محصول، با پشتیبانی از قیمت تخفیف‌خورده و کادر اطلاعات تخفیف.
 *
 * قیمت خط‌خورده و قیمت نهایی زیر هم قرار می‌گیرند و زیر آن‌ها اطلاعات تخفیف
 * داخل یک کادر گرد با رنگ تخت (بدون گرادینت) و آیکون تگ نمایش داده می‌شود،
 * مثل «4.5% تخفیف تا 30 آبان».
 *
 * کادر فقط وقتی نمایش داده می‌شود که تخفیف واقعی وجود داشته باشد
 * ([discountedPrice] بزرگ‌تر از صفر) و حداقل یکی از [discountPercent] (بزرگ‌تر از صفر)
 * یا تاریخ اعتبار معتبر (قابل تبدیل از [discountValidUntil]) داده شده باشد.
 * هر کدام که نباشد از متن حذف می‌شود.
 * آیکون تگ جزئی از خود متن است (InlineTextContent) و متن به‌جای بریده شدن،
 * در صورت کمبود جا به خط بعد می‌رود.
 *
 * @param price قیمت اصلی محصول.
 * @param discountedPrice قیمت تخفیف‌خورده. اگر null یا صفر باشد، تخفیفی اعمال نمی‌شود.
 * @param modifier مودیفایر ظاهری.
 * @param currencyText واحد پول (پیش‌فرض: "ریال").
 * @param textStyle استایل متنی قیمت نهایی.
 * @param originalTextStyle استایل متنی قیمت اصلی (خط‌خورده).
 * @param fontWeight وزن فونت دلخواه برای قیمت نهایی (اختیاری).
 * @param priceColor رنگ عدد قیمت نهایی.
 * @param currencyColor رنگ واحد پول.
 * @param strikethroughTextColor رنگ متن قیمت اصلی خط‌خورده.
 * @param strikethroughLineColor رنگ خط روی قیمت اصلی.
 * @param discountPercent درصد تخفیف. اگر null یا ≤ 0 باشد در متن نمی‌آید.
 * @param discountValidUntil تاریخ اعتبار تخفیف به‌صورت رشته‌ی ISO (مثلاً "2026-11-21T00:00:00").
 * به‌صورت روز و ماه شمسی (مثلاً "30 آبان") نمایش داده می‌شود. اگر null، خالی یا نامعتبر باشد در متن نمی‌آید.
 * @param discountLabel برچسب تخفیف (پیش‌فرض: "تخفیف"). با null حذف می‌شود.
 * @param discountUntilLabel کلمه‌ی پیش از تاریخ (پیش‌فرض: "تا").
 * @param discountBadgeColor رنگ زمینه‌ی کادر اطلاعات تخفیف (رنگ تخت، پیش‌فرض primary).
 * @param discountBadgeContentColor رنگ متن و آیکون داخل کادر اطلاعات تخفیف.
 * @param discountInfoTextStyle استایل متن داخل کادر اطلاعات تخفیف.
 */
@Composable
fun KyanPriceText(
    modifier: Modifier = Modifier,
    price: BigDecimal,
    discountedPrice: BigDecimal? = null,
    currencyText: String = "ریال",
    textStyle: TextStyle = MaterialTheme.typography.titleSmall,
    originalTextStyle: TextStyle = MaterialTheme.typography.titleSmall,
    fontWeight: FontWeight? = null,
    priceColor: Color = MaterialTheme.colorScheme.secondary,
    currencyColor: Color = MaterialTheme.colorScheme.secondary,
    strikethroughTextColor: Color = Color.Gray,
    strikethroughLineColor: Color = MaterialTheme.colorScheme.error,
    discountPercent: BigDecimal? = null,
    discountValidUntil: String? = null,
    discountLabel: String? = "تخفیف",
    discountUntilLabel: String = "تا",
    discountBadgeColor: Color = MaterialTheme.colorScheme.primary,
    discountBadgeContentColor: Color = MaterialTheme.colorScheme.onPrimary,
    discountInfoTextStyle: TextStyle = MaterialTheme.typography.labelMedium,
) {
    // بررسی وجود تخفیف با استفاده از compareTo برای BigDecimal
    val hasDiscount = discountedPrice != null && discountedPrice > BigDecimal.ZERO

    val (formattedPrice, formattedDiscountedPrice) = remember(price, discountedPrice) {
        val numberFormat = NumberFormat.getNumberInstance(Locale.US)
        val formattedP = numberFormat.format(price)
        val formattedDP = discountedPrice?.let { numberFormat.format(it) }
        formattedP to formattedDP
    }

    // اعمال fontWeight در صورت ارسال به استایل متن
    val finalTextStyle = if (fontWeight != null) {
        textStyle.copy(fontWeight = fontWeight)
    } else {
        textStyle
    }

    // تبدیل تاریخ ISO به روز و ماه شمسی (مثلاً "30 آبان")
    val formattedDiscountValidDate = remember(discountValidUntil) {
        JalaliCalendarConverter.formatIsoToPersianDayMonth(
            isoDateTime = discountValidUntil,
            persianDigits = false,
        )
    }

    // متن اطلاعات تخفیف؛ null یعنی چیزی برای نمایش نیست.
    val discountInfoText = remember(
        hasDiscount,
        discountPercent,
        formattedDiscountValidDate,
        discountLabel,
        discountUntilLabel,
    ) {
        if (!hasDiscount) return@remember null

        val percentText = discountPercent
            ?.takeIf { it > BigDecimal.ZERO }
            ?.let { "${it.toCleanString()}%" }
        val untilText = formattedDiscountValidDate.takeIf { it.isNotBlank() }

        // اگر نه درصد داریم نه تاریخ، فقط برچسب «تخفیف» معنایی ندارد.
        if (percentText == null && untilText == null) return@remember null

        buildList {
            percentText?.let(::add)
            discountLabel?.let(::add)
            untilText?.let {
                add(discountUntilLabel)
                add(it)
            }
        }.joinToString(" ")
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.Start,
    ) {
        PriceBlock(
            hasDiscount = hasDiscount,
            formattedPrice = formattedPrice,
            formattedDiscountedPrice = formattedDiscountedPrice,
            currencyText = currencyText,
            finalTextStyle = finalTextStyle,
            originalTextStyle = originalTextStyle,
            priceColor = priceColor,
            currencyColor = currencyColor,
            strikethroughTextColor = strikethroughTextColor,
            strikethroughLineColor = strikethroughLineColor,
        )

        if (discountInfoText != null) {
            Spacer(modifier = Modifier.height(DiscountInfoTopSpacing))
            DiscountInfoBadge(
                text = discountInfoText,
                containerColor = discountBadgeColor,
                contentColor = discountBadgeContentColor,
                textStyle = discountInfoTextStyle,
            )
        }
    }
}

/** بلوک قیمت: قیمت اصلی خط‌خورده (در صورت وجود تخفیف) و قیمت نهایی، زیر هم. */
@Composable
private fun PriceBlock(
    hasDiscount: Boolean,
    formattedPrice: String,
    formattedDiscountedPrice: String?,
    currencyText: String,
    finalTextStyle: TextStyle,
    originalTextStyle: TextStyle,
    priceColor: Color,
    currencyColor: Color,
    strikethroughTextColor: Color,
    strikethroughLineColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.Start,
    ) {
        // قیمت اصلی خط‌خورده به همراه واحد پول (در صورت وجود تخفیف)
        if (hasDiscount) {
            Text(
                text = "$formattedPrice $currencyText",
                style = originalTextStyle.copy(fontWeight = FontWeight.Normal),
                color = strikethroughTextColor,
                modifier = Modifier.drawWithContent {
                    drawContent()
                    val y = size.height / 2
                    drawLine(
                        color = strikethroughLineColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = StrikethroughWidth.toPx(),
                    )
                },
            )
        }

        // قیمت نهایی + واحد پول
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (hasDiscount && formattedDiscountedPrice != null) {
                    formattedDiscountedPrice
                } else {
                    formattedPrice
                },
                style = finalTextStyle,
                color = priceColor,
            )

            Spacer(modifier = Modifier.width(CurrencySpacing))

            Text(
                text = currencyText,
                style = finalTextStyle,
                color = currencyColor,
            )
        }
    }
}

/**
 * کادر اطلاعات تخفیف: مستطیل گرد با رنگ تخت.
 * آیکون تگ به‌صورت InlineTextContent در ابتدای همان متن قرار دارد؛ بنابراین
 * ساختار کادر مثل نسخه‌ی قبلی فقط یک Text است و عرضش به اندازه‌ی متن است.
 * در صورت کمبود جا، متن به خط بعد می‌رود.
 */
@Composable
private fun DiscountInfoBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    textStyle: TextStyle,
    modifier: Modifier = Modifier,
) {
    val annotatedText = remember(text) {
        buildAnnotatedString {
            appendInlineContent(DISCOUNT_ICON_ID, "[tag]")
            append(" ")
            append(text)
        }
    }

    // اندازه‌ی آیکون به اندازه‌ی فونت بج وابسته می‌شود تا با متن هم‌تراز بماند.
    val iconSizeSp = remember(textStyle.fontSize) {
        if (textStyle.fontSize.isSp) textStyle.fontSize.value.sp else DiscountInfoIconSize.value.sp
    }

    val inlineContent = remember(contentColor, iconSizeSp) {
        mapOf(
            DISCOUNT_ICON_ID to InlineTextContent(
                placeholder = Placeholder(
                    width = iconSizeSp,
                    height = iconSizeSp,
                    placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter,
                ),
                children = {
                    Icon(
                        imageVector = Filled.LocalOffer,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(DiscountInfoIconSize),
                    )
                },
            ),
        )
    }

    Text(
        text = annotatedText,
        inlineContent = inlineContent,
        style = textStyle,
        color = contentColor,
        textAlign = TextAlign.Center,
        modifier = modifier
            .background(color = containerColor, shape = DiscountInfoShape)
            .padding(
                horizontal = DiscountInfoHorizontalPadding,
                vertical = DiscountInfoVerticalPadding,
            ),
    )
}

// =============================================================================
// PREVIEWS
// =============================================================================

@ThemePreviews
@Composable
private fun KyanPriceTextPreview() {
    KyanTheme {
        KyanPriceText(
            price = BigDecimal("65000"),
            discountedPrice = null,
        )
    }
}

@ThemePreviews
@Composable
private fun KyanPriceTextDiscountPreview() {
    KyanTheme {
        KyanPriceText(
            price = BigDecimal("45000"),
            discountedPrice = BigDecimal("38000"),
            fontWeight = FontWeight.Bold,
        )
    }
}

@ThemePreviews
@Composable
private fun KyanPriceTextDiscountInfoPreview() {
    KyanTheme {
        KyanPriceText(
            price = BigDecimal("45000"),
            discountedPrice = BigDecimal("38000"),
            discountPercent = BigDecimal("4.5"),
            discountValidUntil = "2026-11-21T00:00:00",
            fontWeight = FontWeight.Bold,
        )
    }
}

/** فقط درصد، بدون تاریخ. */
@ThemePreviews
@Composable
private fun KyanPriceTextDiscountPercentOnlyPreview() {
    KyanTheme {
        KyanPriceText(
            price = BigDecimal("45000"),
            discountedPrice = BigDecimal("38000"),
            discountPercent = BigDecimal("20"),
        )
    }
}

/** فقط تاریخ، بدون درصد. */
@ThemePreviews
@Composable
private fun KyanPriceTextDiscountDateOnlyPreview() {
    KyanTheme {
        KyanPriceText(
            price = BigDecimal("45000"),
            discountedPrice = BigDecimal("38000"),
            discountValidUntil = "2026-11-21T00:00:00",
        )
    }
}

/** درصد و تاریخ بدون قیمت تخفیف‌خورده: کادر نباید نمایش داده شود. */
@ThemePreviews
@Composable
private fun KyanPriceTextInfoWithoutDiscountPricePreview() {
    KyanTheme {
        KyanPriceText(
            price = BigDecimal("45000"),
            discountedPrice = null,
            discountPercent = BigDecimal("20"),
            discountValidUntil = "2026-11-21T00:00:00",
        )
    }
}

/** عرض کم: قیمت‌ها کامل می‌مانند و متن داخل کادر به خط بعد می‌رود. */
@ThemePreviews
@Composable
private fun KyanPriceTextNarrowPreview() {
    KyanTheme {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            KyanPriceText(
                modifier = Modifier.width(150.dp),
                price = BigDecimal("12000000"),
                discountedPrice = BigDecimal("9600000"),
                discountPercent = BigDecimal("20"),
                discountValidUntil = "2026-11-21T00:00:00",
            )
        }
    }
}
