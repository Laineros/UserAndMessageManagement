package app.server

import app.controller.Router
import app.repository.LogRepository
import app.util.JsonUtil
import java.io.OutputStreamWriter
import java.net.ServerSocket
import java.net.Socket
import java.nio.charset.StandardCharsets
import java.util.concurrent.Executors

class MiniHttpServer(
    private val port: Int,
    private val router: Router,
    private val logRepository: LogRepository
) {
    private val pool = Executors.newFixedThreadPool(8)

    fun start() {
        ServerSocket(port).use { serverSocket ->
            println("Server started on port $port")
            while (true) {
                val clientSocket = serverSocket.accept()
                pool.submit {
                    handleClient(clientSocket)
                }
            }
        }
    }

    private fun handleClient(socket: Socket) {
        socket.use { client ->
            try {
                val request = HttpParser.parse(client.getInputStream())
                val routeResult = if (request == null) {
                    RouteResult(
                        response = HttpResponse(400, "Bad Request", JsonUtil.errorToJson("Invalid request")),
                        user = "guest"
                    )
                } else {
                    router.route(request)
                }

                val method = request?.method ?: "UNKNOWN"
                val path = request?.path ?: "UNKNOWN"
                logRepository.log(method = method, path = path, user = routeResult.user)

                val writer = OutputStreamWriter(client.getOutputStream(), StandardCharsets.UTF_8)
                writer.write(routeResult.response.toRawResponse())
                writer.flush()
            } catch (_: Exception) {
                val writer = OutputStreamWriter(client.getOutputStream(), StandardCharsets.UTF_8)
                val response = HttpResponse(
                    statusCode = 500,
                    statusText = "Internal Server Error",
                    body = JsonUtil.errorToJson("Internal server error")
                )
                writer.write(response.toRawResponse())
                writer.flush()
            }
        }
    }
}
