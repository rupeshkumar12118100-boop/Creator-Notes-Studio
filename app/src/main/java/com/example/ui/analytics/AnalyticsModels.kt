package com.example.ui.analytics

import com.example.data.local.entity.TitleUsageStatus

enum class DateRangeFilter(val label: String, val days: Int) {
    LAST_7_DAYS("Last 7 Days", 7),
    LAST_30_DAYS("Last 30 Days", 30),
    LAST_90_DAYS("Last 90 Days", 90)
}

enum class StatSemanticTone {
    INDIGO,
    VIOLET,
    BLUE,
    CYAN,
    EMERALD,
    AMBER,
    ROSE
}

enum class StatMetricKind {
    NOTES,
    IDEAS,
    TITLES,
    SCRIPTS,
    PROJECTS,
    PUBLISHED,
    PENDING_TASKS,
    COMPLETED_TASKS
}

data class AnalyticsFilterState(
    val dateRange: DateRangeFilter = DateRangeFilter.LAST_30_DAYS,
    val selectedPlatform: String = "All",
    val selectedCategory: String = "All"
)

data class StatCardMetric(
    val kind: StatMetricKind,
    val label: String,
    val count: Int,
    val trendLabel: String,
    val isPositiveTrend: Boolean?,
    val tone: StatSemanticTone,
    val targetRoute: String,
    val filterValue: String? = null
)

data class CircularProgressMetric(
    val id: String,
    val title: String,
    val completed: Int,
    val total: Int,
    val percentage: Float,
    val subtitle: String,
    val tone: StatSemanticTone
)

data class ChartSlice(
    val label: String,
    val count: Int,
    val percentage: Float,
    val targetRoute: String,
    val filterKey: String? = null
)

data class ChartBarPoint(
    val label: String,
    val value: Int,
    val secondaryLabel: String = "",
    val targetRoute: String? = null,
    val filterKey: String? = null
)

data class ChartLinePoint(
    val label: String,
    val value: Int,
    val tooltipDetail: String
)

data class FunnelStageMetric(
    val stageNumber: Int,
    val stageLabel: String,
    val count: Int,
    val percentageOfTotal: Float
)

data class PlatformTitleUsagePoint(
    val platform: String,
    val usedCount: Int,
    val partialCount: Int,
    val unusedCount: Int,
    val isCustomPlatform: Boolean = false
) {
    val totalCount: Int
        get() = usedCount + partialCount + unusedCount
}

data class TitleUsageAnalytics(
    val totalPackages: Int = 0,
    val unusedCount: Int = 0,
    val partiallyUsedCount: Int = 0,
    val fullyUsedCount: Int = 0,
    val circularMetrics: List<CircularProgressMetric> = emptyList(),
    val usageDistributionSlices: List<ChartSlice> = emptyList(),
    val componentUsageBars: List<ChartBarPoint> = emptyList(),
    val platformUsageBreakdown: List<PlatformTitleUsagePoint> = emptyList()
)

data class DashboardAnalyticsState(
    val filter: AnalyticsFilterState = AnalyticsFilterState(),
    val availablePlatforms: List<String> = listOf("All"),
    val availableCategories: List<String> = listOf("All"),
    val statCards: List<StatCardMetric> = emptyList(),
    val circularMetrics: List<CircularProgressMetric> = emptyList(),
    val platformDistribution: List<ChartSlice> = emptyList(),
    val videoStatusDistribution: List<ChartSlice> = emptyList(),
    val notesByCategory: List<ChartSlice> = emptyList(),
    val ideasByPriority: List<ChartSlice> = emptyList(),
    val weeklyContentActivity: List<ChartBarPoint> = emptyList(),
    val monthlyContentActivity: List<ChartBarPoint> = emptyList(),
    val weeklyTaskCompletion: List<ChartBarPoint> = emptyList(),
    val platformContentCreation: List<ChartBarPoint> = emptyList(),
    val contentTrendLine: List<ChartLinePoint> = emptyList(),
    val productionFunnel: List<FunnelStageMetric> = emptyList(),
    val totalProjectsInFunnel: Int = 0,
    val titleUsageAnalytics: TitleUsageAnalytics = TitleUsageAnalytics()
)

/**
 * Filter handoff payload when user taps an analytics card, chart slice, bar, or funnel stage
 * on the Dashboard to inspect the corresponding filtered records.
 */
data class ScreenFilterRequest(
    val route: String,
    val platform: String? = null,
    val categoryOrFolder: String? = null,
    val priority: String? = null,
    val taskCompletionFilter: Boolean? = null,
    val projectStageFilter: Int? = null,
    val projectStatusFilter: String? = null,
    val titleUsageFilter: TitleUsageStatus? = null,
    val requestNonce: Long = System.currentTimeMillis()
)
