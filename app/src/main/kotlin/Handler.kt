import java.nio.file.Files
import kotlin.io.path.Path

class Handler(
    val directory: String,
) {
    val handlerMapping =
        mapOf<String, (HttpRequest) -> HttpResponse>(
            "/" to ::rootHandler,
            "/echo/{message}" to ::echoHandler,
            "/user-agent" to ::userAgentHandler,
            "/files/{filePath}" to ::fileHandler,
        )

    fun rootHandler(httpRequest: HttpRequest): HttpResponse =
        HttpResponse.ok(
            body = "",
            headers = mapOf("Content-Type" to "text/plain"),
        )

    fun echoHandler(httpRequest: HttpRequest): HttpResponse =
        HttpResponse.ok(
            body = httpRequest.attributes.getOrDefault("message", ""),
            headers =
                mapOf(
                    "Content-Type" to "text/plain",
                    "Content-Length" to
                        httpRequest.attributes
                            .getOrDefault("message", "")
                            .length
                            .toString(),
                ),
        )

    fun userAgentHandler(httpRequest: HttpRequest): HttpResponse {
        val body = httpRequest.headers.getOrDefault("User-Agent", "")
        return HttpResponse.ok(
            body = body,
            headers =
                mapOf(
                    "Content-Type" to "text/plain",
                    "Content-Length" to body.length.toString(),
                ),
        )
    }

    fun fileHandler(httpRequest: HttpRequest): HttpResponse {
        val path =
            Path(
                this.directory,
                httpRequest.attributes.getOrDefault("filePath", ""),
            )

        println("File path: $path")

        if (!Files.exists(path) || Files.isDirectory(path)) {
            return HttpResponse.notFound()
        }

        return HttpResponse.ok(
            body =
                Files.readAllBytes(path).toString(
                    Charsets.UTF_8,
                ),
            headers =
                mapOf(
                    "Content-Type" to "application/octet-stream",
                    "Content-Length" to Files.size(path).toString(),
                ),
        )
    }

    fun handle(request: HttpRequest): HttpResponse {
        val target = request.target
        // 1. Direct match
        handlerMapping[target]?.let { handler ->
            return handler(request)
        }

        // 2. Pattern match
        for ((pattern, handler) in handlerMapping) {
            val patternParts = pattern.split("/")
            val targetParts = target.split("/")
            if (patternParts.size != targetParts.size) continue
            val attributes = mutableMapOf<String, String>()
            var isMatch = true
            for (i in patternParts.indices) {
                if (patternParts[i].startsWith("{") && patternParts[i].endsWith("}")) {
                    val key = patternParts[i].substring(1, patternParts[i].length - 1)
                    attributes[key] = targetParts[i]
                } else if (patternParts[i] != targetParts[i]) {
                    isMatch = false
                    break
                }
            }
            if (isMatch) {
                request.attributes.putAll(attributes)
                return handler(request)
            }
        }
        return HttpResponse.notFound()
    }
}
