plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.sultan.scmwallet"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.sultan.scmwallet"
        minSdk = 24
        targetSdk = 36
        versionCode = 2
        versionName = "0.2.0"
        buildConfigField("String", "REOWN_PROJECT_ID", "\"a2efa4d57165493d9d6ec42a5eca4f66\"")
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    signingConfigs {
        create("ciDebug") {
            val keystorePath = providers.gradleProperty("SCM_KEYSTORE_PATH").orNull
            if (!keystorePath.isNullOrBlank()) {
                storeFile = file(keystorePath)
                storePassword = providers.gradleProperty("SCM_STORE_PASSWORD").orNull
                keyAlias = providers.gradleProperty("SCM_KEY_ALIAS").orNull
                keyPassword = providers.gradleProperty("SCM_KEY_PASSWORD").orNull
                require(!storePassword.isNullOrBlank() && !keyAlias.isNullOrBlank() &&
                    !keyPassword.isNullOrBlank()) {
                    "All SCM signing Gradle properties must be supplied together."
                }
            }
        }
    }

    buildTypes {
        getByName("debug") {
            if (providers.gradleProperty("SCM_KEYSTORE_PATH").isPresent) {
                signingConfig = signingConfigs.getByName("ciDebug")
            }
        }
    }

    packaging {
        jniLibs {
            pickFirsts += setOf(
                "lib/arm64-v8a/libuniffi_yttrium.so",
                "lib/armeabi-v7a/libuniffi_yttrium.so",
                "lib/x86_64/libuniffi_yttrium.so"
            )
        }
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.10.00"))
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material:material")
    implementation("androidx.compose.material:material-navigation")
    implementation("androidx.navigation:navigation-compose:2.9.5")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.4")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.4")

    implementation(platform("com.reown:android-bom:1.6.17"))
    implementation("com.reown:android-core")
    implementation("com.reown:appkit")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.google.zxing:core:3.5.3")

    testImplementation("junit:junit:4.13.2")
}
