import com.android.build.api.variant.BuildConfigField
import java.io.StringReader
import java.util.Properties

plugins {
    alias(libs.plugins.tijani.android.library)
    alias(libs.plugins.tijani.android.library.jacoco)
    alias(libs.plugins.tijani.hilt)
    id("kotlinx-serialization")
}

android {
    buildFeatures {
        buildConfig = true
    }
    namespace = "com.tijani.architecture.core.network"
    testOptions.unitTests.isIncludeAndroidResources = true
}

dependencies {
    lintChecks(projects.lint)
    api(libs.kotlinx.datetime)
    api(projects.core.common)
    api(projects.core.model)

    implementation(libs.coil.kt)
    implementation(libs.coil.kt.svg)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.okhttp.logging)
    implementation(libs.retrofit.core)
    implementation(libs.retrofit.kotlin.serialization)

    testImplementation(libs.kotlinx.coroutines.test)
}

// ۱. خواندن کل فایل properties
val propertiesProvider = providers.fileContents(
    isolated.rootProject.projectDirectory.file("local.properties"),
).asText.map { text ->
    val props = Properties()
    props.load(StringReader(text))
    props
}

androidComponents {
    onVariants { variant ->
        // ۲. تشخیص نام فلاور (مثلا dev یا prod)
        val flavorName = variant.flavorName // خروجی: "dev" یا "prod"

        // ۳. انتخاب داینامیک متغیر بر اساس فلاور
        val backendUrl = propertiesProvider.map { props ->
            if (flavorName == "prod") {
                props["BACKEND_URL_PROD"]?.toString() ?: "https://api.production-fallback.com/"
            } else {
                props["BACKEND_URL_DEV"]?.toString() ?: "https://api.development-fallback.com/"
            }
        }

        // ۴. تزریق به BuildConfig ماژول نتورک

        variant.buildConfigFields?.apply {
            put(
                "BACKEND_URL",
                backendUrl.map { value ->
                    BuildConfigField(
                        type = "String", value = """"$value"""",
                        comment = "Backend URL for $flavorName",
                    )
                },
            )

        }

    }
}
