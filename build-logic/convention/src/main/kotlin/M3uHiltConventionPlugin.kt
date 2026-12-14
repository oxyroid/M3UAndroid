import com.m3u.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class M3uHiltConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.google.dagger.hilt.android")
            pluginManager.apply("com.google.devtools.ksp")

            val kotlinVersion = libs.findVersion("kotlin").get().requiredVersion
            configurations
                .matching { it.name.startsWith("hiltAnnotationProcessor") }
                .configureEach {
                    resolutionStrategy.force("org.jetbrains.kotlin:kotlin-metadata-jvm:$kotlinVersion")
                }

            dependencies {
                add("implementation", libs.findLibrary("google-dagger-hilt").get())
                add("ksp", libs.findLibrary("google-dagger-hilt-compiler").get())
            }
        }
    }
}
