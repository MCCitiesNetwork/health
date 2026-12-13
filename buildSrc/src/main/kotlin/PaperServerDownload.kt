import groovy.json.JsonSlurper
import java.io.File
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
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
        val client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build()

        val buildUrl = "https://fill.papermc.io/v3/projects/paper/versions/$minecraft/builds/$build"
        val info = JsonSlurper().parseText(get(client, buildUrl, HttpResponse.BodyHandlers.ofString()).body()) as Map<*, *>
        val server = (info["downloads"] as Map<*, *>)["server:default"] as Map<*, *>
        val url = server["url"] as String
        val expected = (server["checksums"] as Map<*, *>)["sha256"] as String

        val target = serverJar.get().asFile
        target.parentFile.mkdirs()
        val partial = File(target.parentFile, target.name + ".part")
        try {
            get(client, url, HttpResponse.BodyHandlers.ofFile(partial.toPath()))
            val actual = sha256(partial)
            if (!actual.equals(expected, ignoreCase = true)) {
                throw GradleException("Paper $minecraft build $build from $url has SHA-256 $actual, but Fill states $expected.")
            }
            Files.move(partial.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
        } finally {
            partial.delete()
        }
        logger.lifecycle("Downloaded Paper $minecraft build $build, SHA-256 $expected.")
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

    private fun <T> get(client: HttpClient, url: String, handler: HttpResponse.BodyHandler<T>): HttpResponse<T> {
        val request = HttpRequest.newBuilder(URI.create(url)).header("User-Agent", "gradle-build").GET().build()
        val response = client.send(request, handler)
        if (response.statusCode() != 200) {
            throw GradleException("GET $url returned HTTP ${response.statusCode()}.")
        }
        return response
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(1 shl 16)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}
