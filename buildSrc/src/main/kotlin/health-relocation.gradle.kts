import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    id("com.gradleup.shadow")
}

// Another plugin may bundle a different version of the same library, so every shaded package moves.
tasks.named<ShadowJar>("shadowJar") {
    val libraries = "com.minecraftcitiesnetwork.health.libraries."
    relocate("org.spongepowered", libraries + "spongepowered")
    relocate("org.yaml", libraries + "yaml")
    relocate("io.leangen.geantyref", libraries + "geantyref")
    relocate("org.incendo.cloud", libraries + "cloud")
    // Without INCLUDE, duplicates are dropped before the merge sees them.
    filesMatching("META-INF/services/**") {
        duplicatesStrategy = DuplicatesStrategy.INCLUDE
    }
    mergeServiceFiles()
}
