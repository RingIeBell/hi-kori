package com.ringlebell.signkorean.domain.port

import com.ringlebell.signkorean.domain.ContentPack
import com.ringlebell.signkorean.domain.ContentPackId

interface PackStore {
    suspend fun install(pack: ContentPack, installedAtEpochMillis: Long)
    suspend fun remove(packId: ContentPackId)
    suspend fun installedPackVersions(): Map<ContentPackId, String>
}
