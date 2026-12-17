package com.example.ui.i18n

import com.example.data.local.entity.TargetPeriodType

object EnglishPlannerStrings : PlannerStrings {
    override val language: AppLanguage = AppLanguage.ENGLISH

    // Main Module & 7 Submodules
    override val navPlanner: String = "Planner"
    override val screenTitlePlanner: String = "Creator Planner Studio"
    override val plannerSubtitle: String = "Calendar, multi-platform publishing, performance & targets"
    override val subOverview: String = "Overview"
    override val subCalendar: String = "Calendar"
    override val subVideoManager: String = "Videos"
    override val subPerformance: String = "Performance"
    override val subPlatformIntelligence: String = "Platform"
    override val subRecommendations: String = "Insights"
    override val subTargetsQueues: String = "Targets"

    // Reminder Strip & Actions
    override val reminderOverdueBanner: (Int) -> String = { count ->
        "$count upload(s) or task(s) are overdue — review or reschedule"
    }
    override val reminderPendingTodayBanner: (Int) -> String = { count ->
        "$count pending upload(s) or tasks scheduled for today"
    }
    override val addMasterVideo: String = "New Master Video"
    override val addCalendarTask: String = "Schedule Task"
    override val addPlatformPublish: String = "Add Platform Upload"
    override val updatePerformanceAction: String = "Update Performance"
    override val addTargetAction: String = "Set Target"
    override val addTrendAction: String = "Log Trend Research"
    override val importFromExisting: String = "Create from Idea / Title"
    override val rescheduleAction: String = "Reschedule"
    override val markPublishedAction: String = "Confirm Published"
    override val confirmPublishTitle: String = "Confirm Upload Published"
    override val confirmPublishMessage: (String, String) -> String = { title, platform ->
        "Confirm that \"$title\" has been published on $platform?"
    }
    override val confirmPublishButton: String = "Yes, Published"
    override val deleteConfirmTitle: String = "Confirm Deletion"
    override val deleteConfirmMessage: (String) -> String = { name ->
        "Are you sure you want to delete \"$name\"?"
    }

    // 1. Creator Overview
    override val overviewUniqueVsUploadsBannerTitle: String = "Unique Videos vs Platform Uploads"
    override val overviewUniqueVsUploadsBannerBody: (Int, Int) -> String = { uniqueCount, uploadCount ->
        "You have $uniqueCount unique Master Video(s) across $uploadCount independent Platform Upload record(s)."
    }
    override val metricUniqueVideos: String = "Unique Videos"
    override val metricPlatformUploads: String = "Platform Uploads"
    override val metricPublishedUploads: String = "Published"
    override val metricScheduledUploads: String = "Scheduled"
    override val metricInProduction: String = "In Production"
    override val metricPendingVideos: String = "Pending"
    override val metricOverdueVideos: String = "Overdue"
    override val metricTotalViews: String = "Total Views"
    override val metricTotalLikes: String = "Total Likes"
    override val metricTotalComments: String = "Total Comments"
    override val metricTodayTarget: String = "Today's Target"
    override val metricTodayCompleted: String = "Completed Today"
    override val metricRemainingToday: String = "Remaining"
    override val metricWeeklyProgress: String = "Weekly Progress"
    override val metricMonthlyProgress: String = "Monthly Progress"
    override val chartUploadDistributionTitle: String = "Uploads by Platform"
    override val chartUploadDistributionSubtitle: String = "Independent publishing records per channel"
    override val chartStatusBreakdownTitle: String = "Publishing Status Mix"
    override val chartStatusBreakdownSubtitle: String = "Planned, in-progress, scheduled, published & overdue"
    override val targetRingsTitle: String = "Upload Target Progress"
    override val targetRingsSubtitle: String = "Daily, weekly, and monthly completion rings"

