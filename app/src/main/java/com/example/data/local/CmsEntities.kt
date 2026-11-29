package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cms_announcements")
data class CmsAnnouncementEntity(
    @PrimaryKey val id: String,
    val title: String,
    val kind: String,
    val category: String,
    val publishedDateLabel: String,
    val statusBadge: String,
    val author: String,
    val summary: String,
    val bodyJoined: String,
    val publishStatus: String,
    val isAdminPlaceholder: Boolean,
    val updatedAtMillis: Long
)

@Entity(tableName = "cms_games")
data class CmsGameEntity(
    @PrimaryKey val id: String,
    val title: String,
    val tagline: String,
    val genre: String,
    val category: String,
    val engine: String,
    val status: String,
    val targetPlatforms: String,
    val environmentInspiration: String,
    val summary: String,
    val requirementsSummary: String,
    val downloadStatus: String,
    val mediaNote: String,
    val keyFeaturesJoined: String,
    val isFlagship: Boolean,
    val updatedAtMillis: Long
)

@Entity(tableName = "cms_faqs")
data class CmsFaqEntity(
    @PrimaryKey val id: String,
    val category: String,
    val question: String,
    val answer: String,
    val sortOrder: Int,
    val isPublished: Boolean,
    val updatedAtMillis: Long
)

@Entity(tableName = "cms_pages")
data class CmsPageEntity(
    @PrimaryKey val slug: String,
    val title: String,
    val subtitle: String,
    val body: String,
    val updatedBy: String,
    val updatedAtMillis: Long
)

@Entity(tableName = "cms_media")
data class MediaAssetEntity(
    @PrimaryKey val id: String,
    val title: String,
    val gameId: String,
    val mediaType: String,
    val caption: String,
    val sourceUri: String,
    val uploadedBy: String,
    val createdAtMillis: Long
)

@Entity(tableName = "support_tickets")
data class SupportTicketEntity(
    @PrimaryKey val id: String,
    val userId: String?,
    val senderName: String,
    val senderEmail: String,
    val topic: String,
    val subject: String,
    val message: String,
    val status: String,
    val adminResponse: String,
    val respondedBy: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey val id: String,
    val actorUid: String,
    val actorEmail: String,
    val actorRole: String,
    val action: String,
    val targetType: String,
    val targetId: String,
    val details: String,
    val createdAtMillis: Long
)

@Entity(tableName = "user_notifications")
data class UserNotificationEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val message: String,
    val category: String,
    val isRead: Boolean,
    val createdAtMillis: Long
)
