package com.example.data.repository

import com.example.data.local.dao.CreatorDao
import com.example.data.local.dao.PlannerDao
import com.example.data.local.entity.CalendarEventEntity
import com.example.data.local.entity.ExternalTrendEntity
import com.example.data.local.entity.IdeaEntity
import com.example.data.local.entity.MasterVideoEntity
import com.example.data.local.entity.PerformanceSnapshotEntity
import com.example.data.local.entity.PlatformPublishingEntity
import com.example.data.local.entity.ScriptEntity
import com.example.data.local.entity.TargetPeriodType
import com.example.data.local.entity.TitleBankEntity
import com.example.data.local.entity.UploadTargetEntity
import com.example.data.local.entity.VideoProjectEntity
import com.example.ui.planner.PlannerDateUtils
import com.example.ui.planner.SmartRecommendationItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class PlannerRepository(
    private val plannerDao: PlannerDao,
    private val creatorDao: CreatorDao
) {
    val allMasterVideos: Flow<List<MasterVideoEntity>> = plannerDao.getAllMasterVideos()
    val allPublishingRecords: Flow<List<PlatformPublishingEntity>> = plannerDao.getAllPublishingRecords()
    val allPerformanceSnapshots: Flow<List<PerformanceSnapshotEntity>> = plannerDao.getAllPerformanceSnapshots()
    val allCalendarEvents: Flow<List<CalendarEventEntity>> = plannerDao.getAllCalendarEvents()
    val allUploadTargets: Flow<List<UploadTargetEntity>> = plannerDao.getAllUploadTargets()
    val allExternalTrends: Flow<List<ExternalTrendEntity>> = plannerDao.getAllExternalTrends()

    // Master Videos
    suspend fun saveMasterVideo(video: MasterVideoEntity): Long = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        if (video.id == 0L) {
            plannerDao.insertMasterVideo(video.copy(createdAt = now, updatedAt = now))
        } else {
            plannerDao.updateMasterVideo(video.copy(updatedAt = now))
            video.id
        }
    }

    suspend fun deleteMasterVideo(video: MasterVideoEntity) = withContext(Dispatchers.IO) {
        plannerDao.deleteMasterVideo(video)
    }

    suspend fun createMasterVideoFromIdea(idea: IdeaEntity): Long = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val masterId = plannerDao.insertMasterVideo(
            MasterVideoEntity(
                title = idea.title,
                description = idea.description,
                mainTopic = idea.category,
                category = idea.category,
                researchNotes = idea.researchNotes,
                productionStatus = "Planned",
                linkedIdeaId = idea.id,
                createdAt = now,
                updatedAt = now
            )
        )
        plannerDao.insertPublishingRecord(
            PlatformPublishingEntity(
                masterVideoId = masterId,
                platformName = idea.platform.ifBlank { "YouTube" },
                platformTitle = idea.title,
                platformDescription = idea.description,
                publishingStatus = "Planned",
                createdAt = now,
                updatedAt = now
            )
        )
        masterId
    }

    suspend fun createMasterVideoFromTitle(titleItem: TitleBankEntity): Long = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val masterId = plannerDao.insertMasterVideo(
            MasterVideoEntity(
                title = titleItem.videoTitle,
                alternativeTitles = titleItem.alternativeTitles,
                description = titleItem.description,
                hashtags = titleItem.hashtags,
                seoTags = titleItem.seoTags,
                mainTopic = titleItem.category,
                category = titleItem.category,
                researchNotes = titleItem.notes,
                productionStatus = "Planned",
                linkedTitleId = titleItem.id,
                createdAt = now,
                updatedAt = now
            )
        )
        plannerDao.insertPublishingRecord(
            PlatformPublishingEntity(
                masterVideoId = masterId,
                platformName = titleItem.platform.ifBlank { "YouTube" },
                platformTitle = titleItem.videoTitle,
                platformDescription = titleItem.description,
                videoUrl = titleItem.videoLink,
                publishingStatus = "Planned",
                createdAt = now,
                updatedAt = now
            )
        )
        masterId
    }

    // Platform Publishing Records (strictly independent per platform)
    suspend fun savePublishingRecord(record: PlatformPublishingEntity): Long = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        if (record.id == 0L) {
            plannerDao.insertPublishingRecord(record.copy(createdAt = now, updatedAt = now))
        } else {
            plannerDao.updatePublishingRecord(record.copy(updatedAt = now))
            record.id
        }
    }

    suspend fun deletePublishingRecord(record: PlatformPublishingEntity) = withContext(Dispatchers.IO) {
        plannerDao.deletePublishingRecord(record)
    }

    /**
     * Explicit user confirmation to mark a platform publishing record as Published.
     * Never called automatically by time passing.
     */
    suspend fun confirmPublishingRecordPublished(
        record: PlatformPublishingEntity,
        now: Long = System.currentTimeMillis()
    ) = withContext(Dispatchers.IO) {
        plannerDao.updatePublishingRecord(
            record.copy(
                publishingStatus = "Published",
                publishedDate = record.publishedDate ?: now,
                updatedAt = now
            )
        )
    }

    // Manual Performance Snapshot Entry
    suspend fun recordPerformanceSnapshot(
        record: PlatformPublishingEntity,
        newViews: Long,
        newLikes: Long,
        newComments: Long,
        newShares: Long,
        newFollowersGained: Long,
        notes: String = "",
        snapshotDate: Long = System.currentTimeMillis()
    ): Long = withContext(Dispatchers.IO) {
        val previousSnapshot = plannerDao.getLatestSnapshotForRecord(record.id)
        val previousViews = previousSnapshot?.views ?: record.views
        val viewsGained = newViews - previousViews
        val growthPct = if (previousViews > 0L) {
            ((viewsGained.toFloat() / previousViews.toFloat()) * 100f)
        } else if (newViews > 0L) {
            100f
        } else {
            0f
        }

        val snapshotId = plannerDao.insertPerformanceSnapshot(
            PerformanceSnapshotEntity(
                publishingRecordId = record.id,
                masterVideoId = record.masterVideoId,
                platformName = record.platformName,
                snapshotDate = snapshotDate,
                views = newViews,
                likes = newLikes,
                comments = newComments,
                shares = newShares,
                followersGained = newFollowersGained,
                previousViews = previousViews,
                viewsGained = viewsGained,
                growthPercentage = growthPct,
                notes = notes.trim(),
                createdAt = snapshotDate
            )
        )

        plannerDao.updatePublishingRecord(
            record.copy(
                views = newViews,
                likes = newLikes,
                comments = newComments,
                shares = newShares,
                followersGained = newFollowersGained,
                updatedAt = System.currentTimeMillis()
            )
        )
        snapshotId
    }

    // Calendar Events
    suspend fun saveCalendarEvent(event: CalendarEventEntity): Long = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        if (event.id == 0L) {
            plannerDao.insertCalendarEvent(event.copy(createdAt = now, updatedAt = now))
        } else {
            plannerDao.updateCalendarEvent(event.copy(updatedAt = now))
            event.id
        }
    }

    suspend fun rescheduleCalendarEvent(
        event: CalendarEventEntity,
        newScheduledDate: Long,
        newScheduledTime: String = event.scheduledTime
    ) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val updatedStatus = if (event.status == "Overdue") "Scheduled" else event.status
        plannerDao.updateCalendarEvent(
            event.copy(
                scheduledDate = newScheduledDate,
                scheduledTime = newScheduledTime,
                status = updatedStatus,
                updatedAt = now
            )
        )
    }

    suspend fun confirmCalendarEventPublished(
        event: CalendarEventEntity,
        now: Long = System.currentTimeMillis()
    ) = withContext(Dispatchers.IO) {
        plannerDao.updateCalendarEvent(
            event.copy(status = "Published", updatedAt = now)
        )
    }

    suspend fun deleteCalendarEvent(event: CalendarEventEntity) = withContext(Dispatchers.IO) {
        plannerDao.deleteCalendarEvent(event)
    }

    // Upload Targets
    suspend fun upsertUploadTarget(
        platformName: String,
        periodType: TargetPeriodType,
        targetCount: Int
    ): Long = withContext(Dispatchers.IO) {
        val cleanPlatform = platformName.trim().ifBlank { "ALL" }
        val existing = plannerDao.getUploadTarget(cleanPlatform, periodType.key)
        val now = System.currentTimeMillis()
        plannerDao.insertUploadTarget(
            UploadTargetEntity(
                id = existing?.id ?: 0L,
                platformName = cleanPlatform,
                targetType = periodType.key,
                targetCount = targetCount.coerceIn(0, 500),
                updatedAt = now
            )
        )
    }

    suspend fun deleteUploadTarget(target: UploadTargetEntity) = withContext(Dispatchers.IO) {
        plannerDao.deleteUploadTarget(target)
    }

    // Manual External Trend Research
    suspend fun saveExternalTrend(trend: ExternalTrendEntity): Long = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        if (trend.id == 0L) {
            plannerDao.insertExternalTrend(trend.copy(createdAt = now, updatedAt = now))
        } else {
            plannerDao.updateExternalTrend(trend.copy(updatedAt = now))
            trend.id
        }
    }

    suspend fun deleteExternalTrend(trend: ExternalTrendEntity) = withContext(Dispatchers.IO) {
        plannerDao.deleteExternalTrend(trend)
    }

    suspend fun convertTrendToIdea(trend: ExternalTrendEntity): Long = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val ideaId = creatorDao.insertIdea(
            IdeaEntity(
                title = trend.topicName,
                description = "${trend.trendDescription}\nAngle: ${trend.potentialAngle}".trim(),
                platform = trend.platform,
                category = trend.category,
                priority = trend.priority,
                researchNotes = "Source: ${trend.researchSource}\n${trend.researchNotes}".trim(),
                status = "New",
                createdAt = now,
                updatedAt = now
            )
        )
        plannerDao.updateExternalTrend(
            trend.copy(
                status = "Content Idea Created",
                linkedIdeaId = ideaId,
                updatedAt = now
            )
        )
        ideaId
    }

    suspend fun convertTrendToMasterVideo(trend: ExternalTrendEntity): Long = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val videoId = plannerDao.insertMasterVideo(
            MasterVideoEntity(
                title = trend.topicName,
                description = trend.trendDescription,
                mainTopic = trend.topicName,
                category = trend.category,
                researchNotes = "Source: ${trend.researchSource}\nAngle: ${trend.potentialAngle}\n${trend.researchNotes}".trim(),
                productionStatus = "Planned",
                createdAt = now,
                updatedAt = now
            )
        )
        plannerDao.insertPublishingRecord(
            PlatformPublishingEntity(
                masterVideoId = videoId,
                platformName = trend.platform.ifBlank { "YouTube" },
                platformTitle = trend.topicName,
                platformDescription = trend.potentialAngle.ifBlank { trend.trendDescription },
                publishingStatus = "Planned",
                createdAt = now,
                updatedAt = now
            )
        )
        plannerDao.updateExternalTrend(
            trend.copy(
                status = "Video Planned",
                linkedMasterVideoId = videoId,
                updatedAt = now
            )
        )
        videoId
    }

    // Recommendation Conversion Workflow (Section 12)
    suspend fun convertRecommendationToIdea(item: SmartRecommendationItem): Long = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        creatorDao.insertIdea(
            IdeaEntity(
                title = item.suggestedTitle,
                description = "${item.alternativeAngle}\n\n${item.whySuggested}",
                platform = item.positiveSignalPlatform,
                category = item.category,
                priority = "High",
                potentialValue = item.suggestedFormat,
                researchNotes = "Inspired by: ${item.inspiredByVideoTitle}",
                status = "New",
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun convertRecommendationToTitle(item: SmartRecommendationItem): Long = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        creatorDao.insertTitle(
            TitleBankEntity(
                videoTitle = item.suggestedTitle,
                alternativeTitles = item.alternativeAngle,
                description = "${item.alternativeAngle}\n\n${item.whySuggested}",
                keywords = "${item.topic}, ${item.suggestedFormat}",
                platform = item.positiveSignalPlatform,
                category = item.category,
                status = "Ready",
                notes = "Inspired by: ${item.inspiredByVideoTitle}",
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun convertRecommendationToScript(item: SmartRecommendationItem): Long = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        creatorDao.insertScript(
            ScriptEntity(
                videoTitle = item.suggestedTitle,
                hook = item.alternativeAngle,
                introduction = item.whySuggested,
                mainContent = "Format: ${item.suggestedFormat}\nTopic: ${item.topic}\nReference Video: ${item.inspiredByVideoTitle}",
                platform = item.positiveSignalPlatform,
                category = item.category,
                status = "Draft",
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun convertRecommendationToVideoProject(item: SmartRecommendationItem): Long = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val projectId = creatorDao.insertVideoProject(
            VideoProjectEntity(
                title = item.suggestedTitle,
                platform = item.positiveSignalPlatform,
                category = item.category,
                currentStage = 1,
                status = "Draft",
                notes = "${item.whySuggested}\nFormat: ${item.suggestedFormat}\nInspired by: ${item.inspiredByVideoTitle}",
                createdAt = now,
                updatedAt = now
            )
        )
        val masterId = plannerDao.insertMasterVideo(
            MasterVideoEntity(
                title = item.suggestedTitle,
                description = item.alternativeAngle,
                mainTopic = item.topic,
                category = item.category,
                contentFormat = item.suggestedFormat,
                researchNotes = "${item.whySuggested}\nInspired by: ${item.inspiredByVideoTitle}",
                productionStatus = "Planned",
                createdAt = now,
                updatedAt = now
            )
        )
        plannerDao.insertPublishingRecord(
            PlatformPublishingEntity(
                masterVideoId = masterId,
                platformName = item.positiveSignalPlatform,
                platformTitle = item.suggestedTitle,
                platformDescription = item.alternativeAngle,
                publishingStatus = "Planned",
                createdAt = now,
                updatedAt = now
            )
        )
        projectId
    }

    suspend fun convertRecommendationToCalendarSchedule(
        item: SmartRecommendationItem,
        scheduledDateMillis: Long = PlannerDateUtils.addDays(PlannerDateUtils.startOfDayMillis(System.currentTimeMillis()), 1)
    ): Long = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        plannerDao.insertCalendarEvent(
            CalendarEventEntity(
                masterVideoId = item.inspiredByVideoId,
                videoName = item.suggestedTitle,
                topic = item.topic,
                category = item.category,
                platform = item.positiveSignalPlatform,
                scheduledDate = scheduledDateMillis,
                scheduledTime = "18:00",
                taskType = "Video Creation",
                priority = "High",
                status = "Scheduled",
                notes = "${item.suggestedFormat}: ${item.whySuggested}",
                createdAt = now,
                updatedAt = now
            )
        )
    }
}
