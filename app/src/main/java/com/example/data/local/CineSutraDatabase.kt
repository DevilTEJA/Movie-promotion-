package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        MovieEntity::class,
        MovieUpdateEntity::class,
        MembershipPlanEntity::class,
        SubscriptionEntity::class,
        EventEntity::class,
        ProjectSupportEntity::class,
        PromoCampaignEntity::class,
        TransactionEntity::class,
        NotificationEntity::class,
        SupportTicketEntity::class,
        AuditLogEntity::class,
        UserProfileEntity::class,
        AuthAccountEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class CineSutraDatabase : RoomDatabase() {
    abstract fun cineSutraDao(): CineSutraDao

    companion object {
        @Volatile
        private var INSTANCE: CineSutraDatabase? = null

        fun getInstance(context: Context): CineSutraDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CineSutraDatabase::class.java,
                    "cinesutra_platform.db",
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
