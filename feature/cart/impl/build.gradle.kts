plugins {
    alias(libs.plugins.tijani.android.feature.impl)
    alias(libs.plugins.tijani.android.library.compose)
}

android {
    namespace = "com.kyansoftco.instore.ordering.feature.cart.impl"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.feature.cart.api)
    implementation(projects.feature.receipt.api)
    implementation(projects.feature.profile.api)
    implementation(libs.androidx.activity.compose)

    androidTestImplementation(libs.bundles.androidx.compose.ui.test)
}
