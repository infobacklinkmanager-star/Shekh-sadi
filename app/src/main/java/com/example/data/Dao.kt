package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getUserById(id: Long): User?

    @Query("SELECT * FROM users")
    fun getAllUsersFlow(): Flow<List<User>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun registerUser(user: User): Long

    @Update
    suspend fun updateUser(user: User)
}

@Dao
interface VisaApplicationDao {
    @Query("SELECT * FROM visa_applications WHERE userId = :userId ORDER BY lastUpdated DESC")
    fun getApplicationsForUser(userId: Long): Flow<List<VisaApplication>>

    @Query("SELECT * FROM visa_applications ORDER BY lastUpdated DESC")
    fun getAllApplicationsAdmin(): Flow<List<VisaApplication>>

    @Query("SELECT * FROM visa_applications WHERE id = :id")
    suspend fun getApplicationById(id: Long): VisaApplication?

    @Query("SELECT * FROM visa_applications WHERE id = :id")
    fun getApplicationByIdFlow(id: Long): Flow<VisaApplication?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApplication(application: VisaApplication): Long

    @Update
    suspend fun updateApplication(application: VisaApplication)

    @Delete
    suspend fun deleteApplication(application: VisaApplication)

    // Analytics queries
    @Query("SELECT COUNT(*) FROM visa_applications")
    fun getTotalCountFlow(): Flow<Int>

    @Query("SELECT COUNT(*) FROM visa_applications WHERE currentStatus = 'Approved' OR currentStatus = 'Visa Issued'")
    fun getApprovedCountFlow(): Flow<Int>

    @Query("SELECT COUNT(*) FROM visa_applications WHERE currentStatus = 'Rejected'")
    fun getRejectedCountFlow(): Flow<Int>
}

@Dao
interface StatusHistoryDao {
    @Query("SELECT * FROM status_histories WHERE applicationId = :applicationId ORDER BY timestamp DESC")
    fun getHistoryForApplication(applicationId: Long): Flow<List<StatusHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: StatusHistory): Long

    @Query("DELETE FROM status_histories WHERE applicationId = :applicationId")
    suspend fun deleteHistoryForApplication(applicationId: Long)
}

@Dao
interface DocumentMetadataDao {
    @Query("SELECT * FROM document_metadata WHERE applicationId = :applicationId ORDER BY uploadDate DESC")
    fun getDocumentsForApplication(applicationId: Long): Flow<List<DocumentMetadata>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(document: DocumentMetadata): Long

    @Delete
    suspend fun deleteDocument(document: DocumentMetadata)
}

@Dao
interface AgencyDao {
    @Query("SELECT * FROM agencies ORDER BY rating DESC")
    fun getAllAgencies(): Flow<List<Agency>>

    @Query("SELECT * FROM agencies WHERE name LIKE '%' || :query || '%' OR address LIKE '%' || :query || '%' ORDER BY rating DESC")
    fun searchAgencies(query: String): Flow<List<Agency>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAgency(agency: Agency)

    @Query("SELECT COUNT(*) FROM agencies")
    suspend fun getAgenciesCount(): Int
}

@Dao
interface EmbassyGuideDao {
    @Query("SELECT * FROM embassy_guides ORDER BY country ASC")
    fun getAllGuides(): Flow<List<EmbassyGuide>>

    @Query("SELECT * FROM embassy_guides WHERE country = :country LIMIT 1")
    suspend fun getGuideByCountry(country: String): EmbassyGuide?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGuide(guide: EmbassyGuide)

    @Query("SELECT COUNT(*) FROM embassy_guides")
    suspend fun getGuidesCount(): Int
}
