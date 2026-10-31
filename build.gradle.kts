plugins {
    java
    `maven-publish`
    id("io.github.goooler.shadow") version "8.1.8"
    id("xyz.jpenilla.run-paper") version "2.3.0"
}

group = "com.minecraftcitiesnetwork"
version = "4.1.1"

repositories {
    mavenCentral()
    maven {
        url = uri("https://repo.codemc.io/repository/maven-public/")
    }

    maven {
        url = uri("https://repo.extendedclip.com/content/repositories/placeholderapi/")
    }
    maven {
        url = uri("https://repo.essentialsx.net/releases/")
    }
    maven {
        url = uri("https://maven.enginehub.org/repo/")
    }
    maven("https://repo.papermc.io/repository/maven-public/")
    maven {
        url = uri("https://jitpack.io")
    }
    maven("https://repo.nexomc.com/releases")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

dependencies {

    // Minecraft Platform
    compileOnly("io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT")

    // Externals APIs
    compileOnly("net.milkbowl.vault:VaultAPI:1.7")
    compileOnly("me.clip:placeholderapi:2.11.6")
    compileOnly("net.essentialsx:EssentialsX:2.21.2")
    compileOnly("com.sk89q.worldedit:worldedit-bukkit:7.3.0")
    compileOnly("com.sk89q.worldguard:worldguard-bukkit:7.0.9")
    compileOnly("com.nexomc:nexo:0.7.0")

    // Spigot library-loader dependencies
    compileOnly("org.xerial:sqlite-jdbc:3.49.1.0")
    compileOnly("org.apache.commons:commons-lang3:3.12.0")
    compileOnly("org.mybatis:mybatis:3.5.19")

    // Other dependencies
    implementation("org.spongepowered:configurate-yaml:4.1.2")
    implementation("org.incendo:cloud-paper:2.0.1")
    implementation("org.incendo:cloud-minecraft-extras:2.0.1")

    testImplementation("org.mockbukkit.mockbukkit:mockbukkit-v1.21:4.3.1")
    testImplementation(platform("org.junit:junit-bom:5.11.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.xerial:sqlite-jdbc:3.49.1.0")
    testImplementation("org.mybatis:mybatis:3.5.19")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks {

    processResources {
        val props = mapOf("version" to project.version.toString())
        inputs.properties(props)
        filteringCharset = "UTF-8"
        filesMatching("plugin.yml") {
            expand(props)
        }
    }

    shadowJar {
        val packageName = "com.minecraftcitiesnetwork.health.libraries."
        relocate("org.spongepowered", packageName + "spongepowered")
        relocate("org.yaml", packageName + "yaml")
        relocate("io.leangen.geantyref", packageName + "geantyref")
        relocate("org.incendo.cloud", packageName + "cloud")
    }

    withType(JavaCompile::class).configureEach {
        options.encoding = Charsets.UTF_8.name()
    }

    test {
        useJUnitPlatform()

        // MockBukkit aborts when a test reaches an unimplemented API method, which JUnit reports as
        // "skipped" and Gradle counts as success. A suite can therefore go green without running,
        // so treat any skip as a build failure and name the tests involved.
        var skipped = 0
        addTestListener(object : TestListener {
            override fun beforeSuite(suite: TestDescriptor) = Unit
            override fun afterSuite(suite: TestDescriptor, result: TestResult) = Unit
            override fun beforeTest(testDescriptor: TestDescriptor) = Unit
            override fun afterTest(testDescriptor: TestDescriptor, result: TestResult) {
                if (result.resultType == TestResult.ResultType.SKIPPED) {
                    skipped++
                    logger.error("Skipped test: {}", testDescriptor)
                }
            }
        })
        doLast {
            if (skipped > 0) {
                throw GradleException(
                    "$skipped test(s) were skipped and did not run. If MockBukkit aborted them on " +
                        "an unimplemented method, test the logic directly instead of through it."
                )
            }
        }
    }

    runServer {
        // Configure the Minecraft version for our task.
        // This is the only required configuration besides applying the plugin.
        // Your plugin's jar (or shadowJar if present) will be used automatically.
        minecraftVersion("1.21.4")

        downloadPlugins {
            github("EssentialsX", "essentials", "2.20.1", "EssentialsX-2.20.1.jar")
            github("MilkBowl", "Vault", "1.7.3", "Vault.jar")
            // WorldEdit 7.3.6
            url("https://mediafilez.forgecdn.net/files/5613/179/worldedit-bukkit-7.3.6.jar")
            // WorldGuard 7.0.11-beta1
            url("https://mediafilez.forgecdn.net/files/5477/815/worldguard-bukkit-7.0.11-beta1-dist.jar")
        }
    }
}

// Lets other plugins compile against Health's events. Credentials come from Gradle properties, as in
// plugin-infrastructure, and snapshots and releases route by version.
publishing {
    repositories {
        maven {
            name = "deploy"
            val snapshot = version.toString().endsWith("-SNAPSHOT")
            val defaultUrl = "https://maven.minecraftcitiesnetwork.com/" + if (snapshot) "snapshots" else "releases"
            url = uri(providers.gradleProperty("deployUrl").getOrElse(defaultUrl))
            credentials {
                username = providers.gradleProperty("deployUsername").orNull
                password = providers.gradleProperty("deployPassword").orNull
            }
        }
    }
    publications {
        create<MavenPublication>("maven") {
            artifactId = "health"
            from(components["java"])
        }
    }
}
