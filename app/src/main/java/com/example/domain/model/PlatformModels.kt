package com.example.domain.model

enum class GameStatus(val badgeText: String, val filterLabel: String) {
    PLANNING_PRE_PRODUCTION("PLANNING / PRE-PRODUCTION · UPCOMING", "Upcoming"),
    RELEASED("RELEASED", "Released"),
    PIPELINE_SLOT("FUTURE PIPELINE · TBA", "Upcoming")
}

data class GameProject(
    val id: String,
    val title: String,
    val tagline: String,
    val genre: String,
    val category: String,
    val engine: String,
    val status: GameStatus,
    val targetPlatforms: String,
    val environmentInspiration: String,
    val summary: String,
    val requirementsSummary: String,
    val downloadStatus: String,
    val mediaNote: String,
    val isFlagship: Boolean = false,
    val keyFeatures: List<String> = emptyList(),
    val updatedAtMillis: Long = 0L
)

data class RoleplayFeatureSpec(
    val name: String,
    val description: String,
    val statusLabel: String,
    val isImplemented: Boolean = false
)

data class RoleplayMilestone(
    val phase: String,
    val title: String,
    val detail: String,
    val stateLabel: String,
    val isCurrent: Boolean = false
)

enum class NewsCategory(val label: String) {
    ALL("All"),
    STUDIO("Studio"),
    HIMILO_ROLEPLAY("HIMILO ROLEPLAY"),
    ENGINEERING("Engineering")
}

enum class AnnouncementKind(val label: String) {
    NEWS("News & Announcement"),
    DEV_BLOG("Development Blog")
}

enum class PublishStatus(val label: String) {
    DRAFT("Draft"),
    PUBLISHED("Published")
}

data class NewsArticle(
    val id: String,
    val title: String,
    val category: NewsCategory,
    val kind: AnnouncementKind = AnnouncementKind.NEWS,
    val publishedDateLabel: String,
    val statusBadge: String,
    val author: String,
    val summary: String,
    val bodyParagraphs: List<String>,
    val publishStatus: PublishStatus = PublishStatus.PUBLISHED,
    val isAdminPlaceholder: Boolean = true,
    val updatedAtMillis: Long = 0L
)

enum class CommunityTopic(val label: String) {
    ALL("All Topics"),
    ROLEPLAY_IDEAS("HIMILO ROLEPLAY"),
    ENGINEERING("Software & Tech"),
    GENERAL("General")
}

data class CommunityPost(
    val id: String,
    val authorName: String,
    val topic: CommunityTopic,
    val title: String,
    val message: String,
    val likesCount: Int,
    val createdAtMillis: Long,
    val isStudioNotice: Boolean = false
)

data class SocialChannelPlaceholder(
    val platformName: String,
    val handleOrStatus: String,
    val url: String? = null
)

data class CommunityEventItem(
    val id: String,
    val title: String,
    val scheduleLabel: String,
    val statusLabel: String,
    val description: String
)

enum class ContactTopic(val label: String) {
    GENERAL("General Inquiry"),
    PARTNERSHIPS("Business & Partnerships"),
    HIMILO_ROLEPLAY("HIMILO ROLEPLAY Inquiry"),
    TECHNICAL_SUPPORT("Technical Support")
}

enum class SupportTicketStatus(val label: String) {
    OPEN("Open"),
    IN_REVIEW("In Review"),
    RESPONDED("Responded"),
    CLOSED("Closed")
}

