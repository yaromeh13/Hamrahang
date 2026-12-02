plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "ir.hamrahang.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "app.hamrahang.ir"
        minSdk = 23
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    bundle {
        // The language is switched inside the app, so every download needs all languages.
        language {
            enableSplit = false
        }
    }

    buildTypes {
        release {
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
        viewBinding = true
    }
}

dependencies {
    implementation(project(":core"))

    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.material)
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    // Mobile playback stack: keep every Media3 artifact on the same stable version.
    implementation(libs.androidx.media3.exoplayer.mobile)
    implementation(libs.androidx.media3.exoplayer.hls.mobile)
    implementation(libs.androidx.media3.ui.mobile)
    implementation(libs.androidx.media3.session.mobile)
    implementation(libs.glide)
    implementation(libs.glide.transform)
    implementation(libs.androidx.palette)
    // Google Cast sender (phone acts as remote; receiver streams the URL itself).
    implementation(libs.androidx.mediarouter)
    implementation(libs.play.services.cast.framework)
}
