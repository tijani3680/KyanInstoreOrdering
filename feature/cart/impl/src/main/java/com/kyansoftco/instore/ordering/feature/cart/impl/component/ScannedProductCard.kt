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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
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
import com.kyansoftco.instore.ordering.core.ui.KyanIconTile
import com.kyansoftco.instore.ordering.core.ui.KyanLabeledDashedRow
import com.kyansoftco.instore.ordering.core.ui.KyanPriceText
import com.kyansoftco.instore.ordering.core.ui.util.toCleanString
import com.kyansoftco.instore.ordering.feature.cart.api.R
import java.math.BigDecimal

private const val CARD_BORDER_ALPHA = 0.35f
private const val TILE_BACKGROUND_ALPHA = 0.6f
private const val DIVIDER_ALPHA = 0.4f
private const val IMAGE_BORDER_ALPHA = 0.5f
private const val SECTION_BORDER_ALPHA = 0.4f
private const val DESCRIPTION_BAR_ALPHA = 0.6f
private const val DESCRIPTION_LINE_HEIGHT_MULTIPLIER = 1.6f
private const val SCRIM_ALPHA = 0.45f
private const val DRAG_THRESHOLD_PX = 36f

// سقف ارتفاع کارت نسبت به ارتفاع کل لایه (صفحه). زیر این سقف کارت به اندازه‌ی محتوا باز می‌شود.
private const val MAX_SHEET_HEIGHT_FRACTION = 0.9f
private val MaxSheetHeightFallback = 560.dp

// اندازه‌ی عکس و دکمه‌ی بستن نسبت به ابعاد تم؛ روی هر اندازه‌ی صفحه متناسب می‌مانند.
private const val IMAGE_SIZE_TO_BUTTON_HEIGHT = 1.3f
private const val CLOSE_BUTTON_TO_TOUCH_TARGET = 0.7f

// از این عرض (عرض خود کارت) به بالا، هدر و قیمت در یک ردیف می‌آیند. دکمه همیشه پایین است.
private val WideLayoutMinWidth = 560.dp

private val DragHandleWidth = 36.dp
private val DragHandleHeight = 4.dp
private val StatusDotSize = 8.dp
private val BadgeDotSize = 6.dp
private val SectionBarWidth = 3.dp
private val SectionBarHeight = 14.dp
private val DescriptionBarWidth = 3.dp

/**
 * جمع‌کننده‌ی دلتای درگ. عمداً state اسنپ‌شات نیست: دلتاها در هر فریم می‌آیند و هیچ
 * composable‌ی آن را نمی‌خواند، پس نوشتن در snapshot فقط هزینه است.
 */
private class DragAccumulator {
    var value = 0f
}

