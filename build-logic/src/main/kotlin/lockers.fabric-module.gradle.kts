// Convention for a `fabric-<mc>` module: Fabric Loom on top of
// lockers.mod-base. MC 1.21.x is obfuscated, so it uses the remapping Loom
// with Mojang's mappings (the names the shared code is written in); 26.1+
// ships unobfuscated and uses Loom without remapping. See CLAUDE.md.

import net.fabricmc.loom.api.LoomGradleExtensionAPI

plugins {
    id("lockers.mod-base")
}

val module = the<ModModule>()
val suffix = module.mcVersion.replace('.', '_')
fun versioned(key: String) = providers.gradleProperty("${key}_$suffix")
val modId = providers.gradleProperty("mod_id").get()
val parchmentMc = versioned("parchment_mc").orNull
val accessoriesVersion = versioned("accessories_version").orNull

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
                parchment("org.parchmentmc.data:parchment-$parchmentMc:${versioned("parchment_version").get()}@zip")
            }
        })
    }
    modConfig("implementation")("net.fabricmc:fabric-loader:${providers.gradleProperty("fabric_loader_version").get()}")
    modConfig("implementation")("net.fabricmc.fabric-api:fabric-api:${versioned("fabric_api_version").get()}")
    if (accessoriesVersion != null) {
        modConfig("compileOnly")("io.wispforest:accessories-fabric:$accessoriesVersion") { isTransitive = false }
    }
}

loom.runs.named("client") {
    runDir = "run/client"
    // e.g. -Plockers.clientArgs="--username Tester --quickPlayMultiplayer localhost:25565"
    providers.gradleProperty("lockers.clientArgs").orNull
        ?.split(' ')?.filter(String::isNotEmpty)
        ?.let { programArgs(it) }
}
loom.runs.named("server") { runDir = "run/server" }
