package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val folder: String = "General Ideas",
    val tags: String = "",
    val colorHex: String = "#1E3A8A",
    val isPinned: Boolean = false,
    val isFavorite: Boolean = false,
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

enum class TitleUsageStatus(val label: String) {
    UNUSED("Unused"),
    PARTIALLY_USED("Partially Used"),
    USED("Used")
}

enum class TitleComponentType(val label: String) {
    TITLE("Title"),
    DESCRIPTION("Description"),
    HASHTAGS("Hashtags"),
    SEO_TAGS("SEO Tags")
}

@Entity(tableName = "title_bank")
data class TitleBankEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val videoTitle: String,
    val alternativeTitles: String = "",
    val description: String = "",
    val hashtags: String = "",
    val seoTags: String = "",
    val keywords: String = "",
    val platform: String = "YouTube",
    val category: String = "General",
    val videoLink: String = "",
    val status: String = "Idea", // Idea, Draft, Ready, Published
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isTitleUsed: Boolean = false,
    val isDescriptionUsed: Boolean = false,
    val isHashtagsUsed: Boolean = false,
    val isSeoTagsUsed: Boolean = false,
    val titleUsedAt: Long? = null,
    val descriptionUsedAt: Long? = null,
    val hashtagsUsedAt: Long? = null,
    val seoTagsUsedAt: Long? = null,
    val completedUsedAt: Long? = null
) {
    val usedComponentCount: Int
        get() = listOf(
            isTitleUsed,
            isDescriptionUsed,
            isHashtagsUsed,
            isSeoTagsUsed
        ).count { it }

    val usageStatus: TitleUsageStatus
        get() = when (usedComponentCount) {
            0 -> TitleUsageStatus.UNUSED
            4 -> TitleUsageStatus.USED
            else -> TitleUsageStatus.PARTIALLY_USED
        }

    val isFullyUsed: Boolean
        get() = usageStatus == TitleUsageStatus.USED

    val latestHistoricalUsageAt: Long?
        get() = listOfNotNull(
            completedUsedAt,
            titleUsedAt,
            descriptionUsedAt,
            hashtagsUsedAt,
            seoTagsUsedAt
        ).maxOrNull()
}

@Entity(tableName = "custom_platforms")
data class CustomPlatformEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ideas")
data class IdeaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val platform: String = "YouTube",
    val category: String = "General",
    val targetAudience: String = "General Audience",
    val priority: String = "Medium", // High, Medium, Low
    val potentialValue: String = "",
    val researchNotes: String = "",
    val referenceLinks: String = "",
    val status: String = "New", // New, In Progress, Converted, Archived
    val convertedProjectId: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "scripts")
data class ScriptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val videoTitle: String,
    val hook: String = "",
    val introduction: String = "",
    val mainContent: String = "",
    val importantPoints: String = "",
    val conclusion: String = "",
    val callToAction: String = "",
    val thumbnailText: String = "",
    val targetDuration: String = "10 mins",
    val platform: String = "YouTube",
    val category: String = "General",
    val status: String = "Draft", // Draft, Completed
    val language: String = "English",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "research")
data class ResearchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val creatorName: String,
    val channelName: String = "",
    val channelUrl: String = "",
    val videoUrl: String = "",
    val videoTitle: String,
    val thumbnailRefUrl: String = "",
    val researchDate: String = "",
    val whatILearned: String = "",
    val strongPoints: String = "",
    val weakPoints: String = "",
    val opportunities: String = "",
    val observations: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "thumbnail_plans")
data class ThumbnailPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val videoTitle: String,
    val thumbnailText: String,
    val designConcept: String = "",
    val backgroundIdea: String = "",
    val facialExpressionIdea: String = "",
    val colorCombination: String = "",
    val referenceUrl: String = "",
    val designStatus: String = "Concept", // Concept, In Progress, Ready
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "video_projects")
data class VideoProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val platform: String = "YouTube",
    val category: String = "General",
    val currentStage: Int = 1, // 1: Idea Saved, 2: Research Completed, 3: Title Ready, 4: Script Completed, 5: Recording Completed, 6: Editing Completed, 7: Thumbnail Ready, 8: Published
    val scheduledDate: Long? = null,
    val status: String = "Draft", // Draft, Scheduled, Published, Delayed
    val associatedIdeaId: Long? = null,
    val associatedScriptId: Long? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val priority: String = "Medium", // High, Medium, Low
    val dueDate: Long? = null,
    val category: String = "Production",
    val relatedProjectId: Long? = null,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "resources")
data class ResourceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String = "Platform Policies",
    val description: String = "",
    val url: String = "",
    val tags: String = "",
    val isPinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
