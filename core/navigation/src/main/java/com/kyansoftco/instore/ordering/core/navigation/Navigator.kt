package com.kyansoftco.instore.ordering.core.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

/**
 * مدیریت رویدادهای ناوبری (رفتن به جلو و بازگشت) با بروزرسانی وضعیت‌های مختلف پشته‌ها.
 *
 * Invariant: rootStack و tabStack هرگز کاملاً خالی نمی‌شوند (حداقل ۱ عنصر دارند)
 * و subStacks هر تب هم حداقل کلید پایه‌ی همان تب را نگه می‌دارد. این کلاس این
 * invariant را رعایت می‌کند؛ اگر جایی خارج از این کلاس مستقیم روی rootStack/tabStack/
 * subStacks عملیات clear/remove انجام شود، این تضمین ممکن است نقض شود.
 */
class Navigator(val state: NavigationState) {

    /**
     * ناوبری به یک کلید مشخص.
     *
     * @param key کلید مقصد
     * @param isFullScreen اگر true باشد، صفحه بدون Bottom Bar و در پشته اصلی باز می‌شود.
     */
    fun navigate(key: NavKey, isFullScreen: Boolean? = null) {
        val fullScreen = resolveFullScreen(key, isFullScreen)

        when {
            // سناریو ۱: کلید ورودی یکی از تب‌های اصلی پایینی است.
            // اگر همان تب فعلی باشد، ساب‌استکش خالی می‌شود؛ در غیر این صورت به آن تب می‌رویم.
            key in state.tabKeys -> {
                if (key == state.currentTabKey) {
                    clearSubStack()
                } else {
                    goToTab(key)
                }
            }

            // سناریو ۲: صفحه تمام‌صفحه است یا کلاً خارج از سیستم تب‌ها قرار دارد (مثل Onboarding)
            fullScreen || isAtRootLevel() -> {
                goToRootKey(key)
            }

            // سناریو ۳: باز کردن یک صفحه معمولی درون ساب‌استک تب فعلی
            else -> {
                goToSubStackKey(key)
            }
        }
    }

    /**
     * مثل [navigate] ولی از انباشته شدن چند صفحه‌ی هم‌نوع روی هم جلوگیری می‌کند
     * (مثلاً اسکن بارکد وقتی همین الان در صفحه‌ی پروداکت هستیم).
     *
     * اگر بالاترین کلیدِ پشته‌ی هدف از همان نوعِ [key] باشد (مثلاً Product(۱) و Product(۲))،
     * به‌جای افزودن صفحه‌ی جدید، همان بالاترین صفحه با [key] جایگزین می‌شود؛ در غیر این صورت
     * دقیقاً مثل [navigate] رفتار می‌کند. نتیجه: با یک بار Back به صفحه‌ی قبلی برمی‌گردیم.
     *
     * کلیدهای تب به [navigate] واگذار می‌شوند و پشته‌ای که فقط یک عنصر دارد (کلید پایه)
     * هرگز جایگزین نمی‌شود تا invariant کلاس حفظ شود.
     *
     * @param isFullScreen همان معنای [navigate].
     */
    fun navigateSingleTop(key: NavKey, isFullScreen: Boolean? = null) {
        if (key in state.tabKeys) {
            navigate(key, isFullScreen)
            return
        }

        val targetStack = getTargetStack(resolveFullScreen(key, isFullScreen))
        val top = targetStack?.lastOrNull()

        if (targetStack != null && top != null && targetStack.size > 1 && top::class == key::class) {
            targetStack[targetStack.lastIndex] = key
        } else {
            navigate(key, isFullScreen)
        }
    }

    /**
     * مدیریت دکمه بازگشت به صورت سلسله‌مراتبی و هوشمند.
     *
     * ترتیب چک‌ها اهمیت حیاتی دارد: باید همیشه از "بالاترین لایه‌ی قابل‌مشاهده" شروع کنیم.
     * قبلاً این تابع فرض می‌کرد اگر currentTabKey != tabStartKey باشد، یعنی حتماً باید از
     * تب برگردیم — ولی این فرض وقتی غلط از آب درمی‌آمد که یک صفحه‌ی fullscreen (روی
     * rootStack) از داخل یک تبِ غیرِ پیش‌فرض باز شده باشد: در آن حالت currentTabKey هنوز
     * همان تب قبلی است، اما صفحه‌ی واقعاً نمایش داده‌شده روی rootStack قرار دارد. نتیجه این
     * بود که Back اول tabStack را (نامرئی) پاپ می‌کرد و صفحه عوض نمی‌شد، و Back دوم تازه
     * rootStack را پاپ می‌کرد ولی چون تب از قبل عوض شده بود، به تب اشتباهی برمی‌گشت.
     */
    fun goBack() {
        val currentSubStack = state.currentSubStack

        when {
            // ۱. اگر صفحه‌ی فعلی روی rootStack و خارج از دنیای تب‌هاست (fullscreen یا Onboarding)،
            // این بالاترین لایه‌ی قابل‌مشاهده است؛ باید همین‌جا یک قدم برگردیم، فارغ از وضعیت تب‌ها.
            isAtRootLevel() && state.rootStack.size > 1 -> {
                state.rootStack.removeLastOrNull()
            }

            // ۲. اگر داخل صفحات داخلیِ یک تب هستیم و جلوتر رفته‌ایم، یک صفحه به عقب برگرد
            currentSubStack != null && currentSubStack.size > 1 -> {
                currentSubStack.removeLastOrNull()
            }

            // ۳. اگر در لایه اصلی تب‌ها هستیم اما از تب شروع (مثلاً Profile) به تب دیگری (مثلاً Call) آمده‌ایم، به تب شروع برگرد.
            // طبق goToTab، وقتی currentTabKey != tabStartKey باشد، tabStack همیشه حداقل ۲ عنصر
            // دارد (tabStartKey در پایه + تب فعلی)، پس این removeLastOrNull هرگز tabStack را خالی نمی‌کند.
            state.currentTabKey != state.tabStartKey -> {
                state.tabStack.removeLastOrNull()
            }

            // ۴. اگر در پشته اصلی (خارج از تب‌ها مثل جزئیات تمام‌صفحه یا Onboarding) صفحه‌ای برای عقب رفتن وجود دارد
            state.rootStack.size > 1 -> {
                state.rootStack.removeLastOrNull()
            }

            // ۵. اگر هیچ‌کدام از شرایط بالا برقرار نبود، یعنی کاربر در صفحه اصلی و ابتدایی کل اپلیکیشن است
            else -> return
        }
    }

