package com.example.ceng443final.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ParticipantDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(participant: ParticipantEntity)

    @Query("SELECT * FROM participants WHERE userId = :id LIMIT 1")
    fun observeById(id: Int): Flow<ParticipantEntity?>

    @Query("SELECT * FROM participants WHERE userId = :id LIMIT 1")
    suspend fun getById(id: Int): ParticipantEntity?
}
