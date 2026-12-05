import java.io.File

/**
 * Picks the `shared/<layer>/<tree>` directories a module compiles. A tree's
 * name says which modules get it:
 *
 * - `all`: every module
 * - `since-X`, `before-Y`, `since-X-before-Y`: MC versions in [X, Y)
 * - `only-X`: MC version X exactly
 * - `with-F` / `without-F`: modules that have / lack feature F (e.g.
 *   `accessories`, present when `accessories_version_<mc>` is set)
 *
 * A tree may hold `java/`, `resources/` and `gametest/` (java).
 */
object SharedTrees {

    fun select(sharedDir: File, layers: List<String>, mcVersion: String, features: Set<String>): List<File> =
        layers.flatMap { layer ->
            val dir = sharedDir.resolve(layer)
            (dir.listFiles() ?: emptyArray())
                .filter { it.isDirectory && matches(it.name, mcVersion, features) }
                .sortedBy { it.name }
        }

    fun matches(tree: String, mc: String, features: Set<String>): Boolean {
        if (tree == "all") return true
        if (tree.startsWith("with-")) return tree.removePrefix("with-") in features
        if (tree.startsWith("without-")) return tree.removePrefix("without-") !in features
        if (tree.startsWith("only-")) return compare(mc, tree.removePrefix("only-")) == 0
        val parts = tree.split('-')
        require(parts.size % 2 == 0) { "Unrecognised shared tree name: $tree" }
        return parts.chunked(2).all { (kind, version) ->
            when (kind) {
                "since" -> compare(mc, version) >= 0
                "before" -> compare(mc, version) < 0
                else -> throw IllegalArgumentException("Unrecognised shared tree name: $tree")
            }
        }
    }

    /** Numeric, component-wise: 1.21.10 > 1.21.9, 26.1 > 1.21.11, 1.21 == 1.21.0. */
    fun compare(a: String, b: String): Int {
        val x = a.split('.').map(String::toInt)
        val y = b.split('.').map(String::toInt)
        for (i in 0 until maxOf(x.size, y.size)) {
            val c = x.getOrElse(i) { 0 }.compareTo(y.getOrElse(i) { 0 })
            if (c != 0) return c
        }
        return 0
    }
}
