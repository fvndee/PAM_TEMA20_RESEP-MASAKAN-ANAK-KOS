import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.sqldelight)
}

val buatKunciRahasia = tasks.register("buatKunciRahasia") {
    val keluaran = layout.buildDirectory.dir("generated/kunci/kotlin")
    val kunci = providers.fileContents(rootProject.layout.projectDirectory.file("local.properties")).asText
        .map { isi ->
            isi.lines()
                .firstOrNull { it.substringBefore("=").trim() == "GEMINI_API_KEY" }
                ?.substringAfter("=")
                ?.trim()
                .orEmpty()
        }
        .orElse("")
    inputs.property("kunci", kunci)
    outputs.dir(keluaran)
    doLast {
        val berkas = keluaran.get().file("com/example/p10/ai/KunciRahasia.kt").asFile
        berkas.parentFile.mkdirs()
        berkas.writeText("package com.example.p10.ai\n\nconst val GEMINI_API_KEY = \"${kunci.get()}\"\n")
    }
}

kotlin {
    jvm()
    
    android {
       namespace = "com.example.p10.app.shared"
       compileSdk = libs.versions.android.compileSdk.get().toInt()
       minSdk = libs.versions.android.minSdk.get().toInt()
    
       compilerOptions {
           jvmTarget = JvmTarget.JVM_11
       }
       androidResources {
           enable = true
       }
       withHostTest {
           isIncludeAndroidResources = true
       }
       withDeviceTestBuilder {
           sourceSetTreeName = "test"
       }.configure {
           instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
       }
    }
    
    sourceSets {
        commonMain {
            kotlin.srcDir(buatKunciRahasia)
        }
        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.compose.uiTooling)
            implementation(libs.ktor.clientOkhttp)
            implementation(libs.sqldelight.androidDriver)
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.core.ktx)
        }
        jvmMain.dependencies {
            implementation(libs.ktor.clientOkhttp)
            implementation(libs.sqldelight.sqliteDriver)
        }
        commonMain.dependencies {
            api(project(":core"))
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.navigation.compose)
            implementation(libs.ktor.clientCore)
            implementation(libs.ktor.clientContentNegotiation)
            implementation(libs.ktor.serializationJson)
            implementation(libs.sqldelight.runtime)
            implementation(libs.sqldelight.coroutines)
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.composeViewmodel)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutinesTest)
            implementation(libs.koin.test)
        }
    }
}

sqldelight {
    databases {
        create("DatabaseResep") {
            packageName.set("com.example.p10.db")
        }
    }
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
}