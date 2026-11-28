package com.kyansoftco.instore.ordering.core.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.google.common.truth.Truth.assertThat
import com.kyansoftco.instore.ordering.core.navigation.FullScreenNavKey
import com.kyansoftco.instore.ordering.core.navigation.NavigationState
import com.kyansoftco.instore.ordering.core.navigation.Navigator
import org.junit.Before
import org.junit.Test

// کلیدهای تست: یک صفحه‌ی خارج از دنیای تب‌ها (شبیه Onboarding)،
// سه تب اصلی، چند صفحه‌ی معمولی درون ساب‌استک، و یک صفحه‌ی fullscreen.
private object TestOnboardingKey : NavKey
private object TestTabA : NavKey // tabStartKey
private object TestTabB : NavKey
private object TestTabC : NavKey
private object TestScreenX : NavKey
private object TestScreenY : NavKey
private object TestFullScreenKey : NavKey
private object TestMarkedFullScreenKey : NavKey, FullScreenNavKey

class NavigatorTest {

    private val rootStartKey: NavKey = TestOnboardingKey
    private val tabStartKey: NavKey = TestTabA
    private val tabKeys: Set<NavKey> = setOf(TestTabA, TestTabB, TestTabC)

    private lateinit var rootStack: NavBackStack<NavKey>
    private lateinit var tabStack: NavBackStack<NavKey>
    private lateinit var subStacks: Map<NavKey, NavBackStack<NavKey>>
    private lateinit var navigationState: NavigationState
    private lateinit var navigator: Navigator

    @Before
    fun setup() {
        rootStack = NavBackStack(rootStartKey)
        tabStack = NavBackStack(tabStartKey)
        subStacks = tabKeys.associateWith { key -> NavBackStack(key) }

        navigationState = NavigationState(
            rootStartKey = rootStartKey,
            tabStartKey = tabStartKey,
            rootStack = rootStack,
            tabStack = tabStack,
            subStacks = subStacks,
            tabKeys = tabKeys,
        )
        navigator = Navigator(navigationState)
    }

    /** شبیه‌سازی اتمام Onboarding و ورود به دنیای اصلی تب‌ها؛ در بیشتر تست‌ها به‌عنوان پیش‌شرط استفاده می‌شود. */
    private fun enterTabWorld() {
        navigator.startApp(tabStartKey)
    }

    // ---------------------------------------------------------------------
    // وضعیت اولیه و انتقال از Onboarding به دنیای تب‌ها
    // ---------------------------------------------------------------------

    @Test
    fun initialState_isOutsideTabWorld() {
        assertThat(navigationState.currentRootKey).isEqualTo(rootStartKey)
        assertThat(navigationState.currentKey).isEqualTo(rootStartKey)
        // هنوز وارد دنیای تب‌ها نشده‌ایم، پس نباید Bottom Bar نمایش داده شود
        assertThat(navigationState.shouldShowBottomBar).isFalse()
    }

    @Test
    fun startApp_replacesRootStackAndEntersTabWorld() {
        enterTabWorld()

        assertThat(navigationState.rootStack).containsExactly(tabStartKey).inOrder()
        assertThat(navigationState.currentRootKey).isEqualTo(tabStartKey)
        assertThat(navigationState.currentTabKey).isEqualTo(tabStartKey)
        assertThat(navigationState.currentKey).isEqualTo(tabStartKey)
        assertThat(navigationState.shouldShowBottomBar).isTrue()
    }

    // ---------------------------------------------------------------------
    // navigate(): رفتن به صفحات معمولی درون ساب‌استک تب فعلی
    // ---------------------------------------------------------------------

    @Test
    fun navigate_toRegularScreen_pushesToCurrentTabSubStack() {
        enterTabWorld()
        navigator.navigate(TestScreenX)

        assertThat(navigationState.subStacks[TestTabA]).containsExactly(
            TestTabA,
            TestScreenX,
        ).inOrder()
        assertThat(navigationState.currentKey).isEqualTo(TestScreenX)
        assertThat(navigationState.currentTabKey).isEqualTo(TestTabA)

        // نکته‌ی کلیدی: چون isFullScreen=false به rootStack دست نمی‌زند،
        // پس Bottom Bar باید همچنان نمایش داده شود.
        assertThat(navigationState.shouldShowBottomBar).isTrue()
    }

