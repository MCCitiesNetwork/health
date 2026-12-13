import me.drownek.plugwright.local.LocalMode

plugins {
    id("health-conventions")
    id("health-relocation")
    `maven-publish`
    alias(libs.plugins.run.paper)
    alias(libs.plugins.plugwright)
}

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

dependencies {
    compileOnly(libs.paper.api)

    // Other plugins
    compileOnly(libs.placeholderapi)
    compileOnly(libs.essentials)
    compileOnly(libs.worldedit)
    compileOnly(libs.worldguard)
    compileOnly(libs.nexo)

    // Resolved at server start, see paper-libraries.txt
    compileOnly(libs.sqlite)
    compileOnly(libs.mybatis)

    // Shaded
    implementation(libs.configurate.yaml)
    implementation(libs.cloud.paper)
    implementation(libs.cloud.minecraft.extras)

    testImplementation(libs.paper.api)
    testImplementation(libs.mockbukkit)
    testImplementation(libs.sqlite)
    testImplementation(libs.mybatis)
}

tasks {
    build {
        dependsOn(shadowJar)
    }

    processResources {
        val properties = mapOf(
            "version" to project.version.toString(),
            "sqlite" to libs.versions.sqlite.get(),
            "mybatis" to libs.versions.mybatis.get(),
        )
        // Declared as inputs so a version change expands the files again.
        inputs.properties(properties)
        filteringCharset = "UTF-8"
        filesMatching(listOf("paper-plugin.yml", "paper-libraries.txt")) {
            expand(properties)
        }
    }
}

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

// Live-server tests: ./gradlew plugwrightTest -PacceptMinecraftEula=true -PnexoJar=/path/to/nexo.jar
// A separate task, never wired into test, check or build. See src/test/e2e/README.md.
//
// Plugwright accepts the Minecraft EULA by default. Only the person running the tests may, so the
// value always comes from their -PacceptMinecraftEula, and the server tasks refuse to start without it.
val acceptMinecraftEula = providers.gradleProperty("acceptMinecraftEula").map(String::toBoolean).orElse(false)
val nexoJar = providers.gradleProperty("nexoJar")

val e2eLocal = plugwright.environments.create("local", LocalMode) {
    minecraftVersion.set(libs.versions.minecraft.get())
    acceptEula.set(acceptMinecraftEula)
}

plugwright {
    testsDir.set(file("src/test/e2e"))
}

// A test-only plugin that reports what neither a player nor the console can see. Never shipped.
val e2eProbe: SourceSet by sourceSets.creating {
    compileClasspath += sourceSets.main.get().output
}

dependencies {
    "e2eProbeCompileOnly"(libs.paper.api)
    "e2eProbeCompileOnly"(libs.annotations)
}

val e2eProbeJar = tasks.register<Jar>("e2eProbeJar") {
    description = "Builds the end-to-end probe plugin."
    archiveClassifier = "e2e-probe"
    destinationDirectory = layout.buildDirectory.dir("e2e/probe")
    from(e2eProbe.output)
}

// Kept in the Gradle user home, so `clean` does not fetch 200 MB again.
val e2eDownloads = gradle.gradleUserHomeDir.resolve("caches/health-e2e")

// The Paper build Health compiles against, not the newest one plugwright would download.
val e2ePaperServer = tasks.register<PaperServerDownload>("e2ePaperServer") {
    description = "Downloads the Paper server build named by the catalog's paper-api version."
    paperApiVersion.set(libs.versions.paper.api)
    minecraftVersion.set(libs.versions.minecraft)
    serverJar.set(e2eDownloads.resolve("paper-${libs.versions.paper.api.get()}.jar"))
}

// Paper downloads and patches Mojang's server on its first start. Done here because plugwright allows
// a server 120 seconds to start, and on a slow connection that download alone takes longer.
val e2ePaperUnpacked = tasks.register<JavaExec>("e2ePaperUnpacked") {
    description = "Has the Paper server fetch and patch what it needs, without starting it."
    val directory = e2eDownloads.resolve("unpacked-${libs.versions.paper.api.get()}")
    classpath(e2ePaperServer.flatMap { it.serverJar })
    systemProperty("paperclip.patchonly", "true")
    javaLauncher = javaToolchains.launcherFor(java.toolchain)
    workingDir = directory
    outputs.dir(directory)
    doFirst { directory.mkdirs() }
}

fun e2ePlugin(plugin: String, address: String, checksum: String) =
    tasks.register<VerifiedDownload>("e2e$plugin") {
        description = "Downloads $plugin for the end-to-end test server."
        url.set(address)
        sha512.set(checksum)
        target.set(e2eDownloads.resolve(address.substringAfterLast('/')))
    }