/**
 * کارت کالای اسکن‌شده، به‌صورت یک «شیت» پایین صفحه.
 *
 * این کامپوننت یک لایه‌ی تمام‌اندازه است و باید روی کل محتوای صفحه قرار بگیرد
 * (نه فقط فضای باقی‌مانده)، تا بتواند تا ۹۰٪ ارتفاع صفحه باز شود. وقتی بسته است
 * فقط خود کارت لمس را می‌گیرد و بقیه‌ی صفحه در دسترس می‌ماند.
 *
 * چیدمان کارت (از بالا به پایین): نوار بالا (هندل/بستن)، هدر کالا، قیمت و موجودی،
 * بخش توضیحات و ویژگی‌ها (فقط وقتی باز است)، و دکمه‌ی افزودن به سبد.
 * دکمه در همه‌ی اندازه‌ی صفحه‌ها همیشه ته کارت و تمام‌عرض است.
 *
 * ارتفاع: کارت بسته به اندازه‌ی محتواست. وقتی باز می‌شود هم به اندازه‌ی محتوا بزرگ می‌شود
 * و فقط اگر محتوا از [MAX_SHEET_HEIGHT_FRACTION] ارتفاع صفحه بیشتر باشد همان‌جا سقف می‌خورد؛
 * آن‌وقت فقط بخش توضیحات و ویژگی‌ها اسکرول می‌شود و هدر، قیمت و دکمه ثابت می‌مانند.
 *
 * - کشیدن به بالا روی هر جای کارت، یا لمس هندل/هدر: باز می‌شود (اگر توضیحات یا ویژگی داشته باشد).
 * - کشیدن به پایین، لمس هندل/هدر یا لمس پس‌زمینه‌ی تیره: جمع می‌شود.
 * - دکمه‌ی بستن: کارت را کامل می‌بندد ([onClose]).
 * - موجودی صفر: «ناموجود»، بدون قیمت، و افزودن به سبد غیرفعال.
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

    val isAvailable = product.quantity > BigDecimal.ZERO
    val hasDetails = remember(product.description, product.properties) {
        !product.description.isNullOrBlank() || product.properties.isNotEmpty()
    }

    var isExpanded by rememberSaveable(product.barcode) { mutableStateOf(initiallyExpanded) }
    // بدون محتوا چیزی برای نمایش نیست، پس شیت هیچ‌وقت «باز» حساب نمی‌شود.
    val isSheetOpen = isExpanded && hasDetails
    val dragAccumulator = remember { DragAccumulator() }

    val toggleExpanded = { if (hasDetails) isExpanded = !isExpanded }
    val addToCart = { onAddToCart(product) }

    // آخرین نسخه‌ی منطق درگ؛ pointerInput و nestedScroll فقط یک بار ساخته می‌شوند.
    val onDragDelta by rememberUpdatedState<(Float) -> Unit>({ deltaY ->
        if (hasDetails) {
            dragAccumulator.value += deltaY
            if (dragAccumulator.value < -DRAG_THRESHOLD_PX) {
                isExpanded = true
                dragAccumulator.value = 0f
            } else if (dragAccumulator.value > DRAG_THRESHOLD_PX) {
                isExpanded = false
                dragAccumulator.value = 0f
            }
        }
    })

    // وقتی محتوای اسکرولی داخل شیت به ابتدا رسیده و کاربر باز هم به پایین می‌کشد،
    // باقی‌مانده‌ی کشیدن به این‌جا می‌رسد و شیت جمع می‌شود.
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
    val cardBorder = remember(colorScheme.outline, dimens.borderWidth) {
        BorderStroke(dimens.borderWidth, colorScheme.outline.copy(alpha = CARD_BORDER_ALPHA))
    }

    // State خام (بدون `by`): مقدار فقط در فاز draw خوانده می‌شود، پس انیمیشن
    // هیچ recomposition‌ای ایجاد نمی‌کند.
    val scrimAlpha = animateFloatAsState(
        targetValue = if (isSheetOpen) SCRIM_ALPHA else 0f,
        label = "ScannedProductScrim",
    )
    // فقط وقتی true/false می‌شود که scrim واقعاً پدیدار یا کاملاً محو شود.
    val showScrim by remember { derivedStateOf { scrimAlpha.value > 0f } }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val maxSheetHeight = if (maxHeight.isFinite) {
            maxHeight * MAX_SHEET_HEIGHT_FRACTION
        } else {
            MaxSheetHeightFallback
        }
        val isWide = minOf(maxWidth, dimens.maxContentWidth) >= WideLayoutMinWidth

        // پس‌زمینه‌ی تیره فقط وقتی شیت باز است (یا در حال محو شدن) وجود دارد؛ لمسش شیت را جمع می‌کند.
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
                containerColor = colorScheme.surface,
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
                // کارت به اندازه‌ی محتواست و فقط از این سقف بزرگ‌تر نمی‌شود.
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
                    .padding(horizontal = dimens.paddingMedium, vertical = dimens.paddingSmall),
                verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
            ) {
                SheetTopBar(
                    showHandle = hasDetails,
                    isExpanded = isSheetOpen,
                    onToggleExpand = toggleExpanded,
                    onClose = onClose,
                )

                if (isWide) {
                    // کیوسک/لندسکیپ: هدر | قیمت و موجودی، در یک ردیف
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
                    ) {
                        ScannedProductHeaderRow(
                            product = product,
                            onClick = toggleExpanded,
                            modifier = Modifier.weight(1f),
                        )
                        ScannedProductSummary(
                            product = product,
                            isAvailable = isAvailable,
                            sideBySide = false,
                        )
                    }
                } else {
                    // گوشی: ستونی
                    ScannedProductHeaderRow(product = product, onClick = toggleExpanded)
                    ScannedProductSummary(
                        product = product,
                        isAvailable = isAvailable,
                        sideBySide = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                if (isSheetOpen) {
                    // به اندازه‌ی محتوا (fill = false) و حداکثر تا فضای باقی‌مانده‌ی شیت؛
                    // فضای دکمه‌ی پایین از قبل رزرو شده، پس دکمه همیشه دیده می‌شود.
                    ScannedProductDetailsSection(
                        description = product.description,
                        properties = product.properties,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }

                // همیشه ته کارت، در همه‌ی اندازه‌ی صفحه‌ها.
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

/**
 * پس‌زمینه‌ی تیره‌ی پشت شیت. شفافیتش فقط در فاز draw خوانده می‌شود.
 * [isInteractive] false است وقتی در حال محو شدن است، تا لمس را نگیرد.
 */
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

