package com.example.ceng443final.repo

import com.example.ceng443final.data.ParticipantDao
import com.example.ceng443final.data.ParticipantEntity
import kotlinx.coroutines.flow.Flow

class ParticipantRepository(
    private val dao: ParticipantDao
) {
    suspend fun register(p: ParticipantEntity) = dao.insert(p)
    fun observeById(id: Int): Flow<ParticipantEntity?> = dao.observeById(id)
    suspend fun getById(id: Int): ParticipantEntity? = dao.getById(id)
}
