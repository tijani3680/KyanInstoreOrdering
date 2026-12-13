package com.kyansoftco.instore.ordering.feature.receipt.impl

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.kyansoftco.instore.ordering.core.designsystem.component.DashedDivider
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButton
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButtonDefaults
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanElevatedCard
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanMarqueeText
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanOutlinedButton
import com.kyansoftco.instore.ordering.core.designsystem.component.LocalKioskMessageHostState
import com.kyansoftco.instore.ordering.core.designsystem.component.kyanPrimaryGradientBrush
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.model.OrderReceiptArgs
import com.kyansoftco.instore.ordering.core.ui.KyanLabeledDashedRow
import com.kyansoftco.instore.ordering.core.ui.KyanPriceText
import com.kyansoftco.instore.ordering.core.ui.RtlContent
import com.kyansoftco.instore.ordering.core.ui.SetKyanFooter
import com.kyansoftco.instore.ordering.core.ui.base.BaseScreen
import com.kyansoftco.instore.ordering.core.ui.util.DevicePreviews
import com.kyansoftco.instore.ordering.feature.receipt.api.R
import com.kyansoftco.instore.ordering.feature.receipt.impl.OrderReceiptAction.Init
import com.kyansoftco.instore.ordering.feature.receipt.impl.OrderReceiptAction.NewOrderClicked
import com.kyansoftco.instore.ordering.feature.receipt.impl.OrderReceiptAction.OrdersListClicked
import com.kyansoftco.instore.ordering.feature.receipt.impl.OrderReceiptEffect.NavigateToNewOrder
import com.kyansoftco.instore.ordering.feature.receipt.impl.OrderReceiptEffect.NavigateToOrdersList
import com.kyansoftco.instore.ordering.feature.receipt.impl.OrderReceiptEffect.ShowError
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

// =============================================================================
// CONSTANTS & HELPERS
// =============================================================================

private const val HEADER_SUBTITLE_ALPHA = 0.85f
private const val STATUS_PILL_BG_ALPHA = 0.14f
private const val PAYABLE_BOX_GRADIENT_START_ALPHA = 0.10f
private const val PAYABLE_BOX_GRADIENT_END_ALPHA = 0.03f
private const val PAYABLE_BOX_BORDER_ALPHA = 0.14f
private const val DASHED_DIVIDER_ALPHA = 0.35f
private const val BOTTOM_BAR_DIVIDER_ALPHA = 0.5f
private const val STEP_BADGE_GLOW_ALPHA = 0.20f
private const val STEP_CONNECTOR_ALPHA = 0.25f
private const val NEXT_STEPS_BG_ALPHA = 0.5f
private const val SUCCESS_BADGE_GLOW_ALPHA = 0.28f
private const val SUCCESS_RING_ALPHA = 0.45f
private const val SUCCESS_RING_MAX_SCALE = 1.5f
private const val SUCCESS_RING_DURATION_MS = 900

// Decorative glass orbs drawn behind the header (matching LoginScreen)
private const val DECORATION_ALPHA = 0.06f
private const val DECORATION_LARGE_RADIUS_FRACTION = 0.45f
private const val DECORATION_SMALL_RADIUS_FRACTION = 0.3f
private const val DECORATION_LARGE_X = 0.9f
private const val DECORATION_LARGE_Y = 0.05f
private const val DECORATION_SMALL_X = 0.05f
private const val DECORATION_SMALL_Y = 0.78f

private const val DECORATION_GLOW_STRENGTH = 1.6f
private const val DECORATION_FILL_STRENGTH = 1.8f
private const val DECORATION_RIM_STRENGTH = 5f
private const val DECORATION_RING_STRENGTH = 1.5f
private const val DECORATION_DOT_STRENGTH = 6f

private const val DECORATION_GLOW_SCALE = 1.7f
private const val DECORATION_RING_SCALE = 1.3f
private const val DIAGONAL = 0.7071f
private const val SIN_60 = 0.866f
private const val COS_60 = 0.5f

private const val PERSIAN_ZERO = '۰'

