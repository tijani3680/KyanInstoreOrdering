import com.android.build.api.variant.BuildConfigField
import java.io.StringReader
import java.util.Properties

plugins {
    alias(libs.plugins.tijani.android.library)
    alias(libs.plugins.tijani.android.library.jacoco)
    alias(libs.plugins.tijani.hilt)
    id("kotlinx-serialization")
    alias(libs.plugins.tijani.android.pluto)

}

android {
    buildFeatures {
        buildConfig = true
    }
    namespace = "com.kyansoftco.instore.ordering.core.network"
    testOptions.unitTests.isIncludeAndroidResources = true
    defaultConfig{
        consumerProguardFiles("src/main/keepRules/rules.keep")
    }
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

// 1. Read local.properties once
val propertiesProvider = providers.fileContents(
    isolated.rootProject.projectDirectory.file("local.properties"),
).asText.map { text ->
    Properties().apply {
        load(StringReader(text))
    }
}

androidComponents {
    onVariants { variant ->
        val isDev = variant.flavorName == "dev"
        // 2. Resolve the backend URL based on the current flavor
        val backendUrl = propertiesProvider.map { properties ->
            when (variant.flavorName) {
                "prod" -> properties.getProperty(
                    "BACKEND_URL_PROD",
                    "https://api.production-fallback.com/",
                )

                else -> properties.getProperty(
                    "BACKEND_URL_DEV",
                    "https://api.development-fallback.com/",
                )
            }
        }

        // 3. Inject the selected backend URL into BuildConfig

        variant.buildConfigFields?.putAll(
            mapOf(
                "BACKEND_URL" to BuildConfigField(
                    type = "String",
                    value = "\"${backendUrl.get()}\"",
                    comment = "Backend URL for ${variant.flavorName}",
                ),
                "TIMEOUT_SECONDS" to BuildConfigField(
                    type = "int",
                    value = if (isDev) "30" else "10",
                    comment = null,
                ),
            ),
        )

    }
}
