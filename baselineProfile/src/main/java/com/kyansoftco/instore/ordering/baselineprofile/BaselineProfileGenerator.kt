package com.kyansoftco.instore.ordering.baselineprofile

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@LargeTest
class BaselineProfileGenerator {

    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun generate() {
        // ۱. دریافت پویای Package Name پکیج هدف (پشتیبانی کامل از Flavorها و Suffixها)
        val targetAppId = InstrumentationRegistry.getArguments().getString("targetAppId")
            ?: "com.kyansoftco.instore.ordering"

        rule.collect(
            packageName = targetAppId,
            includeInStartupProfile = true,
            maxIterations = 15 // تعداد اجرا برای دقت بیشتر در جمع‌آوری داده‌ها
        ) {
            // ۲. باز کردن برنامه
            pressHome()
            startActivityAndWait()

            // ۳. تعامل با بخش‌های حیاتی برنامه (Critical User Journeys)
            userJourneyScenario()
        }
    }
}

/**
 * شبیه‌سازی رفتارهای کاربر برای پیش‌کامپایل شدن کدهای پرکاربرد UI
 */
private fun MacrobenchmarkScope.userJourneyScenario() {
    // مثال ۱: منتظر ماندن برای لود شدن محتوا (مثلاً لود شدن لیست از شبکه)
    // device.wait(Until.hasObject(By.res("main_feed_list")), 5_000)

    // مثال ۲: اسکرول کردن در یک لیست (موجب بهینه‌سازی رندر شدن آیتم‌های LazyColumn در Compose می‌شود)
    /*
    val list = device.findObject(By.res("main_feed_list"))
    if (list != null) {
        list.setGestureMargin(device.displayWidth / 5)
        list.fling(Direction.DOWN)
        device.waitForIdle()
    }
    */

    // مثال ۳: کلیک روی یک دکمه یا تب اصلی برنامه
    /*
    val profileTab = device.findObject(By.text("پروفایل"))
    profileTab?.click()
    device.waitForIdle()
    */
}