    @Test
    fun navigate_sameScreenTwice_actsAsSingleTop() {
        enterTabWorld()
        navigator.navigate(TestScreenX)
        navigator.navigate(TestScreenX)

        assertThat(navigationState.subStacks[TestTabA]).containsExactly(
            TestTabA,
            TestScreenX,
        ).inOrder()
    }

    @Test
    fun navigate_differentScreens_pushesInOrder() {
        enterTabWorld()
        navigator.navigate(TestScreenX)
        navigator.navigate(TestScreenY)

        assertThat(navigationState.subStacks[TestTabA]).containsExactly(
            TestTabA,
            TestScreenX,
            TestScreenY,
        ).inOrder()
        assertThat(navigationState.currentKey).isEqualTo(TestScreenY)
    }

    // ---------------------------------------------------------------------
    // navigate(): سوئیچ بین تب‌ها
    // ---------------------------------------------------------------------

    @Test
    fun navigate_toAnotherTab_switchesTabWithoutTouchingRootStack() {
        enterTabWorld()
        navigator.navigate(TestTabB)

        assertThat(navigationState.currentTabKey).isEqualTo(TestTabB)
        assertThat(navigationState.tabStack).containsExactly(TestTabA, TestTabB).inOrder()
        // چون از قبل داخل دنیای تب‌ها بودیم، rootStack نباید دوباره tabStartKey بگیرد
        assertThat(navigationState.rootStack).containsExactly(tabStartKey).inOrder()
    }

    @Test
    fun navigate_toSameTabTwice_doesNotDuplicateInTabStack() {
        enterTabWorld()
        navigator.navigate(TestTabB)
        navigator.navigate(TestTabB)

        assertThat(navigationState.tabStack).containsExactly(TestTabA, TestTabB).inOrder()
    }

    @Test
    fun navigate_toCurrentTabAgain_clearsItsSubStack() {
        enterTabWorld()
        navigator.navigate(TestScreenX)
        navigator.navigate(TestScreenY)
        assertThat(navigationState.subStacks[TestTabA]).hasSize(3)

        // تپ دوباره روی همون تبی که داخلش هستیم
        navigator.navigate(TestTabA)

        assertThat(navigationState.subStacks[TestTabA]).containsExactly(TestTabA).inOrder()
        assertThat(navigationState.currentKey).isEqualTo(TestTabA)
    }

    @Test
    fun navigate_toStartTabFromElsewhere_clearsEntireTabStack() {
        enterTabWorld()
        navigator.navigate(TestTabB)
        navigator.navigate(TestTabC)
        assertThat(navigationState.tabStack).hasSize(3)

        // از تب C به تب شروع (A) می‌رویم؛ چون از قبل روی A نبودیم، کل تاریخچه‌ی تب‌ها پاک می‌شود
        navigator.navigate(TestTabA)

        assertThat(navigationState.tabStack).containsExactly(TestTabA).inOrder()
    }

    // ---------------------------------------------------------------------
    // navigate(isFullScreen = true): صفحات خارج از دنیای تب‌ها
    // ---------------------------------------------------------------------

    @Test
    fun navigate_fullScreen_pushesToRootStackAndHidesBottomBar() {
        enterTabWorld()
        navigator.navigate(TestTabB) // یک تب غیرِ پیش‌فرض را فعال می‌کنیم

        navigator.navigate(TestFullScreenKey, isFullScreen = true)

        assertThat(navigationState.rootStack).containsExactly(
            tabStartKey,
            TestFullScreenKey,
        ).inOrder()
        assertThat(navigationState.currentRootKey).isEqualTo(TestFullScreenKey)
        assertThat(navigationState.currentKey).isEqualTo(TestFullScreenKey)
        assertThat(navigationState.shouldShowBottomBar).isFalse()

        // تب فعال (B) نباید تحت تأثیر ورود به fullscreen قرار بگیرد
        assertThat(navigationState.currentTabKey).isEqualTo(TestTabB)
    }

