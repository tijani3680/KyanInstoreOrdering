package com.kyansoftco.instore.ordering.core.network.interceptor

import com.kyansoftco.instore.ordering.core.network.NetworkLogCallbackProvider
import okhttp3.Interceptor
import okhttp3.Interceptor.Chain
import okhttp3.MediaType
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.Response
import okio.Buffer
import javax.inject.Inject

/** Bodies larger than this are not read for the log, and a logged response is cut at this size. */
private const val MAX_BODY_BYTES = 1L * 1024 * 1024 // 1 MB

private const val TRUNCATED_SUFFIX = "\n…[truncated]"

internal class NetworkInspectorInterceptor @Inject constructor(
    private val logCallback: NetworkLogCallbackProvider?,
) : Interceptor {

    override fun intercept(chain: Chain): Response {
        // No callback (e.g. release build): do nothing, and don't buffer any body.
        val callback = logCallback ?: return chain.proceed(chain.request())

        val request = chain.request()
        val requestBody = request.body?.readForLog()

        val response = try {
            chain.proceed(request)
        } catch (e: Exception) {
            callback.capture(
                request = request,
                requestBody = requestBody,
                responseBody = "Network Exception: ${e.localizedMessage}",
                statusCode = 0,
            )
            throw e
        }

        callback.capture(
            request = request,
            requestBody = requestBody,
            responseBody = response.readBodyForLog(),
            statusCode = response.code,
        )
        return response
    }
}

private fun NetworkLogCallbackProvider.capture(
    request: Request,
    requestBody: String?,
    responseBody: String,
    statusCode: Int,
) {
    try {
        val rawPath =
            request.url.encodedPath // مثلاً: /api/ems/device/validate-device-date-time/2026-11-03T18:58:42

        // الگوریتم قدرتمندتر برای جایگزینی هرگونه پارامتر متغیر در انتهای مسیر با {id}
        // این Regex هر مقدارِ متغیری که بعد از آخرین اسلش (/) بیاید را پاک می‌کند
        val normalizedRoutePath = rawPath.replace(Regex("/([^/]+)$"), "/{id}")

        onApiCallCaptured(
            routePath = normalizedRoutePath, // این حالا دقیقاً تبدیل میشه به: /api/ems/device/validate-device-date-time/{id}
            url = request.url.toString(), // آدرس کامل و واقعی با تاریخ دقیق ذخیره میشه
            method = request.method,
            requestBody = requestBody,
            responseBody = responseBody,
            statusCode = statusCode,
            timestamp = System.currentTimeMillis(),
        )
    } catch (e: Exception) {
        // Logging must never break the real request
    }
}

/**
 * The request body as text, or a short placeholder when it can't be read safely: one-shot and
 * duplex bodies can only be written once (reading them here would break the real request), and
 * binary, huge or unknown-length bodies would be copied into memory for nothing.
 */
private fun RequestBody.readForLog(): String? {
    if (isOneShot() || isDuplex()) return omitted("one-shot or duplex")

    val type = contentType()
    if (!type.isTextual()) return omitted(type.toString())

    val length = contentLength()
    if (length !in 0..MAX_BODY_BYTES) return omitted("$length bytes")

    return try {
        Buffer().also { writeTo(it) }.readUtf8()
    } catch (e: Exception) {
        null
    }
}

/**
 * The response body as text, read from a peek (the caller still gets the full, untouched body).
 * At most [MAX_BODY_BYTES] are read, and non-text or streaming bodies are skipped.
 */
private fun Response.readBodyForLog(): String {
    val responseBody = body ?: return ""

    val type = responseBody.contentType()
    if (!type.isTextual()) return omitted(type.toString())

    return try {
        val peeked = peekBody(MAX_BODY_BYTES)
        val isTruncated = peeked.contentLength() >= MAX_BODY_BYTES
        val text = peeked.string()
        if (isTruncated) text + TRUNCATED_SUFFIX else text
    } catch (e: Exception) {
        "Unable to read response body: ${e.localizedMessage}"
    }
}

private fun MediaType?.isTextual(): Boolean {
    if (this == null) return true
    return when {
        // A stream never ends, so peeking it would block the response until the connection closes.
        subtype == "event-stream" -> false

        type == "text" -> true

        subtype.endsWith("json", ignoreCase = true) -> true

        subtype.endsWith("xml", ignoreCase = true) -> true

        subtype == "x-www-form-urlencoded" -> true

        else -> false
    }
}

private fun omitted(reason: String): String = "[body omitted: $reason]"
