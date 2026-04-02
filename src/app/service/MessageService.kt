package app.service

import app.data.Message
import app.repository.MessageRepository

class MessageService(private val messageRepository: MessageRepository) {
    fun create(author: String, text: String): Message? {
        if (text.isBlank()) return null
        return messageRepository.create(author, text)
    }

    fun listAll(): List<Message> = messageRepository.listAll()

    fun delete(id: Int, requester: String): DeleteResult {
        val message = messageRepository.findById(id) ?: return DeleteResult.NOT_FOUND
        if (message.author != requester) return DeleteResult.FORBIDDEN
        val deleted = messageRepository.deleteById(id)
        return if (deleted) DeleteResult.DELETED else DeleteResult.NOT_FOUND
    }
}

enum class DeleteResult {
    DELETED,
    NOT_FOUND,
    FORBIDDEN
}
