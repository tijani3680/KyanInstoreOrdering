package com.kyansoftco.instore.ordering.core.network.exeption

sealed class NetworkOperationException(cause: Throwable?) : Exception(cause) {
    class Http(val httpCode: Int, val errorName: String?, cause: Throwable?) : NetworkOperationException(cause)
    class NoInternet(cause: Throwable?) : NetworkOperationException(cause)
    class Timeout(cause: Throwable?) : NetworkOperationException(cause)
    class Unexpected(cause: Throwable?) : NetworkOperationException(cause)
}