private val DECORATION_STROKE_WIDTH = 1.dp
private val DECORATION_DOT_RADIUS = 3.dp
private val DASH_ON_WIDTH = 5.dp
private val DASH_OFF_WIDTH = 4.dp
private val TICKET_NOTCH_RADIUS = 10.dp
private val SUCCESS_RING_STROKE_WIDTH = 2.dp
private val STATUS_DOT_SIZE = 6.dp

private fun Modifier.pullUp(amount: Dp): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val pull = amount.roundToPx().coerceIn(0, placeable.height)
    layout(placeable.width, placeable.height - pull) {
        placeable.place(0, -pull)
    }
}

private fun Modifier.brandDecoration(color: Color): Modifier = this
    .clipToBounds()
    .drawWithCache {
        val base = size.minDimension
        val stroke = Stroke(width = DECORATION_STROKE_WIDTH.toPx())
        val dotRadius = DECORATION_DOT_RADIUS.toPx()
        val dotColor = color.scaleAlpha(DECORATION_DOT_STRENGTH)

        val largeOrb = DecorationOrb(
            color = color,
            center = Offset(size.width * DECORATION_LARGE_X, size.height * DECORATION_LARGE_Y),
            radius = base * DECORATION_LARGE_RADIUS_FRACTION,
            lightDirection = Offset(-DIAGONAL, DIAGONAL),
        )
        val smallOrb = DecorationOrb(
            color = color,
            center = Offset(size.width * DECORATION_SMALL_X, size.height * DECORATION_SMALL_Y),
            radius = base * DECORATION_SMALL_RADIUS_FRACTION,
            lightDirection = Offset(DIAGONAL, -DIAGONAL),
        )

        val largeDot = largeOrb.center + Offset(-COS_60, SIN_60) * largeOrb.ringRadius
        val smallDot = smallOrb.center + Offset(SIN_60, -COS_60) * smallOrb.ringRadius

        onDrawBehind {
            drawOrb(largeOrb, stroke)
            drawOrb(smallOrb, stroke)
            drawCircle(color = dotColor, radius = dotRadius, center = largeDot)
            drawCircle(color = dotColor, radius = dotRadius, center = smallDot)
        }
    }

private class DecorationOrb(
    color: Color,
    val center: Offset,
    val radius: Float,
    lightDirection: Offset,
) {
    val glowRadius = radius * DECORATION_GLOW_SCALE
    val ringRadius = radius * DECORATION_RING_SCALE
    val ringColor = color.scaleAlpha(DECORATION_RING_STRENGTH)

    private val shadeStart = center - lightDirection * radius
    private val lightEnd = center + lightDirection * radius

    val glow = Brush.radialGradient(
        colors = listOf(color.scaleAlpha(DECORATION_GLOW_STRENGTH), color.scaleAlpha(0f)),
        center = center,
        radius = glowRadius,
    )
    val fill = Brush.linearGradient(
        colors = listOf(color.scaleAlpha(0f), color.scaleAlpha(DECORATION_FILL_STRENGTH)),
        start = shadeStart,
        end = lightEnd,
    )
    val rim = Brush.linearGradient(
        colors = listOf(color.scaleAlpha(0f), color.scaleAlpha(DECORATION_RIM_STRENGTH)),
        start = shadeStart,
        end = lightEnd,
    )
}

private fun DrawScope.drawOrb(orb: DecorationOrb, stroke: Stroke) {
    drawCircle(brush = orb.glow, radius = orb.glowRadius, center = orb.center)
    drawCircle(brush = orb.fill, radius = orb.radius, center = orb.center)
    drawCircle(brush = orb.rim, radius = orb.radius, center = orb.center, style = stroke)
    drawCircle(color = orb.ringColor, radius = orb.ringRadius, center = orb.center, style = stroke)
}

private fun Color.scaleAlpha(factor: Float): Color =
    copy(alpha = (alpha * factor).coerceAtMost(1f))

private fun formatAmount(value: BigDecimal): String =
    NumberFormat.getNumberInstance(Locale.US).format(value)

