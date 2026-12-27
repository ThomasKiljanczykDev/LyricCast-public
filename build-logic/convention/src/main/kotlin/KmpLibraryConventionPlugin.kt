import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import com.android.build.api.dsl.Lint
import dev.detekt.gradle.extensions.DetektExtension
import dev.thomas_kiljanczyk.lyriccast.buildlogic.MIN_SDK
import dev.thomas_kiljanczyk.lyriccast.buildlogic.applyLintPolicy
import dev.thomas_kiljanczyk.lyriccast.buildlogic.configureDetekt
import dev.thomas_kiljanczyk.lyriccast.buildlogic.library
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.ExtensionAware
import org.gradle.api.tasks.testing.AbstractTestTask
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Kotlin Multiplatform library for Android and the JVM.
 * `src/jvmSharedMain` and `src/jvmSharedTest` hold code that uses the JDK, which both targets compile.
 */
class KmpLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("org.jetbrains.kotlin.multiplatform")
                apply("com.android.kotlin.multiplatform.library")
                apply("com.android.lint")
            }

            configureDetekt()
            // The detekt plugin's default sources are only src/main and src/test.
            extensions.configure<DetektExtension> { source.setFrom(file("src")) }
            extensions.configure<Lint> { applyLintPolicy() }
            // The Android lint pass already covers commonMain.
            tasks.matching { it.name.matches(JVM_LINT_TASKS) }.configureEach { enabled = false }

            extensions.configure<KotlinMultiplatformExtension> {
                (this as ExtensionAware).extensions.configure<KotlinMultiplatformAndroidLibraryTarget> {
                    namespace = defaultNamespace()
                    compileSdk {
                        version = release(37) { minorApiLevel = 1 }
                    }
                    minSdk = MIN_SDK
                    lint { applyLintPolicy() }
                    withHostTest {
                        isIncludeAndroidResources = true
                        isReturnDefaultValues = true
                    }
                    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
                }
                jvm {
                    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
                }

                sourceSets.configureEach {
                    when (name) {
                        "androidMain", "jvmMain" -> kotlin.srcDir("src/jvmSharedMain/kotlin")
                        "androidHostTest", "jvmTest" -> {
                            kotlin.srcDir("src/jvmSharedTest/kotlin")
                            resources.srcDir("src/jvmSharedTest/resources")
                        }
                    }
                }
                sourceSets.getByName("commonTest").dependencies {
                    implementation(library("kotlin-test"))
                    implementation(library("kotlinx-coroutines-test"))
                }
            }

            tasks.withType<AbstractTestTask>().configureEach {
                failOnNoDiscoveredTests.set(false)
            }
            // KMP modules have no `test` task, so `./gradlew test` would skip them.
            tasks.register("test") {
                group = "verification"
                description = "Runs the JVM and Android host tests."
                dependsOn("jvmTest", "testAndroidHostTest")
            }
        }
    }

    private fun Project.defaultNamespace(): String =
        "dev.thomas_kiljanczyk.lyriccast" + path.replace(":", ".").replace("-", "")

    private companion object {
        val JVM_LINT_TASKS =
            Regex("(lint|lintAnalyze|lintReport)Jvm(Main|Test)?|generateJvm(Main|Test)?Lint(Report)?Model")
    }
}
