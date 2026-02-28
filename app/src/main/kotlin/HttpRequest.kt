class HttpRequest(
    val method: HttpMethod,
    val target: String,
    val headers: Map<String, String>,
    var body: ByteArray,
) {
    val attributes = mutableMapOf<String, String>()

    override fun toString() =
        buildString {
            append("${method.name} $target HTTP/1.1\r\n")
            headers.forEach { (key, value) ->
                append("$key: $value\r\n")
            }
            append("\r\n")
            append(String(body, Charsets.UTF_8))
        }

    companion object {
        fun fromByteArray(bytes: ByteArray): HttpRequest {
            var boundaryIndex = -1
            // 헤더와 바디를 구분하는 "\r\n\r\n" (13, 10, 13, 10)의 위치를 찾습니다.
            for (i in 0 until bytes.size - 3) {
                if (bytes[i] == 13.toByte() && bytes[i + 1] == 10.toByte() &&
                    bytes[i + 2] == 13.toByte() && bytes[i + 3] == 10.toByte()
                ) {
                    boundaryIndex = i
                    break
                }
            }

            val headerBytes: ByteArray
            val bodyBytes: ByteArray

            if (boundaryIndex != -1) {
                headerBytes = bytes.copyOfRange(0, boundaryIndex)
                bodyBytes = bytes.copyOfRange(boundaryIndex + 4, bytes.size)
            } else {
                headerBytes = bytes
                bodyBytes = ByteArray(0)
            }

            val headerString = String(headerBytes, Charsets.UTF_8)
            val lines = headerString.split("\r\n")

            val requestLine = lines.first()
            val (method, target, _) = requestLine.split(" ", limit = 3)

            val headers =
                lines
                    .drop(1)
                    .filter { it.isNotBlank() }
                    .associate { line ->
                        val parts = line.split(":", limit = 2)
                        parts[0].trim() to (parts.getOrNull(1)?.trim() ?: "")
                    }

            return HttpRequest(
                method = HttpMethod.valueOf(method),
                target = target,
                headers = headers,
                body = bodyBytes,
            )
        }
    }
}
