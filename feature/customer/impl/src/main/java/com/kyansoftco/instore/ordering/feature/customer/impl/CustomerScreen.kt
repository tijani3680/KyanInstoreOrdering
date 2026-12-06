package com.kyansoftco.instore.ordering.feature.customer.impl

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButton
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButtonDefaults
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanOutlinedCard
import com.kyansoftco.instore.ordering.core.designsystem.component.LocalKioskMessageHostState
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppDimensions
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppTypography
import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.model.CustomerInfoArgs
import com.kyansoftco.instore.ordering.core.ui.KyanStepIndicator
import com.kyansoftco.instore.ordering.core.ui.KyanToolbar
import com.kyansoftco.instore.ordering.core.ui.RtlContent
import com.kyansoftco.instore.ordering.core.ui.base.BaseScreen
import com.kyansoftco.instore.ordering.core.ui.util.DevicePreviews
import com.kyansoftco.instore.ordering.core.ui.util.PreviewData.PreviewCustomerInfo
import com.kyansoftco.instore.ordering.feature.customer.api.R.string
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerAction.BackClicked
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerAction.Continue
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerAction.CreateCustomer
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerAction.CreateCustomerClicked
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerAction.DismissCreateCustomerDialog
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerAction.DismissNotFoundDialog
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerAction.Init
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerAction.SearchCustomerByNationalId
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerAction.ToggleCustomerSelection
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerEffect.NavigateToOrderCart
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerEffect.NavigateToProfile
import com.kyansoftco.instore.ordering.feature.customer.impl.CustomerEffect.ShowError
import com.kyansoftco.instore.ordering.feature.customer.impl.component.CreateCustomerDialog
import com.kyansoftco.instore.ordering.feature.customer.impl.component.CustomerNotFoundDialog
import com.kyansoftco.instore.ordering.feature.customer.impl.component.CustomerSearchCard
import com.kyansoftco.instore.ordering.feature.customer.impl.component.CustomerSearchResultCard
import kotlinx.coroutines.launch

// =============================================================================
// SCREEN (stateful)
// =============================================================================

@Composable
fun CustomerScreen(
    onBackClick: () -> Unit,
    onNavigateToOrderCart: (CustomerInfo) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CustomerViewModel = hiltViewModel(),
) {
    val messageHostState = LocalKioskMessageHostState.current
    val scope = rememberCoroutineScope()

    BaseScreen(
        viewModel = viewModel,
        handleEffect = { effect ->
            when (effect) {
                is ShowError -> scope.launch { messageHostState.showError(effect.message) }
                is NavigateToOrderCart -> onNavigateToOrderCart(effect.customerInfo)
                NavigateToProfile -> onBackClick()
            }
        },
        onStart = { emit -> emit(Init) },
    ) { state, emit, _ ->
        val uiState = state as? CustomerState.Init ?: return@BaseScreen

        CustomerContent(
            uiState = uiState,
            onAction = emit,
            modifier = modifier,
        )
    }
}

// =============================================================================
// CONTENT (stateless)
// =============================================================================

@Composable
private fun CustomerContent(
    uiState: CustomerState.Init,
    onAction: (CustomerAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Non-null only when a found customer is also selected; drives the bottom button.
    val selectedCustomer = uiState.customerInfo?.takeIf { uiState.isCustomerSelected }

    RtlContent {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            KyanToolbar(
                title = stringResource(string.feature_customer_api_toolbar_title),
                onBackClick = { onAction(BackClicked) },
            )

            CustomerBody(
                uiState = uiState,
                onAction = onAction,
                modifier = Modifier.weight(1f),
            )

            CustomerBottomBar(
                selectedCustomer = selectedCustomer,
                onContinueClick = { onAction(Continue) },
            )
        }

        // Dialogs live INSIDE RtlContent: they read the layout direction of the place they are
        // called from, so calling them outside would make them LTR while the screen is RTL.
        CustomerDialogs(
            uiState = uiState,
            onAction = onAction,
        )
    }
}

