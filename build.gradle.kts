plugins {
    id("health-conventions")
    id("health-relocation")
    `maven-publish`
    alias(libs.plugins.run.paper)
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
        filesMatching(listOf("plugin.yml", "paper-plugin.yml", "paper-libraries.txt")) {
            expand(properties)
        }
    }

    runServer {
        minecraftVersion(libs.versions.minecraft.get())
        downloadPlugins {
            url("https://cdn.modrinth.com/data/1u6JkXh5/versions/YFnqiUlL/worldedit-bukkit-7.4.6.jar")
            url("https://cdn.modrinth.com/data/DKY9btbd/versions/fiHLM6oY/worldguard-bukkit-7.0.21.jar")
        }
        // Nexo is a paid plugin, so its jar stays out of the repository. Point at your own copy with
        // -PnexoJar=/path/to/nexo.jar or in ~/.gradle/gradle.properties.
        providers.gradleProperty("nexoJar").orNull?.let { pluginJars.from(file(it)) }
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
