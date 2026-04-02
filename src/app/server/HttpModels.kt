package app.server

data class HttpRequest(
    val method: String,
    val path: String,
    val headers: Map<String, String>,
    val body: String
)

data class HttpResponse(
    val statusCode: Int,
    val statusText: String,
    val body: String,
    val contentType: String = "application/json; charset=utf-8"
) {
    fun toRawResponse(): String {
        val bodyBytes = body.toByteArray(Charsets.UTF_8)
        val headers = listOf(
            "HTTP/1.1 $statusCode $statusText",
            "Content-Type: $contentType",
            "Content-Length: ${bodyBytes.size}",
            "Connection: close"
        )
        return headers.joinToString(separator = "\r\n", postfix = "\r\n\r\n") + body
    }
}

data class RouteResult(
    val response: HttpResponse,
    val user: String?
)