    // ---------------------------------------------------------------------
    // goBack(): بازگشت درون یک ساب‌استک
    // ---------------------------------------------------------------------

    @Test
    fun goBack_withinSubStack_popsOneScreen() {
        enterTabWorld()
        navigator.navigate(TestScreenX)
        navigator.navigate(TestScreenY)

        navigator.goBack()

        assertThat(navigationState.subStacks[TestTabA]).containsExactly(
            TestTabA,
            TestScreenX,
        ).inOrder()
        assertThat(navigationState.currentKey).isEqualTo(TestScreenX)
        assertThat(navigationState.currentTabKey).isEqualTo(TestTabA)
    }

    @Test
    fun goBack_multipleTimesWithinSubStack_popsToBase() {
        enterTabWorld()
        navigator.navigate(TestScreenX)
        navigator.navigate(TestScreenY)

        navigator.goBack()
        navigator.goBack()

        assertThat(navigationState.subStacks[TestTabA]).containsExactly(TestTabA).inOrder()
        assertThat(navigationState.currentKey).isEqualTo(TestTabA)
    }

    // ---------------------------------------------------------------------
    // goBack(): بازگشت بین تب‌ها
    // ---------------------------------------------------------------------

    @Test
    fun goBack_fromNonStartTab_returnsToStartTab() {
        enterTabWorld()
        navigator.navigate(TestTabB)

        navigator.goBack()

        assertThat(navigationState.currentTabKey).isEqualTo(tabStartKey)
        assertThat(navigationState.tabStack).containsExactly(tabStartKey).inOrder()
    }

    @Test
    fun goBack_prefersSubStackOverTabSwitch() {
        // اگر هم ساب‌استک عمیق شده باشه و هم روی یک تب غیرِ پیش‌فرض باشیم،
        // اول باید ساب‌استک همون تب pop بشه، نه اینکه مستقیم به تب شروع بپریم.
        enterTabWorld()
        navigator.navigate(TestTabB)
        navigator.navigate(TestScreenX)

        navigator.goBack()

        assertThat(navigationState.currentTabKey).isEqualTo(TestTabB)
        assertThat(navigationState.subStacks[TestTabB]).containsExactly(TestTabB).inOrder()
    }

    // ---------------------------------------------------------------------
    // goBack(): سناریوی fullscreen — همون باگی که رفع کردیم
    // ---------------------------------------------------------------------

    @Test
    fun goBack_fromFullScreen_popsRootStackImmediately_withoutTouchingTabStack() {
        enterTabWorld()
        navigator.navigate(TestTabB)
        navigator.navigate(TestFullScreenKey, isFullScreen = true)

        // اولین goBack باید بلافاصله صفحه‌ی fullscreen را از rootStack حذف کند
        navigator.goBack()

        assertThat(navigationState.rootStack).containsExactly(tabStartKey).inOrder()
        assertThat(navigationState.currentRootKey).isEqualTo(tabStartKey)

        // مهم‌ترین بخش این تست: تب فعال باید همان TabB باقی بماند، نه اینکه
        // به تب شروع (A) برگردد. این دقیقاً همان باگی بود که رفع شد.
        assertThat(navigationState.currentTabKey).isEqualTo(TestTabB)
        assertThat(navigationState.tabStack).containsExactly(tabStartKey, TestTabB).inOrder()
        assertThat(navigationState.currentKey).isEqualTo(TestTabB)
        assertThat(navigationState.shouldShowBottomBar).isTrue()
    }

