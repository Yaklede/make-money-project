plugins {
  id("com.android.library")
  kotlin("android")
}

android {
  namespace = "reminder"
  compileSdk = 34
  defaultConfig { minSdk = 23 }
  compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
  kotlinOptions { jvmTarget = "17" }
}

dependencies {
  api(project(":common:core"))
  implementation("androidx.work:work-runtime-ktx:2.9.1")
}

