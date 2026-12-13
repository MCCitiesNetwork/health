plugins {
    `kotlin-dsl`
}

repositories {
    mavenCentral()
    gradlePluginPortal()
}

dependencies {
    // Puts Shadow on the build script's classpath, so health-relocation can configure shadowJar.
    implementation(libs.shadow.gradle.plugin)
}
