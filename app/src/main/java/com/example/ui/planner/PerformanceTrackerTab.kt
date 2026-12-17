package com.example.ui.planner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Button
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.MasterVideoEntity
import com.example.data.local.entity.PerformanceSnapshotEntity
import com.example.data.local.entity.PlatformPublishingEntity
import com.example.ui.analytics.DateRangeFilter
import com.example.ui.components.InteractiveLineChartCard
import com.example.ui.components.StudioBadge
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioEmptyState
import com.example.ui.components.StudioFilterChip
import com.example.ui.components.StudioSectionHeader
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.StudioBorders
import com.example.ui.theme.StudioRadius
import com.example.ui.theme.StudioSpacing
import com.example.ui.theme.StudioTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PerformanceTrackerTab(
    state: PlannerDashboardState,
    masterVideos: List<MasterVideoEntity>,
    snapshots: List<PerformanceSnapshotEntity>,
    selectedMasterVideoId: Long?,
    onSelectMasterVideoId: (Long?) -> Unit,
    onUpdatePerformance: (PlatformPublishingEntity) -> Unit
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    val pStrings = StudioTheme.plannerStrings
    var lineRange by remember { mutableStateOf(DateRangeFilter.LAST_30_DAYS) }

    val filteredComparisonRows = remember(state.comparisonRows, selectedMasterVideoId) {
        if (selectedMasterVideoId == null) state.comparisonRows
        else state.comparisonRows.filter { it.publishingRecord.masterVideoId == selectedMasterVideoId }
    }

    val filteredSnapshots = remember(snapshots, selectedMasterVideoId) {
        val list = if (selectedMasterVideoId == null) snapshots
        else snapshots.filter { it.masterVideoId == selectedMasterVideoId }
        list.sortedByDescending { it.snapshotDate }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("planner_performance_tab"),
        verticalArrangement = Arrangement.spacedBy(StudioSpacing.md)
    ) {
        // Explicit Manual Tracking Notice
        Surface(
            shape = RoundedCornerShape(StudioRadius.md),
            color = colors.primary.copy(alpha = 0.1f),
            border = BorderStroke(StudioBorders.hairline, colors.primary.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(StudioSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Assessment, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                Text(
                    text = pStrings.manualTrackingNotice,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        if (state.comparisonRows.isEmpty()) {
            StudioEmptyState(
                icon = Icons.AutoMirrored.Rounded.ShowChart,
                title = pStrings.performanceEmptyTitle,
                subtitle = pStrings.performanceEmptySubtitle
            )
        } else {
            // Video Filter Chips for Cross-Platform Comparison
            StudioCard(contentPadding = PaddingValues(StudioSpacing.md)) {
                Text(
                    text = pStrings.selectVideoFilter,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(StudioSpacing.xs))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.xs)
                ) {
                    StudioFilterChip(
                        selected = selectedMasterVideoId == null,
                        onClick = { onSelectMasterVideoId(null) },
                        label = strings.allLabel
                    )
                    masterVideos.forEach { video ->
                        StudioFilterChip(
                            selected = selectedMasterVideoId == video.id,
                            onClick = { onSelectMasterVideoId(video.id) },
                            label = video.title
                        )
                    }
                }
            }

            // Snapshot Performance Trend Line Chart
            InteractiveLineChartCard(
                title = pStrings.performanceTrendChartTitle,
                subtitle = pStrings.performanceTrendChartSubtitle,
                points = state.trendSummaryPoints,
                selectedRange = lineRange,
                onRangeChange = { lineRange = it }
            )

            // Cross-Platform Comparison Section
            StudioSectionHeader(
                title = pStrings.crossPlatformComparisonTitle,
                subtitle = pStrings.crossPlatformComparisonSubtitle,
                icon = Icons.Rounded.CompareArrows,
                iconTint = colors.cyan
            )

            filteredComparisonRows.forEach { row ->
                val rec = row.publishingRecord
                StudioCard(
                    modifier = Modifier.testTag("performance_row_${rec.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                StudioBadge(text = rec.platformName, color = colors.primary)
                                StudioBadge(
                                    text = "${pStrings.metricGrowthPct}: ${if (row.latestGrowthPct >= 0) "+" else ""}${String.format("%.1f", row.latestGrowthPct)}%",
                                    color = if (row.latestGrowthPct >= 0) colors.success else colors.error
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = rec.platformTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            if (rec.platformTitle != row.masterVideoTitle) {
                                Text(
                                    text = row.masterVideoTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary
                                )
                            }
                        }

                        Button(
                            onClick = { onUpdatePerformance(rec) },
                            shape = RoundedCornerShape(StudioRadius.md),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("btn_update_performance_${rec.id}")
                        ) {
                            Icon(Icons.Rounded.Assessment, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(pStrings.updatePerformanceAction, maxLines = 1)
                        }
                    }

                    Spacer(modifier = Modifier.height(StudioSpacing.sm))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MetricMiniStat(pStrings.metricCurrentViews, row.views.toString())
                        MetricMiniStat(pStrings.metricViewsGained, "${if (row.latestViewsGained >= 0) "+" else ""}${row.latestViewsGained}")
                        MetricMiniStat(pStrings.metricTotalLikes, row.likes.toString())
                        MetricMiniStat(pStrings.metricTotalComments, row.comments.toString())
                        MetricMiniStat(pStrings.metricShares, row.shares.toString())
                        MetricMiniStat(pStrings.metricFollowersGained, row.followersGained.toString())
                        MetricMiniStat(pStrings.metricEngagementRate, "${row.engagementRatePct}%")
                    }
                }
            }

            // Snapshot History Section
            StudioSectionHeader(
                title = pStrings.snapshotHistoryTitle,
                icon = Icons.Rounded.History,
                iconTint = colors.violet
            )

            if (filteredSnapshots.isEmpty()) {
                StudioCard {
                    Text(
                        text = pStrings.snapshotHistoryEmpty,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            } else {
                filteredSnapshots.take(20).forEach { snap ->
                    StudioCard(
                        modifier = Modifier.testTag("snapshot_item_${snap.id}"),
                        contentPadding = PaddingValues(StudioSpacing.md)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StudioBadge(text = snap.platformName, color = colors.primary)
                                Text(
                                    text = PlannerDateUtils.formatMediumDate(snap.snapshotDate),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.textSecondary
                                )
                            }
                            Text(
                                text = "${snap.views} (${if (snap.viewsGained >= 0) "+" else ""}${snap.viewsGained}, ${String.format("%.1f", snap.growthPercentage)}%)",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (snap.viewsGained >= 0) colors.success else colors.error
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${pStrings.metricPreviousViews}: ${snap.previousViews} → ${pStrings.metricCurrentViews}: ${snap.views} • ${pStrings.metricTotalLikes}: ${snap.likes} • ${pStrings.metricTotalComments}: ${snap.comments}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (snap.notes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = snap.notes,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricMiniStat(label: String, value: String) {
    val colors = StudioTheme.colors
    Column {
        Text(
            text = value,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = colors.textPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary
        )
    }
}
