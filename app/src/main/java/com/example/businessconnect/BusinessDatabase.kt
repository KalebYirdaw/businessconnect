package com.example.businessconnect

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase


@Database(
    entities = [
        UserEntity::class,
        BusinessEntity::class,
        ProductEntity::class,
        ProductCatalogueEntity::class,
        OutOfStockEntity::class,
        PlanogramEntity::class,
        ShareOfShelfEntity::class,
        ShelfHealthEntity::class,
        PriceLabelEntity::class,
        SecondaryDisplayEntity::class,
        CrossMerchEntity::class,
        CompetitorIntelEntity::class,
        RelationshipEntity::class,
        OtherNoteEntity::class
    ],
    version = 10,
    exportSchema = false
)
abstract class BusinessDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao

    abstract fun businessDao(): BusinessDao

    abstract fun productDao(): ProductDao

    abstract fun productCatalogueDao():
            ProductCatalogueDao

    abstract fun shelfDao(): ShelfDao


    companion object {

        // -----------------------------------------------------
        // VERSION 1 -> 2
        // -----------------------------------------------------

        private val MIGRATION_1_2 =
            object : Migration(1, 2) {

                override fun migrate(
                    database: SupportSQLiteDatabase
                ) {

                    database.execSQL(
                        """
                        ALTER TABLE businesses
                        ADD COLUMN storeStatus TEXT NOT NULL DEFAULT 'New Prospect'
                        """.trimIndent()
                    )
                }
            }


        // -----------------------------------------------------
        // VERSION 2 -> 3
        // -----------------------------------------------------

        private val MIGRATION_2_3 =
            object : Migration(2, 3) {

                override fun migrate(
                    database: SupportSQLiteDatabase
                ) {

                    database.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS products (
                            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            businessId INTEGER NOT NULL,
                            productName TEXT NOT NULL,
                            productCategory TEXT NOT NULL,
                            availability TEXT NOT NULL,
                            quantity TEXT NOT NULL,
                            price TEXT NOT NULL,
                            notes TEXT NOT NULL,
                            FOREIGN KEY(businessId)
                                REFERENCES businesses(id)
                                ON DELETE CASCADE
                        )
                        """.trimIndent()
                    )


                    database.execSQL(
                        """
                        CREATE INDEX IF NOT EXISTS index_products_businessId
                        ON products(businessId)
                        """.trimIndent()
                    )
                }
            }


        // -----------------------------------------------------
        // VERSION 3 -> 4
        // -----------------------------------------------------

        private val MIGRATION_3_4 =
            object : Migration(3, 4) {

                override fun migrate(
                    database: SupportSQLiteDatabase
                ) {

                    database.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS product_catalogue (
                            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            name TEXT NOT NULL,
                            category TEXT NOT NULL
                        )
                        """.trimIndent()
                    )
                }
            }


        // -----------------------------------------------------
        // VERSION 4 -> 5
        // -----------------------------------------------------

        private val MIGRATION_4_5 =
            object : Migration(4, 5) {

                override fun migrate(
                    database: SupportSQLiteDatabase
                ) {

                    database.execSQL(
                        """
                        DELETE FROM product_catalogue
                        WHERE name = 'Other Product'
                        """.trimIndent()
                    )
                }
            }


        // -----------------------------------------------------
        // VERSION 5 -> 6
        // Adds users table and userId column to businesses
        // -----------------------------------------------------

        private val MIGRATION_5_6 =
            object : Migration(5, 6) {

                override fun migrate(
                    database: SupportSQLiteDatabase
                ) {

                    database.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS users (
                            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            username TEXT NOT NULL,
                            passwordHash TEXT NOT NULL
                        )
                        """.trimIndent()
                    )

                    database.execSQL(
                        """
                        CREATE UNIQUE INDEX IF NOT EXISTS index_users_username
                        ON users(username)
                        """.trimIndent()
                    )

                    database.execSQL(
                        """
                        ALTER TABLE businesses
                        ADD COLUMN userId INTEGER NOT NULL DEFAULT 1
                        """.trimIndent()
                    )
                }
            }


        // -----------------------------------------------------
        // VERSION 6 -> 7
        // Adds the on-shelf execution & availability tables
        // -----------------------------------------------------

        private val MIGRATION_6_7 =
            object : Migration(6, 7) {

                override fun migrate(
                    database: SupportSQLiteDatabase
                ) {

                    database.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS shelf_out_of_stock (
                            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            userId INTEGER NOT NULL,
                            businessId INTEGER NOT NULL,
                            storeName TEXT NOT NULL,
                            productName TEXT NOT NULL,
                            notes TEXT NOT NULL,
                            capturedAt INTEGER NOT NULL
                        )
                        """.trimIndent()
                    )

                    database.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS shelf_planogram (
                            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            userId INTEGER NOT NULL,
                            businessId INTEGER NOT NULL,
                            storeName TEXT NOT NULL,
                            eyeLevelPlaced INTEGER NOT NULL,
                            eyeLevelNotes TEXT NOT NULL,
                            topTierMoved INTEGER NOT NULL,
                            topTierNotes TEXT NOT NULL,
                            capturedAt INTEGER NOT NULL
                        )
                        """.trimIndent()
                    )

                    database.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS shelf_share_of_shelf (
                            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            userId INTEGER NOT NULL,
                            businessId INTEGER NOT NULL,
                            storeName TEXT NOT NULL,
                            totalDrops REAL NOT NULL,
                            companyName TEXT NOT NULL,
                            companyAmount REAL NOT NULL,
                            companyContribution REAL NOT NULL,
                            competitor1Name TEXT NOT NULL,
                            competitor1Amount REAL NOT NULL,
                            competitor1Contribution REAL NOT NULL,
                            competitor2Name TEXT NOT NULL,
                            competitor2Amount REAL NOT NULL,
                            competitor2Contribution REAL NOT NULL,
                            capturedAt INTEGER NOT NULL
                        )
                        """.trimIndent()
                    )

                    database.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS shelf_health (
                            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            userId INTEGER NOT NULL,
                            businessId INTEGER NOT NULL,
                            storeName TEXT NOT NULL,
                            damaged INTEGER NOT NULL,
                            dusty INTEGER NOT NULL,
                            expiringSoon INTEGER NOT NULL,
                            capturedAt INTEGER NOT NULL
                        )
                        """.trimIndent()
                    )
                }
            }


        // -----------------------------------------------------
        // VERSION 7 -> 8
        // Pricing/POS, competitor intelligence, relationship, other
        // -----------------------------------------------------

        private val MIGRATION_7_8 =
            object : Migration(7, 8) {

                override fun migrate(
                    database: SupportSQLiteDatabase
                ) {

                    database.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS shelf_price_labels (
                            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            userId INTEGER NOT NULL,
                            businessId INTEGER NOT NULL,
                            storeName TEXT NOT NULL,
                            tagCorrect INTEGER NOT NULL,
                            tagComment TEXT NOT NULL,
                            promoActive INTEGER NOT NULL,
                            promoComment TEXT NOT NULL,
                            salePriceCharged INTEGER NOT NULL,
                            salePriceComment TEXT NOT NULL,
                            capturedAt INTEGER NOT NULL
                        )
                        """.trimIndent()
                    )

                    database.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS shelf_secondary_display (
                            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            userId INTEGER NOT NULL,
                            businessId INTEGER NOT NULL,
                            storeName TEXT NOT NULL,
                            isCompetitor INTEGER NOT NULL,
                            competitorName TEXT NOT NULL,
                            displayCount INTEGER NOT NULL,
                            location TEXT NOT NULL,
                            capturedAt INTEGER NOT NULL
                        )
                        """.trimIndent()
                    )

                    database.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS shelf_cross_merch (
                            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            userId INTEGER NOT NULL,
                            businessId INTEGER NOT NULL,
                            storeName TEXT NOT NULL,
                            isCompetitor INTEGER NOT NULL,
                            pairedLogically INTEGER NOT NULL,
                            comment TEXT NOT NULL,
                            capturedAt INTEGER NOT NULL
                        )
                        """.trimIndent()
                    )

                    database.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS shelf_competitor_intel (
                            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            userId INTEGER NOT NULL,
                            businessId INTEGER NOT NULL,
                            storeName TEXT NOT NULL,
                            category TEXT NOT NULL,
                            observed INTEGER NOT NULL,
                            comment TEXT NOT NULL,
                            capturedAt INTEGER NOT NULL
                        )
                        """.trimIndent()
                    )

                    database.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS shelf_relationship (
                            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            userId INTEGER NOT NULL,
                            businessId INTEGER NOT NULL,
                            storeName TEXT NOT NULL,
                            category TEXT NOT NULL,
                            rating TEXT NOT NULL,
                            capturedAt INTEGER NOT NULL
                        )
                        """.trimIndent()
                    )

                    database.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS shelf_other_notes (
                            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            userId INTEGER NOT NULL,
                            businessId INTEGER NOT NULL,
                            storeName TEXT NOT NULL,
                            comment TEXT NOT NULL,
                            capturedAt INTEGER NOT NULL
                        )
                        """.trimIndent()
                    )
                }
            }


        // -----------------------------------------------------
        // VERSION 8 -> 9
        // Password recovery question on users
        // -----------------------------------------------------

        private val MIGRATION_8_9 =
            object : Migration(8, 9) {

                override fun migrate(
                    database: SupportSQLiteDatabase
                ) {

                    database.execSQL(
                        "ALTER TABLE users ADD COLUMN securityQuestion TEXT NOT NULL DEFAULT ''"
                    )

                    database.execSQL(
                        "ALTER TABLE users ADD COLUMN securityAnswerHash TEXT NOT NULL DEFAULT ''"
                    )
                }
            }


        // -----------------------------------------------------
        // VERSION 9 -> 10
        // capturedAt on businesses
        // -----------------------------------------------------

        private val MIGRATION_9_10 =
            object : Migration(9, 10) {

                override fun migrate(
                    database: SupportSQLiteDatabase
                ) {
                    database.execSQL(
                        "ALTER TABLE businesses ADD COLUMN capturedAt INTEGER NOT NULL DEFAULT 0"
                    )
                }
            }


        // -----------------------------------------------------
        // DATABASE INSTANCE
        // -----------------------------------------------------

        @Volatile
        private var INSTANCE:
                BusinessDatabase? = null


        fun getDatabase(
            context: Context
        ): BusinessDatabase {

            return INSTANCE
                ?: synchronized(this) {

                    val instance =
                        Room.databaseBuilder(
                            context.applicationContext,
                            BusinessDatabase::class.java,
                            "businessconnect_database"
                        )
                            .addMigrations(
                                MIGRATION_1_2,
                                MIGRATION_2_3,
                                MIGRATION_3_4,
                                MIGRATION_4_5,
                                MIGRATION_5_6,
                                MIGRATION_6_7,
                                MIGRATION_7_8,
                                MIGRATION_8_9,
                                MIGRATION_9_10
                            )
                            .build()

                    INSTANCE =
                        instance

                    instance
                }
        }
    }
}
