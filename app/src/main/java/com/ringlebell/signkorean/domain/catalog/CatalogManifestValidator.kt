package com.ringlebell.signkorean.domain.catalog

import com.ringlebell.signkorean.domain.LocaleTag
import com.ringlebell.signkorean.domain.SignCardId
import java.net.URI

enum class CatalogIssueCode {
    UNSUPPORTED_SCHEMA_VERSION,
    EMPTY_CATALOG,
    DUPLICATE_CARD_ID,
    DUPLICATE_ORDER,
    INVALID_ORDER,
    MISSING_KOREAN_TEXT,
    MISSING_PRONUNCIATION,
    REQUIRED_LOCALE_MISSING,
    MEANING_LOCALE_MISMATCH,
    MISSING_IMAGE_ALT_TEXT,
    INVALID_IMAGE_PATH,
    INVALID_AUDIO_PATH,
    UNSAFE_MEDIA_PATH,
    MEDIA_FILE_MISSING,
    INVALID_FOCAL_POINT,
    MISSING_AUDIO_FILE,
    MISSING_SOURCE,
    MISSING_LICENSE,
    DUPLICATE_PACK_ID,
    INVALID_PACK,
    DUPLICATE_PACK_CARD,
    UNKNOWN_PACK_CARD,
    UNKNOWN_CARD_REGION,
}

data class CatalogIssue(
    val code: CatalogIssueCode,
    val location: String,
)

data class CatalogValidationResult(
    val issues: List<CatalogIssue>,
    val rightsReviewRequired: Set<SignCardId> = emptySet(),
) {
    val isValid: Boolean get() = issues.isEmpty()
    val isReleaseReady: Boolean get() = isValid && rightsReviewRequired.isEmpty()
}

object CatalogManifestValidator {
    private val requiredLocales = listOf(LocaleTag.from("en"), LocaleTag.from("ja"))
    private val supportedRegions = setOf("seoul", "busan", "jeju", "jeonju", "daejeon")
    private val imagePath = Regex("images/[A-Za-z0-9._/-]+\\.(?:jpg|jpeg|png|webp)", RegexOption.IGNORE_CASE)
    private val audioPath = Regex("audio/[A-Za-z0-9._/-]+\\.(?:mp3|ogg|wav)", RegexOption.IGNORE_CASE)

    fun validate(manifest: CatalogManifest, availableMedia: Set<String>): CatalogValidationResult {
        val issues = mutableListOf<CatalogIssue>()
        val rightsReviewRequired = mutableSetOf<SignCardId>()
        fun report(code: CatalogIssueCode, location: String) { issues += CatalogIssue(code, location) }

        if (manifest.schemaVersion != 1) report(CatalogIssueCode.UNSUPPORTED_SCHEMA_VERSION, "schemaVersion")
        if (manifest.cards.isEmpty()) report(CatalogIssueCode.EMPTY_CATALOG, "cards")

        manifest.cards.groupBy { it.id }.filterValues { it.size > 1 }.keys.forEach {
            report(CatalogIssueCode.DUPLICATE_CARD_ID, "cards[$it].id")
        }
        manifest.cards.groupBy { it.order }.filterValues { it.size > 1 }.keys.forEach {
            report(CatalogIssueCode.DUPLICATE_ORDER, "cards[order=$it]")
        }

        manifest.cards.forEach { card ->
            val location = "cards[${card.id}]"
            if (card.order < 0) report(CatalogIssueCode.INVALID_ORDER, "$location.order")
            (card.regions - supportedRegions).forEach { report(CatalogIssueCode.UNKNOWN_CARD_REGION, "$location.regions[$it]") }
            if (card.koreanText.isBlank()) report(CatalogIssueCode.MISSING_KOREAN_TEXT, "$location.koreanText")
            if (card.romanizedPronunciation.isBlank()) report(CatalogIssueCode.MISSING_PRONUNCIATION, "$location.romanizedPronunciation")
            requiredLocales.filterNot(card.meanings::containsKey).forEach {
                report(CatalogIssueCode.REQUIRED_LOCALE_MISSING, "$location.meanings.${it.value}")
            }
            card.meanings.forEach { (key, value) ->
                if (key != value.locale) report(CatalogIssueCode.MEANING_LOCALE_MISMATCH, "$location.meanings.${key.value}")
            }

            if (card.image.altText.isBlank()) report(CatalogIssueCode.MISSING_IMAGE_ALT_TEXT, "$location.image.altText")
            if (!isSafeMediaReference(card.image.reference)) {
                report(CatalogIssueCode.UNSAFE_MEDIA_PATH, "$location.image.reference")
            } else if (!imagePath.matches(card.image.reference)) {
                report(CatalogIssueCode.INVALID_IMAGE_PATH, "$location.image.reference")
            } else if (card.image.reference !in availableMedia) {
                report(CatalogIssueCode.MEDIA_FILE_MISSING, "$location.image.reference")
            }
            if (card.image.focalX !in 0.0..1.0 || card.image.focalY !in 0.0..1.0) {
                report(CatalogIssueCode.INVALID_FOCAL_POINT, "$location.image.focalPoint")
            }
            card.audioReference?.let { reference ->
                if (!isSafeMediaReference(reference)) {
                    report(CatalogIssueCode.UNSAFE_MEDIA_PATH, "$location.audioReference")
                } else if (!audioPath.matches(reference)) {
                    report(CatalogIssueCode.INVALID_AUDIO_PATH, "$location.audioReference")
                } else if (reference !in availableMedia) {
                    report(CatalogIssueCode.MISSING_AUDIO_FILE, "$location.audioReference")
                }
            }
            if (card.source.creator.isBlank() || !isHttpsUrl(card.source.sourceUrl)) {
                report(CatalogIssueCode.MISSING_SOURCE, "$location.source")
            }
            if (card.source.licenseId.isBlank()) report(CatalogIssueCode.MISSING_LICENSE, "$location.source.licenseId")
            if (card.source.rightsStatus == MediaRightsStatus.REVIEW_REQUIRED) rightsReviewRequired += card.id
        }

        manifest.packs.groupBy { it.id }.filterValues { it.size > 1 }.keys.forEach {
            report(CatalogIssueCode.DUPLICATE_PACK_ID, "packs[$it].id")
        }
        val cardIds = manifest.cards.mapTo(mutableSetOf()) { it.id }
        manifest.packs.forEach { pack ->
            val location = "packs[${pack.id}]"
            if (pack.version.isBlank() || pack.cardIds.isEmpty() || pack.sizeBytes?.let { it < 0 } == true) {
                report(CatalogIssueCode.INVALID_PACK, location)
            }
            if (pack.cardIds.distinct().size != pack.cardIds.size) report(CatalogIssueCode.DUPLICATE_PACK_CARD, "$location.cardIds")
            pack.cardIds.filterNot(cardIds::contains).forEach {
                report(CatalogIssueCode.UNKNOWN_PACK_CARD, "$location.cardIds[$it]")
            }
        }

        if (manifest.cards.none { manifest.defaultLocale in it.meanings }) {
            report(CatalogIssueCode.REQUIRED_LOCALE_MISSING, "defaultLocale.${manifest.defaultLocale.value}")
        }
        return CatalogValidationResult(issues.distinct(), rightsReviewRequired)
    }

    private fun isSafeMediaReference(reference: String): Boolean =
        reference.isNotBlank() && !reference.startsWith('/') && '\\' !in reference &&
            reference.split('/').all { it.isNotBlank() && it != "." && it != ".." }

    private fun isHttpsUrl(value: String): Boolean = runCatching {
        val uri = URI(value)
        uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()
    }.getOrDefault(false)
}
