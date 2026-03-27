import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

// 读取 sign/signing.properties 中的平台签名配置
val keystorePropertiesFile = rootProject.file("sign/signing.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) {
        load(keystorePropertiesFile.inputStream())
    }
}

android {
    namespace = "com.moke.studentmode"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.moke.studentmode"
        minSdk = 29
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        // 使用 sign/6765platform.jks 作为平台签名
        create("platform") {
            val storeFileProp = keystoreProperties["STORE_FILE"] as? String
            val storePasswordProp = keystoreProperties["STORE_PASSWORD"] as? String
            val keyAliasProp = keystoreProperties["KEY_ALIAS"] as? String
            val keyPasswordProp = keystoreProperties["KEY_PASSWORD"] as? String

            if (storeFileProp != null) {
                storeFile = file(storeFileProp)
            }
            storePassword = storePasswordProp ?: ""
            keyAlias = keyAliasProp ?: ""
            keyPassword = keyPasswordProp ?: ""
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // 使用平台签名，用于和内置版本保持一致
            signingConfig = signingConfigs.getByName("platform")
        }
        // 如果你希望 debug 版也用同一签名，可以一起配置
        getByName("debug") {
            signingConfig = signingConfigs.getByName("platform")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}