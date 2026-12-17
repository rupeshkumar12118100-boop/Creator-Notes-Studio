package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingFlat
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FilterAltOff
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.NoteEntity
import com.example.data.local.entity.TitleUsageStatus
import com.example.data.local.entity.VideoProjectEntity
import com.example.ui.analytics.DateRangeFilter
import com.example.ui.analytics.ScreenFilterRequest
import com.example.ui.analytics.StatCardMetric
import com.example.ui.analytics.StatMetricKind
import com.example.ui.components.CircularProgressMetricCard
import com.example.ui.components.InteractiveBarChartCard
import com.example.ui.components.InteractiveDonutChartCard
import com.example.ui.components.InteractiveLineChartCard
import com.example.ui.components.PlatformTitleUsageCard
import com.example.ui.components.StudioBadge
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioEmptyState
import com.example.ui.components.StudioFilterChip
import com.example.ui.components.StudioGradientCard
import com.example.ui.components.StudioIconBadge
import com.example.ui.components.StudioSectionHeader
import com.example.ui.components.VideoProductionFunnelCard
import com.example.ui.components.toneColor
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.StudioBorders
import com.example.ui.theme.StudioRadius
import com.example.ui.theme.StudioSpacing
import com.example.ui.theme.StudioTheme
import com.example.ui.viewmodel.CreatorViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: CreatorViewModel,
    onNavigate: (String) -> Unit,
    onOpenAddNote: () -> Unit,
    onOpenAddIdea: () -> Unit,
    onOpenAddTitle: () -> Unit
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    val analytics by viewModel.analyticsState.collectAsState()
    val pinnedNotes by viewModel.activeNotes.collectAsState()
    val scheduledVideos by viewModel.scheduledProjects.collectAsState()
    val onlyPinned = remember(pinnedNotes) { pinnedNotes.filter { it.isPinned } }
    val dateFormat = remember(strings.language) {
        SimpleDateFormat("MMM dd, yyyy", strings.language.toJavaLocale())
    }

    val hasActiveFilter = analytics.filter.selectedPlatform != "All" ||
        analytics.filter.selectedCategory != "All" ||
        analytics.filter.dateRange != DateRangeFilter.LAST_30_DAYS

    fun openFiltered(request: ScreenFilterRequest) {
        viewModel.dispatchFilterRequest(request)
        onNavigate(request.route)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(StudioSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(StudioSpacing.xl)
    ) {
        // 1. Premium SaaS Hero Header + Quick Actions
        item {
            StudioGradientCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.appTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.appTagline,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }

                    IconButton(
                        onClick = { onNavigate("global_search") },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .testTag("dashboard_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = strings.actionGlobalSearch,
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(StudioSpacing.lg))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)) {
                    item {
                        HeroQuickActionButton(
                            label = strings.quickActionNote,
                            icon = Icons.Rounded.Description,
                            accent = colors.primary,
                            onClick = onOpenAddNote
                        )
                    }
                    item {
                        HeroQuickActionButton(
                            label = strings.quickActionIdea,
                            icon = Icons.Rounded.Lightbulb,
                            accent = colors.warning,
                            onClick = onOpenAddIdea
                        )
                    }
                    item {
                        HeroQuickActionButton(
                            label = strings.quickActionTitle,
                            icon = Icons.Rounded.Title,
                            accent = colors.cyan,
                            onClick = onOpenAddTitle
                        )
                    }
                    item {
                        HeroQuickActionButton(
                            label = strings.quickActionAiTools,
                            icon = Icons.Rounded.AutoAwesome,
                            accent = colors.violet,
                            showPlus = false,
                            onClick = { onNavigate("ai_assistant") }
                        )
                    }
                }
            }
        }

        // 2. Interactive Analytics Filters (Date Range, Platform, Category)
        item {
            StudioCard(contentPadding = PaddingValues(StudioSpacing.md)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
                    ) {
                        StudioIconBadge(
                            icon = Icons.Rounded.Insights,
                            tint = colors.primary,
                            size = 32.dp,
                            iconSize = 18.dp,
                            cornerRadius = StudioRadius.sm
                        )
                        Column {
                            Text(
                                text = strings.studioAnalyticsTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = strings.studioAnalyticsSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary
                            )
                        }
                    }

                    if (hasActiveFilter) {
                        TextButton(
                            onClick = { viewModel.resetAnalyticsFilters() },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FilterAltOff,
                                contentDescription = strings.resetAnalyticsFiltersDesc,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.reset, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(StudioSpacing.md))

                // Date Range chips
                Text(
                    text = strings.timeWindowLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textMuted,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
                ) {
                    DateRangeFilter.entries.forEach { range ->
                        StudioFilterChip(
                            selected = analytics.filter.dateRange == range,
                            onClick = { viewModel.setAnalyticsDateRange(range) },
                            label = strings.dateRangeLabel(range),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Platform filter chips
                if (analytics.availablePlatforms.size > 1) {
                    Spacer(modifier = Modifier.height(StudioSpacing.sm))
                    Text(
                        text = strings.platformLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)) {
                        items(analytics.availablePlatforms, key = { "plat_$it" }) { platform ->
                            StudioFilterChip(
                                selected = analytics.filter.selectedPlatform == platform,
                                onClick = { viewModel.setAnalyticsPlatform(platform) },
                                label = if (platform == "All") strings.allLabel else platform,
                                selectedTint = colors.cyan
                            )
                        }
                    }
                }

                // Category filter chips
                if (analytics.availableCategories.size > 1) {
                    Spacer(modifier = Modifier.height(StudioSpacing.sm))
                    Text(
                        text = strings.categoryFolderFilterLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)) {
                        items(analytics.availableCategories, key = { "cat_$it" }) { category ->
                            StudioFilterChip(
                                selected = analytics.filter.selectedCategory == category,
                                onClick = { viewModel.setAnalyticsCategory(category) },
                                label = if (category == "All") strings.allLabel else strings.noteFolderLabel(category),
                                selectedTint = colors.violet
                            )
                        }
                    }
                }
            }
        }

        // 3. A. 8 Statistics Cards Grid (Responsive 2 cols on mobile, 4 cols on tablet)
        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val columns = if (maxWidth >= 680.dp) 4 else 2
                val rows = analytics.statCards.chunked(columns)
                Column(verticalArrangement = Arrangement.spacedBy(StudioSpacing.md)) {
                    rows.forEach { rowCards ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(StudioSpacing.md)
                        ) {
                            rowCards.forEach { metric ->
                                StudioStatCard(
                                    metric = metric,
                                    onClick = {
                                        val req = when (metric.kind) {
                                            StatMetricKind.NOTES -> ScreenFilterRequest(
                                                route = "notes",
                                                categoryOrFolder = metric.filterValue
                                            )
                                            StatMetricKind.TITLES -> ScreenFilterRequest(
                                                route = "titles",
                                                platform = metric.filterValue
                                            )
                                            StatMetricKind.PUBLISHED -> ScreenFilterRequest(
                                                route = "production",
                                                projectStatusFilter = "Published"
                                            )
                                            StatMetricKind.PENDING_TASKS -> ScreenFilterRequest(
                                                route = "tasks",
                                                taskCompletionFilter = false
                                            )
                                            StatMetricKind.COMPLETED_TASKS -> ScreenFilterRequest(
                                                route = "tasks",
                                                taskCompletionFilter = true
                                            )
                                            else -> ScreenFilterRequest(route = metric.targetRoute)
                                        }
                                        openFiltered(req)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowCards.size < columns) {
                                repeat(columns - rowCards.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. B. 5 Circular Progress Indicators
        item {
            StudioSectionHeader(
                title = strings.goalCompletionTitle,
                subtitle = strings.goalCompletionSubtitle,
                icon = Icons.Rounded.CheckCircle,
                iconTint = colors.success
            )
            Spacer(modifier = Modifier.height(StudioSpacing.md))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(StudioSpacing.md)) {
                items(analytics.circularMetrics, key = { it.id }) { metric ->
                    CircularProgressMetricCard(
                        metric = metric,
                        modifier = Modifier.width(142.dp)
                    )
                }
            }
        }

        // 5. E. Content Creation Activity Trend (Line Chart with 7d/30d/90d)
        item {
            InteractiveLineChartCard(
                title = strings.contentTrendTitle,
                subtitle = strings.contentTrendSubtitle,
                points = analytics.contentTrendLine,
                selectedRange = analytics.filter.dateRange,
                onRangeChange = { viewModel.setAnalyticsDateRange(it) }
            )
        }

        // 6. F. 8-Stage Video Production Funnel
        item {
            VideoProductionFunnelCard(
                stages = analytics.productionFunnel,
                totalProjects = analytics.totalProjectsInFunnel,
                onStageClick = { stage ->
                    openFiltered(
                        ScreenFilterRequest(
                            route = "production",
                            projectStageFilter = stage.stageNumber
                        )
                    )
                }
            )
        }

        // 7. C. 4 Donut Charts
        item {
            StudioSectionHeader(
                title = strings.contentBreakdownTitle,
                subtitle = strings.contentBreakdownSubtitle,
                icon = Icons.Rounded.VideoLibrary,
                iconTint = colors.cyan
            )
            Spacer(modifier = Modifier.height(StudioSpacing.md))

            Column(verticalArrangement = Arrangement.spacedBy(StudioSpacing.lg)) {
                InteractiveDonutChartCard(
                    title = strings.chartDistPlatformTitle,
                    subtitle = strings.chartDistPlatformSubtitle,
                    slices = analytics.platformDistribution,
                    onSliceInspect = { slice ->
                        openFiltered(
                            ScreenFilterRequest(
                                route = "titles",
                                platform = slice.filterKey
                            )
                        )
                    }
                )

                InteractiveDonutChartCard(
                    title = strings.chartVideoStatusTitle,
                    subtitle = strings.chartVideoStatusSubtitle,
                    slices = analytics.videoStatusDistribution,
                    onSliceInspect = { slice ->
                        openFiltered(
                            ScreenFilterRequest(
                                route = "production",
                                projectStatusFilter = slice.filterKey
                            )
                        )
                    }
                )

                InteractiveDonutChartCard(
                    title = strings.chartNotesCategoryTitle,
                    subtitle = strings.chartNotesCategorySubtitle,
                    slices = analytics.notesByCategory,
                    onSliceInspect = { slice ->
                        openFiltered(
                            ScreenFilterRequest(
                                route = "notes",
                                categoryOrFolder = slice.filterKey
                            )
                        )
                    }
                )

                InteractiveDonutChartCard(
                    title = strings.chartIdeasPriorityTitle,
                    subtitle = strings.chartIdeasPrioritySubtitle,
                    slices = analytics.ideasByPriority,
                    onSliceInspect = { slice ->
                        openFiltered(
                            ScreenFilterRequest(
                                route = "ideas",
                                priority = slice.filterKey
                            )
                        )
                    }
                )
            }
        }

        // 8. D. 4 Bar Charts
        item {
            StudioSectionHeader(
                title = strings.activityOutputTitle,
                subtitle = strings.activityOutputSubtitle,
                icon = Icons.Rounded.CalendarMonth,
                iconTint = colors.secondary
            )
            Spacer(modifier = Modifier.height(StudioSpacing.md))

            Column(verticalArrangement = Arrangement.spacedBy(StudioSpacing.lg)) {
                InteractiveBarChartCard(
                    title = strings.chartWeeklyContentTitle,
                    subtitle = strings.chartWeeklyContentSubtitle,
                    bars = analytics.weeklyContentActivity,
                    barColor = colors.primary,
                    onBarInspect = { onNavigate("notes") }
                )

                InteractiveBarChartCard(
                    title = strings.chartMonthlyContentTitle,
                    subtitle = strings.chartMonthlyContentSubtitle,
                    bars = analytics.monthlyContentActivity,
                    barColor = colors.violet,
                    onBarInspect = { onNavigate("production") }
                )

                InteractiveBarChartCard(
                    title = strings.chartWeeklyTasksTitle,
                    subtitle = strings.chartWeeklyTasksSubtitle,
                    bars = analytics.weeklyTaskCompletion,
                    barColor = colors.success,
                    onBarInspect = {
                        openFiltered(ScreenFilterRequest(route = "tasks", taskCompletionFilter = true))
                    }
                )

                InteractiveBarChartCard(
                    title = strings.chartPlatformContentTitle,
                    subtitle = strings.chartPlatformContentSubtitle,
                    bars = analytics.platformContentCreation,
                    barColor = colors.cyan,
                    onBarInspect = { bar ->
                        openFiltered(ScreenFilterRequest(route = "titles", platform = bar.filterKey))
                    }
                )
            }
        }

        // 8b. G. Title Bank Usage Analytics (Addition-only integration)
        item {
            val titleUsage = analytics.titleUsageAnalytics
            StudioSectionHeader(
                title = strings.titleUsageAnalyticsTitle,
                subtitle = if (titleUsage.totalPackages == 0) {
                    strings.titleUsageNoPackages
                } else {
                    strings.titleUsageSummaryLine(
                        used = titleUsage.fullyUsedCount,
                        partial = titleUsage.partiallyUsedCount,
                        unused = titleUsage.unusedCount
                    )
                },
                icon = Icons.Rounded.Title,
                iconTint = colors.success,
                actionLabel = strings.openBankAction,
                onActionClick = { onNavigate("titles") }
            )
            Spacer(modifier = Modifier.height(StudioSpacing.md))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(StudioSpacing.md)) {
                items(titleUsage.circularMetrics, key = { it.id }) { metric ->
                    CircularProgressMetricCard(
                        metric = metric,
                        modifier = Modifier.width(142.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(StudioSpacing.lg))

            Column(verticalArrangement = Arrangement.spacedBy(StudioSpacing.lg)) {
                InteractiveDonutChartCard(
                    title = strings.chartUsedVsUnusedTitle,
                    subtitle = strings.chartUsedVsUnusedSubtitle,
                    slices = titleUsage.usageDistributionSlices,
                    onSliceInspect = { slice ->
                        val usageStatus = slice.filterKey?.let { key ->
                            runCatching { TitleUsageStatus.valueOf(key) }.getOrNull()
                        }
                        openFiltered(
                            ScreenFilterRequest(
                                route = "titles",
                                titleUsageFilter = usageStatus
                            )
                        )
                    }
                )

                InteractiveBarChartCard(
                    title = strings.chartComponentUsageTitle,
                    subtitle = strings.chartComponentUsageSubtitle,
                    bars = titleUsage.componentUsageBars,
                    barColor = colors.success,
                    onBarInspect = { onNavigate("titles") }
                )

                PlatformTitleUsageCard(
                    platforms = titleUsage.platformUsageBreakdown,
                    onPlatformClick = { platformName ->
                        openFiltered(ScreenFilterRequest(route = "titles", platform = platformName))
                    }
                )
            }
        }

        // 9. Pinned Notes Section (Preserved)
        if (onlyPinned.isNotEmpty()) {
            item {
                StudioSectionHeader(
                    title = strings.pinnedNotesHeader(onlyPinned.size),
                    subtitle = strings.pinnedNotesSubtitle,
                    icon = Icons.Rounded.PushPin,
                    iconTint = colors.violet,
                    actionLabel = strings.viewAllAction,
                    onActionClick = { onNavigate("notes") }
                )
                Spacer(modifier = Modifier.height(StudioSpacing.sm))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(StudioSpacing.md)) {
                    items(onlyPinned, key = { it.id }) { note ->
                        PinnedNoteMiniCard(note = note, onClick = { onNavigate("notes") })
                    }
                }
            }
        }

        // 10. Upcoming Content Schedule (Preserved)
        item {
            StudioSectionHeader(
                title = strings.upcomingScheduleTitle,
                subtitle = strings.upcomingScheduleSubtitle,
                icon = Icons.Rounded.CalendarMonth,
                iconTint = colors.cyan,
                actionLabel = strings.pipelineAction,
                onActionClick = { onNavigate("production") }
            )
            Spacer(modifier = Modifier.height(StudioSpacing.sm))

            if (scheduledVideos.isEmpty()) {
                StudioEmptyState(
                    icon = Icons.Rounded.CalendarMonth,
                    title = strings.noScheduledVideosTitle,
                    subtitle = strings.noScheduledVideosSubtitle,
                    actionLabel = strings.openTrackerAction,
                    onActionClick = { onNavigate("production") }
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(StudioSpacing.sm)) {
                    scheduledVideos.take(4).forEach { video ->
                        ScheduledVideoItem(
                            video = video,
                            dateStr = video.scheduledDate?.let { dateFormat.format(Date(it)) } ?: strings.unscheduledLabel,
                            onClick = { onNavigate("production") }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroQuickActionButton(
    label: String,
    icon: ImageVector,
    accent: Color,
    showPlus: Boolean = true,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(StudioRadius.md),
        color = Color.White.copy(alpha = 0.13f),
        border = BorderStroke(StudioBorders.hairline, Color.White.copy(alpha = 0.24f)),
        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (showPlus) Icons.Rounded.Add else icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
            if (showPlus) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun StudioStatCard(
    metric: StatCardMetric,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = StudioTheme.colors
    val accent = toneColor(metric.tone)
    val icon = when (metric.kind) {
        StatMetricKind.NOTES -> Icons.Rounded.Description
        StatMetricKind.IDEAS -> Icons.Rounded.Lightbulb
        StatMetricKind.TITLES -> Icons.Rounded.Title
        StatMetricKind.SCRIPTS -> Icons.Rounded.Movie
        StatMetricKind.PROJECTS -> Icons.Rounded.VideoLibrary
        StatMetricKind.PUBLISHED -> Icons.Rounded.PlayCircle
        StatMetricKind.PENDING_TASKS -> Icons.Rounded.PendingActions
        StatMetricKind.COMPLETED_TASKS -> Icons.Rounded.TaskAlt
    }

    val trendIcon = when (metric.isPositiveTrend) {
        true -> Icons.AutoMirrored.Rounded.TrendingUp
        false -> Icons.AutoMirrored.Rounded.TrendingDown
        null -> Icons.AutoMirrored.Rounded.TrendingFlat
    }
    val trendColor = when (metric.isPositiveTrend) {
        true -> colors.success
        false -> colors.warning
        null -> colors.textSecondary
    }

    StudioCard(
        onClick = onClick,
        contentPadding = PaddingValues(StudioSpacing.md),
        modifier = modifier.testTag("stat_card_${metric.kind.name}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = metric.label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            StudioIconBadge(
                icon = icon,
                tint = accent,
                size = 32.dp,
                iconSize = 17.dp,
                cornerRadius = StudioRadius.sm
            )
        }

        Spacer(modifier = Modifier.height(StudioSpacing.sm))

        Text(
            text = metric.count.toString(),
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 26.sp,
            color = colors.textPrimary
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = trendIcon,
                contentDescription = null,
                tint = trendColor,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = metric.trendLabel,
                style = MaterialTheme.typography.labelSmall,
                color = trendColor,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PinnedNoteMiniCard(
    note: NoteEntity,
    onClick: () -> Unit
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    StudioCard(
        onClick = onClick,
        contentPadding = PaddingValues(StudioSpacing.md),
        modifier = Modifier.width(220.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StudioBadge(text = strings.noteFolderLabel(note.folder), color = colors.primary)
            Icon(
                imageVector = Icons.Rounded.PushPin,
                contentDescription = strings.pinnedContentDesc,
                tint = colors.violet,
                modifier = Modifier.size(15.dp)
            )
        }
        Spacer(modifier = Modifier.height(StudioSpacing.sm))
        Text(
            text = note.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = note.content,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ScheduledVideoItem(
    video: VideoProjectEntity,
    dateStr: String,
    onClick: () -> Unit
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    StudioCard(
        onClick = onClick,
        contentPadding = PaddingValues(StudioSpacing.md)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${video.platform} • $dateStr",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
            Spacer(modifier = Modifier.width(StudioSpacing.sm))
            StudioBadge(
                text = strings.stageCounterBadge(video.currentStage),
                color = if (video.currentStage >= 8) colors.success else colors.primary
            )
        }
    }
}
