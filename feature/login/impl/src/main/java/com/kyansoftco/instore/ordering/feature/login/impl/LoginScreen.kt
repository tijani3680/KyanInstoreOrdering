package com.kyansoftco.instore.ordering.feature.login.impl

import androidx.activity.compose.ReportDrawn
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButton
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButtonDefaults
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanElevatedCard
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanFilledTextField
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanLogo
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanMarqueeText
import com.kyansoftco.instore.ordering.core.designsystem.component.LocalKioskMessageHostState
import com.kyansoftco.instore.ordering.core.designsystem.component.kyanPrimaryGradientBrush
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.ui.LtrContent
import com.kyansoftco.instore.ordering.core.ui.RtlContent
import com.kyansoftco.instore.ordering.core.ui.SetKyanFooter
import com.kyansoftco.instore.ordering.core.ui.base.BaseScreen
import com.kyansoftco.instore.ordering.core.ui.util.DevicePreviews
import com.kyansoftco.instore.ordering.feature.login.api.R
import kotlinx.coroutines.launch

// =============================================================================
// CONSTANTS & HELPERS
// =============================================================================

private const val MIN_PORT = 1
private const val MAX_PORT = 65535

private const val PROTOCOL_HTTP = "http://"
private const val PROTOCOL_HTTPS = "https://"

private const val HEADER_SUBTITLE_ALPHA = 0.85f
private const val HEADER_DIVIDER_ALPHA = 0.15f
private const val DIVIDER_ALPHA = 0.3f
private const val ARROW_EXPANDED_ANGLE = 180f
private const val ARROW_COLLAPSED_ANGLE = 0f

// Decorative glass orbs drawn behind the brand header
private const val DECORATION_ALPHA = 0.06f
private const val DECORATION_LARGE_RADIUS_FRACTION = 0.45f
private const val DECORATION_SMALL_RADIUS_FRACTION = 0.3f
private const val DECORATION_LARGE_X = 0.9f
private const val DECORATION_LARGE_Y = 0.05f
private const val DECORATION_SMALL_X = 0.05f
private const val DECORATION_SMALL_Y = 0.78f // بالاتر، تا زیر کارت پنهان نشود

// Multipliers applied to DECORATION_ALPHA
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

private val DECORATION_STROKE_WIDTH = 1.dp
private val DECORATION_DOT_RADIUS = 3.dp

private const val TAG_HOST = "server_host_field"
private const val TAG_PORT = "server_port_field"
private const val TAG_PORT_ERROR = "server_port_error"
private const val TAG_USERNAME = "login_username_field"
private const val TAG_PASSWORD = "login_password_field"
private const val TAG_DEVICE_ID = "login_device_id_field"
private const val TAG_LOGIN_BUTTON = "login_button"

private fun isValidPort(port: String): Boolean {
    val portInt = port.toIntOrNull() ?: return false
    return portInt in MIN_PORT..MAX_PORT
}

private fun buildFullHost(host: String, isHttps: Boolean): String {
    val protocol = if (isHttps) PROTOCOL_HTTPS else PROTOCOL_HTTP
    val cleanHost = host.removePrefix(PROTOCOL_HTTP).removePrefix(PROTOCOL_HTTPS)
    return "$protocol$cleanHost"
}

/**
 * Lays the element out as if it were [amount] shorter and draws it [amount] higher,
 * so it overlaps the previous sibling (used for the card overlapping the header).
 */
private fun Modifier.pullUp(amount: Dp): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val pull = amount.roundToPx().coerceIn(0, placeable.height)
    layout(placeable.width, placeable.height - pull) {
        placeable.place(0, -pull)
    }
}

/** Soft glass orbs over the brand gradient; clipped to the element's bounds. */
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

        // نقطه‌های تأکیدی روی حلقه‌ی بیرونی
        val largeDot = largeOrb.center + Offset(-COS_60, SIN_60) * largeOrb.ringRadius
        val smallDot = smallOrb.center + Offset(SIN_60, -COS_60) * smallOrb.ringRadius

        onDrawBehind {
            drawOrb(largeOrb, stroke)
            drawOrb(smallOrb, stroke)
            drawCircle(color = dotColor, radius = dotRadius, center = largeDot)
            drawCircle(color = dotColor, radius = dotRadius, center = smallDot)
        }
    }

