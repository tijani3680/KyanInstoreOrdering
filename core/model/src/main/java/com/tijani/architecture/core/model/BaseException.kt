package com.tijani.architecture.core.model

sealed class BaseException : RuntimeException() {
    class BadRequestException(
        override val message: String?,
        override val cause: Throwable?,
    ) : BaseException()

    class NoInternetException(
        override val cause: Throwable?,
    ) : BaseException()

    class WebsocketsDisconnectException(
        override val cause: Throwable?,
    ) : BaseException()

    class NoBodyFind(
        override val cause: Throwable?,
    ) : BaseException()

    class SuspendAccount(
        override val message: String?,
        override val cause: Throwable?,
    ) : BaseException()

    class ServerErrorException(
        val code: Int,
        val error: String?,
        override val cause: Throwable?,
    ) : BaseException()

    class TimeoutException(
        override val cause: Throwable?,
    ) : BaseException()

    class UnAuthorizeException(
        override val cause: Throwable?,
    ) : BaseException()

    class UnexpectedResponseException(
        override val cause: Throwable?,
    ) : BaseException()

    class UnknownException(
        override val message: String?,
        override val cause: Throwable?,
    ) : BaseException()

    class CantCreateRoom(
        override val message: String?,
        val step: String? = null,
    ) : BaseException()

    class CantReconnectCall(
        override val message: String?,
    ) : BaseException()

    class ForceUpdate(
        override val message: String?,
    ) : BaseException()

    class PermissionDenied(
        override val message: String?,
    ) : BaseException()

    class NullPointerException(
        override val message: String?,
    ) : BaseException()

    class CantUploadException(
        override val message: String?,
    ) : BaseException()

    class SodiumException(
        override val message: String?,
        override val cause: Throwable? = null,
    ) : BaseException()

    // todo remove unused fun
    fun exceptionString(): String =
        when (this) {
            is BadRequestException -> "BadRequestException, $message"
            is CantCreateRoom -> "CantCreateRoom, $message"
            is CantReconnectCall -> "CantReconnectCall, $message"
            is NoBodyFind -> "NoBodyFind"
            is NoInternetException -> "NoInternetException"
            is ServerErrorException -> "ServerErrorException, $code, $error"
            is SuspendAccount -> "SuspendAccount, $message"
            is TimeoutException -> "TimeoutException , $message"
            is UnAuthorizeException -> "UnAuthorizeException"
            is UnexpectedResponseException -> "UnexpectedResponseException"
            is UnknownException -> "UnknownException, $message"
            is WebsocketsDisconnectException -> "WebsocketsDisconnectException"
            is ForceUpdate -> "AppNeedsForceUpdate, $message"
            is PermissionDenied -> "PermissionDenied, $message"
            is NullPointerException -> "NullPointerException, $message"
            is CantUploadException -> "CantUploadException, $message"
            is SodiumException -> "SodiumException: could not $message"
        }
}
