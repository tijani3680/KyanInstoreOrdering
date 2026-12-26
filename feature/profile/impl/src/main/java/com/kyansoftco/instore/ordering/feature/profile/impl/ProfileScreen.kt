package com.kyansoftco.instore.ordering.feature.profile.impl

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.util.lerp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButton
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButtonDefaults
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanCircularProgressIndicator
import com.kyansoftco.instore.ordering.core.designsystem.component.LocalKioskMessageHostState
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.ui.KyanErrorState
import com.kyansoftco.instore.ordering.core.ui.KyanFullScreenLoading
import com.kyansoftco.instore.ordering.core.ui.KyanOperatorSessionDialogState
import com.kyansoftco.instore.ordering.core.ui.KyanOperatorSessionDialogState.SessionAlreadyClosed
import com.kyansoftco.instore.ordering.core.ui.KyanOperatorSessionDialogState.SessionFinished
import com.kyansoftco.instore.ordering.core.ui.KyanOperatorSessionFinishedDialog
import com.kyansoftco.instore.ordering.core.ui.RtlContent
import com.kyansoftco.instore.ordering.core.ui.SetKyanFooter
import com.kyansoftco.instore.ordering.core.ui.base.BaseScreen
import com.kyansoftco.instore.ordering.core.ui.util.DevicePreviews
import com.kyansoftco.instore.ordering.core.ui.util.PreviewData
import com.kyansoftco.instore.ordering.feature.profile.api.R
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileEffect.NavigateToCustomer
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileEffect.NavigateToLogin
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileEffect.NavigateToOrderDetail
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileEffect.NavigateToOrderEdit
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileEffect.ShowError
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileEffect.ShowSessionAlreadyEndedDialog
import com.kyansoftco.instore.ordering.feature.profile.impl.ProfileEffect.ShowSessionFinishedDialog
import com.kyansoftco.instore.ordering.feature.profile.impl.component.EmptyOrdersCard
import com.kyansoftco.instore.ordering.feature.profile.impl.component.OrderSummaryCard
import com.kyansoftco.instore.ordering.feature.profile.impl.component.OrdersSectionHeader
import com.kyansoftco.instore.ordering.feature.profile.impl.component.ProfileHeader
import com.kyansoftco.instore.ordering.feature.profile.orderdetail.impl.OrderDetailScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

private const val BUTTON_ANIMATION_DURATION_MS = 300
private const val BUTTON_SHOW_DELAY_MS = 250L
private const val BUTTON_HIDDEN_SCALE = 0.92f
private const val EMPTY_CARD_MAX_HEIGHT_FACTOR = 6f

private const val TAG_START_BUTTON = "profile_start_order_button"
private const val TAG_ORDERS_LIST = "profile_orders_list"
private const val TAG_EMPTY_STATE = "profile_empty_orders_card"
private const val TAG_LOADING = "profile_loading"
private const val TAG_ERROR_STATE = "profile_error_state"

