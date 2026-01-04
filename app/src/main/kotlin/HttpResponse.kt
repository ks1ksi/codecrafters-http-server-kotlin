class HttpResponse(
    val statusCode: Int,
    val body: String,
    val headers: Map<String, String>,
) {
    companion object {
        fun ok(
            body: String = "",
            headers: Map<String, String> = emptyMap(),
        ) = HttpResponse(
            statusCode = 200,
            body = body,
            headers = headers,
        )

        fun notFound(
            body: String = "",
            headers: Map<String, String> = emptyMap(),
        ) = HttpResponse(
            statusCode = 404,
            body = body,
            headers = headers,
        )
    }

    override fun toString() =
        buildString {
            append("HTTP/1.1 $statusCode ${statusMessage(statusCode)}\r\n")
            headers.forEach { (key, value) ->
                append("$key: $value\r\n")
            }
            append("\r\n")
            append(body)
        }

    private fun statusMessage(code: Int): String =
        when (code) {
            200 -> "OK"
            404 -> "Not Found"
            500 -> "Internal Server Error"
            else -> "Unknown Status"
        }
}
