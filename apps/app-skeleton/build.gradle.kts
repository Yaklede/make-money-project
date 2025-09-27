plugins {
  id("com.android.application")
  kotlin("android")
}

android {
  namespace = "id.local.tools.skeleton"
  compileSdk = 34

  defaultConfig {
    applicationId = "id.local.tools.skeleton"
    minSdk = 23
    targetSdk = 34
    versionCode = 1
    versionName = "1.0"
    resourceConfigurations += listOf("en", "id")
    vectorDrawables.useSupportLibrary = true
    manifestPlaceholders["ADMOB_APP_ID"] = "ca-app-pub-3940256099942544~3347511713" // Test App ID
  }

  buildTypes {
    release {
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(
        getDefaultProguardFile("proguard-android-optimize.txt"),
        "proguard-rules.pro"
      )
    }
    debug { isMinifyEnabled = false }
  }
  buildFeatures { compose = true }
  composeOptions { kotlinCompilerExtensionVersion = project.properties["kotlin.compiler.extension.version"] as String }
  compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
  kotlinOptions { jvmTarget = "17" }
}

dependencies {
  implementation(project(":common:core"))
  implementation(project(":common:ads"))
  implementation(project(":common:features:listlite"))
}
