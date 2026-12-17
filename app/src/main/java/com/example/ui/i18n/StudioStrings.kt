package com.example.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.local.entity.TitleUsageStatus
import com.example.ui.analytics.DateRangeFilter
import com.example.ui.viewmodel.ThemeMode

/**
 * Centralized translation dictionary for Creator Notes Studio.
 * All built-in UI text reads from this interface while user-authored content
 * (notes, ideas, titles, descriptions, hashtags, tags, scripts, custom platforms)
 * is never modified or auto-translated.
 */
interface StudioStrings {
    val language: AppLanguage

    // App Identity & Common Actions
    val appTitle: String
    val appTagline: String
    val save: String
    val cancel: String
    val delete: String
    val edit: String
    val done: String
    val copy: String
    val share: String
    val reset: String
    val view: String
    val openArrow: String
    val openFilteredViewDesc: String
    val searchContentDesc: String
    val clearSearchContentDesc: String
    val createNewContentDesc: String
    val allLabel: String
    val statusLabel: String
    val platformLabel: String
    val categoryLabel: String
    val customBadge: String
    val totalLabel: String

    // Navigation & Top Bar
    val navDashboard: String
    val navNotes: String
    val navIdeas: String
    val navTitles: String
    val navTracker: String
    val navPlanner: String
    val navScripts: String
    val navSettings: String
    val screenTitleDashboard: String
    val screenTitleNotes: String
    val screenTitleIdeas: String
    val screenTitleTitles: String
    val screenTitleScripts: String
    val screenTitleProduction: String
    val screenTitlePlanner: String
    val screenTitleAiAssistant: String
    val screenTitleResearch: String
    val screenTitleTasks: String
    val screenTitleGlobalSearch: String
    val screenTitleSettings: String
    val actionGlobalSearch: String
    val actionAiAssistant: String
    val actionMore: String
    val menuScriptWriter: String
    val menuResearchThumbs: String
    val menuTasksResources: String
    val menuSettingsApk: String

    // Dashboard Screen
    val quickActionNote: String
    val quickActionIdea: String
    val quickActionTitle: String
    val quickActionAiTools: String
    val studioAnalyticsTitle: String
    val studioAnalyticsSubtitle: String
    val resetAnalyticsFiltersDesc: String
    val timeWindowLabel: String
    val categoryFolderFilterLabel: String
    val goalCompletionTitle: String
    val goalCompletionSubtitle: String
    val contentTrendTitle: String
    val contentTrendSubtitle: String
    val contentBreakdownTitle: String
    val contentBreakdownSubtitle: String
    val chartDistPlatformTitle: String
    val chartDistPlatformSubtitle: String
    val chartVideoStatusTitle: String
    val chartVideoStatusSubtitle: String
    val chartNotesCategoryTitle: String
    val chartNotesCategorySubtitle: String
    val chartIdeasPriorityTitle: String
    val chartIdeasPrioritySubtitle: String
    val activityOutputTitle: String
    val activityOutputSubtitle: String
    val chartWeeklyContentTitle: String
    val chartWeeklyContentSubtitle: String
    val chartMonthlyContentTitle: String
    val chartMonthlyContentSubtitle: String
    val chartWeeklyTasksTitle: String
    val chartWeeklyTasksSubtitle: String
    val chartPlatformContentTitle: String
    val chartPlatformContentSubtitle: String
    val titleUsageAnalyticsTitle: String
    val titleUsageNoPackages: String
    val openBankAction: String
    val chartUsedVsUnusedTitle: String
    val chartUsedVsUnusedSubtitle: String
    val chartComponentUsageTitle: String
    val chartComponentUsageSubtitle: String
    val chartPlatformTitleUsageTitle: String
    val chartPlatformTitleUsageSubtitle: String
    val funnelTitle: String
    val funnelEmptySubtitle: String
    val legendUsed: String
    val legendPartial: String
    val legendUnused: String
    val chartNoRecordsYet: String
    val zeroItemsLoggedPeriod: String
    val pinnedNotesSubtitle: String
    val viewAllAction: String
    val pinnedContentDesc: String
    val upcomingScheduleTitle: String
    val upcomingScheduleSubtitle: String
    val pipelineAction: String
    val noScheduledVideosTitle: String
    val noScheduledVideosSubtitle: String
    val openTrackerAction: String
    val unscheduledLabel: String

