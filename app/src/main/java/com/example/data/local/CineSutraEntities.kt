package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movie_projects")
data class MovieEntity(
    @PrimaryKey val id: String,
    val title: String,
    val tagline: String,
    val language: String,
    val genre: String,
    val releaseStatus: String,
    val approvalStatus: String, // DRAFT, SUBMITTED, UNDER_REVIEW, APPROVED, REJECTED, SUSPENDED
    val releaseWindow: String,
    val runtimeMinutes: Int,
    val director: String,
    val directorBio: String,
    val producer: String,
    val productionCompany: String,
    val synopsis: String,
    val posterKey: String,
    val heroKey: String,
    val moodHex: String,
    val trailerTitle: String,
    val trailerDuration: String,
    val budgetCrores: Double,
    val milestoneNote: String,
    val exclusiveTierName: String,
    val btsNote: String,
    val castSummary: String,
    val crewSummary: String,
    val isFeatured: Boolean = false,
    val isTrending: Boolean = false,
    val isSaved: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "movie_updates")
data class MovieUpdateEntity(
    @PrimaryKey val id: String,
    val movieId: String,
    val title: String,
    val body: String,
    val category: String,
    val dateLabel: String,
)

@Entity(tableName = "membership_plans")
data class MembershipPlanEntity(
    @PrimaryKey val id: String,
    val name: String,
    val priceInr: Int,
    val durationDays: Int,
    val gstPercent: Int,
    val tierLevel: Int,
    val maxMembers: Int,
    val isAvailable: Boolean,
    val badge: String,
    val summary: String,
    val benefitsPipe: String,
    val exclusionsPipe: String,
    val termsNote: String,
)

@Entity(tableName = "subscriptions")
data class SubscriptionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val planId: String,
    val planName: String,
    val baseAmountInr: Int,
    val gstAmountInr: Int,
    val totalAmountInr: Int,
    val status: String, // ACTIVE, EXPIRED, CANCELLED
    val membershipCardCode: String,
    val startedAt: Long,
    val expiresAt: Long,
    val paymentRef: String,
    val invoiceNumber: String,
)

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey val id: String,
    val movieId: String,
    val title: String,
    val city: String,
    val venue: String,
    val dateLabel: String,
    val category: String,
    val minTierLevel: Int,
    val seatsTotal: Int,
    val seatsBooked: Int,
    val isBooked: Boolean = false,
    val availabilityNote: String,
)

@Entity(tableName = "project_support_offers")
data class ProjectSupportEntity(
    @PrimaryKey val id: String,
    val movieId: String,
    val title: String,
    val category: String, // DONATION, REWARD, SPONSORSHIP, REGULATED_FINANCING
    val targetInr: Long,
    val raisedInr: Long,
    val producerName: String,
    val companyName: String,
    val projectTimeline: String,
    val milestoneStatus: String,
    val documentStatus: String,
    val legalApprovalStatus: String,
    val documentVersion: String,
    val detailsText: String,
    val deliverablesText: String,
    val riskDisclaimer: String,
    val isRestrictedMode: Boolean = false,
)

@Entity(tableName = "promotional_campaigns")
data class PromoCampaignEntity(
    @PrimaryKey val id: String,
    val movieId: String,
    val movieTitle: String,
    val title: String,
    val campaignType: String,
    val description: String,
    val targetAudience: String,
    val budgetInr: Long,
    val startDate: String,
    val endDate: String,
    val status: String, // DRAFT, PENDING_APPROVAL, ACTIVE, PAUSED, COMPLETED
    val reachCount: Long,
    val engagementPercent: Double,
)

@Entity(tableName = "payment_transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val accountLedger: String, // MEMBERSHIP, REWARD, SPONSORSHIP, PROMOTION
    val title: String,
    val baseAmountInr: Int,
    val gstInr: Int,
    val totalAmountInr: Int,
    val method: String,
    val status: String, // VERIFIED_DEMO, REFUND_REQUESTED, FAILED
    val invoiceNo: String,
    val idempotencyKey: String,
    val createdAt: Long,
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val message: String,
    val category: String,
    val timeLabel: String,
    val isRead: Boolean = false,
)

@Entity(tableName = "support_tickets")
data class SupportTicketEntity(
    @PrimaryKey val id: String,
    val subject: String,
    val category: String,
    val message: String,
    val status: String,
    val createdAt: Long,
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey val id: String,
    val actorRole: String,
    val action: String,
    val entityRef: String,
    val createdAt: Long,
)

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val mobile: String,
    val city: String,
    val preferredLanguagesPipe: String,
    val activeRole: String, // MEMBER, PRODUCER, ADMIN
    val activePlanId: String,
    val memberCardCode: String,
    val notifReleases: Boolean = true,
    val notifEvents: Boolean = true,
    val notifPayments: Boolean = true,
    val notifUpdates: Boolean = true,
    val isSignedIn: Boolean = false,
    val consentAccepted: Boolean = true,
)

@Entity(tableName = "auth_accounts")
data class AuthAccountEntity(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val mobile: String,
    val city: String,
    val studioName: String = "",
    val role: String, // MEMBER, PRODUCER, ADMIN
    val salt: String,
    val passwordHash: String,
    val activePlanId: String = "plan_basic",
    val memberCardCode: String,
    val preferredLanguagesPipe: String = "Telugu|Hindi",
    val createdAt: Long = System.currentTimeMillis(),
)

