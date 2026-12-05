plugins {
    id("lockers.neoforge-module")
}

// Versions: the *_1_21_4 entries in gradle.properties.
lockers {
    sharedTrees("all", "1.21.x", "since-1.21.4")
}
