import com.android.build.api.dsl.ApplicationExtension
import dev.thomas_kiljanczyk.lyriccast.buildlogic.configureCompose
import dev.thomas_kiljanczyk.lyriccast.buildlogic.library
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType

class AndroidApplicationComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("lyriccast.android.application")
            configureCompose(extensions.getByType<ApplicationExtension>())

            dependencies {
                "implementation"(library("androidx.compose.material3"))
                "implementation"(library("androidx.compose.material.iconsExtended"))
                "implementation"(library("androidx.compose.material3.adaptive.navigation.suite"))
                "implementation"(library("androidx.compose.activity"))
                "implementation"(library("androidx.compose.viewmodel"))
                "implementation"(library("androidx.compose.navigation"))
                "debugImplementation"(library("androidx.compose.ui.test.manifest"))
                "androidTestImplementation"(library("androidx.compose.ui.test.junit4"))
            }
        }
    }
}
