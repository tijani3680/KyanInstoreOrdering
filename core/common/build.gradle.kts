plugins {
    alias(libs.plugins.tijani.jvm.library)
    alias(libs.plugins.tijani.hilt)
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
}
