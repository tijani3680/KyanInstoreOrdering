package com.tijani.architecture.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator

/**
 * می‌سازد و به یاد می‌سپارد وضعیت کامل ناوبری اپلیکیشن (ریشه، تب‌ها و ساب‌استک هر تب).
 *
 * @param rootStartKey کلید اولیه کل اپلیکیشن (مثلاً Onboarding)
 * @param tabStartKey کلید اولین تب (مثلاً Home)
 * @param tabKeys کلیدهای مربوط به Bottom Navigation
 */
@Composable
fun rememberNavigationState(
    rootStartKey: NavKey,
    tabStartKey: NavKey,
    tabKeys: Set<NavKey>,
): NavigationState {
    val rootStack = rememberNavBackStack(rootStartKey)
    val tabStack = rememberNavBackStack(tabStartKey)

    // ساب‌استک‌ها فقط برای تب‌های اصلی ساخته می‌شوند.
    // از key(key) استفاده می‌کنیم تا هویت هر remember به مقدار خودِ کلید گره بخورد،
    // نه به موقعیتش در حلقه؛ در غیر این صورت با تغییر ترتیب/تعداد tabKeys بین
    // دو recomposition، Compose ممکن است state تب‌ها را اشتباه جابه‌جا کند.
    val subStacks = tabKeys.associateWith { tabKey ->
        key(tabKey) { rememberNavBackStack(tabKey) }
    }

    return remember(rootStartKey, tabStartKey, tabKeys) {
        NavigationState(
            rootStartKey = rootStartKey,
            tabStartKey = tabStartKey,
            rootStack = rootStack,
            tabStack = tabStack,
            subStacks = subStacks,
            tabKeys = tabKeys,
        )
    }
}

/**
 * نگهدارنده‌ی وضعیت کامل ناوبری اپلیکیشن: پشته ریشه، پشته تب‌های فعال، و ساب‌استک هر تب.
 */
class NavigationState(
    val rootStartKey: NavKey,
    val tabStartKey: NavKey,
    val rootStack: NavBackStack<NavKey>,
    val tabStack: NavBackStack<NavKey>,
    val subStacks: Map<NavKey, NavBackStack<NavKey>>,
    val tabKeys: Set<NavKey>,
) {
    /**
     * آخرین کلید در ریشه اصلی اپلیکیشن.
     * rootStack به‌صورت عمومی mutable است، پس به جای last() از lastOrNull() با
     * fallback امن استفاده می‌کنیم تا در صورت خالی شدن دستی پشته، کرش نکنیم.
     */
    val currentRootKey: NavKey by derivedStateOf { rootStack.lastOrNull() ?: rootStartKey }

    /** آخرین تبی که کاربر در آن قرار دارد. */
    val currentTabKey: NavKey by derivedStateOf { tabStack.lastOrNull() ?: tabStartKey }

    /** ساب‌استک تب فعلی (اگر وجود داشته باشد). */
    val currentSubStack: NavBackStack<NavKey>?
        get() = subStacks[currentTabKey]

    /** کلیدی که در حال حاضر باید روی صفحه نمایش داده شود. */
    val currentKey: NavKey by derivedStateOf {
        // اگر در ریشه صفحه‌ای باز بود که جزو تب‌ها نبود (مثل Onboarding یا Detail تمام‌صفحه)، همان را برگردان.
        if (currentRootKey !in tabKeys && currentRootKey != tabStartKey) {
            currentRootKey
        } else {
            // در غیر این صورت، کلید فعلیِ ساب‌استکِ تبِ فعال را برگردان
            currentSubStack?.lastOrNull() ?: currentRootKey
        }
    }

    /**
     * مثل [currentKey] ولی از روی هر overlay (Dialog/BottomSheet) در انتهای substack رد می‌شود
     * و آخرین کلیدِ «واقعی» (غیر-overlay) را برمی‌گرداند. برای تصمیم‌گیری‌هایی مثل نمایش
     * TopAppBar استفاده کنید که نباید با باز شدن یک overlay تغییر کنند.
     */
    val currentNonOverlayKey: NavKey by derivedStateOf {
        if (currentRootKey !in tabKeys && currentRootKey != tabStartKey) {
            currentRootKey
        } else {
            currentSubStack?.lastOrNull { it !is OverlayNavKey } ?: currentRootKey
        }
    }

    /**
     * کنترل می‌کند که آیا Bottom Bar باید نمایش داده شود یا خیر.
     *
     * طبق Navigator.navigate():
     * - isFullScreen = true  → کلید به rootStack اضافه می‌شود، پس currentRootKey دیگر
     *   tabStartKey نخواهد بود.
     * - isFullScreen = false (داخل دنیای تب‌ها) → کلید به ساب‌استکِ همان تب اضافه می‌شود
     *   و currentRootKey همچنان tabStartKey باقی می‌ماند، فارغ از اینکه ساب‌استک چقدر عمیق شده.
     *
     * پس معیار درست فقط «آیا هنوز روی tabStartKey هستیم؟» است، نه عمق ساب‌استک تب فعلی.
     */
    val shouldShowBottomBar: Boolean by derivedStateOf {
        currentRootKey == tabStartKey
    }
}

/**
 * تبدیل NavigationState به ساختاری از NavEntries که مستقیماً قابل رندر توسط NavDisplay است.
 */
@Composable
fun NavigationState.toEntries(
    entryProvider: (NavKey) -> NavEntry<NavKey>,
): SnapshotStateList<NavEntry<NavKey>> {
    val decorators = listOf(
        rememberSaveableStateHolderNavEntryDecorator<NavKey>(),
        rememberViewModelStoreNavEntryDecorator<NavKey>(),
    )

    // ۱. ساخت دکوریتورهای مربوط به تب‌ها
    val decoratedTabEntries = subStacks.mapValues { (tabKey, stack) ->
        key(tabKey) {
            rememberDecoratedNavEntries(
                backStack = stack,
                entryDecorators = decorators,
                entryProvider = entryProvider,
            )
        }
    }

    // ۲. ساخت دکوریتورهای مربوط به ریشه اصلی (صفحات خارج از تب‌ها مثل Onboarding)
    val decoratedRootEntries = rememberDecoratedNavEntries(
        backStack = rootStack,
        entryDecorators = decorators,
        entryProvider = entryProvider,
    )

    val entries = mutableListOf<NavEntry<NavKey>>()

    // ۳. ترکیب کردن هوشمندانه بر اساس پشته‌ها بدون دسترسی به فیلد private.
    // طبق منطق Navigator، تنها tabStartKey (نه هر عضو دلخواهی از tabKeys) روی
    // rootStack قرار می‌گیرد و همان نشانه‌ی ورود به دنیای تب‌هاست.
    rootStack.forEachIndexed { index, rootKey ->
        if (rootKey == tabStartKey) {
            // اگر کلید ریشه نشانه‌ی ورود به تب‌ها بود، به ترتیب تب‌های فعال در tabStack را رندر می‌کنیم
            tabStack.forEach { tabKey ->
                decoratedTabEntries[tabKey]?.let { entries.addAll(it) }
            }
        } else {
            // برای صفحات خارج از تب (مثل Onboarding یا صفحات تمام‌صفحه)،
            // مستقیم سراغ ایندکس متناظر در لیست ساخته‌شده‌ی ریشه می‌رویم.
            // ترتیب عناصر در decoratedRootEntries دقیقاً منطبق بر پشته‌ی rootStack است.
            if (index < decoratedRootEntries.size) {
                entries.add(decoratedRootEntries[index])
            }
        }
    }

    return entries.toMutableStateList()
}
