plugins {
    alias(libs.plugins.m3u.android.application)
    alias(libs.plugins.m3u.android.compose)
    alias(libs.plugins.com.google.devtools.ksp)
}

android {
    namespace = "com.m3u.extension"

    defaultConfig {
        applicationId = "com.m3u.extension"
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        manifestPlaceholders += mapOf(
            "description" to "Provides the ability to parse playlists using the standard TXT IPTV protocol",
            "version" to "1",
            "mainClass" to ".MainActivity"
        )
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("debug")
        }
    }
}

dependencies {
    implementation(libs.m3u.extension.api)
    implementation(libs.m3u.extension.annotation)
    ksp(libs.m3u.extension.processor)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.foundation.layout)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.runtime)
    implementation(libs.androidx.compose.ui.util)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.compose.material3)

    // auto
    ksp(libs.auto.service.ksp)
    implementation(libs.auto.service.annotations)
}