    // 2. Content Calendar
    override val calendarDaily: String = "Daily"
    override val calendarWeekly: String = "Weekly"
    override val calendarMonthly: String = "Monthly"
    override val calendarPrev: String = "Prev"
    override val calendarNext: String = "Next"
    override val calendarToday: String = "Today"
    override val calendarOverdueWarning: String = "Past due — reschedule or complete"
    override val calendarEmptyTitle: String = "Nothing scheduled for this window"
    override val calendarEmptySubtitle: String = "Schedule video creation, scripting, thumbnails, editing, or publishing tasks"
    override val filterPlatform: String = "Platform"
    override val filterStatus: String = "Status"
    override val filterPriority: String = "Priority"
    override val filterCategory: String = "Category"
    override val filterDateWindow: String = "Quick Date"
    override val fieldVideoName: String = "Video Name"
    override val fieldTopic: String = "Main Topic"
    override val fieldScheduledDate: String = "Scheduled Date"
    override val fieldScheduledTime: String = "Scheduled Time (e.g. 18:00)"
    override val fieldTaskType: String = "Task Type"
    override val fieldPriority: String = "Priority"
    override val fieldNotes: String = "Notes"
    override val dateToday: String = "Today"
    override val dateTomorrow: String = "Tomorrow"
    override val dateIn3Days: String = "+3 Days"
    override val dateIn7Days: String = "+7 Days"
    override val dateYesterdayOverdue: String = "Yesterday"

    override fun taskTypeLabel(raw: String): String = raw
    override fun statusLabel(raw: String): String = raw
    override fun priorityLabel(raw: String): String = raw
    override fun formatLabel(raw: String): String = raw
    override fun videoTypeLabel(raw: String): String = raw
    override fun trendStatusLabel(raw: String): String = raw

    override fun targetPeriodLabel(period: TargetPeriodType): String = when (period) {
        TargetPeriodType.DAILY -> "Daily Target"
        TargetPeriodType.WEEKLY -> "Weekly Target"
        TargetPeriodType.MONTHLY -> "Monthly Target"
    }

    // 3. Video Manager & Multi-Platform Publishing
    override val videoManagerEmptyTitle: String = "No Master Videos yet"
    override val videoManagerEmptySubtitle: String = "Create a Master Video record and track independent uploads across multiple platforms"
    override val createFromIdeaOption: String = "Create from Saved Idea"
    override val createFromTitleOption: String = "Create from Title Bank"
    override val linkExistingTitleLabel: String = "Link Title Bank Record"
    override val linkExistingNoteLabel: String = "Link Research Note"
    override val linkExistingIdeaLabel: String = "Link Idea"
    override val noLinkedRecord: String = "None linked"
    override val linkedAssetsSummary: (Boolean, Boolean, Boolean) -> String = { hasT, hasN, hasI ->
        val parts = buildList {
            if (hasT) add("Title")
            if (hasN) add("Note")
            if (hasI) add("Idea")
        }
        if (parts.isEmpty()) "No linked assets" else "Linked: ${parts.joinToString(", ")}"
    }
    override val fieldMainTitle: String = "Master Video Title"
    override val fieldAltTitles: String = "Alternative Titles"
    override val fieldDescription: String = "Description"
    override val fieldHashtags: String = "Hashtags"
    override val fieldSeoTags: String = "SEO Tags"
    override val fieldScript: String = "Script Summary"
    override val fieldThumbnailConcept: String = "Thumbnail Concept"
    override val fieldMainTopic: String = "Main Topic"
    override val fieldSubtopic: String = "Subtopic"
    override val fieldContentFormat: String = "Content Format"
    override val fieldVideoType: String = "Video Type"
    override val fieldResearchNotes: String = "Research Notes"
    override val multiPlatformSectionTitle: String = "Multi-Platform Publishing Records"
    override val multiPlatformIndependenceHint: String = "Each platform keeps its own independent title, date, link & metrics"
    override val noPlatformUploadsYet: String = "No platform uploads linked yet"
    override val fieldPlatformTitle: String = "Platform-Specific Title"
    override val fieldPlatformDescription: String = "Platform Description"
    override val fieldPlatformThumbnail: String = "Platform Thumbnail Note"
    override val fieldVideoUrl: String = "Platform Video URL"
    override val platformUploadsCountBadge: (Int) -> String = { "$it platform upload(s)" }

