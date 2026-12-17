package com.example.ui.planner

import com.example.data.local.entity.CalendarEventEntity
import com.example.data.local.entity.MasterVideoEntity
import com.example.data.local.entity.PerformanceSnapshotEntity
import com.example.data.local.entity.PlatformPublishingEntity
import com.example.data.local.entity.TargetPeriodType
import com.example.data.local.entity.UploadTargetEntity
import com.example.ui.analytics.ChartBarPoint
import com.example.ui.analytics.ChartLinePoint
import com.example.ui.analytics.ChartSlice
import com.example.ui.analytics.CircularProgressMetric
import com.example.ui.analytics.StatSemanticTone
import com.example.ui.i18n.PlannerStrings
import kotlin.math.roundToInt

object PlannerAnalyticsEngine {

    fun collectAvailablePlatforms(
        customPlatforms: List<String>,
        records: List<PlatformPublishingEntity>,
        events: List<CalendarEventEntity>,
        targets: List<UploadTargetEntity>
    ): List<String> {
        val ordered = linkedSetOf<String>()
        PlannerConstants.DEFAULT_PLATFORMS.forEach { ordered.add(it) }
        customPlatforms.filter { it.isNotBlank() }.forEach { ordered.add(it.trim()) }
        records.map { it.platformName.trim() }.filter { it.isNotBlank() }.forEach { ordered.add(it) }
        events.map { it.platform.trim() }.filter { it.isNotBlank() }.forEach { ordered.add(it) }
        targets.map { it.platformName.trim() }
            .filter { it.isNotBlank() && !it.equals("ALL", ignoreCase = true) }
            .forEach { ordered.add(it) }
        return ordered.toList()
    }

