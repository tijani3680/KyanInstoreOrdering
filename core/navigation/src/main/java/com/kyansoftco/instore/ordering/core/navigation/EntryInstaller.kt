package com.kyansoftco.instore.ordering.core.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey

/**
 * Registers a feature's destinations into the app-wide entry provider.
 *
 * Each feature `impl` module contributes one via Hilt (`@Provides @IntoSet`), and the app
 * collects the resulting `Set<EntryInstaller>`, so `app` doesn't need to know every feature.
 * The [Navigator] is passed in because it is created in composition and can't be injected.
 */
fun interface EntryInstaller {
    fun install(scope: EntryProviderScope<NavKey>, navigator: Navigator)
}
