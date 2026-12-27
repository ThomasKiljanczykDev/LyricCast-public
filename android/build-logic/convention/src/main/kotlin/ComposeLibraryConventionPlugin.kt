import com.android.build.api.dsl.LibraryExtension
import dev.thomas_kiljanczyk.lyriccast.buildlogic.configureCompose
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.getByType

class ComposeLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.configureCompose(target.extensions.getByType<LibraryExtension>())
    }
}