    // Analytics Calculator Strings
    val metricTotalNotes: String
    val metricTotalIdeas: String
    val metricTotalTitles: String
    val metricTotalScripts: String
    val metricVideoProjects: String
    val metricPublishedVideos: String
    val metricPendingTasks: String
    val metricCompletedTasks: String
    val zeroPctPipeline: String
    val noTasksYet: String
    val ringVideoProduction: String
    val ringTaskCompletion: String
    val ringWeeklyGoal: String
    val ringMonthlyGoal: String
    val ringScriptCompletion: String
    val ringNoActiveProjects: String
    val ringNoTasksAdded: String
    val ringNoScriptsYet: String
    val ringTitlePackageUsage: String
    val ringUnusedTitles: String
    val ringPartiallyUsed: String
    val ringNoTitlesSaved: String
    val componentTitles: String
    val componentDescriptions: String
    val componentHashtags: String
    val componentSeoTags: String
    val unspecifiedLabel: String
    val uncategorizedLabel: String
    val statusPublished: String
    val statusInProgress: String
    val statusDraft: String
    val statusReady: String
    val statusIdea: String
    val statusScheduled: String
    val statusDelayed: String
    val statusCompleted: String
    val statusConverted: String
    val statusConcept: String
    val priorityHigh: String
    val priorityMedium: String
    val priorityLow: String

    // Notes Screen
    val notesSearchPlaceholder: String
    val favoritesLabel: String
    val archivedLabel: String
    val activeLabel: String
    val noArchivedNotesTitle: String
    val noNotesFoundTitle: String
    val notesEmptySubtitle: String
    val createNoteLabel: String
    val editNoteLabel: String
    val deleteNoteTitle: String
    val pinNoteDesc: String
    val favoriteNoteDesc: String
    val archiveDesc: String
    val noteTitleLabel: String
    val noteContentLabel: String
    val folderCategoryLabel: String
    val tagsCommaLabel: String
    val pinnedChipLabel: String
    val favoriteChipLabel: String
    val labelColorTitle: String

    // Ideas Screen
    val ideasSearchPlaceholder: String
    val noIdeasTitle: String
    val ideasEmptySubtitle: String
    val captureIdeaAction: String
    val deleteIdeaTitle: String
    val convertToVideoProjectAction: String
    val ideaConvertedToast: String
    val captureVideoIdeaTitle: String
    val editIdeaTitle: String
    val ideaTitleInputLabel: String
    val ideaDescInputLabel: String
    val priorityLabel: String
    val targetAudienceLabel: String
    val potentialValueLabel: String
    val ideaResearchNotesLabel: String

    // Title & Description Bank Screen
    val titlesSearchPlaceholder: String
    val summaryTotalPackages: String
    val summaryUnused: String
    val summaryPartiallyUsed: String
    val summaryFullyUsed: String
    val customizeChipLabel: String
    val customizePlatformsDesc: String
    val noTitlesTitle: String
    val noTitlesEmptyDbSubtitle: String
    val noTitlesFilteredSubtitle: String
    val addTitlePackageAction: String
    val resetFiltersAction: String
    val deleteTitlePackageTitle: String
    val altPrefixLabel: String
    val titleCopyBtn: String
    val descCopyBtn: String
    val hashtagsCopyBtn: String
    val tagsCopyBtn: String
    val copyAllBtn: String
    val useTitleBtn: String
    val undoUsageBtn: String
    val showIndividualTrackingDesc: String
    val hideIndividualTrackingDesc: String
    val individualComponentUsageTitle: String
    val compTitleUsed: String
    val compDescUsed: String
    val compHashtagsUsed: String
    val compSeoTagsUsed: String
    val markAllAsUsedBtn: String
    val resetUnusedBtn: String
    val copiedToastSuffix: String
    val clipLabelTitle: String
    val clipLabelDescription: String
    val clipLabelHashtags: String
    val clipLabelSeoTags: String
    val clipLabelFullPackage: String
    val showMoreLabel: String
    val showLessLabel: String
    val readFullDescriptionLabel: String
    val fullDescriptionViewerTitle: String
    val closeLabel: String
    val copyDescriptionFullBtn: String
    val collapseFiltersLabel: String
    val expandFiltersLabel: String
    val collapseFiltersDesc: String
    val expandFiltersDesc: String
    val viewFullPackageDesc: String
    fun collapsedFilterSummary(shownCount: Int, platformLabel: String): String

