package com.kyansoftco.instore.ordering.feature.cart.impl.component

import androidx.annotation.RawRes
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButton
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanElevatedCard
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanOutlinedTextField
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.ui.permissions.AppPermissions
import com.kyansoftco.instore.ordering.core.ui.permissions.rememberPermissionState
import com.kyansoftco.instore.ordering.feature.cart.api.R

private const val HUB_BORDER_ALPHA = 0.3f
private const val STAGE_GRADIENT_ALPHA = 0.5f
private const val DIVIDER_ALPHA = 0.4f
private const val ANIMATION_WIDTH_FRACTION = 0.85f
private const val CAMERA_OVERLAY_WIDTH_FRACTION = 0.65f
private const val CAMERA_OVERLAY_HEIGHT_FRACTION = 0.45f
private val CAMERA_BORDER_WIDTH = 2.dp

@Composable
internal fun BarcodeScanHubCard(
    barcodeQuery: String,
    onBarcodeQueryChange: (String) -> Unit,
    onSearchClick: () -> Unit,
    isLoading: Boolean,
    animationHeight: Dp,
    hasCamera: Boolean,
    onBindCameraPreview: (PreviewView, () -> Unit) -> Unit,
    onUnbindCameraPreview: () -> Unit,
    modifier: Modifier = Modifier,
    onCameraPermissionDenied: () -> Unit = {},
) {
    val dimens = KyanTheme.dimens
    val colorScheme = MaterialTheme.colorScheme

    var isCameraActive by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    fun startCamera() {
        if (barcodeQuery.isNotEmpty()) onBarcodeQueryChange("")
        isCameraActive = true
    }

    val cameraPermission = rememberPermissionState(AppPermissions.forCamera) { isGranted, _ ->
        if (isGranted) startCamera() else onCameraPermissionDenied()
    }

    val submitSearch = {
        if (barcodeQuery.isNotBlank() && !isLoading) {
            onSearchClick()
        }
    }

    val toggleCamera = {
        when {
            isCameraActive -> isCameraActive = false
            cameraPermission.manager.areRequiredPermissionsGranted() -> startCamera()
            else -> cameraPermission.launch()
        }
    }

    val stageBrush = remember(colorScheme.primaryContainer) {
        Brush.verticalGradient(
            listOf(
                colorScheme.primaryContainer.copy(alpha = STAGE_GRADIENT_ALPHA),
                Color.Transparent,
            ),
        )
    }
    val hubBorder = remember(colorScheme.outline, dimens.borderWidth) {
        BorderStroke(dimens.borderWidth, colorScheme.outline.copy(alpha = HUB_BORDER_ALPHA))
    }

    KyanElevatedCard(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = colorScheme.surface,
            contentColor = colorScheme.onSurface,
        ),
        border = hubBorder,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(stageBrush)
                    .padding(dimens.paddingMedium),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
            ) {
                if (isCameraActive) {
                    CameraStage(
                        height = animationHeight,
                        onBindCameraPreview = onBindCameraPreview,
                        onUnbindCameraPreview = onUnbindCameraPreview,
                        onBarcodeScanned = { isCameraActive = false },
                    )
                } else {
                    IdleStage(
                        height = animationHeight,
                    )
                }
            }

            OrnamentDivider(modifier = Modifier.padding(horizontal = dimens.paddingMedium))

            SearchControls(
                barcodeQuery = barcodeQuery,
                onBarcodeQueryChange = onBarcodeQueryChange,
                onSubmit = submitSearch,
                onCameraScanClick = toggleCamera,
                canSearch = barcodeQuery.isNotBlank() && !isLoading,
                isLoading = isLoading,
                focusRequester = focusRequester,
                hasCamera = hasCamera,
                isCameraActive = isCameraActive,
                modifier = Modifier.padding(dimens.paddingMedium),
            )
        }
    }
}

