package com.ringlebell.signkorean.domain

/** Builds a stable learning deck from every installed content pack. */
object LearningDeckBuilder {
    /**
     * Combines installed pack memberships, ignoring empty packs and removing overlaps.
     * The catalog's editorial order is the single source of display order.
     */
    fun combine(
        installedPackCardIds: List<List<SignCardId>>,
        editorialOrder: List<SignCardId>,
    ): List<SignCardId> {
        require(editorialOrder.distinct().size == editorialOrder.size) {
            "Editorial order must not contain duplicate card IDs."
        }
        val installedCards = installedPackCardIds.flatten().toSet()
        val unknownCards = installedCards - editorialOrder.toSet()
        require(unknownCards.isEmpty()) { "Installed packs contain cards absent from the editorial catalog." }
        return editorialOrder.filter(installedCards::contains)
    }
}
