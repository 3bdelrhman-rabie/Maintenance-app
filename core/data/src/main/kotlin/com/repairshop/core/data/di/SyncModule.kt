package com.repairshop.core.data.di

import android.content.Context
import com.repairshop.core.data.sync.GoogleDriveClient
import com.repairshop.core.data.sync.DriveSync
import com.repairshop.core.data.sync.DriveSyncImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SyncModule {

    @Binds
    @Singleton
    abstract fun bindDriveSync(
        impl: DriveSyncImpl
    ): DriveSync

    companion object {
        @Provides
        @Singleton
        fun provideGoogleDriveClient(
            @ApplicationContext context: Context,
            okHttpClient: OkHttpClient,
            json: Json
        ): GoogleDriveClient {
            return GoogleDriveClient(context, okHttpClient, json)
        }
    }
}
