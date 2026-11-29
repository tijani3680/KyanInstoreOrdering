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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButton
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanElevatedCard
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanFilledTextField
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanLogo
import com.kyansoftco.instore.ordering.core.designsystem.component.LocalKioskMessageHostState
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.ui.RtlContent
import com.kyansoftco.instore.ordering.core.ui.SetKyanFooter
import com.kyansoftco.instore.ordering.core.ui.base.BaseScreen
import com.kyansoftco.instore.ordering.core.ui.util.KioskScreenPreviews
import com.kyansoftco.instore.ordering.feature.login.api.R
import kotlinx.coroutines.launch

private const val MIN_PORT = 1
private const val MAX_PORT = 65535

private fun isPortValid(port: String): Boolean {
    val portInt = port.toIntOrNull() ?: return false
    return portInt in MIN_PORT..MAX_PORT
}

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
                val protocol = if (isHttps) "https://" else "http://"
                val cleanHost = hostValue.removePrefix("http://").removePrefix("https://")
                val fullHost = "$protocol$cleanHost"

                emit(
                    LoginAction.LoginWithServerConfig(
                        host = fullHost,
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
    val colorScheme = MaterialTheme.colorScheme
    val focusManager = LocalFocusManager.current

    var isProtocolDropdownExpanded by remember { mutableStateOf(false) }
    val arrowRotationAngle by animateFloatAsState(
        targetValue = if (isProtocolDropdownExpanded) 180f else 0f,
        label = "ProtocolArrowRotation",
    )

    val isPortTouched = portValue.isNotEmpty()
    val isPortValid = portValue.isEmpty() || isPortValid(portValue)
    val isButtonEnabled = hostValue.isNotBlank() &&
        isPortValid &&
        usernameValue.isNotBlank() &&
        passwordValue.isNotBlank() &&
        deviceIdValue.isNotBlank() &&
        !state.isLoading

    SetKyanFooter(includeUser = false, includeStore = false)

    RtlContent {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimens.paddingLarge, vertical = dimens.paddingLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = dimens.maxContentWidth)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // App Logo
                KyanLogo()
                Spacer(Modifier.height(dimens.paddingMedium))

                // Main Card container for form inputs
                KyanElevatedCard(modifier = Modifier.fillMaxWidth()) {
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
                            color = colorScheme.outline.copy(alpha = 0.15f),
                        )

                        // Form Inputs Section
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(dimens.paddingLarge),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(dimens.paddingMedium),
                        ) {
                            // 1. Server Host Field
                            val hostHint =
                                stringResource(R.string.feature_login_api_server_host_placeholder)
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                KyanFilledTextField(
                                    value = hostValue,
                                    onValueChange = onHostChange,
                                    placeholderText = hostHint,
                                    textStyle = TextStyle(
                                        textAlign = TextAlign.Center,
                                        fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                                        color = colorScheme.onSurface,
                                    ),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Uri,
                                        imeAction = ImeAction.Next,
                                    ),
                                    leadingIcon = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(start = 4.dp),
                                        ) {
                                            Surface(
                                                onClick = { isProtocolDropdownExpanded = true },
                                                color = Color.Transparent,
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                    modifier = Modifier.padding(
                                                        horizontal = 8.dp,
                                                        vertical = 10.dp,
                                                    ),
                                                ) {
                                                    Text(
                                                        text = if (isHttps) "https://" else "http://",
                                                        style = MaterialTheme.typography.bodyMedium.copy(
                                                            fontWeight = FontWeight.Bold,
                                                        ),
                                                        color = colorScheme.primary,
                                                    )
                                                    Icon(
                                                        imageVector = AppIcons.ArrowDropDown,
                                                        contentDescription = "Select Protocol",
                                                        tint = colorScheme.onSurfaceVariant,
                                                        modifier = Modifier
                                                            .size(dimens.iconSizeSmall)
                                                            .rotate(arrowRotationAngle),
                                                    )
                                                }
                                            }

                                            VerticalDivider(
                                                modifier = Modifier
                                                    .height(24.dp)
                                                    .padding(vertical = 2.dp),
                                                color = colorScheme.outline.copy(alpha = 0.3f),
                                            )

                                            ProtocolDropdownMenu(
                                                expanded = isProtocolDropdownExpanded,
                                                isHttps = isHttps,
                                                onDismiss = { isProtocolDropdownExpanded = false },
                                                onSelect = {
                                                    onProtocolChange(it)
                                                    isProtocolDropdownExpanded = false
                                                },
                                            )
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("server_host_field"),
                                )
                            }

                            // 2. Server Port Field
                            val portHint =
                                stringResource(R.string.feature_login_api_server_port_placeholder)
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    KyanFilledTextField(
                                        value = portValue,
                                        onValueChange = onPortChange,
                                        placeholderText = portHint,
                                        textStyle = TextStyle(
                                            textAlign = TextAlign.Center,
                                            fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                                            color = colorScheme.onSurface,
                                        ),
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Number,
                                            imeAction = ImeAction.Next,
                                        ),
                                        isError = isPortTouched && !isPortValid,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("server_port_field"),
                                    )

                                    if (isPortTouched && !isPortValid) {
                                        Text(
                                            text = stringResource(R.string.feature_login_api_port_error),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colorScheme.error,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = dimens.paddingExtraSmall)
                                                .testTag("server_port_error"),
                                        )
                                    }
                                }
                            }

                            // 3. Username Field
                            val usernameHint =
                                stringResource(R.string.feature_login_api_username_placeholder)
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                KyanFilledTextField(
                                    value = usernameValue,
                                    onValueChange = onUsernameChange,
                                    placeholderText = usernameHint,
                                    textStyle = TextStyle(
                                        textAlign = TextAlign.Center,
                                        fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                                        color = colorScheme.onSurface,
                                    ),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("login_username_field"),
                                )
                            }

                            // 4. Password Field
                            var isPasswordVisible by remember { mutableStateOf(false) }
                            val passwordHint =
                                stringResource(R.string.feature_login_api_password_placeholder)
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                KyanFilledTextField(
                                    value = passwordValue,
                                    onValueChange = onPasswordChange,
                                    placeholderText = passwordHint,
                                    textStyle = TextStyle(
                                        textAlign = TextAlign.Center,
                                        fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                                        color = colorScheme.onSurface,
                                    ),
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
                                        IconButton(
                                            onClick = { isPasswordVisible = !isPasswordVisible },
                                        ) {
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
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("login_password_field"),
                                )
                            }

                            // 5. Device ID Field
                            val deviceIdHint =
                                stringResource(R.string.feature_login_api_device_id_placeholder)
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                KyanFilledTextField(
                                    value = deviceIdValue,
                                    onValueChange = onDeviceIdChange,
                                    placeholderText = deviceIdHint,
                                    textStyle = TextStyle(
                                        textAlign = TextAlign.Center,
                                        fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                                        color = colorScheme.onSurface,
                                    ),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(
                                        onDone = {
                                            focusManager.clearFocus()
                                            if (isButtonEnabled) onLoginClick()
                                        },
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("login_device_id_field"),
                                )
                            }

                            Spacer(Modifier.height(dimens.paddingExtraSmall))

                            // Login Button
                            KyanButton(
                                onClick = onLoginClick,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(dimens.defaultButtonHeight)
                                    .testTag("login_button"),
                                enabled = isButtonEnabled,
                                loading = state.isLoading,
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
        }
    }
}

