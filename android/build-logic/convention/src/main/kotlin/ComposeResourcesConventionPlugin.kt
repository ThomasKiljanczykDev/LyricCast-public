import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import dev.thomas_kiljanczyk.lyriccast.buildlogic.library
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.ExtensionAware
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.compose.ComposeExtension
import org.jetbrains.compose.resources.ResourcesExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/** `composeResources` for a `lyriccast.kmp.library` module, each with its own `Res` class. */
class ComposeResourcesConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
            pluginManager.apply("org.jetbrains.compose")

            val resources = (extensions.getByType<ComposeExtension>() as ExtensionAware)
                .extensions.getByType<ResourcesExtension>()
            resources.publicResClass = true
            // Explicit, because the default derives from the module name and every feature module is `impl`.
            resources.packageOfResClass =
                "dev.thomas_kiljanczyk.lyriccast" + path.replace(":", ".").replace("-", "") + ".resources"

            extensions.configure<KotlinMultiplatformExtension> {
                // Without it the AAR packages no assets and the build still passes.
                (this as ExtensionAware).extensions.configure<KotlinMultiplatformAndroidLibraryTarget> {
                    androidResources.enable = true
                }
                sourceSets.getByName("commonMain").dependencies {
                    // api: the generated Res class exposes these types to dependent modules.
                    api(library("compose-components-resources"))
                    implementation(library("compose-runtime"))
                }
            }
        }
    }
}
