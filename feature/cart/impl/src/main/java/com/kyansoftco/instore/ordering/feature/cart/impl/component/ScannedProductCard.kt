package com.kyansoftco.instore.ordering.feature.cart.impl.component

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isFinite
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanAsyncImage
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButton
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButtonDefaults
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanElevatedCard
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanMarqueeText
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppDimensions
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppTypography
import com.kyansoftco.instore.ordering.core.model.GeneralTraitModel
import com.kyansoftco.instore.ordering.core.model.ProductModel
import com.kyansoftco.instore.ordering.core.ui.KyanBarcodeTag
import com.kyansoftco.instore.ordering.core.ui.KyanLabeledDashedRow
import com.kyansoftco.instore.ordering.core.ui.KyanPriceText
import com.kyansoftco.instore.ordering.core.ui.util.toCleanString
import com.kyansoftco.instore.ordering.feature.cart.api.R
import java.math.BigDecimal

// شفافیت‌ها (Alphas)
private const val CARD_BORDER_ALPHA = 0.25f
private const val GLOW_RADIAL_ALPHA = 0.08f
private const val DIVIDER_ALPHA = 0.45f
private const val IMAGE_BORDER_ALPHA = 0.35f
private const val PLACEHOLDER_ICON_ALPHA = 0.6f
private const val SECTION_BORDER_ALPHA = 0.35f
private const val HANDLE_PILL_BG_ALPHA = 0.55f
private const val DESCRIPTION_BAR_ALPHA = 0.75f
private const val SCRIM_ALPHA = 0.45f

// ضرایب نسبی (Relative Ratios - بدون هاردکد ابعاد)
private const val DESCRIPTION_LINE_HEIGHT_MULTIPLIER = 1.65f
private const val MAX_SHEET_HEIGHT_FRACTION = 0.92f
private const val MIN_DETAILS_HEIGHT_FRACTION = 0.24f
private const val COMPACT_HEIGHT_THRESHOLD_FRACTION = 0.65f
private const val WIDE_LAYOUT_WIDTH_RATIO = 0.78f
private const val IMAGE_SIZE_TO_BUTTON_HEIGHT = 1.3f
private const val COMPACT_IMAGE_SIZE_TO_BUTTON_HEIGHT = 1.05f
private const val CLOSE_BUTTON_TO_TOUCH_TARGET = 0.72f
private const val DRAG_THRESHOLD_TO_TOUCH_TARGET = 0.65f
private const val GLOW_RADIUS_FACTOR = 0.65f
private const val GLOW_CENTER_X_FACTOR = 0.5f

// ضرایب ظریف المان‌های تزیینی نسبت به paddingExtraSmall و borderWidth
private const val HANDLE_WIDTH_FACTOR = 9f
private const val HANDLE_HEIGHT_FACTOR = 1f
private const val STATUS_DOT_FACTOR = 2f
private const val BADGE_DOT_FACTOR = 1.5f
private const val ACCENT_BAR_WIDTH_FACTOR = 3.5f
private const val SECTION_BAR_HEIGHT_FACTOR = 3.75f

/**
 * جمع‌کننده‌ی دلتای درگ بدون ایجاد Recomposition در هر فریم.
 */
private class DragAccumulator {
    var value = 0f
}

/**
 * کارت کالای اسکن‌شده به‌صورت Bottom Sheet ریسپانسیو (سازگار با PDA، گوشی و کیوسک).
 */