/**
 * نوار بالای کارت: هندل در وسط (فقط وقتی محتوایی برای باز شدن هست) و دکمه‌ی بستن در انتها.
 * کشیدن روی کل کارت مدیریت می‌شود؛ هندل فقط لمس و نشانه‌ی بصری است.
 */
@Composable
private fun SheetTopBar(
    showHandle: Boolean,
    isExpanded: Boolean,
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
                horizontalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
            ) {
                Icon(
                    imageVector = AppIcons.Add,
                    contentDescription = null,
                    modifier = Modifier.size(dimens.iconSizeExtraSmall),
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

/** هندل بالای شیت. */
@Composable
private fun ExpandDragHandle(
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(dimens.radiusSmall))
            .clickable(role = Role.Button, onClick = onToggleExpand)
            .padding(horizontal = dimens.paddingLarge, vertical = dimens.paddingExtraSmall / 2),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall / 2),
    ) {
        Box(
            modifier = Modifier
                .width(DragHandleWidth)
                .height(DragHandleHeight)
                .clip(CircleShape)
                .background(colorScheme.outlineVariant),
        )

        Row(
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
                style = MaterialTheme.typography.labelSmall,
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
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current
    val colorScheme = MaterialTheme.colorScheme

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimens.radiusMedium))
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
    ) {
        ScannedProductImage(imageUrl = product.images.firstOrNull())

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
        ) {
            // نشان «کالای اسکن‌شده» با یک نقطه‌ی رنگی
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
                            .size(BadgeDotSize)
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
                style = typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colorScheme.onSurface,
                maxLines = 1,
            )

            KyanBarcodeTag(barcode = product.barcode)
        }
    }
}

/**
 * قیمت و چیپ موجودی.
 * قیمت فقط وقتی [isAvailable] و [ProductModel.shouldShowPrice] باشد نمایش داده می‌شود.
 *
 * [sideBySide] = true (گوشی): داخل یک نوار نرم، قیمت یک سمت و چیپ سمت دیگر.
 * [sideBySide] = false (کیوسک): قیمت و چیپ زیر هم، بدون پس‌زمینه.
 */
