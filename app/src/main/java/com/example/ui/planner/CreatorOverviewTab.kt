package com.example.ui.planner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Comment
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CircularProgressMetricCard
import com.example.ui.components.InteractiveBarChartCard
import com.example.ui.components.InteractiveDonutChartCard
import com.example.ui.components.StudioBadge
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioGradientCard
import com.example.ui.components.StudioIconBadge
import com.example.ui.components.StudioSectionHeader
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.StudioSpacing
import com.example.ui.theme.StudioTheme

@Composable
fun CreatorOverviewTab(
    state: PlannerDashboardState,
    onNavigateSubmodule: (PlannerSubmodule) -> Unit
) {
    val colors = StudioTheme.colors
    val pStrings = StudioTheme.plannerStrings
    val overview = state.overview

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("planner_overview_tab"),
        verticalArrangement = Arrangement.spacedBy(StudioSpacing.lg)
    ) {
        // Explicit separation banner: Unique Videos vs Platform Uploads
        StudioGradientCard(
            modifier = Modifier.testTag("overview_unique_vs_uploads_banner"),
            contentPadding = PaddingValues(StudioSpacing.lg)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pStrings.overviewUniqueVsUploadsBannerTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = pStrings.overviewUniqueVsUploadsBannerBody(
                            overview.totalUniqueVideos,
                            overview.totalPlatformUploads
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
                StudioIconBadge(
                    icon = Icons.Rounded.Insights,
                    tint = colors.primary
                )
            }
            Spacer(modifier = Modifier.height(StudioSpacing.sm))
            Row(horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)) {
                StudioBadge(
                    text = "${pStrings.metricUniqueVideos}: ${overview.totalUniqueVideos}",
                    color = colors.primary
                )
                StudioBadge(
                    text = "${pStrings.metricPlatformUploads}: ${overview.totalPlatformUploads}",
                    color = colors.cyan
                )
            }
        }

        // Core KPI Grid (2-column pairs)
        Column(verticalArrangement = Arrangement.spacedBy(StudioSpacing.sm)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
            ) {
                OverviewMetricTile(
                    label = pStrings.metricUniqueVideos,
                    value = overview.totalUniqueVideos.toString(),
                    icon = Icons.Rounded.Movie,
                    tint = colors.primary,
                    tag = "kpi_unique_videos",
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateSubmodule(PlannerSubmodule.VIDEO_MANAGER) }
                )
                OverviewMetricTile(
                    label = pStrings.metricPlatformUploads,
                    value = overview.totalPlatformUploads.toString(),
                    icon = Icons.Rounded.CloudUpload,
                    tint = colors.cyan,
                    tag = "kpi_platform_uploads",
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateSubmodule(PlannerSubmodule.VIDEO_MANAGER) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
            ) {
                OverviewMetricTile(
                    label = pStrings.metricPublishedUploads,
                    value = overview.totalPublishedVideos.toString(),
                    icon = Icons.Rounded.CheckCircle,
                    tint = colors.success,
                    tag = "kpi_published_uploads",
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateSubmodule(PlannerSubmodule.TARGETS_QUEUES) }
                )
                OverviewMetricTile(
                    label = pStrings.metricScheduledUploads,
                    value = overview.scheduledVideos.toString(),
                    icon = Icons.Rounded.Schedule,
                    tint = colors.secondary,
                    tag = "kpi_scheduled_uploads",
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateSubmodule(PlannerSubmodule.CALENDAR) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
            ) {
                OverviewMetricTile(
                    label = pStrings.metricInProduction,
                    value = overview.videosInProduction.toString(),
                    icon = Icons.Rounded.PendingActions,
                    tint = colors.violet,
                    tag = "kpi_in_production",
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateSubmodule(PlannerSubmodule.VIDEO_MANAGER) }
                )
                OverviewMetricTile(
                    label = pStrings.metricOverdueVideos,
                    value = overview.overdueVideos.toString(),
                    icon = Icons.Rounded.WarningAmber,
                    tint = if (overview.overdueVideos > 0) colors.error else colors.textMuted,
                    tag = "kpi_overdue_videos",
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateSubmodule(PlannerSubmodule.TARGETS_QUEUES) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
            ) {
                OverviewMetricTile(
                    label = pStrings.metricPendingVideos,
                    value = overview.pendingVideos.toString(),
                    icon = Icons.Rounded.CalendarMonth,
                    tint = colors.warning,
                    tag = "kpi_pending_videos",
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateSubmodule(PlannerSubmodule.TARGETS_QUEUES) }
                )
                OverviewMetricTile(
                    label = pStrings.metricTodayTarget,
                    value = "${overview.todaysCompletedUploads}/${overview.todaysUploadTarget}",
                    icon = Icons.Rounded.TrackChanges,
                    tint = colors.success,
                    tag = "kpi_today_target",
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateSubmodule(PlannerSubmodule.TARGETS_QUEUES) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
            ) {
                OverviewMetricTile(
                    label = pStrings.metricTodayCompleted,
                    value = overview.todaysCompletedUploads.toString(),
                    icon = Icons.Rounded.CheckCircle,
                    tint = colors.success,
                    tag = "kpi_today_completed",
                    modifier = Modifier.weight(1f)
                )
                OverviewMetricTile(
                    label = pStrings.metricRemainingToday,
                    value = overview.remainingUploadsToday.toString(),
                    icon = Icons.Rounded.Schedule,
                    tint = colors.warning,
                    tag = "kpi_remaining_today",
                    modifier = Modifier.weight(1f)
                )
            }

            // Engagement Metrics Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
            ) {
                OverviewMetricTile(
                    label = pStrings.metricTotalViews,
                    value = formatCompactNumber(overview.totalViews),
                    icon = Icons.Rounded.Visibility,
                    tint = colors.primary,
                    tag = "kpi_total_views",
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateSubmodule(PlannerSubmodule.PERFORMANCE) }
                )
                OverviewMetricTile(
                    label = pStrings.metricTotalLikes,
                    value = formatCompactNumber(overview.totalLikes),
                    icon = Icons.Rounded.ThumbUp,
                    tint = colors.cyan,
                    tag = "kpi_total_likes",
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateSubmodule(PlannerSubmodule.PERFORMANCE) }
                )
                OverviewMetricTile(
                    label = pStrings.metricTotalComments,
                    value = formatCompactNumber(overview.totalComments),
                    icon = Icons.Rounded.Comment,
                    tint = colors.violet,
                    tag = "kpi_total_comments",
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateSubmodule(PlannerSubmodule.PERFORMANCE) }
                )
            }
        }

        // Circular Progress Rings for Daily / Weekly / Monthly Targets
        if (overview.circularMetrics.isNotEmpty()) {
            StudioSectionHeader(
                title = pStrings.targetRingsTitle,
                subtitle = pStrings.targetRingsSubtitle,
                icon = Icons.Rounded.TrackChanges,
                iconTint = colors.success
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
            ) {
                overview.circularMetrics.forEach { metric ->
                    CircularProgressMetricCard(
                        metric = metric,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Interactive Platform Upload Bar Chart & Publishing Status Donut
        InteractiveBarChartCard(
            title = pStrings.chartUploadDistributionTitle,
            subtitle = pStrings.chartUploadDistributionSubtitle,
            bars = overview.platformUploadBars,
            barColor = colors.primary
        )

        InteractiveDonutChartCard(
            title = pStrings.chartStatusBreakdownTitle,
            subtitle = pStrings.chartStatusBreakdownSubtitle,
            slices = overview.statusSlices,
            onSliceInspect = { onNavigateSubmodule(PlannerSubmodule.TARGETS_QUEUES) }
        )
    }
}

@Composable
private fun OverviewMetricTile(
    label: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val colors = StudioTheme.colors
    StudioCard(
        modifier = modifier.testTag(tag),
        onClick = onClick,
        contentPadding = PaddingValues(StudioSpacing.md)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = value,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                color = colors.textPrimary,
                maxLines = 1
            )
            StudioIconBadge(
                icon = icon,
                tint = tint,
                size = 30.dp,
                iconSize = 16.dp
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

fun formatCompactNumber(value: Long): String {
    return when {
        value >= 1_000_000L -> String.format("%.1fM", value / 1_000_000.0)
        value >= 1_000L -> String.format("%.1fK", value / 1_000.0)
        else -> value.toString()
    }
}
