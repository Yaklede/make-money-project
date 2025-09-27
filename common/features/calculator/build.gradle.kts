plugins {
  id("com.android.library")
  kotlin("android")
}

android {
  namespace = "calculator"
  compileSdk = 34
  defaultConfig { minSdk = 23 }
  compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
  kotlinOptions { jvmTarget = "17" }
}

dependencies { api(project(":common:core")) }

