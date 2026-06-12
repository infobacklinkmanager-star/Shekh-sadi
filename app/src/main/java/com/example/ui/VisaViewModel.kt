package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class VisaViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = VisaRepository(db)

    // Current logged-in Session
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // Screen State / Navigation state support
    private val _currentScreen = MutableStateFlow<String>("login") // login, register, dashboard, detail, agency, guides, admin
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    // Application context
    private val _selectedApplicationId = MutableStateFlow<Long?>(null)
    val selectedApplicationId: StateFlow<Long?> = _selectedApplicationId.asStateFlow()

    // Search query for agencies
    private val _agencyQuery = MutableStateFlow("")
    val agencyQuery: StateFlow<String> = _agencyQuery.asStateFlow()

    // Form inputs helper states (To keep Compose clean or transfer)
    val loginError = MutableStateFlow<String?>(null)
    val registerError = MutableStateFlow<String?>(null)

    // Observable flows
    val allAgencies: StateFlow<List<Agency>> = _agencyQuery
        .flatMapLatest { query ->
            if (query.isBlank()) {
                repository.getAllAgencies()
            } else {
                repository.searchAgencies(query)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allGuides: StateFlow<List<EmbassyGuide>> = repository.getAllGuides()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userApplications: StateFlow<List<VisaApplication>> = _currentUser
        .flatMapLatest { user ->
            if (user == null) {
                flowOf(emptyList())
            } else if (user.isAdmin) {
                repository.getAllApplicationsAdmin()
            } else {
                repository.getApplicationsForUser(user.id)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedApplication: StateFlow<VisaApplication?> = _selectedApplicationId
        .flatMapLatest { id ->
            if (id == null) flowOf(null) else repository.getApplicationByIdFlow(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val selectedAppHistory: StateFlow<List<StatusHistory>> = _selectedApplicationId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.getHistoryForApplication(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedAppDocuments: StateFlow<List<DocumentMetadata>> = _selectedApplicationId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.getDocumentsForApplication(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Mock Notification alerts (stored in memory but populated from status changes)
    private val _notifications = MutableStateFlow<List<DashboardNotification>>(emptyList())
    val notifications: StateFlow<List<DashboardNotification>> = _notifications.asStateFlow()

    init {
        viewModelScope.launch {
            // Guarantee database seeding on start
            repository.initializeDefaults()
            // Auto login first user for convenience if desired (or let them input details)
            // We can pre-set the regular user to make review instant, but login gate is requested.
            // Let's seed initial dashboard notifications for general visa updates.
            _notifications.value = listOf(
                DashboardNotification(
                    id = 1,
                    title = "Welcome to BD Visa Tracker!",
                    message = "Register or login to track, manage, and receive instant status alerts for global visas.",
                    timestamp = System.currentTimeMillis() - 3600000,
                    isRead = false
                ),
                DashboardNotification(
                    id = 2,
                    title = "Embassy Alert: Germany",
                    message = "German block-account requirement updated for student intake. Average processing is 50 days.",
                    timestamp = System.currentTimeMillis() - 7200000,
                    isRead = false
                )
            )
        }
    }

    fun navigateTo(screen: String) {
        _currentScreen.value = screen
        if (screen == "dashboard") {
            loginError.value = null
            registerError.value = null
        }
    }

    fun selectApplication(id: Long) {
        _selectedApplicationId.value = id
        navigateTo("detail")
    }

    fun searchAgencies(query: String) {
        _agencyQuery.value = query
    }

    // AUTHENTICATION OPERATIONS
    fun login(email: String, word: String) {
        viewModelScope.launch {
            loginError.value = null
            if (email.isBlank() || word.isBlank()) {
                loginError.value = "Please fill in all credentials."
                return@launch
            }
            val user = repository.getUserByEmail(email)
            if (user != null && user.passwordHash == word) {
                _currentUser.value = user
                navigateTo("dashboard")
            } else {
                loginError.value = "Invalid email or password."
            }
        }
    }

    fun loginWithGoogleSimulated() {
        viewModelScope.launch {
            loginError.value = null
            val gmail = "user@example.com"
            var user = repository.getUserByEmail(gmail)
            if (user == null) {
                // Register if not exist
                val id = repository.registerUser(
                    User(
                        email = gmail,
                        passwordHash = "password",
                        fullName = "Rahim Ahmed",
                        isGoogleLogin = true
                    )
                )
                user = repository.getUserById(id)
            }
            _currentUser.value = user
            navigateTo("dashboard")
            addNotification(
                "Google Login Successful",
                "Logged in securely as ${user?.fullName ?: "Google User"}"
            )
        }
    }

    fun register(email: String, word: String, fullName: String) {
        viewModelScope.launch {
            registerError.value = null
            if (email.isBlank() || word.isBlank() || fullName.isBlank()) {
                registerError.value = "Please complete all fields to register."
                return@launch
            }
            val existing = repository.getUserByEmail(email)
            if (existing != null) {
                registerError.value = "Account with this email already exists."
                return@launch
            }

            // Simple role rules: if email contains "admin" or "consul", make them an Admin!
            val isAdminAccount = email.lowercase().contains("admin") || email.lowercase().contains("consul")

            val newUser = User(
                email = email,
                passwordHash = word,
                fullName = fullName,
                isAdmin = isAdminAccount
            )
            repository.registerUser(newUser)
            // Log in right away!
            val user = repository.getUserByEmail(email)
            _currentUser.value = user
            navigateTo("dashboard")
            addNotification(
                "Welcome account created!",
                "Hello $fullName! Your BD Visa Tracker account is now fully active."
            )
        }
    }

    fun logout() {
        _currentUser.value = null
        _selectedApplicationId.value = null
        _currentScreen.value = "login"
    }

    // VISA APPLICATION CREATION & UPDATE
    fun createVisaApplication(
        applicantName: String,
        passportNumber: String,
        country: String,
        visaType: String,
        embassyName: String,
        visaFee: Double,
        notes: String
    ) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            // Fetch guide for country to pre-set expected processing days, if none default to 45
            val guide = repository.getGuideByCountry(country)
            val expectedDays = guide?.avgProcessingDays ?: 45

            val newApp = VisaApplication(
                userId = user.id,
                applicantName = applicantName,
                passportNumber = passportNumber,
                country = country,
                visaType = visaType,
                embassyName = embassyName.ifBlank { "${country} Consular Office" },
                applicationDate = System.currentTimeMillis(),
                expectedProcessingDays = expectedDays,
                visaFee = visaFee,
                notes = notes,
                currentStatus = "Submitted",
                lastUpdated = System.currentTimeMillis()
            )
            val appId = repository.insertApplication(newApp)

            // Insert initial history timeline
            repository.insertHistory(
                StatusHistory(
                    applicationId = appId,
                    status = "Submitted",
                    notes = "Visa application form submitted successfully on BD Visa Tracker.",
                    timestamp = System.currentTimeMillis()
                )
            )

            // Notification
            addNotification(
                "Visa Application Submitted",
                "New application for $applicantName to $country has been logged under Submitted status."
            )
            navigateTo("dashboard")
        }
    }

    // ADMIN updates visa application status & updates timeline
    fun updateApplicationStatus(applicationId: Long, newStatus: String, notes: String) {
        viewModelScope.launch {
            val app = repository.getApplicationById(applicationId) ?: return@launch
            val updatedApp = app.copy(
                currentStatus = newStatus,
                lastUpdated = System.currentTimeMillis()
            )
            repository.updateApplication(updatedApp)

            // Add history entry
            repository.insertHistory(
                StatusHistory(
                    applicationId = applicationId,
                    status = newStatus,
                    notes = notes.ifBlank { "Application status transitioned to $newStatus." },
                    timestamp = System.currentTimeMillis()
                )
            )

            // Log notification alert
            addNotification(
                title = "Status Update: ${app.country} Visa",
                message = "${app.applicantName}'s application has been updated to '$newStatus'. Details: $notes"
            )
        }
    }

    fun deleteApplication(application: VisaApplication) {
        viewModelScope.launch {
            // Delete references
            repository.deleteHistoryForApplication(application.id)
            repository.deleteApplication(application)
            _selectedApplicationId.value = null
            navigateTo("dashboard")
            addNotification("Application deleted", "Tracking history of ${application.applicantName} removed.")
        }
    }

    // DOCUMENT METADATA MANAGEMENT (simulates upload to Cloudinary/Cloud)
    fun uploadDocument(applicationId: Long, fileName: String, fileType: String, fileSize: String) {
        viewModelScope.launch {
            val newDoc = DocumentMetadata(
                applicationId = applicationId,
                fileName = fileName,
                fileType = fileType,
                fileSize = fileSize,
                uploadDate = System.currentTimeMillis(),
                isUploaded = true
            )
            repository.insertDocument(newDoc)

            // Write status history log indicating document upload!
            repository.insertHistory(
                StatusHistory(
                    applicationId = applicationId,
                    status = "Supporting Doc Uploaded",
                    notes = "Uploaded supporting document: $fileName ($fileType, $fileSize).",
                    timestamp = System.currentTimeMillis()
                )
            )

            addNotification(
                "Document Uploaded Connected",
                "Metadata for '$fileName' cataloged into secure Cloud Storage."
            )
        }
    }

    fun removeDocument(document: DocumentMetadata) {
        viewModelScope.launch {
            repository.deleteDocument(document)
            addNotification(
                "Document Removed",
                "Document metadata deleted successfully."
            )
        }
    }

    // Local Helper Notifications
    private fun addNotification(title: String, message: String) {
        val nextId = (_notifications.value.maxOfOrNull { it.id } ?: 0) + 1
        val newNotification = DashboardNotification(
            id = nextId,
            title = title,
            message = message,
            timestamp = System.currentTimeMillis(),
            isRead = false
        )
        _notifications.value = listOf(newNotification) + _notifications.value
    }

    fun markNotificationsAsRead() {
        _notifications.value = _notifications.value.map { it.copy(isRead = true) }
    }

    fun clearNotifications() {
        _notifications.value = emptyList()
    }
}

// Memory wrapper for Notifications
data class DashboardNotification(
    val id: Int,
    val title: String,
    val message: String,
    val timestamp: Long,
    val isRead: Boolean
)
