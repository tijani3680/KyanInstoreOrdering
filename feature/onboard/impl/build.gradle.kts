plugins {
    alias(libs.plugins.tijani.android.feature.impl)
    alias(libs.plugins.tijani.android.library.compose)
}

android {
    namespace = "com.tijani.architecture.feature.onboard.impl"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.feature.onboard.api)
    //// TODO( Add other feature API dependencies here if navigation to those features is needed)


//    testImplementation(projects.core.testing)

    androidTestImplementation(libs.bundles.androidx.compose.ui.test)
//    androidTestImplementation(projects.core.testing)
}
