plugins {
  id("com.android.library")
  kotlin("android")
}

android {
  namespace = "ads"
  compileSdk = 34
  defaultConfig { minSdk = 23 }
  buildFeatures { compose = true }
  composeOptions { kotlinCompilerExtensionVersion = project.properties["kotlin.compiler.extension.version"] as String }
  compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
  kotlinOptions { jvmTarget = "17" }
}

dependencies {
  api(project(":common:core"))
  implementation("com.google.android.gms:play-services-ads:23.2.0")
  val composeBom = platform("androidx.compose:compose-bom:2024.06.00")
  api(composeBom)
  api("androidx.compose.ui:ui")
}