@Composable
fun ProfileScreen(
    navigateToCustomerScreen: () -> Unit,
    onOrderEditClick: (CustomerInfo, String) -> Unit,
    onLogoutSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val messageHostState = LocalKioskMessageHostState.current
    val scope = rememberCoroutineScope()

    var sessionDialogState by remember { mutableStateOf<KyanOperatorSessionDialogState?>(null) }
    var isReLoginLoading by remember { mutableStateOf(false) }
    var selectedOrderId by rememberSaveable { mutableStateOf<String?>(null) }

    BaseScreen(
        viewModel = viewModel,
        handleEffect = { effect ->
            when (effect) {
                is NavigateToCustomer -> navigateToCustomerScreen()

                is NavigateToOrderDetail -> {
                    selectedOrderId = effect.orderId
                }

                is NavigateToOrderEdit -> onOrderEditClick(effect.customerInfo, effect.orderId)

                is NavigateToLogin -> {
                    sessionDialogState = null
                    selectedOrderId = null
                    onLogoutSuccess()
                }

                is ShowError -> {
                    scope.launch { messageHostState.showError(effect.message) }
                }

                ShowSessionFinishedDialog -> {
                    sessionDialogState = SessionFinished(
                        onLoginClick = {
                            messageHostState.dismiss()
                            isReLoginLoading = true
                        },
                        isLoading = isReLoginLoading,
                    )
                }

                ShowSessionAlreadyEndedDialog -> {
                    sessionDialogState = SessionAlreadyClosed(
                        onExitClick = {
                            messageHostState.dismiss()
                        },
                    )
                }
            }
        },
        onStart = { emit -> emit(ProfileAction.LoadProfile) },
    ) { state, emit, _ ->
        val uiState = state as? ProfileState.ShowProfile ?: return@BaseScreen

        val handleReLoginRequested = remember(emit) {
            {
                messageHostState.dismiss()
                emit(ProfileAction.ReLoginRequested)
                isReLoginLoading = true
            }
        }

        val handleClearToken = remember(emit) {
            {
                messageHostState.dismiss()
                emit(ProfileAction.ClearToken)
            }
        }

        ProfileContent(
            uiState = uiState,
            onStartOrderClick = {
                messageHostState.dismiss()
                emit(ProfileAction.StartNewOrder)
            },
            onOrderClick = { orderId ->
                messageHostState.dismiss()
                selectedOrderId = orderId
                emit(ProfileAction.ShowOrder(orderId))
            },
            onOrderEditClick = { customerInfo, orderId ->
                messageHostState.dismiss()
                emit(ProfileAction.EditOrder(customerInfo, orderId))
            },
            onLogoutClick = {
                messageHostState.dismiss()
                emit(ProfileAction.Logout)
            },
            onRetryClick = {
                messageHostState.dismiss()
                emit(ProfileAction.RetryLoadOrderHistory)
            },
            onRefresh = {
                messageHostState.dismiss()
                emit(ProfileAction.RefreshOrderHistory)
            },
            modifier = modifier,
        )

        selectedOrderId?.let { orderId ->
            OrderDetailScreen(
                orderId = orderId,
                onDismiss = { selectedOrderId = null },
            )
        }

        sessionDialogState?.let { dialogState ->
            val resolvedState = when (dialogState) {
                is SessionFinished ->
                    dialogState.copy(
                        onLoginClick = handleReLoginRequested,
                        isLoading = isReLoginLoading,
                    )

                is SessionAlreadyClosed ->
                    dialogState.copy(onExitClick = handleClearToken)
            }

            KyanOperatorSessionFinishedDialog(state = resolvedState)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ProfileContent(
    uiState: ProfileState.ShowProfile,
    onStartOrderClick: () -> Unit,
    onOrderClick: (String) -> Unit,
    onOrderEditClick: (CustomerInfo, String) -> Unit,
    onLogoutClick: () -> Unit,
    onRetryClick: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val colorScheme = MaterialTheme.colorScheme
    val density = LocalDensity.current

    SetKyanFooter(includeUser = true, includeStore = true)

    val hasOrders = uiState.orders.isNotEmpty()
    val showFullScreenLoading = uiState.isLoading && !hasOrders
    val showOverlayLoading = uiState.isLoading && hasOrders

    if (showFullScreenLoading) {
        KyanFullScreenLoading(modifier = modifier.testTag(TAG_LOADING))
        return
    }

    val listState = rememberLazyListState()
    val pullToRefreshState = rememberPullToRefreshState()
    val isButtonVisible = rememberIsButtonVisible(listState)
    var expandedOrderId by rememberSaveable { mutableStateOf<String?>(null) }

    val buttonProgress = animateFloatAsState(
        targetValue = if (isButtonVisible.value) 1f else 0f,
        animationSpec = tween(
            durationMillis = BUTTON_ANIMATION_DURATION_MS,
            easing = FastOutSlowInEasing,
        ),
        label = "startOrderButtonProgress",
    )

    val isButtonComposed by remember { derivedStateOf { buttonProgress.value > 0f } }
    var buttonHeightPx by remember { mutableIntStateOf(0) }
    val buttonReservedHeight = with(density) { buttonHeightPx.toDp() }

    RtlContent {
        Box(modifier = modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colorScheme.background),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ProfileHeader(
                    userName = uiState.operatorUserName,
                    isLoggingOut = uiState.isLoggingOut,
                    onLogoutClick = onLogoutClick,
                )

                PullToRefreshBox(
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = onRefresh,
                    state = pullToRefreshState,
                    modifier = Modifier
                        .widthIn(max = dimens.maxContentWidth)
                        .fillMaxWidth()
                        .weight(1f),
                    indicator = {
                        PullToRefreshDefaults.Indicator(
                            state = pullToRefreshState,
                            isRefreshing = uiState.isRefreshing,
                            modifier = Modifier.align(Alignment.TopCenter),
                            containerColor = colorScheme.surface,
                            color = colorScheme.secondary,
                        )
                    },
                ) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = dimens.paddingLarge),
                    ) {
                        val availableHeight = maxHeight

                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag(TAG_ORDERS_LIST),
                            contentPadding = PaddingValues(
                                top = dimens.paddingMedium,
                                bottom = dimens.paddingMedium + buttonReservedHeight,
                            ),
                            verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
                        ) {
                            item(key = "orders_section_header") {
                                OrdersSectionHeader(
                                    orderCount = uiState.orders.size,
                                    modifier = Modifier.padding(bottom = dimens.paddingExtraSmall),
                                )
                            }

                            when {
                                uiState.isError -> {
                                    item(key = "orders_error_state") {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(availableHeight * 0.55f),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            KyanErrorState(
                                                onRetryClick = onRetryClick,
                                                isDisabled = uiState.isLoggingOut,
                                                scrollable = false,
                                                modifier = Modifier.testTag(TAG_ERROR_STATE),
                                            )
                                        }
                                    }
                                }

                                uiState.orders.isEmpty() -> {
                                    item(key = "orders_empty_state") {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = availableHeight * 0.55f),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            EmptyOrdersCard(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(max = dimens.topBarHeight * EMPTY_CARD_MAX_HEIGHT_FACTOR)
                                                    .testTag(TAG_EMPTY_STATE),
                                            )
                                        }
                                    }
                                }

                                else -> {
                                    items(
                                        items = uiState.orders,
                                        key = { it.orderId },
                                    ) { order ->
                                        OrderSummaryCard(
                                            order = order,
                                            expanded = expandedOrderId == order.orderId,
                                            onExpandToggle = {
                                                expandedOrderId =
                                                    if (expandedOrderId == order.orderId) null else order.orderId
                                            },
                                            onClick = { onOrderClick(order.orderId) },
                                            onEditClick = { customerInfo ->
                                                onOrderEditClick(customerInfo, order.orderId)
                                            },
                                        )
                                    }
                                }
                            }
                        }

                        if (isButtonComposed) {
                            StartOrderFloatingButton(
                                progress = { buttonProgress.value },
                                enabled = !uiState.isLoggingOut &&
                                    isButtonVisible.value &&
                                    !uiState.isCheckingDeviceValidation &&
                                    !uiState.isLoading,
                                isLoading = uiState.isCheckingDeviceValidation,
                                onClick = onStartOrderClick,
                                onHeightChanged = { buttonHeightPx = it },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = dimens.paddingMedium),
                            )
                        }
                    }
                }
            }

            if (showOverlayLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag(TAG_LOADING)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    KyanCircularProgressIndicator()
                }
            }
        }
    }
}

