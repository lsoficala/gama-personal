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
        // Microsoft MSAL (Microsoft Authentication Library for Android)
        maven { url = uri("https://pkgs.dev.azure.com/MicrosoftDeviceSDKs/082afc39-52ae-46b8-bffb-c4d34f040c23/_packaging/android-sdk-release/maven/v1") }
    }
}

rootProject.name = "Gama Field App"
include(":app")
