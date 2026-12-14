package com.kyansoftco.instore.ordering.feature.receipt.impl

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.kyansoftco.instore.ordering.core.designsystem.component.DashedDivider
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanBrandHeader
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanBrandHeaderSubtitle
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanBrandHeaderTitle
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButton
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButtonDefaults
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanElevatedCard
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanOutlinedButton
import com.kyansoftco.instore.ordering.core.designsystem.component.LocalKioskMessageHostState
import com.kyansoftco.instore.ordering.core.designsystem.component.kyanPullUp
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

private const val TOTAL_AUTO_RETURN_SECONDS = 20
private const val STATUS_PILL_BG_ALPHA = 0.14f
private const val PAYABLE_BOX_GRADIENT_START_ALPHA = 0.10f
private const val PAYABLE_BOX_GRADIENT_END_ALPHA = 0.03f
private const val PAYABLE_BOX_BORDER_ALPHA = 0.14f
private const val BOTTOM_BAR_DIVIDER_ALPHA = 0.5f
private const val STEP_BADGE_GLOW_ALPHA = 0.20f
private const val STEP_CONNECTOR_ALPHA = 0.25f
private const val NEXT_STEPS_BG_ALPHA = 0.5f
private const val SUCCESS_BADGE_GLOW_ALPHA = 0.28f
private const val SUCCESS_RING_ALPHA = 0.45f
private const val SUCCESS_RING_MAX_SCALE = 1.5f
private const val SUCCESS_RING_DURATION_MS = 900
private const val SUCCESS_BADGE_INITIAL_SCALE = 0.6f
private const val COUNTDOWN_PILL_BG_ALPHA = 0.07f
private const val COUNTDOWN_PILL_BORDER_ALPHA = 0.16f
private const val COUNTDOWN_TRACK_ALPHA = 0.18f
private const val COUNTDOWN_ANIMATION_MS = 900

private const val FIT_SHRINK_FACTOR = 0.9f
private val MIN_FIT_FONT_SIZE = 12.sp

private const val PERSIAN_ZERO = '۰'

private val SUCCESS_RING_STROKE_WIDTH = 2.dp
private val STATUS_DOT_SIZE = 6.dp
private val COUNTDOWN_RING_SIZE = 20.dp
private val COUNTDOWN_RING_STROKE = 2.5.dp

private fun formatAmount(value: BigDecimal): String =
    NumberFormat.getNumberInstance(Locale.US).format(value)

