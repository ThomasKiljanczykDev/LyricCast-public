import dev.thomas_kiljanczyk.lyriccast.buildlogic.library
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/** `feature/<name>/impl`: `lyriccast.kmp.compose` and Metro with the dependencies every feature shares. */
class KmpFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("lyriccast.kmp.compose")
                apply("lyriccast.metro")
            }

            extensions.configure<KotlinMultiplatformExtension> {
                sourceSets.getByName("commonMain").dependencies {
                    implementation(project(":core:common"))
                    implementation(project(":core:designsystem"))
                    implementation(project(":core:navigation"))
                    implementation(project(":core:ui"))

                    implementation(library("compose-material-iconsExtended"))
                    implementation(library("compose-material3-adaptive-navigation-suite"))
                    implementation(library("jetbrains-lifecycle-viewmodel-compose"))
                    implementation(library("jetbrains-lifecycle-runtime-compose"))
                    implementation(library("metrox-viewmodel"))
                    implementation(library("metrox-viewmodel-compose"))
                    implementation(library("androidx-navigation3-runtime"))
                    implementation(library("kotlinx-serialization-json"))
                }
            }
        }
    }
}
