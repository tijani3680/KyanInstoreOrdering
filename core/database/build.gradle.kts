plugins {
    alias(libs.plugins.tijani.android.library)
    alias(libs.plugins.tijani.android.library.jacoco)
    alias(libs.plugins.tijani.android.room)
    alias(libs.plugins.tijani.hilt)
    alias(libs.plugins.tijani.android.pluto)
}

android {
    namespace = "com.kyansoftco.instore.ordering.core.database"
    defaultConfig{
        consumerProguardFiles("src/main/keepRules/rules.keep")
    }
}

dependencies {
    api(projects.core.model)

    implementation(libs.kotlinx.datetime)

    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.kotlinx.coroutines.test)
}
