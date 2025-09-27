pluginManagement {
  repositories {
    google()
    mavenCentral()
    gradlePluginPortal()
  }
}

dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    google()
    mavenCentral()
  }
}

rootProject.name = "make-money-project"

include(
  ":common:core", 
  ":common:ui", 
  ":common:ads",
  ":common:features:listlite",
  ":common:features:calculator",
  ":common:features:tracker",
  ":common:features:reminder",
  ":apps:app-ussd",
  ":apps:app-convert",
  ":apps:app-habits"
)

