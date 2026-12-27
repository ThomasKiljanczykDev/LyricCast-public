import com.android.build.api.dsl.TestExtension
import dev.thomas_kiljanczyk.lyriccast.buildlogic.applyLintPolicy
import dev.thomas_kiljanczyk.lyriccast.buildlogic.configureDetekt
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * Convention plugin for modules that apply no other `lyriccast.*` plugin
 * but still need the quality gates.
 */
class KotlinQualityConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            configureDetekt()
            pluginManager.withPlugin("com.android.test") {
                extensions.configure<TestExtension> { lint { applyLintPolicy() } }
            }
        }
    }
}