data class SupportTicket(
    val id: String,
    val userId: String?,
    val senderName: String,
    val senderEmail: String,
    val topic: ContactTopic,
    val subject: String,
    val message: String,
    val status: SupportTicketStatus,
    val adminResponse: String = "",
    val respondedBy: String = "",
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

data class ContactInquiry(
    val id: String,
    val senderName: String,
    val senderEmail: String,
    val topic: ContactTopic,
    val message: String,
    val createdAtMillis: Long
)

data class CompanyDivision(
    val id: String,
    val name: String,
    val tagline: String,
    val statusLabel: String,
    val focusSummary: String
)

data class CompanyService(
    val id: String,
    val title: String,
    val divisionName: String,
    val availabilityLabel: String,
    val summary: String
)

data class CorporateProduct(
    val id: String,
    val name: String,
    val division: String,
    val statusLabel: String,
    val summary: String,
    val capabilities: List<String>
)

data class CareerTrack(
    val id: String,
    val title: String,
    val division: String,
    val location: String,
    val statusLabel: String,
    val summary: String
)

data class FaqItem(
    val id: String,
    val category: String,
    val question: String,
    val answer: String,
    val sortOrder: Int = 0,
    val isPublished: Boolean = true,
    val updatedAtMillis: Long = 0L
)

data class CmsPageContent(
    val slug: String,
    val title: String,
    val subtitle: String,
    val body: String,
    val updatedBy: String,
    val updatedAtMillis: Long
)

data class MediaAssetRecord(
    val id: String,
    val title: String,
    val gameId: String,
    val mediaType: String,
    val caption: String,
    val sourceUri: String,
    val uploadedBy: String,
    val createdAtMillis: Long
)

data class AuditLogEntry(
    val id: String,
    val actorUid: String,
    val actorEmail: String,
    val actorRole: String,
    val action: String,
    val targetType: String,
    val targetId: String,
    val details: String,
    val createdAtMillis: Long
)

data class UserNotificationItem(
    val id: String,
    val userId: String,
    val title: String,
    val message: String,
    val category: String,
    val isRead: Boolean,
    val createdAtMillis: Long
)

data class CompanyValue(
    val title: String,
    val description: String
)

data class CompanyProfile(
    val companyName: String = "HIMILO GLOBAL",
    val founderName: String = "DEVCABAAS",
    val industry: String = "Technology, Gaming, Software & Innovation",
    val flagshipTitle: String = "HIMILO ROLEPLAY",
    val contactEmailPlaceholder: String = "Business Email Placeholder (Pending Official Domain Setup)",
    val businessDeskPlaceholder: String = "Partnerships & Press Desk (To Be Published)",
    val introduction: String =
        "HIMILO GLOBAL is an international technology, gaming, and software company founded by DEVCABAAS, focused on building ambitious interactive experiences and dependable software architecture.",
    val visionStatement: String =
        "To pioneer authentic, culturally resonant 3D multiplayer worlds and resilient digital software platforms built for global mobile communities.",
    val missionStatement: String =
        "To design and engineer high-craft games, secure identity systems, and maintainable software foundations with honesty, performance, and long-term architectural discipline.",
    val values: List<CompanyValue> = listOf(
        CompanyValue(
            title = "Engineering Integrity",
            description = "Every system—from mobile authentication vaults to future game worlds—is built cleanly without shortcuts or misleading claims."
        ),
        CompanyValue(
            title = "Authentic Worldbuilding",
            description = "Bringing fresh regional inspiration, starting with a Mogadishu-inspired 3D roleplay vision combining modern 2026 and 2030 architecture."
        ),
        CompanyValue(
            title = "Security & Privacy First",
            description = "Protecting member identities with salted cryptography, role-based access control, and transparent data boundaries."
        ),
        CompanyValue(
            title = "Community Respect",
            description = "Establishing clear guidelines, fair play standards, and structured ways for future players to shape the ecosystem."
        )
    ),
    val divisions: List<CompanyDivision> = listOf(
        CompanyDivision(
            id = "himilo_games",
            name = "HIMILO GAMES",
            tagline = "Interactive 3D Worlds & Mobile Entertainment",
            statusLabel = "PLANNED DIVISION · PRE-PRODUCTION",
            focusSummary = "Leads the Unreal Engine 5 concept and pre-production roadmap for HIMILO ROLEPLAY on Android."
        ),
        CompanyDivision(
            id = "himilo_software",
            name = "HIMILO SOFTWARE",
            tagline = "Native Applications & Identity Infrastructure",
            statusLabel = "ACTIVE FOUNDATION · MOBILE VAULT",
            focusSummary = "Delivers the native Kotlin/Compose platform architecture and MRCABAAS cryptographic identity vault."
        ),
        CompanyDivision(
            id = "himilo_ai",
            name = "HIMILO AI",
            tagline = "Applied Intelligence & Developer Tooling",
            statusLabel = "PLANNED DIVISION · ROADMAP",
            focusSummary = "Future division dedicated to NPC simulation tooling, moderation workflows, and smart developer utilities."
        ),
        CompanyDivision(
            id = "himilo_cloud",
            name = "HIMILO CLOUD",
            tagline = "Multiplayer Networking & Sync Backends",
            statusLabel = "PLANNED DIVISION · ROADMAP",
            focusSummary = "Future division structured for Firebase/cloud authentication sync, CMS APIs, and authoritative multiplayer state."
        ),
        CompanyDivision(
            id = "himilo_systems",
            name = "HIMILO SYSTEMS",
            tagline = "Security, Telemetry & Core Platform Tooling",
            statusLabel = "PLANNED DIVISION · ROADMAP",
            focusSummary = "Future division overseeing key management, audit logging, role-based authorization, and reliability."
        ),
        CompanyDivision(
            id = "himilo_digital",
            name = "HIMILO DIGITAL",
            tagline = "Community Ecosystem, Media & Publishing",
            statusLabel = "PLANNED DIVISION · ROADMAP",
            focusSummary = "Future division managing community portals, official announcements, creator programs, and digital media."
        )
    )
)
