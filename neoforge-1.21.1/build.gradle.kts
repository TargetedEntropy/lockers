plugins {
    id("lockers.neoforge-module")
}

// Versions: the *_1_21_1 entries in gradle.properties.
lockers {
    sharedTrees("all", "1.21.x")
}
