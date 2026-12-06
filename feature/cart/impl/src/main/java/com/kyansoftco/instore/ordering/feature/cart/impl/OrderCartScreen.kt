package com.kyansoftco.instore.ordering.feature.cart.impl

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.coerceAtMost
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanTextButton
import com.kyansoftco.instore.ordering.core.designsystem.component.LocalKioskMessageHostState
import com.kyansoftco.instore.ordering.core.designsystem.theme.LocalAppDimensions
import com.kyansoftco.instore.ordering.core.model.CustomerInfo
import com.kyansoftco.instore.ordering.core.ui.KyanStepIndicator
import com.kyansoftco.instore.ordering.core.ui.KyanToolbar
import com.kyansoftco.instore.ordering.core.ui.RtlContent
import com.kyansoftco.instore.ordering.core.ui.StepIndicatorDefaults
import com.kyansoftco.instore.ordering.core.ui.base.BaseScreen
import com.kyansoftco.instore.ordering.feature.cart.api.R
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartAction.SubmitBarcode
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartEffect.OnBarcodeScannedFromHardware
import com.kyansoftco.instore.ordering.feature.cart.impl.OrderCartEffect.ShowError
import com.kyansoftco.instore.ordering.feature.cart.impl.component.BarcodeScanHubCard
import kotlinx.coroutines.launch

private const val ANIMATION_HEIGHT_FRACTION = 0.28f
private const val ANIMATION_MAX_TO_CONTENT_WIDTH = 0.4f
private const val ORDER_CART_STEP_INDEX = 1
private const val HUB_KEY = "scan_hub"
private const val HUB_CONTENT_TYPE = "hub"

// =============================================================================
// SCREEN
// =============================================================================

@Composable
fun OrderCartScreen(
    customerInfo: CustomerInfo,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OrderCartViewModel = hiltViewModel(),
) {
    val messageHostState = LocalKioskMessageHostState.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current

    var barcodeQuery by rememberSaveable { mutableStateOf("") }
    val currentBarcodeQuery by rememberUpdatedState(barcodeQuery)
    var showCameraPermissionDialog by rememberSaveable { mutableStateOf(false) }

    BaseScreen(
        viewModel = viewModel,
        handleEffect = { effect ->
            when (effect) {
                is ShowError -> {
                    scope.launch { messageHostState.showError(effect.message) }
                }

                is OnBarcodeScannedFromHardware -> {
//                    barcodeQuery = effect.barcode
                    viewModel.emitAction(SubmitBarcode(effect.barcode))
                }
            }
        },
        onStart = { emit -> emit(OrderCartAction.Init(customerInfo)) },
        onStop = { emit -> emit(OrderCartAction.StopHardwareScannerJob) },
    ) { state, emit, _ ->
        val uiState = state as? OrderCartState.ShowOrderCart ?: return@BaseScreen

        val onBarcodeQueryChange = remember { { query: String -> barcodeQuery = query } }
        val onSearchClick = remember(emit) {
            {
                if (currentBarcodeQuery.isNotBlank()) {
                    emit(SubmitBarcode(currentBarcodeQuery))
                }
            }
        }
        val onBindCameraPreview: (PreviewView, () -> Unit) -> Unit =
            remember(viewModel, lifecycleOwner) {
                { previewView, onScanned ->
                    viewModel.bindCameraPreview(
                        lifecycleOwner = lifecycleOwner,
                        previewView = previewView,
                        onScanned = onScanned,
                    )
                }
            }
        val onUnbindCameraPreview: () -> Unit = remember(viewModel) {
            { viewModel.unbindCameraPreview() }
        }
        val onCameraPermissionDenied: () -> Unit = remember {
            { showCameraPermissionDialog = true }
        }

        OrderCartContent(
            state = uiState,
            emit = emit,
            barcodeQuery = barcodeQuery,
            onBarcodeQueryChange = onBarcodeQueryChange,
            onSearchClick = onSearchClick,
            onBackClick = onBackClick,
            hasCamera = viewModel.hasCamera,
            onBindCameraPreview = onBindCameraPreview,
            onUnbindCameraPreview = onUnbindCameraPreview,
            onCameraPermissionDenied = onCameraPermissionDenied,
            modifier = modifier,
        )
    }

    if (showCameraPermissionDialog) {
        CameraPermissionDialog(
            onDismiss = { showCameraPermissionDialog = false },
            onOpenSettings = {
                showCameraPermissionDialog = false
                context.openAppSettings()
            },
        )
    }
}

@Composable
fun OrderCartContent(
    state: OrderCartState.ShowOrderCart,
    emit: (OrderCartAction) -> Unit,
    barcodeQuery: String,
    onBarcodeQueryChange: (String) -> Unit,
    onSearchClick: () -> Unit,
    onBackClick: () -> Unit,
    hasCamera: Boolean,
    onBindCameraPreview: (PreviewView, () -> Unit) -> Unit,
    onUnbindCameraPreview: () -> Unit,
    onCameraPermissionDenied: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAppDimensions.current
    val colorScheme = MaterialTheme.colorScheme

    RtlContent {
        Scaffold(
            topBar = {

                KyanToolbar(
                    title = stringResource(R.string.feature_cart_api_toolbar_title),
                    customerName = state.customerInfo?.fullName,
                    onBackClick = onBackClick,
                )
            },
            containerColor = colorScheme.background,
            modifier = modifier.fillMaxSize(),
        ) { paddingValues ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.TopCenter,
            ) {
                val animationHeight = (maxHeight * ANIMATION_HEIGHT_FRACTION)
                    .coerceAtMost(dimens.maxContentWidth * ANIMATION_MAX_TO_CONTENT_WIDTH)

                Column(
                    modifier = Modifier
                        .widthIn(max = dimens.maxContentWidth)
                        .fillMaxSize(),
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(
                            horizontal = dimens.paddingMedium,
                            vertical = dimens.paddingMedium,
                        ),
                        verticalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
                    ) {
                        item(key = "step_indicator", contentType = "step_indicator") {
                            KyanStepIndicator(
                                steps = StepIndicatorDefaults.steps,
                                currentStepIndex = ORDER_CART_STEP_INDEX,
                            )
                        }

                        item(key = HUB_KEY, contentType = HUB_CONTENT_TYPE) {
                            BarcodeScanHubCard(
                                barcodeQuery = barcodeQuery,
                                onBarcodeQueryChange = onBarcodeQueryChange,
                                onSearchClick = onSearchClick,
                                isLoading = state.isLoading,
                                animationHeight = animationHeight,
                                hasCamera = hasCamera,
                                onBindCameraPreview = onBindCameraPreview,
                                onUnbindCameraPreview = onUnbindCameraPreview,
                                onCameraPermissionDenied = onCameraPermissionDenied,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CameraPermissionDialog(
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    RtlContent {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(stringResource(R.string.feature_cart_api_camera_permission_title)) },
            text = { Text(stringResource(R.string.feature_cart_api_camera_permission_message)) },
            confirmButton = {
                KyanTextButton(onClick = onOpenSettings) {
                    Text(stringResource(R.string.feature_cart_api_open_settings))
                }
            },
            dismissButton = {
                KyanTextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.feature_cart_api_cancel))
                }
            },
        )
    }
}

private fun Context.openAppSettings() {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", packageName, null)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    startActivity(intent)
}