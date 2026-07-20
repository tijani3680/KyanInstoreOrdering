import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType

class AndroidPlutoConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            // Access the version catalog to retrieve defined libraries
            val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

            // 1. Apply dependencies if the plugin is attached to an Application module
            pluginManager.withPlugin("com.android.application") {
                dependencies {
                    // Debug environment implementations
                    add("debugImplementation", libs.findLibrary("pluto").get())
                    add("debugImplementation", libs.findLibrary("pluto.core").get())
                    add("debugImplementation", libs.findLibrary("pluto.exceptions").get())

                    // Release environment implementations (No-Op stubs)
                    add("releaseImplementation", libs.findLibrary("pluto.noop").get())
                    add("releaseImplementation", libs.findLibrary("pluto.core.noop").get())
                    add("releaseImplementation", libs.findLibrary("pluto.exceptions.noop").get())
                }
            }

            // 2. Apply dependencies if the plugin is attached to a Library module
            pluginManager.withPlugin("com.android.library") {
                dependencies {
                    // Broadened the check to support full paths like :core:network or :core:database
                    val modulePath = path.lowercase()

                    // Dynamically inject the Pluto network plugin for network modules
                    if (modulePath.contains("network")) {
                        add("debugImplementation", libs.findLibrary("pluto.network").get())
                        add("releaseImplementation", libs.findLibrary("pluto.network.noop").get())
                    }

                    // Dynamically inject the Pluto Room database plugin for database modules
                    if (modulePath.contains("database")) {
                        add("debugImplementation", libs.findLibrary("pluto.rooms.db").get())
                        add("releaseImplementation", libs.findLibrary("pluto.rooms.db.noop").get())
                    }
                }
            }
        }
    }
}
