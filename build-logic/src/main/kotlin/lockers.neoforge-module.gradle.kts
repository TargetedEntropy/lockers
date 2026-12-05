// Convention for a `neoforge-<mc>` module: ModDevGradle on top of
// lockers.mod-base. Versions are the gradle.properties entries suffixed with
// the MC version (e.g. `neoforge_version_1_21_1`). See CLAUDE.md.

plugins {
    id("lockers.mod-base")
    id("net.neoforged.moddev")
}

val module = the<ModModule>()
val suffix = module.mcVersion.replace('.', '_')
fun versioned(key: String) = providers.gradleProperty("${key}_$suffix")
val modId = providers.gradleProperty("mod_id").get()
val parchmentMc = versioned("parchment_mc").orNull
val accessoriesVersion = versioned("accessories_version").orNull
val clientArgs = providers.gradleProperty("lockers.clientArgs").orNull?.split(' ')?.filter(String::isNotEmpty).orEmpty()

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

sourceSets {
    create("gametest") {
        java.srcDirs(module.treeDirs("gametest"))
        compileClasspath += sourceSets.main.get().output
        runtimeClasspath += sourceSets.main.get().output
    }
}

configurations {
    named("gametestImplementation") {
        extendsFrom(configurations.implementation.get())
        extendsFrom(configurations.compileOnly.get())
    }
    named("gametestRuntimeOnly") { extendsFrom(configurations.runtimeOnly.get()) }
}

neoForge {
    setVersion(versioned("neoforge_version").get())

    addModdingDependenciesTo(sourceSets.named("gametest").get())

    if (parchmentMc != null) {
        parchment {
            minecraftVersion.set(parchmentMc)
            mappingsVersion.set(versioned("parchment_version").get())
        }
    }

    mods {
        register(modId) {
            sourceSet(sourceSets.main.get())
            // common's classes are part of the mod (the jar task merges them in);
            // declare that for dev runs too, or FML can't see them at construction.
            sourceSet(project(":common").sourceSets.main.get())
            sourceSet(sourceSets.named("gametest").get())
        }
    }

    runs {
        register("client") {
            client()
            gameDirectory.set(layout.projectDirectory.dir("run/client"))
            // e.g. -Plockers.clientArgs="--username Tester --quickPlayMultiplayer localhost:25565"
            programArguments.addAll(clientArgs)
            systemProperty("neoforge.enabledGameTestNamespaces", modId)
        }
        register("server") {
            server()
            gameDirectory.set(layout.projectDirectory.dir("run/server"))
            programArgument("--nogui")
        }
        register("gameTestServer") {
            type.set("gameTestServer")
            gameDirectory.set(layout.projectDirectory.dir("run/gameTestServer"))
            systemProperty("neoforge.enabledGameTestNamespaces", modId)
        }
    }
}

dependencies {
    compileOnly("top.theillusivec4.curios:curios-neoforge:${versioned("curios_version").get()}")
    if (accessoriesVersion != null) {
        compileOnly("io.wispforest:accessories-neoforge:$accessoriesVersion")
    }
}
