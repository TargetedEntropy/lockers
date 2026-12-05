pluginManagement {
    includeBuild("build-logic")
    repositories {
        gradlePluginPortal()
        maven("https://maven.neoforged.net/releases") {
            name = "NeoForged"
        }
        maven("https://maven.fabricmc.net/") {
            name = "Fabric"
        }
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "lockers"

// MC versions built for every loader. A module is `<loader>-<mc version>`;
// its build script only applies the loader's convention plugin, which takes
// everything else from the name, gradle.properties and shared/.
val mcVersions = listOf(
    "1.21.1", "1.21.4", "1.21.5", "1.21.8", "1.21.10", "1.21.11",
    "26.1.2", "26.2", "26.3",
)
val loaders = listOf("neoforge", "fabric")

include(":common")
for (loader in loaders) {
    for (mc in mcVersions) {
        include(":$loader-$mc")
    }
}
