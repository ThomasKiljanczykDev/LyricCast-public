import com.android.build.api.dsl.LibraryExtension
import dev.thomas_kiljanczyk.lyriccast.buildlogic.applyLintPolicy
import dev.thomas_kiljanczyk.lyriccast.buildlogic.configureAndroid
import dev.thomas_kiljanczyk.lyriccast.buildlogic.configureDesugaring
import dev.thomas_kiljanczyk.lyriccast.buildlogic.configureDetekt
import dev.thomas_kiljanczyk.lyriccast.buildlogic.library
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType

class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.library")
            configureDetekt()

            extensions.configure<LibraryExtension> {
                configureAndroid()
                lint { applyLintPolicy() }

                buildTypes {
                    release {
                        proguardFiles(
                            getDefaultProguardFile("proguard-android-optimize.txt"),
                            "proguard-rules.pro"
                        )
                    }
                }
            }

            tasks.withType<Test> {
                failOnNoDiscoveredTests.set(false)
            }

            configureDesugaring()

            // Material 3 dynamic colors need AppCompat resources at test time
            dependencies {
                "testImplementation"(library("android-material"))
                "testImplementation"(library("androidx-appcompat"))
                "androidTestImplementation"(library("android-material"))
                "androidTestImplementation"(library("androidx-appcompat"))
                "androidTestImplementation"(library("androidx-test-runner"))
            }
        }
    }
}
