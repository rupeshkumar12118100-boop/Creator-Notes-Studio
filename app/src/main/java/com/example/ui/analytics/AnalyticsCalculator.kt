package com.example.ui.analytics

import com.example.data.local.entity.CustomPlatformEntity
import com.example.data.local.entity.IdeaEntity
import com.example.data.local.entity.NoteEntity
import com.example.data.local.entity.ScriptEntity
import com.example.data.local.entity.TaskEntity
import com.example.data.local.entity.TitleBankEntity
import com.example.data.local.entity.TitleUsageStatus
import com.example.data.local.entity.VideoProjectEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

object AnalyticsCalculator {

    private const val DAY_MS = 86_400_000L

    private val funnelStageTitles = listOf(
        "Idea Saved",
        "Research Completed",
        "Title Ready",
        "Script Completed",
        "Recording Completed",
        "Editing Completed",
        "Thumbnail Ready",
        "Published"
    )

    fun computePercentage(completed: Int, total: Int): Float {
        if (total <= 0 || completed <= 0) return 0f
        return ((completed.toFloat() / total.toFloat()) * 100f).coerceIn(0f, 100f)
    }

    fun calculate(
        notes: List<NoteEntity>,
        ideas: List<IdeaEntity>,
        titles: List<TitleBankEntity>,
        scripts: List<ScriptEntity>,
        projects: List<VideoProjectEntity>,
        tasks: List<TaskEntity>,
        filter: AnalyticsFilterState,
        weeklyGoalTarget: Int = 5,
        monthlyGoalTarget: Int = 20,
        nowMillis: Long = System.currentTimeMillis(),
        customPlatforms: List<CustomPlatformEntity> = emptyList()
    ): DashboardAnalyticsState {
        // Dynamic filter options from actual DB records + custom platforms
        val platforms = buildList {
            add("All")
            val discovered = (
                ideas.map { it.platform } +
                    titles.map { it.platform } +
                    scripts.map { it.platform } +
                    projects.map { it.platform } +
                    customPlatforms.map { it.name }
                ).map { it.trim() }
                .filter { it.isNotBlank() }
                .distinct()
                .sorted()
            addAll(discovered)
        }

        val categories = buildList {
            add("All")
            val discovered = (
                notes.map { it.folder } +
                    ideas.map { it.category } +
                    titles.map { it.category } +
                    scripts.map { it.category } +
                    projects.map { it.category } +
                    tasks.map { it.category }
                ).map { it.trim() }
                .filter { it.isNotBlank() }
                .distinct()
                .sorted()
            addAll(discovered)
        }

        val platformFilter = filter.selectedPlatform
        val categoryFilter = filter.selectedCategory

        // Apply selected platform & category filters cleanly
        val filteredNotes = notes.filter { note ->
            (categoryFilter == "All" || note.folder.equals(categoryFilter, ignoreCase = true)) &&
                (platformFilter == "All" || note.folder.equals(platformFilter, ignoreCase = true) ||
                    note.tags.contains(platformFilter, ignoreCase = true))
        }
        val filteredIdeas = ideas.filter { idea ->
            (platformFilter == "All" || idea.platform.equals(platformFilter, ignoreCase = true)) &&
                (categoryFilter == "All" || idea.category.equals(categoryFilter, ignoreCase = true))
        }
        val filteredTitles = titles.filter { title ->
            (platformFilter == "All" || title.platform.equals(platformFilter, ignoreCase = true)) &&
                (categoryFilter == "All" || title.category.equals(categoryFilter, ignoreCase = true))
        }
        val filteredScripts = scripts.filter { script ->
            (platformFilter == "All" || script.platform.equals(platformFilter, ignoreCase = true)) &&
                (categoryFilter == "All" || script.category.equals(categoryFilter, ignoreCase = true))
        }
        val filteredProjects = projects.filter { project ->
            (platformFilter == "All" || project.platform.equals(platformFilter, ignoreCase = true)) &&
                (categoryFilter == "All" || project.category.equals(categoryFilter, ignoreCase = true))
        }
        val filteredTasks = tasks.filter { task ->
            categoryFilter == "All" || task.category.equals(categoryFilter, ignoreCase = true)
        }

        val windowMs = filter.dateRange.days * DAY_MS
        val currentStart = nowMillis - windowMs
        val previousStart = currentStart - windowMs

        val publishedProjects = filteredProjects.filter { isProjectPublished(it) }
        val pendingTasks = filteredTasks.filter { !it.isCompleted }
        val completedTasks = filteredTasks.filter { it.isCompleted }

        // A. 8 Statistics Cards with real historical trend comparison
        val statCards = listOf(
            StatCardMetric(
                kind = StatMetricKind.NOTES,
                label = "Total Notes",
                count = filteredNotes.size,
                trendLabel = computeTrendLabel(
                    filteredNotes.map { it.createdAt },
                    currentStart,
                    previousStart,
                    nowMillis,
                    filter.dateRange.days
                ),
                isPositiveTrend = isPositiveDelta(
                    filteredNotes.map { it.createdAt },
                    currentStart,
                    previousStart,
                    nowMillis
                ),
                tone = StatSemanticTone.INDIGO,
                targetRoute = "notes",
                filterValue = categoryFilter.takeIf { it != "All" }
            ),
            StatCardMetric(
                kind = StatMetricKind.IDEAS,
                label = "Total Ideas",
                count = filteredIdeas.size,
                trendLabel = computeTrendLabel(
                    filteredIdeas.map { it.createdAt },
                    currentStart,
                    previousStart,
                    nowMillis,
                    filter.dateRange.days
                ),
                isPositiveTrend = isPositiveDelta(
                    filteredIdeas.map { it.createdAt },
                    currentStart,
                    previousStart,
                    nowMillis
                ),
                tone = StatSemanticTone.AMBER,
                targetRoute = "ideas"
            ),
            StatCardMetric(
                kind = StatMetricKind.TITLES,
                label = "Total Titles",
                count = filteredTitles.size,
                trendLabel = computeTrendLabel(
                    filteredTitles.map { it.createdAt },
                    currentStart,
                    previousStart,
                    nowMillis,
                    filter.dateRange.days
                ),
                isPositiveTrend = isPositiveDelta(
                    filteredTitles.map { it.createdAt },
                    currentStart,
                    previousStart,
                    nowMillis
                ),
                tone = StatSemanticTone.CYAN,
                targetRoute = "titles",
                filterValue = platformFilter.takeIf { it != "All" }
            ),
            StatCardMetric(
                kind = StatMetricKind.SCRIPTS,
                label = "Total Scripts",
                count = filteredScripts.size,
                trendLabel = computeTrendLabel(
                    filteredScripts.map { it.createdAt },
                    currentStart,
                    previousStart,
                    nowMillis,
                    filter.dateRange.days
                ),
                isPositiveTrend = isPositiveDelta(
                    filteredScripts.map { it.createdAt },
                    currentStart,
                    previousStart,
                    nowMillis
                ),
                tone = StatSemanticTone.VIOLET,
                targetRoute = "scripts"
            ),
            StatCardMetric(
                kind = StatMetricKind.PROJECTS,
                label = "Video Projects",
                count = filteredProjects.size,
                trendLabel = computeTrendLabel(
                    filteredProjects.map { it.createdAt },
                    currentStart,
                    previousStart,
                    nowMillis,
                    filter.dateRange.days
                ),
                isPositiveTrend = isPositiveDelta(
                    filteredProjects.map { it.createdAt },
                    currentStart,
                    previousStart,
                    nowMillis
                ),
                tone = StatSemanticTone.BLUE,
                targetRoute = "production"
            ),
            StatCardMetric(
                kind = StatMetricKind.PUBLISHED,
                label = "Published Videos",
                count = publishedProjects.size,
                trendLabel = if (filteredProjects.isEmpty()) "0% of pipeline"
                else "${computePercentage(publishedProjects.size, filteredProjects.size).roundToInt()}% of projects",
                isPositiveTrend = if (publishedProjects.isNotEmpty()) true else null,
                tone = StatSemanticTone.EMERALD,
                targetRoute = "production",
                filterValue = "Published"
            ),
            StatCardMetric(
                kind = StatMetricKind.PENDING_TASKS,
                label = "Pending Tasks",
                count = pendingTasks.size,
                trendLabel = if (filteredTasks.isEmpty()) "No tasks yet"
                else "${pendingTasks.count { it.priority.equals("High", true) }} high priority",
                isPositiveTrend = if (pendingTasks.isEmpty() && filteredTasks.isNotEmpty()) true else null,
                tone = StatSemanticTone.ROSE,
                targetRoute = "tasks",
                filterValue = "pending"
            ),
            StatCardMetric(
                kind = StatMetricKind.COMPLETED_TASKS,
                label = "Completed Tasks",
                count = completedTasks.size,
                trendLabel = if (filteredTasks.isEmpty()) "0% done"
                else "${computePercentage(completedTasks.size, filteredTasks.size).roundToInt()}% done",
                isPositiveTrend = if (completedTasks.isNotEmpty()) true else null,
                tone = StatSemanticTone.EMERALD,
                targetRoute = "tasks",
                filterValue = "completed"
            )
        )

        // B. 5 Circular Progress Indicators
        val completedStagesSum = filteredProjects.sumOf { it.currentStage.coerceIn(0, 8) }
        val totalStagesPossible = filteredProjects.size * 8
        val productionProgressPct = computePercentage(completedStagesSum, totalStagesPossible)

        val taskCompletionPct = computePercentage(completedTasks.size, filteredTasks.size)

        val allContentTimestamps = (
            filteredNotes.map { it.createdAt } +
                filteredIdeas.map { it.createdAt } +
                filteredTitles.map { it.createdAt } +
                filteredScripts.map { it.createdAt } +
                filteredProjects.map { it.createdAt }
            )
        val createdLast7Days = allContentTimestamps.count { it >= nowMillis - (7 * DAY_MS) }
        val createdLast30Days = allContentTimestamps.count { it >= nowMillis - (30 * DAY_MS) }

        val safeWeeklyTarget = weeklyGoalTarget.coerceAtLeast(1)
        val safeMonthlyTarget = monthlyGoalTarget.coerceAtLeast(1)

        val weeklyGoalPct = computePercentage(createdLast7Days.coerceAtMost(safeWeeklyTarget), safeWeeklyTarget)
        val monthlyGoalPct = computePercentage(createdLast30Days.coerceAtMost(safeMonthlyTarget), safeMonthlyTarget)

        val completedScriptsCount = filteredScripts.count {
            it.status.equals("Completed", ignoreCase = true) || it.status.equals("Ready", ignoreCase = true)
        }
        val scriptCompletionPct = computePercentage(completedScriptsCount, filteredScripts.size)

        val circularMetrics = listOf(
            CircularProgressMetric(
                id = "production_progress",
                title = "Video Production",
                completed = completedStagesSum,
                total = totalStagesPossible,
                percentage = productionProgressPct,
                subtitle = if (totalStagesPossible == 0) "No active projects" else "$completedStagesSum / $totalStagesPossible stages",
                tone = StatSemanticTone.INDIGO
            ),
            CircularProgressMetric(
                id = "task_completion",
                title = "Task Completion",
                completed = completedTasks.size,
                total = filteredTasks.size,
                percentage = taskCompletionPct,
                subtitle = if (filteredTasks.isEmpty()) "No tasks added" else "${completedTasks.size} / ${filteredTasks.size} tasks",
                tone = StatSemanticTone.EMERALD
            ),
            CircularProgressMetric(
                id = "weekly_goal",
                title = "Weekly Goal",
                completed = createdLast7Days,
                total = safeWeeklyTarget,
                percentage = weeklyGoalPct,
                subtitle = "$createdLast7Days / $safeWeeklyTarget items (7d)",
                tone = StatSemanticTone.CYAN
            ),
            CircularProgressMetric(
                id = "monthly_goal",
                title = "Monthly Goal",
                completed = createdLast30Days,
                total = safeMonthlyTarget,
                percentage = monthlyGoalPct,
                subtitle = "$createdLast30Days / $safeMonthlyTarget items (30d)",
                tone = StatSemanticTone.VIOLET
            ),
            CircularProgressMetric(
                id = "script_completion",
                title = "Script Completion",
                completed = completedScriptsCount,
                total = filteredScripts.size,
                percentage = scriptCompletionPct,
                subtitle = if (filteredScripts.isEmpty()) "No scripts yet" else "$completedScriptsCount / ${filteredScripts.size} ready",
                tone = StatSemanticTone.BLUE
            )
        )

        // C. 4 Donut Charts
        val platformCounts = buildMap<String, Int> {
            (filteredIdeas.map { it.platform } +
                filteredTitles.map { it.platform } +
                filteredScripts.map { it.platform } +
                filteredProjects.map { it.platform }
                ).forEach { raw ->
                    val key = raw.trim().ifBlank { "Unspecified" }
                    put(key, (get(key) ?: 0) + 1)
                }
        }
        val platformTotal = platformCounts.values.sum()
        val platformDistribution = platformCounts.entries
            .sortedByDescending { it.value }
            .map { (name, count) ->
                ChartSlice(
                    label = name,
                    count = count,
                    percentage = computePercentage(count, platformTotal),
                    targetRoute = "titles",
                    filterKey = name
                )
            }

        val statusCounts = buildMap<String, Int> {
            filteredProjects.forEach { project ->
                val statusLabel = when {
                    isProjectPublished(project) -> "Published"
                    project.status.equals("Scheduled", ignoreCase = true) || project.currentStage >= 3 -> "In Progress"
                    else -> "Draft"
                }
                put(statusLabel, (get(statusLabel) ?: 0) + 1)
            }
        }
        val statusTotal = statusCounts.values.sum()
        val videoStatusDistribution = statusCounts.entries
            .sortedByDescending { it.value }
            .map { (status, count) ->
                ChartSlice(
                    label = status,
                    count = count,
                    percentage = computePercentage(count, statusTotal),
                    targetRoute = "production",
                    filterKey = status
                )
            }

        val noteFolderCounts = filteredNotes.groupingBy { it.folder.trim().ifBlank { "Uncategorized" } }.eachCount()
        val notesTotal = noteFolderCounts.values.sum()
        val notesByCategory = noteFolderCounts.entries
            .sortedByDescending { it.value }
            .map { (folder, count) ->
                ChartSlice(
                    label = folder,
                    count = count,
                    percentage = computePercentage(count, notesTotal),
                    targetRoute = "notes",
                    filterKey = folder
                )
            }

        val ideaPriorityCounts = filteredIdeas.groupingBy {
            when (it.priority.trim().lowercase()) {
                "high" -> "High"
                "low" -> "Low"
                else -> "Medium"
            }
        }.eachCount()
        val ideasTotal = ideaPriorityCounts.values.sum()
        val orderedPriorities = listOf("High", "Medium", "Low")
        val ideasByPriority = orderedPriorities.mapNotNull { priority ->
            val count = ideaPriorityCounts[priority] ?: 0
            if (count > 0) {
                ChartSlice(
                    label = priority,
                    count = count,
                    percentage = computePercentage(count, ideasTotal),
                    targetRoute = "ideas",
                    filterKey = priority
                )
            } else null
        }

        // D. 4 Bar Charts
        val weeklyContentActivity = buildDailyBuckets(
            timestamps = allContentTimestamps,
            days = 7,
            nowMillis = nowMillis,
            targetRoute = "notes"
        )

        val monthlyContentActivity = buildMonthlyBuckets(
            timestamps = allContentTimestamps,
            months = 6,
            nowMillis = nowMillis,
            targetRoute = "production"
        )

        val completedTaskTimestamps = completedTasks.map { it.createdAt }
        val weeklyTaskCompletion = buildDailyBuckets(
            timestamps = completedTaskTimestamps,
            days = 7,
            nowMillis = nowMillis,
            targetRoute = "tasks"
        )

        val platformContentCreation = platformCounts.entries
            .sortedByDescending { it.value }
            .take(6)
            .map { (platform, count) ->
                ChartBarPoint(
                    label = platform,
                    value = count,
                    secondaryLabel = "$count items",
                    targetRoute = "titles",
                    filterKey = platform
                )
            }

        // E. Line Chart responsive to DateRangeFilter (7d / 30d / 90d)
        val contentTrendLine = buildTrendSeries(
            timestamps = allContentTimestamps,
            range = filter.dateRange,
            nowMillis = nowMillis
        )

        // F. Video Production Funnel (all 8 stages)
        val totalProjectsCount = filteredProjects.size
        val stageCounts = (1..8).associateWith { stage ->
            filteredProjects.count { it.currentStage == stage }
        }
        val productionFunnel = (1..8).map { stage ->
            val count = stageCounts[stage] ?: 0
            FunnelStageMetric(
                stageNumber = stage,
                stageLabel = funnelStageTitles[stage - 1],
                count = count,
                percentageOfTotal = computePercentage(count, totalProjectsCount)
            )
        }

        // G. Title Bank Usage Analytics (Rings, Used vs Unused Donut, Component Bars, Platform Breakdown)
        val titleUsageAnalytics = calculateTitleUsageAnalytics(
            titles = filteredTitles,
            customPlatforms = customPlatforms,
            selectedPlatformFilter = platformFilter
        )

        return DashboardAnalyticsState(
            filter = filter,
            availablePlatforms = platforms,
            availableCategories = categories,
            statCards = statCards,
            circularMetrics = circularMetrics,
            platformDistribution = platformDistribution,
            videoStatusDistribution = videoStatusDistribution,
            notesByCategory = notesByCategory,
            ideasByPriority = ideasByPriority,
            weeklyContentActivity = weeklyContentActivity,
            monthlyContentActivity = monthlyContentActivity,
            weeklyTaskCompletion = weeklyTaskCompletion,
            platformContentCreation = platformContentCreation,
            contentTrendLine = contentTrendLine,
            productionFunnel = productionFunnel,
            totalProjectsInFunnel = totalProjectsCount,
            titleUsageAnalytics = titleUsageAnalytics
        )
    }

