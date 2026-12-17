package com.example.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.local.entity.TargetPeriodType

interface PlannerStrings {
    val language: AppLanguage

    // Main Module & 7 Submodules
    val navPlanner: String
    val screenTitlePlanner: String
    val plannerSubtitle: String
    val subOverview: String
    val subCalendar: String
    val subVideoManager: String
    val subPerformance: String
    val subPlatformIntelligence: String
    val subRecommendations: String
    val subTargetsQueues: String

    // Reminder Strip & Actions
    val reminderOverdueBanner: (Int) -> String
    val reminderPendingTodayBanner: (Int) -> String
    val addMasterVideo: String
    val addCalendarTask: String
    val addPlatformPublish: String
    val updatePerformanceAction: String
    val addTargetAction: String
    val addTrendAction: String
    val importFromExisting: String
    val rescheduleAction: String
    val markPublishedAction: String
    val confirmPublishTitle: String
    val confirmPublishMessage: (String, String) -> String
    val confirmPublishButton: String
    val deleteConfirmTitle: String
    val deleteConfirmMessage: (String) -> String

    // 1. Creator Overview
    val overviewUniqueVsUploadsBannerTitle: String
    val overviewUniqueVsUploadsBannerBody: (uniqueCount: Int, uploadCount: Int) -> String
    val metricUniqueVideos: String
    val metricPlatformUploads: String
    val metricPublishedUploads: String
    val metricScheduledUploads: String
    val metricInProduction: String
    val metricPendingVideos: String
    val metricOverdueVideos: String
    val metricTotalViews: String
    val metricTotalLikes: String
    val metricTotalComments: String
    val metricTodayTarget: String
    val metricTodayCompleted: String
    val metricRemainingToday: String
    val metricWeeklyProgress: String
    val metricMonthlyProgress: String
    val chartUploadDistributionTitle: String
    val chartUploadDistributionSubtitle: String
    val chartStatusBreakdownTitle: String
    val chartStatusBreakdownSubtitle: String
    val targetRingsTitle: String
    val targetRingsSubtitle: String

    // 2. Content Calendar
    val calendarDaily: String
    val calendarWeekly: String
    val calendarMonthly: String
    val calendarPrev: String
    val calendarNext: String
    val calendarToday: String
    val calendarOverdueWarning: String
    val calendarEmptyTitle: String
    val calendarEmptySubtitle: String
    val filterPlatform: String
    val filterStatus: String
    val filterPriority: String
    val filterCategory: String
    val filterDateWindow: String
    val fieldVideoName: String
    val fieldTopic: String
    val fieldScheduledDate: String
    val fieldScheduledTime: String
    val fieldTaskType: String
    val fieldPriority: String
    val fieldNotes: String
    val dateToday: String
    val dateTomorrow: String
    val dateIn3Days: String
    val dateIn7Days: String
    val dateYesterdayOverdue: String

    // Task Types & Statuses
    fun taskTypeLabel(raw: String): String
    fun statusLabel(raw: String): String
    fun priorityLabel(raw: String): String
    fun formatLabel(raw: String): String
    fun videoTypeLabel(raw: String): String
    fun trendStatusLabel(raw: String): String
    fun targetPeriodLabel(period: TargetPeriodType): String

    // 3. Video Manager & Multi-Platform Publishing
    val videoManagerEmptyTitle: String
    val videoManagerEmptySubtitle: String
    val createFromIdeaOption: String
    val createFromTitleOption: String
    val linkExistingTitleLabel: String
    val linkExistingNoteLabel: String
    val linkExistingIdeaLabel: String
    val noLinkedRecord: String
    val linkedAssetsSummary: (hasTitle: Boolean, hasNote: Boolean, hasIdea: Boolean) -> String
    val fieldMainTitle: String
    val fieldAltTitles: String
    val fieldDescription: String
    val fieldHashtags: String
    val fieldSeoTags: String
    val fieldScript: String
    val fieldThumbnailConcept: String
    val fieldMainTopic: String
    val fieldSubtopic: String
    val fieldContentFormat: String
    val fieldVideoType: String
    val fieldResearchNotes: String
    val multiPlatformSectionTitle: String
    val multiPlatformIndependenceHint: String
    val noPlatformUploadsYet: String
    val fieldPlatformTitle: String
    val fieldPlatformDescription: String
    val fieldPlatformThumbnail: String
    val fieldVideoUrl: String
    val platformUploadsCountBadge: (Int) -> String

