package com.ringlebell.signkorean.data.catalog

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
        assertEquals(17, manifest.cards.size)
        assertTrue(manifest.cards.first().koreanText == "호떡")
    }
}
