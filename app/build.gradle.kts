import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// A chave de assinatura fica no computador do dono, fora do repositório (#17).
val keystoreFile = file("${System.getProperty("user.home")}/.android-keys/keystore.properties")
val keystore = Properties().apply { if (keystoreFile.exists()) keystoreFile.inputStream().use(::load) }

// Nome do ícone da versão de desenvolvimento neste computador: app.label no local.properties, fora do git.
val localProps = rootProject.file("local.properties")
val localLabel = Properties().apply { if (localProps.exists()) localProps.inputStream().use(::load) }
    .getProperty("app.label")

android {
    namespace = "io.github.welbxr.cardmachine"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.welbxr.cardmachine"
        minSdk = 31
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
    }

    signingConfigs {
        if (keystoreFile.exists()) {
            create("release") {
                storeFile = file(keystore.getProperty("storeFile"))
                storePassword = keystore.getProperty("storePassword")
                keyAlias = keystore.getProperty("keyAlias")
                keyPassword = keystore.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            manifestPlaceholders["appLabel"] = localLabel ?: "@string/app_name"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.findByName("release")
            // O APK publicado leva sempre o nome do repositório, nunca o app.label local (#15).
            manifestPlaceholders["appLabel"] = "@string/app_name"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

kotlin { jvmToolchain(17) }

// O APK publicado se chama sempre cardmachine.apk (#17).
base.archivesName.set("cardmachine")

dependencies {
    implementation(project(":rules"))
    implementation(libs.kotlinx.serialization.json)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    debugImplementation(libs.compose.ui.tooling)
}