/** Geometry and brushes of one orb, created once per size change. */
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

// =============================================================================
// SCREEN
// =============================================================================

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val messageHostState = LocalKioskMessageHostState.current
    val scope = rememberCoroutineScope()

    BaseScreen(
        viewModel = viewModel,
        handleEffect = { effect ->
            when (effect) {
                is LoginEffect.NavigateAfterSuccess -> onLoginSuccess()

                is LoginEffect.ShowError -> {
                    scope.launch { messageHostState.showError(effect.message) }
                }
            }
        },
        onStart = { emit -> emit(LoginAction.LoadData) },
    ) { state, emit, _ ->
        val initState = state as? LoginState.Init ?: return@BaseScreen

        var hostValue by rememberSaveable(initState.hostValue) { mutableStateOf(initState.hostValue) }
        var portValue by rememberSaveable(initState.portValue) { mutableStateOf(initState.portValue) }
        var isHttps by rememberSaveable(initState.isHttps) { mutableStateOf(initState.isHttps) }

        var usernameValue by rememberSaveable(initState.usernameValue) { mutableStateOf(initState.usernameValue) }
        var passwordValue by rememberSaveable { mutableStateOf("") }
        var deviceIdValue by rememberSaveable(initState.deviceIdValue) { mutableStateOf(initState.deviceIdValue) }

        val handleLoginClick = remember(
            emit,
            isHttps,
            hostValue,
            portValue,
            usernameValue,
            passwordValue,
            deviceIdValue,
        ) {
            {
                messageHostState.dismiss()
                emit(
                    LoginAction.LoginWithServerConfig(
                        host = buildFullHost(hostValue, isHttps),
                        port = portValue,
                        username = usernameValue,
                        password = passwordValue,
                        deviceId = deviceIdValue,
                    ),
                )
            }
        }

        ReportDrawn()

        LoginContent(
            state = initState,
            hostValue = hostValue,
            onHostChange = { hostValue = it },
            portValue = portValue,
            onPortChange = { portValue = it },
            isHttps = isHttps,
            onProtocolChange = { isHttps = it },
            usernameValue = usernameValue,
            onUsernameChange = { usernameValue = it },
            passwordValue = passwordValue,
            onPasswordChange = { passwordValue = it },
            deviceIdValue = deviceIdValue,
            onDeviceIdChange = { deviceIdValue = it },
            onLoginClick = handleLoginClick,
            modifier = modifier,
        )
    }
}

// =============================================================================
// CONTENT
// =============================================================================

@Composable
internal fun LoginContent(
    state: LoginState.Init,
    hostValue: String,
    onHostChange: (String) -> Unit,
    portValue: String,
    onPortChange: (String) -> Unit,
    isHttps: Boolean,
    onProtocolChange: (Boolean) -> Unit,
    usernameValue: String,
    onUsernameChange: (String) -> Unit,
    passwordValue: String,
    onPasswordChange: (String) -> Unit,
    deviceIdValue: String,
    onDeviceIdChange: (String) -> Unit,
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens

    // میزان روی‌هم‌افتادن کارت با هدر
    val cardOverlap = dimens.paddingExtraLarge

    SetKyanFooter(includeUser = false, includeStore = false)

    RtlContent {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LoginHeader(cardOverlap = cardOverlap)

            // Card container (overlaps the header)
            Column(
                modifier = Modifier
                    .pullUp(cardOverlap)
                    .widthIn(max = dimens.maxContentWidth)
                    .fillMaxWidth()
                    .padding(horizontal = dimens.paddingMedium)
                    .padding(bottom = dimens.paddingLarge),
            ) {
                LoginFormCard(
                    isLoading = state.isLoading,
                    hostValue = hostValue,
                    onHostChange = onHostChange,
                    portValue = portValue,
                    onPortChange = onPortChange,
                    isHttps = isHttps,
                    onProtocolChange = onProtocolChange,
                    usernameValue = usernameValue,
                    onUsernameChange = onUsernameChange,
                    passwordValue = passwordValue,
                    onPasswordChange = onPasswordChange,
                    deviceIdValue = deviceIdValue,
                    onDeviceIdChange = onDeviceIdChange,
                    onLoginClick = onLoginClick,
                )
            }
        }
    }
}

