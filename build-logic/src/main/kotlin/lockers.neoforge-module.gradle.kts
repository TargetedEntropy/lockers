// Convention for a `neoforge-<mc>` module. The MC version comes from the
// project name; everything that differs per version is a gradle.properties
// entry suffixed with it (e.g. `neoforge_version_1_21_1`), or the module's
// `lockers { sharedTrees(...) }` call. See CLAUDE.md.

plugins {
    java
    id("net.neoforged.moddev")
}

val mcVersion: String = project.name.removePrefix("neoforge-")
val suffix = mcVersion.replace('.', '_')
fun versioned(key: String) = providers.gradleProperty("${key}_$suffix")
fun prop(key: String): String = providers.gradleProperty(key).get()

val modId = prop("mod_id")
val modVersion = prop("mod_version")
val parchmentMc = versioned("parchment_mc").orNull
val accessoriesVersion = versioned("accessories_version").orNull
val javaVersion = versioned("java_version").orElse("21").get().toInt()

extensions.create<LockersModuleExtension>("lockers", project)

// Jar name: <mod-id>-neoforge-<mod-version>+<mc-version>.jar. The `+` is
// semver build metadata, separating jars of one mod_version built for
// different MC versions.
version = "$modVersion+$mcVersion"
base {
    archivesName.set("$modId-neoforge")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(javaVersion))
}
tasks.withType<JavaCompile>().configureEach {
    options.release.set(javaVersion)
}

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
    main {
        resources.srcDir(rootProject.layout.projectDirectory.dir("common-resources"))
    }
    create("gametest") {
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

    // Put NeoForge + Minecraft on the gametest source set's classpath.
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
        register("data") {
            data()
            gameDirectory.set(layout.projectDirectory.dir("run/data"))
            programArguments.addAll(
                "--mod", modId,
                "--all",
                "--output", layout.projectDirectory.dir("src/generated/resources").asFile.absolutePath,
                "--existing", layout.projectDirectory.dir("src/main/resources").asFile.absolutePath,
                "--existing", rootProject.layout.projectDirectory.dir("common-resources").asFile.absolutePath,
            )
        }
    }
}

dependencies {
    implementation(project(":common"))

    compileOnly("top.theillusivec4.curios:curios-neoforge:${versioned("curios_version").get()}")
    if (accessoriesVersion != null) {
        compileOnly("io.wispforest:accessories-neoforge:$accessoriesVersion")
    }
}

// Merge `common`'s compiled classes into the mod jar. Without this the
// published jar references com.targetedentropy.lockers.common.* classes that
// are not on the runtime classpath, and FML fails the mod with
// NoClassDefFoundError on construction.
tasks.jar {
    dependsOn(project(":common").tasks.named("jar"))
    from(project(":common").sourceSets.main.get().output)
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

tasks.processResources {
    val replacements = mapOf(
        "mod_id" to modId,
        "mod_name" to prop("mod_name"),
        "mod_version" to modVersion,
        "mod_license" to prop("mod_license"),
        "mod_authors" to prop("mod_authors"),
        "mod_description" to prop("mod_description"),
        "mc_version_range" to versioned("mc_version_range").get(),
        "neoforge_version_range" to versioned("neoforge_version_range").get(),
        "loader_version_range" to "[4,)",
    )
    inputs.properties(replacements)
    filesMatching(listOf("META-INF/neoforge.mods.toml", "pack.mcmeta")) {
        expand(replacements)
    }
}
