package com.ringlebell.signkorean.data.local

import com.ringlebell.signkorean.domain.ContentPack
import com.ringlebell.signkorean.domain.ContentPackId
import com.ringlebell.signkorean.domain.port.PackStore
import javax.inject.Inject

class RoomPackStore @Inject constructor(
    private val dao: LearningStorageDao,
) : PackStore {
    override suspend fun install(pack: ContentPack, installedAtEpochMillis: Long) {
        require(installedAtEpochMillis >= 0) { "Pack install time must not be negative." }
        dao.installPack(InstalledPackEntity(pack.id.value, pack.version, installedAtEpochMillis))
    }

    override suspend fun remove(packId: ContentPackId) {
        dao.removeInstalledPack(packId.value)
    }

    override suspend fun installedPackVersions(): Map<ContentPackId, String> =
        dao.getInstalledPacks().associate { ContentPackId.from(it.packId) to it.version }
}
