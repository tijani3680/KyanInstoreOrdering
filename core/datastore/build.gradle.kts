plugins {
    alias(libs.plugins.tijani.android.library)
    alias(libs.plugins.tijani.android.library.jacoco)
    alias(libs.plugins.tijani.hilt)
}

android {
    defaultConfig {
        consumerProguardFiles("consumer-rules.keep")
    }
    namespace = "com.tijani.architecture.core.datastore"
}

dependencies {
    api(libs.androidx.dataStore)
    api(projects.core.datastoreProto)
    api(projects.core.model)

    implementation(projects.core.common)
//
//    testImplementation(projects.core.datastoreTest)
//    testImplementation(libs.kotlinx.coroutines.test)
}
