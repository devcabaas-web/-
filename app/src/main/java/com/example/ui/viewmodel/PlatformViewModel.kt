package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.AnnouncementKind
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
import com.example.domain.model.RoleplayFeatureSpec
import com.example.domain.model.RoleplayMilestone
import com.example.domain.model.SocialChannelPlaceholder
import com.example.domain.model.SupportTicket
import com.example.domain.model.UserProfile
import com.example.domain.repository.AuthRepository
import com.example.domain.repository.PlatformRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class GameLibraryFilter(val label: String) {
    ALL("All"),
    UPCOMING("Upcoming"),
    RELEASED("Released")
}

data class PlatformUiState(
    val company: CompanyProfile = CompanyProfile(),
    val currentUser: UserProfile? = null,
    val darkModeOverride: Boolean? = null,
    val games: List<GameProject> = emptyList(),
    val gameFilter: GameLibraryFilter = GameLibraryFilter.ALL,
    val gameCategoryFilter: String = "All",
    val roleplayMilestones: List<RoleplayMilestone> = emptyList(),
    val roleplayFeatureSpecs: List<RoleplayFeatureSpec> = emptyList(),
    val isFollowingRoleplay: Boolean = false,
    val services: List<CompanyService> = emptyList(),
    val products: List<CorporateProduct> = emptyList(),
    val careers: List<CareerTrack> = emptyList(),
    val communityEvents: List<CommunityEventItem> = emptyList(),
    val selectedNewsCategory: NewsCategory = NewsCategory.ALL,
    val allNews: List<NewsArticle> = emptyList(),
    val selectedNewsArticle: NewsArticle? = null,
    val faqs: List<FaqItem> = emptyList(),
    val cmsPages: List<CmsPageContent> = emptyList(),
    val mediaAssets: List<MediaAssetRecord> = emptyList(),
    val socialChannels: List<SocialChannelPlaceholder> = emptyList(),
    val selectedCommunityTopic: CommunityTopic = CommunityTopic.ALL,
    val communityPosts: List<CommunityPost> = emptyList(),
    val postTitleInput: String = "",
    val postMessageInput: String = "",
    val postTopicInput: CommunityTopic = CommunityTopic.ROLEPLAY_IDEAS,
    val postError: String? = null,
    val postSuccessMessage: String? = null,
    val isSubmittingPost: Boolean = false,
    val contactNameInput: String = "",
    val contactEmailInput: String = "",
    val contactTopicInput: ContactTopic = ContactTopic.GENERAL,
    val contactSubjectInput: String = "",
    val contactMessageInput: String = "",
    val contactHoneypotInput: String = "",
    val contactError: String? = null,
    val contactSuccessInquiry: ContactInquiry? = null,
    val ticketSuccess: SupportTicket? = null,
    val isSavingContact: Boolean = false,
    val savedInquiries: List<ContactInquiry> = emptyList(),
    val supportTickets: List<SupportTicket> = emptyList()
) {
    val filteredGames: List<GameProject>
        get() = games.filter { game ->
            val statusMatches = when (gameFilter) {
                GameLibraryFilter.ALL -> true
                GameLibraryFilter.UPCOMING -> game.status != GameStatus.RELEASED
                GameLibraryFilter.RELEASED -> game.status == GameStatus.RELEASED
            }
            val categoryMatches = gameCategoryFilter == "All" || game.category == gameCategoryFilter
            statusMatches && categoryMatches
        }

    val newsEntries: List<NewsArticle>
        get() = allNews.filter { it.kind == AnnouncementKind.NEWS }

    val devBlogEntries: List<NewsArticle>
        get() = allNews.filter { it.kind == AnnouncementKind.DEV_BLOG }

    val filteredNews: List<NewsArticle>
        get() = if (selectedNewsCategory == NewsCategory.ALL) {
            allNews
        } else {
            allNews.filter { it.category == selectedNewsCategory }
        }

    val filteredCommunityPosts: List<CommunityPost>
        get() = if (selectedCommunityTopic == CommunityTopic.ALL) {
            communityPosts
        } else {
            communityPosts.filter { it.topic == selectedCommunityTopic }
        }
}

