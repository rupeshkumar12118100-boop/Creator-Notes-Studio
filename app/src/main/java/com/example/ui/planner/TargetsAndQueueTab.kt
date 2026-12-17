package com.example.ui.planner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.CalendarEventEntity
import com.example.data.local.entity.PlatformPublishingEntity
import com.example.ui.components.StudioBadge
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioFilterChip
import com.example.ui.components.StudioSectionHeader
import com.example.ui.theme.StudioBorders
import com.example.ui.theme.StudioRadius
import com.example.ui.theme.StudioSpacing
import com.example.ui.theme.StudioTheme

@Composable
fun TargetsAndQueueTab(
    state: PlannerDashboardState,
    onAddTarget: () -> Unit,
    onConfirmPublishRecord: (PlatformPublishingEntity) -> Unit,
    onRescheduleRecord: (PlatformPublishingEntity) -> Unit,
    onRescheduleEvent: (CalendarEventEntity) -> Unit,
    onConfirmCalendarEvent: (CalendarEventEntity) -> Unit
) {
    val colors = StudioTheme.colors
    val pStrings = StudioTheme.plannerStrings
    var selectedQueueTab by remember { mutableIntStateOf(0) }
    val queues = state.queues

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("planner_targets_queues_tab"),
        verticalArrangement = Arrangement.spacedBy(StudioSpacing.md)
    ) {
        // Upload Targets Section
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                StudioSectionHeader(
                    title = pStrings.targetsSectionTitle,
                    subtitle = pStrings.targetsSectionSubtitle,
                    icon = Icons.Rounded.TrackChanges,
                    iconTint = colors.success
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onAddTarget,
                shape = RoundedCornerShape(StudioRadius.md),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn_add_upload_target")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(pStrings.addTargetAction, maxLines = 1)
            }
        }

        // Manual Confirmation Safety Rule Banner
        Surface(
            shape = RoundedCornerShape(StudioRadius.md),
            color = colors.success.copy(alpha = 0.09f),
            border = BorderStroke(StudioBorders.hairline, colors.success.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = pStrings.manualConfirmRuleNote,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textPrimary,
                modifier = Modifier.padding(StudioSpacing.md)
            )
        }

        // Global & Per-Platform Target Progress Cards
        state.targetProgressList.forEach { target ->
            val displayPlatform = if (target.platformName == "ALL") pStrings.globalTargetLabel else target.platformName
            StudioCard(
                modifier = Modifier.testTag("target_card_${target.platformName.lowercase()}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = displayPlatform,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    StudioBadge(
                        text = pStrings.uniqueVsTotalTargetNote(
                            target.uniqueVideosPublishedToday,
                            target.dailyCompleted
                        ),
                        color = colors.cyan
                    )
                }

                Spacer(modifier = Modifier.height(StudioSpacing.sm))

                if (target.dailyTarget > 0 || target.platformName == "ALL") {
                    Text(
                        text = pStrings.targetTodayStatus(
                            target.dailyCompleted,
                            target.dailyTarget,
                            target.dailyRemaining
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = {
                            if (target.dailyTarget > 0) (target.dailyCompleted.toFloat() / target.dailyTarget.toFloat()).coerceIn(0f, 1f)
                            else 0f
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(StudioRadius.pill)),
                        color = colors.success,
                        trackColor = colors.chartTrack
                    )
                    Spacer(modifier = Modifier.height(StudioSpacing.sm))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.md)
                ) {
                    if (target.weeklyTarget > 0 || target.platformName == "ALL") {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = pStrings.targetWeeklyStatus(target.weeklyCompleted, target.weeklyTarget),
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = {
                                    if (target.weeklyTarget > 0) (target.weeklyCompleted.toFloat() / target.weeklyTarget.toFloat()).coerceIn(0f, 1f)
                                    else 0f
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(StudioRadius.pill)),
                                color = colors.primary,
                                trackColor = colors.chartTrack
                            )
                        }
                    }

                    if (target.monthlyTarget > 0 || target.platformName == "ALL") {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = pStrings.targetMonthlyStatus(target.monthlyCompleted, target.monthlyTarget),
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = {
                                    if (target.monthlyTarget > 0) (target.monthlyCompleted.toFloat() / target.monthlyTarget.toFloat()).coerceIn(0f, 1f)
                                    else 0f
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(StudioRadius.pill)),
                                color = colors.violet,
                                trackColor = colors.chartTrack
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = colors.borderSubtle, thickness = StudioBorders.hairline)

        // Section 11: Pending & Missed Video Queues
        StudioSectionHeader(
            title = pStrings.queueSectionTitle,
            subtitle = pStrings.queueMissedVsCompleted(queues.missedCount, queues.completedCount),
            icon = Icons.Rounded.PendingActions,
            iconTint = colors.warning
        )

        val queueLabels = listOf(
            "${pStrings.queueTodaysPending} (${queues.todaysPending.size + queues.todayCalendarTasks.size})",
            "${pStrings.queueOverdue} (${queues.overdueUploads.size + queues.overdueCalendarTasks.size})",
            "${pStrings.queueUpcoming} (${queues.upcomingUploads.size})",
            "${pStrings.queueInProduction} (${queues.inProduction.size})",
            "${pStrings.queueReadyToPublish} (${queues.readyToPublish.size})",
            "${pStrings.queuePublished} (${queues.published.size})"
        )

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(StudioSpacing.xs)
        ) {
            queueLabels.forEachIndexed { idx, label ->
                StudioFilterChip(
                    selected = selectedQueueTab == idx,
                    onClick = { selectedQueueTab = idx },
                    label = label,
                    selectedTint = if (idx == 1) colors.error else colors.primary,
                    modifier = Modifier.testTag("queue_chip_$idx")
                )
            }
        }

        when (selectedQueueTab) {
            0 -> {
                if (queues.todaysPending.isEmpty() && queues.todayCalendarTasks.isEmpty()) {
                    EmptyQueueCard(pStrings.queueEmptyBucket)
                } else {
                    queues.todaysPending.forEach { item ->
                        QueuePublishingCard(
                            item = item,
                            onConfirmPublish = { onConfirmPublishRecord(item.record) },
                            onReschedule = { onRescheduleRecord(item.record) }
                        )
                    }
                    queues.todayCalendarTasks.forEach { ev ->
                        QueueCalendarCard(
                            event = ev,
                            isOverdue = false,
                            onConfirm = { onConfirmCalendarEvent(ev) },
                            onReschedule = { onRescheduleEvent(ev) }
                        )
                    }
                }
            }
            1 -> {
                if (queues.overdueUploads.isEmpty() && queues.overdueCalendarTasks.isEmpty()) {
                    EmptyQueueCard(pStrings.queueEmptyBucket)
                } else {
                    queues.overdueUploads.forEach { item ->
                        QueuePublishingCard(
                            item = item,
                            onConfirmPublish = { onConfirmPublishRecord(item.record) },
                            onReschedule = { onRescheduleRecord(item.record) }
                        )
                    }
                    queues.overdueCalendarTasks.forEach { ev ->
                        QueueCalendarCard(
                            event = ev,
                            isOverdue = true,
                            onConfirm = { onConfirmCalendarEvent(ev) },
                            onReschedule = { onRescheduleEvent(ev) }
                        )
                    }
                }
            }
            2 -> {
                if (queues.upcomingUploads.isEmpty()) EmptyQueueCard(pStrings.queueEmptyBucket)
                else queues.upcomingUploads.forEach { item ->
                    QueuePublishingCard(
                        item = item,
                        onConfirmPublish = { onConfirmPublishRecord(item.record) },
                        onReschedule = { onRescheduleRecord(item.record) }
                    )
                }
            }
            3 -> {
                if (queues.inProduction.isEmpty()) EmptyQueueCard(pStrings.queueEmptyBucket)
                else queues.inProduction.forEach { video ->
                    StudioCard(contentPadding = PaddingValues(StudioSpacing.md)) {
                        Text(video.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StudioBadge(text = video.category, color = colors.violet)
                            StudioBadge(text = pStrings.statusLabel(video.productionStatus), color = colors.warning)
                        }
                    }
                }
            }
            4 -> {
                if (queues.readyToPublish.isEmpty()) EmptyQueueCard(pStrings.queueEmptyBucket)
                else queues.readyToPublish.forEach { item ->
                    QueuePublishingCard(
                        item = item,
                        onConfirmPublish = { onConfirmPublishRecord(item.record) },
                        onReschedule = { onRescheduleRecord(item.record) }
                    )
                }
            }
            else -> {
                if (queues.published.isEmpty()) EmptyQueueCard(pStrings.queueEmptyBucket)
                else queues.published.forEach { item ->
                    QueuePublishingCard(
                        item = item,
                        onConfirmPublish = { onConfirmPublishRecord(item.record) },
                        onReschedule = { onRescheduleRecord(item.record) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyQueueCard(message: String) {
    StudioCard(contentPadding = PaddingValues(StudioSpacing.lg)) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = StudioTheme.colors.textSecondary
        )
    }
}

@Composable
private fun QueuePublishingCard(
    item: PublishingQueueItem,
    onConfirmPublish: () -> Unit,
    onReschedule: () -> Unit
) {
    val colors = StudioTheme.colors
    val pStrings = StudioTheme.plannerStrings
    val isOverdue = item.effectiveStatus == "Overdue"
    val rec = item.record

    StudioCard(
        borderColor = if (isOverdue) colors.error.copy(alpha = 0.6f) else colors.border,
        contentPadding = PaddingValues(StudioSpacing.md)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = rec.platformTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (rec.platformTitle != item.masterTitle) {
                    Text(item.masterTitle, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                }
            }
            if (isOverdue) {
                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = colors.error)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            StudioBadge(text = rec.platformName, color = colors.primary)
            StudioBadge(
                text = pStrings.statusLabel(item.effectiveStatus),
                color = if (isOverdue) colors.error else if (item.effectiveStatus == "Published") colors.success else colors.warning
            )
            rec.scheduledDate?.let {
                StudioBadge(text = PlannerDateUtils.formatShortDate(it), color = colors.cyan)
            }
        }
        if (item.effectiveStatus != "Published") {
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onReschedule,
                    shape = RoundedCornerShape(StudioRadius.sm),
                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(pStrings.rescheduleAction, maxLines = 1)
                }
                Button(
                    onClick = onConfirmPublish,
                    shape = RoundedCornerShape(StudioRadius.sm),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.success),
                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(pStrings.markPublishedAction, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun QueueCalendarCard(
    event: CalendarEventEntity,
    isOverdue: Boolean,
    onConfirm: () -> Unit,
    onReschedule: () -> Unit
) {
    val colors = StudioTheme.colors
    val pStrings = StudioTheme.plannerStrings
    StudioCard(
        borderColor = if (isOverdue) colors.error.copy(alpha = 0.6f) else colors.border,
        contentPadding = PaddingValues(StudioSpacing.md)
    ) {
        Text(
            text = event.videoName,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            StudioBadge(text = event.platform, color = colors.primary)
            StudioBadge(text = pStrings.taskTypeLabel(event.taskType), color = colors.violet)
            StudioBadge(
                text = pStrings.statusLabel(if (isOverdue) "Overdue" else event.status),
                color = if (isOverdue) colors.error else colors.warning
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onReschedule,
                shape = RoundedCornerShape(StudioRadius.sm),
                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
            ) {
                Text(pStrings.rescheduleAction, maxLines = 1)
            }
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(StudioRadius.sm),
                colors = ButtonDefaults.buttonColors(containerColor = colors.success),
                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
            ) {
                Text(pStrings.markPublishedAction, maxLines = 1)
            }
        }
    }
}