/** ۱ -> «۱»، ۲ -> «۲» ... */
private fun Int.toPersianDigits(): String =
    toString().map { PERSIAN_ZERO + (it - '0') }.joinToString(separator = "")

// =============================================================================
// SCREEN
// =============================================================================

@Composable
fun OrderReceiptScreen(
    receipt: OrderReceiptArgs,
    onNewOrderClick: () -> Unit,
    onOrdersListClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OrderReceiptViewModel = hiltViewModel(),
) {
    val messageHostState = LocalKioskMessageHostState.current
    val scope = rememberCoroutineScope()

    BaseScreen(
        viewModel = viewModel,
        handleEffect = { effect ->
            when (effect) {
                is ShowError -> {
                    scope.launch { messageHostState.showError(effect.message) }
                }

                NavigateToNewOrder -> onNewOrderClick()

                NavigateToOrdersList -> onOrdersListClick()
            }
        },
        onStart = { emit -> emit(Init(receipt)) },
    ) { state, emit, _ ->
        val uiState = state as? OrderReceiptState.ShowOrderReceipt ?: return@BaseScreen
        val activeReceipt = uiState.receipt ?: receipt

        val handleNewOrder = remember(emit) { { emit(NewOrderClicked) } }
        val handleOrdersList = remember(emit) { { emit(OrdersListClicked) } }

        OrderReceiptContent(
            receipt = activeReceipt,
            onNewOrderClick = handleNewOrder,
            onOrdersListClick = handleOrdersList,
            modifier = modifier,
        )
    }
}

// =============================================================================
// CONTENT
// =============================================================================

@Composable
internal fun OrderReceiptContent(
    receipt: OrderReceiptArgs,
    onNewOrderClick: () -> Unit,
    onOrdersListClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val cardOverlap = dimens.paddingExtraLarge

    // شروع انیمیشن ورود بدون recomposition اضافه (جایگزین LaunchedEffect + state).
    val contentVisibleState = remember { MutableTransitionState(false).apply { targetState = true } }

    SetKyanFooter(includeUser = false, includeStore = false)

    RtlContent {
        Scaffold(
            bottomBar = {
                ReceiptBottomActions(
                    onNewOrderClick = onNewOrderClick,
                    onOrdersListClick = onOrdersListClick,
                )
            },
            containerColor = KyanTheme.colors.background,
            modifier = modifier.fillMaxSize(),
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = paddingValues.calculateBottomPadding())
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ReceiptHeader(cardOverlap = cardOverlap)

                AnimatedVisibility(
                    visibleState = contentVisibleState,
                    enter = slideInVertically(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                        initialOffsetY = { it / 6 },
                    ) + fadeIn(animationSpec = tween(durationMillis = 300)),
                ) {
                    Column(
                        modifier = Modifier
                            .pullUp(cardOverlap)
                            .widthIn(max = dimens.maxContentWidth)
                            .fillMaxWidth()
                            .padding(horizontal = dimens.paddingMedium)
                            .padding(bottom = dimens.paddingLarge),
                        verticalArrangement = Arrangement.spacedBy(dimens.paddingLarge),
                    ) {
                        ReceiptSummaryCard(receipt = receipt)
                        NextStepsSection()
                    }
                }
            }
        }
    }
}

// =============================================================================
// HEADER
// =============================================================================

@Composable
private fun ReceiptHeader(
    cardOverlap: Dp,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val typography = KyanTheme.typography
    val colors = KyanTheme.colors

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(kyanPrimaryGradientBrush())
            .brandDecoration(colors.onPrimary.copy(alpha = DECORATION_ALPHA)),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = dimens.formMaxWidth)
                .fillMaxWidth()
                .padding(horizontal = dimens.paddingLarge)
                .padding(
                    top = dimens.paddingExtraLarge,
                    bottom = cardOverlap + dimens.paddingLarge,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
        ) {
            SuccessCheckBadge()

            Spacer(Modifier.height(dimens.paddingExtraSmall))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                KyanMarqueeText(
                    text = stringResource(R.string.feature_receipt_api_header_title),
                    style = typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onPrimary,
                )
            }

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                KyanMarqueeText(
                    text = stringResource(R.string.feature_receipt_api_header_subtitle),
                    style = typography.bodyMedium,
                    color = colors.onPrimary.copy(alpha = HEADER_SUBTITLE_ALPHA),
                )
            }
        }
    }
}

