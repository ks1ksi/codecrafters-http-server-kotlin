class HttpRequest(
    val method: HttpMethod,
    val target: String,
    val headers: Map<String, String>,
    var body: String,
) {
    val attributes = mutableMapOf<String, String>()

    override fun toString() =
        buildString {
            append("${method.name} $target HTTP/1.1\r\n")
            headers.forEach { (key, value) ->
                append("$key: $value\r\n")
            }
            append("\r\n")
            append(body)
        }

    companion object {
        fun fromString(string: String): HttpRequest {
            val (nonBody, body) = string.split("\r\n\r\n", limit = 2)
            val (requestLine, header) = nonBody.split("\r\n", limit = 2)
            val (method, target, httpVersion) = requestLine.split(" ", limit = 3)
            val headers =
                header
                    .lines()
                    .associate {
                        val (key, value) = it.split(": ", limit = 2)
                        key to value
                    }

            return HttpRequest(
                method = HttpMethod.valueOf(method),
                target = target,
                headers = headers,
                body = body,
            )
        }
    }
}
