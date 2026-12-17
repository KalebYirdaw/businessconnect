package com.example.businessconnect

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ShelfDao {

    @Insert
    suspend fun insertOutOfStock(entry: OutOfStockEntity): Long

    @Insert
    suspend fun insertPlanogram(entry: PlanogramEntity): Long

    @Insert
    suspend fun insertShareOfShelf(entry: ShareOfShelfEntity): Long

    @Insert
    suspend fun insertShelfHealth(entry: ShelfHealthEntity): Long

    @Query("SELECT COUNT(*) FROM shelf_out_of_stock WHERE userId = :userId")
    fun countOutOfStock(userId: Int): Flow<Int>

    @Query("SELECT COUNT(*) FROM shelf_planogram WHERE userId = :userId")
    fun countPlanogram(userId: Int): Flow<Int>

    @Query("SELECT COUNT(*) FROM shelf_share_of_shelf WHERE userId = :userId")
    fun countShareOfShelf(userId: Int): Flow<Int>

    @Query("SELECT COUNT(*) FROM shelf_health WHERE userId = :userId")
    fun countShelfHealth(userId: Int): Flow<Int>

    // ---------------- 2. Pricing, POS & Trade Promotions ----------------

    @Insert
    suspend fun insertPriceLabel(entry: PriceLabelEntity): Long

    @Insert
    suspend fun insertSecondaryDisplay(entry: SecondaryDisplayEntity): Long

    @Insert
    suspend fun insertCrossMerch(entry: CrossMerchEntity): Long

    @Query("SELECT COUNT(*) FROM shelf_price_labels WHERE userId = :userId")
    fun countPriceLabels(userId: Int): Flow<Int>

    @Query("SELECT COUNT(*) FROM shelf_secondary_display WHERE userId = :userId AND isCompetitor = :isCompetitor")
    fun countSecondaryDisplays(userId: Int, isCompetitor: Boolean): Flow<Int>

    @Query("SELECT COUNT(*) FROM shelf_cross_merch WHERE userId = :userId AND isCompetitor = :isCompetitor")
    fun countCrossMerch(userId: Int, isCompetitor: Boolean): Flow<Int>

    // ---------------- 3. Competitor intelligence ----------------

    @Insert
    suspend fun insertCompetitorIntel(entry: CompetitorIntelEntity): Long

    @Query("SELECT COUNT(*) FROM shelf_competitor_intel WHERE userId = :userId AND category = :category")
    fun countCompetitorIntel(userId: Int, category: String): Flow<Int>

    // ---------------- 4. Retailer relationship ----------------

    @Insert
    suspend fun insertRelationship(entry: RelationshipEntity): Long

    @Query("SELECT COUNT(*) FROM shelf_relationship WHERE userId = :userId AND category = :category")
    fun countRelationship(userId: Int, category: String): Flow<Int>

    // ---------------- 5. Other ----------------

    @Insert
    suspend fun insertOtherNote(entry: OtherNoteEntity): Long

    @Query("SELECT COUNT(*) FROM shelf_other_notes WHERE userId = :userId")
    fun countOtherNotes(userId: Int): Flow<Int>

    // ---------------- Saved audits (list + delete) ----------------

    @Query("SELECT * FROM shelf_out_of_stock WHERE userId = :userId ORDER BY capturedAt DESC")
    fun allOutOfStock(userId: Int): Flow<List<OutOfStockEntity>>

    @Query("DELETE FROM shelf_out_of_stock WHERE id = :id AND userId = :userId")
    suspend fun deleteOutOfStock(id: Int, userId: Int)

    @Query("SELECT * FROM shelf_planogram WHERE userId = :userId ORDER BY capturedAt DESC")
    fun allPlanogram(userId: Int): Flow<List<PlanogramEntity>>

    @Query("DELETE FROM shelf_planogram WHERE id = :id AND userId = :userId")
    suspend fun deletePlanogram(id: Int, userId: Int)

    @Query("SELECT * FROM shelf_share_of_shelf WHERE userId = :userId ORDER BY capturedAt DESC")
    fun allShareOfShelf(userId: Int): Flow<List<ShareOfShelfEntity>>

    @Query("DELETE FROM shelf_share_of_shelf WHERE id = :id AND userId = :userId")
    suspend fun deleteShareOfShelf(id: Int, userId: Int)

    @Query("SELECT * FROM shelf_health WHERE userId = :userId ORDER BY capturedAt DESC")
    fun allShelfHealth(userId: Int): Flow<List<ShelfHealthEntity>>

    @Query("DELETE FROM shelf_health WHERE id = :id AND userId = :userId")
    suspend fun deleteShelfHealth(id: Int, userId: Int)

    @Query("SELECT * FROM shelf_price_labels WHERE userId = :userId ORDER BY capturedAt DESC")
    fun allPriceLabels(userId: Int): Flow<List<PriceLabelEntity>>

    @Query("DELETE FROM shelf_price_labels WHERE id = :id AND userId = :userId")
    suspend fun deletePriceLabels(id: Int, userId: Int)

    @Query("SELECT * FROM shelf_secondary_display WHERE userId = :userId ORDER BY capturedAt DESC")
    fun allSecondaryDisplay(userId: Int): Flow<List<SecondaryDisplayEntity>>

    @Query("DELETE FROM shelf_secondary_display WHERE id = :id AND userId = :userId")
    suspend fun deleteSecondaryDisplay(id: Int, userId: Int)

    @Query("SELECT * FROM shelf_cross_merch WHERE userId = :userId ORDER BY capturedAt DESC")
    fun allCrossMerch(userId: Int): Flow<List<CrossMerchEntity>>

    @Query("DELETE FROM shelf_cross_merch WHERE id = :id AND userId = :userId")
    suspend fun deleteCrossMerch(id: Int, userId: Int)

    @Query("SELECT * FROM shelf_competitor_intel WHERE userId = :userId ORDER BY capturedAt DESC")
    fun allCompetitorIntel(userId: Int): Flow<List<CompetitorIntelEntity>>

    @Query("DELETE FROM shelf_competitor_intel WHERE id = :id AND userId = :userId")
    suspend fun deleteCompetitorIntel(id: Int, userId: Int)

    @Query("SELECT * FROM shelf_relationship WHERE userId = :userId ORDER BY capturedAt DESC")
    fun allRelationship(userId: Int): Flow<List<RelationshipEntity>>

    @Query("DELETE FROM shelf_relationship WHERE id = :id AND userId = :userId")
    suspend fun deleteRelationship(id: Int, userId: Int)

    @Query("SELECT * FROM shelf_other_notes WHERE userId = :userId ORDER BY capturedAt DESC")
    fun allOtherNotes(userId: Int): Flow<List<OtherNoteEntity>>

    @Query("DELETE FROM shelf_other_notes WHERE id = :id AND userId = :userId")
    suspend fun deleteOtherNotes(id: Int, userId: Int)
}
