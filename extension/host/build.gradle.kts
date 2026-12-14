plugins {
    alias(libs.plugins.m3u.android.library)
}

android {
    namespace = "com.m3u.extension.host"
}

dependencies {
    api(project(":extension:api"))
    api(project(":extension:runtime"))
    implementation(project(":core:common"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.kotlinx.coroutines.core)
}
