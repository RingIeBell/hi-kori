package com.ringlebell.signkorean.data.catalog

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import com.ringlebell.signkorean.domain.ContentPackId
import com.ringlebell.signkorean.domain.catalog.CatalogPack
import com.ringlebell.signkorean.domain.port.PackDistribution
import com.ringlebell.signkorean.domain.InstalledPackContent
import kotlinx.coroutines.runBlocking
import org.junit.Test

class AssetWordCatalogTest {
    @Test
    fun loadsManifestThroughInjectedTextReader() {
        var requestedPath = ""
        val fakeReader = CatalogTextReader { path ->
            requestedPath = path
            File("src/main/assets/$path").readText()
        }
        val manifest = AssetWordCatalog(fakeReader).load()
        assertEquals("catalog/manifest.v1.json", requestedPath)
        assertEquals(101, manifest.cards.size)
        assertTrue(manifest.cards.first().koreanText == "호떡")
        assertEquals("대전광역시청", manifest.cards.last().koreanText)
        assertEquals(101, manifest.packs.single { it.id.value == "core" }.cardIds.size)
    }

    @Test
    fun packagedCatalogHasAllImagesAndNoUnresolvedRightsReviews() {
        val catalogDirectory = File("src/main/assets/catalog")
        val fakeReader = CatalogTextReader { path -> File("src/main/assets/$path").readText() }
        val manifest = AssetWordCatalog(fakeReader).load()
        val availableMedia = catalogDirectory.walkTopDown().filter(File::isFile).map { file ->
            file.relativeTo(catalogDirectory).invariantSeparatorsPath
        }.toSet()

        val result = com.ringlebell.signkorean.domain.catalog.CatalogManifestValidator.validate(manifest, availableMedia)

        assertTrue("Catalog issues: ${result.issues}", result.isValid)
        assertTrue("Release readiness issues: ${result.rightsReviewRequired}", result.isReleaseReady)
        assertEquals(0, result.rightsReviewRequired.size)
    }

    @Test
    fun mergesInstalledPackAndRewritesMediaReferencesForOfflineFiles() {
        val manifestText = File("src/main/assets/catalog/manifest.v1.json").readText()
        val base = CatalogManifestJsonParser.parse(manifestText)
        val original = base.cards.first()
        val offlineCard = original.copy(
            id = com.ringlebell.signkorean.domain.SignCardId.from("extra-card"),
            image = original.image.copy(reference = "offline/extra-pack/2.0/images/extra.jpg"),
            audioReference = "offline/extra-pack/2.0/audio/extra.mp3",
        )
        val offlinePack = CatalogPack(ContentPackId.from("extra-pack"), "2.0", listOf(offlineCard.id))
        val distribution = object : PackDistribution {
            override suspend fun availablePacks() = emptyList<com.ringlebell.signkorean.domain.DownloadablePack>()
            override suspend fun download(pack: com.ringlebell.signkorean.domain.DownloadablePack, onProgress: (Float) -> Unit) = Unit
            override suspend fun remove(packId: ContentPackId) = Unit
            override fun installedContent() = listOf(InstalledPackContent(offlinePack, listOf(offlineCard)))
        }
        val catalog = AssetWordCatalog(CatalogTextReader { manifestText }, distribution).load()
        val merged = catalog.cards.single { it.id == offlineCard.id }
        assertEquals("offline/extra-pack/2.0/images/extra.jpg", merged.image.reference)
        assertEquals("offline/extra-pack/2.0/audio/extra.mp3", merged.audioReference)
        assertEquals(offlinePack, catalog.packs.single { it.id == offlinePack.id })
    }
}
