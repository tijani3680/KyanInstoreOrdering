plugins {
    alias(libs.plugins.tijani.android.library)
    alias(libs.plugins.tijani.android.library.compose)
    alias(libs.plugins.tijani.android.library.jacoco)
    alias(libs.plugins.tijani.hilt)
}

android {
    namespace = "com.kyansoftco.instore.ordering.core.hardware.scanner"
    testOptions.unitTests.isIncludeAndroidResources = true
    defaultConfig {
        consumerProguardFiles("src/main/keepRules/rules.keep")
    }
}

dependencies {
    /// PDA PM85
    implementation(files("libs/device.sdk.jar"))

    /// KIOSK PRICE CHECKER ZCS
    implementation(files("libs/SmartPos_1.9.4_R250117.jar"))

    /// PDA DATA_LOGIC
    implementation(libs.datalogic.android.sdk)

    api(projects.core.common)
    api(projects.core.model)

    // CameraX core dependencies
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)

    // Google ML Kit Barcode Scanning
    implementation(libs.barcode.scanning)
}