    // Title Bank Dialogs & Custom Platform Management
    val saveTitleDescDialogTitle: String
    val editTitlePackageDialogTitle: String
    val primaryVideoTitleLabel: String
    val alternativeTitlesLabel: String
    val videoDescriptionLabel: String
    val hashtagsHintLabel: String
    val seoSearchTagsHintLabel: String
    val selectPlatformTitle: String
    val confirmTitleUsageTitle: String
    val confirmTitleUsageQuestion: String
    val confirmTitleUsageInfo: String
    val confirmUsageBtn: String
    val markAsUnusedTitle: String
    val revertToUnusedBtn: String
    val customizePlatformsTitle: String
    val customizePlatformsDescription: String
    val newPlatformInputLabel: String
    val addPlatformDesc: String
    val noCustomPlatformsAdded: String
    val editCustomPlatformTitle: String
    val platformNameLabel: String
    val saveNameBtn: String
    val deletePlatformBtn: String
    val reassignRecordsOption: String

    // Production Tracker & Calendar
    val workflowStagesTab: String
    val contentCalendarTab: String
    val noProjectsMatchTitle: String
    val projectsEmptySubtitle: String
    val clearFilterAction: String
    val newVideoProjectAction: String
    val noScheduledDatesTitle: String
    val noScheduledDatesSubtitle: String
    val newProjectAction: String
    val editScheduleDesc: String
    val deleteProjectTitle: String
    val prevStageBtn: String
    val nextStageBtn: String
    val editProjectTitle: String
    val videoProjectTitleLabel: String
    val stageInputLabel: String
    val scheduleInDaysLabel: String
    val productionNotesLabel: String

    // Script Writer Screen
    val scriptsSearchPlaceholder: String
    val noScriptsTitle: String
    val scriptsEmptySubtitle: String
    val writeScriptAction: String
    val copyFullScriptBtn: String
    val fullScriptCopiedToast: String
    val deleteScriptTitle: String
    val newScriptTitle: String
    val editScriptTitle: String
    val videoTitleLabel: String
    val languageLabel: String
    val hookInputLabel: String
    val introInputLabel: String
    val mainContentInputLabel: String
    val importantPointsInputLabel: String
    val conclusionInputLabel: String
    val ctaInputLabel: String
    val thumbnailTextIdeaLabel: String
    val targetDurationLabel: String
    val saveScriptBtn: String

    // Research & Thumbnails Screen
    val tabCompetitorResearch: String
    val tabThumbnails: String
    val noResearchTitle: String
    val researchEmptySubtitle: String
    val addResearchAction: String
    val editResearchTitle: String
    val deleteResearchTitle: String
    val creatorChannelLabel: String
    val videoTopicLabel: String
    val whatILearnedLabel: String
    val strongPointsLabel: String
    val newOpportunityLabel: String
    val noThumbsTitle: String
    val thumbsEmptySubtitle: String
    val newThumbPlanAction: String
    val editThumbnailTitle: String
    val deleteThumbnailTitle: String
    val thumbBoldTextLabel: String
    val designConceptLabel: String
    val colorComboLabel: String
    val thumbnailTextPrefix: String
    val conceptPrefix: String
    val colorsPrefix: String
    val strengthsPrefix: String
    val opportunityPrefix: String

    // Tasks & Resources Screen
    val tabTaskChecklist: String
    val tabCreatorResources: String
    val allTasksCompletedTitle: String
    val noTasksFoundTitle: String
    val tasksEmptySubtitle: String
    val addTaskAction: String
    val addCreatorTaskTitle: String
    val editTaskTitle: String
    val taskTitleLabel: String
    val detailsOptionalLabel: String
    val deleteTaskTitle: String
    val noResourcesTitle: String
    val resourcesEmptySubtitle: String
    val addResourceAction: String
    val editResourceTitle: String
    val deleteResourceTitle: String
    val resourceTitleLabel: String
    val urlHintLabel: String
    val descriptionLabel: String
    val openLinkDesc: String

