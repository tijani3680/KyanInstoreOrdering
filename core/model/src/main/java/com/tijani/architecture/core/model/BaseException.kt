package com.tijani.architecture.core.model

sealed class BaseException(
    message: String? = null,
    cause: Throwable? = null,
) : RuntimeException(message, cause) {

    class BadRequestException(message: String?, cause: Throwable?) : BaseException(message, cause)
    class NoInternetException(cause: Throwable?) : BaseException(null, cause)
    class TimeoutException(cause: Throwable?) : BaseException(null, cause)
    class UnAuthorizeException(cause: Throwable?) : BaseException(null, cause)
    class UnexpectedResponseException(cause: Throwable?) : BaseException(null, cause)
    class UnknownException(message: String?, cause: Throwable?) : BaseException(message, cause)
    class ServerErrorException(val code: Int, val error: String?, cause: Throwable?) :
        BaseException("Server Error: $code", cause)

    override fun getLocalizedMessage(): String? = when (this) {
        is NoInternetException -> "No internet connection. Please check your network."
        is TimeoutException -> "Server timed out. Please try again."
        is UnAuthorizeException -> "Session expired. Please log in again."
        is BadRequestException -> message ?: "Invalid request."
        is ServerErrorException -> "Server error occurred (Code: $code)"
        else -> message ?: "An unknown error occurred."
    }
}
