import java.net.ServerSocket

fun main() {
    // You can use print statements as follows for debugging, they'll be visible when running tests.
    println("Logs from your program will appear here!")

    // TODO: Uncomment the code below to pass the first stage
    val serverSocket = ServerSocket(4221)
    val ret = "HTTP/1.1 200 OK\\r\\n\\r\\n"

    // Since the tester restarts your program quite often, setting SO_REUSEADDR
    // ensures that we don't run into 'Address already in use' errors
    serverSocket.reuseAddress = true

    val socket = serverSocket.accept() // Wait for connection from client.
    val output = socket.getOutputStream()
    output.write(ret.toByteArray())

    output.flush()
    output.close()
    socket.close()

    println("accepted new connection")
}
