package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CineSutraDao {

    // Movies
    @Query("SELECT * FROM movie_projects ORDER BY isFeatured DESC, createdAt DESC")
    fun observeMovies(): Flow<List<MovieEntity>>

    @Query("SELECT COUNT(*) FROM movie_projects")
    suspend fun countMovies(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovies(items: List<MovieEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMovie(item: MovieEntity)

    @Query("UPDATE movie_projects SET isSaved = :saved WHERE id = :movieId")
    suspend fun setMovieSaved(movieId: String, saved: Boolean)

    @Query("UPDATE movie_projects SET approvalStatus = :status WHERE id = :movieId")
    suspend fun updateMovieApproval(movieId: String, status: String)

    // Movie Updates
    @Query("SELECT * FROM movie_updates ORDER BY id DESC")
    fun observeMovieUpdates(): Flow<List<MovieUpdateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovieUpdates(items: List<MovieUpdateEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMovieUpdate(item: MovieUpdateEntity)

    // Membership Plans
    @Query("SELECT * FROM membership_plans ORDER BY tierLevel ASC")
    fun observePlans(): Flow<List<MembershipPlanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlans(items: List<MembershipPlanEntity>)

    @Update
    suspend fun updatePlan(plan: MembershipPlanEntity)

    // Subscriptions
    @Query("SELECT * FROM subscriptions ORDER BY startedAt DESC")
    fun observeSubscriptions(): Flow<List<SubscriptionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubscription(sub: SubscriptionEntity)

    @Query("UPDATE subscriptions SET status = 'EXPIRED' WHERE status = 'ACTIVE' AND id != :exceptId")
    suspend fun deactivateOldSubscriptions(exceptId: String)

    // Events
    @Query("SELECT * FROM events ORDER BY minTierLevel ASC, id ASC")
    fun observeEvents(): Flow<List<EventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(items: List<EventEntity>)

    @Query("UPDATE events SET isBooked = :booked, seatsBooked = seatsBooked + :delta WHERE id = :eventId")
    suspend fun updateEventBooking(eventId: String, booked: Boolean, delta: Int)

    // Project Support & Funding Offers
    @Query("SELECT * FROM project_support_offers ORDER BY isRestrictedMode ASC, category ASC")
    fun observeSupportOffers(): Flow<List<ProjectSupportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupportOffers(items: List<ProjectSupportEntity>)

    @Query("UPDATE project_support_offers SET raisedInr = raisedInr + :delta WHERE id = :offerId")
    suspend fun incrementSupportRaised(offerId: String, delta: Long)

    // Promotional Campaigns
    @Query("SELECT * FROM promotional_campaigns ORDER BY id DESC")
    fun observeCampaigns(): Flow<List<PromoCampaignEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampaigns(items: List<PromoCampaignEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCampaign(item: PromoCampaignEntity)

    @Query("UPDATE promotional_campaigns SET status = :status WHERE id = :campaignId")
    suspend fun updateCampaignStatus(campaignId: String, status: String)

    // Transactions
    @Query("SELECT * FROM payment_transactions ORDER BY createdAt DESC")
    fun observeTransactions(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(items: List<TransactionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransaction(tx: TransactionEntity)

    @Query("UPDATE payment_transactions SET status = :status WHERE id = :txId")
    suspend fun updateTransactionStatus(txId: String, status: String)

    // Notifications
    @Query("SELECT * FROM notifications ORDER BY isRead ASC, id DESC")
    fun observeNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(items: List<NotificationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotification(item: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllNotificationsRead()

    // Support Tickets
    @Query("SELECT * FROM support_tickets ORDER BY createdAt DESC")
    fun observeTickets(): Flow<List<SupportTicketEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTicket(ticket: SupportTicketEntity)

    // Audit Logs
    @Query("SELECT * FROM audit_logs ORDER BY createdAt DESC")
    fun observeAuditLogs(): Flow<List<AuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLogs(items: List<AuditLogEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAuditLog(log: AuditLogEntity)

    // User Profile
    @Query("SELECT * FROM user_profiles LIMIT 1")
    fun observeUserProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles LIMIT 1")
    suspend fun getUserProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserProfile(profile: UserProfileEntity)

    // Auth Accounts
    @Query("SELECT * FROM auth_accounts WHERE LOWER(email) = LOWER(:identifier) OR REPLACE(mobile, ' ', '') = REPLACE(:identifier, ' ', '') LIMIT 1")
    suspend fun findAccountByIdentifier(identifier: String): AuthAccountEntity?

    @Query("SELECT COUNT(*) FROM auth_accounts")
    suspend fun countAccounts(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccounts(accounts: List<AuthAccountEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAccount(account: AuthAccountEntity)

    @Query("UPDATE auth_accounts SET name = :name, email = :email, mobile = :mobile, city = :city, preferredLanguagesPipe = :langs WHERE id = :id")
    suspend fun updateAccountProfile(id: String, name: String, email: String, mobile: String, city: String, langs: String)

    @Query("UPDATE auth_accounts SET activePlanId = :planId WHERE id = :id")
    suspend fun updateAccountPlan(id: String, planId: String)
}

