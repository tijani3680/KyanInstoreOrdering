package com.kyansoftco.instore.ordering.core.ui.permissions

import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

class PermissionManager(
    private val context: Context,
    private val permissionGroup: PermissionGroup,
) {
    fun isPermissionGranted(permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    fun areRequiredPermissionsGranted(): Boolean =
        permissionGroup.required.all { isPermissionGranted(it) }

    fun getMissingRequiredPermissions(): List<String> =
        permissionGroup.required.filterNot { isPermissionGranted(it) }

    fun getPermissionsToRequest(): Array<String> =
        permissionGroup.allPermissions.toTypedArray()
}
