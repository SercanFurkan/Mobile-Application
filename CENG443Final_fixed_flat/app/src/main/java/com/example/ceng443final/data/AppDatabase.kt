package com.example.ceng443final.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [ParticipantEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun participantDao(): ParticipantDao
}
