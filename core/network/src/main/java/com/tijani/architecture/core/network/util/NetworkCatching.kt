package com.tijani.architecture.core.network.util

import com.tijani.architecture.core.network.mapper.asBaseException
import kotlinx.serialization.json.Json
import kotlin.Result

/**
 * Executes the given network [block] safely, catching any [Throwable]
 * and mapping it to a domain-specific BaseException.
 */
internal suspend inline fun <T> runNetworkCatching(
    json: Json,
    crossinline block: suspend () -> T,
): Result<T> {
    return try {
        Result.success(block())
    } catch (throwable: Throwable) {
        Result.failure(throwable.asBaseException(json))
    }
}
