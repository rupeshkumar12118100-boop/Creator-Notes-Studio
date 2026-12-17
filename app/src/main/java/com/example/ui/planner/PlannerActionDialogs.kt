package com.example.ui.planner

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.CalendarEventEntity
import com.example.data.local.entity.ExternalTrendEntity
import com.example.data.local.entity.MasterVideoEntity
import com.example.data.local.entity.PlatformPublishingEntity
import com.example.data.local.entity.TargetPeriodType
import com.example.ui.components.StudioFilterChip
import com.example.ui.components.studioTextFieldColors
import com.example.ui.theme.StudioSpacing
import com.example.ui.theme.StudioTheme

@Composable
fun PerformanceSnapshotDialog(
    record: PlatformPublishingEntity,
    onDismiss: () -> Unit,
    onSave: (views: Long, likes: Long, comments: Long, shares: Long, followers: Long, notes: String) -> Unit
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    val pStrings = StudioTheme.plannerStrings

    var viewsText by remember { mutableStateOf(record.views.toString()) }
    var likesText by remember { mutableStateOf(record.likes.toString()) }
    var commentsText by remember { mutableStateOf(record.comments.toString()) }
    var sharesText by remember { mutableStateOf(record.shares.toString()) }
    var followersText by remember { mutableStateOf(record.followersGained.toString()) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        title = { Text("${pStrings.updatePerformanceAction} (${record.platformName})", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
            ) {
                Text(record.platformTitle, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                OutlinedTextField(
                    value = viewsText,
                    onValueChange = { viewsText = it.filter(Char::isDigit) },
                    label = { Text(pStrings.metricCurrentViews) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("input_snapshot_views")
                )
                OutlinedTextField(
                    value = likesText,
                    onValueChange = { likesText = it.filter(Char::isDigit) },
                    label = { Text(pStrings.metricTotalLikes) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = commentsText,
                    onValueChange = { commentsText = it.filter(Char::isDigit) },
                    label = { Text(pStrings.metricTotalComments) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = sharesText,
                    onValueChange = { sharesText = it.filter(Char::isDigit) },
                    label = { Text(pStrings.metricShares) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = followersText,
                    onValueChange = { followersText = it.filter(Char::isDigit) },
                    label = { Text(pStrings.metricFollowersGained) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(pStrings.snapshotNotesLabel) },
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        viewsText.toLongOrNull() ?: 0L,
                        likesText.toLongOrNull() ?: 0L,
                        commentsText.toLongOrNull() ?: 0L,
                        sharesText.toLongOrNull() ?: 0L,
                        followersText.toLongOrNull() ?: 0L,
                        notes
                    )
                },
                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_save_snapshot")
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                Text(strings.cancel)
            }
        }
    )
}

@Composable
fun CalendarEventEditorDialog(
    initial: CalendarEventEntity?,
    defaultDateMillis: Long,
    availablePlatforms: List<String>,
    masterVideos: List<MasterVideoEntity>,
    onDismiss: () -> Unit,
    onSave: (CalendarEventEntity) -> Unit
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    val pStrings = StudioTheme.plannerStrings
    val today = remember { PlannerDateUtils.startOfDayMillis(System.currentTimeMillis()) }

    var videoName by remember { mutableStateOf(initial?.videoName.orEmpty()) }
    var topic by remember { mutableStateOf(initial?.topic.orEmpty()) }
    var category by remember { mutableStateOf(initial?.category ?: "General") }
    var platform by remember { mutableStateOf(initial?.platform ?: (availablePlatforms.firstOrNull() ?: "YouTube")) }
    var scheduledDate by remember { mutableLongStateOf(initial?.scheduledDate ?: defaultDateMillis) }
    var scheduledTime by remember { mutableStateOf(initial?.scheduledTime ?: "18:00") }
    var taskType by remember { mutableStateOf(initial?.taskType ?: PlannerConstants.TASK_TYPES.first()) }
    var priority by remember { mutableStateOf(initial?.priority ?: "Medium") }
    var status by remember { mutableStateOf(initial?.status ?: "Scheduled") }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }
    var linkedVideoId by remember { mutableStateOf(initial?.masterVideoId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        title = { Text(if (initial == null) pStrings.addCalendarTask else strings.edit, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
            ) {
                OutlinedTextField(
                    value = videoName,
                    onValueChange = { videoName = it },
                    label = { Text(pStrings.fieldVideoName) },
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("input_calendar_video_name")
                )
                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it },
                    label = { Text(pStrings.fieldTopic) },
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text(strings.categoryLabel) },
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(strings.platformLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    availablePlatforms.forEach { plat ->
                        StudioFilterChip(selected = platform == plat, onClick = { platform = plat }, label = plat)
                    }
                }

                Text("${pStrings.fieldScheduledDate}: ${PlannerDateUtils.formatMediumDate(scheduledDate)}", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StudioFilterChip(selected = scheduledDate == today, onClick = { scheduledDate = today }, label = pStrings.dateToday)
                    StudioFilterChip(selected = scheduledDate == PlannerDateUtils.addDays(today, 1), onClick = { scheduledDate = PlannerDateUtils.addDays(today, 1) }, label = pStrings.dateTomorrow)
                    StudioFilterChip(selected = scheduledDate == PlannerDateUtils.addDays(today, 3), onClick = { scheduledDate = PlannerDateUtils.addDays(today, 3) }, label = pStrings.dateIn3Days)
                    StudioFilterChip(selected = scheduledDate == PlannerDateUtils.addDays(today, 7), onClick = { scheduledDate = PlannerDateUtils.addDays(today, 7) }, label = pStrings.dateIn7Days)
                    StudioFilterChip(selected = scheduledDate == PlannerDateUtils.addDays(today, -1), onClick = { scheduledDate = PlannerDateUtils.addDays(today, -1) }, label = pStrings.dateYesterdayOverdue)
                }

                OutlinedTextField(
                    value = scheduledTime,
                    onValueChange = { scheduledTime = it },
                    label = { Text(pStrings.fieldScheduledTime) },
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(pStrings.fieldTaskType, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PlannerConstants.TASK_TYPES.forEach { tt ->
                        StudioFilterChip(selected = taskType == tt, onClick = { taskType = tt }, label = pStrings.taskTypeLabel(tt))
                    }
                }

                Text(pStrings.fieldPriority, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PlannerConstants.PRIORITIES.forEach { pr ->
                        StudioFilterChip(selected = priority == pr, onClick = { priority = pr }, label = pStrings.priorityLabel(pr))
                    }
                }

                Text(strings.statusLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PlannerConstants.STATUSES.filter { it != "Overdue" }.forEach { st ->
                        StudioFilterChip(selected = status == st, onClick = { status = st }, label = pStrings.statusLabel(st))
                    }
                }

                if (masterVideos.isNotEmpty()) {
                    Text(pStrings.subVideoManager, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StudioFilterChip(selected = linkedVideoId == null, onClick = { linkedVideoId = null }, label = pStrings.noLinkedRecord)
                        masterVideos.take(8).forEach { mv ->
                            StudioFilterChip(
                                selected = linkedVideoId == mv.id,
                                onClick = {
                                    linkedVideoId = mv.id
                                    if (videoName.isBlank()) videoName = mv.title
                                    if (topic.isBlank()) topic = mv.mainTopic
                                },
                                label = mv.title
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(pStrings.fieldNotes) },
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = videoName.isNotBlank(),
                onClick = {
                    val base = initial ?: CalendarEventEntity(
                        videoName = videoName.trim(),
                        scheduledDate = scheduledDate
                    )
                    onSave(
                        base.copy(
                            masterVideoId = linkedVideoId,
                            videoName = videoName.trim(),
                            topic = topic.trim(),
                            category = category.trim().ifBlank { "General" },
                            platform = platform,
                            scheduledDate = scheduledDate,
                            scheduledTime = scheduledTime.trim(),
                            taskType = taskType,
                            priority = priority,
                            status = status,
                            notes = notes.trim()
                        )
                    )
                },
                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_save_calendar_event")
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                Text(strings.cancel)
            }
        }
    )
}

@Composable
fun RescheduleDateDialog(
    title: String,
    initialDate: Long,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    val pStrings = StudioTheme.plannerStrings
    val today = remember { PlannerDateUtils.startOfDayMillis(System.currentTimeMillis()) }
    var chosenDate by remember { mutableLongStateOf(if (initialDate >= today) initialDate else today) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        title = { Text(pStrings.rescheduleAction, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(StudioSpacing.sm)) {
                Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text("${pStrings.fieldScheduledDate}: ${PlannerDateUtils.formatMediumDate(chosenDate)}", style = MaterialTheme.typography.bodySmall)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StudioFilterChip(selected = chosenDate == today, onClick = { chosenDate = today }, label = pStrings.dateToday)
                    StudioFilterChip(selected = chosenDate == PlannerDateUtils.addDays(today, 1), onClick = { chosenDate = PlannerDateUtils.addDays(today, 1) }, label = pStrings.dateTomorrow)
                    StudioFilterChip(selected = chosenDate == PlannerDateUtils.addDays(today, 3), onClick = { chosenDate = PlannerDateUtils.addDays(today, 3) }, label = pStrings.dateIn3Days)
                    StudioFilterChip(selected = chosenDate == PlannerDateUtils.addDays(today, 7), onClick = { chosenDate = PlannerDateUtils.addDays(today, 7) }, label = pStrings.dateIn7Days)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(chosenDate) },
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                Text(strings.cancel)
            }
        }
    )
}

@Composable
fun UploadTargetEditorDialog(
    availablePlatforms: List<String>,
    onDismiss: () -> Unit,
    onSave: (platformName: String, periodType: TargetPeriodType, targetCount: Int) -> Unit
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    val pStrings = StudioTheme.plannerStrings

    var selectedPlatform by remember { mutableStateOf("ALL") }
    var selectedPeriod by remember { mutableStateOf(TargetPeriodType.DAILY) }
    var countText by remember { mutableStateOf("1") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        title = { Text(pStrings.addTargetAction, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
            ) {
                Text(strings.platformLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StudioFilterChip(
                        selected = selectedPlatform == "ALL",
                        onClick = { selectedPlatform = "ALL" },
                        label = pStrings.globalTargetLabel
                    )
                    availablePlatforms.forEach { plat ->
                        StudioFilterChip(
                            selected = selectedPlatform.equals(plat, ignoreCase = true),
                            onClick = { selectedPlatform = plat },
                            label = plat
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TargetPeriodType.entries.forEach { period ->
                        StudioFilterChip(
                            selected = selectedPeriod == period,
                            onClick = { selectedPeriod = period },
                            label = pStrings.targetPeriodLabel(period)
                        )
                    }
                }

                OutlinedTextField(
                    value = countText,
                    onValueChange = { countText = it.filter(Char::isDigit) },
                    label = { Text(pStrings.metricTodayTarget) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("input_upload_target_count")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedPlatform, selectedPeriod, countText.toIntOrNull() ?: 1) },
                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_save_upload_target")
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                Text(strings.cancel)
            }
        }
    )
}

@Composable
fun ExternalTrendEditorDialog(
    initial: ExternalTrendEntity?,
    availablePlatforms: List<String>,
    onDismiss: () -> Unit,
    onSave: (ExternalTrendEntity) -> Unit
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    val pStrings = StudioTheme.plannerStrings

    var topicName by remember { mutableStateOf(initial?.topicName.orEmpty()) }
    var platform by remember { mutableStateOf(initial?.platform ?: (availablePlatforms.firstOrNull() ?: "YouTube")) }
    var category by remember { mutableStateOf(initial?.category ?: "General") }
    var source by remember { mutableStateOf(initial?.researchSource.orEmpty()) }
    var description by remember { mutableStateOf(initial?.trendDescription.orEmpty()) }
    var angle by remember { mutableStateOf(initial?.potentialAngle.orEmpty()) }
    var priority by remember { mutableStateOf(initial?.priority ?: "Medium") }
    var status by remember { mutableStateOf(initial?.status ?: "New") }
    var notes by remember { mutableStateOf(initial?.researchNotes.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        title = { Text(if (initial == null) pStrings.addTrendAction else strings.edit, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
            ) {
                OutlinedTextField(
                    value = topicName,
                    onValueChange = { topicName = it },
                    label = { Text(pStrings.fieldTrendTopic) },
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("input_trend_topic")
                )
                OutlinedTextField(
                    value = source,
                    onValueChange = { source = it },
                    label = { Text(pStrings.fieldResearchSource) },
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text(strings.categoryLabel) },
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(pStrings.fieldTrendDescription) },
                    colors = studioTextFieldColors(),
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = angle,
                    onValueChange = { angle = it },
                    label = { Text(pStrings.fieldPotentialAngle) },
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(pStrings.fieldResearchNotes) },
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(strings.platformLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    availablePlatforms.forEach { plat ->
                        StudioFilterChip(selected = platform == plat, onClick = { platform = plat }, label = plat)
                    }
                }

                Text(strings.statusLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PlannerConstants.TREND_STATUSES.forEach { st ->
                        StudioFilterChip(selected = status == st, onClick = { status = st }, label = pStrings.trendStatusLabel(st))
                    }
                }

                Text(pStrings.fieldPriority, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PlannerConstants.PRIORITIES.forEach { pr ->
                        StudioFilterChip(selected = priority == pr, onClick = { priority = pr }, label = pStrings.priorityLabel(pr))
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = topicName.isNotBlank(),
                onClick = {
                    val base = initial ?: ExternalTrendEntity(topicName = topicName.trim())
                    onSave(
                        base.copy(
                            topicName = topicName.trim(),
                            platform = platform,
                            category = category.trim().ifBlank { "General" },
                            researchSource = source.trim(),
                            trendDescription = description.trim(),
                            potentialAngle = angle.trim(),
                            priority = priority,
                            status = status,
                            researchNotes = notes.trim()
                        )
                    )
                },
                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_save_external_trend")
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                Text(strings.cancel)
            }
        }
    )
}

@Composable
fun ConfirmPublishDialog(
    title: String,
    platform: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    val pStrings = StudioTheme.plannerStrings

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        title = { Text(pStrings.confirmPublishTitle, fontWeight = FontWeight.Bold) },
        text = { Text(pStrings.confirmPublishMessage(title, platform)) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = colors.success),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(pStrings.confirmPublishButton)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                Text(strings.cancel)
            }
        }
    )
}

@Composable
fun PlannerDeleteConfirmDialog(
    name: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    val pStrings = StudioTheme.plannerStrings

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        title = { Text(pStrings.deleteConfirmTitle, fontWeight = FontWeight.Bold) },
        text = { Text(pStrings.deleteConfirmMessage(name)) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = colors.error),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(strings.delete)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                Text(strings.cancel)
            }
        }
    )
}