@Composable
internal fun ScannedProductCard(
    product: ProductModel,
    onAddToCart: (ProductModel) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    isAddingToCart: Boolean = false,
    initiallyExpanded: Boolean = false,
) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme
    val density = LocalDensity.current
    val windowInfo = LocalWindowInfo.current
    val screenHeightDp = remember(windowInfo.containerSize.height, density) {
        with(density) { windowInfo.containerSize.height.toDp() }
    }
    val isAvailable = product.quantity > BigDecimal.ZERO
    val hasDetails = remember(product.description, product.properties) {
        !product.description.isNullOrBlank() || product.properties.isNotEmpty()
    }

    var isExpanded by rememberSaveable(product.barcode) { mutableStateOf(initiallyExpanded) }
    val isSheetOpen = isExpanded && hasDetails
    val dragAccumulator = remember { DragAccumulator() }

    val dragThresholdPx = remember(dimens.minTouchTargetSize, density) {
        with(density) { (dimens.minTouchTargetSize * DRAG_THRESHOLD_TO_TOUCH_TARGET).toPx() }
    }

    val currentHasDetails by rememberUpdatedState(hasDetails)
    val toggleExpanded = remember { { if (currentHasDetails) isExpanded = !isExpanded } }
    val addToCart = remember(product, onAddToCart) { { onAddToCart(product) } }

    val onDragDelta by rememberUpdatedState<(Float) -> Unit> { deltaY ->
        if (currentHasDetails) {
            dragAccumulator.value += deltaY
            if (dragAccumulator.value < -dragThresholdPx) {
                isExpanded = true
                dragAccumulator.value = 0f
            } else if (dragAccumulator.value > dragThresholdPx) {
                isExpanded = false
                dragAccumulator.value = 0f
            }
        }
    }

    val dragConnection = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (source == NestedScrollSource.UserInput && available.y > 0f) {
                    onDragDelta(available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                dragAccumulator.value = 0f
                return Velocity.Zero
            }
        }
    }

    val cardShape = remember(dimens.radiusLarge) {
        RoundedCornerShape(topStart = dimens.radiusLarge, topEnd = dimens.radiusLarge)
    }
    val cardBorder = remember(colorScheme.outlineVariant, dimens.borderWidth) {
        BorderStroke(dimens.borderWidth, colorScheme.outlineVariant.copy(alpha = CARD_BORDER_ALPHA))
    }
    val glowColor = colorScheme.primary.copy(alpha = GLOW_RADIAL_ALPHA)

    val scrimAlpha = animateFloatAsState(
        targetValue = if (isSheetOpen) SCRIM_ALPHA else 0f,
        label = "ScannedProductScrim",
    )
    val showScrim by remember { derivedStateOf { scrimAlpha.value > 0f } }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val containerHeight = if (maxHeight.isFinite) maxHeight else screenHeightDp
        val maxSheetHeight = containerHeight * MAX_SHEET_HEIGHT_FRACTION
        val minDetailsHeight = containerHeight * MIN_DETAILS_HEIGHT_FRACTION

        // تشخیص صفحه‌های عریض (کیوسک) و صفحه‌های با ارتفاع کم (PDA) بر اساس ابعاد تم
        val isWide = minOf(maxWidth, dimens.maxContentWidth) >=
            dimens.maxContentWidth * WIDE_LAYOUT_WIDTH_RATIO
        val isCompactHeight = containerHeight < dimens.maxContentWidth * COMPACT_HEIGHT_THRESHOLD_FRACTION

        if (showScrim) {
            SheetScrim(
                alpha = scrimAlpha,
                isInteractive = isSheetOpen,
                onClick = { isExpanded = false },
            )
        }

        KyanElevatedCard(
            shape = cardShape,
            border = cardBorder,
            colors = CardDefaults.elevatedCardColors(
                containerColor = colorScheme.surfaceContainerLowest,
                contentColor = colorScheme.onSurface,
            ),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = dimens.maxContentWidth)
                .fillMaxWidth()
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
                .heightIn(max = maxSheetHeight)
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragEnd = { dragAccumulator.value = 0f },
                        onDragCancel = { dragAccumulator.value = 0f },
                        onVerticalDrag = { change, dragAmount ->
                            change.consume()
                            onDragDelta(dragAmount)
                        },
                    )
                }
                .nestedScroll(dragConnection),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        val radius = size.width * GLOW_RADIUS_FACTOR
                        val center = Offset(size.width * GLOW_CENTER_X_FACTOR, 0f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(glowColor, Color.Transparent),
                                center = center,
                                radius = radius,
                            ),
                            radius = radius,
                            center = center,
                        )
                    }
                    .navigationBarsPadding()
                    .padding(
                        horizontal = dimens.paddingMedium,
                        vertical = if (isCompactHeight) dimens.paddingExtraSmall else dimens.paddingSmall,
                    ),
                verticalArrangement = Arrangement.spacedBy(
                    if (isCompactHeight) dimens.paddingExtraSmall else dimens.paddingSmall,
                ),
            ) {
                SheetTopBar(
                    showHandle = hasDetails,
                    isExpanded = isSheetOpen,
                    isCompact = isCompactHeight,
                    onToggleExpand = toggleExpanded,
                    onClose = onClose,
                )

                // در دستگاه‌های با ارتفاع بسیار کم (PDA) هنگام باز شدن، کل بخش میانی قابل اسکرول می‌شود
                // تا هم هدر و هم جزئیات کاملاً دیده شوند و دکمه پایین ثابت بماند.
                val middleScrollModifier = if (isSheetOpen && isCompactHeight) {
                    Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                } else if (isSheetOpen) {
                    Modifier.weight(1f, fill = false)
                } else {
                    Modifier
                }

                Column(
                    modifier = middleScrollModifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(
                        if (isCompactHeight) dimens.paddingExtraSmall else dimens.paddingSmall,
                    ),
                ) {
                    if (isWide) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
                        ) {
                            ScannedProductHeaderRow(
                                product = product,
                                isCompact = isCompactHeight,
                                onClick = toggleExpanded,
                                modifier = Modifier.weight(1f),
                            )
                            VerticalDivider(
                                thickness = dimens.borderWidth,
                                color = colorScheme.outlineVariant.copy(alpha = DIVIDER_ALPHA),
                                modifier = Modifier.padding(vertical = dimens.paddingExtraSmall),
                            )
                            ScannedProductSummary(
                                product = product,
                                isAvailable = isAvailable,
                                sideBySide = false,
                            )
                        }
                    } else {
                        ScannedProductHeaderRow(
                            product = product,
                            isCompact = isCompactHeight,
                            onClick = toggleExpanded,
                        )
                        ScannedProductSummary(
                            product = product,
                            isAvailable = isAvailable,
                            sideBySide = true,
                            isCompact = isCompactHeight,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    if (isSheetOpen) {
                        ScannedProductDetailsSection(
                            description = product.description,
                            properties = product.properties,
                            scrollable = !isCompactHeight,
                            modifier = if (isCompactHeight) {
                                Modifier.fillMaxWidth()
                            } else {
                                Modifier
                                    .weight(1f, fill = false)
                                    .heightIn(min = minDetailsHeight)
                            },
                        )
                    }
                }

                AddToCartButton(
                    onClick = addToCart,
                    isLoading = isAddingToCart,
                    enabled = isAvailable,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun SheetScrim(
    alpha: State<Float>,
    isInteractive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { this.alpha = alpha.value }
            .background(MaterialTheme.colorScheme.scrim)
            .clickable(
                enabled = isInteractive,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
    )
}

@Composable
private fun SheetTopBar(
    showHandle: Boolean,
    isExpanded: Boolean,
    isCompact: Boolean,
    onToggleExpand: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val closeSize = dimens.minTouchTargetSize * CLOSE_BUTTON_TO_TOUCH_TARGET

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = closeSize),
        contentAlignment = Alignment.Center,
    ) {
        if (showHandle) {
            ExpandDragHandle(
                isExpanded = isExpanded,
                isCompact = isCompact,
                onToggleExpand = onToggleExpand,
            )
        }

        CloseButton(
            onClick = onClose,
            size = closeSize,
            modifier = Modifier.align(Alignment.CenterEnd),
        )
    }
}

