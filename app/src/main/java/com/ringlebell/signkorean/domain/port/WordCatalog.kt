package com.ringlebell.signkorean.domain.port

import com.ringlebell.signkorean.domain.catalog.CatalogManifest

interface WordCatalog {
    fun load(): CatalogManifest
}
