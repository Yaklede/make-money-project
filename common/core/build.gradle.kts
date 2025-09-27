plugins {
  id("com.android.library")
  kotlin("android")
}

android {
  namespace = "core"
  compileSdk = 34

  defaultConfig {
    minSdk = 23
    consumerProguardFiles("consumer-rules.pro")
  }

  buildTypes {
    release {
      isMinifyEnabled = false
      proguardFiles(
        getDefaultProguardFile("proguard-android-optimize.txt"),
        "proguard-rules.pro"
      )
    }
    debug {
      isMinifyEnabled = false
    }
  }

  buildFeatures { compose = true }
  composeOptions { kotlinCompilerExtensionVersion = project.properties["kotlin.compiler.extension.version"] as String }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
  kotlinOptions { jvmTarget = "17" }
  packaging { resources.excludes += setOf("META-INF/*") }
}

dependencies {
  // Compose BOM
  val composeBom = platform("androidx.compose:compose-bom:2024.06.00")
  api(composeBom)
  api("androidx.activity:activity-compose:1.9.2")
  api("androidx.compose.material3:material3")
  api("androidx.compose.ui:ui")
  api("androidx.compose.ui:ui-tooling-preview")
  api("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
  api("androidx.appcompat:appcompat:1.7.0")
  api("com.google.android.material:material:1.12.0")
  api("androidx.constraintlayout:constraintlayout:2.1.4")
  api("androidx.work:work-runtime-ktx:2.9.1")
}
