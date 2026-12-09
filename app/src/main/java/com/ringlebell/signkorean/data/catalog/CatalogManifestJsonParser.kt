package com.ringlebell.signkorean.data.catalog

import com.ringlebell.signkorean.domain.ContentPackId
import com.ringlebell.signkorean.domain.LocaleTag
import com.ringlebell.signkorean.domain.LocalizedMeaning
import com.ringlebell.signkorean.domain.SignCardId
import com.ringlebell.signkorean.domain.catalog.CatalogCard
import com.ringlebell.signkorean.domain.catalog.CatalogImage
import com.ringlebell.signkorean.domain.catalog.CatalogManifest
import com.ringlebell.signkorean.domain.catalog.CatalogPack
import com.ringlebell.signkorean.domain.catalog.MediaRightsStatus
import com.ringlebell.signkorean.domain.catalog.SourceAttribution
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

/** Converts the versioned wire format into validated domain-facing catalog values. */
object CatalogManifestJsonParser {
    private val json = Json { ignoreUnknownKeys = false }

    fun parse(source: String): CatalogManifest {
        val dto = json.decodeFromString<ManifestDto>(source)
        require(dto.cards.all { it.image.focalPoint.size == 2 }) {
            "Each image focalPoint must contain exactly two coordinates."
        }
        return CatalogManifest(
            schemaVersion = dto.schemaVersion,
            defaultLocale = LocaleTag.from(dto.defaultLocale),
            cards = dto.cards.map { card ->
                CatalogCard(
                    id = SignCardId.from(card.id),
                    order = card.order,
                    koreanText = card.koreanText,
                    romanizedPronunciation = card.romanizedPronunciation,
                    meanings = card.meanings.mapKeys { LocaleTag.from(it.key) }.mapValues { (locale, meaning) ->
                        LocalizedMeaning(locale, meaning.label, meaning.context)
                    },
                    image = CatalogImage(card.image.reference, card.image.altText, card.image.focalPoint[0], card.image.focalPoint[1]),
                    audioReference = card.audioReference,
                    source = SourceAttribution(
                        card.source.creator,
                        card.source.sourceUrl,
                        card.source.licenseId,
                        MediaRightsStatus.valueOf(card.source.rightsStatus),
                    ),
                    regions = card.regions.toSet(),
                    isShared = card.isShared,
                )
            },
            packs = dto.packs.map { CatalogPack(ContentPackId.from(it.id), it.version, it.cardIds.map(SignCardId::from), it.sizeBytes) },
        )
    }
}

@Serializable private data class ManifestDto(val schemaVersion: Int, val defaultLocale: String, val cards: List<CardDto>, val packs: List<PackDto>)
@Serializable private data class CardDto(
    val id: String, val order: Int, val koreanText: String, val romanizedPronunciation: String,
    val meanings: Map<String, MeaningDto>, val image: ImageDto, val audioReference: String? = null, val source: SourceDto,
    val regions: List<String> = emptyList(), val isShared: Boolean = false,
)
@Serializable private data class MeaningDto(val label: String, val context: String)
@Serializable private data class ImageDto(val reference: String, val altText: String, val focalPoint: List<Double>)
@Serializable private data class SourceDto(val creator: String, val sourceUrl: String, val licenseId: String, val rightsStatus: String)
@Serializable private data class PackDto(val id: String, val version: String, val cardIds: List<String>, val sizeBytes: Long? = null)