private data class PlatformFormState(
    val gameFilter: GameLibraryFilter = GameLibraryFilter.ALL,
    val gameCategoryFilter: String = "All",
    val selectedNewsCategory: NewsCategory = NewsCategory.ALL,
    val selectedNewsArticle: NewsArticle? = null,
    val selectedCommunityTopic: CommunityTopic = CommunityTopic.ALL,
    val postTitleInput: String = "",
    val postMessageInput: String = "",
    val postTopicInput: CommunityTopic = CommunityTopic.ROLEPLAY_IDEAS,
    val postError: String? = null,
    val postSuccessMessage: String? = null,
    val isSubmittingPost: Boolean = false,
    val contactNameInput: String = "",
    val contactEmailInput: String = "",
    val contactTopicInput: ContactTopic = ContactTopic.GENERAL,
    val contactSubjectInput: String = "",
    val contactMessageInput: String = "",
    val contactHoneypotInput: String = "",
    val contactError: String? = null,
    val contactSuccessInquiry: ContactInquiry? = null,
    val ticketSuccess: SupportTicket? = null,
    val lastTicketSubmitMillis: Long? = null,
    val isSavingContact: Boolean = false
)

class PlatformViewModel(
    private val authRepository: AuthRepository,
    private val platformRepository: PlatformRepository
) : ViewModel() {

    private val formState = MutableStateFlow(PlatformFormState())
    private var prefilledContactForUid: String? = null

    private val company = platformRepository.companyProfile
    private val milestones = platformRepository.getRoleplayMilestones()
    private val featureSpecs = platformRepository.getRoleplayFeatureSpecs()
    private val socialChannels = platformRepository.getSocialChannels()
    private val services = platformRepository.getCompanyServices()
    private val products = platformRepository.getCorporateProducts()
    private val careers = platformRepository.getCareerTracks()
    private val communityEvents = platformRepository.getCommunityEvents()

    init {
        viewModelScope.launch {
            platformRepository.ensureSeededPlatformData()
        }
    }

    private val userAndCommunityFlow = combine(
        authRepository.observeCurrentUser(),
        authRepository.darkModeOverride,
        platformRepository.observeRoleplayWatchlist(),
        platformRepository.observeCommunityPosts(),
        platformRepository.observeContactInquiries()
    ) { user, darkMode, isFollowing, posts, inquiries ->
        if (user != null && prefilledContactForUid != user.uid) {
            prefilledContactForUid = user.uid
            formState.update { current ->
                current.copy(
                    contactNameInput = current.contactNameInput.ifBlank { user.fullName },
                    contactEmailInput = current.contactEmailInput.ifBlank { user.email }
                )
            }
        }
        UserBundle(user, darkMode, isFollowing, posts, inquiries)
    }

    private val cmsFlow = combine(
        platformRepository.observeGames(),
        platformRepository.observeAnnouncements(includeDrafts = false),
        platformRepository.observeFaqs(includeUnpublished = false),
        platformRepository.observeCmsPages(),
        platformRepository.observeMediaAssets(),
        platformRepository.observeSupportTickets()
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        CmsBundle(
            games = arr[0] as List<GameProject>,
            announcements = arr[1] as List<NewsArticle>,
            faqs = arr[2] as List<FaqItem>,
            pages = arr[3] as List<CmsPageContent>,
            media = arr[4] as List<MediaAssetRecord>,
            tickets = arr[5] as List<SupportTicket>
        )
    }

    val uiState: StateFlow<PlatformUiState> = combine(
        userAndCommunityFlow,
        cmsFlow,
        formState
    ) { persisted, cms, form ->
        PlatformUiState(
            company = company,
            currentUser = persisted.user,
            darkModeOverride = persisted.darkMode,
            games = cms.games,
            gameFilter = form.gameFilter,
            gameCategoryFilter = form.gameCategoryFilter,
            roleplayMilestones = milestones,
            roleplayFeatureSpecs = featureSpecs,
            isFollowingRoleplay = persisted.isFollowing,
            services = services,
            products = products,
            careers = careers,
            communityEvents = communityEvents,
            selectedNewsCategory = form.selectedNewsCategory,
            allNews = cms.announcements,
            selectedNewsArticle = form.selectedNewsArticle,
            faqs = cms.faqs,
            cmsPages = cms.pages,
            mediaAssets = cms.media,
            socialChannels = socialChannels,
            selectedCommunityTopic = form.selectedCommunityTopic,
            communityPosts = persisted.posts,
            postTitleInput = form.postTitleInput,
            postMessageInput = form.postMessageInput,
            postTopicInput = form.postTopicInput,
            postError = form.postError,
            postSuccessMessage = form.postSuccessMessage,
            isSubmittingPost = form.isSubmittingPost,
            contactNameInput = form.contactNameInput,
            contactEmailInput = form.contactEmailInput,
            contactTopicInput = form.contactTopicInput,
            contactSubjectInput = form.contactSubjectInput,
            contactMessageInput = form.contactMessageInput,
            contactHoneypotInput = form.contactHoneypotInput,
            contactError = form.contactError,
            contactSuccessInquiry = form.contactSuccessInquiry,
            ticketSuccess = form.ticketSuccess,
            isSavingContact = form.isSavingContact,
            savedInquiries = persisted.inquiries,
            supportTickets = cms.tickets
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PlatformUiState(
            company = company,
            games = platformRepository.getGamesCatalog(),
            roleplayMilestones = milestones,
            roleplayFeatureSpecs = featureSpecs,
            services = services,
            products = products,
            careers = careers,
            communityEvents = communityEvents,
            allNews = platformRepository.getNewsArticles(),
            socialChannels = socialChannels
        )
    )

    fun setDarkModeOverride(isDark: Boolean?) {
        viewModelScope.launch {
            authRepository.setDarkModeOverride(isDark)
        }
    }

    fun selectGameFilter(filter: GameLibraryFilter) {
        formState.update { it.copy(gameFilter = filter) }
    }

    fun selectGameCategory(category: String) {
        formState.update { it.copy(gameCategoryFilter = category) }
    }

    fun toggleRoleplayWatchlist() {
        viewModelScope.launch {
            val current = platformRepository.observeRoleplayWatchlist().first()
            platformRepository.setRoleplayWatchlist(!current)
        }
    }

    fun selectNewsCategory(category: NewsCategory) {
        formState.update { it.copy(selectedNewsCategory = category) }
    }

    fun openNewsArticle(article: NewsArticle?) {
        formState.update { it.copy(selectedNewsArticle = article) }
    }

    fun selectCommunityTopic(topic: CommunityTopic) {
        formState.update { it.copy(selectedCommunityTopic = topic) }
    }

    fun onPostTopicChanged(topic: CommunityTopic) {
        formState.update { it.copy(postTopicInput = topic, postError = null, postSuccessMessage = null) }
    }

    fun onPostTitleChanged(value: String) {
        formState.update { it.copy(postTitleInput = value, postError = null, postSuccessMessage = null) }
    }

    fun onPostMessageChanged(value: String) {
        formState.update { it.copy(postMessageInput = value, postError = null, postSuccessMessage = null) }
    }

    fun submitCommunityPost() {
        val snapshot = formState.value
        val author = uiState.value.currentUser?.fullName ?: "Guest Member"
        viewModelScope.launch {
            formState.update { it.copy(isSubmittingPost = true, postError = null, postSuccessMessage = null) }
            val result = platformRepository.addCommunityPost(
                authorName = author,
                topic = snapshot.postTopicInput,
                title = snapshot.postTitleInput,
                message = snapshot.postMessageInput
            )
            result.fold(
                onSuccess = {
                    formState.update {
                        it.copy(
                            postTitleInput = "",
                            postMessageInput = "",
                            isSubmittingPost = false,
                            postError = null,
                            postSuccessMessage = "Posted to your local device Community Board."
                        )
                    }
                },
                onFailure = { error ->
                    formState.update {
                        it.copy(
                            isSubmittingPost = false,
                            postError = error.message ?: "Unable to publish post."
                        )
                    }
                }
            )
        }
    }

    fun upvoteCommunityPost(postId: String) {
        viewModelScope.launch {
            platformRepository.upvoteCommunityPost(postId)
        }
    }

    fun deleteCommunityPost(postId: String) {
        viewModelScope.launch {
            platformRepository.deleteCommunityPost(postId)
        }
    }

    fun onContactNameChanged(value: String) {
        formState.update {
            it.copy(contactNameInput = value, contactError = null, contactSuccessInquiry = null, ticketSuccess = null)
        }
    }

    fun onContactEmailChanged(value: String) {
        formState.update {
            it.copy(contactEmailInput = value, contactError = null, contactSuccessInquiry = null, ticketSuccess = null)
        }
    }

    fun onContactTopicChanged(topic: ContactTopic) {
        formState.update {
            it.copy(contactTopicInput = topic, contactError = null, contactSuccessInquiry = null, ticketSuccess = null)
        }
    }

    fun onContactSubjectChanged(value: String) {
        formState.update {
            it.copy(contactSubjectInput = value, contactError = null, contactSuccessInquiry = null, ticketSuccess = null)
        }
    }

    fun onContactMessageChanged(value: String) {
        formState.update {
            it.copy(contactMessageInput = value, contactError = null, contactSuccessInquiry = null, ticketSuccess = null)
        }
    }

    fun onContactHoneypotChanged(value: String) {
        formState.update { it.copy(contactHoneypotInput = value) }
    }

    fun submitContactInquiry() {
        val snapshot = formState.value
        viewModelScope.launch {
            formState.update {
                it.copy(isSavingContact = true, contactError = null, contactSuccessInquiry = null, ticketSuccess = null)
            }
            val result = platformRepository.saveContactInquiry(
                senderName = snapshot.contactNameInput,
                senderEmail = snapshot.contactEmailInput,
                topic = snapshot.contactTopicInput,
                message = snapshot.contactMessageInput
            )
            result.fold(
                onSuccess = { saved ->
                    formState.update {
                        it.copy(
                            contactMessageInput = "",
                            isSavingContact = false,
                            contactError = null,
                            contactSuccessInquiry = saved
                        )
                    }
                },
                onFailure = { error ->
                    formState.update {
                        it.copy(
                            isSavingContact = false,
                            contactError = error.message ?: "Please check your inquiry details."
                        )
                    }
                }
            )
        }
    }

    fun submitSupportTicket() {
        val snapshot = formState.value
        val activeUserId = uiState.value.currentUser?.uid
        viewModelScope.launch {
            formState.update {
                it.copy(isSavingContact = true, contactError = null, contactSuccessInquiry = null, ticketSuccess = null)
            }
            val result = platformRepository.submitSupportTicket(
                userId = activeUserId,
                senderName = snapshot.contactNameInput,
                senderEmail = snapshot.contactEmailInput,
                topic = snapshot.contactTopicInput,
                subject = snapshot.contactSubjectInput,
                message = snapshot.contactMessageInput,
                honeypotField = snapshot.contactHoneypotInput,
                recentSubmissionMillis = snapshot.lastTicketSubmitMillis
            )
            result.fold(
                onSuccess = { ticket ->
                    formState.update {
                        it.copy(
                            contactSubjectInput = "",
                            contactMessageInput = "",
                            isSavingContact = false,
                            contactError = null,
                            ticketSuccess = ticket,
                            lastTicketSubmitMillis = ticket.createdAtMillis
                        )
                    }
                },
                onFailure = { error ->
                    formState.update {
                        it.copy(
                            isSavingContact = false,
                            contactError = error.message ?: "Please review your support ticket fields."
                        )
                    }
                }
            )
        }
    }

    private data class UserBundle(
        val user: UserProfile?,
        val darkMode: Boolean?,
        val isFollowing: Boolean,
        val posts: List<CommunityPost>,
        val inquiries: List<ContactInquiry>
    )

    private data class CmsBundle(
        val games: List<GameProject>,
        val announcements: List<NewsArticle>,
        val faqs: List<FaqItem>,
        val pages: List<CmsPageContent>,
        val media: List<MediaAssetRecord>,
        val tickets: List<SupportTicket>
    )
}