@Composable
private fun CameraStage(
    height: Dp,
    onBindCameraPreview: (PreviewView, () -> Unit) -> Unit,
    onUnbindCameraPreview: () -> Unit,
    onBarcodeScanned: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current

    val previewView = remember(context) {
        PreviewView(context).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }
    }
    val currentBind by rememberUpdatedState(onBindCameraPreview)
    val currentUnbind by rememberUpdatedState(onUnbindCameraPreview)
    val currentOnScanned by rememberUpdatedState(onBarcodeScanned)

    LifecycleResumeEffect(previewView) {
        currentBind(previewView) { currentOnScanned() }
        onPauseOrDispose { currentUnbind() }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(dimens.radiusMedium))
            .background(colorScheme.scrim),
        contentAlignment = Alignment.Center,
    ) {
        AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())

        Box(
            modifier = Modifier
                .fillMaxWidth(CAMERA_OVERLAY_WIDTH_FRACTION)
                .fillMaxHeight(CAMERA_OVERLAY_HEIGHT_FRACTION)
                .border(
                    width = CAMERA_BORDER_WIDTH,
                    color = colorScheme.primary,
                    shape = RoundedCornerShape(dimens.radiusSmall),
                ),
        )
    }

    StageHint(
        text = stringResource(R.string.feature_cart_api_camera_scan_instruction_hint),
        color = colorScheme.primary,
    )
}

@Composable
private fun IdleStage(height: Dp) {
    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.feature_cart_api_lottie_barcode_scanner),
    )

    LottieAnimation(
        composition = composition,
        iterations = LottieConstants.IterateForever,
        modifier = Modifier
            .fillMaxWidth(ANIMATION_WIDTH_FRACTION)
            .height(height),
    )

    StageHint(
        text = stringResource(R.string.feature_cart_api_scan_instruction_hint),
        color = MaterialTheme.colorScheme.onSurface,
    )
}

@Composable
private fun StageHint(text: String, color: Color) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
        color = color,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun OrnamentDivider(modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.outline.copy(alpha = DIVIDER_ALPHA)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(KyanTheme.dimens.paddingSmall),
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = lineColor)
        SeparatorDot()
        HorizontalDivider(modifier = Modifier.weight(1f), color = lineColor)
    }
}

@Composable
private fun SeparatorDot(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(KyanTheme.dimens.paddingSmall / 2)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.outline),
    )
}

@Composable
private fun SearchControls(
    barcodeQuery: String,
    onBarcodeQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onCameraScanClick: () -> Unit,
    canSearch: Boolean,
    isLoading: Boolean,
    focusRequester: FocusRequester,
    hasCamera: Boolean,
    isCameraActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val spacing = KyanTheme.dimens.paddingSmall

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing),
        ) {
            if (hasCamera) {
                CameraScanButton(onClick = onCameraScanClick, isCameraActive = isCameraActive)
            }
            BarcodeField(
                value = barcodeQuery,
                onValueChange = onBarcodeQueryChange,
                onSearch = onSubmit,
                focusRequester = focusRequester,
                modifier = Modifier.weight(1f),
            )
        }

        SearchButton(
            onClick = onSubmit,
            enabled = canSearch,
            isLoading = isLoading,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun BarcodeField(
    value: String,
    onValueChange: (String) -> Unit,
    onSearch: () -> Unit,
    focusRequester: FocusRequester,
    modifier: Modifier = Modifier,
) {
    var isTouchFocusAllowed by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        KyanOutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = stringResource(R.string.feature_cart_api_barcode_input_placeholder),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface,
            ),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Search,
            ),
            keyboardActions = KeyboardActions(onSearch = { onSearch() }),
            modifier = modifier
                .focusRequester(focusRequester)
                .focusProperties { canFocus = isTouchFocusAllowed }
                .onFocusChanged { if (!it.isFocused) isTouchFocusAllowed = false }
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        isTouchFocusAllowed = true
                    }
                },
        )
    }
}

@Composable
private fun CameraScanButton(
    onClick: () -> Unit,
    isCameraActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(dimens.radiusMedium),
        color = if (isCameraActive) colorScheme.errorContainer else colorScheme.primaryContainer,
        contentColor = if (isCameraActive) colorScheme.onErrorContainer else colorScheme.onPrimaryContainer,
        modifier = modifier.size(dimens.defaultButtonHeight),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = if (isCameraActive) AppIcons.Close else AppIcons.PhotoCamera,
                contentDescription = stringResource(
                    if (isCameraActive) {
                        R.string.feature_cart_api_stop_camera_scan
                    } else {
                        R.string.feature_cart_api_start_camera_scan
                    },
                ),
                modifier = Modifier.size(dimens.iconSizeMedium),
            )
        }
    }
}

@Composable
private fun SearchButton(
    onClick: () -> Unit,
    enabled: Boolean,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    KyanButton(
        onClick = onClick,
        enabled = enabled,
        loading = isLoading,
        modifier = modifier.height(KyanTheme.dimens.defaultButtonHeight),
        text = {
            Text(
                text = stringResource(R.string.feature_cart_api_search_button),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
    )
}