    @Test
    fun goBack_fromFullScreen_thenAgain_popsTabStackNormally() {
        enterTabWorld()
        navigator.navigate(TestTabB)
        navigator.navigate(TestFullScreenKey, isFullScreen = true)

        navigator.goBack() // صفحه‌ی fullscreen حذف می‌شود
        navigator.goBack() // حالا نوبت رفتار عادی برگشت بین تب‌هاست

        assertThat(navigationState.currentTabKey).isEqualTo(tabStartKey)
        assertThat(navigationState.tabStack).containsExactly(tabStartKey).inOrder()
    }

    // ---------------------------------------------------------------------
    // goBack(): سناریوی ترکیبی چند لایه (substack + tab + fullscreen)
    // ---------------------------------------------------------------------

    @Test
    fun goBack_throughMultipleLayers_unwindsInCorrectOrder() {
        enterTabWorld()
        navigator.navigate(TestScreenX) // TabA substack: [A, X]
        navigator.navigate(TestTabB) // فعال: TabB
        navigator.navigate(TestScreenY) // TabB substack: [B, Y]
        navigator.navigate(TestFullScreenKey, isFullScreen = true) // rootStack: [A, Full]

        navigator.goBack() // پاک شدن صفحه‌ی fullscreen
        assertThat(navigationState.currentTabKey).isEqualTo(TestTabB)
        assertThat(navigationState.currentKey).isEqualTo(TestScreenY)

        navigator.goBack() // پاک شدن Y از ساب‌استک TabB
        assertThat(navigationState.currentKey).isEqualTo(TestTabB)

        navigator.goBack() // برگشت از TabB به تب شروع
        assertThat(navigationState.currentTabKey).isEqualTo(tabStartKey)
        // ساب‌استک TabA باید دست‌نخورده مانده باشد چون هیچ‌وقت pop نشده
        assertThat(navigationState.currentKey).isEqualTo(TestScreenX)

        navigator.goBack() // پاک شدن X از ساب‌استک TabA
        assertThat(navigationState.currentKey).isEqualTo(tabStartKey)
    }

    // ---------------------------------------------------------------------
    // goBack(): حالت مرزی — انتهای تاریخچه
    // ---------------------------------------------------------------------

    @Test
    fun goBack_atAbsoluteStart_doesNothingAndDoesNotThrow() {
        // هنوز حتی وارد دنیای تب‌ها نشده‌ایم (فقط rootStartKey روی rootStack)
        navigator.goBack()

        assertThat(navigationState.rootStack).containsExactly(rootStartKey).inOrder()
        assertThat(navigationState.currentKey).isEqualTo(rootStartKey)
    }

    @Test
    fun goBack_atTabWorldRoot_doesNothingAndDoesNotThrow() {
        enterTabWorld()

        navigator.goBack()

        assertThat(navigationState.currentTabKey).isEqualTo(tabStartKey)
        assertThat(navigationState.rootStack).containsExactly(tabStartKey).inOrder()
        assertThat(navigationState.subStacks[tabStartKey]).containsExactly(tabStartKey).inOrder()
    }

    // ---------------------------------------------------------------------
    // navigateAndPopUpTo()
    // ---------------------------------------------------------------------

    @Test
    fun navigateAndPopUpTo_nullPopUpToKey_clearsEntireTargetStackFirst() {
        enterTabWorld()
        navigator.navigate(TestScreenX)
        navigator.navigate(TestScreenY)

        navigator.navigateAndPopUpTo(TestFullScreenKey, popUpToKey = null)

        assertThat(navigationState.subStacks[TestTabA]).containsExactly(TestFullScreenKey).inOrder()
    }

    @Test
    fun navigateAndPopUpTo_exclusive_keepsPopUpToKeyAndRemovesAfterIt() {
        enterTabWorld()
        navigator.navigate(TestScreenX)
        navigator.navigate(TestScreenY)

        navigator.navigateAndPopUpTo(TestFullScreenKey, popUpToKey = TestScreenX, inclusive = false)

        assertThat(navigationState.subStacks[TestTabA]).containsExactly(
            TestTabA,
            TestScreenX,
            TestFullScreenKey,
        ).inOrder()
    }

