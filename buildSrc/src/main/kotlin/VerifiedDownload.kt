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
 * Downloads one file and refuses it unless its SHA-512 is the one the build names, so a test
 * server built from it is the same on every machine.
 */
abstract class VerifiedDownload : DefaultTask() {
    @get:Input
    abstract val url: Property<String>

    @get:Input
    abstract val sha512: Property<String>

    @get:OutputFile
    abstract val target: RegularFileProperty

    @TaskAction
    fun download() {
        val source = url.get()
        val expected = sha512.get()
        val file = target.get().asFile
        file.parentFile.mkdirs()
        val partial = File(file.parentFile, file.name + ".part")
        try {
            val client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build()
            val request = HttpRequest.newBuilder(URI.create(source)).header("User-Agent", "gradle-build").GET().build()
            val response = client.send(request, HttpResponse.BodyHandlers.ofFile(partial.toPath()))
            if (response.statusCode() != 200) {
                throw GradleException("GET $source returned HTTP ${response.statusCode()}.")
            }
            val actual = sha512(partial)
            if (!actual.equals(expected, ignoreCase = true)) {
                throw GradleException("$source has SHA-512 $actual, but the build expects $expected.")
            }
            Files.move(partial.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING)
        } finally {
            partial.delete()
        }
        logger.lifecycle("Downloaded ${file.name}, SHA-512 $expected.")
    }

    private fun sha512(file: File): String {
        val digest = MessageDigest.getInstance("SHA-512")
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
