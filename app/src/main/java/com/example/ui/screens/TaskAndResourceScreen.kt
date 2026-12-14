package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.ResourceEntity
import com.example.data.local.entity.TaskEntity
import com.example.ui.components.StudioBadge
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioEmptyState
import com.example.ui.components.StudioFilterChip
import com.example.ui.components.studioTextFieldColors
import com.example.ui.theme.StudioRadius
import com.example.ui.theme.StudioSpacing
import com.example.ui.theme.StudioTheme
import com.example.ui.viewmodel.CreatorViewModel

@Composable
fun TaskAndResourceScreen(
    viewModel: CreatorViewModel,
    showAddDialogInitially: Boolean = false,
    onDismissAddDialog: () -> Unit = {}
) {
    val colors = StudioTheme.colors
    val context = LocalContext.current
    val tasks by viewModel.allTasks.collectAsState()
    val resources by viewModel.allResources.collectAsState()
    val pendingFilter by viewModel.pendingFilterRequest.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Tasks, 1: Resources
    var taskStatusFilter by remember { mutableStateOf<Boolean?>(null) } // null = All, false = Pending, true = Completed

    var isAddingTask by remember { mutableStateOf(false) }
    var isAddingResource by remember { mutableStateOf(false) }
    var taskToEdit by remember { mutableStateOf<TaskEntity?>(null) }
    var resourceToEdit by remember { mutableStateOf<ResourceEntity?>(null) }
    var taskToDelete by remember { mutableStateOf<TaskEntity?>(null) }
    var resourceToDelete by remember { mutableStateOf<ResourceEntity?>(null) }

    LaunchedEffect(showAddDialogInitially) {
        if (showAddDialogInitially) {
            if (selectedTab == 0) isAddingTask = true else isAddingResource = true
        }
    }

    LaunchedEffect(pendingFilter) {
        val req = pendingFilter
        if (req != null && req.route == "tasks") {
            selectedTab = 0
            taskStatusFilter = req.taskCompletionFilter
            viewModel.clearFilterRequest()
        }
    }

    val filteredTasks = remember(tasks, taskStatusFilter) {
        when (taskStatusFilter) {
            null -> tasks
            true -> tasks.filter { it.isCompleted }
            false -> tasks.filter { !it.isCompleted }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("task_resource_screen")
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
                        text = "Task Checklist (${tasks.count { !it.isCompleted }})",
                        fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium
                    )
                }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = {
                    Text(
                        text = "Creator Resources (${resources.size})",
                        fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium
                    )
                }
            )
        }

        if (selectedTab == 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = StudioSpacing.lg, vertical = StudioSpacing.xs),
                horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
            ) {
                StudioFilterChip(
                    selected = taskStatusFilter == null,
                    onClick = { taskStatusFilter = null },
                    label = "All (${tasks.size})"
                )
                StudioFilterChip(
                    selected = taskStatusFilter == false,
                    onClick = { taskStatusFilter = false },
                    label = "Pending (${tasks.count { !it.isCompleted }})",
                    selectedTint = colors.error
                )
                StudioFilterChip(
                    selected = taskStatusFilter == true,
                    onClick = { taskStatusFilter = true },
                    label = "Completed (${tasks.count { it.isCompleted }})",
                    selectedTint = colors.success
                )
            }

            if (filteredTasks.isEmpty()) {
                StudioEmptyState(
                    icon = Icons.Rounded.CheckCircle,
                    title = if (taskStatusFilter == false) "All tasks completed!" else "No tasks found",
                    subtitle = "Add tasks to keep your filming, editing, and publishing milestones on track.",
                    actionLabel = "Add Task",
                    onActionClick = { isAddingTask = true }
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(StudioSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
                ) {
                    items(filteredTasks, key = { it.id }) { task ->
                        StudioCard(
                            containerColor = if (task.isCompleted) colors.surface else colors.surfaceCard,
                            borderColor = if (task.isCompleted) colors.borderSubtle else colors.border,
                            contentPadding = PaddingValues(StudioSpacing.md)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = task.isCompleted,
                                    onCheckedChange = { viewModel.toggleTaskComplete(task) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = colors.success,
                                        uncheckedColor = colors.primary
                                    )
                                )

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Bold,
                                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                        color = if (task.isCompleted) colors.textMuted else colors.textPrimary
                                    )
                                    if (task.description.isNotBlank()) {
                                        Text(
                                            text = task.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.textSecondary
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        val pColor = when {
                                            task.priority.equals("High", true) -> colors.error
                                            task.priority.equals("Medium", true) -> colors.cyan
                                            else -> colors.success
                                        }
                                        StudioBadge(text = task.priority, color = pColor)
                                        StudioBadge(text = task.category, color = colors.primary)
                                    }
                                }

                                IconButton(onClick = { taskToEdit = task }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Edit",
                                        tint = colors.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(onClick = { taskToDelete = task }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = "Delete",
                                        tint = colors.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            if (resources.isEmpty()) {
                StudioEmptyState(
                    icon = Icons.Rounded.Bookmark,
                    title = "No creator resources yet",
                    subtitle = "Save links to audio libraries, policy docs, and creator tools.",
                    actionLabel = "Add Resource",
                    onActionClick = { isAddingResource = true }
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(StudioSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(StudioSpacing.md)
                ) {
                    items(resources, key = { it.id }) { resource ->
                        StudioCard(
                            onClick = {
                                if (resource.url.isNotBlank()) {
                                    try {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(resource.url))
                                        context.startActivity(intent)
                                    } catch (_: Exception) {
                                        Toast.makeText(context, "Could not open URL: ${resource.url}", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StudioBadge(text = resource.category, color = colors.violet)

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (resource.url.isNotBlank()) {
                                        Icon(
                                            imageVector = Icons.Rounded.OpenInNew,
                                            contentDescription = "Open Link",
                                            tint = colors.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(onClick = { resourceToEdit = resource }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "Edit",
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(onClick = { resourceToDelete = resource }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = "Delete",
                                            tint = colors.error,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(StudioSpacing.xs))

                            Text(
                                text = resource.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )

                            if (resource.description.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = resource.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }

                            if (resource.url.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Link,
                                        contentDescription = null,
                                        tint = colors.cyan,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = resource.url,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.cyan,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (isAddingTask || taskToEdit != null) {
        val current = taskToEdit
        TaskEditDialog(
            task = current,
            onDismiss = {
                isAddingTask = false
                taskToEdit = null
                onDismissAddDialog()
            },
            onSave = { toSave ->
                viewModel.saveTask(toSave)
                isAddingTask = false
                taskToEdit = null
                onDismissAddDialog()
            }
        )
    }

    if (isAddingResource || resourceToEdit != null) {
        ResourceEditDialog(
            resource = resourceToEdit,
            onDismiss = {
                isAddingResource = false
                resourceToEdit = null
                onDismissAddDialog()
            },
            onSave = { toSave ->
                viewModel.saveResource(toSave)
                isAddingResource = false
                resourceToEdit = null
                onDismissAddDialog()
            }
        )
    }

    taskToDelete?.let { task ->
        AlertDialog(
            onDismissRequest = { taskToDelete = null },
            containerColor = colors.surfaceElevated,
            title = { Text("Delete Task", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete '${task.title}'?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteTask(task)
                        taskToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { taskToDelete = null }) { Text("Cancel") }
            }
        )
    }

    resourceToDelete?.let { res ->
        AlertDialog(
            onDismissRequest = { resourceToDelete = null },
            containerColor = colors.surfaceElevated,
            title = { Text("Delete Resource", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete resource '${res.title}'?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteResource(res)
                        resourceToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { resourceToDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun TaskEditDialog(
    task: TaskEntity?,
    onDismiss: () -> Unit,
    onSave: (TaskEntity) -> Unit
) {
    val colors = StudioTheme.colors
    var title by remember { mutableStateOf(task?.title ?: "") }
    var description by remember { mutableStateOf(task?.description ?: "") }
    var priority by remember { mutableStateOf(task?.priority ?: "Medium") }
    var category by remember { mutableStateOf(task?.category ?: "Production") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        title = { Text(if (task == null) "Add Creator Task" else "Edit Task", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task Title") },
                    colors = studioTextFieldColors(),
                    shape = RoundedCornerShape(StudioRadius.md),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Details (optional)") },
                    colors = studioTextFieldColors(),
                    shape = RoundedCornerShape(StudioRadius.md),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)) {
                    listOf("High", "Medium", "Low").forEach { level ->
                        StudioFilterChip(
                            selected = priority.equals(level, true),
                            onClick = { priority = level },
                            label = level,
                            selectedTint = when (level) {
                                "High" -> colors.error
                                "Medium" -> colors.cyan
                                else -> colors.success
                            }
                        )
                    }
                }
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category") },
                    colors = studioTextFieldColors(),
                    shape = RoundedCornerShape(StudioRadius.md),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val toSave = task?.copy(
                            title = title.trim(),
                            description = description,
                            priority = priority,
                            category = category.trim().ifBlank { "Production" }
                        ) ?: TaskEntity(
                            title = title.trim(),
                            description = description,
                            priority = priority,
                            category = category.trim().ifBlank { "Production" }
                        )
                        onSave(toSave)
                    }
                },
                enabled = title.isNotBlank(),
                shape = RoundedCornerShape(StudioRadius.sm),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) { Text("Cancel") }
        }
    )
}

@Composable
private fun ResourceEditDialog(
    resource: ResourceEntity?,
    onDismiss: () -> Unit,
    onSave: (ResourceEntity) -> Unit
) {
    val colors = StudioTheme.colors
    var title by remember { mutableStateOf(resource?.title ?: "") }
    var category by remember { mutableStateOf(resource?.category ?: "Creator Tools") }
    var description by remember { mutableStateOf(resource?.description ?: "") }
    var url by remember { mutableStateOf(resource?.url ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        title = { Text(if (resource == null) "Add Resource" else "Edit Resource", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Resource Title") },
                    colors = studioTextFieldColors(),
                    shape = RoundedCornerShape(StudioRadius.md),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category") },
                    colors = studioTextFieldColors(),
                    shape = RoundedCornerShape(StudioRadius.md),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("URL (https://...)") },
                    colors = studioTextFieldColors(),
                    shape = RoundedCornerShape(StudioRadius.md),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    colors = studioTextFieldColors(),
                    shape = RoundedCornerShape(StudioRadius.md),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val toSave = resource?.copy(
                            title = title.trim(),
                            category = category.trim().ifBlank { "Creator Tools" },
                            description = description,
                            url = url.trim()
                        ) ?: ResourceEntity(
                            title = title.trim(),
                            category = category.trim().ifBlank { "Creator Tools" },
                            description = description,
                            url = url.trim()
                        )
                        onSave(toSave)
                    }
                },
                enabled = title.isNotBlank(),
                shape = RoundedCornerShape(StudioRadius.sm),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) { Text("Cancel") }
        }
    )
}
