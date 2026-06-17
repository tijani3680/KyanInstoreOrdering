plugins {
    alias(libs.plugins.tijani.jvm.library)
    alias(libs.plugins.tijani.hilt)
}

dependencies {
    api(projects.core.model)
    implementation(projects.core.common)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.javax.inject)

    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
}
