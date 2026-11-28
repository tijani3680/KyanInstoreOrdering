package com.kyansoftco.instore.ordering.core.network.exeption

import com.kyansoftco.instore.ordering.core.network.exeption.NetworkOperationException.Http
import com.kyansoftco.instore.ordering.core.network.exeption.NetworkOperationException.NoInternet
import com.kyansoftco.instore.ordering.core.network.exeption.NetworkOperationException.Timeout
import com.kyansoftco.instore.ordering.core.network.exeption.NetworkOperationException.Unexpected
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

internal fun Throwable.asNetworkOperationException(json: Json): NetworkOperationException =
    when (this) {
        is NetworkOperationException -> this
        is SocketTimeoutException -> Timeout(this)
        is HttpException -> toNetworkHttpException(json)
        is IOException -> NoInternet(this)
        else -> Unexpected(this)
    }

/**
 * Per the backend contract, only 400 responses carry the {errorName, errorMessage, errorObject}
 * body — 401's body is a different, unrelated shape ({"message": "..."}). Parsing only happens
 * for 400, so a differently-shaped 401 body can never accidentally fall through to
 * Unexpected instead of being classified as Unauthorized.
 */
private fun HttpException.toNetworkHttpException(json: Json): Http {
    val errorName = if (code() == 400) parseErrorName(json) else null
    return Http(httpCode = code(), errorName = errorName, cause = this)
}

private fun HttpException.parseErrorName(json: Json): String? {
    val body = response()?.errorBody()?.string() ?: return null
    return runCatching { json.decodeFromString<NetworkExceptionDto>(body) }.getOrNull()?.errorName
}

internal suspend inline fun <T> runNetworkCatching(
    json: Json,
    crossinline block: suspend () -> T,
): Result<T> = try {
    Result.success(block())
} catch (throwable: Throwable) {
    Result.failure(throwable.asNetworkOperationException(json))
}
