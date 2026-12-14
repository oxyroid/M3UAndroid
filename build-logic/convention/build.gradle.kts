import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    `kotlin-dsl`
}

group = "com.m3u.buildlogic"
version = "1.0.0"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.gradlePlugin)
    compileOnly(libs.ksp.gradlePlugin)
    compileOnly(libs.hilt.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "m3u.android.application"
            implementationClass = "M3uAndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = "m3u.android.library"
            implementationClass = "M3uAndroidLibraryConventionPlugin"
        }
        register("androidCompose") {
            id = "m3u.android.compose"
            implementationClass = "M3uAndroidComposeConventionPlugin"
        }
        register("hilt") {
            id = "m3u.hilt"
            implementationClass = "M3uHiltConventionPlugin"
        }
        register("jvmLibrary") {
            id = "m3u.jvm.library"
            implementationClass = "M3uJvmLibraryConventionPlugin"
        }
        register("kmpLibrary") {
            id = "m3u.kmp.library"
            implementationClass = "M3uKmpLibraryConventionPlugin"
        }
    }
}
