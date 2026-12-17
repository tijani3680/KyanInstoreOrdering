plugins {
    alias(libs.plugins.tijani.android.library)
    alias(libs.plugins.tijani.android.library.jacoco)
    alias(libs.plugins.tijani.hilt)
    id("kotlinx-serialization")
}

android {
    namespace = "com.kyansoftco.instore.ordering.core.data"
    testOptions.unitTests.isIncludeAndroidResources = true
    defaultConfig{
        consumerProguardFiles("src/main/keepRules/rules.keep")
    }
}

dependencies {
    api(projects.core.common)
    api(projects.core.database)
    api(projects.core.datastore)
    api(projects.core.network)
    api(projects.core.hardware.scanner)

    implementation(projects.core.domain)
    implementation(libs.androidx.paging.common)
    implementation(libs.androidx.paging.runtime)


    // CameraX core dependencies
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)

    // Google ML Kit Barcode Scanning
    implementation(libs.barcode.scanning)

    testImplementation(libs.junit)
    testImplementation(libs.truth)
}
