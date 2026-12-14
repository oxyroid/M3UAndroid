package com.m3u.buildlogic

import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

internal val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

internal val defaultAndroidKotlinOptIns: List<String> = listOf(
    "kotlinx.coroutines.ExperimentalCoroutinesApi",
    "androidx.compose.ui.ExperimentalComposeUiApi",
    "androidx.compose.foundation.ExperimentalFoundationApi",
    "androidx.compose.foundation.layout.ExperimentalLayoutApi",
    "androidx.compose.animation.ExperimentalSharedTransitionApi",
    "androidx.compose.material3.ExperimentalMaterial3Api",
    "androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi",
    "androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi",
    "com.google.accompanist.permissions.ExperimentalPermissionsApi",
)

internal fun Project.configureBuiltInAndroidKotlin() {
    extensions.configure<KotlinAndroidProjectExtension> {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
            freeCompilerArgs.add("-Xcontext-parameters")
            optIn.addAll(defaultAndroidKotlinOptIns)
        }
    }
}
