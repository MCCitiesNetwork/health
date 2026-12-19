import groovy.json.JsonSlurper
import java.net.http.HttpResponse
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction

/**
 * Downloads one exact Paper server build from Paper's Fill API and checks it against the SHA-256
 * Fill publishes for it. The end-to-end test server runs this jar, so it is the build Health
 * compiles against, not whichever build is newest.
 */
abstract class PaperServerDownload : DefaultTask() {
    /** The catalog's `paper-api` version, `<minecraft>.build.<number>-<channel>`; the build number comes from it. */
    @get:Input
    abstract val paperApiVersion: Property<String>

    @get:Input
    abstract val minecraftVersion: Property<String>

    @get:OutputFile
    abstract val serverJar: RegularFileProperty

    @TaskAction
    fun download() {
        val minecraft = minecraftVersion.get()
        val build = buildNumber(paperApiVersion.get(), minecraft)
        val info = JsonSlurper().parseText(httpGet(
            "https://fill.papermc.io/v3/projects/paper/versions/$minecraft/builds/$build",
            HttpResponse.BodyHandlers.ofString(),
        )) as Map<*, *>
        val server = (info["downloads"] as Map<*, *>)["server:default"] as Map<*, *>
        val checksum = (server["checksums"] as Map<*, *>)["sha256"] as String
        downloadVerified(server["url"] as String, "SHA-256", checksum, serverJar.get().asFile)
    }

    private fun buildNumber(paperApi: String, minecraft: String): String {
        val match = Regex("""^(.+)\.build\.(\d+)-.+$""").matchEntire(paperApi)
            ?: throw GradleException("paper-api version $paperApi is not <minecraft>.build.<number>-<channel>, so it names no Paper build.")
        val (apiMinecraft, build) = match.destructured
        if (apiMinecraft != minecraft) {
            throw GradleException("paper-api $paperApi is for Minecraft $apiMinecraft, but the catalog's minecraft version is $minecraft.")
        }
        return build
    }
}
