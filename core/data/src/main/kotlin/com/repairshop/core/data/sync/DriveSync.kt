package com.repairshop.core.data.sync

/**
 * Interface for Google Drive synchronization operations.
 * Implementations will handle OAuth, file upload/download, and conflict resolution.
 */
interface DriveSync {
    /**
     * Upload a service record and its related data to Google Drive.
     * @param recordId The local service record ID to upload
     */
    suspend fun uploadRecord(recordId: Long)

    /**
     * Download a service record from Google Drive.
     * @param driveFileId The Google Drive file ID
     */
    suspend fun downloadRecord(driveFileId: String)

    /**
     * Synchronize all local records with Google Drive.
     * @return List of record IDs that were synced
     */
    suspend fun syncAll(): List<Long>

    /**
     * Check if Drive sync is currently authenticated and enabled.
     */
    suspend fun isAuthenticated(): Boolean
}