    fun buildOverviewStats(
        masterVideos: List<MasterVideoEntity>,
        publishingRecords: List<PlatformPublishingEntity>,
        calendarEvents: List<CalendarEventEntity>,
        uploadTargets: List<UploadTargetEntity>,
        strings: PlannerStrings,
        nowMillis: Long = System.currentTimeMillis()
    ): CreatorOverviewStats {
        val todayStart = PlannerDateUtils.startOfDayMillis(nowMillis)
        val todayEnd = PlannerDateUtils.endOfDayMillis(nowMillis)
        val weekStart = PlannerDateUtils.startOfWeekMillis(nowMillis)
        val monthStart = PlannerDateUtils.startOfMonthMillis(nowMillis)

        val effectiveRecords = publishingRecords.map { rec ->
            rec to PlannerDateUtils.effectivePublishingStatus(rec, nowMillis)
        }
        val effectiveEvents = calendarEvents.map { ev ->
            ev to PlannerDateUtils.effectiveCalendarStatus(ev, nowMillis)
        }

        val publishedRecords = effectiveRecords.filter { it.second == "Published" }.map { it.first }
        val scheduledRecords = effectiveRecords.count { it.second == "Scheduled" }
        val pendingRecords = effectiveRecords.count { it.second == "Pending" || it.second == "Ready" }
        val overdueRecords = effectiveRecords.count { it.second == "Overdue" }
        val overdueEvents = effectiveEvents.count { it.second == "Overdue" }

        val inProductionVideos = masterVideos.count {
            it.productionStatus in listOf("Idea", "Planned", "In Progress", "Ready")
        }

        // Daily, weekly & monthly completions count ONLY user-confirmed Published records
        val completedToday = publishedRecords.count { rec ->
            val pubAt = rec.publishedDate ?: rec.updatedAt
            pubAt in todayStart..todayEnd
        }
        val completedWeek = publishedRecords.count { rec ->
            val pubAt = rec.publishedDate ?: rec.updatedAt
            pubAt in weekStart..todayEnd
        }
        val completedMonth = publishedRecords.count { rec ->
            val pubAt = rec.publishedDate ?: rec.updatedAt
            pubAt in monthStart..todayEnd
        }

        val globalDailyTarget = resolveTargetCount(uploadTargets, "ALL", TargetPeriodType.DAILY, defaultVal = 1)
        val globalWeeklyTarget = resolveTargetCount(uploadTargets, "ALL", TargetPeriodType.WEEKLY, defaultVal = 5)
        val globalMonthlyTarget = resolveTargetCount(uploadTargets, "ALL", TargetPeriodType.MONTHLY, defaultVal = 20)

        val remainingToday = (globalDailyTarget - completedToday).coerceAtLeast(0)

        val dailyPct = ((completedToday.toFloat() / globalDailyTarget.coerceAtLeast(1)) * 100f).coerceIn(0f, 100f)
        val weeklyPct = ((completedWeek.toFloat() / globalWeeklyTarget.coerceAtLeast(1)) * 100f).coerceIn(0f, 100f)
        val monthlyPct = ((completedMonth.toFloat() / globalMonthlyTarget.coerceAtLeast(1)) * 100f).coerceIn(0f, 100f)

        val circularMetrics = listOf(
            CircularProgressMetric(
                id = "planner_daily",
                title = strings.metricTodayTarget,
                completed = completedToday,
                total = globalDailyTarget,
                percentage = dailyPct,
                subtitle = "$completedToday / $globalDailyTarget",
                tone = StatSemanticTone.EMERALD
            ),
            CircularProgressMetric(
                id = "planner_weekly",
                title = strings.metricWeeklyProgress,
                completed = completedWeek,
                total = globalWeeklyTarget,
                percentage = weeklyPct,
                subtitle = "$completedWeek / $globalWeeklyTarget",
                tone = StatSemanticTone.INDIGO
            ),
            CircularProgressMetric(
                id = "planner_monthly",
                title = strings.metricMonthlyProgress,
                completed = completedMonth,
                total = globalMonthlyTarget,
                percentage = monthlyPct,
                subtitle = "$completedMonth / $globalMonthlyTarget",
                tone = StatSemanticTone.CYAN
            )
        )

        val statusCounts = effectiveRecords.groupingBy { it.second }.eachCount()
        val totalRecCount = effectiveRecords.size.coerceAtLeast(1)
        val statusSlices = statusCounts.entries
            .sortedByDescending { it.value }
            .map { (rawStatus, count) ->
                ChartSlice(
                    label = strings.statusLabel(rawStatus),
                    count = count,
                    percentage = (count.toFloat() / totalRecCount.toFloat()) * 100f,
                    targetRoute = "planner_status",
                    filterKey = rawStatus
                )
            }

        val platformUploadBars = publishingRecords
            .groupingBy { it.platformName.ifBlank { "Other" } }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { (plat, count) ->
                ChartBarPoint(
                    label = plat,
                    value = count,
                    secondaryLabel = "$plat: $count"
                )
            }

        return CreatorOverviewStats(
            totalUniqueVideos = masterVideos.size,
            totalPlatformUploads = publishingRecords.size,
            totalPublishedVideos = publishedRecords.size,
            scheduledVideos = scheduledRecords,
            videosInProduction = inProductionVideos,
            pendingVideos = pendingRecords,
            overdueVideos = overdueRecords + overdueEvents,
            totalViews = publishingRecords.sumOf { it.views },
            totalLikes = publishingRecords.sumOf { it.likes },
            totalComments = publishingRecords.sumOf { it.comments },
            totalShares = publishingRecords.sumOf { it.shares },
            todaysUploadTarget = globalDailyTarget,
            todaysCompletedUploads = completedToday,
            remainingUploadsToday = remainingToday,
            weeklyTarget = globalWeeklyTarget,
            weeklyCompleted = completedWeek,
            monthlyTarget = globalMonthlyTarget,
            monthlyCompleted = completedMonth,
            circularMetrics = circularMetrics,
            statusSlices = statusSlices,
            platformUploadBars = platformUploadBars
        )
    }

