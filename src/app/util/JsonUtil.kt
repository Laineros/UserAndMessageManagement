package app.util

import app.data.Message
import app.data.Session
import app.data.User

object JsonUtil {
    private val fieldRegex = Regex("\"([^\"]+)\"\\s*:\\s*(\"((?:\\\\.|[^\"])*)\"|(\\d+))")

    fun parseFlatObject(json: String): Map<String, String> {
        val result = mutableMapOf<String, String>()
        for (match in fieldRegex.findAll(json)) {
            val key = match.groupValues[1]
            val quotedValue = match.groupValues[3]
            val numberValue = match.groupValues[4]
            result[key] = if (quotedValue.isNotEmpty()) unescape(quotedValue) else numberValue
        }
        return result
    }

    fun parseUsers(json: String): List<User> {
        return extractObjects(json).mapNotNull { obj ->
            val map = parseFlatObject(obj)
            val username = map["username"] ?: return@mapNotNull null
            val password = map["password"] ?: return@mapNotNull null
            User(username, password)
        }
    }

    fun parseSessions(json: String): List<Session> {
        return extractObjects(json).mapNotNull { obj ->
            val map = parseFlatObject(obj)
            val token = map["token"] ?: return@mapNotNull null
            val username = map["username"] ?: return@mapNotNull null
            val createdAt = map["createdAt"] ?: return@mapNotNull null
            Session(token, username, createdAt)
        }
    }

    fun parseMessages(json: String): List<Message> {
        return extractObjects(json).mapNotNull { obj ->
            val map = parseFlatObject(obj)
            val id = map["id"]?.toIntOrNull() ?: return@mapNotNull null
            val author = map["author"] ?: return@mapNotNull null
            val text = map["text"] ?: return@mapNotNull null
            val createdAt = map["createdAt"] ?: return@mapNotNull null
            Message(id, author, text, createdAt)
        }
    }

    fun usersToJson(users: List<User>): String {
        return users.joinToString(prefix = "[", postfix = "]", separator = ",") {
            """{"username":"${escape(it.username)}","password":"${escape(it.password)}"}"""
        }
    }

    fun sessionsToJson(sessions: List<Session>): String {
        return sessions.joinToString(prefix = "[", postfix = "]", separator = ",") {
            """{"token":"${escape(it.token)}","username":"${escape(it.username)}","createdAt":"${escape(it.createdAt)}"}"""
        }
    }

    fun messagesToJson(messages: List<Message>): String {
        return messages.joinToString(prefix = "[", postfix = "]", separator = ",") {
            """{"id":${it.id},"author":"${escape(it.author)}","text":"${escape(it.text)}","createdAt":"${escape(it.createdAt)}"}"""
        }
    }

    fun messageToJson(message: Message): String {
        return """{"id":${message.id},"author":"${escape(message.author)}","text":"${escape(message.text)}","createdAt":"${escape(message.createdAt)}"}"""
    }

    fun tokenToJson(token: String): String {
        return """{"token":"${escape(token)}"}"""
    }

    fun errorToJson(message: String): String {
        return """{"error":"${escape(message)}"}"""
    }

    fun successToJson(message: String): String {
        return """{"message":"${escape(message)}"}"""
    }

    private fun extractObjects(json: String): List<String> {
        val objectRegex = Regex("\\{[^{}]*}")
        return objectRegex.findAll(json).map { it.value }.toList()
    }

    private fun escape(value: String): String {
        return buildString {
            for (ch in value) {
                when (ch) {
                    '\\' -> append("\\\\")
                    '"' -> append("\\\"")
                    '\n' -> append("\\n")
                    '\r' -> append("\\r")
                    '\t' -> append("\\t")
                    else -> append(ch)
                }
            }
        }
    }

    private fun unescape(value: String): String {
        return value
            .replace("\\n", "\n")
            .replace("\\r", "\r")
            .replace("\\t", "\t")
            .replace("\\\"", "\"")
            .replace("\\\\", "\\")
    }
}
