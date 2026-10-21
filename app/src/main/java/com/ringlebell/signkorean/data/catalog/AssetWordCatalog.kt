package com.ringlebell.signkorean.data.catalog

import android.content.Context
import com.ringlebell.signkorean.domain.catalog.CatalogManifest
import com.ringlebell.signkorean.domain.port.WordCatalog
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

fun interface CatalogTextReader {
    fun read(path: String): String
}

class AssetWordCatalog @Inject constructor(
    private val reader: CatalogTextReader,
) : WordCatalog {
    override fun load(): CatalogManifest = CatalogManifestJsonParser.parse(reader.read(MANIFEST_PATH))

    private companion object {
        const val MANIFEST_PATH = "catalog/manifest.v1.json"
    }
}

class AndroidCatalogTextReader @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : CatalogTextReader {
    override fun read(path: String): String = context.assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }
}
