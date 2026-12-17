package com.example.ui.planner

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.IdeaEntity
import com.example.data.local.entity.MasterVideoEntity
import com.example.data.local.entity.NoteEntity
import com.example.data.local.entity.PlatformPublishingEntity
import com.example.data.local.entity.TitleBankEntity
import com.example.ui.components.StudioFilterChip
import com.example.ui.components.studioTextFieldColors
import com.example.ui.theme.StudioRadius
import com.example.ui.theme.StudioSpacing
import com.example.ui.theme.StudioTheme

@Composable
fun MasterVideoEditorDialog(
    initial: MasterVideoEntity?,
    savedTitles: List<TitleBankEntity>,
    savedNotes: List<NoteEntity>,
    savedIdeas: List<IdeaEntity>,
    onDismiss: () -> Unit,
    onSave: (MasterVideoEntity) -> Unit
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    val pStrings = StudioTheme.plannerStrings

    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var altTitles by remember { mutableStateOf(initial?.alternativeTitles.orEmpty()) }
    var description by remember { mutableStateOf(initial?.description.orEmpty()) }
    var hashtags by remember { mutableStateOf(initial?.hashtags.orEmpty()) }
    var seoTags by remember { mutableStateOf(initial?.seoTags.orEmpty()) }
    var script by remember { mutableStateOf(initial?.script.orEmpty()) }
    var thumbnail by remember { mutableStateOf(initial?.thumbnail.orEmpty()) }
    var mainTopic by remember { mutableStateOf(initial?.mainTopic.orEmpty()) }
    var subtopic by remember { mutableStateOf(initial?.subtopic.orEmpty()) }
    var category by remember { mutableStateOf(initial?.category ?: "General") }
    var contentFormat by remember { mutableStateOf(initial?.contentFormat ?: PlannerConstants.CONTENT_FORMATS.first()) }
    var videoType by remember { mutableStateOf(initial?.videoType ?: PlannerConstants.VIDEO_TYPES.first()) }
    var status by remember { mutableStateOf(initial?.productionStatus ?: "Idea") }
    var researchNotes by remember { mutableStateOf(initial?.researchNotes.orEmpty()) }
    var linkedTitleId by remember { mutableStateOf(initial?.linkedTitleId) }
    var linkedNoteId by remember { mutableStateOf(initial?.linkedNoteId) }
    var linkedIdeaId by remember { mutableStateOf(initial?.linkedIdeaId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        title = {
            Text(
                text = if (initial == null) pStrings.addMasterVideo else strings.edit,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(pStrings.fieldMainTitle) },
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("input_master_video_title")
                )
                OutlinedTextField(
                    value = mainTopic,
                    onValueChange = { mainTopic = it },
                    label = { Text(pStrings.fieldMainTopic) },
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("input_master_video_topic")
                )
                OutlinedTextField(
                    value = subtopic,
                    onValueChange = { subtopic = it },
                    label = { Text(pStrings.fieldSubtopic) },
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
                    value = altTitles,
                    onValueChange = { altTitles = it },
                    label = { Text(pStrings.fieldAltTitles) },
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(pStrings.fieldDescription) },
                    colors = studioTextFieldColors(),
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = hashtags,
                    onValueChange = { hashtags = it },
                    label = { Text(pStrings.fieldHashtags) },
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = seoTags,
                    onValueChange = { seoTags = it },
                    label = { Text(pStrings.fieldSeoTags) },
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = script,
                    onValueChange = { script = it },
                    label = { Text(pStrings.fieldScript) },
                    colors = studioTextFieldColors(),
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = thumbnail,
                    onValueChange = { thumbnail = it },
                    label = { Text(pStrings.fieldThumbnailConcept) },
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = researchNotes,
                    onValueChange = { researchNotes = it },
                    label = { Text(pStrings.fieldResearchNotes) },
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(pStrings.fieldContentFormat, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PlannerConstants.CONTENT_FORMATS.forEach { fmt ->
                        StudioFilterChip(
                            selected = contentFormat == fmt,
                            onClick = { contentFormat = fmt },
                            label = pStrings.formatLabel(fmt)
                        )
                    }
                }

                Text(pStrings.fieldVideoType, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PlannerConstants.VIDEO_TYPES.forEach { vt ->
                        StudioFilterChip(
                            selected = videoType == vt,
                            onClick = { videoType = vt },
                            label = pStrings.videoTypeLabel(vt)
                        )
                    }
                }

                Text(strings.statusLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PlannerConstants.STATUSES.filter { it != "Overdue" }.forEach { st ->
                        StudioFilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = pStrings.statusLabel(st)
                        )
                    }
                }

                if (savedTitles.isNotEmpty()) {
                    Text(pStrings.linkExistingTitleLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StudioFilterChip(
                            selected = linkedTitleId == null,
                            onClick = { linkedTitleId = null },
                            label = pStrings.noLinkedRecord
                        )
                        savedTitles.take(8).forEach { tb ->
                            StudioFilterChip(
                                selected = linkedTitleId == tb.id,
                                onClick = { linkedTitleId = tb.id },
                                label = tb.videoTitle
                            )
                        }
                    }
                }

                if (savedIdeas.isNotEmpty()) {
                    Text(pStrings.linkExistingIdeaLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StudioFilterChip(
                            selected = linkedIdeaId == null,
                            onClick = { linkedIdeaId = null },
                            label = pStrings.noLinkedRecord
                        )
                        savedIdeas.take(8).forEach { idea ->
                            StudioFilterChip(
                                selected = linkedIdeaId == idea.id,
                                onClick = { linkedIdeaId = idea.id },
                                label = idea.title
                            )
                        }
                    }
                }

                if (savedNotes.isNotEmpty()) {
                    Text(pStrings.linkExistingNoteLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StudioFilterChip(
                            selected = linkedNoteId == null,
                            onClick = { linkedNoteId = null },
                            label = pStrings.noLinkedRecord
                        )
                        savedNotes.take(8).forEach { note ->
                            StudioFilterChip(
                                selected = linkedNoteId == note.id,
                                onClick = { linkedNoteId = note.id },
                                label = note.title
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank(),
                onClick = {
                    val base = initial ?: MasterVideoEntity(title = title.trim())
                    onSave(
                        base.copy(
                            title = title.trim(),
                            alternativeTitles = altTitles.trim(),
                            description = description.trim(),
                            hashtags = hashtags.trim(),
                            seoTags = seoTags.trim(),
                            script = script.trim(),
                            thumbnail = thumbnail.trim(),
                            mainTopic = mainTopic.trim(),
                            subtopic = subtopic.trim(),
                            category = category.trim().ifBlank { "General" },
                            contentFormat = contentFormat,
                            videoType = videoType,
                            researchNotes = researchNotes.trim(),
                            productionStatus = status,
                            linkedTitleId = linkedTitleId,
                            linkedNoteId = linkedNoteId,
                            linkedIdeaId = linkedIdeaId
                        )
                    )
                },
                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_save_master_video")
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
fun ImportFromIdeaOrTitleDialog(
    ideas: List<IdeaEntity>,
    titles: List<TitleBankEntity>,
    onDismiss: () -> Unit,
    onSelectIdea: (IdeaEntity) -> Unit,
    onSelectTitle: (TitleBankEntity) -> Unit
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    val pStrings = StudioTheme.plannerStrings
    var tab by remember { mutableIntStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        title = { Text(pStrings.importFromExisting, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudioFilterChip(selected = tab == 0, onClick = { tab = 0 }, label = pStrings.createFromIdeaOption)
                    StudioFilterChip(selected = tab == 1, onClick = { tab = 1 }, label = pStrings.createFromTitleOption)
                }
                if (tab == 0) {
                    if (ideas.isEmpty()) {
                        Text(strings.noIdeasTitle, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    } else {
                        ideas.take(15).forEach { idea ->
                            Surface(
                                shape = RoundedCornerShape(StudioRadius.sm),
                                color = colors.surfaceInput,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clickable { onSelectIdea(idea) }
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(idea.title, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                                    Text("${idea.platform} • ${idea.category}", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                                }
                            }
                        }
                    }
                } else {
                    if (titles.isEmpty()) {
                        Text(strings.noTitlesTitle, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    } else {
                        titles.take(15).forEach { tb ->
                            Surface(
                                shape = RoundedCornerShape(StudioRadius.sm),
                                color = colors.surfaceInput,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clickable { onSelectTitle(tb) }
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(tb.videoTitle, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                                    Text("${tb.platform} • ${tb.category}", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                Text(strings.cancel)
            }
        }
    )
}

@Composable
fun PlatformPublishingEditorDialog(
    masterVideoId: Long,
    defaultTitle: String,
    initial: PlatformPublishingEntity?,
    availablePlatforms: List<String>,
    onDismiss: () -> Unit,
    onSave: (PlatformPublishingEntity) -> Unit
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    val pStrings = StudioTheme.plannerStrings
    val today = remember { PlannerDateUtils.startOfDayMillis(System.currentTimeMillis()) }

    var platformName by remember { mutableStateOf(initial?.platformName ?: (availablePlatforms.firstOrNull() ?: "YouTube")) }
    var platformTitle by remember { mutableStateOf(initial?.platformTitle ?: defaultTitle) }
    var platformDesc by remember { mutableStateOf(initial?.platformDescription.orEmpty()) }
    var platformThumb by remember { mutableStateOf(initial?.platformThumbnail.orEmpty()) }
    var videoUrl by remember { mutableStateOf(initial?.videoUrl.orEmpty()) }
    var scheduledDate by remember { mutableLongStateOf(initial?.scheduledDate ?: today) }
    var scheduledTime by remember { mutableStateOf(initial?.scheduledTime?.ifBlank { "18:00" } ?: "18:00") }
    var status by remember { mutableStateOf(initial?.publishingStatus ?: "Scheduled") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        title = { Text(pStrings.addPlatformPublish, fontWeight = FontWeight.Bold) },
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
                    availablePlatforms.forEach { plat ->
                        StudioFilterChip(
                            selected = platformName.equals(plat, ignoreCase = true),
                            onClick = { platformName = plat },
                            label = plat
                        )
                    }
                }

                OutlinedTextField(
                    value = platformTitle,
                    onValueChange = { platformTitle = it },
                    label = { Text(pStrings.fieldPlatformTitle) },
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("input_platform_publish_title")
                )
                OutlinedTextField(
                    value = platformDesc,
                    onValueChange = { platformDesc = it },
                    label = { Text(pStrings.fieldPlatformDescription) },
                    colors = studioTextFieldColors(),
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = platformThumb,
                    onValueChange = { platformThumb = it },
                    label = { Text(pStrings.fieldPlatformThumbnail) },
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = videoUrl,
                    onValueChange = { videoUrl = it },
                    label = { Text(pStrings.fieldVideoUrl) },
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("${pStrings.fieldScheduledDate}: ${PlannerDateUtils.formatMediumDate(scheduledDate)}", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StudioFilterChip(selected = scheduledDate == today, onClick = { scheduledDate = today }, label = pStrings.dateToday)
                    StudioFilterChip(selected = scheduledDate == PlannerDateUtils.addDays(today, 1), onClick = { scheduledDate = PlannerDateUtils.addDays(today, 1) }, label = pStrings.dateTomorrow)
                    StudioFilterChip(selected = scheduledDate == PlannerDateUtils.addDays(today, 3), onClick = { scheduledDate = PlannerDateUtils.addDays(today, 3) }, label = pStrings.dateIn3Days)
                    StudioFilterChip(selected = scheduledDate == PlannerDateUtils.addDays(today, -1), onClick = { scheduledDate = PlannerDateUtils.addDays(today, -1) }, label = pStrings.dateYesterdayOverdue)
                }

                OutlinedTextField(
                    value = scheduledTime,
                    onValueChange = { scheduledTime = it },
                    label = { Text(pStrings.fieldScheduledTime) },
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(strings.statusLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PlannerConstants.STATUSES.filter { it != "Overdue" }.forEach { st ->
                        StudioFilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = pStrings.statusLabel(st)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = platformTitle.isNotBlank() && platformName.isNotBlank(),
                onClick = {
                    val base = initial ?: PlatformPublishingEntity(
                        masterVideoId = masterVideoId,
                        platformName = platformName,
                        platformTitle = platformTitle.trim()
                    )
                    val isPub = status.equals("Published", ignoreCase = true)
                    onSave(
                        base.copy(
                            masterVideoId = masterVideoId,
                            platformName = platformName.trim(),
                            platformTitle = platformTitle.trim(),
                            platformDescription = platformDesc.trim(),
                            platformThumbnail = platformThumb.trim(),
                            videoUrl = videoUrl.trim(),
                            scheduledDate = scheduledDate,
                            scheduledTime = scheduledTime.trim(),
                            publishedDate = if (isPub) (base.publishedDate ?: System.currentTimeMillis()) else base.publishedDate,
                            publishingStatus = status
                        )
                    )
                },
                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_save_platform_publish")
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
