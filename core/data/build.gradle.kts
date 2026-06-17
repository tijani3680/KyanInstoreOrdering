plugins {
    alias(libs.plugins.tijani.android.library)
    alias(libs.plugins.tijani.android.library.jacoco)
    alias(libs.plugins.tijani.hilt)
    id("kotlinx-serialization")
}

android {
    namespace = "com.tijani.architecture.core.data"
    testOptions.unitTests.isIncludeAndroidResources = true
}

dependencies {
    api(projects.core.common)
    api(projects.core.database)
    api(projects.core.datastore)
    api(projects.core.network)

    implementation(projects.core.domain)

//    implementation(projects.core.analytics)
//    implementation(projects.core.notifications)
//
//    testImplementation(libs.kotlinx.coroutines.test)
//    testImplementation(libs.kotlinx.serialization.json)
//    testImplementation(projects.core.datastoreTest)
//    testImplementation(projects.core.testing)
}