    fun buildTargetProgressList(
        platforms: List<String>,
        publishingRecords: List<PlatformPublishingEntity>,
        uploadTargets: List<UploadTargetEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): List<PlatformTargetProgress> {
        val todayStart = PlannerDateUtils.startOfDayMillis(nowMillis)
        val todayEnd = PlannerDateUtils.endOfDayMillis(nowMillis)
        val weekStart = PlannerDateUtils.startOfWeekMillis(nowMillis)
        val monthStart = PlannerDateUtils.startOfMonthMillis(nowMillis)

        val published = publishingRecords.filter {
            it.publishingStatus.equals("Published", ignoreCase = true)
        }

        fun computeFor(platformKey: String): PlatformTargetProgress {
            val matching = if (platformKey == "ALL") {
                published
            } else {
                published.filter { it.platformName.equals(platformKey, ignoreCase = true) }
            }

            val todayRecords = matching.filter { (it.publishedDate ?: it.updatedAt) in todayStart..todayEnd }
            val weekRecords = matching.filter { (it.publishedDate ?: it.updatedAt) in weekStart..todayEnd }
            val monthRecords = matching.filter { (it.publishedDate ?: it.updatedAt) in monthStart..todayEnd }

            val dailyTgt = resolveTargetCount(
                uploadTargets, platformKey, TargetPeriodType.DAILY,
                defaultVal = if (platformKey == "ALL") 1 else 0
            )
            val weeklyTgt = resolveTargetCount(
                uploadTargets, platformKey, TargetPeriodType.WEEKLY,
                defaultVal = if (platformKey == "ALL") 5 else 0
            )
            val monthlyTgt = resolveTargetCount(
                uploadTargets, platformKey, TargetPeriodType.MONTHLY,
                defaultVal = if (platformKey == "ALL") 20 else 0
            )

            return PlatformTargetProgress(
                platformName = platformKey,
                dailyTarget = dailyTgt,
                dailyCompleted = todayRecords.size,
                dailyRemaining = (dailyTgt - todayRecords.size).coerceAtLeast(0),
                weeklyTarget = weeklyTgt,
                weeklyCompleted = weekRecords.size,
                monthlyTarget = monthlyTgt,
                monthlyCompleted = monthRecords.size,
                uniqueVideosPublishedToday = todayRecords.map { it.masterVideoId }.distinct().size,
                uniqueVideosPublishedWeek = weekRecords.map { it.masterVideoId }.distinct().size
            )
        }

        val targetPlatforms = buildList {
            add("ALL")
            val explicitPlatforms = uploadTargets
                .map { it.platformName }
                .filter { !it.equals("ALL", ignoreCase = true) }
            (platforms + explicitPlatforms).distinctBy { it.lowercase() }.forEach { add(it) }
        }

        return targetPlatforms.map { computeFor(it) }
            .filter {
                it.platformName == "ALL" ||
                    it.dailyTarget > 0 ||
                    it.weeklyTarget > 0 ||
                    it.monthlyTarget > 0 ||
                    it.monthlyCompleted > 0
            }
    }

    fun buildQueues(
        masterVideos: List<MasterVideoEntity>,
        publishingRecords: List<PlatformPublishingEntity>,
        calendarEvents: List<CalendarEventEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): QueueBuckets {
        val todayStart = PlannerDateUtils.startOfDayMillis(nowMillis)
        val todayEnd = PlannerDateUtils.endOfDayMillis(nowMillis)
        val titleMap = masterVideos.associateBy { it.id }

        val items = publishingRecords.map { rec ->
            PublishingQueueItem(
                record = rec,
                masterTitle = titleMap[rec.masterVideoId]?.title ?: rec.platformTitle,
                effectiveStatus = PlannerDateUtils.effectivePublishingStatus(rec, nowMillis)
            )
        }

        val overdueUploads = items.filter { it.effectiveStatus == "Overdue" }
        val todaysPending = items.filter { item ->
            item.effectiveStatus != "Published" &&
                item.effectiveStatus != "Overdue" &&
                (item.record.scheduledDate in todayStart..todayEnd || item.effectiveStatus == "Pending")
        }
        val upcomingUploads = items.filter { item ->
            item.effectiveStatus != "Published" &&
                (item.record.scheduledDate ?: 0L) > todayEnd
        }
        val readyToPublish = items.filter { it.effectiveStatus == "Ready" }
        val published = items.filter { it.effectiveStatus == "Published" }

        val inProduction = masterVideos.filter {
            it.productionStatus in listOf("Idea", "Planned", "In Progress", "Ready")
        }

        val overdueCal = calendarEvents.filter {
            PlannerDateUtils.effectiveCalendarStatus(it, nowMillis) == "Overdue"
        }
        val todayCal = calendarEvents.filter {
            val eff = PlannerDateUtils.effectiveCalendarStatus(it, nowMillis)
            eff != "Published" && eff != "Overdue" && it.scheduledDate in todayStart..todayEnd
        }

        val missedCount = overdueUploads.size + overdueCal.size
        val completedCount = published.size + calendarEvents.count {
            it.status.equals("Published", ignoreCase = true)
        }

        return QueueBuckets(
            todaysPending = todaysPending,
            upcomingUploads = upcomingUploads,
            overdueUploads = overdueUploads,
            inProduction = inProduction,
            readyToPublish = readyToPublish,
            published = published,
            overdueCalendarTasks = overdueCal,
            todayCalendarTasks = todayCal,
            missedCount = missedCount,
            completedCount = completedCount
        )
    }