@Composable
private fun SuccessCheckBadge(modifier: Modifier = Modifier) {
    val dimens = KyanTheme.dimens
    val colors = KyanTheme.colors
    val outerSize = dimens.iconTileSize + dimens.paddingSmall
    val ringColor = colors.onPrimary.copy(alpha = SUCCESS_RING_ALPHA)

    val scale = remember { Animatable(0.6f) }
    val ringProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        launch {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }
        ringProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = SUCCESS_RING_DURATION_MS),
        )
    }

    Box(
        modifier = modifier
            .size(outerSize)
            // حلقه‌ی موجی یک‌باره؛ فقط در فاز draw خوانده می‌شود (بدون recomposition).
            .drawBehind {
                val progress = ringProgress.value
                if (progress > 0f && progress < 1f) {
                    drawCircle(
                        color = ringColor.copy(alpha = ringColor.alpha * (1f - progress)),
                        radius = size.minDimension / 2f * (1f + (SUCCESS_RING_MAX_SCALE - 1f) * progress),
                        style = Stroke(width = SUCCESS_RING_STROKE_WIDTH.toPx()),
                    )
                }
            }
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .background(
                color = colors.secondary.copy(alpha = SUCCESS_BADGE_GLOW_ALPHA),
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.size(dimens.iconTileSize),
            shape = CircleShape,
            color = colors.secondary,
            contentColor = colors.onSecondary,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = AppIcons.Check,
                    contentDescription = null,
                    modifier = Modifier.size(dimens.iconSizeMedium),
                )
            }
        }
    }
}

// =============================================================================
// SUMMARY CARD
// =============================================================================

@Composable
private fun ReceiptSummaryCard(
    receipt: OrderReceiptArgs,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val currencyText = stringResource(R.string.feature_receipt_api_currency_rial)

    KyanElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimens.radiusExtraLarge),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = dimens.paddingLarge),
            verticalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
        ) {
            // ۱. شماره سفارش + وضعیت سفارش
            OrderNumberHeader(
                orderNumber = receipt.orderNumber,
                statusText = receipt.statusText,
                modifier = Modifier.padding(horizontal = dimens.paddingLarge),
            )

            // خط‌چین با برش نیم‌دایره‌ای بلیت در دو طرف
            TicketDivider(notchColor = KyanTheme.colors.background)

            // ۲. مشخصات مشتری، ثبت‌کننده و تعداد اقلام
            ReceiptCustomerInfo(
                receipt = receipt,
                modifier = Modifier.padding(horizontal = dimens.paddingLarge),
            )

            DashedDivider(
                modifier = Modifier.padding(horizontal = dimens.paddingLarge),
            )

            // ۳. جزئیات مالی
            ReceiptFinancials(
                receipt = receipt,
                currencyText = currencyText,
                modifier = Modifier.padding(horizontal = dimens.paddingLarge),
            )

            // ۴. کادر برجسته مبلغ قابل پرداخت
            PayableAmountBox(
                finalPrice = receipt.finalPrice,
                currencyText = currencyText,
                modifier = Modifier.padding(horizontal = dimens.paddingLarge),
            )
        }
    }
}

@Composable
private fun OrderNumberHeader(
    orderNumber: String,
    statusText: String,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val typography = KyanTheme.typography
    val colors = KyanTheme.colors

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall / 2),
        ) {
            Text(
                text = stringResource(R.string.feature_receipt_api_order_number_label),
                style = typography.labelMedium,
                color = colors.onSurfaceVariant,
            )
            Text(
                text = orderNumber,
                style = typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = colors.primary,
            )
        }

        StatusChip(text = statusText)
    }
}