val modrinth = "https://cdn.modrinth.com/data"
val worldEdit = e2ePlugin(
    "WorldEdit",
    "$modrinth/1u6JkXh5/versions/YFnqiUlL/worldedit-bukkit-${libs.versions.worldedit.get()}.jar",
    "1fe3975132857093f971fed9efc601299bfa76fa7885f52a542fee41e7a0165c" +
        "a9cb3cbcf5ae244474887d774d650b0db6f8f79aa80f98b245dea44f1c1b4152",
)
val worldGuard = e2ePlugin(
    "WorldGuard",
    "$modrinth/DKY9btbd/versions/fiHLM6oY/worldguard-bukkit-${libs.versions.worldguard.get()}.jar",
    "4253b97627f93ea007d91e977c15f5f4a3219865589083fa3b523d8b15a2cfe2" +
        "6d71076c8eb98c0122e7fde618ad3fc44cb986dbd40a222f09678b91a98245c2",
)
val e2ePlugins = listOf(
    worldEdit,
    worldGuard,
    e2ePlugin(
        "LuckPerms",
        "$modrinth/Vebnzrzj/versions/b0mk8uS6/LuckPerms-Bukkit-${libs.versions.e2e.luckperms.get()}.jar",
        "188a91f0a543d23bfda32385fca6db63d61e49c8a422bd452a260bd9cbc6a7d7" +
            "fe45071199e9fca8f3ce43c2b41ee84fd315bd15464577028ff3951a7d4fab27",
    ),
    e2ePlugin(
        "PlaceholderApi",
        "$modrinth/lKEzGugV/versions/pIvQcXW8/PlaceholderAPI-${libs.versions.placeholderapi.get()}.jar",
        "f048d55b633fd816c08e2e4472bd54a75fc4d13534682e6e7745408253d2f393" +
            "706efdc389d12ca2cf28d4dc035a9afdda3eed9ecde51c7e332831391d9b6479",
    ),
    e2ePlugin(
        "Essentials",
        "$modrinth/hXiIvTyT/versions/nY6VN1XH/EssentialsX-${libs.versions.e2e.essentials.get()}.jar",
        "472ecf71924801723643ca6e1f9931297de5aa0874a544f8a719e2e2f7c81af8" +
            "1ef7bcbd38b6e43f0260a9dae6abe42c97907e70e2430e326ff8cff12ebd61cf",
    ),
)

// Runs after plugwright's clean and before its provision. Plugwright keeps a server.jar whose
// .minecraft-version names the requested version, so it runs the pinned build.
val e2eStage = tasks.register<Sync>("e2eStage") {
    description = "Stages the pinned Paper server, its plugins and the test fixtures."
    mustRunAfter("plugwrightCleanLocal")
    val minecraft = libs.versions.minecraft.get()
    into(e2eLocal.runDir)
    from("src/test/e2e/fixtures/server")
    from(e2ePaperServer.flatMap { it.serverJar }) { rename { "server.jar" } }
    from(e2ePaperUnpacked)
    into("plugins") {
        e2ePlugins.forEach { plugin -> from(plugin.flatMap { it.target }) }
        from(e2eProbeJar)
        // Paid, so never downloaded or committed: the person running the tests names their copy.
        from(nexoJar) { rename { "nexo.jar" } }
    }
    doLast { destinationDir.resolve(".minecraft-version").writeText(minecraft) }
}

tasks.runServer {
    minecraftVersion(libs.versions.minecraft.get())
    pluginJars.from(worldEdit.flatMap { it.target }, worldGuard.flatMap { it.target })
    // Nexo is a paid plugin, so its jar stays out of the repository. Point at your own copy with
    // -PnexoJar=/path/to/nexo.jar or in ~/.gradle/gradle.properties.
    nexoJar.orNull?.let { pluginJars.from(file(it)) }
}

// Plugwright registers its tasks late, so they are matched by name.
tasks.matching { it.name == "plugwrightProvisionLocal" }.configureEach {
    dependsOn(e2eStage)
}

// Checked once the task graph is known, so a run that cannot work stops before anything downloads.
val e2eServerTasks = setOf("plugwrightProvisionLocal", "plugwrightRunServerLocal")
gradle.taskGraph.whenReady {
    if (allTasks.any { it.project == project && it.name in e2eServerTasks }) {
        if (!acceptMinecraftEula.get()) {
            throw GradleException(
                "The test server needs the Minecraft EULA (https://aka.ms/MinecraftEULA) accepted. " +
                    "Pass -PacceptMinecraftEula=true to accept it for this run."
            )
        }
        if (!nexoJar.isPresent) {
            throw GradleException("The test server needs Nexo. Pass -PnexoJar=/path/to/nexo.jar.")
        }
    }
}
