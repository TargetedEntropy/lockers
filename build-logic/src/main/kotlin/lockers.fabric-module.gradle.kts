// Convention for a `fabric-<mc>` module: Fabric Loom on top of
// lockers.mod-base. MC 1.21.x is obfuscated, so it uses the remapping Loom
// with Mojang's mappings (the names the shared code is written in); 26.1+
// ships unobfuscated and uses Loom without remapping. See CLAUDE.md.

import net.fabricmc.loom.api.LoomGradleExtensionAPI

plugins {
    id("lockers.mod-base")
}

val module = the<ModModule>()
val parchmentMc = module.versioned("parchment_mc")
val accessoriesVersion = module.versioned("accessories_version")

apply(plugin = if (module.unobfuscated) "net.fabricmc.fabric-loom" else "net.fabricmc.fabric-loom-remap")
val loom = the<LoomGradleExtensionAPI>()

// Remapping Loom needs mod dependencies on its mod* configurations.
fun modConfig(name: String) = if (module.unobfuscated) name else "mod" + name.replaceFirstChar(Char::uppercase)

repositories {
    if (accessoriesVersion != null) {
        maven("https://maven.wispforest.io/") { name = "Wisp Forest (Accessories)" }
        maven("https://maven.terraformersmc.com/releases") { name = "TerraformersMC (Accessories deps)" }
    }
    maven("https://maven.parchmentmc.org") { name = "ParchmentMC" }
}

dependencies {
    "minecraft"("com.mojang:minecraft:${module.mcVersion}")
    if (!module.unobfuscated) {
        "mappings"(loom.layered {
            officialMojangMappings()
            if (parchmentMc != null) {
                parchment("org.parchmentmc.data:parchment-$parchmentMc:${module.requiredVersioned("parchment_version")}@zip")
            }
        })
    }
    modConfig("implementation")("net.fabricmc:fabric-loader:${module.required("fabric_loader_version")}")
    modConfig("implementation")("net.fabricmc.fabric-api:fabric-api:${module.requiredVersioned("fabric_api_version")}")
    if (accessoriesVersion != null) {
        modConfig("compileOnly")("io.wispforest:accessories-fabric:$accessoriesVersion") { isTransitive = false }
    }
}

loom.runs.named("client") {
    runDir = "run/client"
    programArgs(module.clientArgs)
}
loom.runs.named("server") { runDir = "run/server" }
