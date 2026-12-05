plugins {
    id("lockers.neoforge-module")
}

// Versions: the *_26_1_2 entries in gradle.properties.
//
// No Parchment or Accessories build exists for 26.1.2 yet, so neither has a
// property and the convention leaves them out. When Wisp Forest publishes
// Accessories for 26.1.2: add accessories_version_26_1_2, move
// AccessoriesBridge from neoforge-shared/1.21.x to neoforge-shared/all, and
// return it from this module's McCompat.accessoriesBridge().
lockers {
    sharedTrees("all", "since-1.21.4")
}
