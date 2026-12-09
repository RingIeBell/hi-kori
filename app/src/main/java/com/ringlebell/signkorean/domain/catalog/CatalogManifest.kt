package com.ringlebell.signkorean.domain.catalog

import com.ringlebell.signkorean.domain.ContentPackId
import com.ringlebell.signkorean.domain.LocaleTag
import com.ringlebell.signkorean.domain.LocalizedMeaning
import com.ringlebell.signkorean.domain.SignCardId

data class CatalogManifest(
    val schemaVersion: Int,
    val defaultLocale: LocaleTag,
    val cards: List<CatalogCard>,
    val packs: List<CatalogPack>,
)

data class CatalogCard(
    val id: SignCardId,
    val order: Int,
    val koreanText: String,
    val romanizedPronunciation: String,
    val meanings: Map<LocaleTag, LocalizedMeaning>,
    val image: CatalogImage,
    val audioReference: String? = null,
    val source: SourceAttribution,
    val regions: Set<String> = emptySet(),
    val isShared: Boolean = false,
)

data class CatalogImage(
    val reference: String,
    val altText: String,
    val focalX: Double = 0.5,
    val focalY: Double = 0.5,
)

data class SourceAttribution(
    val creator: String,
    val sourceUrl: String,
    val licenseId: String,
    val rightsStatus: MediaRightsStatus = MediaRightsStatus.REVIEW_REQUIRED,
)

enum class MediaRightsStatus { VERIFIED, REVIEW_REQUIRED }

/** A manifest DTO intentionally remains permissive so invalid JSON can be reported, not crash decoding. */
data class CatalogPack(
    val id: ContentPackId,
    val version: String,
    val cardIds: List<SignCardId>,
    val sizeBytes: Long? = null,
)
