package com.example.data

import com.example.data.local.AuditLogEntity
import com.example.data.local.AuthAccountEntity
import com.example.data.local.CineSutraDao
import com.example.data.local.DemoSeedData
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
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import kotlin.math.roundToInt

class CineSutraRepository(
    private val dao: CineSutraDao,
) {
    val movies: Flow<List<MovieEntity>> = dao.observeMovies()
    val movieUpdates: Flow<List<MovieUpdateEntity>> = dao.observeMovieUpdates()
    val plans: Flow<List<MembershipPlanEntity>> = dao.observePlans()
    val subscriptions: Flow<List<SubscriptionEntity>> = dao.observeSubscriptions()
    val events: Flow<List<EventEntity>> = dao.observeEvents()
    val supportOffers: Flow<List<ProjectSupportEntity>> = dao.observeSupportOffers()
    val campaigns: Flow<List<PromoCampaignEntity>> = dao.observeCampaigns()
    val transactions: Flow<List<TransactionEntity>> = dao.observeTransactions()
    val notifications: Flow<List<NotificationEntity>> = dao.observeNotifications()
    val tickets: Flow<List<SupportTicketEntity>> = dao.observeTickets()
    val auditLogs: Flow<List<AuditLogEntity>> = dao.observeAuditLogs()
    val userProfile: Flow<UserProfileEntity?> = dao.observeUserProfile()

    suspend fun seedIfEmpty() {
        if (dao.countMovies() == 0) {
            dao.insertAccounts(DemoSeedData.demoAccounts)
            dao.upsertUserProfile(DemoSeedData.userProfile)
            dao.insertPlans(DemoSeedData.plans)
            dao.upsertSubscription(DemoSeedData.initialSubscription)
            dao.insertMovies(DemoSeedData.movies)
            dao.insertMovieUpdates(DemoSeedData.movieUpdates)
            dao.insertEvents(DemoSeedData.events)
            dao.insertSupportOffers(DemoSeedData.supportOffers)
            dao.insertCampaigns(DemoSeedData.campaigns)
            dao.insertTransactions(DemoSeedData.transactions)
            dao.insertNotifications(DemoSeedData.notifications)
            dao.insertAuditLogs(DemoSeedData.auditLogs)
        } else if (dao.countAccounts() == 0) {
            dao.insertAccounts(DemoSeedData.demoAccounts)
        }
    }

    suspend fun toggleSaveMovie(movie: MovieEntity) {
        dao.setMovieSaved(movie.id, !movie.isSaved)
    }

    suspend fun updateProfile(
        name: String,
        email: String,
        mobile: String,
        city: String,
        preferredLanguages: List<String>,
    ) {
        val current = dao.getUserProfileOnce() ?: return
        val langs = preferredLanguages.joinToString("|").ifEmpty { "Telugu|Hindi" }
        val updatedName = name.trim().ifEmpty { current.name }
        val updatedEmail = email.trim().ifEmpty { current.email }
        val updatedMobile = mobile.trim().ifEmpty { current.mobile }
        val updatedCity = city.trim().ifEmpty { current.city }
        dao.upsertUserProfile(
            current.copy(
                name = updatedName,
                email = updatedEmail,
                mobile = updatedMobile,
                city = updatedCity,
                preferredLanguagesPipe = langs,
            )
        )
        dao.updateAccountProfile(current.id, updatedName, updatedEmail, updatedMobile, updatedCity, langs)
        logAudit(current.activeRole, "Updated profile preferences", current.id)
    }

    suspend fun updateNotificationPrefs(
        releases: Boolean,
        events: Boolean,
        payments: Boolean,
        updates: Boolean,
    ) {
        val current = dao.getUserProfileOnce() ?: return
        dao.upsertUserProfile(
            current.copy(
                notifReleases = releases,
                notifEvents = events,
                notifPayments = payments,
                notifUpdates = updates,
            )
        )
    }

    suspend fun signInWithPassword(
        identifier: String,
        password: String,
        adminOnly: Boolean,
    ): Result<UserProfileEntity> {
        val cleaned = identifier.trim()
        if (cleaned.isEmpty() || password.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter your email/mobile and password."))
        }
        val account = dao.findAccountByIdentifier(cleaned)
            ?: return Result.failure(IllegalArgumentException("No account found for '$cleaned'."))

        if (!PasswordHasher.verify(password, account.salt, account.passwordHash)) {
            logAudit("AUTH_SECURITY", "Failed password attempt for ${account.email}", account.id)
            return Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
        }
        if (adminOnly && account.role != "ADMIN") {
            logAudit("AUTH_SECURITY", "Blocked non-admin login attempt at Admin portal", account.email)
            return Result.failure(IllegalArgumentException("Access denied. This portal is restricted to Admin accounts."))
        }
        if (!adminOnly && account.role == "ADMIN") {
            return Result.failure(IllegalArgumentException("Please sign in using the dedicated Admin Staff Sign In portal."))
        }

        val profile = account.toSignedInProfile()
        dao.upsertUserProfile(profile)
        logAudit(account.role, "Authenticated via password (${if (adminOnly) "Admin Portal" else "Standard Portal"})", account.id)
        pushNotification(
            title = if (adminOnly) "Admin Session Started" else "Welcome back, ${account.name}",
            message = "Signed in as ${account.role.lowercase().replaceFirstChar { it.uppercase() }}.",
            category = "Account",
        )
        return Result.success(profile)
    }

    suspend fun signUpAccount(
        name: String,
        email: String,
        mobile: String,
        city: String,
        password: String,
        role: String,
        studioName: String,
    ): Result<UserProfileEntity> {
        val safeRole = if (role == "PRODUCER") "PRODUCER" else "MEMBER" // Public signup never grants ADMIN
        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase()
        val cleanMobile = mobile.trim().replace(" ", "")
        val cleanCity = city.trim().ifEmpty { "Hyderabad" }

        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("Please enter your full name."))
        }
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        if (cleanMobile.length < 10) {
            return Result.failure(IllegalArgumentException("Please enter a valid 10-digit mobile number."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        if (dao.findAccountByIdentifier(cleanEmail) != null) {
            return Result.failure(IllegalArgumentException("An account with this email already exists. Please sign in."))
        }

        val salt = PasswordHasher.generateSalt()
        val hash = PasswordHasher.hash(password, salt)
        val prefix = if (safeRole == "PRODUCER") "CS-PRD-2026" else "CS-IND-2026"
        val account = AuthAccountEntity(
            id = "usr_${UUID.randomUUID().toString().take(8)}",
            name = cleanName,
            email = cleanEmail,
            mobile = cleanMobile,
            city = cleanCity,
            studioName = studioName.trim(),
            role = safeRole,
            salt = salt,
            passwordHash = hash,
            activePlanId = "plan_basic",
            memberCardCode = "$prefix-${(10000..99999).random()}",
            preferredLanguagesPipe = "Telugu|Hindi",
        )
        dao.insertAccount(account)

        val profile = account.toSignedInProfile()
        dao.upsertUserProfile(profile)
        logAudit(safeRole, "Registered new ${safeRole.lowercase()} account ($cleanEmail)", account.id)
        pushNotification(
            title = "Welcome to CineSutra, $cleanName",
            message = "Your ${safeRole.lowercase()} account and card ${account.memberCardCode} are ready.",
            category = "Account",
        )
        return Result.success(profile)
    }

    suspend fun signInDemoOtp(contact: String, otpCode: String): Result<UserProfileEntity> {
        val cleaned = contact.trim()
        if (cleaned.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter your registered email or mobile number."))
        }
        if (otpCode.length != 6) {
            return Result.failure(IllegalArgumentException("Enter a valid 6-digit demo OTP."))
        }
        val existing = dao.findAccountByIdentifier(cleaned)
        if (existing != null) {
            if (existing.role == "ADMIN") {
                return Result.failure(IllegalArgumentException("Admin accounts cannot sign in with demo OTP. Use Admin Staff Sign In."))
            }
            val profile = existing.toSignedInProfile()
            dao.upsertUserProfile(profile)
            logAudit(existing.role, "Authenticated via Demo OTP", existing.id)
            return Result.success(profile)
        }
        return Result.failure(
            IllegalArgumentException("No account found for '$cleaned'. Use Sign Up to register first.")
        )
    }

    suspend fun signOut() {
        val current = dao.getUserProfileOnce() ?: return
        logAudit(current.activeRole, "Signed out of ${current.activeRole} session", current.id)
        dao.upsertUserProfile(current.copy(isSignedIn = false))
    }

    private fun AuthAccountEntity.toSignedInProfile() = UserProfileEntity(
        id = id,
        name = name,
        email = email,
        mobile = mobile,
        city = city,
        preferredLanguagesPipe = preferredLanguagesPipe,
        activeRole = role,
        activePlanId = activePlanId,
        memberCardCode = memberCardCode,
        notifReleases = true,
        notifEvents = true,
        notifPayments = true,
        notifUpdates = true,
        isSignedIn = true,
        consentAccepted = true,
    )

    suspend fun purchaseMembershipDemo(
        plan: MembershipPlanEntity,
        paymentMethod: String,
    ): Result<TransactionEntity> {
        if (!plan.isAvailable) {
            return Result.failure(IllegalStateException("This plan is currently paused by administration."))
        }
        val current = dao.getUserProfileOnce() ?: DemoSeedData.userProfile
        val now = System.currentTimeMillis()
        val gstInr = (plan.priceInr * plan.gstPercent / 100.0).roundToInt()
        val totalInr = plan.priceInr + gstInr
        val idempotencyKey = "idem_${plan.id}_${now / 60_000}"
        val shortCode = UUID.randomUUID().toString().take(6).uppercase()
        val invoiceNo = "INV/CS/2026-27/$shortCode"
        val cardCode = current.memberCardCode.ifBlank { "CS-IND-2026-${(10000..99999).random()}" }

        val subId = "sub_${UUID.randomUUID().toString().take(8)}"
        dao.deactivateOldSubscriptions(subId)
        dao.upsertSubscription(
            SubscriptionEntity(
                id = subId,
                userId = current.id,
                planId = plan.id,
                planName = plan.name,
                baseAmountInr = plan.priceInr,
                gstAmountInr = gstInr,
                totalAmountInr = totalInr,
                status = "ACTIVE",
                membershipCardCode = cardCode,
                startedAt = now,
                expiresAt = now + plan.durationDays * 86_400_000L,
                paymentRef = "DEMO-$shortCode",
                invoiceNumber = invoiceNo,
            )
        )
        dao.upsertUserProfile(current.copy(activePlanId = plan.id, memberCardCode = cardCode))
        dao.updateAccountPlan(current.id, plan.id)

        val tx = TransactionEntity(
            id = "tx_${UUID.randomUUID().toString().take(8)}",
            userId = current.id,
            accountLedger = "MEMBERSHIP",
            title = "${plan.name} Annual Membership",
            baseAmountInr = plan.priceInr,
            gstInr = gstInr,
            totalAmountInr = totalInr,
            method = "$paymentMethod (Demo Mode)",
            status = "VERIFIED_DEMO",
            invoiceNo = invoiceNo,
            idempotencyKey = idempotencyKey,
            createdAt = now,
        )
        dao.upsertTransaction(tx)
        pushNotification(
            title = "${plan.name} Membership Activated",
            message = "Demo verification succeeded. Invoice $invoiceNo saved under Membership Ledger.",
            category = "Payment",
        )
        logAudit("SYSTEM_BILLING", "Verified demo membership order for ${plan.name} (₹$totalInr incl. GST)", invoiceNo)
        return Result.success(tx)
    }

    suspend fun toggleEventBooking(event: EventEntity) {
        val next = !event.isBooked
        dao.updateEventBooking(event.id, next, if (next) 1 else -1)
        pushNotification(
            title = if (next) "Event RSVP Requested" else "Event RSVP Cancelled",
            message = "${event.title} · ${event.city}. Subject to final confirmation pass.",
            category = "Event",
        )
    }

    suspend fun pledgeProjectSupportDemo(
        offer: ProjectSupportEntity,
        amountInr: Int,
        method: String,
    ): Result<TransactionEntity> {
        if (offer.isRestrictedMode || offer.category == "REGULATED_FINANCING") {
            return Result.failure(
                IllegalStateException("Restricted Financing module is locked. No public investment payments permitted.")
            )
        }
        val current = dao.getUserProfileOnce() ?: DemoSeedData.userProfile
        val now = System.currentTimeMillis()
        val shortCode = UUID.randomUUID().toString().take(6).uppercase()
        val prefix = when (offer.category) {
            "DONATION" -> "DON"
            "REWARD" -> "RWD"
            "SPONSORSHIP" -> "SPN"
            else -> "SUP"
        }
        val invoiceNo = "$prefix/CS/2026-27/$shortCode"
        val gst = if (offer.category == "SPONSORSHIP") (amountInr * 0.18).roundToInt() else 0
        val total = amountInr + gst

        dao.incrementSupportRaised(offer.id, amountInr.toLong())
        val tx = TransactionEntity(
            id = "tx_${UUID.randomUUID().toString().take(8)}",
            userId = current.id,
            accountLedger = offer.category,
            title = "${offer.category.lowercase().replaceFirstChar { it.uppercase() }}: ${offer.title}",
            baseAmountInr = amountInr,
            gstInr = gst,
            totalAmountInr = total,
            method = "$method (Demo Mode)",
            status = "VERIFIED_DEMO",
            invoiceNo = invoiceNo,
            idempotencyKey = "idem_${offer.id}_${now / 60_000}",
            createdAt = now,
        )
        dao.upsertTransaction(tx)
        pushNotification(
            title = "Demo Support Logged ($prefix)",
            message = "Separate ledger invoice $invoiceNo recorded for ${offer.title}.",
            category = "Support",
        )
        logAudit("SYSTEM_BILLING", "Recorded segregated demo ${offer.category} ledger entry ₹$total", invoiceNo)
        return Result.success(tx)
    }

    suspend fun createProducerProject(
        title: String,
        language: String,
        genre: String,
        director: String,
        productionCompany: String,
        synopsis: String,
        budgetCrores: Double,
    ) {
        val current = dao.getUserProfileOnce() ?: DemoSeedData.userProfile
        val id = "mov_${UUID.randomUUID().toString().take(6)}"
        val posterKey = when (language) {
            "Malayalam", "Kannada" -> "monsoon_echoes"
            "Hindi" -> "imperial_ashes"
            else -> "deccan_noir"
        }
        dao.upsertMovie(
            MovieEntity(
                id = id,
                title = title.trim(),
                tagline = "Submitted through the verified Producer Portal.",
                language = language,
                genre = genre,
                releaseStatus = "In Production",
                approvalStatus = "SUBMITTED",
                releaseWindow = "2027 Slate",
                runtimeMinutes = 135,
                director = director.trim().ifEmpty { current.name },
                directorBio = "Registered filmmaker profile under verification.",
                producer = current.name,
                productionCompany = productionCompany.trim().ifEmpty { "Independent Studio" },
                synopsis = synopsis.trim().ifEmpty { "Official project synopsis submitted for editorial approval." },
                posterKey = posterKey,
                heroKey = posterKey,
                moodHex = "#1E1B24",
                trailerTitle = "Pitch Reel (Uploaded Draft)",
                trailerDuration = "01:20",
                budgetCrores = budgetCrores.coerceAtLeast(0.5),
                milestoneNote = "Awaiting admin verification and document sign-off.",
                exclusiveTierName = "Silver & above",
                btsNote = "Pre-production stills queued for publication.",
                castSummary = "Cast announcement scheduled post-approval",
                crewSummary = "Producer: ${current.name}",
                isFeatured = false,
                isTrending = false,
                isSaved = false,
            )
        )
        pushNotification(
            title = "Project Submitted for Review",
            message = "$title is now in SUBMITTED state awaiting admin clearance.",
            category = "Project",
        )
        logAudit("PRODUCER", "Submitted new movie project '$title' for admin review", id)
    }

    suspend fun createPromoCampaign(
        movie: MovieEntity,
        title: String,
        campaignType: String,
        budgetInr: Long,
        targetAudience: String,
    ) {
        val id = "cmp_${UUID.randomUUID().toString().take(6)}"
        dao.upsertCampaign(
            PromoCampaignEntity(
                id = id,
                movieId = movie.id,
                movieTitle = movie.title,
                title = title.trim(),
                campaignType = campaignType,
                description = "Scheduled promotional campaign submitted via CineSutra Producer Portal.",
                targetAudience = targetAudience.trim().ifEmpty { "${movie.language} cinema enthusiasts across India" },
                budgetInr = budgetInr.coerceAtLeast(50_000L),
                startDate = "Next Month",
                endDate = "+21 Days",
                status = "PENDING_APPROVAL",
                reachCount = 0L,
                engagementPercent = 0.0,
            )
        )
        logAudit("PRODUCER", "Created promo campaign '$title' for ${movie.title}", id)
        pushNotification(
            title = "Campaign Submitted",
            message = "$title ($campaignType) awaits admin approval.",
            category = "Campaign",
        )
    }

    suspend fun publishMovieUpdate(movie: MovieEntity, title: String, body: String) {
        val id = "upd_${UUID.randomUUID().toString().take(6)}"
        dao.upsertMovieUpdate(
            MovieUpdateEntity(
                id = id,
                movieId = movie.id,
                title = title.trim(),
                body = body.trim(),
                category = "Production Update",
                dateLabel = "Just now",
            )
        )
        logAudit("PRODUCER", "Published production update for ${movie.title}", id)
    }

    suspend fun setMovieApproval(movieId: String, title: String, status: String) {
        dao.updateMovieApproval(movieId, status)
        logAudit("SUPER_ADMIN", "Updated approval status of '$title' to $status", movieId)
        pushNotification(
            title = "Project Status: $status",
            message = "$title status updated by CineSutra administration.",
            category = "Project",
        )
    }

    suspend fun setCampaignStatus(campaignId: String, title: String, status: String) {
        dao.updateCampaignStatus(campaignId, status)
        logAudit("SUPER_ADMIN", "Set campaign '$title' status to $status", campaignId)
    }

    suspend fun updatePlanByAdmin(plan: MembershipPlanEntity) {
        dao.updatePlan(plan)
        logAudit(
            "SUPER_ADMIN",
            "Edited plan ${plan.name}: ₹${plan.priceInr}, available=${plan.isAvailable}, cap=${plan.maxMembers}",
            plan.id,
        )
    }

    suspend fun requestRefund(tx: TransactionEntity) {
        dao.updateTransactionStatus(tx.id, "REFUND_REQUESTED")
        logAudit("MEMBER", "Requested refund review for ${tx.invoiceNo}", tx.id)
        pushNotification(
            title = "Refund Request Logged",
            message = "Reference ${tx.invoiceNo} is queued for billing verification.",
            category = "Refund",
        )
    }

    suspend fun markAllNotificationsRead() {
        dao.markAllNotificationsRead()
    }

    suspend fun submitSupportTicket(subject: String, category: String, message: String) {
        val id = "tkt_${UUID.randomUUID().toString().take(6).uppercase()}"
        dao.upsertTicket(
            SupportTicketEntity(
                id = id,
                subject = subject.trim(),
                category = category,
                message = message.trim(),
                status = "OPEN",
                createdAt = System.currentTimeMillis(),
            )
        )
        logAudit("MEMBER", "Opened grievance/support ticket $id ($category)", id)
        pushNotification(
            title = "Support Ticket Received",
            message = "Ticket $id logged with our Grievance Redressal desk.",
            category = "Support",
        )
    }

    private suspend fun pushNotification(title: String, message: String, category: String) {
        dao.upsertNotification(
            NotificationEntity(
                id = "ntf_${System.currentTimeMillis()}",
                title = title,
                message = message,
                category = category,
                timeLabel = "Just now",
                isRead = false,
            )
        )
    }

    private suspend fun logAudit(actorRole: String, action: String, entityRef: String) {
        dao.upsertAuditLog(
            AuditLogEntity(
                id = "aud_${System.currentTimeMillis()}_${(10..99).random()}",
                actorRole = actorRole,
                action = action,
                entityRef = entityRef,
                createdAt = System.currentTimeMillis(),
            )
        )
    }
}
