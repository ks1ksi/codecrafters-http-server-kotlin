import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

fun gzipCompress(input: String): ByteArray {
    val outputStream = ByteArrayOutputStream()
    GZIPOutputStream(outputStream).use { it.write(input.toByteArray()) }
    return outputStream.toByteArray()
}

fun gzipDecompress(input: ByteArray): String {
    val inputStream = ByteArrayInputStream(input)
    GZIPInputStream(inputStream).use { return it.bufferedReader().readText() }
}

fun getEncodingFunction(encoding: String): ((String) -> ByteArray)? =
    when (encoding) {
        "gzip" -> ::gzipCompress
        else -> null
    }

fun getDecodingFunction(encoding: String): ((ByteArray) -> String)? =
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
                getEncodingFunction(encodingType)?.invoke(response.body)?.let { String(it) } ?: response.body
            response.headers["Content-Encoding"] = encodingType
        }

        return response
    }
}
