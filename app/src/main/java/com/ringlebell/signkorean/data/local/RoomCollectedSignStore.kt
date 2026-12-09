package com.ringlebell.signkorean.data.local

import com.ringlebell.signkorean.domain.CollectedSign
import com.ringlebell.signkorean.domain.port.CollectedSignStore
import javax.inject.Inject

class RoomCollectedSignStore @Inject constructor(private val dao: LearningStorageDao) : CollectedSignStore {
    override suspend fun list() = dao.getCollectedSigns().map { CollectedSign(it.id, it.imagePath, it.koreanText, it.note, it.collectedAtEpochMillis) }
    override suspend fun save(sign: CollectedSign) = dao.upsertCollectedSign(CollectedSignEntity(sign.id, sign.imagePath, sign.koreanText, sign.note, sign.collectedAtEpochMillis))
    override suspend fun remove(id: String) = dao.removeCollectedSign(id)
}
