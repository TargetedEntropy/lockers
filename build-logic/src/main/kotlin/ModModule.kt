import java.io.File

/**
 * What a `<loader>-<mc version>` module is, derived from its name and
 * gradle.properties. Created by `lockers.mod-base` as the `modModule`
 * extension for the loader convention plugins to read.
 */
open class ModModule(
    val loader: String,
    val mcVersion: String,
    val trees: List<File>,
    val features: Set<String>,
    /** A Gradle property (gradle.properties or -P), or null. */
    private val property: (String) -> String?,
) {
    /** Whether Mojang ships this MC version unobfuscated (26.1 and later). */
    val unobfuscated: Boolean get() = SharedTrees.compare(mcVersion, "26") >= 0

    val modId: String get() = required("mod_id")

    val javaVersion: Int get() = versioned("java_version")?.toInt() ?: 21

    /** Extra dev-client arguments: `-Plockers.clientArgs="--username Tester ..."`. */
    val clientArgs: List<String>
        get() = property("lockers.clientArgs")?.split(' ')?.filter(String::isNotEmpty).orEmpty()

    /** This MC version's entry for `key`: gradle.properties `<key>_<mc, dots as underscores>`. */
    fun versioned(key: String): String? = property("${key}_${mcVersion.replace('.', '_')}")

    fun requiredVersioned(key: String): String =
        versioned(key) ?: error("gradle.properties has no ${key}_${mcVersion.replace('.', '_')}")

    fun required(key: String): String = property(key) ?: error("gradle.properties has no $key")

    fun treeDirs(kind: String): List<File> = trees.map { it.resolve(kind) }.filter { it.isDirectory }
}
