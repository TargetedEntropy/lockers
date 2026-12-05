plugins {
    `kotlin-dsl`
}

dependencies {
    // The loader toolchains the convention plugins apply.
    implementation("net.neoforged:moddev-gradle:${libs.versions.moddev.get()}")
    implementation("net.fabricmc:fabric-loom:${libs.versions.loom.get()}")
}
