plugins {
    java
    checkstyle
}

// Precompiled script plugins cannot use the generated `libs` accessors, so the catalog is read by name.
val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

group = "com.minecraftcitiesnetwork"
version = providers.gradleProperty("version").get()

val targetJavaVersion = libs.findVersion("java").get().requiredVersion.toInt()

java.toolchain.languageVersion.set(JavaLanguageVersion.of(targetJavaVersion))

dependencies {
    compileOnly(libs.findLibrary("annotations").get())
    testCompileOnly(libs.findLibrary("annotations").get())
    testImplementation(platform(libs.findLibrary("junit-bom").get()))
    testImplementation(libs.findLibrary("junit-jupiter").get())
    testRuntimeOnly(libs.findLibrary("junit-platform-launcher").get())
}

checkstyle {
    toolVersion = libs.findVersion("checkstyle").get().requiredVersion
    configDirectory.set(rootProject.layout.projectDirectory.dir("config/checkstyle"))
}

tasks {
    withType<JavaCompile>().configureEach {
        options.release.set(targetJavaVersion)
        options.encoding = "UTF-8"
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
}
