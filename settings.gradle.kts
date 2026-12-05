pluginManagement {
    fun b64(s: String) = String(java.util.Base64.getDecoder().decode(s))
    repositories {
        maven(b64("aHR0cHM6Ly9tYXZlbi5mYWJyaWNtYy5uZXQv"))
        gradlePluginPortal()
    }
}
rootProject.name = "NVisuals"
