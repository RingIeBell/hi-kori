package com.ringlebell.signkorean.domain

import com.ringlebell.signkorean.domain.catalog.CatalogCard
import com.ringlebell.signkorean.domain.catalog.CatalogPack
import java.net.URI

data class DownloadablePack(
    val pack: CatalogPack,
    val archiveUrl: String,
    val archiveSha256: String,
    val downloadSizeBytes: Long,
    val titles: Map<LocaleTag, String>,
) {
    init {
        require(pack.id.value.matches(Regex("[A-Za-z0-9_-]{1,64}"))) { "Pack ID is not a safe path component." }
        require(pack.version.matches(Regex("[A-Za-z0-9._-]{1,64}"))) { "Pack version is not a safe path component." }
        val uri = URI(archiveUrl)
        require(uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()) {
            "Pack archives must use HTTPS."
        }
        require(archiveSha256.matches(Regex("[A-Fa-f0-9]{64}"))) { "Archive SHA-256 must contain 64 hexadecimal characters." }
        require(downloadSizeBytes in 1..MAX_ARCHIVE_BYTES) { "Archive size is outside the supported limit." }
        require(pack.id.value != "core") { "The bundled core pack cannot be downloaded as an optional pack." }
        require(pack.cardIds.isNotEmpty() && pack.cardIds.distinct().size == pack.cardIds.size) { "Pack card IDs must be non-empty and unique." }
        require(pack.sizeBytes == null || pack.sizeBytes in 1..MAX_EXPANDED_BYTES) { "Expanded pack size is outside the supported limit." }
        require(titles.keys.map { it.value }.containsAll(listOf("en", "ja"))) { "Pack title must be provided in English and Japanese." }
        listOf("en", "ja").forEach { language ->
            require(titles[LocaleTag.from(language)]?.isNotBlank() == true) { "Pack title is missing for $language." }
        }
    }
}

private const val MAX_ARCHIVE_BYTES = 100L * 1024 * 1024
private const val MAX_EXPANDED_BYTES = 200L * 1024 * 1024

data class InstalledPackContent(
    val pack: CatalogPack,
    val cards: List<CatalogCard>,
)