    fun calculateTitleUsageAnalytics(
        titles: List<TitleBankEntity>,
        customPlatforms: List<CustomPlatformEntity> = emptyList(),
        selectedPlatformFilter: String = "All"
    ): TitleUsageAnalytics {
        val total = titles.size
        val fullyUsed = titles.count { it.usageStatus == TitleUsageStatus.USED }
        val partiallyUsed = titles.count { it.usageStatus == TitleUsageStatus.PARTIALLY_USED }
        val unused = titles.count { it.usageStatus == TitleUsageStatus.UNUSED }

        val usagePct = computePercentage(fullyUsed, total)
        val unusedPct = computePercentage(unused, total)
        val partialPct = computePercentage(partiallyUsed, total)

        val circularMetrics = listOf(
            CircularProgressMetric(
                id = "title_package_usage",
                title = "Title Package Usage",
                completed = fullyUsed,
                total = total,
                percentage = usagePct,
                subtitle = if (total == 0) "No titles saved" else "$fullyUsed / $total used",
                tone = StatSemanticTone.EMERALD
            ),
            CircularProgressMetric(
                id = "title_package_unused",
                title = "Unused Titles",
                completed = unused,
                total = total,
                percentage = unusedPct,
                subtitle = if (total == 0) "No titles saved" else "$unused / $total unused",
                tone = StatSemanticTone.CYAN
            ),
            CircularProgressMetric(
                id = "title_package_partial",
                title = "Partially Used",
                completed = partiallyUsed,
                total = total,
                percentage = partialPct,
                subtitle = if (total == 0) "No titles saved" else "$partiallyUsed / $total partial",
                tone = StatSemanticTone.AMBER
            )
        )

        val usageSlices = if (total == 0) {
            emptyList()
        } else {
            listOf(
                ChartSlice(
                    label = TitleUsageStatus.USED.label,
                    count = fullyUsed,
                    percentage = usagePct,
                    targetRoute = "titles",
                    filterKey = TitleUsageStatus.USED.name
                ),
                ChartSlice(
                    label = TitleUsageStatus.PARTIALLY_USED.label,
                    count = partiallyUsed,
                    percentage = partialPct,
                    targetRoute = "titles",
                    filterKey = TitleUsageStatus.PARTIALLY_USED.name
                ),
                ChartSlice(
                    label = TitleUsageStatus.UNUSED.label,
                    count = unused,
                    percentage = unusedPct,
                    targetRoute = "titles",
                    filterKey = TitleUsageStatus.UNUSED.name
                )
            ).filter { it.count > 0 }
        }

        val titleCompUsed = titles.count { it.isTitleUsed }
        val descCompUsed = titles.count { it.isDescriptionUsed }
        val hashtagsCompUsed = titles.count { it.isHashtagsUsed }
        val seoTagsCompUsed = titles.count { it.isSeoTagsUsed }

        val componentBars = listOf(
            ChartBarPoint(
                label = "Titles",
                value = titleCompUsed,
                secondaryLabel = "Titles used: $titleCompUsed / $total",
                targetRoute = "titles"
            ),
            ChartBarPoint(
                label = "Descriptions",
                value = descCompUsed,
                secondaryLabel = "Descriptions used: $descCompUsed / $total",
                targetRoute = "titles"
            ),
            ChartBarPoint(
                label = "Hashtags",
                value = hashtagsCompUsed,
                secondaryLabel = "Hashtags used: $hashtagsCompUsed / $total",
                targetRoute = "titles"
            ),
            ChartBarPoint(
                label = "SEO Tags",
                value = seoTagsCompUsed,
                secondaryLabel = "SEO Tags used: $seoTagsCompUsed / $total",
                targetRoute = "titles"
            )
        )

        val corePlatforms = listOf("YouTube", "AtoPlay", "Bideo", "Soraivy")
        val customPlatformNames = customPlatforms.map { it.name.trim() }.filter { it.isNotBlank() }
        val customLookup = customPlatformNames.map { it.lowercase() }.toSet()
        val extraPlatformsFromTitles = titles.map { it.platform.trim() }.filter { it.isNotBlank() }

        val orderedPlatformNames = buildList {
            if (selectedPlatformFilter != "All") {
                add(selectedPlatformFilter)
            } else {
                corePlatforms.forEach { add(it) }
                customPlatformNames.forEach { name ->
                    if (none { it.equals(name, ignoreCase = true) }) add(name)
                }
                extraPlatformsFromTitles.forEach { name ->
                    if (none { it.equals(name, ignoreCase = true) }) add(name)
                }
            }
        }

        val platformBreakdown = orderedPlatformNames.map { platformName ->
            val matching = titles.filter { it.platform.trim().equals(platformName, ignoreCase = true) }
            PlatformTitleUsagePoint(
                platform = platformName,
                usedCount = matching.count { it.usageStatus == TitleUsageStatus.USED },
                partialCount = matching.count { it.usageStatus == TitleUsageStatus.PARTIALLY_USED },
                unusedCount = matching.count { it.usageStatus == TitleUsageStatus.UNUSED },
                isCustomPlatform = platformName.lowercase() in customLookup
            )
        }

        return TitleUsageAnalytics(
            totalPackages = total,
            unusedCount = unused,
            partiallyUsedCount = partiallyUsed,
            fullyUsedCount = fullyUsed,
            circularMetrics = circularMetrics,
            usageDistributionSlices = usageSlices,
            componentUsageBars = componentBars,
            platformUsageBreakdown = platformBreakdown
        )
    }