@Composable
private fun CloseButton(
    onClick: () -> Unit,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = colorScheme.surfaceContainerHigh,
        contentColor = colorScheme.onSurfaceVariant,
        border = BorderStroke(
            width = dimens.borderWidth,
            color = colorScheme.outlineVariant.copy(alpha = DIVIDER_ALPHA),
        ),
        modifier = modifier.size(size),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = AppIcons.Close,
                contentDescription = stringResource(R.string.feature_cart_api_scanned_product_close),
                modifier = Modifier.size(dimens.iconSizeExtraSmall),
            )
        }
    }
}

@Composable
private fun AddToCartButton(
    onClick: () -> Unit,
    isLoading: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current

    KyanButton(
        onClick = onClick,
        enabled = enabled && !isLoading,
        loading = isLoading,
        container = KyanButtonDefaults.orangeGradient(),
        modifier = modifier.height(dimens.defaultButtonHeight),
        text = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
            ) {
                Icon(
                    imageVector = AppIcons.Add,
                    contentDescription = null,
                    modifier = Modifier.size(dimens.iconSizeSmall),
                )
                Text(
                    text = stringResource(R.string.feature_cart_api_add_to_cart),
                    style = typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
    )
}

@Composable
private fun ExpandDragHandle(
    isExpanded: Boolean,
    isCompact: Boolean,
    onToggleExpand: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme
    val handleWidth = dimens.paddingExtraSmall * HANDLE_WIDTH_FACTOR
    val handleHeight = dimens.paddingExtraSmall * HANDLE_HEIGHT_FACTOR

    Column(
        modifier = modifier
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onToggleExpand)
            .padding(
                horizontal = dimens.paddingMedium,
                vertical = if (isCompact) 0.dp else dimens.paddingExtraSmall / 2,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall / 2),
    ) {
        Box(
            modifier = Modifier
                .width(handleWidth)
                .height(handleHeight)
                .clip(CircleShape)
                .background(colorScheme.outlineVariant),
        )

        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(colorScheme.surfaceContainerLow.copy(alpha = HANDLE_PILL_BG_ALPHA))
                .padding(horizontal = dimens.paddingSmall, vertical = dimens.paddingExtraSmall / 2),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall / 2),
        ) {
            Text(
                text = stringResource(
                    if (isExpanded) {
                        R.string.feature_cart_api_scanned_product_collapse_hint
                    } else {
                        R.string.feature_cart_api_scanned_product_expand_hint
                    },
                ),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Icon(
                imageVector = if (isExpanded) AppIcons.KeyboardArrowDown else AppIcons.KeyboardArrowUp,
                contentDescription = null,
                tint = colorScheme.onSurfaceVariant,
                modifier = Modifier.size(dimens.iconSizeExtraSmall),
            )
        }
    }
}

