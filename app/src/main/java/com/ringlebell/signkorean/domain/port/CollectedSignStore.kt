package com.ringlebell.signkorean.domain.port

import com.ringlebell.signkorean.domain.CollectedSign

interface CollectedSignStore {
    suspend fun list(): List<CollectedSign>
    suspend fun save(sign: CollectedSign)
    suspend fun remove(id: String)
}
