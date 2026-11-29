package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.AuthResult
import com.example.domain.model.AuthSession
import com.example.domain.model.CommunityPost
import com.example.domain.model.FirebaseReadinessStatus
import com.example.domain.model.SupportTicket
import com.example.domain.model.UserNotificationItem
import com.example.domain.model.UserProfile
import com.example.domain.repository.AuthRepository
import com.example.domain.repository.PlatformRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DashboardUiState(
    val user: UserProfile? = null,
    val session: AuthSession? = null,
    val readinessStatus: FirebaseReadinessStatus,
    val darkModeOverride: Boolean? = null,
    val hasSuperAdmin: Boolean = false,
    val isSetupKeyConfigured: Boolean = false,
    val isFollowingRoleplay: Boolean = false,
    val notifications: List<UserNotificationItem> = emptyList(),
    val userTickets: List<SupportTicket> = emptyList(),
    val userPosts: List<CommunityPost> = emptyList(),
    val actionBannerError: String? = null,
    val actionBannerSuccess: String? = null,
    val isUpdatingAction: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModel(
    private val authRepository: AuthRepository,
    private val platformRepository: PlatformRepository? = null
) : ViewModel() {

    private val initialReadiness = authRepository.getFirebaseReadiness()
    private val actionState = MutableStateFlow(ActionState())

    private val notificationsFlow: Flow<List<UserNotificationItem>> =
        authRepository.observeCurrentUser().flatMapLatest { user ->
            if (user == null || platformRepository == null) {
                flowOf(emptyList())
            } else {
                platformRepository.observeUserNotifications(user.uid)
            }
        }

    private val ticketsFlow: Flow<List<SupportTicket>> =
        platformRepository?.observeSupportTickets() ?: flowOf(emptyList())

    private val postsFlow: Flow<List<CommunityPost>> =
        platformRepository?.observeCommunityPosts() ?: flowOf(emptyList())

    private val watchlistFlow: Flow<Boolean> =
        platformRepository?.observeRoleplayWatchlist() ?: flowOf(false)

    private val authBundleFlow = combine(
        authRepository.observeCurrentUser(),
        authRepository.currentSession,
        authRepository.darkModeOverride,
        authRepository.observeHasSuperAdmin()
    ) { user, session, darkOverride, hasSuperAdmin ->
        AuthBundle(user, session, darkOverride, hasSuperAdmin)
    }

    private val activityBundleFlow = combine(
        notificationsFlow,
        ticketsFlow,
        postsFlow,
        watchlistFlow
    ) { notifications, tickets, posts, watchlist ->
        ActivityBundle(notifications, tickets, posts, watchlist)
    }

    val uiState: StateFlow<DashboardUiState> = combine(
        authBundleFlow,
        activityBundleFlow,
        actionState
    ) { auth, activity, action ->
        val currentUser = auth.user
        val myTickets = if (currentUser == null) emptyList() else {
            activity.tickets.filter {
                it.userId == currentUser.uid || it.senderEmail.equals(currentUser.email, ignoreCase = true)
            }
        }
        val myPosts = if (currentUser == null) emptyList() else {
            activity.posts.filter { !it.isStudioNotice && it.authorName.equals(currentUser.fullName, ignoreCase = true) }
        }
        DashboardUiState(
            user = currentUser,
            session = auth.session,
            readinessStatus = initialReadiness,
            darkModeOverride = auth.darkOverride,
            hasSuperAdmin = auth.hasSuperAdmin,
            isSetupKeyConfigured = authRepository.isAdminSetupKeyConfigured(),
            isFollowingRoleplay = activity.watchlist,
            notifications = activity.notifications,
            userTickets = myTickets,
            userPosts = myPosts,
            actionBannerError = action.error,
            actionBannerSuccess = action.success,
            isUpdatingAction = action.loading
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState(
            readinessStatus = initialReadiness,
            isSetupKeyConfigured = authRepository.isAdminSetupKeyConfigured()
        )
    )

    fun setDarkModeOverride(isDark: Boolean?) {
        viewModelScope.launch {
            authRepository.setDarkModeOverride(isDark)
        }
    }

    fun updateAccountPreferences(notificationsEnabled: Boolean, gameHandle: String) {
        val uid = uiState.value.user?.uid ?: return
        viewModelScope.launch {
            actionState.update { it.copy(loading = true, error = null, success = null) }
            when (val res = authRepository.updateAccountPreferences(uid, notificationsEnabled, gameHandle)) {
                is AuthResult.Success -> actionState.update {
                    it.copy(loading = false, success = res.message)
                }
                is AuthResult.Error -> actionState.update {
                    it.copy(loading = false, error = res.message)
                }
            }
        }
    }

    fun requestEmailVerification() {
        val uid = uiState.value.user?.uid ?: return
        viewModelScope.launch {
            actionState.update { it.copy(loading = true, error = null, success = null) }
            when (val res = authRepository.requestEmailVerification(uid)) {
                is AuthResult.Success -> actionState.update {
                    it.copy(loading = false, success = res.message)
                }
                is AuthResult.Error -> actionState.update {
                    it.copy(loading = false, error = res.message)
                }
            }
        }
    }

    fun claimInitialSuperAdmin(setupKey: String, password: String) {
        val uid = uiState.value.user?.uid ?: return
        viewModelScope.launch {
            actionState.update { it.copy(loading = true, error = null, success = null) }
            when (val res = authRepository.claimInitialSuperAdmin(uid, setupKey, password)) {
                is AuthResult.Success -> actionState.update {
                    it.copy(loading = false, success = res.message)
                }
                is AuthResult.Error -> actionState.update {
                    it.copy(loading = false, error = res.message)
                }
            }
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            platformRepository?.markNotificationRead(id)
        }
    }

    fun clearBanners() {
        actionState.update { it.copy(error = null, success = null) }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            onLoggedOut()
        }
    }

    private data class ActionState(
        val loading: Boolean = false,
        val error: String? = null,
        val success: String? = null
    )

    private data class AuthBundle(
        val user: UserProfile?,
        val session: AuthSession?,
        val darkOverride: Boolean?,
        val hasSuperAdmin: Boolean
    )

    private data class ActivityBundle(
        val notifications: List<UserNotificationItem>,
        val tickets: List<SupportTicket>,
        val posts: List<CommunityPost>,
        val watchlist: Boolean
    )
}
