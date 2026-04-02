package app.service

import app.repository.SessionRepository
import app.repository.UserRepository

class AuthService(
    private val userRepository: UserRepository,
    private val sessionRepository: SessionRepository
) {
    fun register(username: String, password: String): Boolean {
        if (username.isBlank() || password.isBlank()) return false
        return userRepository.createUser(username, password)
    }

    fun login(username: String, password: String): String? {
        if (!userRepository.validateCredentials(username, password)) return null
        return sessionRepository.createToken(username)
    }

    fun authenticateToken(token: String?): String? {
        if (token.isNullOrBlank()) return null
        return sessionRepository.resolveUsername(token)
    }
}