    // AI Assistant Screen
    val aiAssistantHeaderTitle: String
    val aiAssistantHeaderSubtitle: String
    val aiSettingsDesc: String
    val selectCreatorToolLabel: String
    val topicConceptLabel: String
    val topicConceptPlaceholder: String
    val languagePlaceholder: String
    val desiredToneLabel: String
    val extraInstructionsLabel: String
    val extraInstructionsPlaceholder: String
    val generatingWithAi: String
    val generateResultsBtn: String
    val generatedOutputTitle: String
    val saveOutputDirectlyTo: String
    val savedToNotesToast: String
    val savedToIdeasToast: String
    val savedToTitlesToast: String
    val aiTipFallback: String
    val copiedClipboardToast: String

    // Global Search Screen
    val globalSearchPlaceholder: String
    val globalSearchEmptyTitle: String
    val globalSearchEmptySubtitle: String
    val noResultsFoundTitle: String

    // Settings Screen
    val appLanguageTitle: String
    val appLanguageSubtitle: String
    val downloadApkTitle: String
    val downloadApkDescription: String
    val darkThemeTitle: String
    val darkThemeSubtitle: String
    val dashboardGoalsTitle: String
    val dashboardGoalsSubtitle: String
    val weeklyGoalLabel: String
    val monthlyGoalLabel: String
    val saveContentGoalsBtn: String
    val geminiConfigTitle: String
    val geminiConfigDescription: String
    val geminiApiKeyLabel: String
    val saveAiConfigBtn: String
    val apiKeySavedToast: String
    val backupManagementTitle: String
    val backupManagementDescription: String
    val exportJsonBtn: String
    val importJsonBtn: String
    val clearAllDataBtn: String
    val appInfoTitle: String
    val appVersionLine: String
    val appArchLine: String
    val appOfflineLine: String
    val exportedBackupTitle: String
    val exportedBackupSubtitle: String
    val shareBackupChooserTitle: String
    val backupJsonCopiedToast: String
    val importBackupTitle: String
    val importBackupSubtitle: String
    val importJsonPlaceholder: String
    val restoreBtn: String
    val clearAllDialogTitle: String
    val clearAllDialogMessage: String
    val yesDeleteAllBtn: String
    val allDataClearedToast: String

    // ViewModel & Repository Feedback Messages
    val feedbackGoalsUpdated: String
    val feedbackNoteCreated: String
    val feedbackNoteUpdated: String
    val feedbackNoteDeleted: String
    val feedbackNoteArchived: String
    val feedbackNoteRestored: String
    val feedbackTitleSaved: String
    val feedbackTitleUpdated: String
    val feedbackTitleDeleted: String
    val feedbackTitleMarkedUsed: String
    val feedbackTitleRevertedUnused: String
    val feedbackIdeaSaved: String
    val feedbackIdeaUpdated: String
    val feedbackIdeaDeleted: String
    val feedbackScriptSaved: String
    val feedbackScriptUpdated: String
    val feedbackScriptDeleted: String
    val feedbackProjectCreated: String
    val feedbackProjectUpdated: String
    val feedbackProjectDeleted: String
    val feedbackResearchAdded: String
    val feedbackResearchUpdated: String
    val feedbackResearchDeleted: String
    val feedbackThumbSaved: String
    val feedbackThumbUpdated: String
    val feedbackThumbDeleted: String
    val feedbackTaskAdded: String
    val feedbackTaskUpdated: String
    val feedbackTaskDeleted: String
    val feedbackResourceAdded: String
    val feedbackResourceUpdated: String
    val feedbackResourceDeleted: String
    val feedbackOperationFailed: String
    val feedbackPlatformEmpty: String
    val feedbackBuiltInProtected: String
    val dateUnavailable: String
    val dateNotRecorded: String

