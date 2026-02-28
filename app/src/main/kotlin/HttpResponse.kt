class HttpResponse(
    val statusCode: HttpStatusCode,
    val body: String,
    val headers: MutableMap<String, String>,
) {
    companion object {
        fun ok(
            body: String = "",
            headers: MutableMap<String, String> = HashMap(),
        ) = HttpResponse(
            statusCode = HttpStatusCode.OK,
            body = body,
            headers = headers,
        )

        fun created(
            body: String = "",
            headers: MutableMap<String, String> = HashMap(),
        ) = HttpResponse(
            statusCode = HttpStatusCode.CREATED,
            body = body,
            headers = headers,
        )

        fun notFound(
            body: String = "",
            headers: MutableMap<String, String> = HashMap(),
        ) = HttpResponse(
            statusCode = HttpStatusCode.NOT_FOUND,
            body = body,
            headers = headers,
        )

        fun internalServerError(
            body: String = "",
            headers: MutableMap<String, String> = HashMap(),
        ) = HttpResponse(
            statusCode = HttpStatusCode.INTERNAL_SERVER_ERROR,
            body = body,
            headers = headers,
        )
    }

    fun getBytes() = toString().toByteArray()

    override fun toString() =
        buildString {
            append("HTTP/1.1 ${statusCode.code} ${statusCode.description}\r\n")
            headers.forEach { (key, value) ->
                append("$key: $value\r\n")
            }
            append("\r\n")
            append(body)
        }
}
