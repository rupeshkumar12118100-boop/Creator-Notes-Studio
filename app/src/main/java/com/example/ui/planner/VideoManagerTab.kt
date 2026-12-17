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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ImportExport
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.MasterVideoEntity
import com.example.data.local.entity.PlatformPublishingEntity
import com.example.ui.components.StudioBadge
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioEmptyState
import com.example.ui.theme.StudioBorders
import com.example.ui.theme.StudioRadius
import com.example.ui.theme.StudioSpacing
import com.example.ui.theme.StudioTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VideoManagerTab(
    masterVideos: List<MasterVideoEntity>,
    publishingRecords: List<PlatformPublishingEntity>,
    onAddMasterVideo: () -> Unit,
    onCreateFromIdeaOrTitle: () -> Unit,
    onEditMasterVideo: (MasterVideoEntity) -> Unit,
    onDeleteMasterVideo: (MasterVideoEntity) -> Unit,
    onAddPlatformPublish: (MasterVideoEntity) -> Unit,
    onEditPlatformPublish: (PlatformPublishingEntity) -> Unit,
    onConfirmPublish: (PlatformPublishingEntity) -> Unit,
    onUpdatePerformance: (PlatformPublishingEntity) -> Unit,
    onDeletePlatformPublish: (PlatformPublishingEntity) -> Unit
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    val pStrings = StudioTheme.plannerStrings
    val now = remember { System.currentTimeMillis() }

    val recordsByVideo = remember(publishingRecords) {
        publishingRecords.groupBy { it.masterVideoId }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("planner_video_manager_tab"),
        verticalArrangement = Arrangement.spacedBy(StudioSpacing.md)
    ) {
        // Primary Actions Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
        ) {
            Button(
                onClick = onAddMasterVideo,
                shape = RoundedCornerShape(StudioRadius.md),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn_add_master_video")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(pStrings.addMasterVideo, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            OutlinedButton(
                onClick = onCreateFromIdeaOrTitle,
                shape = RoundedCornerShape(StudioRadius.md),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn_import_from_existing")
            ) {
                Icon(Icons.Rounded.ImportExport, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(pStrings.importFromExisting, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        if (masterVideos.isEmpty()) {
            StudioEmptyState(
                icon = Icons.Rounded.Movie,
                title = pStrings.videoManagerEmptyTitle,
                subtitle = pStrings.videoManagerEmptySubtitle,
                actionLabel = pStrings.addMasterVideo,
                onActionClick = onAddMasterVideo
            )
        } else {
            masterVideos.forEach { video ->
                val childRecords = recordsByVideo[video.id].orEmpty()
                StudioCard(
                    modifier = Modifier.testTag("master_video_card_${video.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = video.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            if (video.mainTopic.isNotBlank() || video.subtopic.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                val topicLine = listOf(video.mainTopic, video.subtopic)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" • ")
                                Text(
                                    text = topicLine,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                        }

                        Row {
                            IconButton(onClick = { onEditMasterVideo(video) }) {
                                Icon(Icons.Rounded.Edit, contentDescription = strings.edit, tint = colors.primary)
                            }
                            IconButton(onClick = { onDeleteMasterVideo(video) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = colors.error)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(StudioSpacing.xs))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StudioBadge(text = video.category, color = colors.violet)
                        StudioBadge(text = pStrings.formatLabel(video.contentFormat), color = colors.cyan)
                        StudioBadge(text = pStrings.videoTypeLabel(video.videoType), color = colors.secondary)
                        StudioBadge(text = pStrings.statusLabel(video.productionStatus), color = colors.primary)
                        StudioBadge(
                            text = pStrings.platformUploadsCountBadge(childRecords.size),
                            color = colors.success
                        )
                    }

                    // Linked existing Title / Note / Idea summary
                    val hasLinks = video.linkedTitleId != null || video.linkedNoteId != null || video.linkedIdeaId != null
                    if (hasLinks) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Link,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = pStrings.linkedAssetsSummary(
                                    video.linkedTitleId != null,
                                    video.linkedNoteId != null,
                                    video.linkedIdeaId != null
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primary
                            )
                        }
                    }

                    if (video.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = video.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(StudioSpacing.md))
                    HorizontalDivider(color = colors.borderSubtle, thickness = StudioBorders.hairline)
                    Spacer(modifier = Modifier.height(StudioSpacing.sm))

                    // Multi-Platform Publishing Section
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = pStrings.multiPlatformSectionTitle,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = pStrings.multiPlatformIndependenceHint,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary
                            )
                        }
                        OutlinedButton(
                            onClick = { onAddPlatformPublish(video) },
                            shape = RoundedCornerShape(StudioRadius.sm),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("btn_add_platform_publish_${video.id}")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(pStrings.addPlatformPublish, maxLines = 1)
                        }
                    }

                    Spacer(modifier = Modifier.height(StudioSpacing.sm))

                    if (childRecords.isEmpty()) {
                        Text(
                            text = pStrings.noPlatformUploadsYet,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textMuted
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            childRecords.forEach { rec ->
                                val effStatus = PlannerDateUtils.effectivePublishingStatus(rec, now)
                                val statusColor = when (effStatus) {
                                    "Published" -> colors.success
                                    "Overdue" -> colors.error
                                    "Scheduled" -> colors.cyan
                                    else -> colors.warning
                                }
                                Surface(
                                    shape = RoundedCornerShape(StudioRadius.md),
                                    color = colors.surfaceInput,
                                    border = BorderStroke(StudioBorders.hairline, colors.borderSubtle),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("platform_record_card_${rec.id}")
                                ) {
                                    Column(modifier = Modifier.padding(StudioSpacing.md)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                StudioBadge(text = rec.platformName, color = colors.primary)
                                                StudioBadge(text = pStrings.statusLabel(effStatus), color = statusColor)
                                            }
                                            Row {
                                                IconButton(onClick = { onEditPlatformPublish(rec) }) {
                                                    Icon(Icons.Rounded.Edit, contentDescription = strings.edit, tint = colors.primary)
                                                }
                                                IconButton(onClick = { onDeletePlatformPublish(rec) }) {
                                                    Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = colors.error)
                                                }
                                            }
                                        }

                                        Text(
                                            text = rec.platformTitle,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.textPrimary
                                        )

                                        if (rec.scheduledDate != null) {
                                            Text(
                                                text = "${PlannerDateUtils.formatMediumDate(rec.scheduledDate)} ${rec.scheduledTime}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.textSecondary
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "${pStrings.metricTotalViews}: ${rec.views} • ${pStrings.metricTotalLikes}: ${rec.likes} • ${pStrings.metricTotalComments}: ${rec.comments}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.textSecondary
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = { onUpdatePerformance(rec) },
                                                shape = RoundedCornerShape(StudioRadius.sm),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .defaultMinSize(minHeight = 48.dp)
                                            ) {
                                                Icon(Icons.Rounded.Assessment, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(pStrings.updatePerformanceAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }

                                            if (effStatus != "Published") {
                                                Button(
                                                    onClick = { onConfirmPublish(rec) },
                                                    shape = RoundedCornerShape(StudioRadius.sm),
                                                    colors = ButtonDefaults.buttonColors(containerColor = colors.success),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .defaultMinSize(minHeight = 48.dp)
                                                ) {
                                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(pStrings.markPublishedAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
