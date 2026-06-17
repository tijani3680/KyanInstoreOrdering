package com.tijani.architecture.core.navigation

import android.annotation.SuppressLint
import androidx.annotation.VisibleForTesting
import androidx.navigation3.runtime.NavKey

/**
 * Handles navigation events (forward and back) by updating the navigation state.
 *
 * @param state - The navigation state that will be updated in response to navigation events.
 */
class Navigator(val state: NavigationState) {

    /**
     * Navigate to a navigation key
     *
     * @param key - the navigation key to navigate to.
     */
    fun navigate(key: NavKey) {
        when (key) {
            state.currentTopLevelKey -> clearSubStack()
            in state.topLevelKeys -> goToTopLevel(key)
            else -> goToKey(key)
        }
    }

    /**
     * Go back to the previous navigation key.
     */
    @SuppressLint("VisibleForTests")
    fun goBack() {
        when (state.currentKey) {
            state.startKey -> error("You cannot go back from the start route")
            state.currentTopLevelKey -> {
                // We're at the base of the current sub stack, go back to the previous top level
                // stack.
                state.topLevelStack.removeLastOrNull()
            }

            else -> state.currentSubStack.removeLastOrNull()
        }
    }

    /**
     * Navigate to a new key and clear the entire backstack.
     * Useful for Onboarding or Login screens.
     */
    @SuppressLint("VisibleForTests")
    fun navigateAndClear(key: NavKey) {
        // ۱. پاک کردن تمام صفحات زیرمجموعه
        state.currentSubStack.clear()
        // ۲. پاک کردن تمام صفحات اصلی قدیمی
        state.topLevelStack.clear()
        // ۳. اضافه کردن کلید جدید به عنوان تک کلیدِ پشته
        state.topLevelStack.add(key)
    }

    /**
     * Go to a non top level key.
     */
    @VisibleForTesting
    private fun goToKey(key: NavKey) {
        state.currentSubStack.apply {
            // Remove it if it's already in the stack so it's added at the end.
            remove(key)
            add(key)
        }
    }

    /**
     * Go to a top level stack.
     */
    private fun goToTopLevel(key: NavKey) {
        state.topLevelStack.apply {
            if (key == state.startKey) {
                // This is the start key. Clear the stack so it's added as the only key.
                clear()
            } else {
                // Remove it if it's already in the stack so it's added at the end.
                remove(key)
            }
            add(key)
        }
    }

    /**
     * Clearing all but the root key in the current sub stack.
     */
    @VisibleForTesting
    private fun clearSubStack() {
        state.currentSubStack.run {
            if (size > 1) subList(1, size).clear()
        }
    }
}