@Composable
private fun ReceiptCustomerInfo(
    receipt: OrderReceiptArgs,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens

    val quantityFormatted = remember(receipt.totalQuantity) { formatAmount(receipt.totalQuantity) }
    val itemsCountText = stringResource(
        R.string.feature_receipt_api_items_count_format,
        receipt.distinctItemCount,
        quantityFormatted,
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
    ) {
        ReceiptInfoRow(
            label = stringResource(R.string.feature_receipt_api_customer_label),
            value = receipt.customerName,
        )

        receipt.nationalCode?.takeIf { it.isNotBlank() }?.let { code ->
            // کد ملی ماسک‌شده (مثل ۰۰۱۲۳*****۹) در زمینه‌ی RTL جابه‌جا نمایش داده می‌شد؛
            // با جهت LTR ترتیب منطقی رشته‌ی سرور حفظ می‌شود.
            ReceiptInfoRow(
                label = stringResource(R.string.feature_receipt_api_national_code_label),
                value = code,
                forceLtr = true,
            )
        }

        ReceiptInfoRow(
            label = stringResource(R.string.feature_receipt_api_registrar_label),
            value = receipt.registrarName,
        )

        ReceiptInfoRow(
            label = stringResource(R.string.feature_receipt_api_items_count_label),
            value = itemsCountText,
        )
    }
}

@Composable
private fun ReceiptFinancials(
    receipt: OrderReceiptArgs,
    currencyText: String,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val primary = KyanTheme.colors.primary

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
    ) {
        ReceiptAmountRow(
            label = stringResource(R.string.feature_receipt_api_total_price_label),
            amount = receipt.totalPrice,
            currencyText = currencyText,
            amountColor = primary,
        )

        if (receipt.discountAmount.signum() > 0) {
            ReceiptDiscountRow(
                label = stringResource(R.string.feature_receipt_api_discount_label),
                discountAmount = receipt.discountAmount,
                currencyText = currencyText,
            )
        }

        if (receipt.taxAmount.signum() > 0) {
            ReceiptAmountRow(
                label = stringResource(R.string.feature_receipt_api_tax_label),
                amount = receipt.taxAmount,
                currencyText = currencyText,
                amountColor = primary,
            )
        }
    }
}

@Composable
private fun PayableAmountBox(
    finalPrice: BigDecimal,
    currencyText: String,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val typography = KyanTheme.typography
    val colors = KyanTheme.colors
    val shape = RoundedCornerShape(dimens.radiusMedium)

    val backgroundBrush = remember(colors.primary) {
        Brush.horizontalGradient(
            listOf(
                colors.primary.copy(alpha = PAYABLE_BOX_GRADIENT_START_ALPHA),
                colors.primary.copy(alpha = PAYABLE_BOX_GRADIENT_END_ALPHA),
            ),
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(backgroundBrush)
            .border(
                width = dimens.borderWidth,
                color = colors.primary.copy(alpha = PAYABLE_BOX_BORDER_ALPHA),
                shape = shape,
            )
            .padding(
                horizontal = dimens.paddingMedium,
                vertical = dimens.paddingSmall * 1.5f,
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.feature_receipt_api_payable_amount_label),
            style = typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = colors.onSurface,
        )

        KyanPriceText(
            price = finalPrice,
            currencyText = currencyText,
            textStyle = typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            priceColor = colors.primary,
            currencyColor = colors.primary,
        )
    }
}

// =============================================================================
// ROWS & SMALL PARTS
// =============================================================================

