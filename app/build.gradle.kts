plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.icm162.icmbot"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.icm162.icmbot"
        minSdk = 24
        targetSdk = 35
        // 公开仓库的 run 号从 1 重新开始，但要能覆盖旧版（旧仓库最后是 68）并连续递增
        val buildNo = 68 + (System.getenv("GITHUB_RUN_NUMBER") ?: "1").toInt()
        versionCode = buildNo
        versionName = "1.1.$buildNo"
    }

    signingConfigs {
        create("stable") {
            storeType = "pkcs12"
            storeFile = rootProject.file("keystore/icmbot.p12")
            storePassword = "icmbot"
            keyAlias = "icmbot"
            keyPassword = "icmbot"
        }
    }

    buildTypes {
        getByName("debug") {
            signingConfig = signingConfigs.getByName("stable")
        }
        getByName("release") {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.10.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("io.coil-kt:coil-gif:2.7.0")
    implementation("io.github.taoweiji.quickjs:quickjs-android:1.4.6")
    implementation("androidx.media3:media3-exoplayer:1.4.1")
    implementation("androidx.media3:media3-ui:1.4.1")
}
