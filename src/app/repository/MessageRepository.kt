package app.repository

import app.data.Message
import app.util.JsonUtil
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.time.LocalDateTime

class MessageRepository(private val filePath: Path) {
    private val lock = Any()

    init {
        if (Files.notExists(filePath)) {
            Files.writeString(filePath, "[]", StandardCharsets.UTF_8)
        }
    }

    fun create(author: String, text: String): Message = synchronized(lock) {
        val messages = readMessages().toMutableList()
        val nextId = (messages.maxOfOrNull { it.id } ?: 0) + 1
        val message = Message(
            id = nextId,
            author = author,
            text = text,
            createdAt = LocalDateTime.now().toString()
        )
        messages.add(message)
        writeMessages(messages)
        message
    }

    fun listAll(): List<Message> = synchronized(lock) {
        readMessages().sortedBy { it.id }
    }

    fun findById(id: Int): Message? = synchronized(lock) {
        readMessages().firstOrNull { it.id == id }
    }

    fun deleteById(id: Int): Boolean = synchronized(lock) {
        val messages = readMessages().toMutableList()
        val deleted = messages.removeIf { it.id == id }
        if (deleted) {
            writeMessages(messages)
        }
        deleted
    }

    private fun readMessages(): List<Message> {
        val content = Files.readString(filePath, StandardCharsets.UTF_8)
        return JsonUtil.parseMessages(content)
    }

    private fun writeMessages(messages: List<Message>) {
        Files.writeString(filePath, JsonUtil.messagesToJson(messages), StandardCharsets.UTF_8)
    }
}