@Composable
private fun ReceiptInfoRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    forceLtr: Boolean = false,
) {
    val baseStyle = KyanTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
    val valueStyle = if (forceLtr) baseStyle.copy(textDirection = TextDirection.Ltr) else baseStyle

    KyanLabeledDashedRow(
        label = label,
        modifier = modifier,
    ) {
        Text(
            text = value,
            style = valueStyle,
            color = KyanTheme.colors.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ReceiptAmountRow(
    label: String,
    amount: BigDecimal,
    currencyText: String,
    amountColor: Color,
    modifier: Modifier = Modifier,
) {
    KyanLabeledDashedRow(
        label = label,
        modifier = modifier,
    ) {
        KyanPriceText(
            price = amount,
            currencyText = currencyText,
            textStyle = KyanTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            priceColor = amountColor,
            currencyColor = amountColor,
        )
    }
}

@Composable
private fun ReceiptDiscountRow(
    label: String,
    discountAmount: BigDecimal,
    currencyText: String,
    modifier: Modifier = Modifier,
) {
    val formattedNumber = remember(discountAmount) { formatAmount(discountAmount) }
    val discountText = "- $formattedNumber $currencyText"

    KyanLabeledDashedRow(
        label = label,
        modifier = modifier,
    ) {
        Text(
            text = discountText,
            style = KyanTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = KyanTheme.colors.tertiary,
        )
    }
}

@Composable
private fun StatusChip(
    text: String,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val typography = KyanTheme.typography
    val colors = KyanTheme.colors

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = colors.secondary.copy(alpha = STATUS_PILL_BG_ALPHA),
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = dimens.paddingMedium,
                vertical = dimens.paddingExtraSmall * 1.5f,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
        ) {
            Box(
                modifier = Modifier
                    .size(STATUS_DOT_SIZE)
                    .background(color = colors.secondary, shape = CircleShape),
            )
            Text(
                text = text,
                style = typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.secondary,
            )
        }
    }
}

@Composable
private fun TicketDivider(
    notchColor: Color,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val lineColor = KyanTheme.colors.outlineVariant.copy(alpha = DASHED_DIVIDER_ALPHA)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(TICKET_NOTCH_RADIUS * 2),
    ) {
        val notchRadiusPx = TICKET_NOTCH_RADIUS.toPx()
        val centerY = size.height / 2f

        drawLine(
            color = lineColor,
            start = Offset(notchRadiusPx, centerY),
            end = Offset(size.width - notchRadiusPx, centerY),
            strokeWidth = dimens.borderWidth.toPx(),
            pathEffect = PathEffect.dashPathEffect(
                intervals = floatArrayOf(DASH_ON_WIDTH.toPx(), DASH_OFF_WIDTH.toPx()),
            ),
        )

        drawCircle(
            color = notchColor,
            radius = notchRadiusPx,
            center = Offset(0f, centerY),
        )
        drawCircle(
            color = notchColor,
            radius = notchRadiusPx,
            center = Offset(size.width, centerY),
        )
    }
}

// =============================================================================
// NEXT STEPS
// =============================================================================

@Composable
private fun NextStepsSection(modifier: Modifier = Modifier) {
    val dimens = KyanTheme.dimens
    val typography = KyanTheme.typography
    val colors = KyanTheme.colors

    val steps = listOf(
        stringResource(R.string.feature_receipt_api_next_step_1),
        stringResource(R.string.feature_receipt_api_next_step_2),
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
    ) {
        Text(
            text = stringResource(R.string.feature_receipt_api_next_steps_title),
            style = typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = colors.primary,
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(dimens.radiusLarge),
            color = KyanTheme.extendedColors.cardWarm.copy(alpha = NEXT_STEPS_BG_ALPHA),
        ) {
            Column(modifier = Modifier.padding(dimens.paddingMedium)) {
                steps.forEachIndexed { index, text ->
                    NextStepItem(
                        stepNumber = (index + 1).toPersianDigits(),
                        text = text,
                        showConnector = index < steps.lastIndex,
                    )
                }
            }
        }
    }
}

