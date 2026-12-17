package com.example.ui.planner

import com.example.data.local.entity.MasterVideoEntity
import com.example.data.local.entity.PerformanceSnapshotEntity
import com.example.data.local.entity.PlatformPublishingEntity
import com.example.ui.i18n.PlannerStrings

object SmartRecommendationEngine {

    fun analyzeAndRecommend(
        masterVideos: List<MasterVideoEntity>,
        publishingRecords: List<PlatformPublishingEntity>,
        snapshots: List<PerformanceSnapshotEntity>,
        strings: PlannerStrings
    ): SmartRecommendationReport {
        if (masterVideos.size < 2 || publishingRecords.size < 2) {
            return SmartRecommendationReport(
                hasSufficientData = false,
                insufficientDataReason = strings.insufficientDataDefaultReason
            )
        }

        val recordsWithViews = publishingRecords.filter { it.views > 0L }
        if (recordsWithViews.isEmpty() && snapshots.isEmpty()) {
            return SmartRecommendationReport(
                hasSufficientData = false,
                insufficientDataReason = strings.insufficientDataNoViewsReason
            )
        }

        val videoById = masterVideos.associateBy { it.id }
        val snapsByRecord = snapshots.groupBy { it.publishingRecordId }

        val overallAvgViews = if (recordsWithViews.isNotEmpty()) {
            recordsWithViews.map { it.views }.average()
        } else 0.0

        data class ScoredUpload(
            val video: MasterVideoEntity,
            val record: PlatformPublishingEntity,
            val topic: String,
            val latestGrowthPct: Float,
            val engagementScore: Double
        )

        val scoredUploads = publishingRecords.mapNotNull { rec ->
            val video = videoById[rec.masterVideoId] ?: return@mapNotNull null
            val topic = video.mainTopic.ifBlank { video.category }.trim().ifBlank { "General" }
            val latestGrowth = snapsByRecord[rec.id].orEmpty()
                .maxByOrNull { it.snapshotDate }
                ?.growthPercentage ?: 0f
            val engagement = rec.views.toDouble() + (rec.likes * 5.0) + (rec.comments * 10.0) + (rec.shares * 8.0)
            ScoredUpload(video, rec, topic, latestGrowth, engagement)
        }

        val topicStats = scoredUploads.groupBy { it.topic }.map { (topic, entries) ->
            val avgV = entries.map { it.record.views }.average().toLong()
            val avgG = entries.map { it.latestGrowthPct }.average().toFloat()
            val bestEntry = entries.maxByOrNull { it.engagementScore }!!
            TopicSignalSummary(
                topic = topic,
                category = bestEntry.video.category,
                uploadCount = entries.size,
                totalViews = entries.sumOf { it.record.views },
                avgViews = avgV,
                avgGrowthPct = avgG,
                bestPlatform = bestEntry.record.platformName
            ) to bestEntry
        }

        val strongTopics = topicStats
            .filter { it.first.avgViews >= overallAvgViews.toLong().coerceAtLeast(1L) }
            .sortedByDescending { it.first.avgViews }
            .map { it.first.topic }

        val growingTopics = topicStats
            .filter { it.first.avgGrowthPct > 0f }
            .sortedByDescending { it.first.avgGrowthPct }
            .map { it.first.topic }

        val weakTopics = topicStats
            .filter { it.first.avgViews < overallAvgViews.toLong() && it.first.avgGrowthPct <= 0f }
            .sortedBy { it.first.avgViews }
            .map { it.first.topic }

        val formatRanking = scoredUploads
            .groupBy { it.video.contentFormat.ifBlank { "Step-by-Step Guide" } }
            .entries
            .sortedByDescending { entry -> entry.value.map { it.engagementScore }.average() }
            .map { it.key }

        // Detect unused formats for top performing topics
        val gaps = mutableListOf<Pair<TopicSignalSummary, Pair<ScoredUpload, String>>>()
        topicStats.sortedByDescending { it.first.avgViews }.take(4).forEach { (summary, bestEntry) ->
            val usedFormats = masterVideos
                .filter { it.mainTopic.ifBlank { it.category }.equals(summary.topic, ignoreCase = true) }
                .map { it.contentFormat }
                .toSet()
            val missingFormats = PlannerConstants.CONTENT_FORMATS.filter { it !in usedFormats }
            missingFormats.take(2).forEach { fmt ->
                gaps.add(summary to (bestEntry to fmt))
            }
        }

        val recommendations = mutableListOf<SmartRecommendationItem>()
        val usedKeys = mutableSetOf<String>()

        // 1. Angle variations on strong topics across diverse formats
        topicStats.sortedByDescending { it.first.avgViews }.take(3).forEachIndexed { idx, (summary, bestEntry) ->
            val candidateFormat = PlannerConstants.CONTENT_FORMATS
                .firstOrNull { !it.equals(bestEntry.video.contentFormat, ignoreCase = true) && "${summary.topic}|$it" !in usedKeys }
                ?: PlannerConstants.CONTENT_FORMATS[(idx + 3) % PlannerConstants.CONTENT_FORMATS.size]
            usedKeys.add("${summary.topic}|$candidateFormat")
            val formatDisplay = strings.formatLabel(candidateFormat)
            recommendations.add(
                SmartRecommendationItem(
                    id = "strong_${summary.topic}_$candidateFormat",
                    suggestedTitle = strings.recAngleTitle(summary.topic, formatDisplay),
                    topic = summary.topic,
                    category = summary.category,
                    suggestedFormat = candidateFormat,
                    alternativeAngle = strings.recAngleDesc(formatDisplay, summary.bestPlatform),
                    whySuggested = strings.recAngleWhyStrong(summary.topic, summary.avgViews),
                    inspiredByVideoId = bestEntry.video.id,
                    inspiredByVideoTitle = bestEntry.video.title,
                    positiveSignalPlatform = summary.bestPlatform,
                    isPositiveSignal = true
                )
            )
        }

        // 2. Growing momentum topics from positive snapshot deltas
        topicStats.filter { it.first.avgGrowthPct > 0f }
            .sortedByDescending { it.first.avgGrowthPct }
            .take(2)
            .forEach { (summary, bestEntry) ->
                val format = PlannerConstants.CONTENT_FORMATS.firstOrNull { "${summary.topic}|$it" !in usedKeys }
                    ?: "Latest Update"
                usedKeys.add("${summary.topic}|$format")
                val formatDisplay = strings.formatLabel(format)
                recommendations.add(
                    SmartRecommendationItem(
                        id = "growing_${summary.topic}_$format",
                        suggestedTitle = strings.recAngleTitle(summary.topic, formatDisplay),
                        topic = summary.topic,
                        category = summary.category,
                        suggestedFormat = format,
                        alternativeAngle = strings.recAngleDesc(formatDisplay, summary.bestPlatform),
                        whySuggested = strings.recAngleWhyGrowing(summary.topic, summary.avgGrowthPct),
                        inspiredByVideoId = bestEntry.video.id,
                        inspiredByVideoTitle = bestEntry.video.title,
                        positiveSignalPlatform = summary.bestPlatform,
                        isPositiveSignal = true
                    )
                )
            }

        // 3. Content gaps on validated topics using untouched formats
        gaps.take(4).forEach { (summary, pair) ->
            val (bestEntry, missingFmt) = pair
            if ("${summary.topic}|$missingFmt" !in usedKeys) {
                usedKeys.add("${summary.topic}|$missingFmt")
                val formatDisplay = strings.formatLabel(missingFmt)
                recommendations.add(
                    SmartRecommendationItem(
                        id = "gap_${summary.topic}_$missingFmt",
                        suggestedTitle = strings.recAngleTitle(summary.topic, formatDisplay),
                        topic = summary.topic,
                        category = summary.category,
                        suggestedFormat = missingFmt,
                        alternativeAngle = strings.recAngleDesc(formatDisplay, summary.bestPlatform),
                        whySuggested = strings.recAngleWhyGap(summary.topic, formatDisplay),
                        inspiredByVideoId = bestEntry.video.id,
                        inspiredByVideoTitle = bestEntry.video.title,
                        positiveSignalPlatform = summary.bestPlatform,
                        isPositiveSignal = true
                    )
                )
            }
        }

        val contentGapLabels = gaps.take(4).map { (summary, pair) ->
            "${summary.topic} (${strings.formatLabel(pair.second)})"
        }

        return SmartRecommendationReport(
            hasSufficientData = recommendations.isNotEmpty(),
            insufficientDataReason = if (recommendations.isEmpty()) strings.insufficientDataDefaultReason else "",
            strongTopics = strongTopics.ifEmpty { topicStats.take(1).map { it.first.topic } },
            growingTopics = growingTopics,
            weakTopics = weakTopics,
            bestFormats = formatRanking,
            contentGaps = contentGapLabels,
            recommendations = recommendations
        )
    }
}