// =============================================================================
// SUB-COMPONENTS
// =============================================================================

/**
 * هدر برند: گرادیانت با گوشه‌های گرد پایین، دایره‌های تزئینی، لوگو، تیتر با خط تأکید نارنجی و زیرعنوان.
 * محتوا هم‌عرض کارت فرم ([formMaxWidth]) می‌ماند تا روی صفحه‌های بزرگ هم هم‌تراز باشد.
 */
@Composable
private fun LoginHeader(
    cardOverlap: Dp,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val colorScheme = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(kyanPrimaryGradientBrush())
            .brandDecoration(colorScheme.onPrimary.copy(alpha = DECORATION_ALPHA)),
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
            horizontalAlignment = Alignment.CenterHorizontally, // ← وسط‌چین افقی
            verticalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
        ) {
            // لوگو دقیقاً وسط
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                KyanLogo()
            }

            Spacer(Modifier.height(dimens.paddingSmall))

            // تیتر: بدون fillMaxWidth روی خود متن؛ Box وسطش می‌گذارد.
            // اگر متن بلندتر از عرض بود، marquee خودش اسکرول می‌کند.
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                KyanMarqueeText(
                    text = stringResource(R.string.feature_login_api_headline),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onPrimary,
                )
            }

            // زیرعنوان
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                KyanMarqueeText(
                    text = stringResource(R.string.feature_login_api_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onPrimary.copy(alpha = HEADER_SUBTITLE_ALPHA),
                )
            }
        }
    }
}

@Composable
private fun LoginFormCard(
    isLoading: Boolean,
    hostValue: String,
    onHostChange: (String) -> Unit,
    portValue: String,
    onPortChange: (String) -> Unit,
    isHttps: Boolean,
    onProtocolChange: (Boolean) -> Unit,
    usernameValue: String,
    onUsernameChange: (String) -> Unit,
    passwordValue: String,
    onPasswordChange: (String) -> Unit,
    deviceIdValue: String,
    onDeviceIdChange: (String) -> Unit,
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val colorScheme = MaterialTheme.colorScheme
    val focusManager = LocalFocusManager.current

    // پورت خالی مجاز است؛ فقط پورت پرشده‌ی نامعتبر خطا می‌دهد
    val isPortError = portValue.isNotEmpty() && !isValidPort(portValue)
    val isButtonEnabled = hostValue.isNotBlank() &&
        !isPortError &&
        usernameValue.isNotBlank() &&
        passwordValue.isNotBlank() &&
        deviceIdValue.isNotBlank() &&
        !isLoading

    // استایل مشترک همه‌ی فیلدها
    val bodyLargeFontSize = MaterialTheme.typography.bodyLarge.fontSize
    val onSurface = colorScheme.onSurface
    val fieldTextStyle = remember(bodyLargeFontSize, onSurface) {
        TextStyle(
            textAlign = TextAlign.Center,
            fontSize = bodyLargeFontSize,
            color = onSurface,
        )
    }

    KyanElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimens.radiusExtraLarge),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Card Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colorScheme.surfaceContainerLow)
                    .padding(
                        vertical = dimens.paddingMedium,
                        horizontal = dimens.paddingLarge,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.feature_login_api_title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    color = colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
            }

            HorizontalDivider(
                color = colorScheme.outline.copy(alpha = HEADER_DIVIDER_ALPHA),
            )

            // Form Inputs Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimens.paddingLarge),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
            ) {
                HostField(
                    value = hostValue,
                    onValueChange = onHostChange,
                    isHttps = isHttps,
                    onProtocolChange = onProtocolChange,
                    textStyle = fieldTextStyle,
                )

                PortField(
                    value = portValue,
                    onValueChange = onPortChange,
                    isError = isPortError,
                    textStyle = fieldTextStyle,
                )

                UsernameField(
                    value = usernameValue,
                    onValueChange = onUsernameChange,
                    textStyle = fieldTextStyle,
                )

                PasswordField(
                    value = passwordValue,
                    onValueChange = onPasswordChange,
                    textStyle = fieldTextStyle,
                )

                DeviceIdField(
                    value = deviceIdValue,
                    onValueChange = onDeviceIdChange,
                    textStyle = fieldTextStyle,
                    onDone = {
                        focusManager.clearFocus()
                        if (isButtonEnabled) onLoginClick()
                    },
                )

                Spacer(Modifier.height(dimens.paddingExtraSmall))

                KyanButton(
                    onClick = onLoginClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimens.defaultButtonHeight)
                        .testTag(TAG_LOGIN_BUTTON),
                    enabled = isButtonEnabled,
                    loading = isLoading,
                    container = KyanButtonDefaults.navyGradient(),
                    text = {
                        Text(
                            text = stringResource(R.string.feature_login_api_login_button),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    },
                )
            }
        }
    }
}

