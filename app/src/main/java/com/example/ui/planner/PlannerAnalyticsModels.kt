package com.example.ui.planner

import com.example.data.local.entity.CalendarEventEntity
import com.example.data.local.entity.ExternalTrendEntity
import com.example.data.local.entity.MasterVideoEntity
import com.example.data.local.entity.PerformanceSnapshotEntity
import com.example.data.local.entity.PlatformPublishingEntity
import com.example.ui.analytics.ChartBarPoint
import com.example.ui.analytics.ChartLinePoint
import com.example.ui.analytics.ChartSlice
import com.example.ui.analytics.CircularProgressMetric
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class PlannerSubmodule {
    OVERVIEW,
    CALENDAR,
    VIDEO_MANAGER,
    PERFORMANCE,
    PLATFORM_INTELLIGENCE,
    RECOMMENDATIONS,
    TARGETS_QUEUES
}

enum class CalendarViewMode {
    DAILY,
    WEEKLY,
    MONTHLY
}

object PlannerConstants {
    val TASK_TYPES = listOf(
        "Video Creation",
        "Research",
        "Script Writing",
        "Thumbnail Creation",
        "Recording",
        "Editing",
        "Uploading",
        "Publishing"
    )

    val STATUSES = listOf(
        "Idea",
        "Planned",
        "In Progress",
        "Ready",
        "Scheduled",
        "Published",
        "Pending",
        "Overdue"
    )

    val PRIORITIES = listOf("High", "Medium", "Low")

    val CONTENT_FORMATS = listOf(
        "Beginner Tutorial",
        "Advanced Tutorial",
        "Step-by-Step Guide",
        "Mistakes",
        "Comparison",
        "Problem Solving",
        "Latest Update",
        "Case Study",
        "Tips and Tricks"
    )

    val VIDEO_TYPES = listOf(
        "Long Video",
        "Short / Reel",
        "Tutorial",
        "Series",
        "Live"
    )

    val TREND_STATUSES = listOf(
        "New",
        "Researching",
        "Content Idea Created",
        "Video Planned",
        "Completed",
        "Expired"
    )

    val DEFAULT_PLATFORMS = listOf(
        "Soraivy",
        "AtoPlay",
        "BharatTube",
        "YouTube",
        "Bideo"
    )
}

object PlannerDateUtils {
    fun startOfDayMillis(millis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun endOfDayMillis(millis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }
        return cal.timeInMillis
    }

    fun addDays(millis: Long, days: Int): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = millis
            add(Calendar.DAY_OF_YEAR, days)
        }
        return cal.timeInMillis
    }

    fun startOfWeekMillis(millis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = startOfDayMillis(millis)
            firstDayOfWeek = Calendar.MONDAY
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        }
        return cal.timeInMillis
    }

    fun endOfWeekMillis(millis: Long): Long = endOfDayMillis(addDays(startOfWeekMillis(millis), 6))

    fun startOfMonthMillis(millis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = startOfDayMillis(millis)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return cal.timeInMillis
    }

    fun endOfMonthMillis(millis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = startOfMonthMillis(millis)
            set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
        }
        return endOfDayMillis(cal.timeInMillis)
    }

    fun dayNumber(millis: Long): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return cal.get(Calendar.DAY_OF_MONTH)
    }

    fun daysInMonth(anchorMillis: Long): List<Long> {
        val cal = Calendar.getInstance().apply { timeInMillis = startOfMonthMillis(anchorMillis) }
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        return (0 until maxDay).map { offset -> addDays(cal.timeInMillis, offset) }
    }

    fun daysInWeek(anchorMillis: Long): List<Long> {
        val start = startOfWeekMillis(anchorMillis)
        return (0..6).map { offset -> addDays(start, offset) }
    }

    fun formatShortDate(millis: Long): String =
        SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(millis))

    fun formatMediumDate(millis: Long): String =
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(millis))

    fun formatMonthYear(millis: Long): String =
        SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date(millis))

    fun effectiveCalendarStatus(event: CalendarEventEntity, nowMillis: Long): String {
        if (event.status.equals("Published", ignoreCase = true)) return "Published"
        val todayStart = startOfDayMillis(nowMillis)
        return if (event.scheduledDate < todayStart) "Overdue" else event.status
    }

    fun effectivePublishingStatus(record: PlatformPublishingEntity, nowMillis: Long): String {
        if (record.publishingStatus.equals("Published", ignoreCase = true)) return "Published"
        val todayStart = startOfDayMillis(nowMillis)
        val sched = record.scheduledDate
        return if (sched != null && sched < todayStart) "Overdue" else record.publishingStatus
    }
}

