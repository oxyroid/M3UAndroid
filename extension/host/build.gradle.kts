plugins {
    alias(libs.plugins.m3u.android.library)
    alias(libs.plugins.m3u.hilt)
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
