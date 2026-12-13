package com.kyansoftco.instore.ordering.feature.cart.impl.component

import androidx.camera.view.PreviewView
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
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
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButtonDefaults
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanCircularProgressIndicator
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanOutlinedTextField
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.ui.permissions.AppPermissions
import com.kyansoftco.instore.ordering.core.ui.permissions.rememberPermissionState
import com.kyansoftco.instore.ordering.feature.cart.api.R

/**
 * The camera strip is this many times the height of the controls row. 1f = exactly as tall as
 * the text field; raise it (e.g. 1.5f) if the strip feels too thin for aiming at a barcode.
 */
private const val CAMERA_STRIP_HEIGHT_MULTIPLIER = 2f

// The scan frame is wide and short because barcodes are wide and the strip is slim.
private const val CAMERA_OVERLAY_WIDTH_FRACTION = 0.8f
private const val CAMERA_OVERLAY_HEIGHT_FRACTION = 0.6f
private val CAMERA_BORDER_WIDTH = 2.dp

/**
 * Height shared by the barcode field and the camera button, so the row lines up
 * (same rule as the customer search card).
 */
@Composable
private fun controlHeight(): Dp =
    maxOf(TextFieldDefaults.MinHeight, KyanTheme.dimens.defaultButtonHeight)

/**
 * Barcode entry row: `[field][camera button]` (in RTL the field is on the right). While the
 * camera is active, a slim camera strip opens under the row; the row itself never moves.
 *
 * The search action lives inside the field (trailing icon, spinner while loading); the keyboard's
 * Search action and hardware scanners behave exactly as before.
 */
@Composable
internal fun BarcodeScanHubCard(
    barcodeQuery: String,
    onBarcodeQueryChange: (String) -> Unit,
    onSearchClick: () -> Unit,
    isLoading: Boolean,
    hasCamera: Boolean,
    onBindCameraPreview: (PreviewView, () -> Unit) -> Unit,
    onUnbindCameraPreview: () -> Unit,
    modifier: Modifier = Modifier,
    onCameraPermissionDenied: () -> Unit = {},
) {

    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val dimens = KyanTheme.dimens

    var isCameraActive by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    fun startCamera() {
        if (barcodeQuery.isNotEmpty()) onBarcodeQueryChange("")
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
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

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
        ) {
            BarcodeField(
                value = barcodeQuery,
                onValueChange = onBarcodeQueryChange,
                onSearch = submitSearch,
                canSearch = barcodeQuery.isNotBlank() && !isLoading,
                isLoading = isLoading,
                focusRequester = focusRequester,
                modifier = Modifier.weight(1f),
            )

            if (hasCamera) {
                CameraScanButton(onClick = toggleCamera, isCameraActive = isCameraActive)
            }
        }

        if (isCameraActive) {
            CameraStrip(
                onBindCameraPreview = onBindCameraPreview,
                onUnbindCameraPreview = onUnbindCameraPreview,
                onBarcodeScanned = { isCameraActive = false },
            )
        }
    }
}

@Composable
private fun CameraStrip(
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

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(controlHeight() * CAMERA_STRIP_HEIGHT_MULTIPLIER)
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
}

@Composable
private fun StageHint(text: String, color: Color) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
        color = color,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun BarcodeField(
    value: String,
    onValueChange: (String) -> Unit,
    onSearch: () -> Unit,
    canSearch: Boolean,
    isLoading: Boolean,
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
            trailingIcon = {
                SearchAction(
                    onClick = onSearch,
                    enabled = canSearch,
                    isLoading = isLoading,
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
                .height(controlHeight())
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

/** Search icon inside the field; replaced by a small spinner while a search is in flight. */
@Composable
private fun SearchAction(
    onClick: () -> Unit,
    enabled: Boolean,
    isLoading: Boolean,
) {
    val dimens = KyanTheme.dimens

    if (isLoading) {
        Box(
            modifier = Modifier.size(dimens.minTouchTargetSize),
            contentAlignment = Alignment.Center,
        ) {
            KyanCircularProgressIndicator(
                size = KyanButtonDefaults.LoadingIndicatorSize,
                strokeWidth = KyanButtonDefaults.LoadingIndicatorStrokeWidth,
                color = MaterialTheme.colorScheme.primary,
                enablePulse = false,
            )
        }
    } else {
        IconButton(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.size(dimens.minTouchTargetSize),
        ) {
            Icon(
                imageVector = AppIcons.Search,
                contentDescription = stringResource(R.string.feature_cart_api_search_button),
                modifier = Modifier.size(dimens.iconSizeSmall),
            )
        }
    }
}

/**
 * Square, exactly as tall as the text field. Navy gradient when idle (like the design); error
 * container with a close icon while the camera is active.
 */
@Composable
private fun CameraScanButton(
    onClick: () -> Unit,
    isCameraActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val colorScheme = MaterialTheme.colorScheme
    val idleContainer = KyanButtonDefaults.navyGradient()

    val brush: Brush = if (isCameraActive) {
        SolidColor(colorScheme.errorContainer)
    } else {
        idleContainer.toBrush()
    }
    val contentColor =
        if (isCameraActive) colorScheme.onErrorContainer else idleContainer.contentColor

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(controlHeight())
            .clip(RoundedCornerShape(dimens.radiusMedium))
            .background(brush)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Icon(
            imageVector = if (isCameraActive) AppIcons.Close else AppIcons.PhotoCamera,
            contentDescription = stringResource(
                if (isCameraActive) {
                    R.string.feature_cart_api_stop_camera_scan
                } else {
                    R.string.feature_cart_api_start_camera_scan
                },
            ),
            tint = contentColor,
            modifier = Modifier.size(dimens.iconSizeMedium),
        )
    }
}
