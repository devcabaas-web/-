package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserEntity::class,
        CommunityPostEntity::class,
        ContactInquiryEntity::class,
        CmsAnnouncementEntity::class,
        CmsGameEntity::class,
        CmsFaqEntity::class,
        CmsPageEntity::class,
        MediaAssetEntity::class,
        SupportTicketEntity::class,
        AuditLogEntity::class,
        UserNotificationEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class MrcabaasDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun communityDao(): CommunityDao
    abstract fun contactInquiryDao(): ContactInquiryDao
    abstract fun cmsDao(): CmsDao
    abstract fun supportTicketDao(): SupportTicketDao
    abstract fun auditLogDao(): AuditLogDao
    abstract fun userNotificationDao(): UserNotificationDao

    companion object {
        @Volatile
        private var INSTANCE: MrcabaasDatabase? = null

        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `community_posts` (
                        `id` TEXT NOT NULL,
                        `authorName` TEXT NOT NULL,
                        `topic` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `message` TEXT NOT NULL,
                        `likesCount` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        `isStudioNotice` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `contact_inquiries` (
                        `id` TEXT NOT NULL,
                        `senderName` TEXT NOT NULL,
                        `senderEmail` TEXT NOT NULL,
                        `topic` TEXT NOT NULL,
                        `message` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3: Migration = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `users` ADD COLUMN `role` TEXT NOT NULL DEFAULT 'MEMBER'")
                db.execSQL("ALTER TABLE `users` ADD COLUMN `emailVerified` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `users` ADD COLUMN `isSuspended` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `users` ADD COLUMN `notificationsEnabled` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE `users` ADD COLUMN `connectedGameHandle` TEXT NOT NULL DEFAULT ''")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `cms_announcements` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `kind` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `publishedDateLabel` TEXT NOT NULL,
                        `statusBadge` TEXT NOT NULL,
                        `author` TEXT NOT NULL,
                        `summary` TEXT NOT NULL,
                        `bodyJoined` TEXT NOT NULL,
                        `publishStatus` TEXT NOT NULL,
                        `isAdminPlaceholder` INTEGER NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `cms_games` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `tagline` TEXT NOT NULL,
                        `genre` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `engine` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `targetPlatforms` TEXT NOT NULL,
                        `environmentInspiration` TEXT NOT NULL,
                        `summary` TEXT NOT NULL,
                        `requirementsSummary` TEXT NOT NULL,
                        `downloadStatus` TEXT NOT NULL,
                        `mediaNote` TEXT NOT NULL,
                        `keyFeaturesJoined` TEXT NOT NULL,
                        `isFlagship` INTEGER NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `cms_faqs` (
                        `id` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `question` TEXT NOT NULL,
                        `answer` TEXT NOT NULL,
                        `sortOrder` INTEGER NOT NULL,
                        `isPublished` INTEGER NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `cms_pages` (
                        `slug` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `subtitle` TEXT NOT NULL,
                        `body` TEXT NOT NULL,
                        `updatedBy` TEXT NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`slug`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `cms_media` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `gameId` TEXT NOT NULL,
                        `mediaType` TEXT NOT NULL,
                        `caption` TEXT NOT NULL,
                        `sourceUri` TEXT NOT NULL,
                        `uploadedBy` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `support_tickets` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT,
                        `senderName` TEXT NOT NULL,
                        `senderEmail` TEXT NOT NULL,
                        `topic` TEXT NOT NULL,
                        `subject` TEXT NOT NULL,
                        `message` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `adminResponse` TEXT NOT NULL,
                        `respondedBy` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `audit_logs` (
                        `id` TEXT NOT NULL,
                        `actorUid` TEXT NOT NULL,
                        `actorEmail` TEXT NOT NULL,
                        `actorRole` TEXT NOT NULL,
                        `action` TEXT NOT NULL,
                        `targetType` TEXT NOT NULL,
                        `targetId` TEXT NOT NULL,
                        `details` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `user_notifications` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `message` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `isRead` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): MrcabaasDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MrcabaasDatabase::class.java,
                    "mrcabaas_vault.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigration(dropAllTables = false)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
