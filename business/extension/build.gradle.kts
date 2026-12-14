plugins {
    alias(libs.plugins.m3u.android.library)
    alias(libs.plugins.m3u.hilt)
    id("kotlin-parcelize")
}

android {
    namespace = "com.m3u.business.extension"
    packaging {
        resources.excludes += "META-INF/**"
    }
}

dependencies {
    implementation(project(":core"))
    implementation(project(":core:common"))
    implementation(project(":core:model"))
    implementation(project(":extension:api"))
    implementation(project(":extension:runtime"))
    implementation(project(":extension:host"))
    implementation(project(":data"))

    implementation(libs.androidx.core.ktx)

    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)

    implementation(libs.androidx.hilt.navigation.compose)
}
