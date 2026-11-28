package com.kyansoftco.instore.ordering.core.database.util

import androidx.room.withTransaction
import com.kyansoftco.instore.ordering.core.database.AppDatabase
import javax.inject.Inject

internal class DatabaseTransactionRunnerImpl @Inject constructor(
    private val db: AppDatabase,
) : DatabaseTransactionRunner {
    override suspend operator fun invoke(block: suspend () -> Unit) {
        db.withTransaction { block() }
    }
}