    fun buildPlatformAnalytics(
        selectedPlatform: String,
        masterVideos: List<MasterVideoEntity>,
        publishingRecords: List<PlatformPublishingEntity>,
        snapshots: List<PerformanceSnapshotEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): PlatformAnalyticsReport {
        val platformRecords = publishingRecords.filter {
            it.platformName.equals(selectedPlatform, ignoreCase = true)
        }
        if (platformRecords.isEmpty()) {
            return PlatformAnalyticsReport(platformName = selectedPlatform)
        }

        val videoMap = masterVideos.associateBy { it.id }
        val totalViews = platformRecords.sumOf { it.views }
        val totalLikes = platformRecords.sumOf { it.likes }
        val totalComments = platformRecords.sumOf { it.comments }
        val avgViews = totalViews / platformRecords.size.coerceAtLeast(1)

        val bestVideo = platformRecords.maxByOrNull { it.views }
        val lowestVideo = platformRecords.minByOrNull { it.views }

        val sevenDaysAgo = PlannerDateUtils.addDays(nowMillis, -7)
        val thirtyDaysAgo = PlannerDateUtils.addDays(nowMillis, -30)
        val platformSnapshots = snapshots.filter {
            it.platformName.equals(selectedPlatform, ignoreCase = true)
        }

        val weeklyGain = platformSnapshots
            .filter { it.snapshotDate >= sevenDaysAgo }
            .sumOf { it.viewsGained.coerceAtLeast(0L) }
        val monthlyGain = platformSnapshots
            .filter { it.snapshotDate >= thirtyDaysAgo }
            .sumOf { it.viewsGained.coerceAtLeast(0L) }

        val weeklyPct = if (totalViews > weeklyGain && totalViews > 0) {
            (weeklyGain.toFloat() / (totalViews - weeklyGain).coerceAtLeast(1L).toFloat()) * 100f
        } else if (weeklyGain > 0) 100f else 0f

        val monthlyPct = if (totalViews > monthlyGain && totalViews > 0) {
            (monthlyGain.toFloat() / (totalViews - monthlyGain).coerceAtLeast(1L).toFloat()) * 100f
        } else if (monthlyGain > 0) 100f else 0f

        val topicGroups = platformRecords.groupBy { rec ->
            val video = videoMap[rec.masterVideoId]
            (video?.mainTopic?.ifBlank { video.category } ?: "General").trim()
        }

        val topTopics = topicGroups.entries.map { (topic, recs) ->
            val sumViews = recs.sumOf { it.views }
            val cat = videoMap[recs.first().masterVideoId]?.category ?: "General"
            val recIds = recs.map { it.id }.toSet()
            val topicSnaps = platformSnapshots.filter { it.publishingRecordId in recIds }
            val avgGrowth = if (topicSnaps.isNotEmpty()) {
                topicSnaps.map { it.growthPercentage }.average().toFloat()
            } else 0f
            TopicSignalSummary(
                topic = topic,
                category = cat,
                uploadCount = recs.size,
                totalViews = sumViews,
                avgViews = sumViews / recs.size.coerceAtLeast(1),
                avgGrowthPct = avgGrowth,
                bestPlatform = selectedPlatform
            )
        }.sortedByDescending { it.avgViews }

        val categoryBars = platformRecords
            .groupBy { rec -> videoMap[rec.masterVideoId]?.category?.ifBlank { "General" } ?: "General" }
            .entries
            .map { (cat, recs) ->
                val viewsInt = recs.sumOf { it.views }.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                ChartBarPoint(
                    label = cat,
                    value = viewsInt,
                    secondaryLabel = "$cat: ${recs.sumOf { it.views }} views (${recs.size})"
                )
            }
            .sortedByDescending { it.value }

        return PlatformAnalyticsReport(
            platformName = selectedPlatform,
            totalUploadedVideos = platformRecords.size,
            publishedVideos = platformRecords.count { it.publishingStatus.equals("Published", ignoreCase = true) },
            totalViews = totalViews,
            totalLikes = totalLikes,
            totalComments = totalComments,
            avgViewsPerVideo = avgViews,
            bestPerformingVideo = bestVideo,
            lowestPerformingVideo = lowestVideo,
            topTopics = topTopics,
            categoryComparisonBars = categoryBars,
            weeklyGrowthViews = weeklyGain,
            weeklyGrowthPct = weeklyPct,
            monthlyGrowthViews = monthlyGain,
            monthlyGrowthPct = monthlyPct
        )
    }

