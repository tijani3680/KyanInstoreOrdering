package com.tijani.architecture.core.database.util

import androidx.room.withTransaction
import com.tijani.architecture.core.database.AppDatabase
import javax.inject.Inject

internal class DatabaseTransactionRunnerImpl @Inject constructor(
    private val db: AppDatabase,
) : DatabaseTransactionRunner {
    override suspend operator fun invoke(block: suspend () -> Unit) {
        db.withTransaction { block() }
    }
}
