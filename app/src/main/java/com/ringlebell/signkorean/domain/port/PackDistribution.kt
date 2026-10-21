package com.ringlebell.signkorean.domain.port

import com.ringlebell.signkorean.domain.ContentPackId
import com.ringlebell.signkorean.domain.DownloadablePack
import com.ringlebell.signkorean.domain.InstalledPackContent

interface PackDistribution {
    suspend fun availablePacks(): List<DownloadablePack>
    suspend fun download(pack: DownloadablePack, onProgress: (Float) -> Unit = {})
    suspend fun remove(packId: ContentPackId)
    fun installedContent(): List<InstalledPackContent>
}
