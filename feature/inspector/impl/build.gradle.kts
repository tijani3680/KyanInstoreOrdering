plugins {
    alias(libs.plugins.tijani.android.feature.impl)
    alias(libs.plugins.tijani.android.library.compose)
    id("kotlinx-serialization")

}

android {
    namespace = "com.kyansoftco.instore.ordering.feature.inspector.impl"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.feature.inspector.api)
    api(libs.kotlinx.serialization.json)


    androidTestImplementation(libs.bundles.androidx.compose.ui.test)
}
