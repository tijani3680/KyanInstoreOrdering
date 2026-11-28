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

    implementation(projects.core.domain)
}
