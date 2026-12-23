plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val localPropsText = providers
    .fileContents(rootProject.layout.projectDirectory.file("local.properties"))
    .asText
    .orNull

fun resolveLocalProp(key: String): String? = localPropsText
    ?.lineSequence()
    ?.map { it.trim() }
    ?.filter { !it.startsWith("#") }
    ?.firstOrNull { it.startsWith("$key=") }
    ?.substringAfter("$key=")
    ?.trim()
    ?.trim('"')
    ?.takeIf { it.isNotEmpty() }

fun normalizeUrl(raw: String): String = if (raw.endsWith("/")) raw else "$raw/"

val rawDebugBaseUrl = providers.gradleProperty("BASE_URL").orNull
    ?.trim()
    ?.takeIf { it.isNotEmpty() }
    ?: resolveLocalProp("BASE_URL")
    ?: "http://10.0.2.2:3000/"
val normalizedDebugBaseUrl = normalizeUrl(rawDebugBaseUrl)

val rawProdBaseUrl = providers.gradleProperty("PROD_BASE_URL").orNull
    ?.trim()
    ?.takeIf { it.isNotEmpty() }
    ?: resolveLocalProp("PROD_BASE_URL")
    ?: "https://api.pelaporan-mbg.id/"
val normalizedProdBaseUrl = normalizeUrl(rawProdBaseUrl)

require(normalizedProdBaseUrl.startsWith("https://")) {
    "Release PROD_BASE_URL wajib menggunakan protokol HTTPS (SRS 5.3.3)."
}

android {
    namespace = "com.example.sistempelaporankeracunanmbg"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.sistempelaporankeracunanmbg"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "BASE_URL", "\"$normalizedDebugBaseUrl\"")
    }

    buildTypes {
        debug {
            buildConfigField("String", "BASE_URL", "\"$normalizedDebugBaseUrl\"")
        }
        release {
            buildConfigField("String", "BASE_URL", "\"$normalizedProdBaseUrl\"")
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    coreLibraryDesugaring(libs.android.desugar.jdk.libs)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.navigation.compose)

    implementation(libs.retrofit.core)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.core)
    implementation(libs.okhttp.logging)
    implementation(libs.google.gson)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(libs.kotlinx.coroutines.test)

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
