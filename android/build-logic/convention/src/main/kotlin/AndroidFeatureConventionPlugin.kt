import com.android.build.api.dsl.LibraryExtension
import dev.thomas_kiljanczyk.lyriccast.buildlogic.library
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("lyriccast.android.library")
                apply("lyriccast.compose.library")
                apply("lyriccast.android.hilt")
            }

            extensions.configure<LibraryExtension> {
                defaultConfig {
                    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                }
            }

            dependencies {
                "implementation"(project(":core:designsystem"))
                "implementation"(project(":core:ui"))

                "implementation"(library("androidx.compose.material3"))
                "implementation"(library("androidx.compose.material.iconsExtended"))
                "implementation"(
                    library("androidx.compose.material3.adaptive.navigation.suite")
                )
                "implementation"(library("androidx.compose.viewmodel"))
                "implementation"(library("androidx.compose.hilt"))
                "implementation"(library("androidx.compose.hilt.lifecycle"))
                "implementation"(library("androidx.compose.navigation"))
                "implementation"(library("kotlinx.collections.immutable"))
                "implementation"(library("kotlinx.serialization.json"))

                "testImplementation"(library("junit"))
                "testImplementation"(library("google.truth"))
            }
        }
    }
}
