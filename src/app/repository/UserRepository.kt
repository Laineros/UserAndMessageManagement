package app.repository

import app.data.User
import app.util.JsonUtil
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path

class UserRepository(private val filePath: Path) {
    private val lock = Any()

    init {
        if (Files.notExists(filePath)) {
            Files.writeString(filePath, "[]", StandardCharsets.UTF_8)
        }
    }

    fun createUser(username: String, password: String): Boolean = synchronized(lock) {
        val users = readUsers().toMutableList()
        if (users.any { it.username == username }) {
            return@synchronized false
        }
        users.add(User(username, password))
        writeUsers(users)
        true
    }

    fun validateCredentials(username: String, password: String): Boolean = synchronized(lock) {
        readUsers().any { it.username == username && it.password == password }
    }

    private fun readUsers(): List<User> {
        val content = Files.readString(filePath, StandardCharsets.UTF_8)
        return JsonUtil.parseUsers(content)
    }

    private fun writeUsers(users: List<User>) {
        Files.writeString(filePath, JsonUtil.usersToJson(users), StandardCharsets.UTF_8)
    }
}
