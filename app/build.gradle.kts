import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
}
// Load local.properties
val localProps = Properties()
val localPropsFile = rootProject.file("local.properties")
if (localPropsFile.exists()) {
    localProps.load(localPropsFile.inputStream())
}

android {
    namespace = "com.bugfixagent"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.bugfixagent"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Inject into BuildConfig
        buildConfigField("String", "AUTH0_DOMAIN",     "\"${localProps["AUTH0_DOMAIN"]}\"")
        buildConfigField("String", "AUTH0_CLIENT_ID",  "\"${localProps["AUTH0_CLIENT_ID"]}\"")
        buildConfigField("String", "BACKEND_BASE_URL", "\"${localProps["BACKEND_BASE_URL"]}\"")

        // Inject into res/values
        resValue("string", "auth0_domain",     localProps["AUTH0_DOMAIN"].toString())
        resValue("string", "auth0_client_id",  localProps["AUTH0_CLIENT_ID"].toString())
        resValue("string", "backend_base_url", localProps["BACKEND_BASE_URL"].toString())

        // ── Auth0 Manifest Placeholders ──────────────────────────────
        manifestPlaceholders["auth0Domain"] = localProps["AUTH0_DOMAIN"].toString()
        manifestPlaceholders["auth0Scheme"] = "com.bugfixagent"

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
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    
    // Material Icons Extended
    implementation(libs.androidx.compose.material.icons.extended)

    implementation(libs.auth0)

    // Room
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    // Hilt
    implementation("com.google.dagger:hilt-android:2.51.1")
    ksp("com.google.dagger:hilt-android-compiler:2.51.1")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")

    // Networking
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.gson)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    implementation(libs.coroutines.android)
}
