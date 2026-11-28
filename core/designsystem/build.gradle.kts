
plugins {
    alias(libs.plugins.tijani.android.library)
    alias(libs.plugins.tijani.android.library.compose)
    alias(libs.plugins.tijani.android.library.jacoco)
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "com.kyansoftco.instore.ordering.core.designsystem"
    testOptions.unitTests.isIncludeAndroidResources = true
    defaultConfig{
        consumerProguardFiles("src/main/keepRules/rules.keep")
    }
}

dependencies {
    lintPublish(projects.lint)

    api(libs.androidx.compose.foundation)
    api(libs.androidx.compose.foundation.layout)
    api(libs.androidx.compose.material.iconsExtended)
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.material3.adaptive)
    api(libs.androidx.compose.material3.navigationSuite)
    api(libs.androidx.compose.runtime)
    api(libs.androidx.compose.ui.util)

    implementation(libs.coil.kt.compose)

    testImplementation(libs.androidx.compose.ui.test)
    testImplementation(libs.androidx.compose.ui.testManifest)

    testImplementation(libs.hilt.android.testing)
    testImplementation(libs.robolectric)
}
