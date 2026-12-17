package com.example.businessconnect

import androidx.room.Entity
import androidx.room.PrimaryKey

// =============================================================
// ON SHELF EXECUTION & AVAILABILITY - LOCAL DATABASE TABLES
// businessId = 0 means "no store selected".
// =============================================================

@Entity(tableName = "shelf_out_of_stock")
data class OutOfStockEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val businessId: Int = 0,
    val storeName: String = "",
    val productName: String = "",
    val notes: String = "",
    val capturedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "shelf_planogram")
data class PlanogramEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val businessId: Int = 0,
    val storeName: String = "",
    // Is the product placed in the "Eye level is buy level" zone?
    val eyeLevelPlaced: Boolean,
    val eyeLevelNotes: String = "",
    // Have retail staff moved top tier SKUs to the bottom shelves?
    val topTierMoved: Boolean,
    val topTierNotes: String = "",
    val capturedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "shelf_share_of_shelf")
data class ShareOfShelfEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val businessId: Int = 0,
    val storeName: String = "",
    val totalDrops: Double,
    val companyName: String = "",
    val companyAmount: Double = 0.0,
    val companyContribution: Double = 0.0,
    val competitor1Name: String = "",
    val competitor1Amount: Double = 0.0,
    val competitor1Contribution: Double = 0.0,
    val competitor2Name: String = "",
    val competitor2Amount: Double = 0.0,
    val competitor2Contribution: Double = 0.0,
    val capturedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "shelf_health")
data class ShelfHealthEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val businessId: Int = 0,
    val storeName: String = "",
    val damaged: Boolean,
    val dusty: Boolean,
    val expiringSoon: Boolean,
    val capturedAt: Long = System.currentTimeMillis()
)

// =============================================================
// 2. PRICING, POS & TRADE PROMOTIONS
// =============================================================

@Entity(tableName = "shelf_price_labels")
data class PriceLabelEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val businessId: Int = 0,
    val storeName: String = "",
    // Is the shelf tag correct?
    val tagCorrect: Boolean,
    val tagComment: String = "",
    // Are promotional prices active during the campaign period?
    val promoActive: Boolean,
    val promoComment: String = "",
    // Is the store charging the sale price (not full price) during the advertised sale?
    val salePriceCharged: Boolean,
    val salePriceComment: String = "",
    val capturedAt: Long = System.currentTimeMillis()
)

// Used for 2.2 (our secondary displays) and 3.3 (competitor secondary displays)
@Entity(tableName = "shelf_secondary_display")
data class SecondaryDisplayEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val businessId: Int = 0,
    val storeName: String = "",
    val isCompetitor: Boolean,
    val competitorName: String = "",
    val displayCount: Int,
    val location: String,
    val capturedAt: Long = System.currentTimeMillis()
)

// Used for 2.3 (our cross merchandising) and 3.4 (competitor cross merchandising)
@Entity(tableName = "shelf_cross_merch")
data class CrossMerchEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val businessId: Int = 0,
    val storeName: String = "",
    val isCompetitor: Boolean,
    val pairedLogically: Boolean,
    val comment: String = "",
    val capturedAt: Long = System.currentTimeMillis()
)

// =============================================================
// 3. COMPETITOR INTELLIGENCE & MARKET MOVEMENTS
// category = "NEW_PRODUCTS" (3.1) or "PRICING_DISCOUNTS" (3.2)
// =============================================================

@Entity(tableName = "shelf_competitor_intel")
data class CompetitorIntelEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val businessId: Int = 0,
    val storeName: String = "",
    val category: String,
    val observed: Boolean,
    val comment: String = "",
    val capturedAt: Long = System.currentTimeMillis()
)

// =============================================================
// 4. RETAILER RELATIONSHIP
// category = "REP" (4.1) or "MERCHANDISE" (4.2)
// rating = "Good", "Fair" or "Improvement"
// =============================================================

@Entity(tableName = "shelf_relationship")
data class RelationshipEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val businessId: Int = 0,
    val storeName: String = "",
    val category: String,
    val rating: String,
    val capturedAt: Long = System.currentTimeMillis()
)

// =============================================================
// 5. OTHER
// =============================================================

@Entity(tableName = "shelf_other_notes")
data class OtherNoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val businessId: Int = 0,
    val storeName: String = "",
    val comment: String,
    val capturedAt: Long = System.currentTimeMillis()
)
