package com.kyansoftco.instore.ordering.core.ui.permissions

import android.Manifest.permission
import android.os.Build.VERSION
import android.os.Build.VERSION_CODES

object AppPermissions {
    val forCall: PermissionGroup by lazy {
        when {
            VERSION.SDK_INT >= VERSION_CODES.TIRAMISU -> PermissionGroup(
                required = listOf(permission.RECORD_AUDIO),
                optional = listOf(permission.BLUETOOTH_CONNECT, permission.POST_NOTIFICATIONS),
            )

            VERSION.SDK_INT >= VERSION_CODES.S -> PermissionGroup(
                required = listOf(permission.RECORD_AUDIO),
                optional = listOf(permission.BLUETOOTH_CONNECT),
            )

            else -> PermissionGroup(required = listOf(permission.RECORD_AUDIO))
        }
    }

    val forFileAccess: PermissionGroup by lazy {
        when {
            VERSION.SDK_INT >= VERSION_CODES.TIRAMISU -> PermissionGroup(
                required = listOf(
                    permission.READ_MEDIA_IMAGES,
                    permission.READ_MEDIA_VIDEO,
                    permission.READ_MEDIA_AUDIO,
                ),
            )

            else -> PermissionGroup(required = listOf(permission.READ_EXTERNAL_STORAGE))
        }
    }

    val forCamera: PermissionGroup = PermissionGroup(required = listOf(permission.CAMERA))
}