    // Parameterized Formatters
    fun languageChangedFeedback(lang: AppLanguage): String
    fun dateRangeLabel(range: DateRangeFilter): String
    fun themeModeLabel(mode: ThemeMode): String
    fun noteFolderLabel(folderKey: String): String
    fun priorityLabel(priorityKey: String): String
    fun priorityChipLabel(priorityKey: String): String
    fun statusBadgeLabel(statusKey: String): String
    fun titleUsageLabel(status: TitleUsageStatus): String
    fun titleUsageBadge(status: TitleUsageStatus, usedCount: Int): String
    fun productionStageLabel(stage: Int): String
    fun aiToolLabel(toolKey: String): String
    fun aiToneLabel(toneKey: String): String
    fun pinnedNotesHeader(count: Int): String
    fun wordsCount(count: Int): String
    fun wordsCharsCount(words: Int, chars: Int): String
    fun stageCounterBadge(stage: Int): String
    fun workflowStagesCount(count: Int): String
    fun tabResearchCount(count: Int): String
    fun tabThumbnailsCount(count: Int): String
    fun tabTaskChecklistCount(pendingCount: Int): String
    fun tabResourcesCount(count: Int): String
    fun allCountLabel(count: Int): String
    fun pendingCountLabel(count: Int): String
    fun completedCountLabel(count: Int): String
    fun unusedCountLabel(count: Int): String
    fun partialCountLabel(count: Int): String
    fun usedCountLabel(count: Int): String
    fun savedDateLabel(formattedDate: String): String
    fun completedUsedDateLabel(formattedDate: String): String
    fun previousUsageHistoryLabel(formattedDate: String): String
    fun trackPartsLabel(usedCount: Int): String
    fun componentUsedTimestampLabel(formattedDate: String): String
    fun componentLastUsedTimestampLabel(formattedDate: String): String
    fun deleteConfirmMessage(itemTitle: String): String
    fun deleteScriptConfirmMessage(title: String): String
    fun deleteResearchConfirmMessage(title: String): String
    fun deleteThumbnailConfirmMessage(title: String): String
    fun deleteResourceConfirmMessage(title: String): String
    fun revertUnusedConfirmMessage(title: String): String
    fun savedTitlesForPlatformCount(count: Int): String
    fun deletePlatformQuestion(name: String): String
    fun deletePlatformEmptyMessage(name: String): String
    fun deletePlatformHasRecordsMessage(count: Int, name: String): String
    fun retainPlatformNameLabel(name: String): String
    fun updateExistingTitlesOnRename(name: String): String
    fun addedPlatformFeedback(name: String): String
    fun updatedPlatformFeedback(name: String): String
    fun platformAlreadyExistsError(name: String): String
    fun builtInPlatformError(name: String): String
    fun deletedPlatformFeedback(name: String, reassignTarget: String?): String
    fun restoredItemsFeedback(count: Int): String
    fun globalSearchNoResultsSubtitle(query: String): String
    fun globalSearchFoundHeader(count: Int): String
    fun searchCategoryNote(folder: String): String
    val searchCategoryIdea: String
    val searchCategoryTitle: String
    val searchCategoryScript: String
    fun searchCategoryProject(stage: Int): String
    fun searchCategoryResearch(creator: String): String
    val searchCategoryThumbnail: String
    fun searchCategoryTask(category: String): String
    fun ideaAudienceLine(audience: String): String
    fun ideaValueLine(value: String): String
    fun scriptHookLine(hook: String): String
    fun aiNoticeLine(message: String): String
    fun couldNotOpenUrlToast(url: String): String
    fun titleUsageSummaryLine(used: Int, partial: Int, unused: Int): String
    fun platformBreakdownCounts(used: Int, partial: Int, unused: Int, total: Int): String
    fun funnelActiveProjectsSubtitle(total: Int): String
    fun donutTooltip(label: String, count: Int, pct: Int): String
    fun itemsCountLabel(count: Int): String
    fun barTooltipRatio(label: String, used: Int, total: Int): String
    fun trendZeroInDays(days: Int): String
    fun trendAddedInDays(count: Int, days: Int): String
    fun trendPctVsPrev(deltaPct: Int): String
    fun trendSteady(count: Int): String
    fun pctOfProjects(pct: Int): String
    fun highPriorityCount(count: Int): String
    fun pctDone(pct: Int): String
    fun stagesRatio(done: Int, total: Int): String
    fun tasksRatio(done: Int, total: Int): String
    fun items7dRatio(done: Int, target: Int): String
    fun items30dRatio(done: Int, target: Int): String
    fun readyRatio(done: Int, total: Int): String
    fun usedRatio(done: Int, total: Int): String
    fun unusedRatio(done: Int, total: Int): String
    fun partialRatio(done: Int, total: Int): String
    fun linePointTooltip(label: String, count: Int): String
}

val LocalStudioStrings = staticCompositionLocalOf<StudioStrings> { HindiStrings }

fun stringsForLanguage(language: AppLanguage): StudioStrings = when (language) {
    AppLanguage.HINDI -> HindiStrings
    AppLanguage.ENGLISH -> EnglishStrings
}