    /**
     * رفتن به یک مقصد و پاک کردن صفحات قبلی پشته تا یک مقصد مشخص (شبیه به popUpTo).
     * پشته‌ی هدف (ساب‌استک تب فعلی یا پشته ریشه) به‌صورت هوشمند انتخاب می‌شود.
     */
    fun navigateAndPopUpTo(
        key: NavKey,
        popUpToKey: NavKey?,
        inclusive: Boolean = false,
        isFullScreen: Boolean? = null,
    ) {
        val targetStack = getTargetStack(resolveFullScreen(key, isFullScreen)) ?: return

        if (popUpToKey == null) {
            // کل پشته را خالی کن
            targetStack.clear()
        } else {
            // مقصد را در پشته پیدا کن
            val index = targetStack.indexOf(popUpToKey)
            if (index != -1) {
                // صفحات اضافی بعد از آن (یا به همراه آن) را حذف کن
                val removeStartIndex = if (inclusive) index else index + 1
                if (removeStartIndex < targetStack.size) {
                    targetStack.subList(removeStartIndex, targetStack.size).clear()
                }
            }
        }

        // افزودن صفحه جدید به بالای پشته
        targetStack.add(key)
    }

    /**
     * جایگزین کردن آخرین صفحه پشته فعلی با صفحه جدید (پرکاربرد برای اسپلش به لاگین/مخفی کردن تاریخچه).
     *
     * @param isFullScreen همان معنای [navigate]: null یعنی از [FullScreenNavKey] بودنِ [key] پیروی کن.
     */
    fun navigateAndReplaceTop(key: NavKey, isFullScreen: Boolean? = null) {
        val targetStack = getTargetStack(resolveFullScreen(key, isFullScreen)) ?: return

        targetStack.apply {
            if (isNotEmpty()) {
                removeAt(lastIndex)
            }
            add(key)
        }
    }

    /**
     * پاک کردن تمام پشته‌ها و انتقال کاربر به صفحه‌ی لاگین (در هنگام اکسپایر شدن توکن)
     */

    fun resetTo(loginKey: NavKey) {
        state.subStacks.forEach { (tabKey, subStack) ->
            subStack.apply {
                clear()
                add(tabKey)
            }
        }
        state.tabStack.apply {
            clear()
            add(state.tabStartKey)
        }
        state.rootStack.clear()
        state.rootStack.add(loginKey)
    }

    /**
     * متد کمکی برای شروع جریان اصلی اپلیکیشن پس از اتمام Onboarding.
     */
    fun startApp(mainTabKey: NavKey) {
        state.rootStack.clear()
        state.rootStack.add(mainTabKey)
    }

    /** انتقال به یک صفحه مستقل روی پشته ریشه (خارج از تب‌ها). */
    private fun goToRootKey(key: NavKey) {
        state.rootStack.apply {
            remove(key)
            add(key)
        }
    }

    /** انتقال به یک تب دیگر در Bottom Navigation. */
    private fun goToTab(key: NavKey) {
        // اگر هنوز در پشته ریشه، تب‌ها فعال نشده‌اند، کلید تب شروع را اضافه کن
        if (isAtRootLevel()) {
            state.rootStack.add(state.tabStartKey)
        }

        state.tabStack.apply {
            if (key == state.tabStartKey) {
                clear()
            } else {
                remove(key)
            }
            add(key)
        }
    }

    /** رفتن به یک کلید معمولی درون ساب‌استک تب فعلی. */
    private fun goToSubStackKey(key: NavKey) {
        state.currentSubStack?.apply {
            remove(key)
            add(key)
        }
    }

    /** خالی کردن کل پشته‌ی تب فعلی به جز صفحه پایه آن تب. */
    private fun clearSubStack() {
        state.currentSubStack?.run {
            if (size > 1) subList(1, size).clear()
        }
    }

    /** آیا کاربر هنوز در پشته ریشه است و به سیستم تب‌ها وارد نشده (مثلاً در Onboarding)؟ */
    private fun isAtRootLevel(): Boolean =
        state.currentRootKey !in state.tabKeys && state.currentRootKey != state.tabStartKey

    /** override صریحِ فراخواننده اولویت دارد؛ در غیر این صورت کلیدهای [FullScreenNavKey] تمام‌صفحه‌اند. */
    private fun resolveFullScreen(key: NavKey, isFullScreen: Boolean?): Boolean =
        isFullScreen ?: (key is FullScreenNavKey)

    /** تابع کمکیِ داخلی برای بازگرداندن پشته‌ی فعال بر اساس موقعیت کاربر. */
    private fun getTargetStack(isFullScreen: Boolean): NavBackStack<NavKey>? {
        return if (isFullScreen || isAtRootLevel()) {
            state.rootStack
        } else {
            state.currentSubStack
        }
    }
}
