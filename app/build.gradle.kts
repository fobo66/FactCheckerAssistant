import com.android.sdklib.AndroidVersion.VersionCodes
import dev.detekt.gradle.Detekt
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.app)
    kotlin("plugin.serialization")
    kotlin("plugin.compose")
    alias(libs.plugins.ksp)
    id("kotlin-parcelize")
    alias(libs.plugins.detekt)
    alias(libs.plugins.ktorfit)
    alias(libs.plugins.junit)
    alias(libs.plugins.baseline.profile)
    alias(libs.plugins.kotlinter)
    alias(libs.plugins.metro)
}

android {
    compileSdk {
        version = release(VersionCodes.CINNAMON_BUN) {
            minorApiLevel = 2
        }
    }

    signingConfigs {
        register("releaseSignConfig") {
            keyAlias = loadSecret(rootProject, KEY_ALIAS)
            keyPassword = loadSecret(rootProject, KEY_PASSWORD)
            storeFile = file(loadSecret(rootProject, STORE_FILE))
            storePassword = loadSecret(rootProject, STORE_PASSWORD)

            enableV1Signing = true
            enableV2Signing = true
            enableV3Signing = true
            enableV4Signing = true
        }
    }

    defaultConfig {
        applicationId = "dev.fobo66.factchecker.assistant"
        minSdk {
            version = release(VersionCodes.R)
        }
        targetSdk {
            version = release(VersionCodes.CINNAMON_BUN)
        }
        versionCode = 2
        versionName = "1.0.1"

        buildConfigField("String", "API_KEY", "\"${loadSecret(rootProject, API_KEY)}\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    buildTypes {
        release {
            signingConfig = signingConfigs["releaseSignConfig"]
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    packaging {
        resources {
            excludes += listOf("META-INF/AL2.0", "META-INF/LGPL2.1")
        }
    }
    namespace = "dev.fobo66.factcheckerassistant"

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

detekt {
    autoCorrect = true
    buildUponDefaultConfig = true
}

tasks.withType<Detekt> {
    jvmTarget = "17"
}

dependencies {
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.collections)
    implementation(libs.androidx.core)
    implementation(libs.androidx.concurrent.futures)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.androidx.lifecycle.viewmodel.nav3)
    implementation(libs.androidx.lifecycle.compose)
    implementation(libs.androidx.splashscreen)
    implementation(libs.androidx.tracing)

    platform(libs.compose.bom)
        .also(::implementation)
        .also(::androidTestImplementation)
    implementation(libs.compose.ui)
    implementation(libs.compose.material)
    implementation(libs.compose.material.adaptive.navigation.suite)
    implementation(libs.compose.material.adaptive.navigation3)
    implementation(libs.compose.ui.preview)
    implementation(libs.profileinstaller)
    androidTestImplementation(libs.compose.ui.testing)
    baselineProfile(project(":baselineprofile"))
    debugImplementation(libs.compose.ui.testing.manifest)
    debugImplementation(libs.compose.ui.tooling)
    implementation(libs.androidx.paging.runtime)
    implementation(libs.androidx.paging.compose)
    implementation(libs.androidx.navigation)
    implementation(libs.androidx.navigation.ui)
    implementation(libs.metro.android)
    implementation(libs.metro.viewmodel)
    implementation(project(":composemd"))

    implementation(libs.ktorfit)
    implementation(libs.ktor.content)
    implementation(libs.ktor.engine)
    implementation(libs.ktor.json)
    implementation(libs.okhttp)
    implementation(libs.okhttp.brotli)
    implementation(libs.okhttp.zstd)
    implementation(libs.kotlinx.serialization)
    implementation(libs.kotlinx.serialization.core)
    implementation(libs.kotlinx.datetime)

    implementation(libs.timber)
    debugImplementation(libs.leakcanary)

    detektPlugins(libs.detekt.rules.compose)

    testImplementation(libs.junit.api)
    testImplementation(libs.truth)
    testRuntimeOnly(libs.junit.engine)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.androidx.paging.common)
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.kaspresso)
    androidTestImplementation(libs.kaspresso.compose)
}