@Composable
private fun NextStepItem(
    stepNumber: String,
    text: String,
    showConnector: Boolean,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val typography = KyanTheme.typography
    val colors = KyanTheme.colors

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxHeight(),
        ) {
            Box(
                modifier = Modifier
                    .size(dimens.iconSizeMedium + dimens.paddingExtraSmall)
                    .background(
                        color = colors.secondary.copy(alpha = STEP_BADGE_GLOW_ALPHA),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    modifier = Modifier.size(dimens.iconSizeMedium),
                    shape = CircleShape,
                    color = colors.secondary,
                    contentColor = colors.onSecondary,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = stepNumber,
                            style = typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            if (showConnector) {
                Box(
                    modifier = Modifier
                        .width(dimens.borderWidth * 1.5f)
                        .weight(1f)
                        .padding(vertical = dimens.paddingExtraSmall / 2)
                        .clip(CircleShape)
                        .background(colors.secondary.copy(alpha = STEP_CONNECTOR_ALPHA)),
                )
            }
        }

        Text(
            text = text,
            style = typography.bodyMedium,
            color = colors.onSurfaceVariant,
            modifier = Modifier
                .weight(1f)
                .padding(
                    top = dimens.paddingExtraSmall / 2,
                    bottom = if (showConnector) dimens.paddingSmall else 0.dp,
                ),
        )
    }
}

// =============================================================================
// BOTTOM ACTIONS
// =============================================================================

@Composable
private fun ReceiptBottomActions(
    onNewOrderClick: () -> Unit,
    onOrdersListClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val typography = KyanTheme.typography
    val colors = KyanTheme.colors
    val dividerColor = colors.outlineVariant.copy(alpha = BOTTOM_BAR_DIVIDER_ALPHA)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.background)
            .drawBehind {
                drawLine(
                    color = dividerColor,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = dimens.borderWidth.toPx(),
                )
            }
            .navigationBarsPadding()
            .padding(dimens.paddingMedium),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = dimens.maxContentWidth)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KyanOutlinedButton(
                onClick = onOrdersListClick,
                shape = RoundedCornerShape(dimens.radiusLarge),
                modifier = Modifier
                    .weight(1f)
                    .height(dimens.defaultButtonHeight),
            ) {
                Text(
                    text = stringResource(R.string.feature_receipt_api_orders_list_button),
                    style = typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            KyanButton(
                onClick = onNewOrderClick,
                container = KyanButtonDefaults.orangeGradient(),
                shape = RoundedCornerShape(dimens.radiusLarge),
                modifier = Modifier
                    .weight(1f)
                    .height(dimens.defaultButtonHeight),
                text = {
                    Text(
                        text = stringResource(R.string.feature_receipt_api_new_order_button),
                        style = typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
            )
        }
    }
}
// =============================================================================
// PREVIEW
// =============================================================================

@DevicePreviews
@Composable
private fun OrderReceiptScreenPreview() {
    KyanTheme {
        OrderReceiptContent(
            receipt = OrderReceiptArgs(
                orderNumber = "۱۴۰۵-۰۲۴۱",
                statusText = "در انتظار پرداخت",
                customerName = "علی رضایی",
                nationalCode = "۰۰۱۲۳*****۹",
                registrarName = "رضا نوری",
                distinctItemCount = 2,
                totalQuantity = BigDecimal(3),
                totalPrice = BigDecimal("888000000"),
                discountAmount = BigDecimal("18800000"),
                taxAmount = BigDecimal.ZERO,
                finalPrice = BigDecimal("869200000"),
            ),
            onNewOrderClick = {},
            onOrdersListClick = {},
        )
    }
}

/** بدون کد ملی و تخفیف، با مالیات. */
@DevicePreviews
@Composable
private fun OrderReceiptScreenTaxOnlyPreview() {
    KyanTheme {
        OrderReceiptContent(
            receipt = OrderReceiptArgs(
                orderNumber = "۱۴۰۵-۰۲۴۲",
                statusText = "پرداخت شده",
                customerName = "مشتری با نام خیلی طولانی برای تست سرریز متن",
                nationalCode = null,
                registrarName = "رضا نوری",
                distinctItemCount = 1,
                totalQuantity = BigDecimal(1),
                totalPrice = BigDecimal("120000000"),
                discountAmount = BigDecimal.ZERO,
                taxAmount = BigDecimal("10800000"),
                finalPrice = BigDecimal("130800000"),
            ),
            onNewOrderClick = {},
            onOrdersListClick = {},
        )
    }
}
