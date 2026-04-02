package app.repository

import app.data.Session
import app.util.JsonUtil
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.time.LocalDateTime
import java.util.UUID

class SessionRepository(private val filePath: Path) {
    private val lock = Any()

    init {
        if (Files.notExists(filePath)) {
            Files.writeString(filePath, "[]", StandardCharsets.UTF_8)
        }
    }

    fun createToken(username: String): String = synchronized(lock) {
        val sessions = readSessions().toMutableList()
        val token = UUID.randomUUID().toString()
        sessions.removeIf { it.username == username }
        sessions.add(Session(token = token, username = username, createdAt = LocalDateTime.now().toString()))
        writeSessions(sessions)
        token
    }

    fun resolveUsername(token: String): String? = synchronized(lock) {
        readSessions().firstOrNull { it.token == token }?.username
    }

    private fun readSessions(): List<Session> {
        val content = Files.readString(filePath, StandardCharsets.UTF_8)
        return JsonUtil.parseSessions(content)
    }

    private fun writeSessions(sessions: List<Session>) {
        Files.writeString(filePath, JsonUtil.sessionsToJson(sessions), StandardCharsets.UTF_8)
    }
}
