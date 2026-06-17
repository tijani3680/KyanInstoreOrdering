package com.tijani.architecture.core.network.mapper

import com.tijani.architecture.core.model.BaseException
import com.tijani.architecture.core.network.model.NetworkException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

internal fun Throwable.asBaseException(json: Json): BaseException =
    when (this) {
        is BaseException -> this
        is HttpException -> handleHttpExceptions(this, json)
        is SocketTimeoutException -> BaseException.TimeoutException(cause)
        is IOException -> BaseException.NoInternetException(cause)
        else -> BaseException.UnknownException(message, cause)
    }

private fun handleHttpExceptions(ex: HttpException, json: Json): BaseException {
    val errorBodyString = ex.response()?.errorBody()?.string()

    val networkException = errorBodyString?.let {
        try {
            json.decodeFromString<NetworkException>(it)
        } catch (_: Exception) {
            return BaseException.UnexpectedResponseException(ex.cause)
        }
    }

    return when (ex.code()) {
        401 -> BaseException.UnAuthorizeException(ex)
        400 -> networkException?.let { BaseException.BadRequestException(it.message, ex) }
            ?: BaseException.UnexpectedResponseException(ex.cause)

        422 -> networkException?.let { BaseException.SuspendAccount(it.message, ex) }
            ?: BaseException.UnexpectedResponseException(ex.cause)

        409 -> networkException?.let { BaseException.ForceUpdate(it.error) }
            ?: BaseException.UnexpectedResponseException(ex.cause)

        else -> BaseException.ServerErrorException(ex.code(), ex.message, ex)
    }
}
