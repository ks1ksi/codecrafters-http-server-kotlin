import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

fun gzipCompress(input: ByteArray): ByteArray {
    val outputStream = ByteArrayOutputStream()
    GZIPOutputStream(outputStream).use { it.write(input) }
    return outputStream.toByteArray()
}

fun gzipDecompress(input: ByteArray): ByteArray {
    val inputStream = ByteArrayInputStream(input)
    GZIPInputStream(inputStream).use { return it.bufferedReader().readText().toByteArray(Charsets.UTF_8) }
}

fun getEncodingFunction(encoding: String): ((ByteArray) -> ByteArray)? =
    when (encoding) {
        "gzip" -> ::gzipCompress
        else -> null
    }

fun getDecodingFunction(encoding: String): ((ByteArray) -> ByteArray)? =
    when (encoding) {
        "gzip" -> ::gzipDecompress
        else -> null
    }

val supportedEncodings = setOf("gzip")

class GzipCompressProxyHandler(
    private val handler: Handler,
) : Handler {
    override fun handle(request: HttpRequest): HttpResponse {
        val encodingType =
            request.headers["Accept-Encoding"]
                ?.split(",")
                ?.map { it.trim() }
                ?.firstOrNull { supportedEncodings.contains(it) }

        println("Requested encoding: $encodingType")

        val response = handler.handle(request)

        if (encodingType != null) {
            response.body =
                getEncodingFunction(encodingType)?.invoke(response.body) ?: response.body
            response.headers["Content-Encoding"] = encodingType
            response.headers["Content-Length"] = response.body.size.toString()
        }

        return response
    }
}
