plugins {
    alias(libs.plugins.m3u.kmp.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":extension:api"))
            api(project(":core:common"))
            implementation(libs.kotlinx.coroutines.core)
        }
        jvmTest.dependencies {
            implementation(libs.junit)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
