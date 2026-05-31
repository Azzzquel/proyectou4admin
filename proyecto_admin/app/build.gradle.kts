plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.proyectou4admin"

    // Ajustado a 36 en perfecta simetría con la app del alumno
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.proyectou4admin"
        minSdk = 27
        targetSdk = 34 // Comportamiento de ejecución estable
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    // Plataforma de Firebase (BoM) - Misma versión para evitar conflictos
    implementation(platform("com.google.firebase:firebase-bom:33.1.0"))

    // Las herramientas de Firebase conectadas a tu misma base de datos NoSQL
    implementation("com.google.firebase:firebase-database")
    implementation("com.google.firebase:firebase-auth")

    // Dependencias nativas del sistema
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)

    // Pruebas
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}