    // 4. Performance Tracker
    override val performanceEmptyTitle: String = "No platform uploads to track"
    override val performanceEmptySubtitle: String = "Add a platform upload in Video Manager first, then log manual performance snapshots over time"
    override val manualTrackingNotice: String = "Manual performance entry — metrics stay local from your saved snapshots"
    override val selectVideoFilter: String = "Select Video for Cross-Platform Comparison"
    override val metricCurrentViews: String = "Current Views"
    override val metricPreviousViews: String = "Previous Views"
    override val metricViewsGained: String = "Views Gained"
    override val metricGrowthPct: String = "Growth %"
    override val metricShares: String = "Shares"
    override val metricFollowersGained: String = "Followers Gained"
    override val metricEngagementRate: String = "Engagement Rate"
    override val snapshotHistoryTitle: String = "Snapshot History"
    override val snapshotHistoryEmpty: String = "No snapshots yet — tap 'Update Performance' to record a dated snapshot"
    override val performanceTrendChartTitle: String = "Views Progression Trend"
    override val performanceTrendChartSubtitle: String = "Dated manual snapshot growth over time"
    override val crossPlatformComparisonTitle: String = "Cross-Platform Comparison"
    override val crossPlatformComparisonSubtitle: String = "Compare how the same Master Video performs across platforms"
    override val snapshotNotesLabel: String = "Snapshot Notes"

    // 5. Platform Intelligence & 9. Manual Trend Research
    override val platformSelectorLabel: String = "Select Platform for Intelligence"
    override val platformAvgViews: String = "Avg Views / Video"
    override val platformBestVideo: String = "Best Performing Video"
    override val platformLowestVideo: String = "Lowest Performing Video"
    override val platformWeeklyGrowth: String = "Weekly Snapshot Gain"
    override val platformMonthlyGrowth: String = "Monthly Snapshot Gain"
    override val platformTopTopicsTitle: String = "Top Performing Topics"
    override val platformCategoryCompareTitle: String = "Category Performance Comparison"
    override val platformNoUploadsForSelected: String = "No uploads recorded for this platform yet"
    override val manualTrendsSectionTitle: String = "Manual External Trend Research"
    override val manualTrendsSectionSubtitle: String = "Manually logged outside trends (strictly separate from your own video analytics)"
    override val manualTrendsBadge: String = "Manual Research"
    override val manualTrendsEmptyTitle: String = "No external trends logged yet"
    override val manualTrendsEmptySubtitle: String = "Record trends you spotted on platforms and turn them into ideas or master videos"
    override val fieldTrendTopic: String = "Trend Topic Name"
    override val fieldResearchSource: String = "Research Source (e.g. YouTube Trending)"
    override val fieldTrendDescription: String = "Trend Description"
    override val fieldPotentialAngle: String = "Potential Content Angle"
    override val convertTrendToIdea: String = "Create Idea"
    override val convertTrendToVideo: String = "Create Master Video"

    // 6. Smart Recommendations & 12. Conversion Workflow
    override val recommendationsSignalHeader: String = "Performance Signals From Your Data"
    override val insufficientDataTitle: String = "Insufficient Performance Data Yet"
    override val insufficientDataDefaultReason: String = "Add at least 2 Master Videos with platform uploads and record real views/snapshots so the engine can detect strong topics without inventing fake claims."
    override val insufficientDataNoViewsReason: String = "Log views or performance snapshots on at least one upload so the engine can evaluate topic and format signals."
    override val strongTopicsLabel: String = "Strong Topics"
    override val growingTopicsLabel: String = "Growing Topics"
    override val weakTopicsLabel: String = "Weak Topics"
    override val bestFormatsLabel: String = "Best Formats"
    override val contentGapsLabel: String = "Content Gaps"
    override val recWhySuggested: String = "Why Suggested"
    override val recInspiredBy: String = "Inspired By"
    override val recPositiveSignalPlatform: String = "Positive Signal Platform"
    override val recAlternativeAngle: String = "Alternative Angle"
    override val recSuggestedFormat: String = "Suggested Format"
    override val convertToIdeaBtn: String = "Idea"
    override val convertToTitleBtn: String = "Title"
    override val convertToScriptBtn: String = "Script"
    override val convertToProjectBtn: String = "Project"
    override val convertToCalendarBtn: String = "Schedule"

