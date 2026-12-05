// What every `<loader>-<mc version>` module shares, whatever its loader:
// source trees from shared/ chosen by MC version, Java version, `common`
// merged into the jar, and the resource templates expanded. The loader plugin
// (lockers.neoforge-module / lockers.fabric-module) applies this. See CLAUDE.md.

plugins {
    java
}

val loader: String = project.name.substringBefore('-')
val mcVersion: String = project.name.substringAfter('-')
val suffix = mcVersion.replace('.', '_')
fun versioned(key: String) = providers.gradleProperty("${key}_$suffix")
fun prop(key: String): String = providers.gradleProperty(key).get()

val modId = prop("mod_id")
val modVersion = prop("mod_version")
val javaVersion = versioned("java_version").orElse("21").get().toInt()
val features = buildSet {
    if (versioned("accessories_version").isPresent) add("accessories")
}
val trees = SharedTrees.select(rootDir.resolve("shared"), listOf("mc", loader), mcVersion, features)
val module = extensions.create<ModModule>("modModule", loader, mcVersion, javaVersion, trees, features)

// Jar name: lockers-<loader>-<mod version>+<mc version>.jar. The `+` is semver
// build metadata, separating jars of one mod_version built for different MCs.
version = "$modVersion+$mcVersion"
base {
    archivesName.set("$modId-$loader")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(javaVersion))
}
tasks.withType<JavaCompile>().configureEach {
    options.release.set(javaVersion)
}

sourceSets {
    main {
        java.srcDirs(module.treeDirs("java"))
        resources.srcDirs(module.treeDirs("resources"))
    }
}

dependencies {
    implementation(project(":common"))
}

// Merge `common`'s classes into the mod jar: neither loader puts a plain
// project dependency on the runtime classpath of the published jar.
tasks.named<Jar>("jar") {
    dependsOn(project(":common").tasks.named("jar"))
    from(project(":common").sourceSets.main.get().output)
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

/** "[1.21.1,1.21.2)" → ">=1.21.1 <1.21.2", for fabric.mod.json. */
fun semverRange(mavenRange: String): String {
    val m = Regex("""\[([^,]*),([^)\]]*)\)""").matchEntire(mavenRange.trim())
        ?: error("mc_version_range_$suffix must look like [from,to): $mavenRange")
    val (from, to) = m.destructured
    return listOf(">=$from", if (to.isEmpty()) "" else "<$to").filter { it.isNotEmpty() }.joinToString(" ")
}

tasks.processResources {
    val mcRange = versioned("mc_version_range").get()
    val replacements = mapOf(
        "mod_id" to modId,
        "mod_name" to prop("mod_name"),
        "mod_version" to modVersion,
        "mod_license" to prop("mod_license"),
        "mod_authors" to prop("mod_authors"),
        "mod_description" to prop("mod_description"),
        "mc_version_range" to mcRange,
        "mc_semver_range" to semverRange(mcRange),
        "java_version" to javaVersion.toString(),
        "neoforge_version_range" to versioned("neoforge_version_range").orElse("").get(),
        "curios_version_range" to versioned("curios_version_range").orElse("").get(),
        "fabric_loader_version" to prop("fabric_loader_version"),
        "loader_version_range" to "[4,)",
    )
    inputs.properties(replacements)
    filesMatching(listOf("META-INF/neoforge.mods.toml", "fabric.mod.json")) {
        expand(replacements)
    }
}
