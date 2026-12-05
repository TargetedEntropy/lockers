plugins {
    `kotlin-dsl`
}

dependencies {
    // Puts the ModDevGradle plugin on the classpath of the convention plugin.
    implementation("net.neoforged:moddev-gradle:${libs.versions.moddev.get()}")
}
