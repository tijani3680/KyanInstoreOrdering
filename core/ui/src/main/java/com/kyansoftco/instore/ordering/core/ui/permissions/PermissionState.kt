package com.kyansoftco.instore.ordering.core.ui.permissions

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext

class PermissionState(
    val manager: PermissionManager,
    private val launchAction: () -> Unit,
) {
    fun launch() = launchAction()
}

@Composable
fun rememberPermissionState(
    permissionGroup: PermissionGroup,
    onResult: (isGranted: Boolean, missingPermissions: List<String>) -> Unit,
): PermissionState {
    val context = LocalContext.current
    val currentOnResult = rememberUpdatedState(onResult)
    val manager = remember(context, permissionGroup) { PermissionManager(context, permissionGroup) }

    val launcher = rememberLauncherForActivityResult(RequestMultiplePermissions()) { results ->
        val isGranted = permissionGroup.required.all { results[it] == true }
        val missing = manager.getMissingRequiredPermissions()
        currentOnResult.value(isGranted, missing)
    }

    return remember(manager, launcher) {
        PermissionState(
            manager = manager,
            launchAction = { launcher.launch(manager.getPermissionsToRequest()) },
        )
    }
}
