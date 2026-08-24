package com.example.smsbook.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.smsbook.data.entity.UnparsedSmsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UnparsedSmsDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entity: UnparsedSmsEntity): Long

    @Query("SELECT * FROM unparsed_sms ORDER BY date DESC")
    fun observeAll(): Flow<List<UnparsedSmsEntity>>

    @Query("DELETE FROM unparsed_sms WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT COUNT(*) FROM unparsed_sms")
    fun observeCount(): Flow<Int>
}