// =============================================================================
// PRIVATE PARTS
// =============================================================================

/** Content column capped to the app's max content width (centered by the parent). */
@Composable
private fun Modifier.contentWidth(): Modifier =
    widthIn(max = LocalAppDimensions.current.maxContentWidth).fillMaxWidth()

/** Scrollable middle section: stepper, search card, search result and the create-customer entry. */
@Composable
private fun CustomerBody(
    uiState: CustomerState.Init,
    onAction: (CustomerAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current

    Column(
        modifier = modifier
            .contentWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimens.paddingLarge, vertical = dimens.paddingMedium),
        verticalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
    ) {
        KyanStepIndicator(currentStepIndex = 0)

        // Extra breathing room between the stepper and the search card.
        Spacer(modifier = Modifier.height(dimens.paddingMedium))

        CustomerSearchCard(
            onSearch = { nationalId -> onAction(SearchCustomerByNationalId(nationalId)) },
            isSearching = uiState.isSearching,
        )

        AnimatedVisibility(visible = uiState.customerInfo != null) {
            uiState.customerInfo?.let { customer ->
                SearchResultSection(
                    customer = customer,
                    isSelected = uiState.isCustomerSelected,
                    onToggleSelect = { onAction(ToggleCustomerSelection) },
                )
            }
        }

        NotInSystemDivider()

        CreateCustomerButton(onClick = { onAction(CreateCustomerClicked) })

        Spacer(modifier = Modifier.height(dimens.paddingSmall))
    }
}

/** Section header + the found customer's card. */
@Composable
private fun SearchResultSection(
    customer: CustomerInfo,
    isSelected: Boolean,
    onToggleSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
    ) {
        Text(
            text = stringResource(string.feature_customer_api_search_result_header),
            style = typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        CustomerSearchResultCard(
            customer = customer,
            isSelected = isSelected,
            onToggleSelect = onToggleSelect,
        )
    }
}

/** "Customer not in the system?" hint between two dividers. */
@Composable
private fun NotInSystemDivider(modifier: Modifier = Modifier) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f))
        Text(
            text = stringResource(string.feature_customer_api_not_in_system_hint),
            style = typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        HorizontalDivider(modifier = Modifier.weight(1f))
    }
}

/**
 * Entry point to the create-customer flow, drawn as a tappable card:
 * orange gradient icon tile (same as the create-customer dialog header), title + subtitle at
 * the start, and a "forward" chevron at the end. The whole card is the touch target.
 */
@Composable
private fun CreateCustomerButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val typography = LocalAppTypography.current
    val colorScheme = MaterialTheme.colorScheme
    val tileContainer = KyanButtonDefaults.orangeGradient()

    KyanOutlinedCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = dimens.minTouchTargetSize)
                .padding(dimens.paddingMedium),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(dimens.iconTileSize)
                    .clip(CircleShape)
                    .background(tileContainer.toBrush()),
            ) {
                Icon(
                    imageVector = AppIcons.PersonAdd,
                    contentDescription = null,
                    tint = tileContainer.contentColor,
                    modifier = Modifier.size(dimens.iconSizeSmall),
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(string.feature_customer_api_create_customer_button),
                    style = typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface,
                    textAlign = TextAlign.Start,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = stringResource(string.feature_customer_api_create_customer_button_subtitle),
                    style = typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Start,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Icon(
                imageVector = AppIcons.KeyboardArrowRight,
                contentDescription = null,
                tint = colorScheme.onSurfaceVariant,
                modifier = Modifier.size(dimens.iconSizeSmall),
            )
        }
    }
}

/**
 * Bottom "continue" bar. The button is enabled only when [selectedCustomer] is non-null and
 * names the customer; otherwise it shows the disabled hint text.
 *
 * Text first, then a "forward" chevron: in RTL the text starts on the right and the chevron
 * sits at the end (left), pointing left; in LTR it sits on the right, pointing right.
 */
