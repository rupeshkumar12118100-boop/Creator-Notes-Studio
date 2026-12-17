package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.VideoProjectEntity
import com.example.ui.components.StudioBadge
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioEmptyState
import com.example.ui.components.StudioFilterChip
import com.example.ui.components.studioTextFieldColors
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.StudioBorders
import com.example.ui.theme.StudioRadius
import com.example.ui.theme.StudioSpacing
import com.example.ui.theme.StudioTheme
import com.example.ui.viewmodel.CreatorViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val stageNames = listOf(
    "1. Idea Saved",
    "2. Research Done",
    "3. Title Ready",
    "4. Script Done",
    "5. Recorded",
    "6. Edited",
    "7. Thumbnail Ready",
    "8. Published"
)

@Composable
fun ProductionTrackerScreen(
    viewModel: CreatorViewModel,
    showAddDialogInitially: Boolean = false,
    onDismissAddDialog: () -> Unit = {}
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    val projects by viewModel.allVideoProjects.collectAsState()
    val pendingFilter by viewModel.pendingFilterRequest.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Production Tracker, 1: Content Calendar
    var stageFilter by remember { mutableStateOf<Int?>(null) }
    var statusFilter by remember { mutableStateOf<String?>(null) }

    var projectToEdit by remember { mutableStateOf<VideoProjectEntity?>(null) }
    var isAdding by remember { mutableStateOf(showAddDialogInitially) }
    var projectToDelete by remember { mutableStateOf<VideoProjectEntity?>(null) }

    LaunchedEffect(showAddDialogInitially) {
        if (showAddDialogInitially) isAdding = true
    }

    LaunchedEffect(pendingFilter) {
        val req = pendingFilter
        if (req != null && req.route == "production") {
            stageFilter = req.projectStageFilter
            statusFilter = req.projectStatusFilter
            selectedTab = 0
            viewModel.clearFilterRequest()
        }
    }

    val filteredProjects = remember(projects, stageFilter, statusFilter) {
        projects.filter { project ->
            val matchesStage = stageFilter?.let { project.currentStage == it } ?: true
            val matchesStatus = statusFilter?.let { filter ->
                when (filter.lowercase()) {
                    "published" -> project.currentStage >= 8 || project.status.equals("Published", true)
                    "in progress" -> project.currentStage in 3..7 || project.status.equals("Scheduled", true)
                    "draft" -> project.currentStage < 3 && !project.status.equals("Published", true)
                    else -> project.status.equals(filter, true)
                }
            } ?: true
            matchesStage && matchesStatus
        }
    }

    val scheduledProjects = remember(projects) {
        projects.filter { it.scheduledDate != null }.sortedBy { it.scheduledDate ?: 0L }
    }
    val dateFormatter = remember(strings.language) {
        SimpleDateFormat("EEEE, MMMM dd, yyyy", strings.language.toJavaLocale())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("production_tracker_screen")
    ) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = colors.background,
            contentColor = colors.primary,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = colors.primary
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = {
                    Text(
                        text = strings.workflowStagesCount(projects.size),
                        fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium
                    )
                }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = {
                    Text(
                        text = strings.contentCalendarTab,
                        fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium
                    )
                }
            )
        }

        if (selectedTab == 0 && (stageFilter != null || statusFilter != null)) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = StudioSpacing.lg, vertical = StudioSpacing.sm),
                horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
            ) {
                stageFilter?.let { st ->
                    item {
                        StudioFilterChip(
                            selected = true,
                            onClick = { stageFilter = null },
                            label = "$st. ${strings.productionStageLabel(st)} ×",
                            selectedTint = colors.violet
                        )
                    }
                }
                statusFilter?.let { status ->
                    item {
                        StudioFilterChip(
                            selected = true,
                            onClick = { statusFilter = null },
                            label = "${strings.statusBadgeLabel(status)} ×",
                            selectedTint = colors.primary
                        )
                    }
                }
            }
        }

        if (selectedTab == 0 && filteredProjects.isEmpty()) {
            StudioEmptyState(
                icon = Icons.Rounded.Movie,
                title = strings.noProjectsMatchTitle,
                subtitle = strings.projectsEmptySubtitle,
                actionLabel = if (stageFilter != null || statusFilter != null) strings.clearFilterAction else strings.newVideoProjectAction,
                onActionClick = {
                    if (stageFilter != null || statusFilter != null) {
                        stageFilter = null
                        statusFilter = null
                    } else {
                        isAdding = true
                    }
                }
            )
        } else if (selectedTab == 1 && scheduledProjects.isEmpty()) {
            StudioEmptyState(
                icon = Icons.Rounded.CalendarMonth,
                title = strings.noScheduledDatesTitle,
                subtitle = strings.noScheduledDatesSubtitle,
                actionLabel = strings.newProjectAction,
                onActionClick = { isAdding = true }
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(StudioSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(StudioSpacing.md)
            ) {
                if (selectedTab == 0) {
                    items(filteredProjects, key = { it.id }) { project ->
                        ProductionProjectCard(
                            project = project,
                            onEdit = { projectToEdit = project },
                            onDelete = { projectToDelete = project },
                            onStageChange = { newStage ->
                                viewModel.updateProjectStage(project, newStage)
                            }
                        )
                    }
                } else {
                    items(scheduledProjects, key = { it.id }) { item ->
                        val dateStr = dateFormatter.format(Date(item.scheduledDate ?: 0L))
                        StudioCard(onClick = { projectToEdit = item }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = dateStr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.cyan,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${item.platform} • ${strings.productionStageLabel(item.currentStage)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
                                    )
                                }
                                IconButton(onClick = { projectToEdit = item }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = strings.editScheduleDesc,
                                        tint = colors.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (isAdding || projectToEdit != null) {
        val current = projectToEdit
        ProjectEditDialog(
            project = current,
            onDismiss = {
                isAdding = false
                projectToEdit = null
                onDismissAddDialog()
            },
            onSave = { toSave ->
                viewModel.saveVideoProject(toSave)
                isAdding = false
                projectToEdit = null
                onDismissAddDialog()
            }
        )
    }

    projectToDelete?.let { project ->
        AlertDialog(
            onDismissRequest = { projectToDelete = null },
            containerColor = colors.surfaceElevated,
            title = { Text(strings.deleteProjectTitle, fontWeight = FontWeight.Bold) },
            text = { Text(strings.deleteConfirmMessage(project.title)) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteVideoProject(project)
                        projectToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.error)
                ) {
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(onClick = { projectToDelete = null }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
private fun ProductionProjectCard(
    project: VideoProjectEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onStageChange: (Int) -> Unit
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    val progress = (project.currentStage / 8f).coerceIn(0.125f, 1f)
    val stageName = "${project.currentStage}. ${strings.productionStageLabel(project.currentStage)}"

    StudioCard(modifier = Modifier.testTag("project_card_${project.id}")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StudioBadge(text = project.platform, color = colors.primary)
                if (project.currentStage >= 8) {
                    StudioBadge(
                        text = strings.statusPublished,
                        color = colors.success,
                        leadingIcon = Icons.Rounded.Verified
                    )
                }
            }

            Row {
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = strings.edit,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = strings.delete,
                        tint = colors.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(StudioSpacing.xs))

        Text(
            text = project.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
        )

        if (project.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = project.notes,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
            )
        }

        Spacer(modifier = Modifier.height(StudioSpacing.md))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stageName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = colors.primary
            )
            Text(
                text = "${project.currentStage}/8",
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textSecondary
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        LinearProgressIndicator(
            progress = { progress },
            color = if (project.currentStage >= 8) colors.success else colors.primary,
            trackColor = colors.chartTrack,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(StudioRadius.pill))
        )

        Spacer(modifier = Modifier.height(StudioSpacing.md))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                    if (project.currentStage > 1) onStageChange(project.currentStage - 1)
                },
                enabled = project.currentStage > 1,
                shape = RoundedCornerShape(StudioRadius.sm),
                border = BorderStroke(StudioBorders.hairline, colors.border),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier.defaultMinSize(minHeight = 42.dp)
            ) {
                Icon(Icons.Rounded.KeyboardArrowLeft, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(strings.prevStageBtn, fontSize = 12.sp)
            }

            Button(
                onClick = {
                    if (project.currentStage < 8) onStageChange(project.currentStage + 1)
                },
                enabled = project.currentStage < 8,
                shape = RoundedCornerShape(StudioRadius.sm),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier.defaultMinSize(minHeight = 42.dp)
            ) {
                Text(strings.nextStageBtn, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.Rounded.KeyboardArrowRight, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun ProjectEditDialog(
    project: VideoProjectEntity?,
    onDismiss: () -> Unit,
    onSave: (VideoProjectEntity) -> Unit
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    var title by remember { mutableStateOf(project?.title ?: "") }
    var platform by remember { mutableStateOf(project?.platform ?: "YouTube") }
    var category by remember { mutableStateOf(project?.category ?: "General") }
    var stageStr by remember { mutableStateOf((project?.currentStage ?: 1).toString()) }
    var notes by remember { mutableStateOf(project?.notes ?: "") }
    var daysInFuture by remember { mutableStateOf("3") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        title = { Text(if (project == null) strings.newVideoProjectAction else strings.editProjectTitle, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(strings.videoProjectTitleLabel) },
                    colors = studioTextFieldColors(),
                    shape = RoundedCornerShape(StudioRadius.md),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = platform,
                        onValueChange = { platform = it },
                        label = { Text(strings.platformLabel) },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = stageStr,
                        onValueChange = { stageStr = it },
                        label = { Text("${strings.stageInputLabel} (1-8)") },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = daysInFuture,
                    onValueChange = { daysInFuture = it },
                    label = { Text(strings.scheduleInDaysLabel) },
                    colors = studioTextFieldColors(),
                    shape = RoundedCornerShape(StudioRadius.md),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(strings.productionNotesLabel) },
                    colors = studioTextFieldColors(),
                    shape = RoundedCornerShape(StudioRadius.md),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(90.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val stageInt = stageStr.toIntOrNull()?.coerceIn(1, 8) ?: 1
                        val days = daysInFuture.toLongOrNull() ?: 3L
                        val scheduledEpoch = System.currentTimeMillis() + (days * 86400000L)
                        val resolvedStatus = if (stageInt >= 8) "Published" else project?.status ?: "Scheduled"

                        val toSave = project?.copy(
                            title = title.trim(),
                            platform = platform.trim().ifBlank { "YouTube" },
                            category = category,
                            currentStage = stageInt,
                            scheduledDate = scheduledEpoch,
                            status = resolvedStatus,
                            notes = notes,
                            updatedAt = System.currentTimeMillis()
                        ) ?: VideoProjectEntity(
                            title = title.trim(),
                            platform = platform.trim().ifBlank { "YouTube" },
                            category = category,
                            currentStage = stageInt,
                            scheduledDate = scheduledEpoch,
                            status = resolvedStatus,
                            notes = notes
                        )
                        onSave(toSave)
                    }
                },
                enabled = title.isNotBlank(),
                shape = RoundedCornerShape(StudioRadius.sm),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(strings.cancel)
            }
        }
    )
}
