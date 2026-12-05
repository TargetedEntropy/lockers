import java.io.File

/**
 * What a `<loader>-<mc version>` module is, derived from its name and
 * gradle.properties. Created by `lockers.mod-base` as the `modModule`
 * extension for the loader convention plugins to read.
 */
open class ModModule(
    val loader: String,
    val mcVersion: String,
    val javaVersion: Int,
    val trees: List<File>,
    val features: Set<String>,
) {
    /** Whether Mojang ships this MC version unobfuscated (26.1 and later). */
    val unobfuscated: Boolean get() = SharedTrees.compare(mcVersion, "26") >= 0

    fun treeDirs(kind: String): List<File> = trees.map { it.resolve(kind) }.filter { it.isDirectory }
}