    // 4. Performance Tracker
    val performanceEmptyTitle: String
    val performanceEmptySubtitle: String
    val manualTrackingNotice: String
    val selectVideoFilter: String
    val metricCurrentViews: String
    val metricPreviousViews: String
    val metricViewsGained: String
    val metricGrowthPct: String
    val metricShares: String
    val metricFollowersGained: String
    val metricEngagementRate: String
    val snapshotHistoryTitle: String
    val snapshotHistoryEmpty: String
    val performanceTrendChartTitle: String
    val performanceTrendChartSubtitle: String
    val crossPlatformComparisonTitle: String
    val crossPlatformComparisonSubtitle: String
    val snapshotNotesLabel: String

    // 5. Platform Intelligence & 9. Manual Trend Research
    val platformSelectorLabel: String
    val platformAvgViews: String
    val platformBestVideo: String
    val platformLowestVideo: String
    val platformWeeklyGrowth: String
    val platformMonthlyGrowth: String
    val platformTopTopicsTitle: String
    val platformCategoryCompareTitle: String
    val platformNoUploadsForSelected: String
    val manualTrendsSectionTitle: String
    val manualTrendsSectionSubtitle: String
    val manualTrendsBadge: String
    val manualTrendsEmptyTitle: String
    val manualTrendsEmptySubtitle: String
    val fieldTrendTopic: String
    val fieldResearchSource: String
    val fieldTrendDescription: String
    val fieldPotentialAngle: String
    val convertTrendToIdea: String
    val convertTrendToVideo: String

    // 6. Smart Recommendations & 12. Conversion Workflow
    val recommendationsSignalHeader: String
    val insufficientDataTitle: String
    val insufficientDataDefaultReason: String
    val insufficientDataNoViewsReason: String
    val strongTopicsLabel: String
    val growingTopicsLabel: String
    val weakTopicsLabel: String
    val bestFormatsLabel: String
    val contentGapsLabel: String
    val recWhySuggested: String
    val recInspiredBy: String
    val recPositiveSignalPlatform: String
    val recAlternativeAngle: String
    val recSuggestedFormat: String
    val convertToIdeaBtn: String
    val convertToTitleBtn: String
    val convertToScriptBtn: String
    val convertToProjectBtn: String
    val convertToCalendarBtn: String

    // 7. Daily & Weekly Targets + 11. Pending & Missed Queues
    val targetsSectionTitle: String
    val targetsSectionSubtitle: String
    val globalTargetLabel: String
    val targetTodayStatus: (completed: Int, target: Int, remaining: Int) -> String
    val targetWeeklyStatus: (completed: Int, target: Int) -> String
    val targetMonthlyStatus: (completed: Int, target: Int) -> String
    val uniqueVsTotalTargetNote: (uniqueToday: Int, uploadsToday: Int) -> String
    val manualConfirmRuleNote: String
    val queueSectionTitle: String
    val queueMissedVsCompleted: (missed: Int, completed: Int) -> String
    val queueTodaysPending: String
    val queueUpcoming: String
    val queueOverdue: String
    val queueInProduction: String
    val queueReadyToPublish: String
    val queuePublished: String
    val queueEmptyBucket: String

    // Dynamic Recommendation Templates
    fun recAngleWhyStrong(topic: String, avgViews: Long): String
    fun recAngleWhyGrowing(topic: String, growthPct: Float): String
    fun recAngleWhyGap(topic: String, missingFormat: String): String
    fun recAngleTitle(topic: String, formatLabel: String): String
    fun recAngleDesc(formatLabel: String, platform: String): String

    // Feedback Toasts
    val fbMasterVideoSaved: String
    val fbMasterVideoDeleted: String
    val fbMasterVideoCreatedFromIdea: String
    val fbMasterVideoCreatedFromTitle: String
    val fbPublishRecordSaved: String
    val fbPublishRecordDeleted: String
    val fbMarkedPublished: String
    val fbSnapshotSaved: String
    val fbCalendarEventSaved: String
    val fbCalendarEventRescheduled: String
    val fbCalendarEventDeleted: String
    val fbTargetSaved: String
    val fbTargetDeleted: String
    val fbTrendSaved: String
    val fbTrendDeleted: String
    val fbConvertedToIdea: String
    val fbConvertedToTitle: String
    val fbConvertedToScript: String
    val fbConvertedToProject: String
    val fbConvertedToCalendar: String
    val fbTrendConvertedToVideo: String
}

val LocalPlannerStrings = staticCompositionLocalOf<PlannerStrings> { HindiPlannerStrings }

fun plannerStringsForLanguage(language: AppLanguage): PlannerStrings = when (language) {
    AppLanguage.HINDI -> HindiPlannerStrings
    AppLanguage.ENGLISH -> EnglishPlannerStrings
}
