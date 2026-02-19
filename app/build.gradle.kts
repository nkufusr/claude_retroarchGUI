plugins {
    id("com.android.application")
}

android {
    namespace = "com.retroarch.gui"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.retroarch.gui"
        minSdk = 19
        targetSdk = 29
        versionCode = 1
        versionName = "1.0.0"
        multiDexEnabled = true

        ndk {
            abiFilters += listOf("armeabi-v7a")
        }

        vectorDrawables.useSupportLibrary = true
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

dependencies {
    implementation(project(":theme-engine"))
    implementation(project(":game-data"))
    implementation(project(":emulator-bridge"))

    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.0.4")

    implementation("androidx.multidex:multidex:2.0.1")
    implementation("androidx.appcompat:appcompat:1.3.1")
    implementation("androidx.recyclerview:recyclerview:1.1.0")

    implementation("com.github.bumptech.glide:glide:4.16.0")
    annotationProcessor("com.github.bumptech.glide:compiler:4.16.0")

    testImplementation("junit:junit:4.13.2")
}
