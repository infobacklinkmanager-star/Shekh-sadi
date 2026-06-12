package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val email: String,
    val passwordHash: String,
    val fullName: String,
    val isAdmin: Boolean = false,
    val isGoogleLogin: Boolean = false
)

@Entity(tableName = "visa_applications")
data class VisaApplication(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val applicantName: String,
    val passportNumber: String,
    val country: String,
    val visaType: String, // Tourist, Student, Work, Business
    val embassyName: String,
    val applicationDate: Long,
    val expectedProcessingDays: Int,
    val visaFee: Double,
    val notes: String,
    val currentStatus: String, // Submitted, Under Review, Documents Requested, Interview Scheduled, Administrative Processing, Approved, Rejected, Visa Issued
    val lastUpdated: Long
)

@Entity(tableName = "status_histories")
data class StatusHistory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val applicationId: Long,
    val status: String,
    val notes: String,
    val timestamp: Long
)

@Entity(tableName = "document_metadata")
data class DocumentMetadata(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val applicationId: Long,
    val fileName: String,
    val fileType: String, // Passport Copy, Visa Document, Embassy Letter
    val fileSize: String,
    val uploadDate: Long,
    val isUploaded: Boolean = true
)

@Entity(tableName = "agencies")
data class Agency(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val contactNumber: String,
    val address: String,
    val email: String,
    val rating: Float,
    val reviewsCount: Int,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val verified: Boolean = false
)

@Entity(tableName = "embassy_guides")
data class EmbassyGuide(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val country: String,
    val embassyName: String,
    val address: String,
    val contact: String,
    val websiteUrl: String,
    val avgProcessingDays: Int,
    val requiredDocs: String, // Comma separated or newlines
    val interviewPreparation: String // Detailed paragraph or bullets
)
