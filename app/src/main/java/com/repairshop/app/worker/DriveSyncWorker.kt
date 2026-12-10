package com.repairshop.app.worker

import android.content.Context
import android.content.SharedPreferences
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.repairshop.app.data.sync.GoogleDriveClient
import com.repairshop.core.domain.repository.ServiceRecordRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.Instant

/**
 * WorkManager worker that syncs local Room data to Google Drive every 15 minutes.
 * Uploads service records modified since last sync as JSON files.
 */
@HiltWorker
class DriveSyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val serviceRecordRepository: ServiceRecordRepository,
    private val googleDriveClient: GoogleDriveClient,
    private val json: Json
) : CoroutineWorker(appContext, workerParams) {

    companion object {
        private const val PREFS_NAME = "drive_sync_prefs"
        private const val KEY_LAST_SYNC_TIMESTAMP = "last_sync_timestamp"
        const val WORK_NAME = "drive_sync_periodic"
    }

    @Serializable
    private data class ServiceRecordJson(
        val id: Long,
        val deviceType: String,
        val deviceBrand: String,
        val model: String,
        val issueDescription: String,
        val serviceType: String,
        val status: String,
        val customerName: String,
        val customerPhone: String,
        val receivedDate: Long,
        val deliveryDate: Long?,
        val serviceFeeMinorUnits: Long,
        val sparesUsedCostMinorUnits: Long,
        val totalChargeMinorUnits: Long,
        val profitShareMinorUnits: Long?,
        val notes: String?,
        val createdAt: Long,
        val updatedAt: Long
    )

    private val sharedPrefs: SharedPreferences
        get() = applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override suspend fun doWork(): Result {
        return try {
            // Check if signed in
            if (!googleDriveClient.isSignedIn()) {
                // User not signed in, skip this run
                return Result.success()
            }

            val lastSyncTimestamp = sharedPrefs.getLong(KEY_LAST_SYNC_TIMESTAMP, 0L)
            val currentTimestamp = Instant.now().toEpochMilli()

            // Ensure folder hierarchy: RepairShopBackup/ > ServiceRecords/
            val rootFolderId = googleDriveClient.findOrCreateFolder("RepairShopBackup")
            val recordsFolderId = if (rootFolderId != null) {
                googleDriveClient.findOrCreateFolder("ServiceRecords", rootFolderId)
            } else {
                null
            }

            // Use observeModifiedSince — avoids loading all records into memory
            val modifiedRecords = serviceRecordRepository
                .observeModifiedSince(lastSyncTimestamp)
                .first()

            // Upload each modified record
            var uploadedCount = 0
            for (record in modifiedRecords) {
                val recordJson = ServiceRecordJson(
                    id = record.id,
                    deviceType = record.deviceType,
                    deviceBrand = record.deviceBrand,
                    model = record.model,
                    issueDescription = record.issueDescription,
                    serviceType = record.serviceType,
                    status = record.status.name,
                    customerName = record.customerName,
                    customerPhone = record.customerPhone,
                    receivedDate = record.receivedDate.toEpochDay(),
                    deliveryDate = record.deliveryDate?.toEpochDay(),
                    serviceFeeMinorUnits = record.serviceFeeMinorUnits,
                    sparesUsedCostMinorUnits = record.sparesUsedCostMinorUnits,
                    totalChargeMinorUnits = record.totalChargeMinorUnits,
                    profitShareMinorUnits = record.profitShareMinorUnits,
                    notes = record.notes,
                    createdAt = record.createdAt,
                    updatedAt = record.updatedAt
                )

                val jsonString = json.encodeToString(ServiceRecordJson.serializer(), recordJson)
                val jsonBytes = jsonString.toByteArray(Charsets.UTF_8)

                val fileName = "service-record-${record.id}-${record.updatedAt}.json"
                val fileId = googleDriveClient.uploadFile(
                    fileName = fileName,
                    mimeType = "application/json",
                    content = jsonBytes,
                    parentFolderId = recordsFolderId
                )

                if (fileId != null) {
                    uploadedCount++
                }
            }

            // Update last sync timestamp on success
            if (modifiedRecords.isEmpty() || uploadedCount > 0) {
                sharedPrefs.edit()
                    .putLong(KEY_LAST_SYNC_TIMESTAMP, currentTimestamp)
                    .apply()
            }

            Result.success()
        } catch (e: Exception) {
            // Network or other errors - retry
            Result.retry()
        }
    }
}
