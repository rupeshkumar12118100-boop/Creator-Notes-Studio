package com.example.ui.planner

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.StudioBadge
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioSectionHeader
import com.example.ui.theme.StudioBorders
import com.example.ui.theme.StudioRadius
import com.example.ui.theme.StudioSpacing
import com.example.ui.theme.StudioTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SmartRecommendationsTab(
    report: SmartRecommendationReport,
    onConvertToIdea: (SmartRecommendationItem) -> Unit,
    onConvertToTitle: (SmartRecommendationItem) -> Unit,
    onConvertToScript: (SmartRecommendationItem) -> Unit,
    onConvertToProject: (SmartRecommendationItem) -> Unit,
    onConvertToCalendar: (SmartRecommendationItem) -> Unit
) {
    val colors = StudioTheme.colors
    val pStrings = StudioTheme.plannerStrings

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("planner_recommendations_tab"),
        verticalArrangement = Arrangement.spacedBy(StudioSpacing.md)
    ) {
        StudioSectionHeader(
            title = pStrings.recommendationsSignalHeader,
            icon = Icons.Rounded.AutoAwesome,
            iconTint = colors.primary
        )

        if (!report.hasSufficientData) {
            Surface(
                shape = RoundedCornerShape(StudioRadius.lg),
                color = colors.warning.copy(alpha = 0.1f),
                border = BorderStroke(StudioBorders.hairline, colors.warning.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("insufficient_data_notice")
            ) {
                Row(
                    modifier = Modifier.padding(StudioSpacing.lg),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Rounded.Info,
                        contentDescription = null,
                        tint = colors.warning,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = pStrings.insufficientDataTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = report.insufficientDataReason,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }
        } else {
            // Signal Summary Card (Strong, Growing, Weak, Best Formats, Content Gaps)
            StudioCard(
                modifier = Modifier.testTag("recommendation_signals_card"),
                contentPadding = PaddingValues(StudioSpacing.md)
            ) {
                if (report.strongTopics.isNotEmpty()) {
                    SignalRow(pStrings.strongTopicsLabel, report.strongTopics, colors.success)
                }
                if (report.growingTopics.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    SignalRow(pStrings.growingTopicsLabel, report.growingTopics, colors.cyan)
                }
                if (report.weakTopics.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    SignalRow(pStrings.weakTopicsLabel, report.weakTopics, colors.warning)
                }
                if (report.bestFormats.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    SignalRow(
                        pStrings.bestFormatsLabel,
                        report.bestFormats.map { pStrings.formatLabel(it) },
                        colors.primary
                    )
                }
                if (report.contentGaps.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    SignalRow(pStrings.contentGapsLabel, report.contentGaps, colors.violet)
                }
            }

            // Recommendation Cards with 1-tap conversions
            report.recommendations.forEach { rec ->
                StudioCard(
                    modifier = Modifier.testTag("recommendation_card_${rec.id}")
                ) {
                    Text(
                        text = rec.suggestedTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StudioBadge(text = rec.topic, color = colors.primary)
                        StudioBadge(text = pStrings.formatLabel(rec.suggestedFormat), color = colors.violet)
                        StudioBadge(text = rec.positiveSignalPlatform, color = colors.success)
                    }

                    Spacer(modifier = Modifier.height(StudioSpacing.sm))

                    DetailExplainLine(pStrings.recWhySuggested, rec.whySuggested)
                    Spacer(modifier = Modifier.height(4.dp))
                    DetailExplainLine(pStrings.recInspiredBy, rec.inspiredByVideoTitle)
                    Spacer(modifier = Modifier.height(4.dp))
                    DetailExplainLine(pStrings.recPositiveSignalPlatform, rec.positiveSignalPlatform)
                    Spacer(modifier = Modifier.height(4.dp))
                    DetailExplainLine(pStrings.recAlternativeAngle, rec.alternativeAngle)
                    Spacer(modifier = Modifier.height(4.dp))
                    DetailExplainLine(pStrings.recSuggestedFormat, pStrings.formatLabel(rec.suggestedFormat))

                    Spacer(modifier = Modifier.height(StudioSpacing.md))

                    // Conversion Workflow Buttons (Idea, Title, Script, Project, Calendar)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onConvertToIdea(rec) },
                            shape = RoundedCornerShape(StudioRadius.sm),
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(" ${pStrings.convertToIdeaBtn}")
                        }
                        OutlinedButton(
                            onClick = { onConvertToTitle(rec) },
                            shape = RoundedCornerShape(StudioRadius.sm),
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Title, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(" ${pStrings.convertToTitleBtn}")
                        }
                        OutlinedButton(
                            onClick = { onConvertToScript(rec) },
                            shape = RoundedCornerShape(StudioRadius.sm),
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Icon(Icons.Rounded.EditNote, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(" ${pStrings.convertToScriptBtn}")
                        }
                        OutlinedButton(
                            onClick = { onConvertToProject(rec) },
                            shape = RoundedCornerShape(StudioRadius.sm),
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Movie, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(" ${pStrings.convertToProjectBtn}")
                        }
                        OutlinedButton(
                            onClick = { onConvertToCalendar(rec) },
                            shape = RoundedCornerShape(StudioRadius.sm),
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(" ${pStrings.convertToCalendarBtn}")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SignalRow(
    label: String,
    items: List<String>,
    tint: androidx.compose.ui.graphics.Color
) {
    val colors = StudioTheme.colors
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = colors.textSecondary
        )
        Spacer(modifier = Modifier.height(4.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items.forEach { item ->
                StudioBadge(text = item, color = tint)
            }
        }
    }
}

@Composable
private fun DetailExplainLine(label: String, value: String) {
    val colors = StudioTheme.colors
    Text(
        text = "$label: $value",
        style = MaterialTheme.typography.bodySmall,
        color = colors.textSecondary
    )
}
