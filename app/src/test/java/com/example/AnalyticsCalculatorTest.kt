package com.example

import com.example.data.local.entity.IdeaEntity
import com.example.data.local.entity.NoteEntity
import com.example.data.local.entity.ScriptEntity
import com.example.data.local.entity.TaskEntity
import com.example.data.local.entity.TitleBankEntity
import com.example.data.local.entity.VideoProjectEntity
import com.example.ui.analytics.AnalyticsCalculator
import com.example.ui.analytics.AnalyticsFilterState
import com.example.ui.analytics.DateRangeFilter
import com.example.ui.analytics.StatMetricKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AnalyticsCalculatorTest {

    @Test
    fun `empty database produces safe zero percentages and counts`() {
        val state = AnalyticsCalculator.calculate(
            notes = emptyList(),
            ideas = emptyList(),
            titles = emptyList(),
            scripts = emptyList(),
            projects = emptyList(),
            tasks = emptyList(),
            filter = AnalyticsFilterState()
        )

        assertEquals(8, state.statCards.size)
        state.statCards.forEach { card ->
            assertEquals(0, card.count)
        }

        assertEquals(5, state.circularMetrics.size)
        state.circularMetrics.forEach { metric ->
            assertEquals(0f, metric.percentage, 0.001f)
            assertTrue(!metric.percentage.isNaN())
        }

        assertTrue(state.platformDistribution.isEmpty())
        assertTrue(state.videoStatusDistribution.isEmpty())
        assertTrue(state.notesByCategory.isEmpty())
        assertTrue(state.ideasByPriority.isEmpty())

        assertEquals(8, state.productionFunnel.size)
        state.productionFunnel.forEach { stage ->
            assertEquals(0, stage.count)
            assertEquals(0f, stage.percentageOfTotal, 0.001f)
        }
    }

    @Test
    fun `analytics computes exact counts, completion rates, funnel, and filters`() {
        val now = 1_700_000_000_000L
        val day = 86_400_000L

        val notes = listOf(
            NoteEntity(id = 1, title = "YT Hook", content = "Hook", folder = "YouTube", createdAt = now - day),
            NoteEntity(id = 2, title = "AtoPlay", content = "Short", folder = "AtoPlay", createdAt = now - 2 * day)
        )
        val ideas = listOf(
            IdeaEntity(id = 1, title = "Idea 1", description = "d", platform = "YouTube", category = "Tech", priority = "High", createdAt = now - day),
            IdeaEntity(id = 2, title = "Idea 2", description = "d", platform = "YouTube", category = "Tech", priority = "Low", createdAt = now - 10 * day)
        )
        val titles = listOf(
            TitleBankEntity(id = 1, videoTitle = "T1", platform = "YouTube", category = "Tech", createdAt = now - day)
        )
        val scripts = listOf(
            ScriptEntity(id = 1, videoTitle = "S1", platform = "YouTube", category = "Tech", status = "Completed", createdAt = now - day),
            ScriptEntity(id = 2, videoTitle = "S2", platform = "AtoPlay", category = "Tech", status = "Draft", createdAt = now - 3 * day)
        )
        val projects = listOf(
            VideoProjectEntity(id = 1, title = "P1", platform = "YouTube", category = "Tech", currentStage = 8, status = "Published", createdAt = now - day),
            VideoProjectEntity(id = 2, title = "P2", platform = "YouTube", category = "Tech", currentStage = 4, status = "Scheduled", createdAt = now - 2 * day)
        )
        val tasks = listOf(
            TaskEntity(id = 1, title = "Task 1", category = "Editing", isCompleted = true, createdAt = now - day),
            TaskEntity(id = 2, title = "Task 2", category = "Editing", isCompleted = false, createdAt = now - day),
            TaskEntity(id = 3, title = "Task 3", category = "Thumbnail", isCompleted = true, createdAt = now - 2 * day)
        )

        val state = AnalyticsCalculator.calculate(
            notes = notes,
            ideas = ideas,
            titles = titles,
            scripts = scripts,
            projects = projects,
            tasks = tasks,
            filter = AnalyticsFilterState(dateRange = DateRangeFilter.LAST_30_DAYS),
            weeklyGoalTarget = 5,
            monthlyGoalTarget = 20,
            nowMillis = now
        )

        val byKind = state.statCards.associateBy { it.kind }
        assertEquals(2, byKind[StatMetricKind.NOTES]?.count)
        assertEquals(2, byKind[StatMetricKind.IDEAS]?.count)
        assertEquals(1, byKind[StatMetricKind.TITLES]?.count)
        assertEquals(2, byKind[StatMetricKind.SCRIPTS]?.count)
        assertEquals(2, byKind[StatMetricKind.PROJECTS]?.count)
        assertEquals(1, byKind[StatMetricKind.PUBLISHED]?.count)
        assertEquals(1, byKind[StatMetricKind.PENDING_TASKS]?.count)
        assertEquals(2, byKind[StatMetricKind.COMPLETED_TASKS]?.count)

        val rings = state.circularMetrics.associateBy { it.id }
        // Production progress: (8 + 4) / (2 * 8) = 12 / 16 = 75%
        assertEquals(75f, rings["production_progress"]?.percentage ?: -1f, 0.01f)
        // Task completion: 2 / 3 = 66.67%
        assertEquals(66.67f, rings["task_completion"]?.percentage ?: -1f, 0.1f)
        // Script completion: 1 / 2 = 50%
        assertEquals(50f, rings["script_completion"]?.percentage ?: -1f, 0.01f)

        // Funnel checks
        assertEquals(1, state.productionFunnel.first { it.stageNumber == 4 }.count)
        assertEquals(1, state.productionFunnel.first { it.stageNumber == 8 }.count)
        assertEquals(0, state.productionFunnel.first { it.stageNumber == 1 }.count)

        // Date range switch 7d / 90d
        val state7d = AnalyticsCalculator.calculate(
            notes, ideas, titles, scripts, projects, tasks,
            AnalyticsFilterState(dateRange = DateRangeFilter.LAST_7_DAYS),
            nowMillis = now
        )
        assertEquals(7, state7d.contentTrendLine.size)

        val state90d = AnalyticsCalculator.calculate(
            notes, ideas, titles, scripts, projects, tasks,
            AnalyticsFilterState(dateRange = DateRangeFilter.LAST_90_DAYS),
            nowMillis = now
        )
        assertEquals(6, state90d.contentTrendLine.size)

        // Platform filter check
        val ytOnly = AnalyticsCalculator.calculate(
            notes, ideas, titles, scripts, projects, tasks,
            AnalyticsFilterState(selectedPlatform = "YouTube"),
            nowMillis = now
        )
        val ytCards = ytOnly.statCards.associateBy { it.kind }
        assertEquals(1, ytCards[StatMetricKind.SCRIPTS]?.count)
        assertEquals(2, ytCards[StatMetricKind.PROJECTS]?.count)
    }

    @Test
    fun `title usage analytics handles empty state and computes exact usage, components, and custom platforms`() {
        val emptyState = AnalyticsCalculator.calculateTitleUsageAnalytics(emptyList())
        assertEquals(0, emptyState.totalPackages)
        assertEquals(3, emptyState.circularMetrics.size)
        emptyState.circularMetrics.forEach {
            assertEquals(0f, it.percentage, 0.001f)
            assertTrue(!it.percentage.isNaN())
        }
        assertTrue(emptyState.usageDistributionSlices.isEmpty())
        assertEquals(4, emptyState.componentUsageBars.size)
        emptyState.componentUsageBars.forEach { assertEquals(0, it.value) }

        val customPlatforms = listOf(
            com.example.data.local.entity.CustomPlatformEntity(id = 1, name = "BharatTube"),
            com.example.data.local.entity.CustomPlatformEntity(id = 2, name = "Instagram")
        )
        val titles = listOf(
            // Fully Used (4/4) on YouTube
            TitleBankEntity(
                id = 1,
                videoTitle = "YT Full",
                platform = "YouTube",
                isTitleUsed = true,
                isDescriptionUsed = true,
                isHashtagsUsed = true,
                isSeoTagsUsed = true
            ),
            // Partially Used (2/4) on BharatTube
            TitleBankEntity(
                id = 2,
                videoTitle = "BT Partial",
                platform = "BharatTube",
                isTitleUsed = true,
                isDescriptionUsed = false,
                isHashtagsUsed = true,
                isSeoTagsUsed = false
            ),
            // Unused (0/4) on BharatTube
            TitleBankEntity(
                id = 3,
                videoTitle = "BT Unused",
                platform = "BharatTube"
            ),
            // Unused (0/4) on AtoPlay
            TitleBankEntity(
                id = 4,
                videoTitle = "AP Unused",
                platform = "AtoPlay"
            )
        )

        val stats = AnalyticsCalculator.calculateTitleUsageAnalytics(titles, customPlatforms)
        assertEquals(4, stats.totalPackages)
        assertEquals(1, stats.fullyUsedCount)
        assertEquals(1, stats.partiallyUsedCount)
        assertEquals(2, stats.unusedCount)

        val rings = stats.circularMetrics.associateBy { it.id }
        assertEquals(25f, rings["title_package_usage"]?.percentage ?: -1f, 0.01f)
        assertEquals(50f, rings["title_package_unused"]?.percentage ?: -1f, 0.01f)
        assertEquals(25f, rings["title_package_partial"]?.percentage ?: -1f, 0.01f)

        val bars = stats.componentUsageBars.associateBy { it.label }
        assertEquals(2, bars["Titles"]?.value)
        assertEquals(1, bars["Descriptions"]?.value)
        assertEquals(2, bars["Hashtags"]?.value)
        assertEquals(1, bars["SEO Tags"]?.value)

        val byPlatform = stats.platformUsageBreakdown.associateBy { it.platform }
        assertEquals(1, byPlatform["YouTube"]?.usedCount)
        assertEquals(0, byPlatform["YouTube"]?.unusedCount)
        assertEquals(true, byPlatform["BharatTube"]?.isCustomPlatform)
        assertEquals(1, byPlatform["BharatTube"]?.partialCount)
        assertEquals(1, byPlatform["BharatTube"]?.unusedCount)
        assertEquals(1, byPlatform["AtoPlay"]?.unusedCount)
        assertEquals(0, byPlatform["Instagram"]?.totalCount)
    }
}
