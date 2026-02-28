import java.nio.file.Files
import kotlin.io.path.Path

class GeneralHandler(
    val directory: String,
) : Handler {
    override fun handle(request: HttpRequest): HttpResponse {
        // 1. Direct match
        handlerMapping[
            Pair(
                request.method,
                request.target,
            ),
        ]?.let { handler ->
            println("handler for ${request.method} ${request.target} found: $handler")
            return handler(request)
        }

        // 2. Pattern match
        for ((methodAndPattern, handler) in handlerMapping.filter {
            it.key.first == request.method
        }) {
            val target = request.target
            val pattern = methodAndPattern.second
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
                println("handler for ${request.method} ${request.target} found: $handler")
                return handler(request)
            }
        }
        return HttpResponse.notFound()
    }

    private val handlerMapping =
        mapOf<Pair<HttpMethod, String>, (HttpRequest) -> HttpResponse>(
            Pair(HttpMethod.GET, "/") to ::rootHandler,
            Pair(HttpMethod.GET, "/echo/{message}") to ::echoHandler,
            Pair(HttpMethod.GET, "/user-agent") to ::userAgentHandler,
            Pair(HttpMethod.GET, "/files/{filePath}") to ::fileHandler,
            Pair(HttpMethod.POST, "/files/{filePath}") to ::fileUploadHandler,
        )

    private fun rootHandler(httpRequest: HttpRequest): HttpResponse =
        HttpResponse.ok(
            body = "",
            headers = mutableMapOf("Content-Type" to "text/plain"),
        )

    private fun echoHandler(httpRequest: HttpRequest): HttpResponse =
        HttpResponse.ok(
            body = httpRequest.attributes.getOrDefault("message", ""),
            headers =
                mutableMapOf(
                    "Content-Type" to "text/plain",
                    "Content-Length" to
                        httpRequest.attributes
                            .getOrDefault("message", "")
                            .length
                            .toString(),
                ),
        )

    private fun userAgentHandler(httpRequest: HttpRequest): HttpResponse {
        val body = httpRequest.headers.getOrDefault("User-Agent", "")
        return HttpResponse.ok(
            body = body,
            headers =
                mutableMapOf(
                    "Content-Type" to "text/plain",
                    "Content-Length" to body.length.toString(),
                ),
        )
    }

    private fun fileHandler(httpRequest: HttpRequest): HttpResponse {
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
                mutableMapOf(
                    "Content-Type" to "application/octet-stream",
                    "Content-Length" to Files.size(path).toString(),
                ),
        )
    }

    private fun fileUploadHandler(httpRequest: HttpRequest): HttpResponse {
        val path =
            Path(
                this.directory,
                httpRequest.attributes.getOrDefault("filePath", ""),
            )

        println("File path: $path")

        runCatching {
            Files.write(path, httpRequest.body.toByteArray())
        }.onFailure {
            return HttpResponse.internalServerError()
        }

        return HttpResponse.created()
    }
}
