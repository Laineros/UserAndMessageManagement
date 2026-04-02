package app.controller

import app.server.HttpRequest
import app.server.HttpResponse
import app.server.RouteResult
import app.service.AuthService
import app.service.DeleteResult
import app.service.MessageService
import app.util.JsonUtil

class Router(
    private val authService: AuthService,
    private val messageService: MessageService
) {
    fun route(request: HttpRequest): RouteResult {
        return try {
            when {
                request.method == "POST" && request.path == "/register" -> handleRegister(request)
                request.method == "POST" && request.path == "/login" -> handleLogin(request)
                request.method == "GET" && request.path == "/messages" -> handleListMessages(request)
                request.method == "POST" && request.path == "/messages" -> handleCreateMessage(request)
                request.method == "DELETE" && request.path.startsWith("/messages/") -> handleDeleteMessage(request)
                else -> RouteResult(
                    response = HttpResponse(404, "Not Found", JsonUtil.errorToJson("Route not found")),
                    user = null
                )
            }
        } catch (_: Exception) {
            RouteResult(
                response = HttpResponse(500, "Internal Server Error", JsonUtil.errorToJson("Internal server error")),
                user = null
            )
        }
    }

    private fun handleRegister(request: HttpRequest): RouteResult {
        val payload = JsonUtil.parseFlatObject(request.body)
        val username = payload["username"] ?: return badRequest("username is required")
        val password = payload["password"] ?: return badRequest("password is required")
        val created = authService.register(username, password)
        return if (created) {
            RouteResult(
                response = HttpResponse(201, "Created", JsonUtil.successToJson("User registered")),
                user = username
            )
        } else {
            RouteResult(
                response = HttpResponse(400, "Bad Request", JsonUtil.errorToJson("User exists or invalid input")),
                user = username
            )
        }
    }

    private fun handleLogin(request: HttpRequest): RouteResult {
        val payload = JsonUtil.parseFlatObject(request.body)
        val username = payload["username"] ?: return badRequest("username is required")
        val password = payload["password"] ?: return badRequest("password is required")
        val token = authService.login(username, password)
            ?: return RouteResult(
                response = HttpResponse(401, "Unauthorized", JsonUtil.errorToJson("Invalid credentials")),
                user = "guest"
            )
        return RouteResult(
            response = HttpResponse(200, "OK", JsonUtil.tokenToJson(token)),
            user = username
        )
    }

    private fun handleListMessages(request: HttpRequest): RouteResult {
        val username = resolveAuthorizedUser(request) ?: return unauthorized()
        val messages = messageService.listAll()
        return RouteResult(
            response = HttpResponse(200, "OK", JsonUtil.messagesToJson(messages)),
            user = username
        )
    }

    private fun handleCreateMessage(request: HttpRequest): RouteResult {
        val username = resolveAuthorizedUser(request) ?: return unauthorized()
        val payload = JsonUtil.parseFlatObject(request.body)
        val text = payload["text"] ?: return badRequest("text is required")
        val message = messageService.create(username, text)
            ?: return badRequest("text must not be blank")
        return RouteResult(
            response = HttpResponse(201, "Created", JsonUtil.messageToJson(message)),
            user = username
        )
    }

    private fun handleDeleteMessage(request: HttpRequest): RouteResult {
        val username = resolveAuthorizedUser(request) ?: return unauthorized()
        val id = request.path.substringAfterLast('/').toIntOrNull() ?: return badRequest("invalid message id")
        return when (messageService.delete(id, username)) {
            DeleteResult.DELETED -> RouteResult(
                response = HttpResponse(200, "OK", JsonUtil.successToJson("Message deleted")),
                user = username
            )

            DeleteResult.NOT_FOUND -> RouteResult(
                response = HttpResponse(404, "Not Found", JsonUtil.errorToJson("Message not found")),
                user = username
            )

            DeleteResult.FORBIDDEN -> RouteResult(
                response = HttpResponse(403, "Forbidden", JsonUtil.errorToJson("Only author can delete")),
                user = username
            )
        }
    }

    private fun resolveAuthorizedUser(request: HttpRequest): String? {
        val authHeader = request.headers["authorization"] ?: return null
        if (!authHeader.startsWith("Bearer ")) return null
        val token = authHeader.removePrefix("Bearer ").trim()
        return authService.authenticateToken(token)
    }

    private fun unauthorized(): RouteResult {
        return RouteResult(
            response = HttpResponse(401, "Unauthorized", JsonUtil.errorToJson("Unauthorized")),
            user = "guest"
        )
    }

    private fun badRequest(message: String): RouteResult {
        return RouteResult(
            response = HttpResponse(400, "Bad Request", JsonUtil.errorToJson(message)),
            user = "guest"
        )
    }
}
