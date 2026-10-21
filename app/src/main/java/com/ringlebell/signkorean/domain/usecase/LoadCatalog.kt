package com.ringlebell.signkorean.domain.usecase

import com.ringlebell.signkorean.domain.catalog.CatalogManifest
import com.ringlebell.signkorean.domain.port.WordCatalog

class LoadCatalog(private val catalog: WordCatalog) {
    operator fun invoke(): CatalogManifest = catalog.load()
}
