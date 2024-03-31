plugins {
    java
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

val changeBuildDir = false

group = "tr.zeltuv"
version = "1.0"

repositories {
    mavenLocal()
    mavenCentral()
    maven {
        url = uri("https://repo.codemc.io/repository/maven-public/")
    }

    maven {
        url = uri("https://repo.extendedclip.com/content/repositories/placeholderapi/")
    }

}

dependencies {
    compileOnly(fileTree("libs"))
    compileOnly("net.milkbowl.vault:VaultAPI:1.7")
    compileOnly("org.spigotmc:spigot:1.19.4-R0.1-SNAPSHOT")

    compileOnly("org.apache.commons:commons-lang3:3.12.0")
    compileOnly("com.zaxxer:HikariCP:5.0.1")
    compileOnly("com.mysql:mysql-connector-j:8.2.0")
    compileOnly("com.google.code.gson:gson:2.10.1")
    compileOnly("me.clip:placeholderapi:2.11.3")

    implementation("de.tr7zw:item-nbt-api:2.12.2")
    //implementation "com.zaxxer:HikariCP:4.0.2"

    testImplementation("org.junit.jupiter:junit-jupiter-api:5.8.2")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:5.8.2")
}

tasks {
    shadowJar {
        archiveClassifier.set("")
        archiveVersion.set("")
        /*
            [origin: "de.tr7zw", name: "nbtapi"],
          [origin: "org.apache", name: "apache"],
            [origin: "dev.jorel.commandapi", name: "cmdapi"],
              [origin: "org.slf4j", name: "slf4j"],
            [origin: "org.checkerframework", name: "checkerframework"],
              [origin: "org.bson", name: "bson"],
              [origin: "com.zaxxer", name: "hikari"],
              [origin: "com.mongodb", name: "mongodb"],
             [origin: "org.sqlite", name: "sqlite"],
        ]
        */

        val packageName = "tr.zeltuv.democracy.loader."

        relocate("de.tr7zw", packageName + "nbtapi")

        if (changeBuildDir) {
            destinationDirectory.set(file("C:\\Users\\zeltu\\Local Servers\\Server-1.20.4\\plugins"))
        }
    }

    withType(JavaCompile::class).configureEach {
        options.encoding = Charsets.UTF_8.name()
    }

    test {
        useJUnitPlatform()
    }
}