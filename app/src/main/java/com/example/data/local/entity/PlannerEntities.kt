package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "master_videos")
data class MasterVideoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val alternativeTitles: String = "",
    val description: String = "",
    val hashtags: String = "",
    val seoTags: String = "",
    val script: String = "",
    val thumbnail: String = "",
    val mainTopic: String = "",
    val subtopic: String = "",
    val category: String = "General",
    val contentFormat: String = "Step-by-Step Guide",
    val videoType: String = "Long Video",
    val researchNotes: String = "",
    val productionStatus: String = "Idea", // Idea, Planned, In Progress, Ready, Scheduled, Published, Pending, Overdue
    val linkedTitleId: Long? = null,
    val linkedNoteId: Long? = null,
    val linkedIdeaId: Long? = null,
    val linkedScriptId: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "platform_publishing_records",
    foreignKeys = [
        ForeignKey(
            entity = MasterVideoEntity::class,
            parentColumns = ["id"],
            childColumns = ["masterVideoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["masterVideoId"]), Index(value = ["platformName"])]
)
data class PlatformPublishingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val masterVideoId: Long,
    val platformName: String,
    val platformTitle: String,
    val platformDescription: String = "",
    val platformThumbnail: String = "",
    val scheduledDate: Long? = null,
    val scheduledTime: String = "",
    val publishedDate: Long? = null,
    val publishedTime: String = "",
    val videoUrl: String = "",
    val publishingStatus: String = "Planned", // Idea, Planned, In Progress, Ready, Scheduled, Published, Pending
    val views: Long = 0L,
    val likes: Long = 0L,
    val comments: Long = 0L,
    val shares: Long = 0L,
    val followersGained: Long = 0L,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "performance_snapshots",
    foreignKeys = [
        ForeignKey(
            entity = PlatformPublishingEntity::class,
            parentColumns = ["id"],
            childColumns = ["publishingRecordId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["publishingRecordId"]), Index(value = ["masterVideoId"])]
)
data class PerformanceSnapshotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val publishingRecordId: Long,
    val masterVideoId: Long,
    val platformName: String,
    val snapshotDate: Long = System.currentTimeMillis(),
    val views: Long = 0L,
    val likes: Long = 0L,
    val comments: Long = 0L,
    val shares: Long = 0L,
    val followersGained: Long = 0L,
    val previousViews: Long = 0L,
    val viewsGained: Long = 0L,
    val growthPercentage: Float = 0f,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "calendar_events",
    indices = [Index(value = ["scheduledDate"]), Index(value = ["masterVideoId"])]
)
data class CalendarEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val masterVideoId: Long? = null,
    val publishingRecordId: Long? = null,
    val videoName: String,
    val topic: String = "",
    val category: String = "General",
    val platform: String = "YouTube",
    val scheduledDate: Long,
    val scheduledTime: String = "10:00",
    val taskType: String = "Video Creation", // Video Creation, Research, Script Writing, Thumbnail Creation, Recording, Editing, Uploading, Publishing
    val priority: String = "Medium", // High, Medium, Low
    val status: String = "Planned", // Idea, Planned, In Progress, Ready, Scheduled, Published, Pending, Overdue
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

enum class TargetPeriodType(val key: String) {
    DAILY("DAILY"),
    WEEKLY("WEEKLY"),
    MONTHLY("MONTHLY");

    companion object {
        fun fromKey(value: String): TargetPeriodType =
            entries.firstOrNull { it.key.equals(value, ignoreCase = true) } ?: DAILY
    }
}

@Entity(
    tableName = "upload_targets",
    indices = [Index(value = ["platformName", "targetType"], unique = true)]
)
data class UploadTargetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val platformName: String, // "ALL" for overall or specific platform e.g. "Soraivy", "AtoPlay", "BharatTube"
    val targetType: String, // "DAILY", "WEEKLY", "MONTHLY"
    val targetCount: Int,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "external_trend_research")
data class ExternalTrendEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val topicName: String,
    val platform: String = "YouTube",
    val category: String = "General",
    val researchSource: String = "",
    val researchDate: Long = System.currentTimeMillis(),
    val trendDescription: String = "",
    val potentialAngle: String = "",
    val priority: String = "Medium", // High, Medium, Low
    val researchNotes: String = "",
    val status: String = "New", // New, Researching, Content Idea Created, Video Planned, Completed, Expired
    val linkedIdeaId: Long? = null,
    val linkedMasterVideoId: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
