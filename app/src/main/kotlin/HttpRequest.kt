class HttpRequest(
    val method: String,
    val target: String,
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
            val items = string.split("\r\n")
            val requestLines = items[0].split(" ")
            val headers =
                if (items.size > 1) {
                    items[1].split("\n").associate {
                        val (key, value) = it.split(":")
                        key to value.trim()
                    }
                } else {
                    emptyMap()
                }
            val body =
                if (items.size > 2) {
                    items[2]
                } else {
                    string
                }
            return HttpRequest(
                method = requestLines[0],
                target = requestLines[1],
                headers = headers,
                body = body,
            )
        }
    }
}