// ----------------------------------- Fields ----------------------------------

@Composable
private fun HostField(
    value: String,
    onValueChange: (String) -> Unit,
    isHttps: Boolean,
    onProtocolChange: (Boolean) -> Unit,
    textStyle: TextStyle,
    modifier: Modifier = Modifier,
) {
    val hint = stringResource(R.string.feature_login_api_server_host_placeholder)
    LtrContent {
        KyanFilledTextField(
            value = value,
            onValueChange = onValueChange,
            placeholderText = hint,
            textStyle = textStyle,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Uri,
                imeAction = ImeAction.Next,
            ),
            leadingIcon = {
                ProtocolSelector(
                    isHttps = isHttps,
                    onProtocolChange = onProtocolChange,
                )
            },
            modifier = modifier
                .fillMaxWidth()
                .testTag(TAG_HOST),
        )
    }
}

@Composable
private fun PortField(
    value: String,
    onValueChange: (String) -> Unit,
    isError: Boolean,
    textStyle: TextStyle,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val hint = stringResource(R.string.feature_login_api_server_port_placeholder)
    LtrContent {
        Column(modifier = modifier.fillMaxWidth()) {
            KyanFilledTextField(
                value = value,
                onValueChange = onValueChange,
                placeholderText = hint,
                textStyle = textStyle,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next,
                ),
                isError = isError,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(TAG_PORT),
            )

            if (isError) {
                Text(
                    text = stringResource(R.string.feature_login_api_port_error),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = dimens.paddingExtraSmall)
                        .testTag(TAG_PORT_ERROR),
                )
            }
        }
    }
}

@Composable
private fun UsernameField(
    value: String,
    onValueChange: (String) -> Unit,
    textStyle: TextStyle,
    modifier: Modifier = Modifier,
) {
    val hint = stringResource(R.string.feature_login_api_username_placeholder)
    LtrContent {
        KyanFilledTextField(
            value = value,
            onValueChange = onValueChange,
            placeholderText = hint,
            textStyle = textStyle,
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = modifier
                .fillMaxWidth()
                .testTag(TAG_USERNAME),
        )
    }
}

@Composable
private fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    textStyle: TextStyle,
    modifier: Modifier = Modifier,
) {
    var isPasswordVisible by remember { mutableStateOf(false) }
    val hint = stringResource(R.string.feature_login_api_password_placeholder)
    LtrContent {
        KyanFilledTextField(
            value = value,
            onValueChange = onValueChange,
            placeholderText = hint,
            textStyle = textStyle,
            singleLine = true,
            visualTransformation = if (isPasswordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Next,
            ),
            leadingIcon = {
                IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                    Icon(
                        imageVector = if (isPasswordVisible) {
                            AppIcons.Visibility
                        } else {
                            AppIcons.VisibilityOff
                        },
                        contentDescription = null,
                    )
                }
            },
            modifier = modifier
                .fillMaxWidth()
                .testTag(TAG_PASSWORD),
        )
    }
}

