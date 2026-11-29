package com.example.domain.repository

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
import kotlinx.coroutines.flow.Flow

interface PlatformRepository {
    val companyProfile: CompanyProfile

    fun getGamesCatalog(): List<GameProject>

    fun getRoleplayMilestones(): List<RoleplayMilestone>

    fun getRoleplayFeatureSpecs(): List<RoleplayFeatureSpec>

    fun getNewsArticles(): List<NewsArticle>

    fun getSocialChannels(): List<SocialChannelPlaceholder>

    fun getCompanyServices(): List<CompanyService>

    fun getCorporateProducts(): List<CorporateProduct>

    fun getCareerTracks(): List<CareerTrack>

    fun getCommunityEvents(): List<CommunityEventItem>

    suspend fun ensureSeededPlatformData()

    fun observeRoleplayWatchlist(): Flow<Boolean>

    suspend fun setRoleplayWatchlist(enabled: Boolean)

    fun observeGames(): Flow<List<GameProject>>

    suspend fun upsertGame(actor: UserProfile, game: GameProject): Result<Unit>

    fun observeAnnouncements(includeDrafts: Boolean): Flow<List<NewsArticle>>

    suspend fun createOrUpdateAnnouncement(
        actor: UserProfile,
        id: String?,
        title: String,
        kind: AnnouncementKind,
        category: NewsCategory,
        summary: String,
        bodyText: String,
        publishStatus: PublishStatus
    ): Result<NewsArticle>

    suspend fun setAnnouncementPublishStatus(
        actor: UserProfile,
        articleId: String,
        publishStatus: PublishStatus
    ): Result<Unit>

    suspend fun deleteAnnouncement(actor: UserProfile, articleId: String): Result<Unit>

    fun observeFaqs(includeUnpublished: Boolean): Flow<List<FaqItem>>

    suspend fun upsertFaq(
        actor: UserProfile,
        id: String?,
        category: String,
        question: String,
        answer: String,
        isPublished: Boolean
    ): Result<Unit>

    suspend fun deleteFaq(actor: UserProfile, id: String): Result<Unit>

    fun observeCmsPages(): Flow<List<CmsPageContent>>

    suspend fun updateCmsPage(actor: UserProfile, page: CmsPageContent): Result<Unit>

    fun observeMediaAssets(): Flow<List<MediaAssetRecord>>

    suspend fun addMediaAsset(
        actor: UserProfile,
        title: String,
        gameId: String,
        mediaType: String,
        caption: String,
        sourceUri: String
    ): Result<MediaAssetRecord>

    suspend fun deleteMediaAsset(actor: UserProfile, id: String): Result<Unit>

    fun observeCommunityPosts(): Flow<List<CommunityPost>>

    suspend fun ensureSeededCommunityBoard()

    suspend fun addCommunityPost(
        authorName: String,
        topic: CommunityTopic,
        title: String,
        message: String
    ): Result<CommunityPost>

    suspend fun upvoteCommunityPost(postId: String)

    suspend fun deleteCommunityPost(postId: String)

    suspend fun moderateDeleteCommunityPost(actor: UserProfile, postId: String): Result<Unit>

    fun observeContactInquiries(): Flow<List<ContactInquiry>>

    suspend fun saveContactInquiry(
        senderName: String,
        senderEmail: String,
        topic: ContactTopic,
        message: String
    ): Result<ContactInquiry>

    fun observeSupportTickets(): Flow<List<SupportTicket>>

    suspend fun submitSupportTicket(
        userId: String?,
        senderName: String,
        senderEmail: String,
        topic: ContactTopic,
        subject: String,
        message: String,
        honeypotField: String = "",
        recentSubmissionMillis: Long? = null
    ): Result<SupportTicket>

    suspend fun respondToSupportTicket(
        actor: UserProfile,
        ticketId: String,
        newStatus: SupportTicketStatus,
        response: String
    ): Result<Unit>

    fun observeAuditLogs(actorRole: com.example.domain.model.UserRole): Flow<List<AuditLogEntry>>

    fun observeUserNotifications(userId: String): Flow<List<UserNotificationItem>>

    suspend fun markNotificationRead(notificationId: String)
}
