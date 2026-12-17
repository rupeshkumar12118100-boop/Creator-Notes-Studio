package com.example.ui.analytics

import com.example.data.local.entity.CustomPlatformEntity
import com.example.data.local.entity.IdeaEntity
import com.example.data.local.entity.NoteEntity
import com.example.data.local.entity.ScriptEntity
import com.example.data.local.entity.TaskEntity
import com.example.data.local.entity.TitleBankEntity
import com.example.data.local.entity.TitleUsageStatus
import com.example.data.local.entity.VideoProjectEntity
import com.example.ui.i18n.EnglishStrings
import com.example.ui.i18n.StudioStrings
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import kotlin.math.roundToInt

object AnalyticsCalculator {

    private const val DAY_MS = 86_400_000L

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
        customPlatforms: List<CustomPlatformEntity> = emptyList(),
        strings: StudioStrings = EnglishStrings
    ): DashboardAnalyticsState {
        // Dynamic filter options preserving core platform order + custom platforms
        val platforms = buildList {
            add("All")
            val discovered = (
                listOf("BharatTube", "AtoPlay", "Soraivy", "Bideo") +
                    customPlatforms.map { it.name } +
                    ideas.map { it.platform } +
                    titles.map { it.platform } +
                    scripts.map { it.platform } +
                    projects.map { it.platform }
                ).map { it.trim() }
                .filter { it.isNotBlank() && !it.equals("All", ignoreCase = true) }
                .distinctBy { it.lowercase() }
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
                label = strings.metricTotalNotes,
                count = filteredNotes.size,
                trendLabel = computeTrendLabel(
                    filteredNotes.map { it.createdAt },
                    currentStart,
                    previousStart,
                    nowMillis,
                    filter.dateRange.days,
                    strings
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
                label = strings.metricTotalIdeas,
                count = filteredIdeas.size,
                trendLabel = computeTrendLabel(
                    filteredIdeas.map { it.createdAt },
                    currentStart,
                    previousStart,
                    nowMillis,
                    filter.dateRange.days,
                    strings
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
                label = strings.metricTotalTitles,
                count = filteredTitles.size,
                trendLabel = computeTrendLabel(
                    filteredTitles.map { it.createdAt },
                    currentStart,
                    previousStart,
                    nowMillis,
                    filter.dateRange.days,
                    strings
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
                label = strings.metricTotalScripts,
                count = filteredScripts.size,
                trendLabel = computeTrendLabel(
                    filteredScripts.map { it.createdAt },
                    currentStart,
                    previousStart,
                    nowMillis,
                    filter.dateRange.days,
                    strings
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
                label = strings.metricVideoProjects,
                count = filteredProjects.size,
                trendLabel = computeTrendLabel(
                    filteredProjects.map { it.createdAt },
                    currentStart,
                    previousStart,
                    nowMillis,
                    filter.dateRange.days,
                    strings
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
                label = strings.metricPublishedVideos,
                count = publishedProjects.size,
                trendLabel = if (filteredProjects.isEmpty()) strings.zeroPctPipeline
                else strings.pctOfProjects(computePercentage(publishedProjects.size, filteredProjects.size).roundToInt()),
                isPositiveTrend = if (publishedProjects.isNotEmpty()) true else null,
                tone = StatSemanticTone.EMERALD,
                targetRoute = "production",
                filterValue = "Published"
            ),
            StatCardMetric(
                kind = StatMetricKind.PENDING_TASKS,
                label = strings.metricPendingTasks,
                count = pendingTasks.size,
                trendLabel = if (filteredTasks.isEmpty()) strings.noTasksYet
                else strings.highPriorityCount(pendingTasks.count { it.priority.equals("High", true) }),
                isPositiveTrend = if (pendingTasks.isEmpty() && filteredTasks.isNotEmpty()) true else null,
                tone = StatSemanticTone.ROSE,
                targetRoute = "tasks",
                filterValue = "pending"
            ),
            StatCardMetric(
                kind = StatMetricKind.COMPLETED_TASKS,
                label = strings.metricCompletedTasks,
                count = completedTasks.size,
                trendLabel = if (filteredTasks.isEmpty()) strings.pctDone(0)
                else strings.pctDone(computePercentage(completedTasks.size, filteredTasks.size).roundToInt()),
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
                title = strings.ringVideoProduction,
                completed = completedStagesSum,
                total = totalStagesPossible,
                percentage = productionProgressPct,
                subtitle = if (totalStagesPossible == 0) strings.ringNoActiveProjects else strings.stagesRatio(completedStagesSum, totalStagesPossible),
                tone = StatSemanticTone.INDIGO
            ),
            CircularProgressMetric(
                id = "task_completion",
                title = strings.ringTaskCompletion,
                completed = completedTasks.size,
                total = filteredTasks.size,
                percentage = taskCompletionPct,
                subtitle = if (filteredTasks.isEmpty()) strings.ringNoTasksAdded else strings.tasksRatio(completedTasks.size, filteredTasks.size),
                tone = StatSemanticTone.EMERALD
            ),
            CircularProgressMetric(
                id = "weekly_goal",
                title = strings.ringWeeklyGoal,
                completed = createdLast7Days,
                total = safeWeeklyTarget,
                percentage = weeklyGoalPct,
                subtitle = strings.items7dRatio(createdLast7Days, safeWeeklyTarget),
                tone = StatSemanticTone.CYAN
            ),
            CircularProgressMetric(
                id = "monthly_goal",
                title = strings.ringMonthlyGoal,
                completed = createdLast30Days,
                total = safeMonthlyTarget,
                percentage = monthlyGoalPct,
                subtitle = strings.items30dRatio(createdLast30Days, safeMonthlyTarget),
                tone = StatSemanticTone.VIOLET
            ),
            CircularProgressMetric(
                id = "script_completion",
                title = strings.ringScriptCompletion,
                completed = completedScriptsCount,
                total = filteredScripts.size,
                percentage = scriptCompletionPct,
                subtitle = if (filteredScripts.isEmpty()) strings.ringNoScriptsYet else strings.readyRatio(completedScriptsCount, filteredScripts.size),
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
                    val key = raw.trim().ifBlank { "" }
                    put(key, (get(key) ?: 0) + 1)
                }
        }
        val platformTotal = platformCounts.values.sum()
        val platformDistribution = platformCounts.entries
            .sortedByDescending { it.value }
            .map { (name, count) ->
                ChartSlice(
                    label = name.ifBlank { strings.unspecifiedLabel },
                    count = count,
                    percentage = computePercentage(count, platformTotal),
                    targetRoute = "titles",
                    filterKey = name.ifBlank { null }
                )
            }

        val statusCounts = buildMap<String, Int> {
            filteredProjects.forEach { project ->
                val statusKey = when {
                    isProjectPublished(project) -> "Published"
                    project.status.equals("Scheduled", ignoreCase = true) || project.currentStage >= 3 -> "In Progress"
                    else -> "Draft"
                }
                put(statusKey, (get(statusKey) ?: 0) + 1)
            }
        }
        val statusTotal = statusCounts.values.sum()
        val videoStatusDistribution = statusCounts.entries
            .sortedByDescending { it.value }
            .map { (statusKey, count) ->
                ChartSlice(
                    label = strings.statusBadgeLabel(statusKey),
                    count = count,
                    percentage = computePercentage(count, statusTotal),
                    targetRoute = "production",
                    filterKey = statusKey
                )
            }

        val noteFolderCounts = filteredNotes.groupingBy { it.folder.trim() }.eachCount()
        val notesTotal = noteFolderCounts.values.sum()
        val notesByCategory = noteFolderCounts.entries
            .sortedByDescending { it.value }
            .map { (folderKey, count) ->
                ChartSlice(
                    label = if (folderKey.isBlank()) strings.uncategorizedLabel else strings.noteFolderLabel(folderKey),
                    count = count,
                    percentage = computePercentage(count, notesTotal),
                    targetRoute = "notes",
                    filterKey = folderKey.ifBlank { null }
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
                    label = strings.priorityLabel(priority),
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
            targetRoute = "notes",
            strings = strings
        )

        val monthlyContentActivity = buildMonthlyBuckets(
            timestamps = allContentTimestamps,
            months = 6,
            nowMillis = nowMillis,
            targetRoute = "production",
            strings = strings
        )

        val completedTaskTimestamps = completedTasks.map { it.createdAt }
        val weeklyTaskCompletion = buildDailyBuckets(
            timestamps = completedTaskTimestamps,
            days = 7,
            nowMillis = nowMillis,
            targetRoute = "tasks",
            strings = strings
        )

        val platformContentCreation = platformCounts.entries
            .sortedByDescending { it.value }
            .take(6)
            .map { (platform, count) ->
                ChartBarPoint(
                    label = platform.ifBlank { strings.unspecifiedLabel },
                    value = count,
                    secondaryLabel = strings.itemsCountLabel(count),
                    targetRoute = "titles",
                    filterKey = platform.ifBlank { null }
                )
            }

        // E. Line Chart responsive to DateRangeFilter (7d / 30d / 90d)
        val contentTrendLine = buildTrendSeries(
            timestamps = allContentTimestamps,
            range = filter.dateRange,
            nowMillis = nowMillis,
            strings = strings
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
                stageLabel = strings.productionStageLabel(stage),
                count = count,
                percentageOfTotal = computePercentage(count, totalProjectsCount)
            )
        }

        // G. Title Bank Usage Analytics (Rings, Used vs Unused Donut, Component Bars, Platform Breakdown)
        val titleUsageAnalytics = calculateTitleUsageAnalytics(
            titles = filteredTitles,
            customPlatforms = customPlatforms,
            selectedPlatformFilter = platformFilter,
            strings = strings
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
        selectedPlatformFilter: String = "All",
        strings: StudioStrings = EnglishStrings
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
                title = strings.ringTitlePackageUsage,
                completed = fullyUsed,
                total = total,
                percentage = usagePct,
                subtitle = if (total == 0) strings.ringNoTitlesSaved else strings.usedRatio(fullyUsed, total),
                tone = StatSemanticTone.EMERALD
            ),
            CircularProgressMetric(
                id = "title_package_unused",
                title = strings.ringUnusedTitles,
                completed = unused,
                total = total,
                percentage = unusedPct,
                subtitle = if (total == 0) strings.ringNoTitlesSaved else strings.unusedRatio(unused, total),
                tone = StatSemanticTone.CYAN
            ),
            CircularProgressMetric(
                id = "title_package_partial",
                title = strings.ringPartiallyUsed,
                completed = partiallyUsed,
                total = total,
                percentage = partialPct,
                subtitle = if (total == 0) strings.ringNoTitlesSaved else strings.partialRatio(partiallyUsed, total),
                tone = StatSemanticTone.AMBER
            )
        )

        val usageSlices = if (total == 0) {
            emptyList()
        } else {
            listOf(
                ChartSlice(
                    label = strings.titleUsageLabel(TitleUsageStatus.USED),
                    count = fullyUsed,
                    percentage = usagePct,
                    targetRoute = "titles",
                    filterKey = TitleUsageStatus.USED.name
                ),
                ChartSlice(
                    label = strings.titleUsageLabel(TitleUsageStatus.PARTIALLY_USED),
                    count = partiallyUsed,
                    percentage = partialPct,
                    targetRoute = "titles",
                    filterKey = TitleUsageStatus.PARTIALLY_USED.name
                ),
                ChartSlice(
                    label = strings.titleUsageLabel(TitleUsageStatus.UNUSED),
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
                label = strings.componentTitles,
                value = titleCompUsed,
                secondaryLabel = strings.barTooltipRatio(strings.componentTitles, titleCompUsed, total),
                targetRoute = "titles"
            ),
            ChartBarPoint(
                label = strings.componentDescriptions,
                value = descCompUsed,
                secondaryLabel = strings.barTooltipRatio(strings.componentDescriptions, descCompUsed, total),
                targetRoute = "titles"
            ),
            ChartBarPoint(
                label = strings.componentHashtags,
                value = hashtagsCompUsed,
                secondaryLabel = strings.barTooltipRatio(strings.componentHashtags, hashtagsCompUsed, total),
                targetRoute = "titles"
            ),
            ChartBarPoint(
                label = strings.componentSeoTags,
                value = seoTagsCompUsed,
                secondaryLabel = strings.barTooltipRatio(strings.componentSeoTags, seoTagsCompUsed, total),
                targetRoute = "titles"
            )
        )

        val corePlatforms = listOf("BharatTube", "AtoPlay", "Soraivy", "Bideo", "YouTube")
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
        windowDays: Int,
        strings: StudioStrings
    ): String {
        val currentCount = timestamps.count { it in currentStart..nowMillis }
        val prevCount = timestamps.count { it in previousStart until currentStart }
        return when {
            currentCount == 0 && prevCount == 0 -> strings.trendZeroInDays(windowDays)
            prevCount == 0 -> strings.trendAddedInDays(currentCount, windowDays)
            else -> {
                val deltaPct = (((currentCount - prevCount).toFloat() / prevCount.toFloat()) * 100f).roundToInt()
                when {
                    deltaPct != 0 -> strings.trendPctVsPrev(deltaPct)
                    else -> strings.trendSteady(currentCount)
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
        targetRoute: String,
        strings: StudioStrings
    ): List<ChartBarPoint> {
        val locale = strings.language.toJavaLocale()
        val dayFmt = SimpleDateFormat("EEE", locale)
        val fullFmt = SimpleDateFormat("MMM d", locale)
        val baseStart = startOfDay(nowMillis)
        return (days - 1 downTo 0).map { offset ->
            val calStart = Calendar.getInstance().apply {
                timeInMillis = baseStart
                add(Calendar.DAY_OF_YEAR, -offset)
            }
            val calEnd = (calStart.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, 1)
            }
            val bucketStart = calStart.timeInMillis
            val bucketEnd = calEnd.timeInMillis - 1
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
        targetRoute: String,
        strings: StudioStrings
    ): List<ChartBarPoint> {
        val locale = strings.language.toJavaLocale()
        val monthFmt = SimpleDateFormat("MMM", locale)
        val fullFmt = SimpleDateFormat("MMM yyyy", locale)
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
        nowMillis: Long,
        strings: StudioStrings
    ): List<ChartLinePoint> {
        val shortDateFmt = SimpleDateFormat("MMM d", strings.language.toJavaLocale())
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
                        tooltipDetail = strings.linePointTooltip(label, count)
                    )
                }
            }
            DateRangeFilter.LAST_30_DAYS -> {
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
