package com.kyansoftco.instore.ordering

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.ApplicationProductFlavor
import com.android.build.api.dsl.CommonExtension
import com.android.build.api.dsl.ProductFlavor
import org.gradle.kotlin.dsl.invoke

@Suppress("EnumEntryName")
enum class FlavorDimension {
    contentType,
}

// purposes, or from a production backend server which supplies up-to-date, real content.
// These two product flavors reflect this behaviour.
@Suppress("EnumEntryName")
enum class BaseFlavor(val dimension: FlavorDimension, val applicationIdSuffix: String? = null) {
    dev(FlavorDimension.contentType, applicationIdSuffix = ".dev"),
    prod(FlavorDimension.contentType),
}

fun configureFlavors(
    commonExtension: CommonExtension,
    flavorConfigurationBlock: ProductFlavor.(flavor: BaseFlavor) -> Unit = {},
) {
    commonExtension.apply {
        FlavorDimension.entries.forEach { flavorDimension ->
            flavorDimensions += flavorDimension.name
        }

        productFlavors {
            BaseFlavor.entries.forEach { baseFlawor ->
                register(baseFlawor.name) {
                    dimension = baseFlawor.dimension.name
                    flavorConfigurationBlock(this, baseFlawor)
                    if (commonExtension is ApplicationExtension && this is ApplicationProductFlavor) {
                        if (baseFlawor.applicationIdSuffix != null) {
                            applicationIdSuffix = baseFlawor.applicationIdSuffix
                        }
                    }
                }
            }
        }
    }
}
