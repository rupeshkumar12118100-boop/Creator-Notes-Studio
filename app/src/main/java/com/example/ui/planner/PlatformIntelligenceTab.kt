package com.example.ui.planner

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.ExternalTrendEntity
import com.example.ui.components.InteractiveBarChartCard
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
fun PlatformIntelligenceTab(
    state: PlannerDashboardState,
    selectedPlatform: String,
    externalTrends: List<ExternalTrendEntity>,
    onSelectPlatform: (String) -> Unit,
    onAddTrend: () -> Unit,
    onEditTrend: (ExternalTrendEntity) -> Unit,
    onDeleteTrend: (ExternalTrendEntity) -> Unit,
    onConvertTrendToIdea: (ExternalTrendEntity) -> Unit,
    onConvertTrendToMasterVideo: (ExternalTrendEntity) -> Unit
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    val pStrings = StudioTheme.plannerStrings
    val report = state.selectedPlatformReport

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("planner_platform_intelligence_tab"),
        verticalArrangement = Arrangement.spacedBy(StudioSpacing.md)
    ) {
        // Platform Selector Card
        StudioCard(contentPadding = PaddingValues(StudioSpacing.md)) {
            Text(
                text = pStrings.platformSelectorLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(StudioSpacing.xs))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(StudioSpacing.xs)
            ) {
                state.availablePlatforms.forEach { platform ->
                    StudioFilterChip(
                        selected = platform.equals(selectedPlatform, ignoreCase = true),
                        onClick = { onSelectPlatform(platform) },
                        label = platform,
                        modifier = Modifier.testTag("intel_platform_chip_${platform.lowercase()}")
                    )
                }
            }
        }

        if (report.totalUploadedVideos == 0) {
            StudioEmptyState(
                icon = Icons.Rounded.BarChart,
                title = report.platformName,
                subtitle = pStrings.platformNoUploadsForSelected
            )
        } else {
            // Platform Intelligence KPI Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
            ) {
                PlatformStatTile(
                    label = pStrings.metricPlatformUploads,
                    value = report.totalUploadedVideos.toString(),
                    modifier = Modifier.weight(1f)
                )
                PlatformStatTile(
                    label = pStrings.platformAvgViews,
                    value = formatCompactNumber(report.avgViewsPerVideo),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
            ) {
                PlatformStatTile(
                    label = pStrings.metricTotalViews,
                    value = formatCompactNumber(report.totalViews),
                    modifier = Modifier.weight(1f)
                )
                PlatformStatTile(
                    label = pStrings.metricTotalLikes,
                    value = formatCompactNumber(report.totalLikes),
                    modifier = Modifier.weight(1f)
                )
                PlatformStatTile(
                    label = pStrings.metricTotalComments,
                    value = formatCompactNumber(report.totalComments),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
            ) {
                PlatformStatTile(
                    label = pStrings.platformWeeklyGrowth,
                    value = "+${formatCompactNumber(report.weeklyGrowthViews)} (${String.format("%.1f", report.weeklyGrowthPct)}%)",
                    modifier = Modifier.weight(1f)
                )
                PlatformStatTile(
                    label = pStrings.platformMonthlyGrowth,
                    value = "+${formatCompactNumber(report.monthlyGrowthViews)} (${String.format("%.1f", report.monthlyGrowthPct)}%)",
                    modifier = Modifier.weight(1f)
                )
            }

            // Best & Lowest Performing Video on Selected Platform
            StudioCard {
                report.bestPerformingVideo?.let { best ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = colors.success, modifier = Modifier.size(18.dp))
                        Text(
                            text = pStrings.platformBestVideo,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.success
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${best.platformTitle} (${best.views} views)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary
                    )
                }

                if (report.lowestPerformingVideo != null && report.lowestPerformingVideo.id != report.bestPerformingVideo?.id) {
                    Spacer(modifier = Modifier.height(StudioSpacing.sm))
                    HorizontalDivider(color = colors.borderSubtle, thickness = StudioBorders.hairline)
                    Spacer(modifier = Modifier.height(StudioSpacing.sm))
                    val low = report.lowestPerformingVideo
                    Text(
                        text = pStrings.platformLowestVideo,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.warning
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${low.platformTitle} (${low.views} views)",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            }

            // Top Performing Topics List
            if (report.topTopics.isNotEmpty()) {
                StudioCard {
                    StudioSectionHeader(
                        title = pStrings.platformTopTopicsTitle,
                        icon = Icons.AutoMirrored.Rounded.TrendingUp,
                        iconTint = colors.cyan
                    )
                    Spacer(modifier = Modifier.height(StudioSpacing.sm))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        report.topTopics.take(5).forEach { topic ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = topic.topic,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "${topic.category} • ${topic.uploadCount} uploads",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textSecondary
                                    )
                                }
                                StudioBadge(
                                    text = "${formatCompactNumber(topic.avgViews)} avg",
                                    color = colors.cyan
                                )
                            }
                        }
                    }
                }
            }

            // Category Comparison Bar Chart
            InteractiveBarChartCard(
                title = pStrings.platformCategoryCompareTitle,
                subtitle = report.platformName,
                bars = report.categoryComparisonBars,
                barColor = colors.cyan
            )
        }

        Spacer(modifier = Modifier.height(StudioSpacing.sm))
        HorizontalDivider(color = colors.borderSubtle, thickness = StudioBorders.hairline)
        Spacer(modifier = Modifier.height(StudioSpacing.sm))

        // Section 9: Separate Manual External Platform Trend Research
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                StudioSectionHeader(
                    title = pStrings.manualTrendsSectionTitle,
                    subtitle = pStrings.manualTrendsSectionSubtitle,
                    icon = Icons.Rounded.Public,
                    iconTint = colors.violet
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onAddTrend,
                shape = RoundedCornerShape(StudioRadius.md),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn_add_external_trend")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(pStrings.addTrendAction, maxLines = 1)
            }
        }

        if (externalTrends.isEmpty()) {
            StudioEmptyState(
                icon = Icons.Rounded.Public,
                title = pStrings.manualTrendsEmptyTitle,
                subtitle = pStrings.manualTrendsEmptySubtitle,
                actionLabel = pStrings.addTrendAction,
                onActionClick = onAddTrend
            )
        } else {
            externalTrends.forEach { trend ->
                StudioCard(
                    modifier = Modifier.testTag("external_trend_card_${trend.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = trend.topicName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            if (trend.researchSource.isNotBlank()) {
                                Text(
                                    text = "${trend.researchSource} • ${PlannerDateUtils.formatMediumDate(trend.researchDate)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary
                                )
                            }
                        }
                        Row {
                            IconButton(onClick = { onEditTrend(trend) }) {
                                Icon(Icons.Rounded.Edit, contentDescription = strings.edit, tint = colors.primary)
                            }
                            IconButton(onClick = { onDeleteTrend(trend) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = colors.error)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StudioBadge(text = pStrings.manualTrendsBadge, color = colors.violet)
                        StudioBadge(text = trend.platform, color = colors.primary)
                        StudioBadge(text = trend.category, color = colors.cyan)
                        StudioBadge(text = pStrings.trendStatusLabel(trend.status), color = colors.success)
                        StudioBadge(text = pStrings.priorityLabel(trend.priority), color = colors.warning)
                    }

                    if (trend.trendDescription.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = trend.trendDescription,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                    if (trend.potentialAngle.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${pStrings.fieldPotentialAngle}: ${trend.potentialAngle}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = colors.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(StudioSpacing.sm))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
                    ) {
                        OutlinedButton(
                            onClick = { onConvertTrendToIdea(trend) },
                            shape = RoundedCornerShape(StudioRadius.sm),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(pStrings.convertTrendToIdea, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Button(
                            onClick = { onConvertTrendToMasterVideo(trend) },
                            shape = RoundedCornerShape(StudioRadius.sm),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Movie, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(pStrings.convertTrendToVideo, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlatformStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = StudioTheme.colors
    StudioCard(
        modifier = modifier,
        contentPadding = PaddingValues(StudioSpacing.md)
    ) {
        Text(
            text = value,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
