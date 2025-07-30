import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
//    alias(libs.plugins.androidApplication)
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
//    id("com.google.gms.google-services")
}

kotlin {
    androidTarget {
        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    // iOS targets for multiple architectures
    iosX64()
    iosArm64()
    iosSimulatorArm64()

    // Optional: Remove if you removed web target
//    @OptIn(ExperimentalWasmDsl::class)
//    wasmJs {
//        browser {
//            binaries.executable()
//            commonWebpackConfig {
//                outputFileName = "composeApp.js"
//                devServer = (devServer ?: KotlinWebpackConfig.DevServer()).apply {
//                    // Serve sources for debugging in browser
//                    static = (static ?: mutableListOf()).apply {
//                        add(project.rootDir.path)
//                        add(project.projectDir.path)
//                    }
//                }
//            }
//        }
//        outputModuleName.set("composeApp")
//    }

    sourceSets {
        val commonMain by getting {
            dependencies {
                // Compose Multiplatform core libraries - managed by plugin version
                implementation(compose.runtime)
                implementation(compose.foundation)
                implementation(compose.material3)
                implementation(compose.ui)
                implementation(compose.components.resources)
//                implementation(compose.uiTooling)

                // KotlinX Serialization for data models
                implementation(libs.kotlinx.serialization.json)

                // Official Compose Multiplatform Navigation
                implementation(libs.navigation.compose)
                implementation("dev.gitlive:firebase-firestore:2.1.0")  // Android Firebase
                implementation("dev.gitlive:firebase-auth:2.1.0")

                // Remove firebase deps here to avoid JS/wasm errors
            }
        }

        val androidMain by getting {
            dependencies {
                implementation(compose.preview)
                implementation(libs.androidx.activity.compose)
                // AndroidX lifecycle for Compose ViewModel support (optional)
                implementation(libs.androidx.lifecycle.viewmodel)
                implementation(libs.androidx.lifecycle.runtimeCompose)
            }
        }

        val iosX64Main by getting
        val iosArm64Main by getting
        val iosSimulatorArm64Main by getting

        // Create a shared iOS source set for dependencies and code sharing
        val iosMain by creating {
            dependsOn(commonMain)
            iosX64Main.dependsOn(this)
            iosArm64Main.dependsOn(this)
            iosSimulatorArm64Main.dependsOn(this)
            dependencies {
//                implementation("dev.gitlive:firebase-firestore:2.1.0") // iOS Firebase
            }
        }

        val commonTest by getting {
            dependencies {
                implementation(libs.kotlin.test)
            }
        }
    }
}

android {
    namespace = "com.rikki.kollarappaancestry"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.rikki.kollarappaancestry"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    debugImplementation(compose.uiTooling)
}

