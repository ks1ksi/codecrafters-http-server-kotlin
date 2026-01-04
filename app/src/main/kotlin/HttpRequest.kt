class HttpRequest(
    val method: String,
    val target: String,
    val httpVersion: String,
    val headers: Map<String, String>,
    val body: String,
) {
    override fun toString() =
        """
        method: $method
        target: $target
        headers: ${headers.map { "${it.key}: ${it.value}" }.joinToString()}
        body: $body
        """.trimIndent()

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
                method = method,
                target = target,
                httpVersion = httpVersion,
                headers = headers,
                body = body,
            )
        }
    }
}
