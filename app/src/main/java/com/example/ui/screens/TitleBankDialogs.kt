package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.CustomPlatformEntity
import com.example.data.local.entity.TitleBankEntity
import com.example.data.local.entity.TitleUsageStatus
import com.example.data.repository.CreatorRepository
import com.example.ui.components.StudioBadge
import com.example.ui.components.StudioFilterChip
import com.example.ui.components.studioTextFieldColors
import com.example.ui.theme.StudioBorders
import com.example.ui.theme.StudioRadius
import com.example.ui.theme.StudioSpacing
import com.example.ui.theme.StudioTheme
import com.example.util.TitleDateFormatter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TitleBankEditDialog(
    item: TitleBankEntity?,
    customPlatforms: List<CustomPlatformEntity>,
    onDismiss: () -> Unit,
    onSave: (TitleBankEntity) -> Unit
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    var title by remember { mutableStateOf(item?.videoTitle ?: "") }
    var altTitles by remember { mutableStateOf(item?.alternativeTitles ?: "") }
    var description by remember { mutableStateOf(item?.description ?: "") }
    var hashtags by remember { mutableStateOf(item?.hashtags ?: "") }
    var seoTags by remember { mutableStateOf(item?.seoTags ?: "") }
    var platform by remember { mutableStateOf(item?.platform ?: "BharatTube") }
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
                text = if (item == null) strings.saveTitleDescDialogTitle else strings.editTitlePackageDialogTitle,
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
                        label = { Text(strings.primaryVideoTitleLabel) },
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
                        label = { Text(strings.alternativeTitlesLabel) },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text(strings.videoDescriptionLabel) },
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
                        label = { Text(strings.hashtagsHintLabel) },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = seoTags,
                        onValueChange = { seoTags = it },
                        label = { Text(strings.seoSearchTagsHintLabel) },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = strings.selectPlatformTitle,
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
                            label = { Text(strings.platformLabel) },
                            colors = studioTextFieldColors(),
                            shape = RoundedCornerShape(StudioRadius.md),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = status,
                            onValueChange = { status = it },
                            label = { Text(strings.statusLabel) },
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