data class CreatorOverviewStats(
    val totalUniqueVideos: Int = 0,
    val totalPlatformUploads: Int = 0,
    val totalPublishedVideos: Int = 0,
    val scheduledVideos: Int = 0,
    val videosInProduction: Int = 0,
    val pendingVideos: Int = 0,
    val overdueVideos: Int = 0,
    val totalViews: Long = 0L,
    val totalLikes: Long = 0L,
    val totalComments: Long = 0L,
    val totalShares: Long = 0L,
    val todaysUploadTarget: Int = 1,
    val todaysCompletedUploads: Int = 0,
    val remainingUploadsToday: Int = 1,
    val weeklyTarget: Int = 5,
    val weeklyCompleted: Int = 0,
    val monthlyTarget: Int = 20,
    val monthlyCompleted: Int = 0,
    val circularMetrics: List<CircularProgressMetric> = emptyList(),
    val statusSlices: List<ChartSlice> = emptyList(),
    val platformUploadBars: List<ChartBarPoint> = emptyList()
)

data class PerformanceComparisonRow(
    val publishingRecord: PlatformPublishingEntity,
    val masterVideoTitle: String,
    val views: Long,
    val likes: Long,
    val comments: Long,
    val shares: Long,
    val followersGained: Long,
    val latestViewsGained: Long,
    val latestGrowthPct: Float,
    val engagementRatePct: Float,
    val snapshotCount: Int
)

data class PlatformAnalyticsReport(
    val platformName: String = "YouTube",
    val totalUploadedVideos: Int = 0,
    val publishedVideos: Int = 0,
    val totalViews: Long = 0L,
    val totalLikes: Long = 0L,
    val totalComments: Long = 0L,
    val avgViewsPerVideo: Long = 0L,
    val bestPerformingVideo: PlatformPublishingEntity? = null,
    val lowestPerformingVideo: PlatformPublishingEntity? = null,
    val topTopics: List<TopicSignalSummary> = emptyList(),
    val categoryComparisonBars: List<ChartBarPoint> = emptyList(),
    val weeklyGrowthViews: Long = 0L,
    val weeklyGrowthPct: Float = 0f,
    val monthlyGrowthViews: Long = 0L,
    val monthlyGrowthPct: Float = 0f
)

data class TopicSignalSummary(
    val topic: String,
    val category: String,
    val uploadCount: Int,
    val totalViews: Long,
    val avgViews: Long,
    val avgGrowthPct: Float,
    val bestPlatform: String
)

data class SmartRecommendationItem(
    val id: String,
    val suggestedTitle: String,
    val topic: String,
    val category: String,
    val suggestedFormat: String,
    val alternativeAngle: String,
    val whySuggested: String,
    val inspiredByVideoId: Long?,
    val inspiredByVideoTitle: String,
    val positiveSignalPlatform: String,
    val isPositiveSignal: Boolean = true
)

data class SmartRecommendationReport(
    val hasSufficientData: Boolean = false,
    val insufficientDataReason: String = "",
    val strongTopics: List<String> = emptyList(),
    val growingTopics: List<String> = emptyList(),
    val weakTopics: List<String> = emptyList(),
    val bestFormats: List<String> = emptyList(),
    val contentGaps: List<String> = emptyList(),
    val recommendations: List<SmartRecommendationItem> = emptyList()
)

data class PlatformTargetProgress(
    val platformName: String, // "ALL" or specific platform
    val dailyTarget: Int,
    val dailyCompleted: Int,
    val dailyRemaining: Int,
    val weeklyTarget: Int,
    val weeklyCompleted: Int,
    val monthlyTarget: Int,
    val monthlyCompleted: Int,
    val uniqueVideosPublishedToday: Int,
    val uniqueVideosPublishedWeek: Int
)

data class PublishingQueueItem(
    val record: PlatformPublishingEntity,
    val masterTitle: String,
    val effectiveStatus: String
)

data class QueueBuckets(
    val todaysPending: List<PublishingQueueItem> = emptyList(),
    val upcomingUploads: List<PublishingQueueItem> = emptyList(),
    val overdueUploads: List<PublishingQueueItem> = emptyList(),
    val inProduction: List<MasterVideoEntity> = emptyList(),
    val readyToPublish: List<PublishingQueueItem> = emptyList(),
    val published: List<PublishingQueueItem> = emptyList(),
    val overdueCalendarTasks: List<CalendarEventEntity> = emptyList(),
    val todayCalendarTasks: List<CalendarEventEntity> = emptyList(),
    val missedCount: Int = 0,
    val completedCount: Int = 0
)

data class PlannerDashboardState(
    val availablePlatforms: List<String> = PlannerConstants.DEFAULT_PLATFORMS,
    val overview: CreatorOverviewStats = CreatorOverviewStats(),
    val selectedPlatformReport: PlatformAnalyticsReport = PlatformAnalyticsReport(),
    val targetProgressList: List<PlatformTargetProgress> = emptyList(),
    val queues: QueueBuckets = QueueBuckets(),
    val recommendationReport: SmartRecommendationReport = SmartRecommendationReport(),
    val comparisonRows: List<PerformanceComparisonRow> = emptyList(),
    val trendSummaryPoints: List<ChartLinePoint> = emptyList(),
    val activeTrendsCount: Int = 0
)
