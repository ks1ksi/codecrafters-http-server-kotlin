import java.net.ServerSocket

fun main() {
    // You can use print statements as follows for debugging, they'll be visible when running tests.
    println("Logs from your program will appear here!")

    // TODO: Uncomment the code below to pass the first stage
    val serverSocket = ServerSocket(4221).apply {
        // Since the tester restarts your program quite often, setting SO_REUSEADDR
        // ensures that we don't run into 'Address already in use' errors
        reuseAddress = true
    }

    val ret = "HTTP/1.1 200 OK\r\n\r\n"
    serverSocket.use {
        val clientSocket = it.accept()
        clientSocket.use {
            println("Accepted connection from ${clientSocket.inetAddress.hostAddress}:${clientSocket.port}")
            val outputStream = clientSocket.outputStream
            outputStream.write(ret.toByteArray())
            outputStream.flush()
        }
    }

    println("accepted new connection")
}