    // 7. Daily & Weekly Targets + 11. Pending & Missed Queues
    override val targetsSectionTitle: String = "Daily, Weekly & Monthly Upload Targets"
    override val targetsSectionSubtitle: String = "Configure global (All) and per-platform targets independently"
    override val globalTargetLabel: String = "All Platforms"
    override val targetTodayStatus: (Int, Int, Int) -> String = { comp, tgt, rem ->
        "Today: $comp / $tgt done • Remaining: $rem"
    }
    override val targetWeeklyStatus: (Int, Int) -> String = { comp, tgt ->
        "Week: $comp / $tgt"
    }
    override val targetMonthlyStatus: (Int, Int) -> String = { comp, tgt ->
        "Month: $comp / $tgt"
    }
    override val uniqueVsTotalTargetNote: (Int, Int) -> String = { uniqueToday, uploadsToday ->
        "Today: $uniqueToday unique video(s) ($uploadsToday platform upload(s))"
    }
    override val manualConfirmRuleNote: String = "Confirmation rule: Uploads are never marked published automatically without your confirmation."
    override val queueSectionTitle: String = "Pending, Missed & Production Queues"
    override val queueMissedVsCompleted: (Int, Int) -> String = { missed, comp ->
        "Missed / Overdue: $missed • Completed / Published: $comp"
    }
    override val queueTodaysPending: String = "Today's Pending"
    override val queueUpcoming: String = "Upcoming"
    override val queueOverdue: String = "Overdue / Missed"
    override val queueInProduction: String = "In Production"
    override val queueReadyToPublish: String = "Ready to Publish"
    override val queuePublished: String = "Published"
    override val queueEmptyBucket: String = "No items in this queue"

    override fun recAngleWhyStrong(topic: String, avgViews: Long): String =
        "Your videos on \"$topic\" average $avgViews views, showing strong audience interest."

    override fun recAngleWhyGrowing(topic: String, growthPct: Float): String =
        "Recent snapshots on \"$topic\" gained +${String.format("%.1f", growthPct)}% growth."

    override fun recAngleWhyGap(topic: String, missingFormat: String): String =
        "You haven't covered \"$topic\" in the \"$missingFormat\" format yet — a clear opportunity gap."

    override fun recAngleTitle(topic: String, formatLabel: String): String =
        "$topic: $formatLabel"

    override fun recAngleDesc(formatLabel: String, platform: String): String =
        "Build a focused $formatLabel angle for $platform with practical takeaways."

    // Feedback Toasts
    override val fbMasterVideoSaved: String = "Master video saved"
    override val fbMasterVideoDeleted: String = "Master video deleted"
    override val fbMasterVideoCreatedFromIdea: String = "Master video created from Idea"
    override val fbMasterVideoCreatedFromTitle: String = "Master video created from Title Bank"
    override val fbPublishRecordSaved: String = "Platform publishing record saved"
    override val fbPublishRecordDeleted: String = "Platform publishing record deleted"
    override val fbMarkedPublished: String = "Upload confirmed as published"
    override val fbSnapshotSaved: String = "Performance snapshot recorded"
    override val fbCalendarEventSaved: String = "Calendar event saved"
    override val fbCalendarEventRescheduled: String = "Calendar task rescheduled"
    override val fbCalendarEventDeleted: String = "Calendar event deleted"
    override val fbTargetSaved: String = "Upload target saved"
    override val fbTargetDeleted: String = "Upload target deleted"
    override val fbTrendSaved: String = "External trend research saved"
    override val fbTrendDeleted: String = "External trend research deleted"
    override val fbConvertedToIdea: String = "Recommendation saved to Idea Bank"
    override val fbConvertedToTitle: String = "Recommendation saved to Title Bank"
    override val fbConvertedToScript: String = "Script draft created from recommendation"
    override val fbConvertedToProject: String = "Video project created from recommendation"
    override val fbConvertedToCalendar: String = "Recommendation scheduled in Content Calendar"
    override val fbTrendConvertedToVideo: String = "Master video created from Trend Research"
}
