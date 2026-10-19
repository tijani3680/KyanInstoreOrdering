package com.tijani.architecture.core.database.util

interface DatabaseTransactionRunner {
    suspend operator fun invoke(block: suspend () -> Unit)
}
