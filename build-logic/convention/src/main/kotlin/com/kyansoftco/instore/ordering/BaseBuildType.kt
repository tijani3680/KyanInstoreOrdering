
package com.kyansoftco.instore.ordering

/**
 * This is shared between :app and :benchmarks module to provide configurations type safety.
 */
enum class BaseBuildType(val applicationIdSuffix: String? = null) {
    DEBUG(".debug"),
    RELEASE,
}
