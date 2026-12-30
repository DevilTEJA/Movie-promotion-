package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CineSutraRepository
import com.example.data.local.AuditLogEntity
import com.example.data.local.EventEntity
import com.example.data.local.MembershipPlanEntity
import com.example.data.local.MovieEntity
import com.example.data.local.MovieUpdateEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.ProjectSupportEntity
import com.example.data.local.PromoCampaignEntity
import com.example.data.local.SubscriptionEntity
import com.example.data.local.SupportTicketEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.UserProfileEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CineSutraUiState(
    val isReady: Boolean = false,
    val userProfile: UserProfileEntity? = null,
    val movies: List<MovieEntity> = emptyList(),
    val movieUpdates: List<MovieUpdateEntity> = emptyList(),
    val plans: List<MembershipPlanEntity> = emptyList(),
    val subscriptions: List<SubscriptionEntity> = emptyList(),
    val events: List<EventEntity> = emptyList(),
    val supportOffers: List<ProjectSupportEntity> = emptyList(),
    val campaigns: List<PromoCampaignEntity> = emptyList(),
    val transactions: List<TransactionEntity> = emptyList(),
    val notifications: List<NotificationEntity> = emptyList(),
    val tickets: List<SupportTicketEntity> = emptyList(),
    val auditLogs: List<AuditLogEntity> = emptyList(),
    val searchQuery: String = "",
    val selectedLanguage: String = "All",
    val selectedGenre: String = "All",
    val selectedStatus: String = "All",
    val selectedSupportFilter: String = "ALL",
    val showComparisonTable: Boolean = false,
    val authError: String? = null,
    val showAdminLoginScreen: Boolean = false,
) {
    val activePlan: MembershipPlanEntity?
        get() = plans.firstOrNull { it.id == userProfile?.activePlanId } ?: plans.firstOrNull()

    val activeSubscription: SubscriptionEntity?
        get() = subscriptions.firstOrNull { it.status == "ACTIVE" }

    val approvedMovies: List<MovieEntity>
        get() = movies.filter { it.approvalStatus == "APPROVED" }

    val unreadNotificationCount: Int
        get() = notifications.count { !it.isRead }

    val filteredExploreMovies: List<MovieEntity>
        get() = approvedMovies.filter { movie ->
            val matchesQuery = searchQuery.isBlank() ||
                movie.title.contains(searchQuery, ignoreCase = true) ||
                movie.director.contains(searchQuery, ignoreCase = true) ||
                movie.language.contains(searchQuery, ignoreCase = true) ||
                movie.genre.contains(searchQuery, ignoreCase = true)
            val matchesLang = selectedLanguage == "All" || movie.language.equals(selectedLanguage, ignoreCase = true)
            val matchesGenre = selectedGenre == "All" || movie.genre.contains(selectedGenre, ignoreCase = true)
            val matchesStatus = selectedStatus == "All" || movie.releaseStatus.equals(selectedStatus, ignoreCase = true)
            matchesQuery && matchesLang && matchesGenre && matchesStatus
        }

    val filteredSupportOffers: List<ProjectSupportEntity>
        get() = if (selectedSupportFilter == "ALL") {
            supportOffers
        } else {
            supportOffers.filter { it.category == selectedSupportFilter }
        }
}

private data class FilterState(
    val searchQuery: String = "",
    val selectedLanguage: String = "All",
    val selectedGenre: String = "All",
    val selectedStatus: String = "All",
    val selectedSupportFilter: String = "ALL",
    val showComparisonTable: Boolean = false,
    val authError: String? = null,
    val showAdminLoginScreen: Boolean = false,
)

