package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.AnnouncementKind
import com.example.domain.model.AuditLogEntry
import com.example.domain.model.AuthResult
import com.example.domain.model.CmsPageContent
import com.example.domain.model.CommunityPost
import com.example.domain.model.FaqItem
import com.example.domain.model.FirebaseReadinessStatus
import com.example.domain.model.GameProject
import com.example.domain.model.MediaAssetRecord
import com.example.domain.model.NewsArticle
import com.example.domain.model.NewsCategory
import com.example.domain.model.PublishStatus
import com.example.domain.model.SupportTicket
import com.example.domain.model.SupportTicketStatus
import com.example.domain.model.UserProfile
import com.example.domain.model.UserRole
import com.example.domain.repository.AuthRepository
import com.example.domain.repository.PlatformRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AdminSection(val label: String) {
    OVERVIEW("Overview"),
    USERS("Users & Roles"),
    GAMES("Games"),
    NEWS("News & Blog CMS"),
    COMMUNITY("Community"),
    MEDIA("Media"),
    SUPPORT("Support"),
    PAGES_FAQ("Pages & FAQs"),
    AUDIT("Security & Audit"),
    SYSTEM("System Settings")
}

data class AdminUiState(
    val currentUser: UserProfile? = null,
    val selectedSection: AdminSection = AdminSection.OVERVIEW,
    val users: List<UserProfile> = emptyList(),
    val games: List<GameProject> = emptyList(),
    val announcements: List<NewsArticle> = emptyList(),
    val communityPosts: List<CommunityPost> = emptyList(),
    val mediaAssets: List<MediaAssetRecord> = emptyList(),
    val supportTickets: List<SupportTicket> = emptyList(),
    val cmsPages: List<CmsPageContent> = emptyList(),
    val faqs: List<FaqItem> = emptyList(),
    val auditLogs: List<AuditLogEntry> = emptyList(),
    val hasSuperAdmin: Boolean = false,
    val isSetupKeyConfigured: Boolean = false,
    val readinessStatus: FirebaseReadinessStatus,
    val statusError: String? = null,
    val statusSuccess: String? = null,
    val isBusy: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class AdminViewModel(
    private val authRepository: AuthRepository,
    private val platformRepository: PlatformRepository
) : ViewModel() {

    private val initialReadiness = authRepository.getFirebaseReadiness()
    private val controlState = MutableStateFlow(ControlState())

    private val usersFlow = authRepository.observeCurrentUser().flatMapLatest { actor ->
        if (actor != null && actor.role.canManageUsersAndRoles) {
            authRepository.observeAllUsers(actor.role)
        } else {
            flowOf(emptyList())
        }
    }

    private val auditFlow = authRepository.observeCurrentUser().flatMapLatest { actor ->
        if (actor != null && actor.role.canViewSecurityAuditLogs) {
            platformRepository.observeAuditLogs(actor.role)
        } else {
            flowOf(emptyList())
        }
    }

    private val coreDataFlow = combine(
        authRepository.observeCurrentUser(),
        authRepository.observeHasSuperAdmin(),
        usersFlow,
        auditFlow
    ) { user, hasSuperAdmin, users, audits ->
        CoreBundle(user, hasSuperAdmin, users, audits)
    }

    private val cmsDataFlow = combine(
        platformRepository.observeGames(),
        platformRepository.observeAnnouncements(includeDrafts = true),
        platformRepository.observeCommunityPosts(),
        platformRepository.observeMediaAssets(),
        platformRepository.observeSupportTickets(),
        platformRepository.observeCmsPages(),
        platformRepository.observeFaqs(includeUnpublished = true)
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        CmsBundle(
            games = arr[0] as List<GameProject>,
            announcements = arr[1] as List<NewsArticle>,
            posts = arr[2] as List<CommunityPost>,
            media = arr[3] as List<MediaAssetRecord>,
            tickets = arr[4] as List<SupportTicket>,
            pages = arr[5] as List<CmsPageContent>,
            faqs = arr[6] as List<FaqItem>
        )
    }

    val uiState: StateFlow<AdminUiState> = combine(
        coreDataFlow,
        cmsDataFlow,
        controlState
    ) { core, cms, ctrl ->
        AdminUiState(
            currentUser = core.user,
            selectedSection = ctrl.section,
            users = core.users,
            games = cms.games,
            announcements = cms.announcements,
            communityPosts = cms.posts,
            mediaAssets = cms.media,
            supportTickets = cms.tickets,
            cmsPages = cms.pages,
            faqs = cms.faqs,
            auditLogs = core.audits,
            hasSuperAdmin = core.hasSuperAdmin,
            isSetupKeyConfigured = authRepository.isAdminSetupKeyConfigured(),
            readinessStatus = initialReadiness,
            statusError = ctrl.error,
            statusSuccess = ctrl.success,
            isBusy = ctrl.busy
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AdminUiState(
            readinessStatus = initialReadiness,
            isSetupKeyConfigured = authRepository.isAdminSetupKeyConfigured()
        )
    )

    fun selectSection(section: AdminSection) {
        controlState.update { it.copy(section = section, error = null, success = null) }
    }

    fun clearStatus() {
        controlState.update { it.copy(error = null, success = null) }
    }

    fun updateUserRole(targetUid: String, newRole: UserRole) {
        val actor = uiState.value.currentUser ?: return
        viewModelScope.launch {
            controlState.update { it.copy(busy = true, error = null, success = null) }
            when (val res = authRepository.updateUserRole(actor, targetUid, newRole)) {
                is AuthResult.Success -> controlState.update { it.copy(busy = false, success = res.message) }
                is AuthResult.Error -> controlState.update { it.copy(busy = false, error = res.message) }
            }
        }
    }

    fun setUserSuspended(targetUid: String, suspended: Boolean) {
        val actor = uiState.value.currentUser ?: return
        viewModelScope.launch {
            controlState.update { it.copy(busy = true, error = null, success = null) }
            when (val res = authRepository.setUserSuspended(actor, targetUid, suspended)) {
                is AuthResult.Success -> controlState.update { it.copy(busy = false, success = res.message) }
                is AuthResult.Error -> controlState.update { it.copy(busy = false, error = res.message) }
            }
        }
    }

    fun saveAnnouncement(
        id: String?,
        title: String,
        kind: AnnouncementKind,
        category: NewsCategory,
        summary: String,
        bodyText: String,
        publishStatus: PublishStatus
    ) {
        val actor = uiState.value.currentUser ?: return
        viewModelScope.launch {
            controlState.update { it.copy(busy = true, error = null, success = null) }
            val result = platformRepository.createOrUpdateAnnouncement(
                actor, id, title, kind, category, summary, bodyText, publishStatus
            )
            handleUnitOrItemResult(result, "Announcement saved (${publishStatus.label}).")
        }
    }

    fun togglePublishAnnouncement(articleId: String, publish: Boolean) {
        val actor = uiState.value.currentUser ?: return
        viewModelScope.launch {
            controlState.update { it.copy(busy = true, error = null, success = null) }
            val targetStatus = if (publish) PublishStatus.PUBLISHED else PublishStatus.DRAFT
            val result = platformRepository.setAnnouncementPublishStatus(actor, articleId, targetStatus)
            handleUnitOrItemResult(result, "Updated status to ${targetStatus.label}.")
        }
    }

    fun deleteAnnouncement(articleId: String) {
        val actor = uiState.value.currentUser ?: return
        viewModelScope.launch {
            controlState.update { it.copy(busy = true, error = null, success = null) }
            handleUnitOrItemResult(platformRepository.deleteAnnouncement(actor, articleId), "Announcement deleted.")
        }
    }

    fun updateGame(game: GameProject) {
        val actor = uiState.value.currentUser ?: return
        viewModelScope.launch {
            controlState.update { it.copy(busy = true, error = null, success = null) }
            handleUnitOrItemResult(platformRepository.upsertGame(actor, game), "Game entry updated.")
        }
    }

    fun moderateDeletePost(postId: String) {
        val actor = uiState.value.currentUser ?: return
        viewModelScope.launch {
            controlState.update { it.copy(busy = true, error = null, success = null) }
            handleUnitOrItemResult(platformRepository.moderateDeleteCommunityPost(actor, postId), "Post removed by moderator.")
        }
    }

    fun addMediaAsset(title: String, gameId: String, mediaType: String, caption: String, sourceUri: String) {
        val actor = uiState.value.currentUser ?: return
        viewModelScope.launch {
            controlState.update { it.copy(busy = true, error = null, success = null) }
            handleUnitOrItemResult(
                platformRepository.addMediaAsset(actor, title, gameId, mediaType, caption, sourceUri),
                "Media item saved to library."
            )
        }
    }

    fun deleteMediaAsset(id: String) {
        val actor = uiState.value.currentUser ?: return
        viewModelScope.launch {
            controlState.update { it.copy(busy = true, error = null, success = null) }
            handleUnitOrItemResult(platformRepository.deleteMediaAsset(actor, id), "Media item deleted.")
        }
    }

    fun respondToTicket(ticketId: String, status: SupportTicketStatus, response: String) {
        val actor = uiState.value.currentUser ?: return
        viewModelScope.launch {
            controlState.update { it.copy(busy = true, error = null, success = null) }
            handleUnitOrItemResult(
                platformRepository.respondToSupportTicket(actor, ticketId, status, response),
                "Ticket $ticketId updated."
            )
        }
    }

    fun saveFaq(id: String?, category: String, question: String, answer: String, isPublished: Boolean) {
        val actor = uiState.value.currentUser ?: return
        viewModelScope.launch {
            controlState.update { it.copy(busy = true, error = null, success = null) }
            handleUnitOrItemResult(
                platformRepository.upsertFaq(actor, id, category, question, answer, isPublished),
                "FAQ saved."
            )
        }
    }

    fun deleteFaq(id: String) {
        val actor = uiState.value.currentUser ?: return
        viewModelScope.launch {
            controlState.update { it.copy(busy = true, error = null, success = null) }
            handleUnitOrItemResult(platformRepository.deleteFaq(actor, id), "FAQ deleted.")
        }
    }

    fun saveCmsPage(page: CmsPageContent) {
        val actor = uiState.value.currentUser ?: return
        viewModelScope.launch {
            controlState.update { it.copy(busy = true, error = null, success = null) }
            handleUnitOrItemResult(platformRepository.updateCmsPage(actor, page), "Website page updated.")
        }
    }

    private fun <T> handleUnitOrItemResult(result: Result<T>, successMessage: String) {
        result.fold(
            onSuccess = { controlState.update { it.copy(busy = false, success = successMessage) } },
            onFailure = { err ->
                controlState.update {
                    it.copy(busy = false, error = err.message ?: "Operation failed.")
                }
            }
        )
    }

    private data class ControlState(
        val section: AdminSection = AdminSection.OVERVIEW,
        val busy: Boolean = false,
        val error: String? = null,
        val success: String? = null
    )

    private data class CoreBundle(
        val user: UserProfile?,
        val hasSuperAdmin: Boolean,
        val users: List<UserProfile>,
        val audits: List<AuditLogEntry>
    )

    private data class CmsBundle(
        val games: List<GameProject>,
        val announcements: List<NewsArticle>,
        val posts: List<CommunityPost>,
        val media: List<MediaAssetRecord>,
        val tickets: List<SupportTicket>,
        val pages: List<CmsPageContent>,
        val faqs: List<FaqItem>
    )
}
