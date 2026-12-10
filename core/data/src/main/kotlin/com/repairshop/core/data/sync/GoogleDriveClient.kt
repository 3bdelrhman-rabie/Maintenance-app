package com.repairshop.core.data.sync

import android.content.Context
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Google Drive client for OAuth authentication and file operations.
 * Uses Google Sign-In for Android with drive.file scope (app-created files only).
 * Implements Drive REST API v3 for file upload/download/listing.
 */
@Singleton
class GoogleDriveClient @Inject constructor(
    @ApplicationContext private val context: Context,
    private val okHttpClient: OkHttpClient,
    private val json: Json
) {

    companion object {
        private const val DRIVE_API_BASE = "https://www.googleapis.com/drive/v3"
        private const val DRIVE_UPLOAD_BASE = "https://www.googleapis.com/upload/drive/v3"
        private val DRIVE_FILE_SCOPE = Scope("https://www.googleapis.com/auth/drive.file")
    }

    @Serializable
    private data class DriveFileMetadata(
        val id: String? = null,
        val name: String,
        val mimeType: String,
        val parents: List<String>? = null
    )

    @Serializable
    private data class DriveFileListResponse(
        val files: List<DriveFileInfo>
    )

    @Serializable
    data class DriveFileInfo(
        val id: String,
        val name: String,
        val mimeType: String,
        val createdTime: String? = null,
        val modifiedTime: String? = null
    )

    /**
     * Result of sign-in operation.
     */
    sealed class SignInResult {
        data class Success(val account: GoogleSignInAccount) : SignInResult()
        data class Error(val message: String) : SignInResult()
    }

    /**
     * Get the Google Sign-In options configured for Drive File scope.
     */
    private fun getSignInOptions(): GoogleSignInOptions {
        return GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestIdToken(context.packageName) // Will use OAuth client ID from google-services.json
            .requestScopes(DRIVE_FILE_SCOPE)
            .build()
    }

    /**
     * Check if user is currently signed in with Drive scope.
     */
    suspend fun isSignedIn(): Boolean = withContext(Dispatchers.IO) {
        val account = GoogleSignIn.getLastSignedInAccount(context)
        account != null && GoogleSignIn.hasPermissions(account, DRIVE_FILE_SCOPE)
    }

    /**
     * Get the current signed-in account, or null if not signed in.
     */
    suspend fun getCurrentAccount(): GoogleSignInAccount? = withContext(Dispatchers.IO) {
        val account = GoogleSignIn.getLastSignedInAccount(context)
        if (account != null && GoogleSignIn.hasPermissions(account, DRIVE_FILE_SCOPE)) {
            account
        } else {
            null
        }
    }

    /**
     * Sign in to Google Drive. Returns the signed-in account or error.
     * Note: This requires Activity context to show sign-in UI.
     * Call this from a ViewModel/Activity and pass the Activity context.
     */
    suspend fun signIn(): SignInResult = withContext(Dispatchers.IO) {
        try {
            val account = GoogleSignIn.getLastSignedInAccount(context)
            if (account != null && GoogleSignIn.hasPermissions(account, DRIVE_FILE_SCOPE)) {
                SignInResult.Success(account)
            } else {
                SignInResult.Error("Sign-in requires Activity context. Use GoogleSignInClient in Activity.")
            }
        } catch (e: Exception) {
            SignInResult.Error("Sign-in failed: ${e.message}")
        }
    }

    /**
     * Get access token from account with refresh if needed.
     */
    private suspend fun getAccessToken(): String? = withContext(Dispatchers.IO) {
        try {
            val account = getCurrentAccount() ?: return@withContext null
            // Request fresh token (automatically refreshes if expired)
            val token = GoogleSignIn
                .getClient(context, getSignInOptions())
                .silentSignIn()
                .await()
                .idToken
            token
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Upload a file to Google Drive.
     * @param fileName Name for the file in Drive
     * @param mimeType MIME type of the content
     * @param content File content as byte array
     * @param parentFolderId Drive folder ID to place the file in, or null for root
     * @return Drive file ID on success, null on failure
     */
    suspend fun uploadFile(
        fileName: String,
        mimeType: String,
        content: ByteArray,
        parentFolderId: String? = null
    ): String? = withContext(Dispatchers.IO) {
        try {
            val token = getAccessToken() ?: return@withContext null

            // Metadata
            val metadata = DriveFileMetadata(
                name = fileName,
                mimeType = mimeType,
                parents = if (parentFolderId != null) listOf(parentFolderId) else null
            )
            val metadataJson = json.encodeToString(DriveFileMetadata.serializer(), metadata)

            // Multipart upload
            val boundary = "----KiroCrew${System.currentTimeMillis()}"
            val multipartBody = buildString {
                append("--$boundary\r\n")
                append("Content-Type: application/json; charset=UTF-8\r\n\r\n")
                append(metadataJson)
                append("\r\n--$boundary\r\n")
                append("Content-Type: $mimeType\r\n\r\n")
            }.toByteArray() + content + "\r\n--$boundary--\r\n".toByteArray()

            val request = Request.Builder()
                .url("$DRIVE_UPLOAD_BASE/files?uploadType=multipart")
                .addHeader("Authorization", "Bearer $token")
                .post(
                    multipartBody.toRequestBody(
                        "multipart/related; boundary=$boundary".toMediaType()
                    )
                )
                .build()

            val response = okHttpClient.newCall(request).execute()
            if (response.isSuccessful) {
                val responseBody = response.body?.string() ?: return@withContext null
                val file = json.decodeFromString(DriveFileMetadata.serializer(), responseBody)
                file.id
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Download a file from Google Drive.
     * @param fileId Drive file ID
     * @return File content as byte array, null on failure
     */
    suspend fun downloadFile(fileId: String): ByteArray? = withContext(Dispatchers.IO) {
        try {
            val token = getAccessToken() ?: return@withContext null

            val request = Request.Builder()
                .url("$DRIVE_API_BASE/files/$fileId?alt=media")
                .addHeader("Authorization", "Bearer $token")
                .get()
                .build()

            val response = okHttpClient.newCall(request).execute()
            if (response.isSuccessful) {
                response.body?.bytes()
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Create a folder in Google Drive.
     * @param name Folder name
     * @param parentId Parent folder Drive ID, or null for root
     * @return Drive folder ID on success, null on failure
     */
    suspend fun createFolder(
        name: String,
        parentId: String? = null
    ): String? = withContext(Dispatchers.IO) {
        try {
            val token = getAccessToken() ?: return@withContext null

            val metadata = DriveFileMetadata(
                name = name,
                mimeType = "application/vnd.google-apps.folder",
                parents = if (parentId != null) listOf(parentId) else null
            )
            val metadataJson = json.encodeToString(DriveFileMetadata.serializer(), metadata)

            val request = Request.Builder()
                .url("$DRIVE_API_BASE/files")
                .addHeader("Authorization", "Bearer $token")
                .post(
                    metadataJson.toByteArray(Charsets.UTF_8)
                        .toRequestBody("application/json; charset=UTF-8".toMediaType())
                )
                .build()

            val response = okHttpClient.newCall(request).execute()
            if (response.isSuccessful) {
                val responseBody = response.body?.string() ?: return@withContext null
                val file = json.decodeFromString(DriveFileMetadata.serializer(), responseBody)
                file.id
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Find an existing folder by name under a parent, or create it if absent.
     * @param name Folder name
     * @param parentId Parent folder Drive ID, or null for root
     * @return Drive folder ID on success, null on failure
     */
    suspend fun findOrCreateFolder(
        name: String,
        parentId: String? = null
    ): String? = withContext(Dispatchers.IO) {
        try {
            val token = getAccessToken() ?: return@withContext null

            // Build query: name match + folder mime type + not trashed
            val parentClause = if (parentId != null) " and '$parentId' in parents" else ""
            val query = "name = '${name.replace("'", "\\'")}'" +
                " and mimeType = 'application/vnd.google-apps.folder'" +
                " and trashed = false" +
                parentClause
            val encodedQuery = java.net.URLEncoder.encode(query, "UTF-8")

            val request = Request.Builder()
                .url("$DRIVE_API_BASE/files?q=$encodedQuery&fields=files(id,name)")
                .addHeader("Authorization", "Bearer $token")
                .get()
                .build()

            val response = okHttpClient.newCall(request).execute()
            if (response.isSuccessful) {
                val responseBody = response.body?.string() ?: return@withContext null
                val listResponse = json.decodeFromString(DriveFileListResponse.serializer(), responseBody)
                if (listResponse.files.isNotEmpty()) {
                    // Folder already exists — return its ID
                    listResponse.files.first().id
                } else {
                    // Create it
                    createFolder(name, parentId)
                }
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    /**
     * List files in Google Drive matching a query.
     * @param query Drive API query string (e.g., "name contains 'service-record'")
     *              Empty string returns all files
     * @return List of file metadata, empty list on failure
     */
    suspend fun listFiles(query: String = ""): List<DriveFileInfo> = withContext(Dispatchers.IO) {
        try {
            val token = getAccessToken() ?: return@withContext emptyList()

            val urlBuilder = StringBuilder("$DRIVE_API_BASE/files?fields=files(id,name,mimeType,createdTime,modifiedTime)")
            if (query.isNotEmpty()) {
                urlBuilder.append("&q=${java.net.URLEncoder.encode(query, "UTF-8")}")
            }

            val request = Request.Builder()
                .url(urlBuilder.toString())
                .addHeader("Authorization", "Bearer $token")
                .get()
                .build()

            val response = okHttpClient.newCall(request).execute()
            if (response.isSuccessful) {
                val responseBody = response.body?.string() ?: return@withContext emptyList()
                val listResponse = json.decodeFromString(DriveFileListResponse.serializer(), responseBody)
                listResponse.files
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
