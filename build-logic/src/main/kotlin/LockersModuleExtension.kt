import org.gradle.api.Project
import org.gradle.api.tasks.SourceSetContainer
import javax.inject.Inject

/** The `lockers { }` block of a `neoforge-<mc>` module. */
abstract class LockersModuleExtension @Inject constructor(private val project: Project) {

    /**
     * Compile these `neoforge-shared/<tree>` source trees into the module: each
     * tree's `main/java` into `main`, and its `gametest/java`, if it has one,
     * into `gametest`.
     */
    fun sharedTrees(vararg trees: String) {
        val sourceSets = project.extensions.getByType(SourceSetContainer::class.java)
        for (tree in trees) {
            val root = project.rootProject.layout.projectDirectory.dir("neoforge-shared/$tree")
            sourceSets.getByName("main").java.srcDir(root.dir("main/java"))
            val gametest = root.dir("gametest/java")
            if (gametest.asFile.isDirectory) sourceSets.getByName("gametest").java.srcDir(gametest)
        }
    }
}
