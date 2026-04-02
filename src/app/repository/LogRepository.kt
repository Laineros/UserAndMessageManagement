package app.repository

import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardOpenOption
import java.time.LocalDateTime

class LogRepository(private val filePath: Path) {
    private val lock = Any()

    init {
        if (Files.notExists(filePath)) {
            Files.createFile(filePath)
        }
    }

    fun log(method: String, path: String, user: String?) = synchronized(lock) {
        val line = "${LocalDateTime.now()} $method $path ${user ?: "guest"}\n"
        Files.writeString(
            filePath,
            line,
            StandardCharsets.UTF_8,
            StandardOpenOption.APPEND
        )
    }
}
