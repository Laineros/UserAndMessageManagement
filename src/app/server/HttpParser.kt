package app.server

import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets

object HttpParser {
    fun parse(inputStream: InputStream): HttpRequest? {
        val reader = BufferedReader(InputStreamReader(inputStream, StandardCharsets.UTF_8))
        val requestLine = reader.readLine() ?: return null
        if (requestLine.isBlank()) return null

        val parts = requestLine.split(" ")
        if (parts.size < 2) return null

        val method = parts[0].trim().uppercase()
        val path = parts[1].trim()
        val headers = mutableMapOf<String, String>()

        while (true) {
            val line = reader.readLine() ?: break
            if (line.isBlank()) break
            val separatorIndex = line.indexOf(':')
            if (separatorIndex > 0) {
                val key = line.substring(0, separatorIndex).trim().lowercase()
                val value = line.substring(separatorIndex + 1).trim()
                headers[key] = value
            }
        }

        val contentLength = headers["content-length"]?.toIntOrNull() ?: 0
        val body = if (contentLength > 0) {
            val bodyChars = CharArray(contentLength)
            var read = 0
            while (read < contentLength) {
                val count = reader.read(bodyChars, read, contentLength - read)
                if (count == -1) break
                read += count
            }
            String(bodyChars, 0, read)
        } else {
            ""
        }

        return HttpRequest(method = method, path = path, headers = headers, body = body)
    }
}