@Composable
private fun ScannedProductHeaderRow(
    product: ProductModel,
    isCompact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current
    val colorScheme = MaterialTheme.colorScheme
    val dotSize = dimens.paddingExtraSmall * BADGE_DOT_FACTOR

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimens.radiusMedium))
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(
            if (isCompact) dimens.paddingSmall else dimens.paddingMedium,
        ),
    ) {
        ScannedProductImage(
            imageUrl = product.images.firstOrNull(),
            isCompact = isCompact,
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
        ) {
            Surface(
                shape = CircleShape,
                color = colorScheme.primaryContainer,
                contentColor = colorScheme.onPrimaryContainer,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
                    modifier = Modifier.padding(
                        horizontal = dimens.paddingSmall,
                        vertical = dimens.paddingExtraSmall / 2,
                    ),
                ) {
                    Box(
                        modifier = Modifier
                            .size(dotSize)
                            .clip(CircleShape)
                            .background(colorScheme.primary),
                    )
                    Text(
                        text = stringResource(R.string.feature_cart_api_scanned_product_badge),
                        style = typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            KyanMarqueeText(
                text = product.itemName,
                style = (if (isCompact) typography.titleSmall else typography.titleMedium)
                    .copy(fontWeight = FontWeight.ExtraBold),
                color = colorScheme.onSurface,
                maxLines = 1,
            )

            KyanBarcodeTag(barcode = product.barcode)
        }
    }
}

@Composable
private fun ScannedProductSummary(
    product: ProductModel,
    isAvailable: Boolean,
    sideBySide: Boolean,
    modifier: Modifier = Modifier,
    isCompact: Boolean = false,
) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme
    val showPrice = isAvailable && product.shouldShowPrice

    if (sideBySide) {
        Surface(
            shape = RoundedCornerShape(dimens.radiusMedium),
            color = colorScheme.surfaceContainerLow,
            border = BorderStroke(
                width = dimens.borderWidth,
                color = colorScheme.outlineVariant.copy(alpha = SECTION_BORDER_ALPHA),
            ),
            modifier = modifier,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = dimens.paddingMedium,
                        vertical = if (isCompact) dimens.paddingExtraSmall else dimens.paddingSmall,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (showPrice) ProductPrice(product = product)
                Spacer(modifier = Modifier.weight(1f))
                StockChip(quantity = product.quantity, isAvailable = isAvailable)
            }
        }
    } else {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
        ) {
            if (showPrice) ProductPrice(product = product)
            StockChip(quantity = product.quantity, isAvailable = isAvailable)
        }
    }
}

@Composable
private fun ProductPrice(product: ProductModel) {
    KyanPriceText(
        price = product.permanentPrice,
        discountedPrice = product.onSalePrice,
        discountPercent = product.discountPercent,
        discountValidUntil = product.onSalePriceEndDate,
    )
}