    fun buildComparisonRows(
        masterVideos: List<MasterVideoEntity>,
        publishingRecords: List<PlatformPublishingEntity>,
        snapshots: List<PerformanceSnapshotEntity>
    ): List<PerformanceComparisonRow> {
        val videoMap = masterVideos.associateBy { it.id }
        val snapsByRecord = snapshots.groupBy { it.publishingRecordId }

        return publishingRecords.map { rec ->
            val recSnaps = snapsByRecord[rec.id].orEmpty().sortedBy { it.snapshotDate }
            val latestSnap = recSnaps.lastOrNull()
            val engagements = rec.likes + rec.comments + rec.shares
            val engRate = if (rec.views > 0L) (engagements.toFloat() / rec.views.toFloat()) * 100f else 0f
            PerformanceComparisonRow(
                publishingRecord = rec,
                masterVideoTitle = videoMap[rec.masterVideoId]?.title ?: rec.platformTitle,
                views = rec.views,
                likes = rec.likes,
                comments = rec.comments,
                shares = rec.shares,
                followersGained = rec.followersGained,
                latestViewsGained = latestSnap?.viewsGained ?: 0L,
                latestGrowthPct = latestSnap?.growthPercentage ?: 0f,
                engagementRatePct = (engRate * 10f).roundToInt() / 10f,
                snapshotCount = recSnaps.size
            )
        }
    }

    fun buildSnapshotTrendLine(
        snapshots: List<PerformanceSnapshotEntity>,
        filterMasterVideoId: Long? = null,
        filterPlatform: String? = null
    ): List<ChartLinePoint> {
        val filtered = snapshots.filter { snap ->
            (filterMasterVideoId == null || snap.masterVideoId == filterMasterVideoId) &&
                (filterPlatform.isNullOrBlank() || filterPlatform == "All" || snap.platformName.equals(filterPlatform, ignoreCase = true))
        }.sortedBy { it.snapshotDate }

        if (filtered.isEmpty()) return emptyList()

        // Group by day label to produce clean chronological points
        return filtered.takeLast(12).map { snap ->
            val dateLabel = PlannerDateUtils.formatShortDate(snap.snapshotDate)
            ChartLinePoint(
                label = dateLabel,
                value = snap.views.coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
                tooltipDetail = "${snap.platformName} ($dateLabel): ${snap.views} views (+${snap.viewsGained})"
            )
        }
    }

    private fun resolveTargetCount(
        targets: List<UploadTargetEntity>,
        platformName: String,
        periodType: TargetPeriodType,
        defaultVal: Int
    ): Int {
        return targets.firstOrNull {
            it.platformName.equals(platformName, ignoreCase = true) &&
                it.targetType.equals(periodType.key, ignoreCase = true)
        }?.targetCount ?: defaultVal
    }
}
