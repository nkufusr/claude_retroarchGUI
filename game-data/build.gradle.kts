plugins {
    id("com.android.library")
}

android {
    namespace = "com.retroarch.gui.data"
    compileSdk = 34

    defaultConfig {
        minSdk = 19
        multiDexEnabled = true
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

dependencies {
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.0.4")

    implementation("androidx.room:room-runtime:2.4.3")
    annotationProcessor("androidx.room:room-compiler:2.4.3")

    testImplementation("junit:junit:4.13.2")
}
