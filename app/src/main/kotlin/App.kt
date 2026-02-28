import java.net.ServerSocket
import java.nio.charset.Charset
import java.util.concurrent.CompletableFuture

fun main(args: Array<String>) {
    // You can use print statements as follows for debugging, they'll be visible when running tests.
    println("Logs from your program will appear here!")

    // TODO: Uncomment the code below to pass the first stage
    val serverSocket =
        ServerSocket(4221).apply {
            // Since the tester restarts your program quite often, setting SO_REUSEADDR
            // ensures that we don't run into 'Address already in use' errors
            reuseAddress = true
        }

    val directory =
        runCatching { args[args.indexOf("--directory") + 1] }
            .getOrElse { "/tmp" }

    val handler =
        Handler(
            directory = directory,
        )

    val supportsEncoding =
        setOf(
            "gzip",
        )

    serverSocket.use {
        while (true) {
            val clientSocket = it.accept()
            CompletableFuture.runAsync {
                clientSocket.use {
                    println("Accepted connection from ${clientSocket.inetAddress.hostAddress}:${clientSocket.port}")

                    val input = clientSocket.getInputStream()
                    val output = clientSocket.getOutputStream()
                    val buffer = ByteArray(1024)
                    val size = input.read(buffer)
                    val text =
                        String(
                            buffer,
                            0,
                            size,
                            Charset.forName("UTF-8"),
                        )

                    val request = HttpRequest.fromString(text)
                    println("request: $request")

                    val encodings =
                        request.headers["Accept-Encoding"]
                            ?.split(",")
                            ?.map { it.trim() }
                            ?.toSet()
                            ?: emptySet()

                    if (encodings.isNotEmpty()) {
                        println("Client supports encodings: $encodings")
                    }

                    val response = handler.handle(request)

                    if (encodings.any { supportsEncoding.contains(it) }) {
                        val encoding = encodings.first { supportsEncoding.contains(it) }
                        response.headers["Content-Encoding"] = encoding
                    }

                    println("response: $response")

                    output.write(response.getBytes())
                    output.flush()
                }
            }
        }
    }
}