@Composable
private fun DeviceIdField(
    value: String,
    onValueChange: (String) -> Unit,
    textStyle: TextStyle,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hint = stringResource(R.string.feature_login_api_device_id_placeholder)
    LtrContent {
        KyanFilledTextField(
            value = value,
            onValueChange = onValueChange,
            placeholderText = hint,
            textStyle = textStyle,
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            modifier = modifier
                .fillMaxWidth()
                .testTag(TAG_DEVICE_ID),
        )
    }
}

// ------------------------------ Protocol selector ----------------------------

/**
 * http/https selector shown as the leading icon of the host field.
 * Expanded/rotation state is local here so the arrow animation doesn't recompose the whole form.
 */
@Composable
private fun ProtocolSelector(
    isHttps: Boolean,
    onProtocolChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val colorScheme = MaterialTheme.colorScheme

    var isExpanded by remember { mutableStateOf(false) }
    val arrowRotationAngle by animateFloatAsState(
        targetValue = if (isExpanded) ARROW_EXPANDED_ANGLE else ARROW_COLLAPSED_ANGLE,
        label = "ProtocolArrowRotation",
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.padding(start = dimens.paddingExtraSmall),
    ) {
        Surface(
            onClick = { isExpanded = true },
            color = Color.Transparent,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimens.paddingExtraSmall),
                modifier = Modifier.padding(
                    horizontal = dimens.paddingSmall,
                    vertical = dimens.paddingSmall,
                ),
            ) {
                Text(
                    text = if (isHttps) PROTOCOL_HTTPS else PROTOCOL_HTTP,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    color = colorScheme.primary,
                )
                Icon(
                    imageVector = AppIcons.ArrowDropDown,
                    contentDescription = stringResource(R.string.feature_login_api_select_protocol),
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(dimens.iconSizeSmall)
                        .rotate(arrowRotationAngle),
                )
            }
        }

        VerticalDivider(
            modifier = Modifier
                .height(dimens.iconSizeSmall)
                .padding(vertical = dimens.paddingExtraSmall / 2),
            color = colorScheme.outline.copy(alpha = DIVIDER_ALPHA),
        )

        ProtocolDropdownMenu(
            expanded = isExpanded,
            isHttps = isHttps,
            onDismiss = { isExpanded = false },
            onSelect = {
                onProtocolChange(it)
                isExpanded = false
            },
        )
    }
}

@Composable
private fun ProtocolDropdownMenu(
    expanded: Boolean,
    isHttps: Boolean,
    onDismiss: () -> Unit,
    onSelect: (Boolean) -> Unit,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
    ) {
        ProtocolMenuItem(
            label = PROTOCOL_HTTP,
            isSelected = !isHttps,
            onClick = { onSelect(false) },
        )
        ProtocolMenuItem(
            label = PROTOCOL_HTTPS,
            isSelected = isHttps,
            onClick = { onSelect(true) },
        )
    }
}

@Composable
private fun ProtocolMenuItem(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        text = {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                ),
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Unspecified,
            )
        },
        onClick = onClick,
    )
}

// =============================================================================
// PREVIEWS
// =============================================================================

@DevicePreviews
@Composable
private fun LoginContentPreview() {
    KyanTheme {
        LoginContent(
            state = LoginState.Init(deviceName = "PDA-1213"),
            hostValue = "192.168.1.100",
            onHostChange = {},
            portValue = "8080",
            onPortChange = {},
            isHttps = false,
            onProtocolChange = {},
            usernameValue = "admin",
            onUsernameChange = {},
            passwordValue = "123456",
            onPasswordChange = {},
            deviceIdValue = "DEV-01",
            onDeviceIdChange = {},
            onLoginClick = {},
        )
    }
}
