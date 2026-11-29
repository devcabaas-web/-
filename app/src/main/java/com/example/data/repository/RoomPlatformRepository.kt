package com.example.data.repository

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
import com.example.data.local.UserNotificationDao
import com.example.data.local.UserNotificationEntity
import com.example.data.session.PlatformPreferencesStore
import com.example.domain.model.AnnouncementKind
import com.example.domain.model.AuditLogEntry
import com.example.domain.model.CareerTrack
import com.example.domain.model.CmsPageContent
import com.example.domain.model.CommunityEventItem
import com.example.domain.model.CommunityPost
import com.example.domain.model.CommunityTopic
import com.example.domain.model.CompanyProfile
import com.example.domain.model.CompanyService
import com.example.domain.model.ContactInquiry
import com.example.domain.model.ContactTopic
import com.example.domain.model.CorporateProduct
import com.example.domain.model.FaqItem
import com.example.domain.model.GameProject
import com.example.domain.model.GameStatus
import com.example.domain.model.MediaAssetRecord
import com.example.domain.model.NewsArticle
import com.example.domain.model.NewsCategory
import com.example.domain.model.PublishStatus
import com.example.domain.model.RoleplayFeatureSpec
import com.example.domain.model.RoleplayMilestone
import com.example.domain.model.SocialChannelPlaceholder
import com.example.domain.model.SupportTicket
import com.example.domain.model.SupportTicketStatus
import com.example.domain.model.UserNotificationItem
import com.example.domain.model.UserProfile
import com.example.domain.model.UserRole
import com.example.domain.repository.PlatformRepository
import com.example.domain.validation.AuthValidator
import java.util.UUID
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class RoomPlatformRepository(
    private val communityDao: CommunityDao,
    private val contactInquiryDao: ContactInquiryDao,
    private val preferencesStore: PlatformPreferencesStore,
    private val cmsDao: CmsDao? = null,
    private val supportTicketDao: SupportTicketDao? = null,
    private val auditLogDao: AuditLogDao? = null,
    private val userNotificationDao: UserNotificationDao? = null,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : PlatformRepository {

    private val seedMutex = Mutex()

    override val companyProfile: CompanyProfile = CompanyProfile()

    override fun getGamesCatalog(): List<GameProject> = defaultGames()

    override fun getRoleplayMilestones(): List<RoleplayMilestone> = listOf(
        RoleplayMilestone(
            phase = "Stage 01",
            title = "Concept, Vision & Mogadishu City Design",
            detail = "Defining the realistic 3D open-world roleplay vision set in Mogadishu, blending 2026 and 2030 modern Somali-inspired urban and coastal architecture.",
            stateLabel = "PLANNING / PRE-PRODUCTION",
            isCurrent = true
        ),
        RoleplayMilestone(
            phase = "Stage 02",
            title = "Unreal Engine 5 Android Pre-Production",
            detail = "Evaluating Unreal Engine 5 mobile rendering pipelines, vehicle physics, character rigs, and Android thermal budgets. No playable build yet.",
            stateLabel = "PRE-PRODUCTION · ACTIVE",
            isCurrent = true
        ),
        RoleplayMilestone(
            phase = "Stage 03",
            title = "Multiplayer Servers & HIMILO ID Sync",
            detail = "Integrating authoritative multiplayer servers, economy persistence, and HIMILO ID authentication before any closed test.",
            stateLabel = "UPCOMING · PLANNED",
            isCurrent = false
        ),
        RoleplayMilestone(
            phase = "Stage 04",
            title = "Closed Alpha & Download Center Release",
            detail = "Download packages and server connection endpoints will be published only after pre-production and backend milestones are verified.",
            stateLabel = "TBA · NOT RELEASED",
            isCurrent = false
        )
    )

    override fun getRoleplayFeatureSpecs(): List<RoleplayFeatureSpec> = listOf(
        RoleplayFeatureSpec("Open World", "Seamless Mogadishu-inspired map blending 2026 & 2030 districts.", "PLANNED"),
        RoleplayFeatureSpec("Multiplayer Roleplay", "Persistent civic, business, and emergency services roleplay.", "PLANNED"),
        RoleplayFeatureSpec("Vehicles", "Realistic urban and coastal fleet handling tuned for mobile.", "PLANNED"),
        RoleplayFeatureSpec("Jobs", "Structured career progression across logistics, transit, trade, and services.", "PLANNED"),
        RoleplayFeatureSpec("Properties", "Player-owned residences, storefronts, and commercial districts.", "PLANNED"),
        RoleplayFeatureSpec("Economy", "Server-validated currency, market pricing, and anti-exploit checks.", "PLANNED"),
        RoleplayFeatureSpec("Character System", "Customizable avatar profiles linked to HIMILO ID.", "IDENTITY SCHEMA READY"),
        RoleplayFeatureSpec("Multiplayer Servers", "Dedicated regional instances and session matchmaking.", "PLANNED · NO LIVE SERVERS"),
        RoleplayFeatureSpec("Administration System", "In-game moderation, audit logs, and role permissions.", "ADMIN CORE READY")
    )

    override fun getNewsArticles(): List<NewsArticle> = defaultAnnouncements()

    override fun getSocialChannels(): List<SocialChannelPlaceholder> = listOf(
        SocialChannelPlaceholder(
            platformName = "Discord Community",
            handleOrStatus = "Official invite URL not yet provided",
            url = null
        ),
        SocialChannelPlaceholder(
            platformName = "X (Twitter)",
            handleOrStatus = "Official handle URL not yet provided",
            url = null
        ),
        SocialChannelPlaceholder(
            platformName = "YouTube Studio Channel",
            handleOrStatus = "Official channel URL not yet provided",
            url = null
        )
    )

    override fun getCompanyServices(): List<CompanyService> = listOf(
        CompanyService(
            id = "srv_native_mobile",
            title = "Native Android Engineering",
            divisionName = "HIMILO SOFTWARE",
            availabilityLabel = "CORE CAPABILITY",
            summary = "Production Kotlin, Jetpack Compose, Material 3, and offline-resilient Room architectures built with verifiable quality."
        ),
        CompanyService(
            id = "srv_identity",
            title = "Cryptographic Identity & RBAC Architecture",
            divisionName = "HIMILO SYSTEMS",
            availabilityLabel = "CORE CAPABILITY",
            summary = "PBKDF2-HMAC-SHA256 credential vaults, Keystore AES-256-GCM session storage, role-based access control, and audit trails."
        ),
        CompanyService(
            id = "srv_game_worlds",
            title = "Unreal Engine 5 World & Roleplay Design",
            divisionName = "HIMILO GAMES",
            availabilityLabel = "PRE-PRODUCTION",
            summary = "Open-world 3D environment planning and multiplayer gameplay systems focused on Mogadishu-inspired experiences."
        ),
        CompanyService(
            id = "srv_cloud_integration",
            title = "Cloud Backend & AI Tooling Readiness",
            divisionName = "HIMILO CLOUD · HIMILO AI",
            availabilityLabel = "PLANNED DIVISION",
            summary = "Modular repository boundaries prepared for Firebase Auth, Firestore CMS sync, and future developer automation."
        )
    )

    override fun getCorporateProducts(): List<CorporateProduct> = listOf(
        CorporateProduct(
            id = "prod_himilo_id",
            name = "HIMILO ID (MRCABAAS Vault Core)",
            division = "HIMILO SOFTWARE",
            statusLabel = "ACTIVE · LOCAL DEVICE VAULT",
            summary = "The centralized identity, RBAC, and Keystore-encrypted session layer powering this Android platform and prepared for Firebase production sync.",
            capabilities = listOf("PBKDF2-SHA256 Salted Hashing", "AES-256-GCM Session Token", "Role-Based Access Control")
        ),
        CorporateProduct(
            id = "prod_cms_console",
            name = "HIMILO Platform CMS & Admin Core",
            division = "HIMILO SYSTEMS",
            statusLabel = "ACTIVE · ON-DEVICE SQLITE",
            summary = "Structured relational database system managing announcements, dev blog dispatches, FAQs, pages, media records, support tickets, and audit logs.",
            capabilities = listOf("Room v3 Relational Schema", "Audit Log Tracking", "Support Ticket Queue")
        ),
        CorporateProduct(
            id = "prod_himilo_roleplay",
            name = "HIMILO ROLEPLAY",
            division = "HIMILO GAMES",
            statusLabel = "UPCOMING · PLANNING / PRE-PRODUCTION",
            summary = "Flagship 3D open-world multiplayer roleplay concept set in a Mogadishu-inspired modern 2026–2030 city for Android on Unreal Engine 5.",
            capabilities = listOf("Unreal Engine 5", "Android Target Platform", "Mogadishu Open World")
        )
    )

    override fun getCareerTracks(): List<CareerTrack> = listOf(
        CareerTrack(
            id = "car_ue5",
            title = "Unreal Engine 5 Environment & Mobile Optimization",
            division = "HIMILO GAMES",
            location = "Remote · Future Talent Pipeline",
            statusLabel = "FUTURE PIPELINE · NOT HIRING YET",
            summary = "Prepared division track for 3D architectural artists and UE5 mobile optimization specialists ahead of vertical-slice production."
        ),
        CareerTrack(
            id = "car_android",
            title = "Kotlin / Jetpack Compose Platform Engineer",
            division = "HIMILO SOFTWARE",
            location = "Remote · Future Talent Pipeline",
            statusLabel = "FUTURE PIPELINE · NOT HIRING YET",
            summary = "Future engineering track covering HIMILO ID, Firebase/cloud integration, and companion gaming tooling."
        ),
        CareerTrack(
            id = "car_cloud_ops",
            title = "Multiplayer Backend & Security Systems",
            division = "HIMILO CLOUD · HIMILO SYSTEMS",
            location = "Remote · Future Talent Pipeline",
            statusLabel = "FUTURE PIPELINE · NOT HIRING YET",
            summary = "Future infrastructure track for server-authoritative roleplay economies, DDoS defense, and moderation tooling."
        )
    )

    override fun getCommunityEvents(): List<CommunityEventItem> = listOf(
        CommunityEventItem(
            id = "evt_preprod_qna",
            title = "HIMILO ROLEPLAY Concept & District Feedback Window",
            scheduleLabel = "Schedule: To Be Announced",
            statusLabel = "PLANNED EVENT",
            description = "Structured community feedback cycle collecting player ideas on Mogadishu-inspired districts, jobs, vehicles, and economy balance."
        ),
        CommunityEventItem(
            id = "evt_devblog_brief",
            title = "Founder Architecture & Roadmap Briefing",
            scheduleLabel = "Schedule: Pending Live Streaming Link",
            statusLabel = "UPCOMING BRIEF",
            description = "Overview with DEVCABAAS covering Unreal Engine 5 Android readiness and HIMILO ID backend integration milestones."
        )
    )

    override suspend fun ensureSeededPlatformData() {
        withContext(ioDispatcher) {
            seedMutex.withLock {
                if (communityDao.countPosts() == 0) {
                    val now = System.currentTimeMillis()
                    communityDao.insertPosts(
                        listOf(
                            CommunityPostEntity(
                                id = "seed_studio_welcome",
                                authorName = "DEVCABAAS · Founder",
                                topic = CommunityTopic.ROLEPLAY_IDEAS.name,
                                title = "HIMILO ROLEPLAY Mogadishu Worldbuilding & Feature Ideas",
                                message = "Share feedback on our planned 2026–2030 Mogadishu-inspired open world, vehicles, jobs, properties, and economy. Stored locally until community cloud backend launches.",
                                likesCount = 0,
                                createdAtMillis = now,
                                isStudioNotice = true
                            ),
                            CommunityPostEntity(
                                id = "seed_studio_standards",
                                authorName = "HIMILO GLOBAL",
                                topic = CommunityTopic.GENERAL.name,
                                title = "Community & Player Support Integration",
                                message = "Need direct assistance or want to submit feedback? Use the Contact & Support Ticket center to log tracked inquiries and read administrator responses.",
                                likesCount = 0,
                                createdAtMillis = now - 60_000L,
                                isStudioNotice = true
                            )
                        )
                    )
                }

                cmsDao?.let { dao ->
                    if (dao.countGames() == 0) {
                        dao.insertGames(defaultGames().map { it.toEntity() })
                    }
                    if (dao.countAnnouncements() == 0) {
                        dao.insertAnnouncements(defaultAnnouncements().map { it.toEntity() })
                    }
                    if (dao.countFaqs() == 0) {
                        dao.insertFaqs(defaultFaqs().map { it.toEntity() })
                    }
                    if (dao.countPages() == 0) {
                        dao.insertPages(defaultCmsPages().map { it.toEntity() })
                    }
                    if (dao.countMedia() == 0) {
                        dao.insertMediaList(defaultMediaAssets().map { it.toEntity() })
                    }
                }
            }
        }
    }

    override suspend fun ensureSeededCommunityBoard() {
        ensureSeededPlatformData()
    }

    override fun observeRoleplayWatchlist(): Flow<Boolean> =
        preferencesStore.observeRoleplayWatchlist()

    override suspend fun setRoleplayWatchlist(enabled: Boolean) {
        withContext(ioDispatcher) {
            preferencesStore.setRoleplayWatchlist(enabled)
        }
    }

    override fun observeGames(): Flow<List<GameProject>> {
        val dao = cmsDao ?: return flowOf(defaultGames())
        return dao.observeAllGames().map { list ->
            if (list.isEmpty()) defaultGames() else list.map { it.toDomain() }
        }
    }

    override suspend fun upsertGame(actor: UserProfile, game: GameProject): Result<Unit> = withContext(ioDispatcher) {
        if (!actor.role.canManageContentAndGames) {
            return@withContext Result.failure(SecurityException("Permission denied: Content Manager or Admin required."))
        }
        val dao = cmsDao ?: return@withContext Result.failure(IllegalStateException("CMS DAO unavailable."))
        if (game.title.trim().length < 2) {
            return@withContext Result.failure(IllegalArgumentException("Game title must be at least 2 characters."))
        }
        val clean = game.copy(
            title = game.title.trim(),
            tagline = game.tagline.trim(),
            updatedAtMillis = System.currentTimeMillis()
        )
        dao.upsertGame(clean.toEntity())
        recordAudit(actor, "GAME_UPSERTED", "GAME", clean.id, "Updated game entry: ${clean.title} (${clean.status.name})")
        Result.success(Unit)
    }

    override fun observeAnnouncements(includeDrafts: Boolean): Flow<List<NewsArticle>> {
        val dao = cmsDao ?: return flowOf(defaultAnnouncements())
        return dao.observeAllAnnouncements().map { entities ->
            val mapped = if (entities.isEmpty()) defaultAnnouncements() else entities.map { it.toDomain() }
            if (includeDrafts) mapped else mapped.filter { it.publishStatus == PublishStatus.PUBLISHED }
        }
    }

    override suspend fun createOrUpdateAnnouncement(
        actor: UserProfile,
        id: String?,
        title: String,
        kind: AnnouncementKind,
        category: NewsCategory,
        summary: String,
        bodyText: String,
        publishStatus: PublishStatus
    ): Result<NewsArticle> = withContext(ioDispatcher) {
        if (!actor.role.canManageContentAndGames) {
            return@withContext Result.failure(SecurityException("Permission denied: Content Manager or Admin required."))
        }
        val dao = cmsDao ?: return@withContext Result.failure(IllegalStateException("CMS DAO unavailable."))
        val cleanTitle = title.trim()
        val cleanSummary = summary.trim()
        val cleanParagraphs = bodyText.trim().split(Regex("\n+")).map { it.trim() }.filter { it.isNotEmpty() }

        if (cleanTitle.length < 4) {
            return@withContext Result.failure(IllegalArgumentException("Announcement title must be at least 4 characters."))
        }
        if (cleanSummary.length < 10) {
            return@withContext Result.failure(IllegalArgumentException("Summary must be at least 10 characters."))
        }
        if (cleanParagraphs.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Body content cannot be empty."))
        }

        val resolvedCategory = if (category == NewsCategory.ALL) NewsCategory.STUDIO else category
        val now = System.currentTimeMillis()
        val entry = NewsArticle(
            id = id ?: "ann_${UUID.randomUUID().toString().take(8)}",
            title = cleanTitle,
            category = resolvedCategory,
            kind = kind,
            publishedDateLabel = if (publishStatus == PublishStatus.PUBLISHED) "Published via CMS" else "Draft (Unpublished)",
            statusBadge = if (publishStatus == PublishStatus.PUBLISHED) "${kind.label.uppercase()} · LIVE" else "DRAFT",
            author = "${actor.fullName} (${actor.role.displayName})",
            summary = cleanSummary,
            bodyParagraphs = cleanParagraphs,
            publishStatus = publishStatus,
            isAdminPlaceholder = false,
            updatedAtMillis = now
        )
        dao.upsertAnnouncement(entry.toEntity())
        recordAudit(actor, if (id == null) "ANNOUNCEMENT_CREATED" else "ANNOUNCEMENT_UPDATED", "CMS_ANNOUNCEMENT", entry.id, "${entry.title} [${publishStatus.name}]")
        Result.success(entry)
    }

    override suspend fun setAnnouncementPublishStatus(
        actor: UserProfile,
        articleId: String,
        publishStatus: PublishStatus
    ): Result<Unit> = withContext(ioDispatcher) {
        if (!actor.role.canManageContentAndGames) {
            return@withContext Result.failure(SecurityException("Permission denied: Content Manager or Admin required."))
        }
        val dao = cmsDao ?: return@withContext Result.failure(IllegalStateException("CMS DAO unavailable."))
        val existing = dao.observeAllAnnouncements().first().firstOrNull { it.id == articleId }
            ?: return@withContext Result.failure(IllegalArgumentException("Announcement not found."))

        val updated = existing.copy(
            publishStatus = publishStatus.name,
            publishedDateLabel = if (publishStatus == PublishStatus.PUBLISHED) "Published via CMS" else "Draft (Unpublished)",
            statusBadge = if (publishStatus == PublishStatus.PUBLISHED) {
                val kind = runCatching { AnnouncementKind.valueOf(existing.kind) }.getOrDefault(AnnouncementKind.NEWS)
                "${kind.label.uppercase()} · LIVE"
            } else {
                "DRAFT"
            },
            updatedAtMillis = System.currentTimeMillis()
        )
        dao.upsertAnnouncement(updated)
        recordAudit(
            actor = actor,
            action = if (publishStatus == PublishStatus.PUBLISHED) "ANNOUNCEMENT_PUBLISHED" else "ANNOUNCEMENT_UNPUBLISHED",
            targetType = "CMS_ANNOUNCEMENT",
            targetId = articleId,
            details = "${updated.title} -> ${publishStatus.name}"
        )
        Result.success(Unit)
    }

    override suspend fun deleteAnnouncement(actor: UserProfile, articleId: String): Result<Unit> = withContext(ioDispatcher) {
        if (!actor.role.canManageContentAndGames) {
            return@withContext Result.failure(SecurityException("Permission denied."))
        }
        val dao = cmsDao ?: return@withContext Result.failure(IllegalStateException("CMS DAO unavailable."))
        dao.deleteAnnouncement(articleId)
        recordAudit(actor, "ANNOUNCEMENT_DELETED", "CMS_ANNOUNCEMENT", articleId, "Deleted announcement $articleId")
        Result.success(Unit)
    }

    override fun observeFaqs(includeUnpublished: Boolean): Flow<List<FaqItem>> {
        val dao = cmsDao ?: return flowOf(defaultFaqs())
        return dao.observeAllFaqs().map { entities ->
            val items = if (entities.isEmpty()) defaultFaqs() else entities.map { it.toDomain() }
            if (includeUnpublished) items else items.filter { it.isPublished }
        }
    }

    override suspend fun upsertFaq(
        actor: UserProfile,
        id: String?,
        category: String,
        question: String,
        answer: String,
        isPublished: Boolean
    ): Result<Unit> = withContext(ioDispatcher) {
        if (!actor.role.canManageContentAndGames) {
            return@withContext Result.failure(SecurityException("Permission denied."))
        }
        val dao = cmsDao ?: return@withContext Result.failure(IllegalStateException("CMS DAO unavailable."))
        if (question.trim().length < 5 || answer.trim().length < 10) {
            return@withContext Result.failure(IllegalArgumentException("FAQ question and answer must be descriptive."))
        }
        val faq = FaqItem(
            id = id ?: "faq_${UUID.randomUUID().toString().take(8)}",
            category = category.trim().ifBlank { "General" },
            question = question.trim(),
            answer = answer.trim(),
            sortOrder = 10,
            isPublished = isPublished,
            updatedAtMillis = System.currentTimeMillis()
        )
        dao.upsertFaq(faq.toEntity())
        recordAudit(actor, "FAQ_UPSERTED", "CMS_FAQ", faq.id, faq.question)
        Result.success(Unit)
    }

    override suspend fun deleteFaq(actor: UserProfile, id: String): Result<Unit> = withContext(ioDispatcher) {
        if (!actor.role.canManageContentAndGames) {
            return@withContext Result.failure(SecurityException("Permission denied."))
        }
        val dao = cmsDao ?: return@withContext Result.failure(IllegalStateException("CMS DAO unavailable."))
        dao.deleteFaq(id)
        recordAudit(actor, "FAQ_DELETED", "CMS_FAQ", id, "Removed FAQ $id")
        Result.success(Unit)
    }

    override fun observeCmsPages(): Flow<List<CmsPageContent>> {
        val dao = cmsDao ?: return flowOf(defaultCmsPages())
        return dao.observeAllPages().map { list ->
            if (list.isEmpty()) defaultCmsPages() else list.map { it.toDomain() }
        }
    }

    override suspend fun updateCmsPage(actor: UserProfile, page: CmsPageContent): Result<Unit> = withContext(ioDispatcher) {
        if (!actor.role.canManageContentAndGames) {
            return@withContext Result.failure(SecurityException("Permission denied."))
        }
        val dao = cmsDao ?: return@withContext Result.failure(IllegalStateException("CMS DAO unavailable."))
        if (page.title.trim().isEmpty() || page.body.trim().length < 10) {
            return@withContext Result.failure(IllegalArgumentException("Page title and body cannot be empty."))
        }
        val updated = page.copy(
            title = page.title.trim(),
            subtitle = page.subtitle.trim(),
            body = page.body.trim(),
            updatedBy = actor.fullName,
            updatedAtMillis = System.currentTimeMillis()
        )
        dao.upsertPage(updated.toEntity())
        recordAudit(actor, "CMS_PAGE_UPDATED", "CMS_PAGE", updated.slug, "Updated page: ${updated.title}")
        Result.success(Unit)
    }

    override fun observeMediaAssets(): Flow<List<MediaAssetRecord>> {
        val dao = cmsDao ?: return flowOf(defaultMediaAssets())
        return dao.observeAllMedia().map { list ->
            if (list.isEmpty()) defaultMediaAssets() else list.map { it.toDomain() }
        }
    }

    override suspend fun addMediaAsset(
        actor: UserProfile,
        title: String,
        gameId: String,
        mediaType: String,
        caption: String,
        sourceUri: String
    ): Result<MediaAssetRecord> = withContext(ioDispatcher) {
        if (!actor.role.canManageContentAndGames) {
            return@withContext Result.failure(SecurityException("Permission denied."))
        }
        val dao = cmsDao ?: return@withContext Result.failure(IllegalStateException("CMS DAO unavailable."))
        if (title.trim().length < 3 || sourceUri.trim().isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Media title and valid source URI/asset are required."))
        }
        val asset = MediaAssetRecord(
            id = "media_${UUID.randomUUID().toString().take(8)}",
            title = title.trim(),
            gameId = gameId.ifBlank { "himilo_roleplay" },
            mediaType = mediaType.ifBlank { "Concept Image" },
            caption = caption.trim(),
            sourceUri = sourceUri.trim(),
            uploadedBy = actor.fullName,
            createdAtMillis = System.currentTimeMillis()
        )
        dao.upsertMedia(asset.toEntity())
        recordAudit(actor, "MEDIA_ADDED", "CMS_MEDIA", asset.id, "Added media record: ${asset.title}")
        Result.success(asset)
    }

    override suspend fun deleteMediaAsset(actor: UserProfile, id: String): Result<Unit> = withContext(ioDispatcher) {
        if (!actor.role.canManageContentAndGames) {
            return@withContext Result.failure(SecurityException("Permission denied."))
        }
        val dao = cmsDao ?: return@withContext Result.failure(IllegalStateException("CMS DAO unavailable."))
        dao.deleteMedia(id)
        recordAudit(actor, "MEDIA_DELETED", "CMS_MEDIA", id, "Removed media asset $id")
        Result.success(Unit)
    }

    override fun observeCommunityPosts(): Flow<List<CommunityPost>> =
        communityDao.observeAllPosts().map { entities ->
            entities.map { it.toDomain() }
        }

    override suspend fun addCommunityPost(
        authorName: String,
        topic: CommunityTopic,
        title: String,
        message: String
    ): Result<CommunityPost> = withContext(ioDispatcher) {
        val cleanAuthor = authorName.trim().ifBlank { "Community Member" }
        val cleanTitle = title.trim()
        val cleanMessage = message.trim()

        if (cleanTitle.length < 4) {
            return@withContext Result.failure(IllegalArgumentException("Please enter a title of at least 4 characters."))
        }
        if (cleanTitle.length > 90) {
            return@withContext Result.failure(IllegalArgumentException("Title must be 90 characters or fewer."))
        }
        if (cleanMessage.length < 10) {
            return@withContext Result.failure(IllegalArgumentException("Please share at least 10 characters in your message."))
        }
        if (cleanMessage.length > 600) {
            return@withContext Result.failure(IllegalArgumentException("Message must be 600 characters or fewer."))
        }

        val resolvedTopic = if (topic == CommunityTopic.ALL) CommunityTopic.GENERAL else topic
        val entity = CommunityPostEntity(
            id = "post_${UUID.randomUUID()}",
            authorName = cleanAuthor,
            topic = resolvedTopic.name,
            title = cleanTitle,
            message = cleanMessage,
            likesCount = 0,
            createdAtMillis = System.currentTimeMillis(),
            isStudioNotice = false
        )
        communityDao.insertPost(entity)
        Result.success(entity.toDomain())
    }

    override suspend fun upvoteCommunityPost(postId: String) {
        withContext(ioDispatcher) {
            communityDao.incrementLikes(postId)
        }
    }

    override suspend fun deleteCommunityPost(postId: String) {
        withContext(ioDispatcher) {
            communityDao.deleteUserPost(postId)
        }
    }

    override suspend fun moderateDeleteCommunityPost(actor: UserProfile, postId: String): Result<Unit> = withContext(ioDispatcher) {
        if (!actor.role.canModerateCommunity) {
            return@withContext Result.failure(SecurityException("Permission denied: Moderator or Admin required."))
        }
        communityDao.deleteUserPost(postId)
        recordAudit(actor, "COMMUNITY_POST_MODERATED", "COMMUNITY_POST", postId, "Removed post $postId")
        Result.success(Unit)
    }

    override fun observeContactInquiries(): Flow<List<ContactInquiry>> =
        contactInquiryDao.observeAllInquiries().map { list ->
            list.map { it.toDomain() }
        }

    override suspend fun saveContactInquiry(
        senderName: String,
        senderEmail: String,
        topic: ContactTopic,
        message: String
    ): Result<ContactInquiry> = withContext(ioDispatcher) {
        val nameValidation = AuthValidator.validateFullName(senderName)
        if (!nameValidation.isValid) {
            return@withContext Result.failure(IllegalArgumentException(nameValidation.errorMessage ?: "Enter a valid name."))
        }
        val emailValidation = AuthValidator.validateEmail(senderEmail)
        if (!emailValidation.isValid) {
            return@withContext Result.failure(IllegalArgumentException(emailValidation.errorMessage ?: "Enter a valid email."))
        }
        val cleanMessage = message.trim()
        if (cleanMessage.length < 12) {
            return@withContext Result.failure(IllegalArgumentException("Please enter a message of at least 12 characters."))
        }
        if (cleanMessage.length > 1000) {
            return@withContext Result.failure(IllegalArgumentException("Message must be 1000 characters or fewer."))
        }

        val entity = ContactInquiryEntity(
            id = "inq_${UUID.randomUUID()}",
            senderName = senderName.trim(),
            senderEmail = AuthValidator.normalizeEmail(senderEmail),
            topic = topic.name,
            message = cleanMessage,
            createdAtMillis = System.currentTimeMillis()
        )
        contactInquiryDao.insertInquiry(entity)
        Result.success(entity.toDomain())
    }

    override fun observeSupportTickets(): Flow<List<SupportTicket>> {
        val dao = supportTicketDao ?: return flowOf(emptyList())
        return dao.observeAllTickets().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun submitSupportTicket(
        userId: String?,
        senderName: String,
        senderEmail: String,
        topic: ContactTopic,
        subject: String,
        message: String,
        honeypotField: String,
        recentSubmissionMillis: Long?
    ): Result<SupportTicket> = withContext(ioDispatcher) {
        val nameCheck = AuthValidator.validateFullName(senderName)
        if (!nameCheck.isValid) {
            return@withContext Result.failure(IllegalArgumentException(nameCheck.errorMessage ?: "Invalid name."))
        }
        val emailCheck = AuthValidator.validateEmail(senderEmail)
        if (!emailCheck.isValid) {
            return@withContext Result.failure(IllegalArgumentException(emailCheck.errorMessage ?: "Invalid email."))
        }
        val subjectCheck = AuthValidator.validateSupportSubject(subject)
        if (!subjectCheck.isValid) {
            return@withContext Result.failure(IllegalArgumentException(subjectCheck.errorMessage ?: "Invalid subject."))
        }
        val now = System.currentTimeMillis()
        val spamCheck = AuthValidator.validateSupportMessageWithSpamCheck(
            message = message,
            honeypotField = honeypotField,
            recentSubmissionMillis = recentSubmissionMillis,
            nowMillis = now
        )
        if (!spamCheck.isValid) {
            return@withContext Result.failure(IllegalArgumentException(spamCheck.errorMessage ?: "Invalid message."))
        }

        val dao = supportTicketDao ?: return@withContext Result.failure(IllegalStateException("Support storage unavailable."))
        val entity = SupportTicketEntity(
            id = "TKT-${UUID.randomUUID().toString().take(8).uppercase()}",
            userId = userId,
            senderName = senderName.trim(),
            senderEmail = AuthValidator.normalizeEmail(senderEmail),
            topic = topic.name,
            subject = subject.trim(),
            message = message.trim(),
            status = SupportTicketStatus.OPEN.name,
            adminResponse = "",
            respondedBy = "",
            createdAtMillis = now,
            updatedAtMillis = now
        )
        dao.upsertTicket(entity)

        if (!userId.isNullOrBlank()) {
            userNotificationDao?.insertNotification(
                UserNotificationEntity(
                    id = "notif_${UUID.randomUUID()}",
                    userId = userId,
                    title = "Support Ticket Logged (${entity.id})",
                    message = "Your local support ticket '${entity.subject}' is queued on-device. Remote delivery requires backend support API integration.",
                    category = "Support",
                    isRead = false,
                    createdAtMillis = now
                )
            )
        }
        Result.success(entity.toDomain())
    }

    override suspend fun respondToSupportTicket(
        actor: UserProfile,
        ticketId: String,
        newStatus: SupportTicketStatus,
        response: String
    ): Result<Unit> = withContext(ioDispatcher) {
        if (!actor.role.canManageSupport) {
            return@withContext Result.failure(SecurityException("Permission denied: Support Agent or Admin required."))
        }
        val dao = supportTicketDao ?: return@withContext Result.failure(IllegalStateException("Support storage unavailable."))
        val existing = dao.getTicketById(ticketId)
            ?: return@withContext Result.failure(IllegalArgumentException("Ticket not found."))
        val cleanResp = response.trim()
        if (cleanResp.length < 4 && newStatus == SupportTicketStatus.RESPONDED) {
            return@withContext Result.failure(IllegalArgumentException("Provide a response message before marking as Responded."))
        }
        val now = System.currentTimeMillis()
        dao.upsertTicket(
            existing.copy(
                status = newStatus.name,
                adminResponse = cleanResp.ifEmpty { existing.adminResponse },
                respondedBy = "${actor.fullName} (${actor.role.displayName})",
                updatedAtMillis = now
            )
        )
        recordAudit(actor, "SUPPORT_TICKET_UPDATED", "SUPPORT_TICKET", ticketId, "Status -> ${newStatus.name}")
        existing.userId?.let { targetUserId ->
            userNotificationDao?.insertNotification(
                UserNotificationEntity(
                    id = "notif_${UUID.randomUUID()}",
                    userId = targetUserId,
                    title = "Ticket $ticketId Updated: ${newStatus.label}",
                    message = cleanResp.ifBlank { "Status updated by ${actor.fullName}." },
                    category = "Support",
                    isRead = false,
                    createdAtMillis = now
                )
            )
        }
        Result.success(Unit)
    }

    override fun observeAuditLogs(actorRole: UserRole): Flow<List<AuditLogEntry>> {
        if (!actorRole.canViewSecurityAuditLogs) return flowOf(emptyList())
        val dao = auditLogDao ?: return flowOf(emptyList())
        return dao.observeAuditLogs().map { list -> list.map { it.toDomain() } }
    }

    override fun observeUserNotifications(userId: String): Flow<List<UserNotificationItem>> {
        val dao = userNotificationDao ?: return flowOf(emptyList())
        return dao.observeUserNotifications(userId).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun markNotificationRead(notificationId: String) {
        withContext(ioDispatcher) {
            userNotificationDao?.markAsRead(notificationId)
        }
    }

    private suspend fun recordAudit(
        actor: UserProfile,
        action: String,
        targetType: String,
        targetId: String,
        details: String
    ) {
        auditLogDao?.insertAuditLog(
            AuditLogEntity(
                id = "audit_${UUID.randomUUID()}",
                actorUid = actor.uid,
                actorEmail = actor.email,
                actorRole = actor.role.name,
                action = action,
                targetType = targetType,
                targetId = targetId,
                details = details,
                createdAtMillis = System.currentTimeMillis()
            )
        )
    }

    // Wait: let's fix setAnnouncementPublishStatus cleanly using a direct update
    // We can inject a DAO method or collect first cleanly using kotlinx.coroutines.flow.first
    private fun defaultGames(): List<GameProject> = listOf(
        GameProject(
            id = "himilo_roleplay",
            title = "HIMILO ROLEPLAY",
            tagline = "Realistic 3D open-world multiplayer roleplay in Mogadishu — 2026 & 2030 modern Somali architecture.",
            genre = "Open World Multiplayer Roleplay",
            category = "Open World Roleplay",
            engine = "Unreal Engine 5",
            status = GameStatus.PLANNING_PRE_PRODUCTION,
            targetPlatforms = "Android (Intended Platform)",
            environmentInspiration = "Mogadishu · 2026 & 2030 Somali-Inspired Modern City",
            summary = "HIMILO ROLEPLAY is HIMILO GLOBAL's flagship upcoming 3D open-world multiplayer roleplay title directed by DEVCABAAS. Built for Unreal Engine 5 with Android as the intended target platform, currently in Planning / Pre-production. No playable APK build or live multiplayer server exists yet.",
            requirementsSummary = "Intended target: Android 10+ (ARM64) · Unreal Engine 5 mobile pipeline · Official min/recommended hardware specs will be published during vertical-slice testing.",
            downloadStatus = "NO PLAYABLE BUILD YET — Planning / Pre-production. Official APK packages will appear in the Download Center only when Alpha/Beta builds release.",
            mediaNote = "Concept twilight urban artwork bundled offline (img_himilo_roleplay).",
            isFlagship = true,
            keyFeatures = listOf(
                "Open World Mogadishu (2026 & 2030 Modern Architecture)",
                "Multiplayer Roleplay & Dedicated Servers (Planned)",
                "Vehicles, Jobs, Properties & Civic Economy (Planned)",
                "Character System & In-Game Administration System (Planned)"
            ),
            updatedAtMillis = 1795800000000L
        )
    )

    private fun defaultAnnouncements(): List<NewsArticle> = listOf(
        NewsArticle(
            id = "tpl_platform_intro",
            title = "Platform CMS: Admin-Ready Announcements Feed",
            category = NewsCategory.STUDIO,
            kind = AnnouncementKind.NEWS,
            publishedDateLabel = "CMS Schema · Ready",
            statusBadge = "PLATFORM BRIEF · VERIFIED",
            author = "HIMILO GLOBAL",
            summary = "Database-backed announcement feed supporting drafts, publishing, categories, and dev blog entries without fabricated press releases.",
            bodyParagraphs = listOf(
                "HIMILO GLOBAL's News & Updates and Development Blog modules are persisted in Room SQLite with full create, edit, publish, and unpublish support in the Admin Control Center.",
                "Entries bundled initially reflect verified project scope—never invented milestones, player counts, or fake awards."
            ),
            publishStatus = PublishStatus.PUBLISHED,
            isAdminPlaceholder = true,
            updatedAtMillis = 1795800003000L
        ),
        NewsArticle(
            id = "tpl_roleplay_vision",
            title = "HIMILO ROLEPLAY: Mogadishu 2026–2030 Architecture Vision",
            category = NewsCategory.HIMILO_ROLEPLAY,
            kind = AnnouncementKind.NEWS,
            publishedDateLabel = "Status: Planning / Pre-production",
            statusBadge = "UPCOMING PROJECT BRIEF",
            author = "DEVCABAAS · Founder",
            summary = "Overview of our upcoming Unreal Engine 5 open-world multiplayer roleplay concept set in a Somali-inspired modern Mogadishu.",
            bodyParagraphs = listOf(
                "HIMILO ROLEPLAY combines 2026 urban realism with 2030 architectural concepts in a Mogadishu-inspired open world.",
                "Planned systems include Open World exploration, Multiplayer Roleplay, Vehicles, Jobs, Properties, Economy, Character System, Multiplayer Servers, and an Administration System.",
                "Important notice: Playable builds and live multiplayer servers do not exist yet."
            ),
            publishStatus = PublishStatus.PUBLISHED,
            isAdminPlaceholder = true,
            updatedAtMillis = 1795800002000L
        ),
        NewsArticle(
            id = "devblog_ue5_android",
            title = "Dev Blog #01: Evaluating Unreal Engine 5 Mobile Pipelines for Android",
            category = NewsCategory.ENGINEERING,
            kind = AnnouncementKind.DEV_BLOG,
            publishedDateLabel = "Pre-Production Engineering Note",
            statusBadge = "DEV BLOG · PRE-PRODUCTION",
            author = "HIMILO GAMES Engineering",
            summary = "Technical pre-production notes on mobile rendering budgets, modular district streaming, and HIMILO ID authentication boundaries.",
            bodyParagraphs = listOf(
                "During Planning / Pre-production, our engineering focus is validating clean architectural boundaries: native HIMILO ID security on Android alongside future Unreal Engine 5 mobile client integration.",
                "All gameplay features remain in design and pre-production—performance benchmarks will only be published after real hardware profiling."
            ),
            publishStatus = PublishStatus.PUBLISHED,
            isAdminPlaceholder = true,
            updatedAtMillis = 1795800001000L
        ),
        NewsArticle(
            id = "devblog_rbac_vault",
            title = "Dev Blog #02: HIMILO ID Vault, RBAC & Audit Logging Architecture",
            category = NewsCategory.ENGINEERING,
            kind = AnnouncementKind.DEV_BLOG,
            publishedDateLabel = "Architecture Specification",
            statusBadge = "DEV BLOG · SECURITY",
            author = "HIMILO SYSTEMS",
            summary = "How PBKDF2-HMAC-SHA256, AES-256-GCM encrypted sessions, role hierarchy, and audit trails safeguard platform operations.",
            bodyParagraphs = listOf(
                "Every public account created through HIMILO ID starts strictly with the MEMBER role. Privileged roles are guarded by controlled Super Admin provisioning and server/repository role verification.",
                "All sensitive administrative actions emit audit log records stored in the relational database."
            ),
            publishStatus = PublishStatus.PUBLISHED,
            isAdminPlaceholder = true,
            updatedAtMillis = 1795800000500L
        )
    )

    private fun defaultFaqs(): List<FaqItem> = listOf(
        FaqItem(
            id = "faq_1",
            category = "HIMILO GLOBAL",
            question = "What is HIMILO GLOBAL and who founded it?",
            answer = "HIMILO GLOBAL is a technology, gaming, software, and innovation company founded by DEVCABAAS, focused on building interactive entertainment and dependable software platforms.",
            sortOrder = 1
        ),
        FaqItem(
            id = "faq_2",
            category = "HIMILO ROLEPLAY",
            question = "Is HIMILO ROLEPLAY available to download or play right now?",
            answer = "No. HIMILO ROLEPLAY is currently in Planning / Pre-production using Unreal Engine 5 with Android as the intended platform. No playable APK or live multiplayer server exists yet.",
            sortOrder = 2
        ),
        FaqItem(
            id = "faq_3",
            category = "HIMILO ID",
            question = "How are my account credentials stored right now?",
            answer = "Credentials are never stored in plaintext. Passwords use salted PBKDF2-HMAC-SHA256 hashing and session tokens are encrypted with Android Keystore AES-256-GCM locally until Firebase production config is connected.",
            sortOrder = 3
        ),
        FaqItem(
            id = "faq_4",
            category = "Admin & Roles",
            question = "Can regular public registration grant Admin access?",
            answer = "Never. Public registration strictly assigns the standard Member role. Initial Super Admin setup requires controlled operator verification via HIMILO_ADMIN_SETUP_KEY.",
            sortOrder = 4
        )
    )

    private fun defaultCmsPages(): List<CmsPageContent> = listOf(
        CmsPageContent(
            slug = "privacy_policy",
            title = "Privacy Policy",
            subtitle = "HIMILO GLOBAL · Transparent Data Handling",
            body = "HIMILO GLOBAL protects member data with strict local-first cryptographic storage. Passwords are hashed with salted PBKDF2-HMAC-SHA256 (120,000 iterations) and session tokens are encrypted via Android Keystore AES-256-GCM.\n\nNo personal data is transmitted to external servers while running in Local Device Vault mode. When Firebase or cloud services are provisioned in production, updated cloud privacy notices and deletion controls will apply.",
            updatedBy = "HIMILO GLOBAL Legal Draft",
            updatedAtMillis = 1795800000000L
        ),
        CmsPageContent(
            slug = "terms_of_service",
            title = "Terms of Service",
            subtitle = "HIMILO GLOBAL · Platform Usage Standards",
            body = "By creating a HIMILO ID or participating in the HIMILO GLOBAL platform, you agree to abide by community guidelines, refrain from unauthorized access attempts, and respect intellectual property.\n\nHIMILO ROLEPLAY is currently an upcoming pre-production project; feature specifications, target platforms, and timelines are subject to engineering validation prior to release.",
            updatedBy = "HIMILO GLOBAL Legal Draft",
            updatedAtMillis = 1795800000000L
        ),
        CmsPageContent(
            slug = "about_overview",
            title = "About HIMILO GLOBAL",
            subtitle = "Technology · Gaming · Software · Innovation",
            body = "Founded by DEVCABAAS, HIMILO GLOBAL builds original digital worlds and secure software infrastructure. Our initial flagship creative project is HIMILO ROLEPLAY alongside our native Android identity and CMS architecture.",
            updatedBy = "DEVCABAAS",
            updatedAtMillis = 1795800000000L
        )
    )

    private fun defaultMediaAssets(): List<MediaAssetRecord> = listOf(
        MediaAssetRecord(
            id = "media_hero_01",
            title = "HIMILO GLOBAL Corporate Crest Banner",
            gameId = "himilo_global",
            mediaType = "Studio Artwork",
            caption = "Official black, emerald green, and white corporate hero visual.",
            sourceUri = "drawable://img_himilo_hero",
            uploadedBy = "HIMILO GLOBAL",
            createdAtMillis = 1795800000000L
        ),
        MediaAssetRecord(
            id = "media_rp_01",
            title = "HIMILO ROLEPLAY — Mogadishu Skyline Concept",
            gameId = "himilo_roleplay",
            mediaType = "Pre-Production Concept Art",
            caption = "Somali-inspired modern 2026–2030 urban and coastal twilight concept artwork.",
            sourceUri = "drawable://img_himilo_roleplay",
            uploadedBy = "DEVCABAAS",
            createdAtMillis = 1795800000000L
        )
    )

    private fun CommunityPostEntity.toDomain() = CommunityPost(
        id = id,
        authorName = authorName,
        topic = runCatching { CommunityTopic.valueOf(topic) }.getOrDefault(CommunityTopic.GENERAL),
        title = title,
        message = message,
        likesCount = likesCount,
        createdAtMillis = createdAtMillis,
        isStudioNotice = isStudioNotice
    )

    private fun ContactInquiryEntity.toDomain() = ContactInquiry(
        id = id,
        senderName = senderName,
        senderEmail = senderEmail,
        topic = runCatching { ContactTopic.valueOf(topic) }.getOrDefault(ContactTopic.GENERAL),
        message = message,
        createdAtMillis = createdAtMillis
    )

    private fun GameProject.toEntity() = CmsGameEntity(
        id = id,
        title = title,
        tagline = tagline,
        genre = genre,
        category = category,
        engine = engine,
        status = status.name,
        targetPlatforms = targetPlatforms,
        environmentInspiration = environmentInspiration,
        summary = summary,
        requirementsSummary = requirementsSummary,
        downloadStatus = downloadStatus,
        mediaNote = mediaNote,
        keyFeaturesJoined = keyFeatures.joinToString("\n"),
        isFlagship = isFlagship,
        updatedAtMillis = updatedAtMillis
    )

    private fun CmsGameEntity.toDomain() = GameProject(
        id = id,
        title = title,
        tagline = tagline,
        genre = genre,
        category = category,
        engine = engine,
        status = runCatching { GameStatus.valueOf(status) }.getOrDefault(GameStatus.PLANNING_PRE_PRODUCTION),
        targetPlatforms = targetPlatforms,
        environmentInspiration = environmentInspiration,
        summary = summary,
        requirementsSummary = requirementsSummary,
        downloadStatus = downloadStatus,
        mediaNote = mediaNote,
        isFlagship = isFlagship,
        keyFeatures = keyFeaturesJoined.split("\n").filter { it.isNotBlank() },
        updatedAtMillis = updatedAtMillis
    )

    private fun NewsArticle.toEntity() = CmsAnnouncementEntity(
        id = id,
        title = title,
        kind = kind.name,
        category = category.name,
        publishedDateLabel = publishedDateLabel,
        statusBadge = statusBadge,
        author = author,
        summary = summary,
        bodyJoined = bodyParagraphs.joinToString("\n\n"),
        publishStatus = publishStatus.name,
        isAdminPlaceholder = isAdminPlaceholder,
        updatedAtMillis = updatedAtMillis
    )

    private fun CmsAnnouncementEntity.toDomain() = NewsArticle(
        id = id,
        title = title,
        kind = runCatching { AnnouncementKind.valueOf(kind) }.getOrDefault(AnnouncementKind.NEWS),
        category = runCatching { NewsCategory.valueOf(category) }.getOrDefault(NewsCategory.STUDIO),
        publishedDateLabel = publishedDateLabel,
        statusBadge = statusBadge,
        author = author,
        summary = summary,
        bodyParagraphs = bodyJoined.split("\n\n").filter { it.isNotBlank() },
        publishStatus = runCatching { PublishStatus.valueOf(publishStatus) }.getOrDefault(PublishStatus.PUBLISHED),
        isAdminPlaceholder = isAdminPlaceholder,
        updatedAtMillis = updatedAtMillis
    )

    private fun FaqItem.toEntity() = CmsFaqEntity(
        id = id,
        category = category,
        question = question,
        answer = answer,
        sortOrder = sortOrder,
        isPublished = isPublished,
        updatedAtMillis = updatedAtMillis
    )

    private fun CmsFaqEntity.toDomain() = FaqItem(
        id = id,
        category = category,
        question = question,
        answer = answer,
        sortOrder = sortOrder,
        isPublished = isPublished,
        updatedAtMillis = updatedAtMillis
    )

    private fun CmsPageContent.toEntity() = CmsPageEntity(
        slug = slug,
        title = title,
        subtitle = subtitle,
        body = body,
        updatedBy = updatedBy,
        updatedAtMillis = updatedAtMillis
    )

    private fun CmsPageEntity.toDomain() = CmsPageContent(
        slug = slug,
        title = title,
        subtitle = subtitle,
        body = body,
        updatedBy = updatedBy,
        updatedAtMillis = updatedAtMillis
    )

    private fun MediaAssetRecord.toEntity() = MediaAssetEntity(
        id = id,
        title = title,
        gameId = gameId,
        mediaType = mediaType,
        caption = caption,
        sourceUri = sourceUri,
        uploadedBy = uploadedBy,
        createdAtMillis = createdAtMillis
    )

    private fun MediaAssetEntity.toDomain() = MediaAssetRecord(
        id = id,
        title = title,
        gameId = gameId,
        mediaType = mediaType,
        caption = caption,
        sourceUri = sourceUri,
        uploadedBy = uploadedBy,
        createdAtMillis = createdAtMillis
    )

    private fun SupportTicketEntity.toDomain() = SupportTicket(
        id = id,
        userId = userId,
        senderName = senderName,
        senderEmail = senderEmail,
        topic = runCatching { ContactTopic.valueOf(topic) }.getOrDefault(ContactTopic.GENERAL),
        subject = subject,
        message = message,
        status = runCatching { SupportTicketStatus.valueOf(status) }.getOrDefault(SupportTicketStatus.OPEN),
        adminResponse = adminResponse,
        respondedBy = respondedBy,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )

    private fun AuditLogEntity.toDomain() = AuditLogEntry(
        id = id,
        actorUid = actorUid,
        actorEmail = actorEmail,
        actorRole = actorRole,
        action = action,
        targetType = targetType,
        targetId = targetId,
        details = details,
        createdAtMillis = createdAtMillis
    )

    private fun UserNotificationEntity.toDomain() = UserNotificationItem(
        id = id,
        userId = userId,
        title = title,
        message = message,
        category = category,
        isRead = isRead,
        createdAtMillis = createdAtMillis
    )
}
