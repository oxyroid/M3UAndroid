plugins {
    alias(libs.plugins.m3u.android.library)
    alias(libs.plugins.m3u.hilt)
}

android {
    namespace = "com.m3u.business.favorite"
    packaging {
        resources.excludes += "META-INF/**"
    }
}

dependencies {
    implementation(project(":core"))
    implementation(project(":data"))

    implementation(libs.androidx.core.ktx)

    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)

    implementation(libs.androidx.hilt.navigation.compose)
}
