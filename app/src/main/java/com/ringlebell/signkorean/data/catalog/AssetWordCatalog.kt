package com.ringlebell.signkorean.data.catalog

import android.content.Context
import com.ringlebell.signkorean.domain.catalog.CatalogManifest
import com.ringlebell.signkorean.domain.port.WordCatalog
import com.ringlebell.signkorean.domain.port.PackDistribution
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

fun interface CatalogTextReader {
    fun read(path: String): String
}

class AssetWordCatalog @Inject constructor(
    private val reader: CatalogTextReader,
    private val packDistribution: PackDistribution = EmptyPackDistribution,
) : WordCatalog {
    override fun load(): CatalogManifest {
        val bundled = CatalogManifestJsonParser.parse(reader.read(MANIFEST_PATH))
        val installed = packDistribution.installedContent()
        return bundled.copy(
            packs = (bundled.packs + installed.map { it.pack }).distinctBy { it.id },
            cards = (bundled.cards + installed.flatMap { it.cards }).distinctBy { it.id },
        )
    }

    private companion object {
        const val MANIFEST_PATH = "catalog/manifest.v1.json"
    }
}

private object EmptyPackDistribution : PackDistribution {
    override suspend fun availablePacks() = emptyList<com.ringlebell.signkorean.domain.DownloadablePack>()
    override suspend fun download(pack: com.ringlebell.signkorean.domain.DownloadablePack, onProgress: (Float) -> Unit) = Unit
    override suspend fun remove(packId: com.ringlebell.signkorean.domain.ContentPackId) = Unit
    override fun installedContent() = emptyList<com.ringlebell.signkorean.domain.InstalledPackContent>()
}

class AndroidCatalogTextReader @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : CatalogTextReader {
    override fun read(path: String): String = context.assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }
}
