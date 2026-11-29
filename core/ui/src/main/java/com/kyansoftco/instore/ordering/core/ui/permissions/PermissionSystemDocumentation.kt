package com.kyansoftco.instore.ordering.core.ui.permissions

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanTextButton

/**
 * ============================================================================
 * PERMISSION SYSTEM DOCUMENTATION & USAGE EXAMPLES
 * ============================================================================
 *
 * THIS CLASS IS FOR DOCUMENTATION PURPOSES ONLY. DO NOT INSTANTIATE OR CALL.
 *
 * This file demonstrates how to properly integrate and use the Permission system
 * in Jetpack Compose screens using different real-world scenarios.
 */
@Deprecated(
    message = "This object is strictly for reference/documentation purposes and must not be used in production code.",
    level = DeprecationLevel.ERROR,
)
object PermissionSystemDocumentation {

    /**
     * SCENARIO 1: Auto-request on Screen Mount
     * Use Case: Pages that strictly require permissions immediately upon opening (e.g., Audio Call Screen).
     */
    @Composable
    private fun AutoRequestScreenExample() {
        var isGranted by remember { mutableStateOf(false) }

        CheckPermissions(
            permissions = AppPermissions.forCall,
            onPermissionsResult = { granted, _ ->
                isGranted = granted
            },
        )

        if (isGranted) {
            // Active call UI
            Text("Call Connected / Audio Active")
        } else {
            // Fallback UI
            Text("Audio permission required to proceed with call.")
        }
    }

    /**
     * SCENARIO 2: On-Demand Request (Button Click)
     * Use Case: User action triggers permission prompt (e.g., Camera button in chat).
     */
    @Composable
    private fun OnDemandRequestExample() {
        val context = LocalContext.current

        val cameraState = rememberPermissionState(
            permissionGroup = AppPermissions.forCamera,
        ) { granted, _ ->
            if (granted) {
                Toast.makeText(context, "Opening Camera...", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Camera permission denied", Toast.LENGTH_SHORT).show()
            }
        }

        IconButton(
            onClick = {
                if (cameraState.manager.areRequiredPermissionsGranted()) {
                    Toast.makeText(context, "Opening Camera...", Toast.LENGTH_SHORT).show()
                } else {
                    cameraState.launch()
                }
            },
        ) {
            Text("📷")
        }
    }

    /**
     * SCENARIO 3: Denied State & Settings Redirect Flow
     * Use Case: When required permissions are missing, direct user to System Settings.
     * Automatically re-evaluates when returning from App Settings via ON_RESUME lifecycle event.
     */
    @Composable
    private fun SettingsRedirectExample() {
        val context = LocalContext.current
        var showDialog by remember { mutableStateOf(false) }

        CheckPermissions(
            permissions = AppPermissions.forFileAccess,
            onPermissionsResult = { granted, _ ->
                if (!granted) {
                    showDialog = true
                }
            },
        )

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Storage Permission Needed") },
                text = { Text("Access to files is required to pick photos. Please grant permission in App Settings.") },
                confirmButton = {
                    KyanTextButton(
                        onClick = {
                            showDialog = false
                            openAppSettings(context)
                        },
                    ) {
                        Text("Open Settings")
                    }
                },
                dismissButton = {
                    KyanTextButton(onClick = { showDialog = false }) {
                        Text("Cancel")
                    }
                },
            )
        }
    }

    /**
     * SCENARIO 4: Custom Local Permission Group
     * Use Case: Ad-hoc permission requirements unique to a specific composable screen.
     */
    @Composable
    private fun CustomPermissionGroupExample() {
        val locationAndAudioPermissions = remember {
            PermissionGroup(
                required = listOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.RECORD_AUDIO,
                ),
                optional = listOf(Manifest.permission.ACCESS_COARSE_LOCATION),
            )
        }

        CheckPermissions(
            permissions = locationAndAudioPermissions,
            onPermissionsResult = { granted, _ ->
                if (granted) {
                    // Start location streaming with audio
                }
            },
        )
    }

    /**
     * Helper function to launch Android System Settings for the current app package.
     */
    private fun openAppSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
        }
        context.startActivity(intent)
    }
}
