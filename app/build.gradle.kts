import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// URL de la API desplegada. Producción aún no existe con la versión nueva,
// así que por ahora release también apunta a develop.
val urlApiDevelop = "https://sabercomer-api-develop.onrender.com/"
val urlApiProduccion = urlApiDevelop // TODO: cambiar cuando se despliegue producción

// URL opcional para desarrollo, leída de local.properties (no se sube a git).
// Ejemplo para el emulador con la API local:  api.url=http://10.0.2.2:3010/
val propiedadesLocales = Properties().apply {
    val archivo = rootProject.file("local.properties")
    if (archivo.exists()) archivo.inputStream().use { load(it) }
}
val urlApiDebug = propiedadesLocales.getProperty("api.url") ?: urlApiDevelop

android {
    namespace = "vrz.JoacoVrz.sabercomer_androidapp"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "vrz.JoacoVrz.sabercomer_androidapp"
        minSdk = 26
        targetSdk = 36
        versionCode = 2
        versionName = "1-universidad"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            buildConfigField("String", "API_BASE_URL", "\"$urlApiDebug\"")
            // http:// solo en debug (API local en el emulador)
            manifestPlaceholders["permitirHttp"] = "true"
        }
        release {
            buildConfigField("String", "API_BASE_URL", "\"$urlApiProduccion\"")
            // En release solo se permite https://
            manifestPlaceholders["permitirHttp"] = "false"
            // Las reglas de proguard-rules.pro ya protegen los DTOs y Retrofit
            // por si se activa minify más adelante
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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

var nav_version = "2.7.7"
dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    implementation("androidx.navigation:navigation-compose:${nav_version}")


    implementation("androidx.compose.material:material-icons-extended:1.6.0")
}