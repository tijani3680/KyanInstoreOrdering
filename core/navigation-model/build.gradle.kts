plugins {
    alias(libs.plugins.tijani.jvm.library)
    id("kotlinx-serialization")
}

dependencies {
    implementation(libs.kotlinx.serialization.json)
    implementation(projects.core.model)

}