    @Test
    fun navigateAndPopUpTo_inclusive_removesPopUpToKeyItselfToo() {
        enterTabWorld()
        navigator.navigate(TestScreenX)
        navigator.navigate(TestScreenY)

        navigator.navigateAndPopUpTo(TestFullScreenKey, popUpToKey = TestScreenX, inclusive = true)

        assertThat(navigationState.subStacks[TestTabA]).containsExactly(
            TestTabA,
            TestFullScreenKey,
        ).inOrder()
    }

    @Test
    fun navigateAndPopUpTo_isFullScreen_targetsRootStack() {
        enterTabWorld()

        navigator.navigateAndPopUpTo(TestFullScreenKey, popUpToKey = null, isFullScreen = true)

        assertThat(navigationState.rootStack).containsExactly(TestFullScreenKey).inOrder()
    }

    @Test
    fun navigateAndPopUpTo_fullScreenNavKey_targetsRootStackWithoutFlag() {
        enterTabWorld()
        navigator.navigate(TestScreenX)

        navigator.navigateAndPopUpTo(TestMarkedFullScreenKey, popUpToKey = tabStartKey)

        assertThat(navigationState.rootStack).containsExactly(
            tabStartKey,
            TestMarkedFullScreenKey,
        ).inOrder()
        assertThat(navigationState.subStacks[TestTabA]).containsExactly(
            TestTabA,
            TestScreenX,
        ).inOrder()
        assertThat(navigationState.shouldShowBottomBar).isFalse()
    }

    @Test
    fun navigateAndPopUpTo_fullScreenNavKey_canBeOverriddenToStayInsideTab() {
        enterTabWorld()
        navigator.navigate(TestScreenX)

        navigator.navigateAndPopUpTo(
            TestMarkedFullScreenKey,
            popUpToKey = TestTabA,
            isFullScreen = false,
        )

        assertThat(navigationState.rootStack).containsExactly(tabStartKey).inOrder()
        assertThat(navigationState.subStacks[TestTabA]).containsExactly(
            TestTabA,
            TestMarkedFullScreenKey,
        ).inOrder()
    }

    // ---------------------------------------------------------------------
    // navigateAndReplaceTop()
    // ---------------------------------------------------------------------

    @Test
    fun navigateAndReplaceTop_replacesLastEntryOfCurrentSubStack() {
        enterTabWorld()
        navigator.navigate(TestScreenX)

        navigator.navigateAndReplaceTop(TestScreenY)

        assertThat(navigationState.subStacks[TestTabA]).containsExactly(
            TestTabA,
            TestScreenY,
        ).inOrder()
    }

    @Test
    fun navigateAndReplaceTop_isFullScreen_replacesLastEntryOfRootStack() {
        navigator.navigateAndReplaceTop(TestFullScreenKey, isFullScreen = true)

        assertThat(navigationState.rootStack).containsExactly(TestFullScreenKey).inOrder()
    }

    @Test
    fun navigateAndReplaceTop_fullScreenNavKey_replacesTopOfRootStackWithoutFlag() {
        enterTabWorld()
        navigator.navigate(TestFullScreenKey, isFullScreen = true)

        navigator.navigateAndReplaceTop(TestMarkedFullScreenKey)

        assertThat(navigationState.rootStack).containsExactly(
            tabStartKey,
            TestMarkedFullScreenKey,
        ).inOrder()
        assertThat(navigationState.subStacks[TestTabA]).containsExactly(
            TestTabA,
        ).inOrder()
    }

    @Test
    fun navigateAndReplaceTop_fullScreenNavKey_canBeOverriddenToStayInsideTab() {
        enterTabWorld()
        navigator.navigate(TestScreenX)

        navigator.navigateAndReplaceTop(TestMarkedFullScreenKey, isFullScreen = false)

        assertThat(navigationState.rootStack).containsExactly(tabStartKey).inOrder()
        assertThat(navigationState.subStacks[TestTabA]).containsExactly(
            TestTabA,
            TestMarkedFullScreenKey,
        ).inOrder()
    }
}
