plugins {
    alias(libs.plugins.tijani.android.library)
    alias(libs.plugins.tijani.android.library.compose)
    alias(libs.plugins.tijani.android.library.jacoco)
}

android {
    buildFeatures {
        buildConfig = true
    }
    namespace = "com.kyansoftco.instore.ordering.core.ui"
    defaultConfig{
        consumerProguardFiles("src/main/keepRules/rules.keep")
    }
}

dependencies {
    api(libs.androidx.metrics)
    api(projects.core.designsystem)
    api(projects.core.model)

    implementation(libs.androidx.browser)
    implementation(libs.coil.kt)
    implementation(libs.coil.kt.compose)
    implementation(libs.androidx.lifecycle.runtimeCompose)
    implementation(libs.androidx.lifecycle.viewModel.navigation3)

    androidTestImplementation(libs.bundles.androidx.compose.ui.test)
}