@Composable
private fun StartOrderFloatingButton(
    progress: () -> Float,
    enabled: Boolean,
    isLoading: Boolean,
    onClick: () -> Unit,
    onHeightChanged: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onSizeChanged { size ->
                if (size.height > 0) onHeightChanged(size.height)
            }
            .graphicsLayer {
                val currentProgress = progress()
                alpha = currentProgress
                val scale = lerp(BUTTON_HIDDEN_SCALE, 1f, currentProgress)
                scaleX = scale
                scaleY = scale
            },
    ) {
        KyanButton(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(dimens.defaultButtonHeight)
                .testTag(TAG_START_BUTTON),
            enabled = enabled,
            loading = isLoading,
            container = KyanButtonDefaults.orangeGradient(),
            text = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
                ) {
                    Text(
                        text = stringResource(R.string.feature_profile_api_start_button),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondary,
                        ),
                    )
                    Icon(
                        imageVector = AppIcons.KeyboardArrowRight,
                        contentDescription = null,
                        modifier = Modifier.size(dimens.iconSizeMedium),
                        tint = MaterialTheme.colorScheme.onSecondary,
                    )
                }
            },
        )
    }
}

@Composable
private fun rememberIsButtonVisible(listState: LazyListState): State<Boolean> {
    val isVisible = remember { mutableStateOf(true) }

    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }
            .drop(1)
            .collectLatest {
                isVisible.value = false
                snapshotFlow { listState.isScrollInProgress }.first { !it }
                delay(BUTTON_SHOW_DELAY_MS.milliseconds)
                isVisible.value = true
            }
    }

    return isVisible
}

@DevicePreviews
@Composable
private fun ProfileContentWithOrdersPreview() {
    KyanTheme {
        ProfileContent(
            uiState = ProfileState.ShowProfile(
                isLoading = false,
                isError = false,
                isLoggingOut = false,
                operatorUserName = "سارا محمدی",
                orders = PreviewData.ProfilePreviewOrders,
            ),
            onStartOrderClick = {},
            onOrderClick = {},
            onOrderEditClick = { _, _ -> },
            onLogoutClick = {},
            onRetryClick = {},
            onRefresh = {},
        )
    }
}

@DevicePreviews
@Composable
private fun ProfileContentEmptyOrdersPreview() {
    KyanTheme {
        ProfileContent(
            uiState = ProfileState.ShowProfile(
                isLoading = false,
                isError = false,
                isLoggingOut = false,
                operatorUserName = "سارا محمدی",
                orders = emptyList(),
            ),
            onStartOrderClick = {},
            onOrderClick = {},
            onOrderEditClick = { _, _ -> },
            onLogoutClick = {},
            onRetryClick = {},
            onRefresh = {},
        )
    }
}

@DevicePreviews
@Composable
private fun ProfileContentErrorPreview() {
    KyanTheme {
        ProfileContent(
            uiState = ProfileState.ShowProfile(
                isLoading = false,
                isError = true,
                isLoggingOut = false,
                operatorUserName = "سارا محمدی",
                orders = emptyList(),
            ),
            onStartOrderClick = {},
            onOrderClick = {},
            onOrderEditClick = { _, _ -> },
            onLogoutClick = {},
            onRetryClick = {},
            onRefresh = {},
        )
    }
}
