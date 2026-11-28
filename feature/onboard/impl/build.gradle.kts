plugins {
    alias(libs.plugins.tijani.android.feature.impl)
    alias(libs.plugins.tijani.android.library.compose)
}

android {
    namespace = "com.kyansoftco.instore.ordering.feature.onboard.impl"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.feature.onboard.api)

    androidTestImplementation(libs.bundles.androidx.compose.ui.test)
}
