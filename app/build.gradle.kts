plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val tgId = (System.getenv("TG_API_ID") ?: "0").trim().toIntOrNull() ?: 0
val tgHash = (System.getenv("TG_API_HASH") ?: "").trim()
val ksFile = System.getenv("KEYSTORE_FILE") ?: ""
val ksPass = System.getenv("KEYSTORE_PASS") ?: ""
// Otimização do release (R8: remove código/recursos não usados). Para desligar: heaven.minify=false no gradle.properties.
val minify = (project.findProperty("heaven.minify") as String?) != "false"

android {
    namespace = "app.vault7th"
    compileSdk = 36

    defaultConfig {
        applicationId = "app.heavencloud"
        minSdk = 29
        targetSdk = 35
        versionCode = 27
        versionName = "1.2.1"
        buildConfigField("long", "BUILD_TIME", "${System.currentTimeMillis()}L")
        buildConfigField("int", "TG_API_ID", tgId.toString())
        buildConfigField("String", "TG_API_HASH", "\"$tgHash\"")
    }

    // Um APK por arquitetura: cada celular baixa só a biblioteca que usa.
    splits {
        abi {
            isEnable = true
            reset()
            include("arm64-v8a", "armeabi-v7a")
            isUniversalApk = false
        }
    }

    signingConfigs {
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
        if (ksFile.isNotBlank() && ksPass.isNotBlank()) {
            create("release") {
                storeFile = file(ksFile)
                storePassword = ksPass
                keyAlias = "vault"
                keyPassword = ksPass
            }
        }
    }

    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }

    buildTypes {
        debug { signingConfig = signingConfigs.getByName("debug") }
        release {
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
            isMinifyEnabled = minify
            isShrinkResources = minify
            proguardFiles(getDefaultProguardFile("proguard-android.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
        // a biblioteca de HEIF foi compilada com um Kotlin mais novo
        freeCompilerArgs += "-Xskip-metadata-version-check"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    // Idiomas do app. Ao criar res/values-xx/strings.xml (ex.: es), adicione "xx" aqui, senão o texto fica de fora do APK.
    androidResources { localeFilters += listOf("pt", "en") }
    packaging {
        resources.excludes += listOf(
            "/META-INF/{AL2.0,LGPL2.1}", "/META-INF/DEPENDENCIES", "/META-INF/LICENSE*", "/META-INF/NOTICE*",
            "/META-INF/*.version", "/DebugProbesKt.bin", "/kotlin-tooling-metadata.json",
        )
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.05.00"))
    implementation("androidx.compose.ui:ui")
    // Instala o perfil de inicialização (src/main/baseline-prof.txt) mesmo em APK instalado fora da loja.
    implementation("androidx.profileinstaller:profileinstaller:1.4.1")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.annotation:annotation:1.9.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("io.coil-kt:coil-gif:2.7.0")
    implementation("dev.chrisbanes.haze:haze:1.6.10")
    implementation("androidx.media3:media3-exoplayer:1.7.1")
    implementation("androidx.media3:media3-ui:1.7.1")
    implementation("androidx.media3:media3-datasource:1.7.1")
    implementation("androidx.biometric:biometric:1.1.0")
    implementation("io.github.awxkee:avif-coder:2.2.1") // HEIC/AVIF por software, para aparelhos sem decodificador HEVC
    implementation("com.google.android.gms:play-services-tasks:18.2.0")
}