    private fun isProjectPublished(project: VideoProjectEntity): Boolean {
        return project.currentStage >= 8 || project.status.equals("Published", ignoreCase = true)
    }

    private fun computeTrendLabel(
        timestamps: List<Long>,
        currentStart: Long,
        previousStart: Long,
        nowMillis: Long,
        windowDays: Int
    ): String {
        val currentCount = timestamps.count { it in currentStart..nowMillis }
        val prevCount = timestamps.count { it in previousStart until currentStart }
        return when {
            currentCount == 0 && prevCount == 0 -> "0 in ${windowDays}d"
            prevCount == 0 -> "+$currentCount in ${windowDays}d"
            else -> {
                val deltaPct = (((currentCount - prevCount).toFloat() / prevCount.toFloat()) * 100f).roundToInt()
                when {
                    deltaPct > 0 -> "+$deltaPct% vs prev"
                    deltaPct < 0 -> "$deltaPct% vs prev"
                    else -> "Steady ($currentCount)"
                }
            }
        }
    }

    private fun isPositiveDelta(
        timestamps: List<Long>,
        currentStart: Long,
        previousStart: Long,
        nowMillis: Long
    ): Boolean? {
        val currentCount = timestamps.count { it in currentStart..nowMillis }
        val prevCount = timestamps.count { it in previousStart until currentStart }
        return when {
            currentCount > prevCount -> true
            currentCount < prevCount -> false
            else -> null
        }
    }

