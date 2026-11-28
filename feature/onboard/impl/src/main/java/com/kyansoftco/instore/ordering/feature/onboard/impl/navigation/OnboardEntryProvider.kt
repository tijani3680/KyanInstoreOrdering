package com.kyansoftco.instore.ordering.feature.onboard.impl.navigation

import android.util.Log
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.kyansoftco.instore.ordering.core.navigation.Navigator
import com.kyansoftco.instore.ordering.feature.onboard.api.navigation.OnboardNavKey
import com.kyansoftco.instore.ordering.feature.onboard.impl.OnboardScreen

fun EntryProviderScope<NavKey>.onboardEntry(navigator: Navigator) {
    entry<OnboardNavKey> {
        OnboardScreen(
//            onStartClick = navigator::navigateToTopic,
            onStartClick = {
                Log.d("OnboardScreen", "onStartClick called with argument: $it")
            },
        )
    }
}
