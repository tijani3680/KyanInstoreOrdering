plugins {
    alias(libs.plugins.tijani.android.feature.impl)
    alias(libs.plugins.tijani.android.library.compose)
}

android {
    namespace = "com.kyansoftco.instore.ordering.feature.profile.orderdetail.impl"
}

dependencies {
    implementation(projects.core.domain)
    androidTestImplementation(libs.bundles.androidx.compose.ui.test)
}
