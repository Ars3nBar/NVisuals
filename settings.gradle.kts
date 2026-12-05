import java.util.Base64

pluginManagement {
    fun b64(s: String) = String(java.util.Base64.getDecoder().decode(s))
    repositories {
        maven(b64("aHR0cHM6Ly9tYXZlbi5mYWJyaWNtYy5uZXQv"))
        maven(b64("aHR0cHM6Ly9tYXZlbi5raWt1Z2llLmRldi9yZWxlYXNlcw=="))
        gradlePluginPortal()
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.5.1"
}

stonecutter {
    kotlinController = true
    centralScript = "build.gradle.kts"
    create(rootProject) {
        versions("1.21.1", "1.21.4")
        vcsVersion = "1.21.4"
    }
}
