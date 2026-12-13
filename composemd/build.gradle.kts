import com.android.sdklib.AndroidVersion.VersionCodes
import dev.detekt.gradle.Detekt
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.library)
    kotlin("plugin.compose")
    alias(libs.plugins.detekt)
    alias(libs.plugins.kotlinter)
}

android {
    compileSdk {
        version = release(VersionCodes.CINNAMON_BUN) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        minSdk {
            version = release(VersionCodes.R)
        }

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    packaging {
        resources {
            excludes += "META-INF/AL2.0"
            excludes += "META-INF/LGPL2.1"
        }
    }

    testOptions {
        animationsDisabled = true
    }

    namespace = "dev.fobo66.composemd"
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
    implementation(libs.commonmark)
    implementation(libs.androidx.tracing)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material)
    implementation(libs.compose.ui.preview)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.ui.testing)
    debugImplementation(libs.compose.ui.testing.manifest)
    debugImplementation(libs.compose.ui.tooling)
    implementation(libs.coil)
    implementation(libs.coil.network)

    detektPlugins(libs.detekt.rules.compose)

    androidTestImplementation(libs.androidx.test.junit)
}