/** 1 -> ۱، 2 -> ۲ ... */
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
                is ShowError -> scope.launch { messageHostState.showError(effect.message) }
                NavigateToNewOrder -> onNewOrderClick()
                NavigateToOrdersList -> onOrdersListClick()
            }
        },
        onStart = { emit -> emit(Init(receipt)) },
    ) { state, emit, _ ->
        val uiState = state as? OrderReceiptState.ShowOrderReceipt ?: return@BaseScreen

        val handleNewOrder = remember(emit) { { emit(NewOrderClicked) } }
        val handleOrdersList = remember(emit) { { emit(OrdersListClicked) } }

        OrderReceiptContent(
            receipt = uiState.receipt ?: receipt,
            remainingSeconds = uiState.remainingSeconds,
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
    remainingSeconds: Int,
    onNewOrderClick: () -> Unit,
    onOrdersListClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val cardOverlap = dimens.paddingExtraLarge

    val contentVisibleState = remember { MutableTransitionState(false).apply { targetState = true } }

    RtlContent {
        Scaffold(
            bottomBar = {
                ReceiptBottomActions(
                    remainingSeconds = remainingSeconds,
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
                    modifier = Modifier.kyanPullUp(cardOverlap),
                    enter = fadeIn(animationSpec = tween(durationMillis = 350)),
                ) {
                    Column(
                        modifier = Modifier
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
    KyanBrandHeader(
        modifier = modifier,
        cardOverlap = cardOverlap,
    ) {
        SuccessCheckBadge()

        Spacer(Modifier.height(KyanTheme.dimens.paddingExtraSmall))

        KyanBrandHeaderTitle(text = stringResource(R.string.feature_receipt_api_header_title))
        KyanBrandHeaderSubtitle(text = stringResource(R.string.feature_receipt_api_header_subtitle))
    }
}

@Composable
private fun SuccessCheckBadge(modifier: Modifier = Modifier) {
    val dimens = KyanTheme.dimens
    val colors = KyanTheme.colors
    val ringColor = colors.onPrimary.copy(alpha = SUCCESS_RING_ALPHA)

    val scale = remember { Animatable(SUCCESS_BADGE_INITIAL_SCALE) }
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
            .size(dimens.iconTileSize + dimens.paddingSmall)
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
                .padding(dimens.paddingLarge),
            verticalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
        ) {
            OrderNumberHeader(
                orderNumber = receipt.orderNumber,
                statusText = receipt.statusText,
            )

            ReceiptCustomerInfo(receipt = receipt)

            DashedDivider()

            ReceiptFinancials(
                receipt = receipt,
                currencyText = currencyText,
            )

            PayableAmountBox(
                finalPrice = receipt.finalPrice,
                currencyText = currencyText,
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
    val typography = KyanTheme.typography
    val colors = KyanTheme.colors

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(KyanTheme.dimens.paddingExtraSmall / 2),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(KyanTheme.dimens.paddingSmall),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.feature_receipt_api_order_number_label),
                style = typography.labelMedium,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            StatusChip(text = statusText)
        }

        FitSingleLineText(
            text = orderNumber,
            style = typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = colors.primary,
        )
    }
}

@Composable
private fun FitSingleLineText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
) {
    var fontSize by remember(text, style) { mutableStateOf(style.fontSize) }
    var readyToDraw by remember(text, style) { mutableStateOf(false) }

    Text(
        text = text,
        style = style,
        color = color,
        fontSize = fontSize,
        maxLines = 1,
        softWrap = false,
        modifier = modifier
            .fillMaxWidth()
            .drawWithContent { if (readyToDraw) drawContent() },
        onTextLayout = { result ->
            if (result.didOverflowWidth && fontSize.isSpecified && fontSize > MIN_FIT_FONT_SIZE) {
                fontSize *= FIT_SHRINK_FACTOR
            } else {
                readyToDraw = true
            }
        },
    )
}

@Composable
private fun ReceiptCustomerInfo(
    receipt: OrderReceiptArgs,
    modifier: Modifier = Modifier,
) {
    val quantityFormatted = remember(receipt.totalQuantity) { formatAmount(receipt.totalQuantity) }
    val itemsCountText = stringResource(
        R.string.feature_receipt_api_items_count_format,
        receipt.distinctItemCount,
        quantityFormatted,
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(KyanTheme.dimens.paddingSmall),
    ) {
        ReceiptInfoRow(
            label = stringResource(R.string.feature_receipt_api_customer_label),
            value = receipt.customerName,
        )

        receipt.nationalCode?.takeIf { it.isNotBlank() }?.let { code ->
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
    val primary = KyanTheme.colors.primary

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(KyanTheme.dimens.paddingSmall),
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
    val discountText = remember(discountAmount, currencyText) {
        "- ${formatAmount(discountAmount)} $currencyText"
    }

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
                style = KyanTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
        }
    }
}

// =============================================================================
// NEXT STEPS
// =============================================================================

@Composable
private fun NextStepsSection(modifier: Modifier = Modifier) {
    val dimens = KyanTheme.dimens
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
            style = KyanTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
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
// BOTTOM ACTIONS & AUTO-RETURN COUNTDOWN
// =============================================================================

@Composable
private fun ReceiptBottomActions(
    remainingSeconds: Int,
    onNewOrderClick: () -> Unit,
    onOrdersListClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val typography = KyanTheme.typography
    val colors = KyanTheme.colors
    val dividerColor = colors.outlineVariant.copy(alpha = BOTTOM_BAR_DIVIDER_ALPHA)
    val buttonShape = RoundedCornerShape(dimens.radiusLarge)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.background)
            .drawBehind {
                drawLine(
                    color = dividerColor,
                    start = Offset.Zero,
                    end = Offset(size.width, 0f),
                    strokeWidth = dimens.borderWidth.toPx(),
                )
            }
            .navigationBarsPadding()
            .padding(
                horizontal = dimens.paddingMedium,
                vertical = dimens.paddingSmall * 1.5f,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
    ) {
        AutoReturnCountdownPill(remainingSeconds = remainingSeconds)

        Row(
            modifier = Modifier
                .widthIn(max = dimens.maxContentWidth)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KyanOutlinedButton(
                onClick = onOrdersListClick,
                shape = buttonShape,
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
                shape = buttonShape,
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

@Composable
private fun AutoReturnCountdownPill(
    remainingSeconds: Int,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val colors = KyanTheme.colors
    val safeSeconds = remainingSeconds.coerceIn(0, TOTAL_AUTO_RETURN_SECONDS)

    val animatedProgress by animateFloatAsState(
        targetValue = safeSeconds / TOTAL_AUTO_RETURN_SECONDS.toFloat(),
        animationSpec = tween(durationMillis = COUNTDOWN_ANIMATION_MS, easing = LinearEasing),
        label = "autoReturnProgress",
    )

    val isUrgent = safeSeconds <= 5
    val accentColor = if (isUrgent) colors.secondary else colors.primary

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = accentColor.copy(alpha = COUNTDOWN_PILL_BG_ALPHA),
    ) {
        Row(
            modifier = Modifier
                .border(
                    width = dimens.borderWidth,
                    color = accentColor.copy(alpha = COUNTDOWN_PILL_BORDER_ALPHA),
                    shape = CircleShape,
                )
                .padding(
                    horizontal = dimens.paddingMedium,
                    vertical = dimens.paddingExtraSmall * 1.25f,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
        ) {
            CountdownProgressRing(
                progress = animatedProgress,
                accentColor = accentColor,
            )

            Text(
                text = stringResource(
                    R.string.feature_receipt_api_auto_return_seconds,
                    safeSeconds,
                ),
                style = KyanTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = accentColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun CountdownProgressRing(
    progress: Float,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val trackColor = accentColor.copy(alpha = COUNTDOWN_TRACK_ALPHA)

    Canvas(modifier = modifier.size(COUNTDOWN_RING_SIZE)) {
        val strokeWidthPx = COUNTDOWN_RING_STROKE.toPx()
        val stroke = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)

        drawCircle(
            color = trackColor,
            style = stroke,
        )

        drawArc(
            color = accentColor,
            startAngle = -90f,
            sweepAngle = 360f * progress,
            useCenter = false,
            style = stroke,
        )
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
            remainingSeconds = 14,
            onNewOrderClick = {},
            onOrdersListClick = {},
        )
    }
}
