
import com.kyansoftco.instore.ordering.configureGraphTasks
import com.kyansoftco.instore.ordering.configureSpotlessForRootProject
import javax.inject.Inject
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.configuration.BuildFeatures

abstract class RootPlugin : Plugin<Project> {
    @get:Inject abstract val buildFeatures: BuildFeatures

    override fun apply(target: Project) {
        require(target.path == ":")
        if (!buildFeatures.isIsolatedProjectsEnabled()) {
            target.subprojects { configureGraphTasks() }
        }
        target.configureSpotlessForRootProject()
    }
}

private fun BuildFeatures.isIsolatedProjectsEnabled(): Boolean = isolatedProjects.active.getOrElse(false)