class CineSutraViewModel(
    private val repository: CineSutraRepository,
) : ViewModel() {

    private val filters = MutableStateFlow(FilterState())
    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage = _toastMessage.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.seedIfEmpty()
        }
    }

    private val coreStreamsA = combine(
        repository.userProfile,
        repository.movies,
        repository.movieUpdates,
        repository.plans,
        repository.subscriptions,
    ) { profile, movies, updates, plans, subs ->
        TupleA(profile, movies, updates, plans, subs)
    }

    private val coreStreamsB = combine(
        repository.events,
        repository.supportOffers,
        repository.campaigns,
        repository.transactions,
        repository.notifications,
    ) { events, offers, campaigns, txs, notifs ->
        TupleB(events, offers, campaigns, txs, notifs)
    }

    private val coreStreamsC = combine(
        repository.tickets,
        repository.auditLogs,
        filters,
    ) { tickets, audits, filterState ->
        Triple(tickets, audits, filterState)
    }

    val uiState: StateFlow<CineSutraUiState> = combine(
        coreStreamsA,
        coreStreamsB,
        coreStreamsC,
    ) { a, b, c ->
        CineSutraUiState(
            isReady = a.plans.isNotEmpty(),
            userProfile = a.profile,
            movies = a.movies,
            movieUpdates = a.updates,
            plans = a.plans,
            subscriptions = a.subs,
            events = b.events,
            supportOffers = b.offers,
            campaigns = b.campaigns,
            transactions = b.txs,
            notifications = b.notifs,
            tickets = c.first,
            auditLogs = c.second,
            searchQuery = c.third.searchQuery,
            selectedLanguage = c.third.selectedLanguage,
            selectedGenre = c.third.selectedGenre,
            selectedStatus = c.third.selectedStatus,
            selectedSupportFilter = c.third.selectedSupportFilter,
            showComparisonTable = c.third.showComparisonTable,
            authError = c.third.authError,
            showAdminLoginScreen = c.third.showAdminLoginScreen,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CineSutraUiState(),
    )

    fun setSearchQuery(query: String) {
        filters.value = filters.value.copy(searchQuery = query)
    }

    fun setLanguageFilter(language: String) {
        filters.value = filters.value.copy(selectedLanguage = language)
    }

    fun setGenreFilter(genre: String) {
        filters.value = filters.value.copy(selectedGenre = genre)
    }

    fun setStatusFilter(status: String) {
        filters.value = filters.value.copy(selectedStatus = status)
    }

    fun clearExploreFilters() {
        filters.value = filters.value.copy(
            searchQuery = "",
            selectedLanguage = "All",
            selectedGenre = "All",
            selectedStatus = "All",
        )
    }

    fun setSupportFilter(category: String) {
        filters.value = filters.value.copy(selectedSupportFilter = category)
    }

    fun toggleComparisonTable() {
        filters.value = filters.value.copy(showComparisonTable = !filters.value.showComparisonTable)
    }

    fun toggleSaveMovie(movie: MovieEntity) = viewModelScope.launch {
        repository.toggleSaveMovie(movie)
        _toastMessage.emit(if (!movie.isSaved) "Saved '${movie.title}' to watchlist" else "Removed from saved movies")
    }

    fun clearAuthError() {
        filters.value = filters.value.copy(authError = null)
    }

    fun openAdminLogin(open: Boolean) {
        filters.value = filters.value.copy(showAdminLoginScreen = open, authError = null)
    }

    fun updateProfile(
        name: String,
        email: String,
        mobile: String,
        city: String,
        languages: List<String>,
    ) = viewModelScope.launch {
        repository.updateProfile(name, email, mobile, city, languages)
        _toastMessage.emit("Profile saved")
    }

    fun updateNotificationPrefs(
        releases: Boolean,
        events: Boolean,
        payments: Boolean,
        updates: Boolean,
    ) = viewModelScope.launch {
        repository.updateNotificationPrefs(releases, events, payments, updates)
        _toastMessage.emit("Notification preferences updated")
    }

    fun signInWithPassword(identifier: String, password: String, adminOnly: Boolean = false) = viewModelScope.launch {
        repository.signInWithPassword(identifier, password, adminOnly)
            .onSuccess {
                filters.value = filters.value.copy(authError = null, showAdminLoginScreen = false)
                _toastMessage.emit(
                    if (it.activeRole == "ADMIN") "Admin session verified" else "Signed in as ${it.name}"
                )
            }
            .onFailure {
                filters.value = filters.value.copy(authError = it.message ?: "Sign-in failed")
            }
    }

    fun signUpAccount(
        name: String,
        email: String,
        mobile: String,
        city: String,
        password: String,
        role: String,
        studioName: String,
    ) = viewModelScope.launch {
        repository.signUpAccount(name, email, mobile, city, password, role, studioName)
            .onSuccess {
                filters.value = filters.value.copy(authError = null, showAdminLoginScreen = false)
                _toastMessage.emit("Account created! Welcome, ${it.name}")
            }
            .onFailure {
                filters.value = filters.value.copy(authError = it.message ?: "Unable to create account")
            }
    }

    fun signInDemoOtp(contact: String, otpCode: String) = viewModelScope.launch {
        repository.signInDemoOtp(contact, otpCode)
            .onSuccess {
                filters.value = filters.value.copy(authError = null, showAdminLoginScreen = false)
                _toastMessage.emit("Verified via Demo OTP")
            }
            .onFailure {
                filters.value = filters.value.copy(authError = it.message ?: "OTP verification failed")
            }
    }

    fun signOut() = viewModelScope.launch {
        repository.signOut()
        filters.value = filters.value.copy(authError = null, showAdminLoginScreen = false)
        _toastMessage.emit("Signed out safely")
    }

    fun purchaseMembership(plan: MembershipPlanEntity, method: String, onDone: (TransactionEntity) -> Unit) =
        viewModelScope.launch {
            repository.purchaseMembershipDemo(plan, method)
                .onSuccess {
                    _toastMessage.emit("${plan.name} activated (Demo Mode)")
                    onDone(it)
                }
                .onFailure { _toastMessage.emit(it.message ?: "Unable to complete checkout") }
        }

    fun toggleEventBooking(event: EventEntity) = viewModelScope.launch {
        repository.toggleEventBooking(event)
        _toastMessage.emit(if (!event.isBooked) "RSVP request sent for ${event.title}" else "RSVP cancelled")
    }

    fun pledgeSupport(offer: ProjectSupportEntity, amountInr: Int, method: String, onDone: (TransactionEntity) -> Unit) =
        viewModelScope.launch {
            repository.pledgeProjectSupportDemo(offer, amountInr, method)
                .onSuccess {
                    _toastMessage.emit("Demo support invoice ${it.invoiceNo} generated")
                    onDone(it)
                }
                .onFailure { _toastMessage.emit(it.message ?: "Action restricted") }
        }

    fun createProducerProject(
        title: String,
        language: String,
        genre: String,
        director: String,
        company: String,
        synopsis: String,
        budgetCrores: Double,
    ) = viewModelScope.launch {
        repository.createProducerProject(title, language, genre, director, company, synopsis, budgetCrores)
        _toastMessage.emit("Submitted '$title' for admin approval")
    }

    fun createPromoCampaign(
        movie: MovieEntity,
        title: String,
        type: String,
        budgetInr: Long,
        audience: String,
    ) = viewModelScope.launch {
        repository.createPromoCampaign(movie, title, type, budgetInr, audience)
        _toastMessage.emit("Campaign '$title' submitted for approval")
    }

    fun publishMovieUpdate(movie: MovieEntity, title: String, body: String) = viewModelScope.launch {
        repository.publishMovieUpdate(movie, title, body)
        _toastMessage.emit("Production update published")
    }

    fun updateMovieApproval(movieId: String, title: String, status: String) = viewModelScope.launch {
        repository.setMovieApproval(movieId, title, status)
        _toastMessage.emit("$title marked $status")
    }

    fun updateCampaignStatus(campaignId: String, title: String, status: String) = viewModelScope.launch {
        repository.setCampaignStatus(campaignId, title, status)
        _toastMessage.emit("Campaign marked $status")
    }

    fun updatePlan(plan: MembershipPlanEntity) = viewModelScope.launch {
        repository.updatePlanByAdmin(plan)
        _toastMessage.emit("${plan.name} plan updated live")
    }

    fun requestRefund(tx: TransactionEntity) = viewModelScope.launch {
        repository.requestRefund(tx)
        _toastMessage.emit("Refund request logged for ${tx.invoiceNo}")
    }

    fun markAllNotificationsRead() = viewModelScope.launch {
        repository.markAllNotificationsRead()
    }

    fun submitTicket(subject: String, category: String, message: String) = viewModelScope.launch {
        repository.submitSupportTicket(subject, category, message)
        _toastMessage.emit("Support ticket submitted")
    }

    private data class TupleA(
        val profile: UserProfileEntity?,
        val movies: List<MovieEntity>,
        val updates: List<MovieUpdateEntity>,
        val plans: List<MembershipPlanEntity>,
        val subs: List<SubscriptionEntity>,
    )

    private data class TupleB(
        val events: List<EventEntity>,
        val offers: List<ProjectSupportEntity>,
        val campaigns: List<PromoCampaignEntity>,
        val txs: List<TransactionEntity>,
        val notifs: List<NotificationEntity>,
    )

    class Factory(private val repository: CineSutraRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CineSutraViewModel(repository) as T
        }
    }
}
