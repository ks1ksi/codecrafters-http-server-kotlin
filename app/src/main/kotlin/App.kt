import java.net.ServerSocket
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

    val generalHandler =
        GeneralHandler(
            directory = directory,
        )

    val handler =
        GzipCompressProxyHandler(
            handler = generalHandler,
        )

    serverSocket.use {
        while (true) {
            val clientSocket = it.accept()
            CompletableFuture.runAsync {
                runCatching {
                    clientSocket.use {
                        clientSocket.soTimeout = 5000
                        println("Accepted connection from ${clientSocket.inetAddress.hostAddress}:${clientSocket.port}")

                        val input = clientSocket.getInputStream()
                        val output = clientSocket.getOutputStream()
                        val buffer = ByteArray(1024)

                        while (true) {
                            val size = input.read(buffer)
                            if (size == -1) {
                                println(
                                    "Client ${clientSocket.inetAddress.hostAddress}:${clientSocket.port} closed the connection",
                                )
                                break
                            }
                            val bytes = buffer.copyOfRange(0, size)
                            val request = HttpRequest.fromByteArray(bytes)

                            println("request: $request")
                            val response = handler.handle(request)
                            println("response: $response.to")

                            if (request.headers["Connection"]?.lowercase() == "close") {
                                println(
                                    "Client ${clientSocket.inetAddress.hostAddress}:${clientSocket.port} requested to close the connection",
                                )
                                response.headers["Connection"] = "close"
                                output.write(response.getBytes())
                                output.flush()
                                break
                            }

                            output.write(response.getBytes())
                            output.flush()
                        }
                    }
                }.onFailure { e ->
                    println("Error handling client connection: ${e.message}")
                }
            }
        }
    }
}
