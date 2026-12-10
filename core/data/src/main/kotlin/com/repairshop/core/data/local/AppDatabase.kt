package com.repairshop.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.repairshop.core.data.local.dao.*
import com.repairshop.core.data.local.entity.*

@Database(
    entities = [
        ServiceRecordEntity::class,
        PaymentEntity::class,
        LineItemEntity::class,
        MediaAttachmentEntity::class,
        CommunicationNoteEntity::class,
        AuditEventEntity::class,
        CounterEntity::class,
        ExpenseEntity::class
    ],
    version = 4,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun serviceRecordDao(): ServiceRecordDao
    abstract fun paymentDao(): PaymentDao
    abstract fun lineItemDao(): LineItemDao
    abstract fun mediaAttachmentDao(): MediaAttachmentDao
    abstract fun communicationNoteDao(): CommunicationNoteDao
    abstract fun auditEventDao(): AuditEventDao
    abstract fun counterDao(): CounterDao
    abstract fun expenseDao(): ExpenseDao

    companion object {
        /**
         * Migration 1->2: Convert money fields from Double to Long minor units.
         * 
         * Changes:
         * - service_records: serviceFee -> serviceFeeMinorUnits (multiply by 100)
         * - service_records: sparesUsedCost -> sparesUsedCostMinorUnits (multiply by 100)
         * - service_records: totalCharge -> totalChargeMinorUnits (multiply by 100)
         * - service_records: profitShare -> profitShareMinorUnits (multiply by 100)
         * - payments: amount -> amountMinorUnits (multiply by 100)
         * - line_items: unitPrice -> unitPriceMinorUnits (multiply by 100)
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // ServiceRecord money fields
                db.execSQL("""
                    ALTER TABLE service_records 
                    ADD COLUMN serviceFeeMinorUnits INTEGER NOT NULL DEFAULT 0
                """)
                db.execSQL("""
                    ALTER TABLE service_records 
                    ADD COLUMN sparesUsedCostMinorUnits INTEGER NOT NULL DEFAULT 0
                """)
                db.execSQL("""
                    ALTER TABLE service_records 
                    ADD COLUMN totalChargeMinorUnits INTEGER NOT NULL DEFAULT 0
                """)
                db.execSQL("""
                    ALTER TABLE service_records 
                    ADD COLUMN profitShareMinorUnits INTEGER
                """)

                // Convert existing Double values to Long cents
                db.execSQL("""
                    UPDATE service_records 
                    SET serviceFeeMinorUnits = CAST(serviceFee * 100 AS INTEGER),
                        sparesUsedCostMinorUnits = CAST(sparesUsedCost * 100 AS INTEGER),
                        totalChargeMinorUnits = CAST(totalCharge * 100 AS INTEGER),
                        profitShareMinorUnits = CASE 
                            WHEN profitShare IS NULL THEN NULL 
                            ELSE CAST(profitShare * 100 AS INTEGER) 
                        END
                """)

                // Drop old Double columns (requires table recreation in SQLite)
                db.execSQL("""
                    CREATE TABLE service_records_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        deviceType TEXT NOT NULL,
                        deviceBrand TEXT NOT NULL,
                        model TEXT NOT NULL,
                        issueDescription TEXT NOT NULL,
                        serviceType TEXT NOT NULL,
                        status TEXT NOT NULL,
                        customerName TEXT NOT NULL,
                        customerPhone TEXT NOT NULL,
                        receivedDate INTEGER NOT NULL,
                        deliveryDate INTEGER,
                        serviceFeeMinorUnits INTEGER NOT NULL,
                        sparesUsedCostMinorUnits INTEGER NOT NULL,
                        totalChargeMinorUnits INTEGER NOT NULL,
                        profitShareMinorUnits INTEGER,
                        notes TEXT,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                """)

                db.execSQL("""
                    INSERT INTO service_records_new 
                    SELECT id, deviceType, deviceBrand, model, issueDescription, 
                           serviceType, status, customerName, customerPhone, 
                           receivedDate, deliveryDate, serviceFeeMinorUnits, 
                           sparesUsedCostMinorUnits, totalChargeMinorUnits, 
                           profitShareMinorUnits, notes, createdAt, updatedAt
                    FROM service_records
                """)

                db.execSQL("DROP TABLE service_records")
                db.execSQL("ALTER TABLE service_records_new RENAME TO service_records")

                // Payment amount field
                db.execSQL("""
                    CREATE TABLE payments_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        recordId INTEGER NOT NULL,
                        amountMinorUnits INTEGER NOT NULL,
                        method TEXT NOT NULL,
                        paidAt INTEGER NOT NULL,
                        receiverId TEXT,
                        notes TEXT,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        FOREIGN KEY(recordId) REFERENCES service_records(id) ON DELETE CASCADE
                    )
                """)

                db.execSQL("""
                    INSERT INTO payments_new 
                    SELECT id, recordId, CAST(amount * 100 AS INTEGER), 
                           method, paidAt, receiverId, notes, createdAt, updatedAt
                    FROM payments
                """)

                db.execSQL("DROP TABLE payments")
                db.execSQL("ALTER TABLE payments_new RENAME TO payments")
                db.execSQL("CREATE INDEX index_payments_recordId ON payments(recordId)")

                // LineItem unitPrice field
                db.execSQL("""
                    CREATE TABLE line_items_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        recordId INTEGER NOT NULL,
                        description TEXT NOT NULL,
                        unitPriceMinorUnits INTEGER NOT NULL,
                        quantity INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        FOREIGN KEY(recordId) REFERENCES service_records(id) ON DELETE CASCADE
                    )
                """)

                db.execSQL("""
                    INSERT INTO line_items_new 
                    SELECT id, recordId, description, CAST(unitPrice * 100 AS INTEGER), 
                           quantity, createdAt, updatedAt
                    FROM line_items
                """)

                db.execSQL("DROP TABLE line_items")
                db.execSQL("ALTER TABLE line_items_new RENAME TO line_items")
                db.execSQL("CREATE INDEX index_line_items_recordId ON line_items(recordId)")
            }
        }
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Add soft-delete support: null = active record, non-null = deleted epoch ms
                db.execSQL("""
                    ALTER TABLE service_records 
                    ADD COLUMN deletedAt INTEGER
                """)
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Add expenses table for shop cost tracking
                db.execSQL("""
                    CREATE TABLE expenses (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        date INTEGER NOT NULL,
                        category TEXT NOT NULL,
                        amountMinorUnits INTEGER NOT NULL,
                        description TEXT NOT NULL,
                        notes TEXT,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                """)
                db.execSQL("CREATE INDEX index_expenses_date ON expenses(date)")
                db.execSQL("CREATE INDEX index_expenses_category ON expenses(category)")
            }
        }
    }
}
