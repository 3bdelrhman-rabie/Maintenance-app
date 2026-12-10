package com.repairshop.core.data.di

import android.content.Context
import androidx.room.Room
import com.repairshop.core.data.local.AppDatabase
import com.repairshop.core.data.local.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "repair_shop_database"
        )
            .addMigrations(
                AppDatabase.MIGRATION_1_2,
                AppDatabase.MIGRATION_2_3,
                AppDatabase.MIGRATION_3_4
            )
            .build()
    }

    @Provides
    @Singleton
    fun provideServiceRecordDao(database: AppDatabase): ServiceRecordDao {
        return database.serviceRecordDao()
    }

    @Provides
    @Singleton
    fun providePaymentDao(database: AppDatabase): PaymentDao {
        return database.paymentDao()
    }

    @Provides
    @Singleton
    fun provideLineItemDao(database: AppDatabase): LineItemDao {
        return database.lineItemDao()
    }

    @Provides
    @Singleton
    fun provideMediaAttachmentDao(database: AppDatabase): MediaAttachmentDao {
        return database.mediaAttachmentDao()
    }

    @Provides
    @Singleton
    fun provideCommunicationNoteDao(database: AppDatabase): CommunicationNoteDao {
        return database.communicationNoteDao()
    }

    @Provides
    @Singleton
    fun provideAuditEventDao(database: AppDatabase): AuditEventDao {
        return database.auditEventDao()
    }

    @Provides
    @Singleton
    fun provideCounterDao(database: AppDatabase): CounterDao {
        return database.counterDao()
    }

    @Provides
    @Singleton
    fun provideExpenseDao(database: AppDatabase): ExpenseDao {
        return database.expenseDao()
    }
}