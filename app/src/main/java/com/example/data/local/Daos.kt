package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TrustedContactDao {
    @Query("SELECT * FROM trusted_contacts ORDER BY createdAt DESC")
    fun getAllTrustedContacts(): Flow<List<TrustedContactEntity>>

    @Query("SELECT * FROM trusted_contacts")
    suspend fun getAllTrustedContactsSync(): List<TrustedContactEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: TrustedContactEntity)

    @Query("DELETE FROM trusted_contacts WHERE id = :id")
    suspend fun deleteContactById(id: Long)

    @Query("SELECT COUNT(*) FROM trusted_contacts WHERE normalizedNumber = :normalized")
    suspend fun countByNormalized(normalized: String): Int
}

@Dao
interface BlockedCallDao {
    @Query("SELECT * FROM blocked_calls ORDER BY timestamp DESC")
    fun getAllBlockedCalls(): Flow<List<BlockedCallEntity>>

    @Query("SELECT COUNT(*) FROM blocked_calls")
    fun getTotalBlockedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM blocked_calls WHERE timestamp >= :startOfDayMillis")
    fun getBlockedCountSince(startOfDayMillis: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM blocked_calls WHERE phoneNumber = :phoneNumber AND timestamp >= :sinceMillis")
    suspend fun countRecentCallsFromNumber(phoneNumber: String, sinceMillis: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlockedCall(call: BlockedCallEntity)

    @Query("DELETE FROM blocked_calls")
    suspend fun clearAll()
}
