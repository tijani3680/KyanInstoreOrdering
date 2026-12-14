plugins {
    alias(libs.plugins.tijani.android.feature.api)
}

android {
    namespace = "com.kyansoftco.instore.ordering.feature.customer.api"
}

dependencies{
    implementation(projects.feature.profile.api)

}
