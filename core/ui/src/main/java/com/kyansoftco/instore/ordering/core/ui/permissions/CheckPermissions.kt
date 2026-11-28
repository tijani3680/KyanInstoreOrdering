package com.kyansoftco.instore.ordering.core.ui.permissions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
fun CheckPermissions(
    permissions: PermissionGroup,
    onPermissionsResult: (isRequiredGranted: Boolean, missingPermissions: List<String>) -> Unit,
) {
    var isCheckingOnResume by remember { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnResult = rememberUpdatedState(onPermissionsResult)

    val permissionState = rememberPermissionState(permissionGroup = permissions) { isGranted, missing ->
        currentOnResult.value(isGranted, missing)
        isCheckingOnResume = !isGranted
    }

    LaunchedEffect(permissionState) {
        if (permissionState.manager.areRequiredPermissionsGranted()) {
            currentOnResult.value(true, emptyList())
        } else {
            permissionState.launch()
        }
    }

    DisposableEffect(lifecycleOwner, permissionState) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && isCheckingOnResume) {
                if (permissionState.manager.areRequiredPermissionsGranted()) {
                    currentOnResult.value(true, emptyList())
                    isCheckingOnResume = false
                }
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
}
