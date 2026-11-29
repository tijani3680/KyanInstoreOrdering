package com.kyansoftco.instore.ordering.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.ui.BuildConfig
import com.kyansoftco.instore.ordering.core.ui.R.string as uiString

/**
 * Builds the standard kiosk footer items (store, user, RMC version, kiosk version).
 * Allows overriding default text resources with custom values if provided and non-blank.
 */
@Composable
fun rememberKyanFooterItems(
    storeName: String? = null,
    userName: String? = null,
    rmcVersionText: String? = null,
    kioskVersionText: String? = null,
    includeStore: Boolean = true,
    includeUser: Boolean = true,
    includeRmcVersion: Boolean = true,
    includeKioskVersion: Boolean = true,
): List<KioskFooterItem> {
    val defaultStoreTitle = stringResource(uiString.core_ui_footer_store)
    val defaultUserTitle = stringResource(uiString.core_ui_footer_user)
    val defaultRmcVersion = stringResource(uiString.core_ui_footer_rmc_version)
    val defaultKioskVersion = stringResource(uiString.core_ui_footer_kiosk_version)

    val storeTitle = remember(includeStore, storeName, defaultStoreTitle) {
        if (!includeStore) {
            null
        } else if (!storeName.isNullOrBlank()) {
            storeName
        } else {
            defaultStoreTitle
        }
    }

    val userTitle = remember(includeUser, userName, defaultUserTitle) {
        if (!includeUser) {
            null
        } else if (!userName.isNullOrBlank()) {
            userName
        } else {
            defaultUserTitle
        }
    }

    val rmcVersion = remember(includeRmcVersion, rmcVersionText, defaultRmcVersion) {
        if (!includeRmcVersion) {
            null
        } else if (!rmcVersionText.isNullOrBlank()) {
            rmcVersionText
        } else {
            defaultRmcVersion
        }
    }

    val kioskVersion = remember(includeKioskVersion, kioskVersionText, defaultKioskVersion) {
        if (!includeKioskVersion) {
            null
        } else if (!kioskVersionText.isNullOrBlank()) {
            kioskVersionText
        } else {
            defaultKioskVersion
        }
    }

    return remember(storeTitle, userTitle, rmcVersion, kioskVersion) {
        listOfNotNull(
            storeTitle?.let { KioskFooterItem(title = it, icon = AppIcons.Storefront) },
            userTitle?.let { KioskFooterItem(title = it, icon = AppIcons.Person) },
            rmcVersion?.let { KioskFooterItem(title = it, icon = AppIcons.DesktopWindows) },
            kioskVersion?.let {
                KioskFooterItem(
                    title = it,
                    icon = AppIcons.PhoneAndroid,
                    isSecretTrigger = !BuildConfig.DEBUG,
                )
            },
        )
    }
}
