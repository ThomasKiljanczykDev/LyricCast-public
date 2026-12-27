import dev.thomas_kiljanczyk.lyriccast.buildlogic.library
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Compose Multiplatform UI module: `lyriccast.kmp.library` with `composeResources`.
 * Use the JetBrains coordinates in `commonMain`; the Android variants resolve to the androidx artifacts.
 */
class KmpComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("lyriccast.kmp.library")
                apply("lyriccast.compose.resources")
            }

            extensions.configure<KotlinMultiplatformExtension> {
                sourceSets.getByName("commonMain").dependencies {
                    implementation(library("compose-ui"))
                    implementation(library("compose-foundation"))
                    implementation(library("compose-material3"))
                    implementation(library("compose-ui-tooling-preview"))
                    implementation(library("kotlinx-collections-immutable"))
                }
            }
        }
    }
}
