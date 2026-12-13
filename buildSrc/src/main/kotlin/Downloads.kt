import java.io.File
import java.io.OutputStream
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.DigestInputStream
import java.security.MessageDigest
import java.util.HexFormat
import org.gradle.api.GradleException

/** Fetches [url] into [target] unless its [algorithm] checksum differs. A target that already matches is kept. */
internal fun downloadVerified(url: String, algorithm: String, checksum: String, target: File) {
    if (target.isFile && checksum(target, algorithm).equals(checksum, ignoreCase = true)) {
        return
    }
    target.parentFile.mkdirs()
    val partial = File(target.parentFile, target.name + ".part")
    try {
        httpGet(url, HttpResponse.BodyHandlers.ofFile(partial.toPath()))
        val actual = checksum(partial, algorithm)
        if (!actual.equals(checksum, ignoreCase = true)) {
            throw GradleException("$url has $algorithm $actual, but $checksum was expected.")
        }
        Files.move(partial.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
    } finally {
        partial.delete()
    }
}

internal fun <T> httpGet(url: String, handler: HttpResponse.BodyHandler<T>): T {
    val client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build()
    val request = HttpRequest.newBuilder(URI.create(url)).header("User-Agent", "gradle-build").GET().build()
    val response = client.send(request, handler)
    if (response.statusCode() != 200) {
        throw GradleException("GET $url returned HTTP ${response.statusCode()}.")
    }
    return response.body()
}

private fun checksum(file: File, algorithm: String): String {
    val digest = MessageDigest.getInstance(algorithm)
    DigestInputStream(file.inputStream(), digest).use { it.transferTo(OutputStream.nullOutputStream()) }
    return HexFormat.of().formatHex(digest.digest())
}