    private fun startOfDay(timeMillis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = timeMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    private fun buildDailyBuckets(
        timestamps: List<Long>,
        days: Int,
        nowMillis: Long,
        targetRoute: String
    ): List<ChartBarPoint> {
        val dayFmt = SimpleDateFormat("EEE", Locale.getDefault())
        val fullFmt = SimpleDateFormat("MMM d", Locale.getDefault())
        val todayStart = startOfDay(nowMillis)
        return (days - 1 downTo 0).map { offset ->
            val bucketStart = todayStart - (offset * DAY_MS)
            val bucketEnd = bucketStart + DAY_MS - 1
            val count = timestamps.count { it in bucketStart..bucketEnd }
            val date = Date(bucketStart)
            ChartBarPoint(
                label = dayFmt.format(date),
                value = count,
                secondaryLabel = "${fullFmt.format(date)}: $count",
                targetRoute = targetRoute
            )
        }
    }

    private fun buildMonthlyBuckets(
        timestamps: List<Long>,
        months: Int,
        nowMillis: Long,
        targetRoute: String
    ): List<ChartBarPoint> {
        val monthFmt = SimpleDateFormat("MMM", Locale.getDefault())
        val fullFmt = SimpleDateFormat("MMM yyyy", Locale.getDefault())
        val baseCal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return (months - 1 downTo 0).map { offset ->
            val calStart = (baseCal.clone() as Calendar).apply { add(Calendar.MONTH, -offset) }
            val calEnd = (calStart.clone() as Calendar).apply { add(Calendar.MONTH, 1) }
            val startMs = calStart.timeInMillis
            val endMs = calEnd.timeInMillis - 1
            val count = timestamps.count { it in startMs..endMs }
            val date = calStart.time
            ChartBarPoint(
                label = monthFmt.format(date),
                value = count,
                secondaryLabel = "${fullFmt.format(date)}: $count",
                targetRoute = targetRoute
            )
        }
    }

    private fun buildTrendSeries(
        timestamps: List<Long>,
        range: DateRangeFilter,
        nowMillis: Long
    ): List<ChartLinePoint> {
        val shortDateFmt = SimpleDateFormat("MMM d", Locale.getDefault())
        val todayStart = startOfDay(nowMillis)

        return when (range) {
            DateRangeFilter.LAST_7_DAYS -> {
                (6 downTo 0).map { offset ->
                    val start = todayStart - (offset * DAY_MS)
                    val end = start + DAY_MS - 1
                    val count = timestamps.count { it in start..end }
                    val label = shortDateFmt.format(Date(start))
                    ChartLinePoint(
                        label = label,
                        value = count,
                        tooltipDetail = "$label: $count created"
                    )
                }
            }
            DateRangeFilter.LAST_30_DAYS -> {
                // 6 buckets of 5 days each for clean, readable mobile axis labels
                (5 downTo 0).map { bucketIdx ->
                    val bucketEnd = todayStart + DAY_MS - 1 - (bucketIdx * 5 * DAY_MS)
                    val bucketStart = bucketEnd - (5 * DAY_MS) + 1
                    val count = timestamps.count { it in bucketStart..bucketEnd }
                    val label = shortDateFmt.format(Date(bucketStart))
                    ChartLinePoint(
                        label = label,
                        value = count,
                        tooltipDetail = "$label – ${shortDateFmt.format(Date(bucketEnd))}: $count"
                    )
                }
            }
            DateRangeFilter.LAST_90_DAYS -> {
                // 6 buckets of 15 days each
                (5 downTo 0).map { bucketIdx ->
                    val bucketEnd = todayStart + DAY_MS - 1 - (bucketIdx * 15 * DAY_MS)
                    val bucketStart = bucketEnd - (15 * DAY_MS) + 1
                    val count = timestamps.count { it in bucketStart..bucketEnd }
                    val label = shortDateFmt.format(Date(bucketStart))
                    ChartLinePoint(
                        label = label,
                        value = count,
                        tooltipDetail = "$label – ${shortDateFmt.format(Date(bucketEnd))}: $count"
                    )
                }
            }
        }
    }
}
