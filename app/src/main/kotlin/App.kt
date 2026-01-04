import java.net.ServerSocket
import java.nio.charset.Charset

fun main() {
    // You can use print statements as follows for debugging, they'll be visible when running tests.
    println("Logs from your program will appear here!")

    // TODO: Uncomment the code below to pass the first stage
    val serverSocket =
        ServerSocket(4221).apply {
            // Since the tester restarts your program quite often, setting SO_REUSEADDR
            // ensures that we don't run into 'Address already in use' errors
            reuseAddress = true
        }

    val allowSet =
        setOf(
            "/",
            "/echo/{message}",
        )

    val ok = "HTTP/1.1 200 OK\r\n\r\n"
    val notFound = "HTTP/1.1 404 Not Found\r\n\r\n"

    serverSocket.use {
        val clientSocket = it.accept()
        clientSocket.use {
            println("Accepted connection from ${clientSocket.inetAddress.hostAddress}:${clientSocket.port}")

            val input = clientSocket.getInputStream()
            val output = clientSocket.getOutputStream()
            val buffer = ByteArray(1024)
            input.read(buffer)
            val text = buffer.toString(Charset.defaultCharset())

            val request = HttpRequest.fromString(text)
            println("request: $request")

            if (allowSet.contains(request.target)) {
                output.write(ok.toByteArray())
            } else {
                output.write(notFound.toByteArray())
            }
            output.flush()
        }
    }

    println("accepted new connection")
}
