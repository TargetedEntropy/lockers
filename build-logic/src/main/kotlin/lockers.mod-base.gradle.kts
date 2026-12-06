// What every `<loader>-<mc version>` module shares, whatever its loader:
// source trees from shared/ chosen by MC version and features, Java version,
// `common` merged into the jar, and the resource templates expanded. The
// loader plugin (lockers.neoforge-module / lockers.fabric-module) applies
// this and reads the `modModule` extension. See CLAUDE.md.

plugins {
    java
}

val loader: String = project.name.substringBefore('-')
val mcVersion: String = project.name.substringAfter('-')
val property: (String) -> String? = { key -> providers.gradleProperty(key).orNull }

// Features pick the with-<feature> / without-<feature> trees: an optional
// mod we compile a bridge for, where it has a release for this module.
val features = buildSet {
    if (property("accessories_version_${mcVersion.replace('.', '_')}") != null) add("accessories")
    if (loader == "neoforge") add("curios")  // Curios is NeoForge-only, released for every MC version we build
}
val trees = SharedTrees.select(rootDir.resolve("shared"), listOf("mc", loader), mcVersion, features)
val module = extensions.create<ModModule>("modModule", loader, mcVersion, trees, features, property)

// Jar name: lockers-<loader>-<mod version>+<mc version>.jar. The `+` is semver
// build metadata, separating jars of one mod_version built for different MCs.
val modVersion = module.required("mod_version")
version = "$modVersion+$mcVersion"
base {
    archivesName.set("${module.modId}-$loader")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(module.javaVersion))
}
tasks.withType<JavaCompile>().configureEach {
    options.release.set(module.javaVersion)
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
        ?: error("mc_version_range for $mcVersion must look like [from,to): $mavenRange")
    val (from, to) = m.destructured
    return listOf(">=$from", if (to.isEmpty()) "" else "<$to").filter { it.isNotEmpty() }.joinToString(" ")
}

tasks.processResources {
    val mcRange = module.requiredVersioned("mc_version_range")
    val replacements = mapOf(
        "mod_id" to module.modId,
        "mod_name" to module.required("mod_name"),
        "mod_version" to modVersion,
        "mod_license" to module.required("mod_license"),
        "mod_authors" to module.required("mod_authors"),
        "mod_description" to module.required("mod_description"),
        "mc_version_range" to mcRange,
        "mc_semver_range" to semverRange(mcRange),
        "java_version" to module.javaVersion.toString(),
        "neoforge_version_range" to (module.versioned("neoforge_version_range") ?: ""),
        "curios_version_range" to (module.versioned("curios_version_range") ?: ""),
        "fabric_loader_version" to module.required("fabric_loader_version"),
        "loader_version_range" to "[4,)",
    )
    inputs.properties(replacements)
    filesMatching(listOf("META-INF/neoforge.mods.toml", "fabric.mod.json")) {
        expand(replacements)
    }
}
