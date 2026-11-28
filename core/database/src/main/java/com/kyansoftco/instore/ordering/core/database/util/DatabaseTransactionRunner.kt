package com.kyansoftco.instore.ordering.core.database.util

interface DatabaseTransactionRunner {
    suspend operator fun invoke(block: suspend () -> Unit)
}
