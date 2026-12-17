package com.example.businessconnect

import java.util.Locale

enum class SavedTable {
    OUT_OF_STOCK, PLANOGRAM, SHARE_OF_SHELF, SHELF_HEALTH, PRICE_LABELS,
    SECONDARY_DISPLAY, CROSS_MERCH, COMPETITOR_INTEL, RELATIONSHIP, OTHER
}

const val GROUP_SHELF = "On shelf"
const val GROUP_PRICING = "Pricing & POS"
const val GROUP_COMPETITOR = "Competitors"
const val GROUP_RELATIONSHIP = "Relationship"
const val GROUP_OTHER = "Other"

val SAVED_GROUPS = listOf(GROUP_SHELF, GROUP_PRICING, GROUP_COMPETITOR, GROUP_RELATIONSHIP, GROUP_OTHER)

/** One saved audit entry, flattened so every type can be shown in one list. */
data class SavedItem(
    val table: SavedTable,
    val id: Int,
    val group: String,
    val title: String,
    val store: String,
    val capturedAt: Long,
    val details: List<String>
)

private fun yn(value: Boolean) = if (value) "Yes" else "No"

private fun pct(value: Double) = String.format(Locale.US, "%.1f%%", value)

private fun num(value: Double) =
    if (value % 1.0 == 0.0) value.toLong().toString() else String.format(Locale.US, "%.2f", value)

private fun MutableList<String>.addIfNotBlank(label: String, value: String) {
    if (value.isNotBlank()) add("$label: $value")
}

fun OutOfStockEntity.toSaved() = SavedItem(
    SavedTable.OUT_OF_STOCK, id, GROUP_SHELF, "Out of stock", storeName, capturedAt,
    buildList<String> {
        addIfNotBlank("Product", productName)
        addIfNotBlank("Notes", notes)
    }
)

fun PlanogramEntity.toSaved() = SavedItem(
    SavedTable.PLANOGRAM, id, GROUP_SHELF, "Planogram adherence", storeName, capturedAt,
    buildList<String> {
        add("Eye level is buy level zone: ${yn(eyeLevelPlaced)}")
        addIfNotBlank("Notes", eyeLevelNotes)
        add("Top tier SKUs moved to bottom shelves: ${yn(topTierMoved)}")
        addIfNotBlank("Notes", topTierNotes)
    }
)

fun ShareOfShelfEntity.toSaved() = SavedItem(
    SavedTable.SHARE_OF_SHELF, id, GROUP_SHELF, "Share of shelf", storeName, capturedAt,
    buildList<String> {
        add("Total drops: ${num(totalDrops)}")
        add("${companyName.ifBlank { "My company" }}: ${num(companyAmount)} (${pct(companyContribution)})")
        add("${competitor1Name.ifBlank { "Competitor 1" }}: ${num(competitor1Amount)} (${pct(competitor1Contribution)})")
        add("${competitor2Name.ifBlank { "Competitor 2" }}: ${num(competitor2Amount)} (${pct(competitor2Contribution)})")
    }
)

fun ShelfHealthEntity.toSaved() = SavedItem(
    SavedTable.SHELF_HEALTH, id, GROUP_SHELF, "Shelf health & rotation", storeName, capturedAt,
    listOf(
        "Damaged: ${yn(damaged)}",
        "Dusty: ${yn(dusty)}",
        "Expiring soon: ${yn(expiringSoon)}"
    )
)

fun PriceLabelEntity.toSaved() = SavedItem(
    SavedTable.PRICE_LABELS, id, GROUP_PRICING, "Price labels", storeName, capturedAt,
    buildList<String> {
        add("Shelf tag correct: ${yn(tagCorrect)}")
        addIfNotBlank("Comment", tagComment)
        add("Promo prices active during campaign: ${yn(promoActive)}")
        addIfNotBlank("Comment", promoComment)
        add("Sale price charged during sale: ${yn(salePriceCharged)}")
        addIfNotBlank("Comment", salePriceComment)
    }
)

fun SecondaryDisplayEntity.toSaved() = SavedItem(
    SavedTable.SECONDARY_DISPLAY, id,
    if (isCompetitor) GROUP_COMPETITOR else GROUP_PRICING,
    if (isCompetitor) "Competitor secondary displays" else "Secondary displays",
    storeName, capturedAt,
    buildList<String> {
        if (isCompetitor) addIfNotBlank("Competitor", competitorName)
        add("Number of displays: $displayCount")
        add("Location: $location")
    }
)

fun CrossMerchEntity.toSaved() = SavedItem(
    SavedTable.CROSS_MERCH, id,
    if (isCompetitor) GROUP_COMPETITOR else GROUP_PRICING,
    if (isCompetitor) "Competitor cross merchandising" else "Cross merchandising",
    storeName, capturedAt,
    buildList<String> {
        add("Paired logically with complementary items: ${yn(pairedLogically)}")
        addIfNotBlank("Where", comment)
    }
)

fun CompetitorIntelEntity.toSaved() = SavedItem(
    SavedTable.COMPETITOR_INTEL, id, GROUP_COMPETITOR,
    if (category == ShelfViewModel.CATEGORY_NEW_PRODUCTS) "Competitors new products"
    else "Pricing & discount aggression",
    storeName, capturedAt,
    buildList<String> {
        add("Seen: ${yn(observed)}")
        addIfNotBlank("Details", comment)
    }
)

fun RelationshipEntity.toSaved() = SavedItem(
    SavedTable.RELATIONSHIP, id, GROUP_RELATIONSHIP,
    if (category == ShelfViewModel.CATEGORY_REP) "Rep with store" else "Merchandise",
    storeName, capturedAt,
    listOf("Rating: $rating")
)

fun OtherNoteEntity.toSaved() = SavedItem(
    SavedTable.OTHER, id, GROUP_OTHER, "Other comment", storeName, capturedAt,
    listOf(comment)
)
