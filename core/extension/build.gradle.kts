plugins {
    alias(libs.plugins.m3u.android.library)
    alias(libs.plugins.m3u.hilt)
    alias(libs.plugins.org.jetbrains.kotlin.serialization)
}

android {
    namespace = "com.m3u.core.extension"
    buildFeatures {
        aidl = true
    }
}

dependencies {
    implementation(libs.m3u.extension.api)
    implementation(libs.m3u.extension.annotation)
    ksp(libs.m3u.extension.processor)
    implementation(project(":data"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)

    ksp(libs.androidx.hilt.compiler)

    // auto
    implementation(libs.auto.service.annotations)
    ksp(libs.auto.service.ksp)

    // wire
    implementation(libs.wire.runtime)
}
