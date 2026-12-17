package com.example.businessconnect

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class ShelfViewModel(
    private val dao: ShelfDao,
    private val userId: Int
) : ViewModel() {

    val outOfStockCount: Flow<Int> = dao.countOutOfStock(userId)
    val planogramCount: Flow<Int> = dao.countPlanogram(userId)
    val shareOfShelfCount: Flow<Int> = dao.countShareOfShelf(userId)
    val shelfHealthCount: Flow<Int> = dao.countShelfHealth(userId)

    fun saveOutOfStock(
        store: BusinessEntity?,
        productName: String,
        notes: String
    ) {
        viewModelScope.launch {
            dao.insertOutOfStock(
                OutOfStockEntity(
                    userId = userId,
                    businessId = store?.id ?: 0,
                    storeName = store?.businessName ?: "",
                    productName = productName.trim(),
                    notes = notes.trim()
                )
            )
        }
    }

    fun savePlanogram(
        store: BusinessEntity?,
        eyeLevelPlaced: Boolean,
        eyeLevelNotes: String,
        topTierMoved: Boolean,
        topTierNotes: String
    ) {
        viewModelScope.launch {
            dao.insertPlanogram(
                PlanogramEntity(
                    userId = userId,
                    businessId = store?.id ?: 0,
                    storeName = store?.businessName ?: "",
                    eyeLevelPlaced = eyeLevelPlaced,
                    eyeLevelNotes = eyeLevelNotes.trim(),
                    topTierMoved = topTierMoved,
                    topTierNotes = topTierNotes.trim()
                )
            )
        }
    }

    fun saveShareOfShelf(
        store: BusinessEntity?,
        totalDrops: Double,
        companyName: String,
        companyAmount: Double,
        competitor1Name: String,
        competitor1Amount: Double,
        competitor2Name: String,
        competitor2Amount: Double
    ) {
        fun pct(amount: Double) =
            if (totalDrops > 0) amount / totalDrops * 100.0 else 0.0

        viewModelScope.launch {
            dao.insertShareOfShelf(
                ShareOfShelfEntity(
                    userId = userId,
                    businessId = store?.id ?: 0,
                    storeName = store?.businessName ?: "",
                    totalDrops = totalDrops,
                    companyName = companyName.trim(),
                    companyAmount = companyAmount,
                    companyContribution = pct(companyAmount),
                    competitor1Name = competitor1Name.trim(),
                    competitor1Amount = competitor1Amount,
                    competitor1Contribution = pct(competitor1Amount),
                    competitor2Name = competitor2Name.trim(),
                    competitor2Amount = competitor2Amount,
                    competitor2Contribution = pct(competitor2Amount)
                )
            )
        }
    }

    fun saveShelfHealth(
        store: BusinessEntity?,
        damaged: Boolean,
        dusty: Boolean,
        expiringSoon: Boolean
    ) {
        viewModelScope.launch {
            dao.insertShelfHealth(
                ShelfHealthEntity(
                    userId = userId,
                    businessId = store?.id ?: 0,
                    storeName = store?.businessName ?: "",
                    damaged = damaged,
                    dusty = dusty,
                    expiringSoon = expiringSoon
                )
            )
        }
    }

    // ---------------- 2. Pricing, POS & Trade Promotions ----------------

    val priceLabelCount: Flow<Int> = dao.countPriceLabels(userId)
    val secondaryDisplayCount: Flow<Int> = dao.countSecondaryDisplays(userId, false)
    val crossMerchCount: Flow<Int> = dao.countCrossMerch(userId, false)

    // ---------------- 3. Competitor intelligence ----------------

    val competitorNewProductsCount: Flow<Int> =
        dao.countCompetitorIntel(userId, CATEGORY_NEW_PRODUCTS)
    val competitorPricingCount: Flow<Int> =
        dao.countCompetitorIntel(userId, CATEGORY_PRICING)
    val competitorDisplayCount: Flow<Int> = dao.countSecondaryDisplays(userId, true)
    val competitorCrossMerchCount: Flow<Int> = dao.countCrossMerch(userId, true)

    // ---------------- 4. Retailer relationship ----------------

    val repRelationshipCount: Flow<Int> = dao.countRelationship(userId, CATEGORY_REP)
    val merchRelationshipCount: Flow<Int> = dao.countRelationship(userId, CATEGORY_MERCH)

    // ---------------- 5. Other ----------------

    val otherNotesCount: Flow<Int> = dao.countOtherNotes(userId)

    fun savePriceLabels(
        store: BusinessEntity?,
        tagCorrect: Boolean,
        tagComment: String,
        promoActive: Boolean,
        promoComment: String,
        salePriceCharged: Boolean,
        salePriceComment: String
    ) {
        viewModelScope.launch {
            dao.insertPriceLabel(
                PriceLabelEntity(
                    userId = userId,
                    businessId = store?.id ?: 0,
                    storeName = store?.businessName ?: "",
                    tagCorrect = tagCorrect,
                    tagComment = tagComment.trim(),
                    promoActive = promoActive,
                    promoComment = promoComment.trim(),
                    salePriceCharged = salePriceCharged,
                    salePriceComment = salePriceComment.trim()
                )
            )
        }
    }

    fun saveSecondaryDisplay(
        store: BusinessEntity?,
        isCompetitor: Boolean,
        competitorName: String,
        displayCount: Int,
        location: String
    ) {
        viewModelScope.launch {
            dao.insertSecondaryDisplay(
                SecondaryDisplayEntity(
                    userId = userId,
                    businessId = store?.id ?: 0,
                    storeName = store?.businessName ?: "",
                    isCompetitor = isCompetitor,
                    competitorName = competitorName.trim(),
                    displayCount = displayCount,
                    location = location.trim()
                )
            )
        }
    }

    fun saveCrossMerch(
        store: BusinessEntity?,
        isCompetitor: Boolean,
        pairedLogically: Boolean,
        comment: String
    ) {
        viewModelScope.launch {
            dao.insertCrossMerch(
                CrossMerchEntity(
                    userId = userId,
                    businessId = store?.id ?: 0,
                    storeName = store?.businessName ?: "",
                    isCompetitor = isCompetitor,
                    pairedLogically = pairedLogically,
                    comment = comment.trim()
                )
            )
        }
    }

    fun saveCompetitorIntel(
        store: BusinessEntity?,
        category: String,
        observed: Boolean,
        comment: String
    ) {
        viewModelScope.launch {
            dao.insertCompetitorIntel(
                CompetitorIntelEntity(
                    userId = userId,
                    businessId = store?.id ?: 0,
                    storeName = store?.businessName ?: "",
                    category = category,
                    observed = observed,
                    comment = comment.trim()
                )
            )
        }
    }

    fun saveRelationship(
        store: BusinessEntity?,
        category: String,
        rating: String
    ) {
        viewModelScope.launch {
            dao.insertRelationship(
                RelationshipEntity(
                    userId = userId,
                    businessId = store?.id ?: 0,
                    storeName = store?.businessName ?: "",
                    category = category,
                    rating = rating
                )
            )
        }
    }

    fun saveOtherNote(
        store: BusinessEntity?,
        comment: String
    ) {
        viewModelScope.launch {
            dao.insertOtherNote(
                OtherNoteEntity(
                    userId = userId,
                    businessId = store?.id ?: 0,
                    storeName = store?.businessName ?: "",
                    comment = comment.trim()
                )
            )
        }
    }

    // ---------------- Saved audits (everything in one list) ----------------

    val savedItems: Flow<List<SavedItem>> = combine(
        listOf(
            dao.allOutOfStock(userId).map { l -> l.map { it.toSaved() } },
            dao.allPlanogram(userId).map { l -> l.map { it.toSaved() } },
            dao.allShareOfShelf(userId).map { l -> l.map { it.toSaved() } },
            dao.allShelfHealth(userId).map { l -> l.map { it.toSaved() } },
            dao.allPriceLabels(userId).map { l -> l.map { it.toSaved() } },
            dao.allSecondaryDisplay(userId).map { l -> l.map { it.toSaved() } },
            dao.allCrossMerch(userId).map { l -> l.map { it.toSaved() } },
            dao.allCompetitorIntel(userId).map { l -> l.map { it.toSaved() } },
            dao.allRelationship(userId).map { l -> l.map { it.toSaved() } },
            dao.allOtherNotes(userId).map { l -> l.map { it.toSaved() } }
        )
    ) { parts ->
        parts.toList().flatten().sortedByDescending { it.capturedAt }
    }

    fun deleteSaved(item: SavedItem) {
        viewModelScope.launch {
            when (item.table) {
                SavedTable.OUT_OF_STOCK -> dao.deleteOutOfStock(item.id, userId)
                SavedTable.PLANOGRAM -> dao.deletePlanogram(item.id, userId)
                SavedTable.SHARE_OF_SHELF -> dao.deleteShareOfShelf(item.id, userId)
                SavedTable.SHELF_HEALTH -> dao.deleteShelfHealth(item.id, userId)
                SavedTable.PRICE_LABELS -> dao.deletePriceLabels(item.id, userId)
                SavedTable.SECONDARY_DISPLAY -> dao.deleteSecondaryDisplay(item.id, userId)
                SavedTable.CROSS_MERCH -> dao.deleteCrossMerch(item.id, userId)
                SavedTable.COMPETITOR_INTEL -> dao.deleteCompetitorIntel(item.id, userId)
                SavedTable.RELATIONSHIP -> dao.deleteRelationship(item.id, userId)
                SavedTable.OTHER -> dao.deleteOtherNotes(item.id, userId)
            }
        }
    }

    companion object {
        const val CATEGORY_NEW_PRODUCTS = "NEW_PRODUCTS"
        const val CATEGORY_PRICING = "PRICING_DISCOUNTS"
        const val CATEGORY_REP = "REP"
        const val CATEGORY_MERCH = "MERCHANDISE"
    }
}

class ShelfViewModelFactory(
    private val dao: ShelfDao,
    private val userId: Int
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ShelfViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ShelfViewModel(dao, userId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