@Composable
fun UseTitleConfirmDialog(
    item: TitleBankEntity,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        title = {
            Text(
                text = strings.confirmTitleUsageTitle,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.confirmTitleUsageQuestion,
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
                    text = strings.confirmTitleUsageInfo,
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
                Text(strings.confirmUsageBtn)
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

@Composable
fun UndoUsageConfirmDialog(
    item: TitleBankEntity,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        title = {
            Text(
                text = strings.markAsUnusedTitle,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = strings.revertUnusedConfirmMessage(item.videoTitle),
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
                Text(strings.revertToUnusedBtn)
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
    val strings = StudioTheme.strings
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
                text = strings.customizePlatformsTitle,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(StudioSpacing.md)
            ) {
                Text(
                    text = strings.customizePlatformsDescription,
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
                        label = { Text(strings.newPlatformInputLabel) },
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
                            contentDescription = strings.addPlatformDesc,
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
                            text = strings.noCustomPlatformsAdded,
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
                                            text = strings.savedTitlesForPlatformCount(usageCount),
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
                                                contentDescription = "${strings.edit} ${platform.name}",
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
                                                contentDescription = "${strings.delete} ${platform.name}",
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
                Text(strings.done)
            }
        }
    )

    editingPlatform?.let { platform ->
        AlertDialog(
            onDismissRequest = { editingPlatform = null },
            containerColor = colors.surfaceElevated,
            title = {
                Text(strings.editCustomPlatformTitle, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editNameInput,
                        onValueChange = {
                            editNameInput = it
                            editErrorMessage = null
                        },
                        label = { Text(strings.platformNameLabel) },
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
                            text = strings.updateExistingTitlesOnRename(platform.name),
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
                    Text(strings.saveNameBtn)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { editingPlatform = null },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(strings.cancel)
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
                Text(strings.deletePlatformQuestion(platform.name), fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (associatedCount == 0) {
                            strings.deletePlatformEmptyMessage(platform.name)
                        } else {
                            strings.deletePlatformHasRecordsMessage(associatedCount, platform.name)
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
                                text = strings.reassignRecordsOption,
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
                                text = strings.retainPlatformNameLabel(platform.name),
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
                    Text(strings.deletePlatformBtn)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { deletingPlatform = null },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FullTitleDescriptionViewerSheet(
    item: TitleBankEntity,
    onCopyDescription: () -> Unit,
    onCopyAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scrollState = rememberScrollState()
    val savedDateText = remember(item.createdAt, strings.language) {
        TitleDateFormatter.formatSavedDateTime(item.createdAt, strings.language)
    }
    val platformBadgeColor = if (colors.isDark) colors.violet else Color(0xFF7C3AED)
    val usageBadgeColor = when (item.usageStatus) {
        TitleUsageStatus.USED -> colors.success
        TitleUsageStatus.PARTIALLY_USED -> colors.warning
        TitleUsageStatus.UNUSED -> colors.textSecondary
    }
    val copyAccent = if (colors.isDark) colors.violet else Color(0xFF6D28D9)
    val hashtagColor = if (colors.isDark) Color(0xFFF472B6) else Color(0xFFDB2777)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surfaceElevated,
        modifier = Modifier.testTag("full_description_viewer")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = StudioSpacing.lg)
                .padding(bottom = StudioSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.fullDescriptionViewerTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("viewer_close_icon")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = strings.closeLabel,
                        tint = colors.textSecondary
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StudioBadge(text = item.platform, color = platformBadgeColor)
                StudioBadge(text = strings.statusBadgeLabel(item.status), color = colors.secondary)
                StudioBadge(
                    text = strings.titleUsageBadge(item.usageStatus, item.usedComponentCount),
                    color = usageBadgeColor,
                    leadingIcon = if (item.usageStatus == TitleUsageStatus.USED) Icons.Rounded.CheckCircle else null
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .heightIn(max = 440.dp)
                    .verticalScroll(scrollState)
                    .testTag("viewer_scroll_content"),
                verticalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
            ) {
                SelectionContainer {
                    Column(verticalArrangement = Arrangement.spacedBy(StudioSpacing.sm)) {
                        Text(
                            text = item.videoTitle,
                            fontFamily = FontFamily.Default,
                            fontSize = 18.sp,
                            lineHeight = 25.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            modifier = Modifier.testTag("viewer_video_title")
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarToday,
                                contentDescription = null,
                                tint = colors.textMuted,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = strings.savedDateLabel(savedDateText),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted
                            )
                        }

                        if (item.alternativeTitles.isNotBlank()) {
                            Text(
                                text = "${strings.altPrefixLabel} ${item.alternativeTitles.replace("\n", " • ")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.cyan,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        if (item.description.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(StudioRadius.md),
                                color = if (colors.isDark) colors.surface else Color.White,
                                border = BorderStroke(1.dp, if (colors.isDark) colors.border else Color(0xFFCBD5E1)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = item.description,
                                    fontFamily = FontFamily.Default,
                                    fontSize = 14.sp,
                                    lineHeight = 21.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = if (colors.isDark) colors.textPrimary else Color(0xFF1E293B),
                                    modifier = Modifier
                                        .padding(14.dp)
                                        .testTag("viewer_full_description_text")
                                )
                            }
                        }

                        if (item.hashtags.isNotBlank()) {
                            Text(
                                text = item.hashtags,
                                fontSize = 13.5.sp,
                                lineHeight = 19.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = hashtagColor,
                                modifier = Modifier.testTag("viewer_full_hashtags_text")
                            )
                        }

                        if (item.seoTags.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tag,
                                    contentDescription = null,
                                    tint = colors.textMuted,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(14.dp)
                                )
                                Text(
                                    text = item.seoTags,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                    modifier = Modifier.testTag("viewer_full_seotags_text")
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = colors.borderSubtle, thickness = StudioBorders.hairline)

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCopyDescription,
                    shape = RoundedCornerShape(StudioRadius.pill),
                    border = BorderStroke(1.dp, copyAccent.copy(alpha = 0.5f)),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("viewer_copy_desc")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        tint = copyAccent,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.copyDescriptionFullBtn,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = copyAccent
                    )
                }

                Button(
                    onClick = onCopyAll,
                    shape = RoundedCornerShape(StudioRadius.pill),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = copyAccent,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("viewer_copy_all")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.copyAllBtn,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("viewer_close_button")
                ) {
                    Text(
                        text = strings.closeLabel,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textSecondary
                    )
                }
            }
        }
    }
}

