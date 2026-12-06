// Convention for a `neoforge-<mc>` module: ModDevGradle on top of
// lockers.mod-base. Versions are the gradle.properties entries suffixed with
// the MC version (e.g. `neoforge_version_1_21_1`). See CLAUDE.md.

plugins {
    id("lockers.mod-base")
    id("net.neoforged.moddev")
}

val module = the<ModModule>()
val parchmentMc = module.versioned("parchment_mc")
val accessoriesVersion = module.versioned("accessories_version")

repositories {
    maven("https://maven.theillusivec4.top/") { name = "Illusive Soulworks (Curios)" }
    if (accessoriesVersion != null) {
        maven("https://maven.wispforest.io/") { name = "Wisp Forest (Accessories)" }
        maven("https://maven.su5ed.dev/releases") {
            name = "Sinytra (forgified-fabric-api, transitive of Accessories)"
        }
    }
    maven("https://maven.blamejared.com") { name = "BlameJared (fallback)" }
}

neoForge {
    setVersion(module.requiredVersioned("neoforge_version"))
    if (parchmentMc != null) {
        parchment {
            minecraftVersion.set(parchmentMc)
            mappingsVersion.set(module.requiredVersioned("parchment_version"))
        }
    }

    mods {
        register(module.modId) {
            sourceSet(sourceSets.main.get())
            // common's classes are part of the mod (the jar task merges them in);
            // declare that for dev runs too, or FML can't see them at construction.
            sourceSet(project(":common").sourceSets.main.get())
        }
    }

    runs {
        register("client") {
            client()
            gameDirectory.set(layout.projectDirectory.dir("run/client"))
            programArguments.addAll(module.clientArgs)
        }
        register("server") {
            server()
            gameDirectory.set(layout.projectDirectory.dir("run/server"))
            programArgument("--nogui")
        }
    }
}

dependencies {
    compileOnly("top.theillusivec4.curios:curios-neoforge:${module.requiredVersioned("curios_version")}")
    if (accessoriesVersion != null) {
        compileOnly("io.wispforest:accessories-neoforge:$accessoriesVersion")
    }
}
