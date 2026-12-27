import com.android.build.api.dsl.ApplicationExtension
import dev.thomas_kiljanczyk.lyriccast.buildlogic.TARGET_SDK
import dev.thomas_kiljanczyk.lyriccast.buildlogic.applyLintPolicy
import dev.thomas_kiljanczyk.lyriccast.buildlogic.configureAndroid
import dev.thomas_kiljanczyk.lyriccast.buildlogic.configureDesugaring
import dev.thomas_kiljanczyk.lyriccast.buildlogic.configureDetekt
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.application")
            configureDetekt()

            extensions.configure<ApplicationExtension> {
                configureAndroid()
                lint { applyLintPolicy() }

                defaultConfig {
                    targetSdk = TARGET_SDK
                }

                buildTypes {
                    release {
                        isMinifyEnabled = true
                        isShrinkResources = true
                        proguardFiles(
                            getDefaultProguardFile("proguard-android-optimize.txt"),
                            "proguard-rules.pro"
                        )
                    }
                }

                testOptions {
                    animationsDisabled = true
                }
            }

            configureDesugaring()
        }
    }
}
