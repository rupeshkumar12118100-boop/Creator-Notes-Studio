package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.CustomPlatformEntity
import com.example.data.local.entity.TitleBankEntity
import com.example.data.repository.CreatorRepository
import com.example.ui.components.StudioFilterChip
import com.example.ui.components.studioTextFieldColors
import com.example.ui.theme.StudioBorders
import com.example.ui.theme.StudioRadius
import com.example.ui.theme.StudioSpacing
import com.example.ui.theme.StudioTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TitleBankEditDialog(
    item: TitleBankEntity?,
    customPlatforms: List<CustomPlatformEntity>,
    onDismiss: () -> Unit,
    onSave: (TitleBankEntity) -> Unit
) {
    val colors = StudioTheme.colors
    var title by remember { mutableStateOf(item?.videoTitle ?: "") }
    var altTitles by remember { mutableStateOf(item?.alternativeTitles ?: "") }
    var description by remember { mutableStateOf(item?.description ?: "") }
    var hashtags by remember { mutableStateOf(item?.hashtags ?: "") }
    var seoTags by remember { mutableStateOf(item?.seoTags ?: "") }
    var platform by remember { mutableStateOf(item?.platform ?: "YouTube") }
    var category by remember { mutableStateOf(item?.category ?: "General") }
    var status by remember { mutableStateOf(item?.status ?: "Ready") }

    val selectablePlatforms = remember(customPlatforms) {
        (CreatorRepository.BUILT_IN_TITLE_PLATFORMS + customPlatforms.map { it.name })
            .distinctBy { it.lowercase() }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        title = {
            Text(
                text = if (item == null) "Save Title & Description" else "Edit Title Package",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Primary Video Title") },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("title_dialog_video_title")
                    )
                }
                item {
                    OutlinedTextField(
                        value = altTitles,
                        onValueChange = { altTitles = it },
                        label = { Text("Alternative Titles (one per line)") },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Video Description") },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                    )
                }
                item {
                    OutlinedTextField(
                        value = hashtags,
                        onValueChange = { hashtags = it },
                        label = { Text("Hashtags (#Shorts #Tech)") },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = seoTags,
                        onValueChange = { seoTags = it },
                        label = { Text("SEO Search Tags (comma-separated)") },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Select Platform",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textSecondary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            selectablePlatforms.forEach { option ->
                                StudioFilterChip(
                                    selected = platform.equals(option, ignoreCase = true),
                                    onClick = { platform = option },
                                    label = option,
                                    selectedTint = colors.cyan
                                )
                            }
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = platform,
                            onValueChange = { platform = it },
                            label = { Text("Platform") },
                            colors = studioTextFieldColors(),
                            shape = RoundedCornerShape(StudioRadius.md),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = status,
                            onValueChange = { status = it },
                            label = { Text("Status") },
                            colors = studioTextFieldColors(),
                            shape = RoundedCornerShape(StudioRadius.md),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val toSave = item?.copy(
                            videoTitle = title.trim(),
                            alternativeTitles = altTitles,
                            description = description,
                            hashtags = hashtags,
                            seoTags = seoTags,
                            platform = platform.trim().ifBlank { "YouTube" },
                            category = category,
                            status = status.trim().ifBlank { "Ready" },
                            updatedAt = System.currentTimeMillis()
                        ) ?: TitleBankEntity(
                            videoTitle = title.trim(),
                            alternativeTitles = altTitles,
                            description = description,
                            hashtags = hashtags,
                            seoTags = seoTags,
                            platform = platform.trim().ifBlank { "YouTube" },
                            category = category,
                            status = status.trim().ifBlank { "Ready" }
                        )
                        onSave(toSave)
                    }
                },
                enabled = title.isNotBlank(),
                shape = RoundedCornerShape(StudioRadius.sm),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("title_dialog_save_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun UseTitleConfirmDialog(
    item: TitleBankEntity,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = StudioTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        title = {
            Text(
                text = "Confirm Title Usage",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Have you used this title and content in a video?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary
                )
                Surface(
                    shape = RoundedCornerShape(StudioRadius.sm),
                    color = colors.surfaceInput,
                    border = BorderStroke(StudioBorders.hairline, colors.borderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = item.videoTitle,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.cyan,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Text(
                    text = "All 4 components (Title, Description, Hashtags, SEO Tags) will be marked as Used with the current date and time.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = colors.success),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("confirm_use_title_button")
            ) {
                Text("Confirm Usage")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun UndoUsageConfirmDialog(
    item: TitleBankEntity,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = StudioTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        title = {
            Text(
                text = "Mark as Unused?",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = "Revert '${item.videoTitle}' back to Unused? Your saved title content and historical usage timestamps will be preserved.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = colors.warning),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("confirm_undo_usage_button")
            ) {
                Text("Revert to Unused")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ManagePlatformsDialog(
    customPlatforms: List<CustomPlatformEntity>,
    allTitles: List<TitleBankEntity>,
    onAddPlatform: (String, (Boolean, String) -> Unit) -> Unit,
    onRenamePlatform: (CustomPlatformEntity, String, Boolean, (Boolean, String) -> Unit) -> Unit,
    onDeletePlatform: (CustomPlatformEntity, String?) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = StudioTheme.colors
    var newPlatformName by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var editingPlatform by remember { mutableStateOf<CustomPlatformEntity?>(null) }
    var editNameInput by remember { mutableStateOf("") }
    var updateExistingOnRename by remember { mutableStateOf(true) }
    var editErrorMessage by remember { mutableStateOf<String?>(null) }

    var deletingPlatform by remember { mutableStateOf<CustomPlatformEntity?>(null) }
    var reassignMode by remember { mutableStateOf(true) }
    var reassignTarget by remember { mutableStateOf("YouTube") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        title = {
            Text(
                text = "Manage Platforms",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(StudioSpacing.md)
            ) {
                Text(
                    text = "Built-in platforms (YouTube, AtoPlay, Bideo, Soraivy, Custom) remain locked. Add unlimited custom platforms below.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newPlatformName,
                        onValueChange = {
                            newPlatformName = it
                            errorMessage = null
                        },
                        label = { Text("New platform (e.g. BharatTube)") },
                        singleLine = true,
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("custom_platform_input")
                    )
                    Button(
                        onClick = {
                            onAddPlatform(newPlatformName) { ok, msg ->
                                if (ok) {
                                    newPlatformName = ""
                                    errorMessage = null
                                } else {
                                    errorMessage = msg
                                }
                            }
                        },
                        enabled = newPlatformName.isNotBlank(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("add_custom_platform_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add platform",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage ?: "",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.error
                    )
                }

                if (customPlatforms.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(StudioRadius.sm),
                        color = colors.surfaceInput,
                        border = BorderStroke(StudioBorders.hairline, colors.borderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No custom platforms added yet. Add Instagram, BharatTube, Facebook, or Moj above.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textMuted,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(customPlatforms, key = { it.id }) { platform ->
                            val usageCount = allTitles.count {
                                it.platform.equals(platform.name, ignoreCase = true)
                            }
                            Surface(
                                shape = RoundedCornerShape(StudioRadius.md),
                                color = colors.surfaceCard,
                                border = BorderStroke(StudioBorders.hairline, colors.border),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("custom_platform_row_${platform.name}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = platform.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.textPrimary
                                        )
                                        Text(
                                            text = "$usageCount saved title${if (usageCount == 1) "" else "s"}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.textSecondary
                                        )
                                    }
                                    Row {
                                        IconButton(
                                            onClick = {
                                                editingPlatform = platform
                                                editNameInput = platform.name
                                                updateExistingOnRename = true
                                                editErrorMessage = null
                                            },
                                            modifier = Modifier.testTag("edit_platform_${platform.name}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = "Edit ${platform.name}",
                                                tint = colors.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                deletingPlatform = platform
                                                reassignMode = true
                                                reassignTarget = "YouTube"
                                            },
                                            modifier = Modifier.testTag("delete_platform_${platform.name}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Delete,
                                                contentDescription = "Delete ${platform.name}",
                                                tint = colors.error,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Done")
            }
        }
    )

    editingPlatform?.let { platform ->
        AlertDialog(
            onDismissRequest = { editingPlatform = null },
            containerColor = colors.surfaceElevated,
            title = {
                Text("Edit Custom Platform", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editNameInput,
                        onValueChange = {
                            editNameInput = it
                            editErrorMessage = null
                        },
                        label = { Text("Platform Name") },
                        singleLine = true,
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (!editErrorMessage.isNullOrBlank()) {
                        Text(
                            text = editErrorMessage ?: "",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.error
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { updateExistingOnRename = !updateExistingOnRename },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = updateExistingOnRename,
                            onCheckedChange = { updateExistingOnRename = it }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Update existing title records using '${platform.name}'",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRenamePlatform(platform, editNameInput, updateExistingOnRename) { ok, msg ->
                            if (ok) {
                                editingPlatform = null
                            } else {
                                editErrorMessage = msg
                            }
                        }
                    },
                    enabled = editNameInput.isNotBlank(),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Save Name")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { editingPlatform = null },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    deletingPlatform?.let { platform ->
        val associatedCount = allTitles.count {
            it.platform.equals(platform.name, ignoreCase = true)
        }
        val reassignOptions = remember(customPlatforms, platform) {
            (CreatorRepository.BUILT_IN_TITLE_PLATFORMS +
                customPlatforms.filter { it.id != platform.id }.map { it.name })
                .distinctBy { it.lowercase() }
        }

        AlertDialog(
            onDismissRequest = { deletingPlatform = null },
            containerColor = colors.surfaceElevated,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = colors.warning
                )
            },
            title = {
                Text("Delete '${platform.name}'?", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (associatedCount == 0) {
                            "No title packages currently use '${platform.name}'. Delete this custom platform?"
                        } else {
                            "$associatedCount saved title package(s) use '${platform.name}'. Your title records will NOT be deleted—choose how to handle them:"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )

                    if (associatedCount > 0) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { reassignMode = true },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = reassignMode,
                                onClick = { reassignMode = true }
                            )
                            Text(
                                text = "Reassign records to another platform",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary
                            )
                        }

                        if (reassignMode) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(start = 12.dp)
                            ) {
                                reassignOptions.forEach { target ->
                                    StudioFilterChip(
                                        selected = reassignTarget == target,
                                        onClick = { reassignTarget = target },
                                        label = target,
                                        selectedTint = colors.primary
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { reassignMode = false },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = !reassignMode,
                                onClick = { reassignMode = false }
                            )
                            Text(
                                text = "Retain '${platform.name}' label on existing records",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = if (associatedCount > 0 && reassignMode) reassignTarget else null
                        onDeletePlatform(platform, target)
                        deletingPlatform = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.error),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Delete Platform")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { deletingPlatform = null },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
