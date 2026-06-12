package com.example.data

import android.util.Log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class VisaRepository(private val db: AppDatabase) {

    val userDao = db.userDao()
    val visaApplicationDao = db.visaApplicationDao()
    val statusHistoryDao = db.statusHistoryDao()
    val documentMetadataDao = db.documentMetadataDao()
    val agencyDao = db.agencyDao()
    val embassyGuideDao = db.embassyGuideDao()

    // Users
    suspend fun getUserByEmail(email: String): User? = userDao.getUserByEmail(email)
    suspend fun getUserById(id: Long): User? = userDao.getUserById(id)
    suspend fun registerUser(user: User): Long = userDao.registerUser(user)
    suspend fun updateUser(user: User) = userDao.updateUser(user)
    fun getAllUsersFlow(): Flow<List<User>> = userDao.getAllUsersFlow()

    // Visa Applications
    fun getApplicationsForUser(userId: Long): Flow<List<VisaApplication>> =
        visaApplicationDao.getApplicationsForUser(userId)

    fun getAllApplicationsAdmin(): Flow<List<VisaApplication>> =
        visaApplicationDao.getAllApplicationsAdmin()

    suspend fun getApplicationById(id: Long): VisaApplication? =
        visaApplicationDao.getApplicationById(id)

    fun getApplicationByIdFlow(id: Long): Flow<VisaApplication?> =
        visaApplicationDao.getApplicationByIdFlow(id)

    suspend fun insertApplication(application: VisaApplication): Long =
        visaApplicationDao.insertApplication(application)

    suspend fun updateApplication(application: VisaApplication) =
        visaApplicationDao.updateApplication(application)

    suspend fun deleteApplication(application: VisaApplication) =
        visaApplicationDao.deleteApplication(application)

    // Status Histories
    fun getHistoryForApplication(applicationId: Long): Flow<List<StatusHistory>> =
        statusHistoryDao.getHistoryForApplication(applicationId)

    suspend fun insertHistory(history: StatusHistory): Long =
        statusHistoryDao.insertHistory(history)

    suspend fun deleteHistoryForApplication(applicationId: Long) =
        statusHistoryDao.deleteHistoryForApplication(applicationId)

    // Documents
    fun getDocumentsForApplication(applicationId: Long): Flow<List<DocumentMetadata>> =
        documentMetadataDao.getDocumentsForApplication(applicationId)

    suspend fun insertDocument(document: DocumentMetadata): Long =
        documentMetadataDao.insertDocument(document)

    suspend fun deleteDocument(document: DocumentMetadata) =
        documentMetadataDao.deleteDocument(document)

    // Agencies
    fun getAllAgencies(): Flow<List<Agency>> = agencyDao.getAllAgencies()
    fun searchAgencies(query: String): Flow<List<Agency>> = agencyDao.searchAgencies(query)
    suspend fun insertAgency(agency: Agency) = agencyDao.insertAgency(agency)

    // Embassy Guides
    fun getAllGuides(): Flow<List<EmbassyGuide>> = embassyGuideDao.getAllGuides()
    suspend fun getGuideByCountry(country: String): EmbassyGuide? =
        embassyGuideDao.getGuideByCountry(country)
    suspend fun insertGuide(guide: EmbassyGuide) = embassyGuideDao.insertGuide(guide)

    // Seed initial database items if it is empty
    suspend fun initializeDefaults() {
        try {
            // Seed base users if empty
            val userTest = userDao.getUserByEmail("user@example.com")
            if (userTest == null) {
                userDao.registerUser(
                    User(
                        email = "user@example.com",
                        passwordHash = "password",
                        fullName = "Rahim Ahmed",
                        isAdmin = false
                    )
                )
                // Seed an admin test account too
                userDao.registerUser(
                    User(
                        email = "admin@example.com",
                        passwordHash = "password",
                        fullName = "Consular Admin",
                        isAdmin = true
                    )
                )
            }

            // Seed Embassy Guides if empty
            if (embassyGuideDao.getGuidesCount() == 0) {
                val guides = listOf(
                    EmbassyGuide(
                        country = "Poland",
                        embassyName = "Embassy of the Republic of Poland in New Delhi & Consulate in Dhaka",
                        address = "House 111, Road 4, Block F, Banani, Dhaka 1213",
                        contact = "+880 2 222272023",
                        websiteUrl = "https://www.gov.pl/web/india/embassy-new-delhi",
                        avgProcessingDays = 45,
                        requiredDocs = "Passport, National ID, Birth Certificate, Polish Work Permit / University Admission Letter, Flight Reservation, Travel Medical Insurance (Min €30,000 cover), Bank statements for last 6 months (Solvency proof).",
                        interviewPreparation = "Be ready to explain why you want to travel to Poland. If student, know your curriculum and Polish city details. If working, detail your employer role and package. Keep your answers brief and match your visa forms exactly."
                    ),
                    EmbassyGuide(
                        country = "Romania",
                        embassyName = "Embassy of Romania in New Delhi & Honorary Consulate in Dhaka",
                        address = "House 1, Road 2, Block J, Baridhara, Dhaka 1212",
                        contact = "+880 17 1301 8000",
                        websiteUrl = "https://newdelhi.mae.ro/",
                        avgProcessingDays = 30,
                        requiredDocs = "Completed D-type Visa form, Work permit issued by Inspectorate General for Immigration (IGI), Clean Police Clearance certificate from Bangladesh, Medical insurance, Accommodation proof in Romania.",
                        interviewPreparation = "Remain polite and outline your direct employment duties. Consular officers focus heavily on the verification of work contracts and your ability to converse in basic English."
                    ),
                    EmbassyGuide(
                        country = "Hungary",
                        embassyName = "Embassy of Hungary in New Delhi (vfs global services in Dhaka)",
                        address = "Borak Mehnur, 51/B Kemal Ataturk Avenue, Banani, Dhaka",
                        contact = "+880 9606 777333",
                        websiteUrl = "https://delhi.mfa.gov.hu/",
                        avgProcessingDays = 40,
                        requiredDocs = "Schengen Visa Form, Solid proof of subsistence, Employer letter from Bangladesh, Confirmed hotel itinerary, Confirmed flight tickets, Travel health policy.",
                        interviewPreparation = "Focus on details of your travel route. Answer questions about European entry ports and your scheduled departure date. Emphasize strong ties to Bangladesh to resolve migration concerns."
                    ),
                    EmbassyGuide(
                        country = "Italy",
                        embassyName = "Embassy of Italy in Bangladesh",
                        address = "Plot 2/3, Road 74, Gulshan-2, Dhaka 1212",
                        contact = "+880 2 5881 2781",
                        websiteUrl = "https://ambdhaka.esteri.it/",
                        avgProcessingDays = 60,
                        requiredDocs = "Nulla Osta original copy (for work), Enrollment certificate (for study), Detailed bank booklet, Clean background documents, Flight PNR code, Complete medical insurance.",
                        interviewPreparation = "Expect questions about your specific sponsor or academic institute in Italy. Practice speaking clearly in professional English or basic Italian. Present clean, organized original hardcopies."
                    ),
                    EmbassyGuide(
                        country = "France",
                        embassyName = "Embassy of France in Dhaka",
                        address = "House 18, Road 108, Gulshan-2, Dhaka 1212",
                        contact = "+880 2 5566 8600",
                        websiteUrl = "https://bd.ambafrance.org/",
                        avgProcessingDays = 45,
                        requiredDocs = "Long Stay National Application, Campus France registration ID (for students), Valid cover letter, Hotel reservations, Bank certificates showing sufficient host funds.",
                        interviewPreparation = "France is very keen on academic intentions and research targets. Detail your previous grades and future career mappings. Highlight your French language certificates (DELF) if any!"
                    ),
                    EmbassyGuide(
                        country = "Germany",
                        embassyName = "Embassy of the Federal Republic of Germany in Dhaka",
                        address = "11 Madani Avenue, Baridhara, Dhaka 1212",
                        contact = "+880 2 5566 8650",
                        websiteUrl = "https://dhaka.diplo.de/",
                        avgProcessingDays = 50,
                        requiredDocs = "Blocked bank account statement showing min €11,904 (for students), Signed contract from German employer (for work), Metric/HSC certificates approved by Ministry, IELTS scorecard (Min 6.0 bands).",
                        interviewPreparation = "Germany stresses precise block account details, biometric compliance, and self-independence checklist. Structure your academic/work goals systematically and present clean original documents."
                    ),
                    EmbassyGuide(
                        country = "Portugal",
                        embassyName = "Embassy of Portugal in New Delhi (Honorary Consulate in Dhaka)",
                        address = "House 19, Road 11, Baridhara, Dhaka 1212",
                        contact = "+880 2 984 3450",
                        websiteUrl = "https://nova-delhi.embaixadaportugal.mne.gov.pt/",
                        avgProcessingDays = 90,
                        requiredDocs = "National visa application, Portuguese job contract or NIF + company registration, Accommodation contract, Clear Police Clearance with Ministry of Foreign Affairs (MoFA) attestation.",
                        interviewPreparation = "Portugal visas take several weeks. Present fully authenticated papers (Mofa/Ministry of Justice). Be stable, positive, and express clearly how your experience maps to the job offer."
                    ),
                    EmbassyGuide(
                        country = "Malta",
                        embassyName = "High Commission of Malta in New Delhi (Consulate in Dhaka)",
                        address = "House 4, Road 12, Baridhara, Dhaka 1212",
                        contact = "+880 2 988 1792",
                        websiteUrl = "https://foreign.gov.mt/",
                        avgProcessingDays = 45,
                        requiredDocs = "Identity Malta approval letter (Work License), Standard flight schedule, Bank solvency history, Certified copy of lease, Passport valid for 18 months, Complete bio-data forms.",
                        interviewPreparation = "Interviews are conducted online or in India. Confirm details inside your Identity Malta letter. Ensure you are familiar with Malta's geographical locations."
                    ),
                    EmbassyGuide(
                        country = "Canada",
                        embassyName = "High Commission of Canada in Bangladesh",
                        address = "House 16A, Road 48, Gulshan-2, Dhaka 1212",
                        contact = "+880 2 5566 8400",
                        websiteUrl = "https://www.canadainternational.gc.ca/bangladesh/",
                        avgProcessingDays = 120,
                        requiredDocs = "Biometric check, Letter of Acceptance (LOA), Provincial Attestation Letter (PAL) if applicable, CAQ (for Quebec), Detailed GIC deposit receipt, Parents tax returns, Study Plan.",
                        interviewPreparation = "Canadian visa decisions are mostly document-driven, but verification phone calls are very common. Standardize your Study Plan of 2 pages outlining returning intent clearly."
                    ),
                    EmbassyGuide(
                        country = "Australia",
                        embassyName = "Australian High Commission in Bangladesh",
                        address = "184 Gulshan Avenue, Gulshan-2, Dhaka 1212",
                        contact = "+880 2 5881 3101",
                        websiteUrl = "https://bangladesh.embassy.gov.au/",
                        avgProcessingDays = 90,
                        requiredDocs = "Genuine Student (GS) statement, Confirmation of Enrolment (CoE), OSHC medical coverage, Academic transcripts, Certified funding proof by local banks.",
                        interviewPreparation = "Prepare for Australian GS criteria queries. You must detail why you are choosing an Australian university compared to local options, and list specific career markers in Bangladesh."
                    )
                )
                guides.forEach { guide ->
                    embassyGuideDao.insertGuide(guide)
                }
            }

            // Seed Trusted Agencies if empty
            if (agencyDao.getAgenciesCount() == 0) {
                val agencies = listOf(
                    Agency(
                        name = "Dhaka Visa Associates",
                        contactNumber = "+880 1711 223344",
                        address = "Progressive Tower, Level 4, Kawran Bazar, Dhaka 1215",
                        email = "info@dhakavisa.com",
                        rating = 4.8f,
                        reviewsCount = 214,
                        verified = true
                    ),
                    Agency(
                        name = "Chittagong Global Travels",
                        contactNumber = "+880 1819 556677",
                        address = "Sanmar Plaza, 3rd Floor, GEC Circle, Chittagong",
                        email = "ctg.global@example.com",
                        rating = 4.6f,
                        reviewsCount = 142,
                        verified = true
                    ),
                    Agency(
                        name = "Sylhet Express Visas",
                        contactNumber = "+880 1712 998800",
                        address = "Al-Hamra Shopping City, Zindabazar, Sylhet 3100",
                        email = "sylhet.express@example.com",
                        rating = 4.7f,
                        reviewsCount = 189,
                        verified = true
                    ),
                    Agency(
                        name = "Bengal Embassy Link",
                        contactNumber = "+880 1911 334455",
                        address = "Gulshan Tower, Suite 4B, Gulshan-1, Dhaka 1212",
                        email = "support@bengallink.com",
                        rating = 4.4f,
                        reviewsCount = 98,
                        verified = false
                    ),
                    Agency(
                        name = "FastTrack Overseas BD",
                        contactNumber = "+880 1552 443322",
                        address = "Toyenbee Circular Road, Motijheel C/A, Dhaka 1000",
                        email = "motijheel@fasttrackbd.com",
                        rating = 4.5f,
                        reviewsCount = 120,
                        verified = true
                    )
                )
                agencies.forEach { agency ->
                    agencyDao.insertAgency(agency)
                }
            }
        } catch (e: Exception) {
            Log.e("VisaRepository", "Database seeding failed: ${e.message}", e)
        }
    }
}
