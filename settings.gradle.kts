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

// MC versions built for every loader: mc-versions.txt, one per line (CI and
// the release workflow read the same file). A module is `<loader>-<mc
// version>`; its build script only applies the loader's convention plugin,
// which takes everything else from the name, gradle.properties and shared/.
val mcVersions = file("mc-versions.txt").readLines().map(String::trim).filter(String::isNotEmpty)
val loaders = listOf("neoforge", "fabric")

include(":common")
for (loader in loaders) {
    for (mc in mcVersions) {
        include(":$loader-$mc")
    }
}