@Composable
private fun CustomerBottomBar(
    selectedCustomer: CustomerInfo?,
    onContinueClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current

    val buttonText = if (selectedCustomer != null) {
        stringResource(
            string.feature_customer_api_continue_with_customer,
            selectedCustomer.fullName,
        )
    } else {
        stringResource(string.feature_customer_api_continue_disabled)
    }

    Box(
        modifier = modifier
            .contentWidth()
            .padding(horizontal = dimens.paddingLarge, vertical = dimens.paddingMedium),
    ) {
        KyanButton(
            onClick = onContinueClick,
            enabled = selectedCustomer != null,
            modifier = Modifier
                .fillMaxWidth()
                .height(dimens.defaultButtonHeight),
            container = KyanButtonDefaults.navyGradient(),
            text = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
                ) {
                    Text(
                        text = buttonText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Icon(
                        imageVector = AppIcons.KeyboardArrowRight,
                        contentDescription = null,
                        modifier = Modifier.size(dimens.iconSizeMedium),
                    )
                }
            },
        )
    }
}

/** "Customer not found" and "create customer" dialogs, driven by the screen state. */
@Composable
private fun CustomerDialogs(
    uiState: CustomerState.Init,
    onAction: (CustomerAction) -> Unit,
) {
    uiState.notFoundNationalId?.let { notFoundId ->
        CustomerNotFoundDialog(
            nationalId = notFoundId,
            onCreateCustomerClick = { onAction(CreateCustomerClicked) },
            onDismissRequest = { onAction(DismissNotFoundDialog) },
        )
    }

    if (uiState.showCreateCustomerDialog) {
        CreateCustomerDialog(
            onDismissRequest = { onAction(DismissCreateCustomerDialog) },
            onConfirm = { customerInfo -> onAction(CreateCustomer(customerInfo)) },
            isSubmitting = uiState.isCreatingCustomer,
            initialNationalId = uiState.createCustomerInitialNationalId,
        )
    }
}

// =============================================================================
// PREVIEWS
// =============================================================================

/** مشتری پیدا شده و انتخاب شده: دکمه‌ی ادامه فعال و نام مشتری روی آن. */
@DevicePreviews
@Composable
private fun CustomerContentSelectedPreview() {
    KyanTheme {
        CustomerContent(
            uiState = CustomerState.Init(
                operatorUserName = "رضا نوری",
                customerInfo = PreviewCustomerInfo,
                isCustomerSelected = true,
            ),
            onAction = {},
        )
    }
}

/** مشتری پیدا شده ولی هنوز انتخاب نشده: دکمه‌ی ادامه غیرفعال. */
@DevicePreviews
@Composable
private fun CustomerContentFoundNotSelectedPreview() {
    KyanTheme {
        CustomerContent(
            uiState = CustomerState.Init(
                operatorUserName = "رضا نوری",
                customerInfo = PreviewCustomerInfo,
                isCustomerSelected = false,
            ),
            onAction = {},
        )
    }
}

/** در حال جستجو. */
@DevicePreviews
@Composable
private fun CustomerContentSearchingPreview() {
    KyanTheme {
        CustomerContent(
            uiState = CustomerState.Init(
                operatorUserName = "رضا نوری",
                isSearching = true,
            ),
            onAction = {},
        )
    }
}

/** حالت اولیه: بدون مشتری. */
@DevicePreviews
@Composable
private fun CustomerContentEmptyPreview() {
    KyanTheme {
        CustomerContent(
            uiState = CustomerState.Init(
                operatorUserName = "رضا نوری",
            ),
            onAction = {},
        )
    }
}

/** کارت «ایجاد مشتری» به‌تنهایی (RTL). */
@DevicePreviews
@Composable
private fun CreateCustomerButtonPreview() {
    KyanTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.background)
                    .padding(LocalAppDimensions.current.paddingMedium),
            ) {
                CreateCustomerButton(onClick = {})
            }
        }
    }
}