@Composable
private fun StockChip(
    quantity: BigDecimal,
    isAvailable: Boolean,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current
    val colorScheme = MaterialTheme.colorScheme
    val successColors = KyanTheme.extendedColors.messageSuccess
    val dotSize = dimens.paddingExtraSmall * STATUS_DOT_FACTOR

    val containerColor = if (isAvailable) successColors.container else colorScheme.errorContainer
    val contentColor = if (isAvailable) successColors.onContainer else colorScheme.onErrorContainer
    val dotColor = if (isAvailable) successColors.accent else colorScheme.error

    Surface(
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
            modifier = Modifier.padding(
                horizontal = dimens.paddingSmall + dimens.paddingExtraSmall,
                vertical = dimens.paddingExtraSmall,
            ),
        ) {
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Text(
                text = if (isAvailable) {
                    stringResource(
                        R.string.feature_cart_api_product_stock_format,
                        quantity.toCleanString(),
                    )
                } else {
                    stringResource(R.string.feature_cart_api_product_out_of_stock)
                },
                style = typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ScannedProductDetailsSection(
    description: String?,
    properties: List<GeneralTraitModel>,
    scrollable: Boolean,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme
    val scrollModifier = if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(scrollModifier),
        verticalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
    ) {
        HorizontalDivider(
            thickness = dimens.borderWidth,
            color = colorScheme.outlineVariant.copy(alpha = DIVIDER_ALPHA),
        )

        if (!description.isNullOrBlank()) {
            DescriptionBlock(description = description)
        }

        if (properties.isNotEmpty()) {
            PropertiesBlock(properties = properties)
        }

        Spacer(modifier = Modifier.height(dimens.paddingExtraSmall))
    }
}

@Composable
private fun DescriptionBlock(
    description: String,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current
    val colorScheme = MaterialTheme.colorScheme
    val barWidth = dimens.borderWidth * ACCENT_BAR_WIDTH_FACTOR

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
    ) {
        SectionTitle(text = stringResource(R.string.feature_cart_api_product_description_title))

        Surface(
            shape = RoundedCornerShape(dimens.radiusMedium),
            color = colorScheme.surfaceContainerLow,
            border = BorderStroke(
                width = dimens.borderWidth,
                color = colorScheme.outlineVariant.copy(alpha = SECTION_BORDER_ALPHA),
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(barWidth)
                        .background(colorScheme.primary.copy(alpha = DESCRIPTION_BAR_ALPHA)),
                )
                Text(
                    text = description,
                    style = typography.bodyMedium.copy(
                        lineHeight = typography.bodyMedium.fontSize * DESCRIPTION_LINE_HEIGHT_MULTIPLIER,
                    ),
                    color = colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .padding(dimens.paddingMedium),
                )
            }
        }
    }
}

@Composable
private fun PropertiesBlock(
    properties: List<GeneralTraitModel>,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
    ) {
        SectionTitle(
            text = stringResource(R.string.feature_cart_api_product_properties_title),
            count = properties.size,
        )

        Surface(
            shape = RoundedCornerShape(dimens.radiusMedium),
            color = colorScheme.surfaceContainerLow,
            border = BorderStroke(
                width = dimens.borderWidth,
                color = colorScheme.outlineVariant.copy(alpha = SECTION_BORDER_ALPHA),
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimens.paddingMedium),
                verticalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
            ) {
                properties.forEach { trait ->
                    KyanLabeledDashedRow(
                        label = trait.name,
                        value = trait.value,
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    count: Int? = null,
) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme
    val barWidth = dimens.borderWidth * ACCENT_BAR_WIDTH_FACTOR
    val barHeight = dimens.paddingExtraSmall * SECTION_BAR_HEIGHT_FACTOR

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
    ) {
        Box(
            modifier = Modifier
                .width(barWidth)
                .height(barHeight)
                .clip(CircleShape)
                .background(colorScheme.primary),
        )
        Text(
            text = text,
            style = LocalAppTypography.current.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = colorScheme.onSurface,
        )
        if (count != null) {
            Surface(
                shape = CircleShape,
                color = colorScheme.primaryContainer,
                contentColor = colorScheme.onPrimaryContainer,
            ) {
                Text(
                    text = count.toString(),
                    style = LocalAppTypography.current.labelSmall.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(
                        horizontal = dimens.paddingSmall,
                        vertical = dimens.paddingExtraSmall / 2,
                    ),
                )
            }
        }
    }
}

@Composable
private fun ScannedProductImage(
    imageUrl: String?,
    isCompact: Boolean,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme
    val ratio = if (isCompact) COMPACT_IMAGE_SIZE_TO_BUTTON_HEIGHT else IMAGE_SIZE_TO_BUTTON_HEIGHT
    val imageSize = dimens.defaultButtonHeight * ratio
    val imageShape = remember(dimens.radiusMedium) { RoundedCornerShape(dimens.radiusMedium) }

    Box(
        modifier = modifier
            .size(imageSize)
            .clip(imageShape)
            .background(colorScheme.surfaceContainerLow)
            .border(
                width = dimens.borderWidth,
                color = colorScheme.outlineVariant.copy(alpha = IMAGE_BORDER_ALPHA),
                shape = imageShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (!imageUrl.isNullOrBlank()) {
            KyanAsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                imageVector = AppIcons.ShoppingCart,
                contentDescription = null,
                tint = colorScheme.onSurfaceVariant.copy(alpha = PLACEHOLDER_ICON_ALPHA),
                modifier = Modifier.size(dimens.iconSizeMedium),
            )
        }
    }
}
