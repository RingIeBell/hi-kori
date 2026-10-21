package com.ringlebell.signkorean.feature.offline

import com.ringlebell.signkorean.domain.ContentPackId
import com.ringlebell.signkorean.domain.SignCardId
import com.ringlebell.signkorean.domain.catalog.CatalogPack
import org.junit.Assert.assertEquals
import org.junit.Test

class OfflinePackMappingTest {
    @Test
    fun bundledPackIsAlwaysAvailableAndOptionalPacksReflectInstalledVersions() {
        val core = pack("core", "1", 26_312_466L)
        val installed = pack("street-food", "2", 1_048_576L)
        val available = pack("stations", "1", 2_097_152L)
        val result = mapOfflinePacks(
            listOf(core, installed, available),
            mapOf(ContentPackId.from("street-food") to "1"),
        )

        assertEquals(listOf(OfflinePackStatus.BUNDLED, OfflinePackStatus.INSTALLED, OfflinePackStatus.NOT_INSTALLED), result.map { it.status })
        assertEquals(true, result.first().isBundled)
        assertEquals("1", result[1].installedVersion)
        assertEquals(listOf(26_312_466L, 1_048_576L, 2_097_152L), result.map { it.pack.sizeBytes })
    }

    private fun pack(id: String, version: String, size: Long) = CatalogPack(
        ContentPackId.from(id), version, listOf(SignCardId.from("word-$id")), size,
    )
}
