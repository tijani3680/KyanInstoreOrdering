import com.kyansoftco.instore.ordering.BaseBuildType
import java.io.File
import java.util.Properties

plugins {
    alias(libs.plugins.tijani.android.application)
    alias(libs.plugins.tijani.android.application.compose)
    alias(libs.plugins.tijani.android.application.flavors)
    alias(libs.plugins.tijani.android.application.jacoco)
    alias(libs.plugins.tijani.hilt)
    alias(libs.plugins.baselineprofile)
    alias(libs.plugins.roborazzi)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.tijani.android.pluto)
    alias(libs.plugins.tijani.android.leakcanary)
}

// 1. Read the local.properties file.
val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
    localProperties.load(localPropertiesFile.inputStream())
}

android {
    buildFeatures {
        buildConfig = true
    }
    defaultConfig {
        applicationId = "com.kyansoftco.instore.ordering"
        versionCode = 1
        versionName = "1.0.0" // X.Y.Z; X = Major, Y = minor, Z = Patch level
    }

    // 2. Define the Release signing configuration dynamically.
    signingConfigs {
        create("release") {
            val storeFilePath = System.getenv("RELEASE_STORE_FILE")
                ?: localProperties.getProperty("RELEASE_STORE_FILE")

            val storeFileObj = storeFilePath?.let { File(it) }

            if (storeFileObj != null && storeFileObj.exists()) {
                storeFile = storeFileObj
                storePassword = System.getenv("RELEASE_STORE_PASSWORD")
                    ?: localProperties.getProperty("RELEASE_STORE_PASSWORD")
                keyAlias = System.getenv("RELEASE_KEY_ALIAS")
                    ?: localProperties.getProperty("RELEASE_KEY_ALIAS")
                keyPassword = System.getenv("RELEASE_KEY_PASSWORD")
                    ?: localProperties.getProperty("RELEASE_KEY_PASSWORD")
            } else {
                // Fallback keystore for developers who clone the project or don't have access to the primary keystore.
                val debugConfig = signingConfigs.getByName("debug")
                storeFile = debugConfig.storeFile
                storePassword = debugConfig.storePassword
                keyAlias = debugConfig.keyAlias
                keyPassword = debugConfig.keyPassword
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = BaseBuildType.DEBUG.applicationIdSuffix
        }
        release {
            isMinifyEnabled = providers.gradleProperty("minifyWithR8")
                .map(String::toBooleanStrict).getOrElse(true)
            applicationIdSuffix = BaseBuildType.RELEASE.applicationIdSuffix
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "src/main/keepRules/rules.keep",
            )

            signingConfig = signingConfigs.getByName("release")
        }
    }

    packaging {
        resources {
            // Tell Gradle to exclude the AL2.0 and LGPL2.1 license files when packaging the APK.
            excludes.add("/META-INF/{AL2.0,LGPL2.1}")
        }
    }

    testOptions.unitTests.isIncludeAndroidResources = true
    namespace = "com.kyansoftco.instore.ordering"
}

dependencies {
    implementation(projects.feature.inspector.api)
    implementation(projects.feature.inspector.impl)

    implementation(projects.feature.login.api)
    implementation(projects.feature.login.impl)

    implementation(projects.feature.profile.api)
    implementation(projects.feature.profile.impl)
    implementation(projects.feature.profile.orderdetail.impl)

    implementation(projects.feature.cart.api)
    implementation(projects.feature.cart.impl)

    implementation(projects.feature.customer.api)
    implementation(projects.feature.customer.impl)

    implementation(projects.feature.receipt.api)
    implementation(projects.feature.receipt.impl)

    implementation(projects.core.common)
    implementation(projects.core.ui)
    implementation(projects.core.designsystem)
    implementation(projects.core.data)
    implementation(projects.core.hardware.scanner)
    implementation(projects.core.domain)
    implementation(projects.core.model)

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.compose.material3.adaptive)
    implementation(libs.androidx.compose.material3.adaptive.layout)
    implementation(libs.androidx.compose.material3.adaptive.navigation)
    implementation(libs.androidx.compose.material3.adaptive.navigation3)
    implementation(libs.androidx.compose.material3.windowSizeClass)
    implementation(libs.androidx.compose.runtime.tracing)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtimeCompose)
    implementation(libs.androidx.lifecycle.viewModel.navigation3)
    implementation(libs.androidx.profileinstaller)
    implementation(libs.androidx.tracing.ktx)
    implementation(libs.androidx.window.core)
    implementation(libs.kotlinx.coroutines.guava)
    implementation(libs.coil.kt)
    implementation(libs.kotlinx.serialization.json)

    ksp(libs.hilt.compiler)

    debugImplementation(libs.androidx.compose.ui.testManifest)

    kspTest(libs.hilt.compiler)

    testImplementation(libs.hilt.android.testing)
    testImplementation(libs.kotlin.test)

    testDevImplementation(libs.androidx.navigation.testing)
    testDevImplementation(libs.robolectric)
    testDevImplementation(libs.roborazzi)
    androidTestImplementation(libs.androidx.test.espresso.core)
    androidTestImplementation(libs.androidx.compose.ui.test)
    androidTestImplementation(libs.hilt.android.testing)
    androidTestImplementation(libs.kotlin.test)

    baselineProfile(projects.baselineprofile)
}

baselineProfile {
    automaticGenerationDuringBuild = false
    dexLayoutOptimization = true
}

dependencyGuard {
    configuration("prodReleaseRuntimeClasspath")
}
