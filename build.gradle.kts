plugins {
  id("com.android.application") version "8.6.0" apply false
  id("com.android.library") version "8.6.0" apply false
  kotlin("android") version "1.9.24" apply false
}

allprojects {
  configurations.all {
    // Enforce consistent dependency resolution for reproducibility
    resolutionStrategy.cacheChangingModulesFor(0, "seconds")
  }
}

