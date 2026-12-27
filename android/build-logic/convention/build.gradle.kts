/*
 * Convention plugins for LyricCast modules
 */

plugins {
    `kotlin-dsl`
}

group = "dev.thomas_kiljanczyk.lyriccast.buildlogic"

kotlin {
    jvmToolchain(17)
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.ksp.gradlePlugin)
    compileOnly(libs.compose.gradlePlugin)
    compileOnly(libs.compose.multiplatform.gradlePlugin)
    compileOnly(libs.detekt.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "lyriccast.android.application"
            implementationClass = "AndroidApplicationConventionPlugin"
        }
        register("androidApplicationCompose") {
            id = "lyriccast.android.application.compose"
            implementationClass = "AndroidApplicationComposeConventionPlugin"
        }
        register("androidLibrary") {
            id = "lyriccast.android.library"
            implementationClass = "AndroidLibraryConventionPlugin"
        }
        register("kmpLibrary") {
            id = "lyriccast.kmp.library"
            implementationClass = "KmpLibraryConventionPlugin"
        }
        register("composeResources") {
            id = "lyriccast.compose.resources"
            implementationClass = "ComposeResourcesConventionPlugin"
        }
        register("kmpCompose") {
            id = "lyriccast.kmp.compose"
            implementationClass = "KmpComposeConventionPlugin"
        }
        register("kmpFeature") {
            id = "lyriccast.kmp.feature"
            implementationClass = "KmpFeatureConventionPlugin"
        }
        register("metro") {
            id = "lyriccast.metro"
            implementationClass = "MetroConventionPlugin"
        }
        register("kotlinQuality") {
            id = "lyriccast.kotlin.quality"
            implementationClass = "KotlinQualityConventionPlugin"
        }
        register("composeLibrary") {
            id = "lyriccast.compose.library"
            implementationClass = "ComposeLibraryConventionPlugin"
        }
    }
}
