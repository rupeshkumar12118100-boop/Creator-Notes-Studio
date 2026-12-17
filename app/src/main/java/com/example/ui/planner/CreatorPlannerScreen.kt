package com.example.ui.planner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.CalendarEventEntity
import com.example.data.local.entity.ExternalTrendEntity
import com.example.data.local.entity.MasterVideoEntity
import com.example.data.local.entity.PlatformPublishingEntity
import com.example.ui.components.StudioFilterChip
import com.example.ui.theme.StudioBorders
import com.example.ui.theme.StudioRadius
import com.example.ui.theme.StudioSpacing
import com.example.ui.theme.StudioTheme
import com.example.ui.viewmodel.CreatorViewModel

@Composable
fun CreatorPlannerScreen(
    viewModel: CreatorViewModel
) {
    val colors = StudioTheme.colors
    val pStrings = StudioTheme.plannerStrings

    val state by viewModel.plannerDashboardState.collectAsStateWithLifecycle()
    val masterVideos by viewModel.allMasterVideos.collectAsStateWithLifecycle()
    val publishingRecords by viewModel.allPublishingRecords.collectAsStateWithLifecycle()
    val snapshots by viewModel.allPerformanceSnapshots.collectAsStateWithLifecycle()
    val calendarEvents by viewModel.allCalendarEvents.collectAsStateWithLifecycle()
    val externalTrends by viewModel.allExternalTrends.collectAsStateWithLifecycle()
    val selectedPlatform by viewModel.selectedIntelligencePlatform.collectAsStateWithLifecycle()
    val selectedPerfVideoId by viewModel.selectedPerformanceVideoId.collectAsStateWithLifecycle()

    val savedTitles by viewModel.allTitles.collectAsStateWithLifecycle()
    val savedNotes by viewModel.activeNotes.collectAsStateWithLifecycle()
    val savedIdeas by viewModel.allIdeas.collectAsStateWithLifecycle()

    var activeSubmodule by remember { mutableStateOf(PlannerSubmodule.OVERVIEW) }

    // Dialog states
    var editingMasterVideo by remember { mutableStateOf<MasterVideoEntity?>(null) }
    var showMasterVideoDialog by remember { mutableStateOf(false) }
    var showImportFromExistingDialog by remember { mutableStateOf(false) }

    var publishingTargetVideoId by remember { mutableStateOf<Long?>(null) }
    var editingPublishingRecord by remember { mutableStateOf<PlatformPublishingEntity?>(null) }
    var showPublishingDialog by remember { mutableStateOf(false) }

    var snapshotTargetRecord by remember { mutableStateOf<PlatformPublishingEntity?>(null) }

    var editingCalendarEvent by remember { mutableStateOf<CalendarEventEntity?>(null) }
    var defaultCalendarDate by remember { mutableStateOf(PlannerDateUtils.startOfDayMillis(System.currentTimeMillis())) }
    var showCalendarDialog by remember { mutableStateOf(false) }

    var rescheduleEventTarget by remember { mutableStateOf<CalendarEventEntity?>(null) }
    var rescheduleRecordTarget by remember { mutableStateOf<PlatformPublishingEntity?>(null) }

    var showTargetDialog by remember { mutableStateOf(false) }

    var editingTrend by remember { mutableStateOf<ExternalTrendEntity?>(null) }
    var showTrendDialog by remember { mutableStateOf(false) }

    var confirmPublishRecordTarget by remember { mutableStateOf<PlatformPublishingEntity?>(null) }
    var confirmPublishEventTarget by remember { mutableStateOf<CalendarEventEntity?>(null) }

    var deleteMasterVideoTarget by remember { mutableStateOf<MasterVideoEntity?>(null) }
    var deletePublishTarget by remember { mutableStateOf<PlatformPublishingEntity?>(null) }
    var deleteEventTarget by remember { mutableStateOf<CalendarEventEntity?>(null) }
    var deleteTrendTarget by remember { mutableStateOf<ExternalTrendEntity?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("creator_planner_screen"),
        contentPadding = PaddingValues(StudioSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(StudioSpacing.md)
    ) {
        // Planner Subtitle & Submodule Navigation Strip (7 Submodules)
        item(key = "planner_header_and_tabs") {
            Column(verticalArrangement = Arrangement.spacedBy(StudioSpacing.sm)) {
                Text(
                    text = pStrings.plannerSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )

                val submoduleEntries = listOf(
                    Triple(PlannerSubmodule.OVERVIEW, pStrings.subOverview, Icons.Rounded.Insights),
                    Triple(PlannerSubmodule.CALENDAR, pStrings.subCalendar, Icons.Rounded.CalendarMonth),
                    Triple(PlannerSubmodule.VIDEO_MANAGER, pStrings.subVideoManager, Icons.Rounded.Movie),
                    Triple(PlannerSubmodule.PERFORMANCE, pStrings.subPerformance, Icons.Rounded.PendingActions),
                    Triple(PlannerSubmodule.PLATFORM_INTELLIGENCE, pStrings.subPlatformIntelligence, Icons.Rounded.Public),
                    Triple(PlannerSubmodule.RECOMMENDATIONS, pStrings.subRecommendations, Icons.Rounded.AutoAwesome),
                    Triple(PlannerSubmodule.TARGETS_QUEUES, pStrings.subTargetsQueues, Icons.Rounded.TrackChanges)
                )

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.xs)
                ) {
                    submoduleEntries.forEach { (sub, label, icon) ->
                        StudioFilterChip(
                            selected = activeSubmodule == sub,
                            onClick = { activeSubmodule = sub },
                            label = label,
                            leadingIcon = icon,
                            modifier = Modifier.testTag("planner_tab_${sub.name.lowercase()}")
                        )
                    }
                }
            }
        }

        // In-App Reminder Banner for Overdue & Today's Pending Tasks/Uploads
        val overdueTotal = state.queues.overdueUploads.size + state.queues.overdueCalendarTasks.size
        val pendingTodayTotal = state.queues.todaysPending.size + state.queues.todayCalendarTasks.size
        if (overdueTotal > 0 || pendingTodayTotal > 0) {
            item(key = "planner_reminder_banner") {
                val isOverdue = overdueTotal > 0
                val bannerColor = if (isOverdue) colors.error else colors.warning
                Surface(
                    shape = RoundedCornerShape(StudioRadius.md),
                    color = bannerColor.copy(alpha = 0.11f),
                    border = BorderStroke(StudioBorders.hairline, bannerColor.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { activeSubmodule = PlannerSubmodule.TARGETS_QUEUES }
                        .testTag("planner_reminder_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(StudioSpacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = bannerColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (isOverdue) {
                                pStrings.reminderOverdueBanner(overdueTotal)
                            } else {
                                pStrings.reminderPendingTodayBanner(pendingTodayTotal)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary
                        )
                    }
                }
            }
        }

        // Active Submodule Body
        item(key = "planner_active_submodule_${activeSubmodule.name}") {
            when (activeSubmodule) {
                PlannerSubmodule.OVERVIEW -> CreatorOverviewTab(
                    state = state,
                    onNavigateSubmodule = { activeSubmodule = it }
                )

                PlannerSubmodule.CALENDAR -> ContentCalendarTab(
                    events = calendarEvents,
                    availablePlatforms = state.availablePlatforms,
                    onAddEvent = { initialDate ->
                        defaultCalendarDate = initialDate
                        editingCalendarEvent = null
                        showCalendarDialog = true
                    },
                    onEditEvent = { ev ->
                        editingCalendarEvent = ev
                        showCalendarDialog = true
                    },
                    onRescheduleEvent = { ev -> rescheduleEventTarget = ev },
                    onConfirmPublished = { ev -> confirmPublishEventTarget = ev },
                    onDeleteEvent = { ev -> deleteEventTarget = ev }
                )

                PlannerSubmodule.VIDEO_MANAGER -> VideoManagerTab(
                    masterVideos = masterVideos,
                    publishingRecords = publishingRecords,
                    onAddMasterVideo = {
                        editingMasterVideo = null
                        showMasterVideoDialog = true
                    },
                    onCreateFromIdeaOrTitle = { showImportFromExistingDialog = true },
                    onEditMasterVideo = { video ->
                        editingMasterVideo = video
                        showMasterVideoDialog = true
                    },
                    onDeleteMasterVideo = { video -> deleteMasterVideoTarget = video },
                    onAddPlatformPublish = { video ->
                        publishingTargetVideoId = video.id
                        editingPublishingRecord = null
                        showPublishingDialog = true
                    },
                    onEditPlatformPublish = { rec ->
                        publishingTargetVideoId = rec.masterVideoId
                        editingPublishingRecord = rec
                        showPublishingDialog = true
                    },
                    onConfirmPublish = { rec -> confirmPublishRecordTarget = rec },
                    onUpdatePerformance = { rec -> snapshotTargetRecord = rec },
                    onDeletePlatformPublish = { rec -> deletePublishTarget = rec }
                )

                PlannerSubmodule.PERFORMANCE -> PerformanceTrackerTab(
                    state = state,
                    masterVideos = masterVideos,
                    snapshots = snapshots,
                    selectedMasterVideoId = selectedPerfVideoId,
                    onSelectMasterVideoId = { viewModel.setSelectedPerformanceVideoId(it) },
                    onUpdatePerformance = { rec -> snapshotTargetRecord = rec }
                )

                PlannerSubmodule.PLATFORM_INTELLIGENCE -> PlatformIntelligenceTab(
                    state = state,
                    selectedPlatform = selectedPlatform,
                    externalTrends = externalTrends,
                    onSelectPlatform = { viewModel.setSelectedIntelligencePlatform(it) },
                    onAddTrend = {
                        editingTrend = null
                        showTrendDialog = true
                    },
                    onEditTrend = { tr ->
                        editingTrend = tr
                        showTrendDialog = true
                    },
                    onDeleteTrend = { tr -> deleteTrendTarget = tr },
                    onConvertTrendToIdea = { tr -> viewModel.convertTrendToIdea(tr) },
                    onConvertTrendToMasterVideo = { tr -> viewModel.convertTrendToMasterVideo(tr) }
                )

                PlannerSubmodule.RECOMMENDATIONS -> SmartRecommendationsTab(
                    report = state.recommendationReport,
                    onConvertToIdea = { viewModel.convertRecommendationToIdea(it) },
                    onConvertToTitle = { viewModel.convertRecommendationToTitle(it) },
                    onConvertToScript = { viewModel.convertRecommendationToScript(it) },
                    onConvertToProject = { viewModel.convertRecommendationToVideoProject(it) },
                    onConvertToCalendar = { viewModel.convertRecommendationToCalendarSchedule(it) }
                )

                PlannerSubmodule.TARGETS_QUEUES -> TargetsAndQueueTab(
                    state = state,
                    onAddTarget = { showTargetDialog = true },
                    onConfirmPublishRecord = { rec -> confirmPublishRecordTarget = rec },
                    onRescheduleRecord = { rec -> rescheduleRecordTarget = rec },
                    onRescheduleEvent = { ev -> rescheduleEventTarget = ev },
                    onConfirmCalendarEvent = { ev -> confirmPublishEventTarget = ev }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }

    // Dialog Hosts
    if (showMasterVideoDialog) {
        MasterVideoEditorDialog(
            initial = editingMasterVideo,
            savedTitles = savedTitles,
            savedNotes = savedNotes,
            savedIdeas = savedIdeas,
            onDismiss = { showMasterVideoDialog = false },
            onSave = { video ->
                viewModel.saveMasterVideo(video)
                showMasterVideoDialog = false
            }
        )
    }

    if (showImportFromExistingDialog) {
        ImportFromIdeaOrTitleDialog(
            ideas = savedIdeas,
            titles = savedTitles,
            onDismiss = { showImportFromExistingDialog = false },
            onSelectIdea = { idea ->
                viewModel.createMasterVideoFromIdea(idea)
                showImportFromExistingDialog = false
            },
            onSelectTitle = { title ->
                viewModel.createMasterVideoFromTitle(title)
                showImportFromExistingDialog = false
            }
        )
    }

    if (showPublishingDialog && publishingTargetVideoId != null) {
        val parentTitle = masterVideos.firstOrNull { it.id == publishingTargetVideoId }?.title.orEmpty()
        PlatformPublishingEditorDialog(
            masterVideoId = publishingTargetVideoId!!,
            defaultTitle = parentTitle,
            initial = editingPublishingRecord,
            availablePlatforms = state.availablePlatforms,
            onDismiss = { showPublishingDialog = false },
            onSave = { rec ->
                viewModel.savePublishingRecord(rec)
                showPublishingDialog = false
            }
        )
    }

    snapshotTargetRecord?.let { rec ->
        PerformanceSnapshotDialog(
            record = rec,
            onDismiss = { snapshotTargetRecord = null },
            onSave = { views, likes, comments, shares, followers, notes ->
                viewModel.recordPerformanceSnapshot(
                    record = rec,
                    views = views,
                    likes = likes,
                    comments = comments,
                    shares = shares,
                    followersGained = followers,
                    notes = notes
                )
                snapshotTargetRecord = null
            }
        )
    }

    if (showCalendarDialog) {
        CalendarEventEditorDialog(
            initial = editingCalendarEvent,
            defaultDateMillis = defaultCalendarDate,
            availablePlatforms = state.availablePlatforms,
            masterVideos = masterVideos,
            onDismiss = { showCalendarDialog = false },
            onSave = { ev ->
                viewModel.saveCalendarEvent(ev)
                showCalendarDialog = false
            }
        )
    }

    rescheduleEventTarget?.let { ev ->
        RescheduleDateDialog(
            title = ev.videoName,
            initialDate = ev.scheduledDate,
            onDismiss = { rescheduleEventTarget = null },
            onConfirm = { newDate ->
                viewModel.rescheduleCalendarEvent(ev, newDate)
                rescheduleEventTarget = null
            }
        )
    }

    rescheduleRecordTarget?.let { rec ->
        RescheduleDateDialog(
            title = rec.platformTitle,
            initialDate = rec.scheduledDate ?: System.currentTimeMillis(),
            onDismiss = { rescheduleRecordTarget = null },
            onConfirm = { newDate ->
                viewModel.savePublishingRecord(
                    rec.copy(
                        scheduledDate = newDate,
                        publishingStatus = if (rec.publishingStatus == "Overdue") "Scheduled" else rec.publishingStatus
                    )
                )
                rescheduleRecordTarget = null
            }
        )
    }

    if (showTargetDialog) {
        UploadTargetEditorDialog(
            availablePlatforms = state.availablePlatforms,
            onDismiss = { showTargetDialog = false },
            onSave = { platform, periodType, count ->
                viewModel.saveUploadTarget(platform, periodType, count)
                showTargetDialog = false
            }
        )
    }

    if (showTrendDialog) {
        ExternalTrendEditorDialog(
            initial = editingTrend,
            availablePlatforms = state.availablePlatforms,
            onDismiss = { showTrendDialog = false },
            onSave = { tr ->
                viewModel.saveExternalTrend(tr)
                showTrendDialog = false
            }
        )
    }

    confirmPublishRecordTarget?.let { rec ->
        ConfirmPublishDialog(
            title = rec.platformTitle,
            platform = rec.platformName,
            onDismiss = { confirmPublishRecordTarget = null },
            onConfirm = {
                viewModel.confirmPublishingRecordPublished(rec)
                confirmPublishRecordTarget = null
            }
        )
    }

    confirmPublishEventTarget?.let { ev ->
        ConfirmPublishDialog(
            title = ev.videoName,
            platform = ev.platform,
            onDismiss = { confirmPublishEventTarget = null },
            onConfirm = {
                viewModel.confirmCalendarEventPublished(ev)
                confirmPublishEventTarget = null
            }
        )
    }

    deleteMasterVideoTarget?.let { mv ->
        PlannerDeleteConfirmDialog(
            name = mv.title,
            onDismiss = { deleteMasterVideoTarget = null },
            onConfirm = {
                viewModel.deleteMasterVideo(mv)
                deleteMasterVideoTarget = null
            }
        )
    }

    deletePublishTarget?.let { rec ->
        PlannerDeleteConfirmDialog(
            name = "${rec.platformName} - ${rec.platformTitle}",
            onDismiss = { deletePublishTarget = null },
            onConfirm = {
                viewModel.deletePublishingRecord(rec)
                deletePublishTarget = null
            }
        )
    }

    deleteEventTarget?.let { ev ->
        PlannerDeleteConfirmDialog(
            name = ev.videoName,
            onDismiss = { deleteEventTarget = null },
            onConfirm = {
                viewModel.deleteCalendarEvent(ev)
                deleteEventTarget = null
            }
        )
    }

    deleteTrendTarget?.let { tr ->
        PlannerDeleteConfirmDialog(
            name = tr.topicName,
            onDismiss = { deleteTrendTarget = null },
            onConfirm = {
                viewModel.deleteExternalTrend(tr)
                deleteTrendTarget = null
            }
        )
    }
}
