package com.saleserp.android.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PartyDao {
    @Query("SELECT * FROM parties ORDER BY localId DESC")
    fun observeAll(): Flow<List<LocalPartyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(party: LocalPartyEntity): Long
}

@Dao
interface InvoiceDao {
    @Query("SELECT * FROM invoices ORDER BY localId DESC")
    fun observeAll(): Flow<List<LocalInvoiceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(invoice: LocalInvoiceEntity): Long
}

@Dao
interface SyncOutboxDao {
    @Query("SELECT * FROM sync_outbox ORDER BY queueId DESC")
    fun observeQueue(): Flow<List<PendingSyncEntity>>

    @Query("SELECT COUNT(*) FROM sync_outbox WHERE syncStatus != 'SYNCED'")
    fun observePendingCount(): Flow<Int>

    @Query("SELECT * FROM sync_outbox WHERE syncStatus IN ('PENDING', 'FAILED') ORDER BY queueId ASC")
    suspend fun getPendingBatch(): List<PendingSyncEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun enqueue(item: PendingSyncEntity): Long

    @Query("UPDATE sync_outbox SET syncStatus = 'SYNCED', syncedAtUtc = :syncedAt, errorMessage = NULL WHERE queueId IN (:ids)")
    suspend fun markBatchSynced(ids: List<Long>, syncedAt: String)

    @Query("UPDATE sync_outbox SET syncStatus = 'FAILED', attempts = attempts + 1, errorMessage = :error WHERE queueId IN (:ids)")
    suspend fun markBatchFailed(ids: List<Long>, error: String)
}