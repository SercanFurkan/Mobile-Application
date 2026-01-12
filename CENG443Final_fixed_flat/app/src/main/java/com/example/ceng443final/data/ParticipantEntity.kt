package com.example.ceng443final.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "participants")
data class ParticipantEntity(
    @PrimaryKey val userId: Int,        // unique integer
    val fullName: String,
    val title: String,                  // Prof., Dr., Student
    val registrationType: Int,          // 1=Full, 2=Student, 3=None
    val photoPath: String?              // file path in app storage
)
