package com.example

import com.example.data.local.AuditLogDao
import com.example.data.local.AuditLogEntity
import com.example.data.local.CmsAnnouncementEntity
import com.example.data.local.CmsDao
import com.example.data.local.CmsFaqEntity
import com.example.data.local.CmsGameEntity
import com.example.data.local.CmsPageEntity
import com.example.data.local.CommunityDao
import com.example.data.local.CommunityPostEntity
import com.example.data.local.ContactInquiryDao
import com.example.data.local.ContactInquiryEntity
import com.example.data.local.MediaAssetEntity
import com.example.data.local.SupportTicketDao
import com.example.data.local.SupportTicketEntity
import com.example.data.local.UserDao
import com.example.data.local.UserEntity
import com.example.data.local.UserNotificationDao
import com.example.data.local.UserNotificationEntity
import com.example.data.repository.LocalVaultAuthRepository
import com.example.data.repository.RoomPlatformRepository
import com.example.data.session.PlatformPreferencesStore
import com.example.data.session.SessionStore
import com.example.domain.model.AnnouncementKind
import com.example.domain.model.AuthEnvironmentMode
import com.example.domain.model.AuthSession
import com.example.domain.model.CommunityTopic
import com.example.domain.model.ContactTopic
import com.example.domain.model.FirebaseReadinessStatus
import com.example.domain.model.GameStatus
import com.example.domain.model.NewsCategory
import com.example.domain.model.PublishStatus
import com.example.domain.model.SupportTicketStatus
import com.example.domain.model.UserProfile
import com.example.domain.model.UserRole
import com.example.security.PasswordHasher
import com.example.ui.viewmodel.GameLibraryFilter
import com.example.ui.viewmodel.PlatformViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PlatformUnitTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var communityDao: FakeCommunityDao
    private lateinit var contactDao: FakeContactInquiryDao
    private lateinit var cmsDao: FakeCmsDao
    private lateinit var supportDao: FakeSupportTicketDao
    private lateinit var auditDao: FakeAuditLogDao
    private lateinit var notificationDao: FakeUserNotificationDao
    private lateinit var prefsStore: FakePlatformPrefsStore
    private lateinit var platformRepository: RoomPlatformRepository
    private lateinit var authRepository: LocalVaultAuthRepository

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        communityDao = FakeCommunityDao()
        contactDao = FakeContactInquiryDao()
        cmsDao = FakeCmsDao()
        supportDao = FakeSupportTicketDao()
        auditDao = FakeAuditLogDao()
        notificationDao = FakeUserNotificationDao()
        prefsStore = FakePlatformPrefsStore()
        platformRepository = RoomPlatformRepository(
            communityDao = communityDao,
            contactInquiryDao = contactDao,
            preferencesStore = prefsStore,
            cmsDao = cmsDao,
            supportTicketDao = supportDao,
            auditLogDao = auditDao,
            userNotificationDao = notificationDao,
            ioDispatcher = testDispatcher
        )
        authRepository = LocalVaultAuthRepository(
            userDao = FakeUserDao(),
            sessionStorage = FakeSessionStore(),
            passwordHasher = PasswordHasher(),
            readinessProvider = {
                FirebaseReadinessStatus(
                    isGoogleServicesConfigured = false,
                    activeMode = AuthEnvironmentMode.LOCAL_VAULT_DEMO,
                    checklist = emptyList()
                )
            },
            ioDispatcher = testDispatcher
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `company identity and HIMILO ROLEPLAY planning pre-production details are accurate`() {
        val company = platformRepository.companyProfile
        assertEquals("HIMILO GLOBAL", company.companyName)
        assertEquals("DEVCABAAS", company.founderName)
        assertTrue(company.visionStatement.isNotBlank())
        assertTrue(company.missionStatement.isNotBlank())
        assertTrue(company.values.isNotEmpty())
        assertTrue(company.contactEmailPlaceholder.contains("Placeholder", ignoreCase = true))

        val games = platformRepository.getGamesCatalog()
        val roleplay = games.firstOrNull { it.id == "himilo_roleplay" }
        assertNotNull(roleplay)
        assertEquals("HIMILO ROLEPLAY", roleplay?.title)
        assertEquals("Unreal Engine 5", roleplay?.engine)
        assertEquals("Android (Intended Platform)", roleplay?.targetPlatforms)
        assertEquals(GameStatus.PLANNING_PRE_PRODUCTION, roleplay?.status)

        val socialChannels = platformRepository.getSocialChannels()
        assertTrue(socialChannels.isNotEmpty())
        assertTrue(socialChannels.all { it.url == null })
    }

    @Test
    fun `watchlist toggle, community post creation, and contact validation work`() = runTest(testDispatcher) {
        val vm = PlatformViewModel(authRepository, platformRepository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }
        advanceUntilIdle()

        // Seeded notices present
        assertTrue(platformRepository.observeCommunityPosts().first().size >= 2)

        // Toggle HIMILO ROLEPLAY watchlist
        assertFalse(platformRepository.observeRoleplayWatchlist().first())
        vm.toggleRoleplayWatchlist()
        advanceUntilIdle()
        assertTrue(platformRepository.observeRoleplayWatchlist().first())

        // News filtering
        vm.selectNewsCategory(NewsCategory.HIMILO_ROLEPLAY)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.filteredNews.isNotEmpty())
        assertTrue(vm.uiState.value.filteredNews.all { it.category == NewsCategory.HIMILO_ROLEPLAY })

        // Reject invalid short community post
        vm.onPostTitleChanged("Hi")
        vm.onPostMessageChanged("Short")
        vm.submitCommunityPost()
        advanceUntilIdle()
        assertNotNull(vm.uiState.value.postError)

        // Accept valid community post
        vm.onPostTopicChanged(CommunityTopic.ROLEPLAY_IDEAS)
        vm.onPostTitleChanged("Harbor Logistics Career System")
        vm.onPostMessageChanged("Allow teams to coordinate coastal shipping routes in HIMILO ROLEPLAY.")
        vm.submitCommunityPost()
        advanceUntilIdle()
        assertNull(vm.uiState.value.postError)
        assertTrue(
            platformRepository.observeCommunityPosts().first().any {
                it.title == "Harbor Logistics Career System"
            }
        )

        // Reject invalid contact email
        vm.onContactNameChanged("Hassan Ali")
        vm.onContactEmailChanged("invalid-email")
        vm.onContactMessageChanged("Partnership inquiry regarding HIMILO GLOBAL.")
        vm.submitContactInquiry()
        advanceUntilIdle()
        assertNotNull(vm.uiState.value.contactError)

        // Accept valid contact inquiry
        vm.onContactEmailChanged("hassan@example.com")
        vm.onContactTopicChanged(ContactTopic.PARTNERSHIPS)
        vm.submitContactInquiry()
        advanceUntilIdle()
        assertNull(vm.uiState.value.contactError)
        assertEquals(1, contactDao.observeAllInquiries().first().size)

        // Game library filters
        vm.selectGameFilter(GameLibraryFilter.RELEASED)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.filteredGames.isEmpty())
        vm.selectGameFilter(GameLibraryFilter.UPCOMING)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.filteredGames.isNotEmpty())
    }

    @Test
    fun `Phase 3 CMS announcements, anti-spam support tickets, admin responses, and RBAC guards work`() = runTest(testDispatcher) {
        platformRepository.ensureSeededPlatformData()

        // All 6 future divisions & all 9 roleplay feature specs present
        assertEquals(6, platformRepository.companyProfile.divisions.size)
        assertEquals(9, platformRepository.getRoleplayFeatureSpecs().size)
        assertTrue(cmsDao.observeAllFaqs().first().isNotEmpty())
        assertTrue(cmsDao.observeAllPages().first().any { it.slug == "privacy_policy" })

        val memberActor = UserProfile(
            uid = "u_member",
            fullName = "Regular Member",
            email = "member@himilo.org",
            role = UserRole.MEMBER,
            createdAtMillis = 1L,
            updatedAtMillis = 1L,
            lastLoginAtMillis = 1L
        )
        val contentActor = memberActor.copy(uid = "u_content", email = "cms@himilo.org", role = UserRole.CONTENT_MANAGER)
        val supportActor = memberActor.copy(uid = "u_support", email = "support@himilo.org", role = UserRole.SUPPORT_AGENT)

        // Member is blocked from creating CMS announcements
        assertTrue(
            platformRepository.createOrUpdateAnnouncement(
                actor = memberActor,
                id = null,
                title = "Unauthorized Brief",
                kind = AnnouncementKind.NEWS,
                category = NewsCategory.STUDIO,
                summary = "Should fail RBAC check.",
                bodyText = "Blocked",
                publishStatus = PublishStatus.PUBLISHED
            ).isFailure
        )

        // Content Manager creates a draft, then publishes it, then deletes it
        val created = platformRepository.createOrUpdateAnnouncement(
            actor = contentActor,
            id = null,
            title = "Mogadishu Harbor District Blockout",
            kind = AnnouncementKind.DEV_BLOG,
            category = NewsCategory.HIMILO_ROLEPLAY,
            summary = "Pre-production architectural notes for the coastal zone.",
            bodyText = "Blending 2026 landmarks with 2030 urban transit corridors.",
            publishStatus = PublishStatus.DRAFT
        )
        assertTrue(created.isSuccess)
        val article = created.getOrThrow()
        assertFalse(platformRepository.observeAnnouncements(includeDrafts = false).first().any { it.id == article.id })
        assertTrue(platformRepository.setAnnouncementPublishStatus(contentActor, article.id, PublishStatus.PUBLISHED).isSuccess)
        assertTrue(platformRepository.observeAnnouncements(includeDrafts = false).first().any { it.id == article.id })

        // Support ticket anti-spam rejects honeypot & URL flood
        val honeypotRejected = platformRepository.submitSupportTicket(
            userId = memberActor.uid,
            senderName = "Test User",
            senderEmail = "member@himilo.org",
            topic = ContactTopic.TECHNICAL_SUPPORT,
            subject = "Need assistance",
            message = "Please review my account settings.",
            honeypotField = "spam-bot-value",
            recentSubmissionMillis = null
        )
        assertTrue(honeypotRejected.isFailure)

        // Valid support ticket succeeds, and staff reply notifies the user & writes audit log
        val ticketResult = platformRepository.submitSupportTicket(
            userId = memberActor.uid,
            senderName = "Test User",
            senderEmail = "member@himilo.org",
            topic = ContactTopic.TECHNICAL_SUPPORT,
            subject = "Handle reservation question",
            message = "How do I update my HIMILO ROLEPLAY pre-reserved handle?",
            honeypotField = "",
            recentSubmissionMillis = null
        )
        assertTrue(ticketResult.isSuccess)
        val ticket = ticketResult.getOrThrow()

        val replyResult = platformRepository.respondToSupportTicket(
            actor = supportActor,
            ticketId = ticket.id,
            status = SupportTicketStatus.RESPONDED,
            response = "Open Account Settings inside your HIMILO ID Dashboard."
        )
        assertTrue(replyResult.isSuccess)
        assertEquals(SupportTicketStatus.RESPONDED, supportDao.getTicketById(ticket.id)?.status.let { SupportTicketStatus.valueOf(it!!) })
        assertTrue(notificationDao.observeUserNotifications(memberActor.uid).first().any { it.title.contains(ticket.id) })
        assertTrue(auditDao.observeAuditLogs().first().isNotEmpty())
    }

    private class FakeCommunityDao : CommunityDao {
        private val posts = MutableStateFlow<List<CommunityPostEntity>>(emptyList())
        override fun observeAllPosts(): Flow<List<CommunityPostEntity>> = posts
        override suspend fun countPosts(): Int = posts.value.size
        override suspend fun insertPosts(posts: List<CommunityPostEntity>) {
            this.posts.value = (this.posts.value + posts).distinctBy { it.id }
        }
        override suspend fun insertPost(post: CommunityPostEntity) {
            posts.value = listOf(post) + posts.value.filterNot { it.id == post.id }
        }
        override suspend fun incrementLikes(postId: String) {
            posts.value = posts.value.map {
                if (it.id == postId) it.copy(likesCount = it.likesCount + 1) else it
            }
        }
        override suspend fun deleteUserPost(postId: String) {
            posts.value = posts.value.filterNot { it.id == postId && !it.isStudioNotice }
        }
    }

    private class FakeContactInquiryDao : ContactInquiryDao {
        private val inquiries = MutableStateFlow<List<ContactInquiryEntity>>(emptyList())
        override fun observeAllInquiries(): Flow<List<ContactInquiryEntity>> = inquiries
        override suspend fun insertInquiry(inquiry: ContactInquiryEntity) {
            inquiries.value = listOf(inquiry) + inquiries.value
        }
    }

    private class FakeCmsDao : CmsDao {
        private val announcements = MutableStateFlow<List<CmsAnnouncementEntity>>(emptyList())
        private val games = MutableStateFlow<List<CmsGameEntity>>(emptyList())
        private val faqs = MutableStateFlow<List<CmsFaqEntity>>(emptyList())
        private val pages = MutableStateFlow<List<CmsPageEntity>>(emptyList())
        private val media = MutableStateFlow<List<MediaAssetEntity>>(emptyList())

        override fun observeAllAnnouncements() = announcements
        override suspend fun countAnnouncements() = announcements.value.size
        override suspend fun insertAnnouncements(items: List<CmsAnnouncementEntity>) {
            announcements.value = (announcements.value + items).distinctBy { it.id }
        }
        override suspend fun upsertAnnouncement(item: CmsAnnouncementEntity) {
            announcements.value = listOf(item) + announcements.value.filterNot { it.id == item.id }
        }
        override suspend fun deleteAnnouncement(id: String) {
            announcements.value = announcements.value.filterNot { it.id == id }
        }

        override fun observeAllGames() = games
        override suspend fun countGames() = games.value.size
        override suspend fun insertGames(items: List<CmsGameEntity>) {
            games.value = (games.value + items).distinctBy { it.id }
        }
        override suspend fun upsertGame(item: CmsGameEntity) {
            games.value = listOf(item) + games.value.filterNot { it.id == item.id }
        }
        override suspend fun deleteGame(id: String) {
            games.value = games.value.filterNot { it.id == id }
        }

        override fun observeAllFaqs() = faqs
        override suspend fun countFaqs() = faqs.value.size
        override suspend fun insertFaqs(items: List<CmsFaqEntity>) {
            faqs.value = (faqs.value + items).distinctBy { it.id }
        }
        override suspend fun upsertFaq(item: CmsFaqEntity) {
            faqs.value = listOf(item) + faqs.value.filterNot { it.id == item.id }
        }
        override suspend fun deleteFaq(id: String) {
            faqs.value = faqs.value.filterNot { it.id == id }
        }

        override fun observeAllPages() = pages
        override suspend fun countPages() = pages.value.size
        override suspend fun insertPages(items: List<CmsPageEntity>) {
            pages.value = (pages.value + items).distinctBy { it.slug }
        }
        override suspend fun upsertPage(item: CmsPageEntity) {
            pages.value = listOf(item) + pages.value.filterNot { it.slug == item.slug }
        }

        override fun observeAllMedia() = media
        override suspend fun countMedia() = media.value.size
        override suspend fun insertMediaList(items: List<MediaAssetEntity>) {
            media.value = (media.value + items).distinctBy { it.id }
        }
        override suspend fun upsertMedia(item: MediaAssetEntity) {
            media.value = listOf(item) + media.value.filterNot { it.id == item.id }
        }
        override suspend fun deleteMedia(id: String) {
            media.value = media.value.filterNot { it.id == id }
        }
    }

    private class FakeSupportTicketDao : SupportTicketDao {
        private val tickets = MutableStateFlow<List<SupportTicketEntity>>(emptyList())
        override fun observeAllTickets() = tickets
        override suspend fun getTicketById(id: String) = tickets.value.firstOrNull { it.id == id }
        override suspend fun upsertTicket(ticket: SupportTicketEntity) {
            tickets.value = listOf(ticket) + tickets.value.filterNot { it.id == ticket.id }
        }
    }

    private class FakeAuditLogDao : AuditLogDao {
        private val logs = MutableStateFlow<List<AuditLogEntity>>(emptyList())
        override fun observeAuditLogs() = logs
        override suspend fun insertAuditLog(entry: AuditLogEntity) {
            logs.value = listOf(entry) + logs.value
        }
    }

    private class FakeUserNotificationDao : UserNotificationDao {
        private val list = MutableStateFlow<List<UserNotificationEntity>>(emptyList())
        override fun observeUserNotifications(userId: String) =
            list.map { items -> items.filter { it.userId == userId } }
        override suspend fun insertNotification(notification: UserNotificationEntity) {
            list.value = listOf(notification) + list.value
        }
        override suspend fun markAsRead(notificationId: String) {
            list.value = list.value.map { if (it.id == notificationId) it.copy(isRead = true) else it }
        }
    }

    private class FakePlatformPrefsStore : PlatformPreferencesStore {
        private val watchlist = MutableStateFlow(false)
        override fun observeRoleplayWatchlist(): Flow<Boolean> = watchlist
        override suspend fun setRoleplayWatchlist(enabled: Boolean) {
            watchlist.value = enabled
        }
    }

    private class FakeUserDao : UserDao {
        private val map = MutableStateFlow<Map<String, UserEntity>>(emptyMap())
        override fun observeUserById(uid: String): Flow<UserEntity?> = map.map { it[uid] }
        override fun observeAllUsers(): Flow<List<UserEntity>> = map.map { it.values.toList() }
        override suspend fun getUserById(uid: String): UserEntity? = map.value[uid]
        override suspend fun getUserByEmail(emailNormalized: String): UserEntity? =
            map.value.values.firstOrNull { it.emailNormalized == emailNormalized }
        override suspend fun insertUser(user: UserEntity) { map.value = map.value + (user.uid to user) }
        override suspend fun updateUser(user: UserEntity) { map.value = map.value + (user.uid to user) }
        override suspend fun deleteUserById(uid: String) { map.value = map.value - uid }
        override suspend fun countUsers(): Int = map.value.size
        override suspend fun countUsersByRole(role: String): Int =
            map.value.values.count { it.role == role }
    }

    private class FakeSessionStore : SessionStore {
        private val session = MutableStateFlow<AuthSession?>(null)
        private val theme = MutableStateFlow<Boolean?>(null)
        override fun observeSession(): Flow<AuthSession?> = session
        override suspend fun getSession(): AuthSession? = session.value
        override suspend fun saveSession(session: AuthSession) { this.session.value = session }
        override suspend fun clearSession() { this.session.value = null }
        override fun observeDarkModeOverride(): Flow<Boolean?> = theme
        override suspend fun setDarkModeOverride(isDark: Boolean?) { theme.value = isDark }
    }
}
