import app.controller.Router
import app.repository.LogRepository
import app.repository.MessageRepository
import app.repository.SessionRepository
import app.repository.UserRepository
import app.server.MiniHttpServer
import app.service.AuthService
import app.service.MessageService
import java.nio.file.Files
import java.nio.file.Path

fun main() {
    val dataDir = Path.of("storage")
    Files.createDirectories(dataDir)

    val userRepository = UserRepository(dataDir.resolve("users.json"))
    val sessionRepository = SessionRepository(dataDir.resolve("sessions.json"))
    val messageRepository = MessageRepository(dataDir.resolve("messages.json"))
    val logRepository = LogRepository(dataDir.resolve("server.log"))

    val authService = AuthService(userRepository, sessionRepository)
    val messageService = MessageService(messageRepository)
    val router = Router(authService, messageService)

    val server = MiniHttpServer(
        port = 8080,
        router = router,
        logRepository = logRepository
    )
    server.start()
}