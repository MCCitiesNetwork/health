import java.io.File
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.util.zip.ZipFile
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

/**
 * Downloads the Mojang server jar a Paper jar patches on its first start, which Paper would otherwise
 * fetch itself. Plugwright allows a server 120 seconds to start, and on a slow connection that
 * download alone takes longer. The address, checksum and file name all come from the Paper jar.
 */
abstract class MinecraftServerDownload : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val paperJar: RegularFileProperty

    /** Holds the one jar, under the name Paper looks for in its `cache` folder. */
    @get:OutputDirectory
    abstract val cacheDir: DirectoryProperty

    @TaskAction
    fun download() {
        val context = ZipFile(paperJar.get().asFile).use { zip ->
            val entry = zip.getEntry("META-INF/download-context")
                ?: throw GradleException("${paperJar.get().asFile} does not name a Mojang server jar.")
            zip.getInputStream(entry).bufferedReader().use { it.readText() }.trim()
        }
        val fields = context.split('\t')
        if (fields.size != 3) {
            throw GradleException("Expected a checksum, an address and a file name in download-context, but got: $context")
        }
        val (expected, url, name) = fields

        val directory = cacheDir.get().asFile
        directory.listFiles()?.forEach { it.delete() }
        val partial = File(temporaryDir, "$name.part")
        try {
            val client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build()
            val request = HttpRequest.newBuilder(URI.create(url)).header("User-Agent", "gradle-build").GET().build()
            val response = client.send(request, HttpResponse.BodyHandlers.ofFile(partial.toPath()))
            if (response.statusCode() != 200) {
                throw GradleException("GET $url returned HTTP ${response.statusCode()}.")
            }
            val actual = sha256(partial)
            if (!actual.equals(expected, ignoreCase = true)) {
                throw GradleException("$url has SHA-256 $actual, but Paper expects $expected.")
            }
            Files.move(partial.toPath(), File(directory, name).toPath(), StandardCopyOption.REPLACE_EXISTING)
        } finally {
            partial.delete()
        }
        logger.lifecycle("Downloaded $name, SHA-256 $expected.")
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
