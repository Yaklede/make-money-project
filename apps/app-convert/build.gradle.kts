import java.util.Properties
import java.io.FileInputStream
 
plugins {
  id("com.android.application")
  kotlin("android")
}

android {
  namespace = "id.local.tools.convert"
  compileSdk = 34

  defaultConfig {
    applicationId = "id.local.tools.convert"
    minSdk = 23
    targetSdk = 34
    versionCode = 1
    versionName = "1.0"
    resourceConfigurations += listOf("en", "id")
    vectorDrawables.useSupportLibrary = true
    manifestPlaceholders["ADMOB_APP_ID"] = "ca-app-pub-3940256099942544~3347511713" // Test App ID
  }

  val keystoreProps = Properties().apply {
    val f = rootProject.file("local.properties"); if (f.exists()) FileInputStream(f).use { load(it) }
  }

  signingConfigs {
    create("release") {
      val f = keystoreProps.getProperty("RELEASE_STORE_FILE")
      if (!f.isNullOrBlank()) {
        storeFile = rootProject.file(f)
        storePassword = keystoreProps.getProperty("RELEASE_STORE_PASSWORD")
        keyAlias = keystoreProps.getProperty("RELEASE_KEY_ALIAS")
        keyPassword = keystoreProps.getProperty("RELEASE_KEY_PASSWORD")
      }
    }
  }

  buildTypes {
    release {
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(
        getDefaultProguardFile("proguard-android-optimize.txt"),
        "proguard-rules.pro"
      )
      signingConfig = signingConfigs.getByName("release")
    }
    debug { isMinifyEnabled = false }
  }

  buildFeatures { compose = true }
  composeOptions { kotlinCompilerExtensionVersion = project.properties["kotlin.compiler.extension.version"] as String }
  compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
  kotlinOptions { jvmTarget = "17" }
  packaging { resources.excludes += setOf("META-INF/*") }
}

dependencies {
  implementation(project(":common:core"))
  implementation(project(":common:ads"))
  implementation(project(":common:features:calculator"))
}
