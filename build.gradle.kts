plugins {
    id("fabric-loom") version "1.9-SNAPSHOT"
}

version = "1.0.0+${stonecutter.current.version}"
group = "dev.nvisuals"

loom {
    splitEnvironmentSourceSets()
    mods {
        create("nvisuals") {
            sourceSet(sourceSets["main"])
            sourceSet(sourceSets["client"])
        }
    }
}

repositories {
    mavenCentral()
}

dependencies {
    minecraft("com.mojang:minecraft:${property("minecraft_version")}")
    mappings("net.fabricmc:yarn:${property("yarn_mappings")}:v2")
    modImplementation("net.fabricmc:fabric-loader:${property("loader_version")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_version")}")
}

tasks.processResources {
    inputs.property("version", project.version)
    inputs.property("mc", stonecutter.current.version)
    filesMatching("fabric.mod.json") {
        expand("version" to project.version, "mc" to stonecutter.current.version)
    }
}

java {
    withSourcesJar()
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}
