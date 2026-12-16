plugins {
    alias(libs.plugins.tijani.android.feature.impl)
    alias(libs.plugins.tijani.android.library.compose)
}

android {
    namespace = "com.kyansoftco.instore.ordering.feature.profile.impl"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.feature.profile.api)
    implementation(projects.feature.profile.orderdetail.impl)
    implementation(projects.feature.customer.api)
    implementation(projects.feature.cart.api)
    implementation(projects.feature.login.api)
    implementation(libs.androidx.activity.compose)

    androidTestImplementation(libs.bundles.androidx.compose.ui.test)
}