@Composable
private fun ScannedProductSummary(
    product: ProductModel,
    isAvailable: Boolean,
    sideBySide: Boolean,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme
    val showPrice = isAvailable && product.shouldShowPrice

    if (sideBySide) {
        Surface(
            shape = RoundedCornerShape(dimens.radiusMedium),
            color = colorScheme.surfaceContainerLow,
            modifier = modifier,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimens.paddingMedium, vertical = dimens.paddingSmall),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (showPrice) ProductPrice(product = product)
                // چیپ همیشه به انتهای ردیف می‌چسبد، چه قیمت باشد چه نباشد.
                Spacer(modifier = Modifier.weight(1f))
                StockChip(quantity = product.quantity, isAvailable = isAvailable)
            }
        }
    } else {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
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

/** چیپ موجودی: سبز با تعداد وقتی موجود است، قرمز با «ناموجود» وقتی صفر است. */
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

    val containerColor = if (isAvailable) successColors.container else colorScheme.errorContainer
    val contentColor = if (isAvailable) successColors.onContainer else colorScheme.onErrorContainer
    val dotColor = if (isAvailable) successColors.accent else colorScheme.error

    Surface(
        shape = RoundedCornerShape(dimens.radiusSmall),
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
            modifier = Modifier.padding(
                horizontal = dimens.paddingSmall,
                vertical = dimens.paddingExtraSmall,
            ),
        ) {
            Box(
                modifier = Modifier
                    .size(StatusDotSize)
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

/**
 * توضیحات و ویژگی‌ها. ارتفاعی که [modifier] می‌دهد را می‌گیرد (به اندازه‌ی محتوا، تا سقف
 * فضای موجود) و اگر محتوا بیشتر بود داخلش اسکرول می‌شود.
 */
@Composable
private fun ScannedProductDetailsSection(
    description: String?,
    properties: List<GeneralTraitModel>,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
    ) {
        HorizontalDivider(color = colorScheme.outline.copy(alpha = DIVIDER_ALPHA))

        if (!description.isNullOrBlank()) {
            DescriptionBlock(description = description)
        }

        if (properties.isNotEmpty()) {
            PropertiesBlock(properties = properties)
        }

        Spacer(modifier = Modifier.height(dimens.paddingSmall))
    }
}

/** توضیحات: کارت نرم با خط رنگی کنار متن. */
@Composable
private fun DescriptionBlock(
    description: String,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
    ) {
        SectionTitle(text = stringResource(R.string.feature_cart_api_product_description_title))

        Surface(
            shape = RoundedCornerShape(dimens.radiusMedium),
            color = colorScheme.surfaceContainerLow,
            border = BorderStroke(dimens.borderWidth, colorScheme.outlineVariant.copy(alpha = SECTION_BORDER_ALPHA)),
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
                        .width(DescriptionBarWidth)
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

/** ویژگی‌ها: همه داخل یک کارت، هر کدام با KyanLabeledDashedRow. */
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
            border = BorderStroke(dimens.borderWidth, colorScheme.outlineVariant.copy(alpha = SECTION_BORDER_ALPHA)),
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

/** عنوان بخش با یک خط رنگی و (اختیاری) نشان تعداد. */
@Composable
private fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    count: Int? = null,
) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
    ) {
        Box(
            modifier = Modifier
                .width(SectionBarWidth)
                .height(SectionBarHeight)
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
private fun ScannedProductImage(imageUrl: String?) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme
    val tileColor = colorScheme.surfaceContainerHigh.copy(alpha = TILE_BACKGROUND_ALPHA)
    val imageSize = dimens.defaultButtonHeight * IMAGE_SIZE_TO_BUTTON_HEIGHT

    if (imageUrl.isNullOrBlank()) {
        KyanIconTile(
            imageVector = AppIcons.Image,
            contentDescription = null,
            backgroundColor = tileColor,
            tint = colorScheme.outline,
            cornerRadius = dimens.radiusMedium,
            size = imageSize,
        )
    } else {
        val shape = RoundedCornerShape(dimens.radiusMedium)
        Box(
            modifier = Modifier
                .size(imageSize)
                .clip(shape)
                .background(tileColor)
                .border(
                    width = dimens.borderWidth,
                    color = colorScheme.outlineVariant.copy(alpha = IMAGE_BORDER_ALPHA),
                    shape = shape,
                ),
        ) {
            KyanAsyncImage(
                model = imageUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
