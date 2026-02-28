class HttpResponse(
    val statusCode: HttpStatusCode,
    val headers: MutableMap<String, String>,
    var body: ByteArray,
) {
    companion object {
        fun ok(
            bodyBytes: ByteArray = ByteArray(0),
            headers: MutableMap<String, String> = HashMap(),
        ) = HttpResponse(HttpStatusCode.OK, headers, bodyBytes)

        fun created(
            bodyBytes: ByteArray = ByteArray(0),
            headers: MutableMap<String, String> = HashMap(),
        ) = HttpResponse(HttpStatusCode.CREATED, headers, bodyBytes)

        fun notFound(
            bodyBytes: ByteArray = ByteArray(0),
            headers: MutableMap<String, String> = HashMap(),
        ) = HttpResponse(HttpStatusCode.NOT_FOUND, headers, bodyBytes)

        fun badRequest(
            bodyBytes: ByteArray = ByteArray(0),
            headers: MutableMap<String, String> = HashMap(),
        ) = HttpResponse(HttpStatusCode.BAD_REQUEST, headers, bodyBytes)

        fun internalServerError(
            bodyBytes: ByteArray = ByteArray(0),
            headers: MutableMap<String, String> = HashMap(),
        ) = HttpResponse(HttpStatusCode.INTERNAL_SERVER_ERROR, headers, bodyBytes)
    }

    fun getBytes(): ByteArray {
        val headerBytes =
            buildString {
                append("HTTP/1.1 ${statusCode.code} ${statusCode.description}\r\n")
                headers.forEach { (key, value) ->
                    append("$key: $value\r\n")
                }
                append("\r\n")
            }.toByteArray(Charsets.UTF_8)

        return headerBytes + body
    }

    override fun toString(): String =
        buildString {
            append("HTTP/1.1 ${statusCode.code} ${statusCode.description}\r\n")
            headers.forEach { (key, value) ->
                append("$key: $value\r\n")
            }
            append("\r\n")
            append(String(body, Charsets.UTF_8))
        }
}