// =============================================================================
// SUB-COMPONENTS
// =============================================================================

@Composable
private fun ProtocolDropdownMenu(
    expanded: Boolean,
    isHttps: Boolean,
    onDismiss: () -> Unit,
    onSelect: (Boolean) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
    ) {
        DropdownMenuItem(
            text = {
                Text(
                    text = "http://",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (!isHttps) FontWeight.Bold else FontWeight.Normal,
                    ),
                    color = if (!isHttps) colorScheme.primary else Color.Unspecified,
                )
            },
            onClick = { onSelect(false) },
        )
        DropdownMenuItem(
            text = {
                Text(
                    text = "https://",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (isHttps) FontWeight.Bold else FontWeight.Normal,
                    ),
                    color = if (isHttps) colorScheme.primary else Color.Unspecified,
                )
            },
            onClick = { onSelect(true) },
        )
    }
}

// =============================================================================
// PREVIEWS
// =============================================================================

@KioskScreenPreviews
@Composable
private fun LoginContentMobilePreview() {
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

@KioskScreenPreviews
@Composable
private fun LoginContentKioskPreview() {
    KyanTheme {
        LoginContent(
            state = LoginState.Init(deviceName = "Store Terminal 1"),
            hostValue = "",
            onHostChange = {},
            portValue = "",
            onPortChange = {},
            isHttps = true,
            onProtocolChange = {},
            usernameValue = "",
            onUsernameChange = {},
            passwordValue = "",
            onPasswordChange = {},
            deviceIdValue = "",
            onDeviceIdChange = {},
            onLoginClick = {},
        )
    }
}
