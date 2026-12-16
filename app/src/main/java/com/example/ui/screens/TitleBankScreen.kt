package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.TitleBankEntity
import com.example.data.local.entity.TitleComponentType
import com.example.data.local.entity.TitleUsageStatus
import com.example.data.repository.CreatorRepository
import com.example.ui.components.StudioBadge
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioEmptyState
import com.example.ui.components.StudioFilterChip
import com.example.ui.components.StudioSearchField
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.StudioBorders
import com.example.ui.theme.StudioRadius
import com.example.ui.theme.StudioSpacing
import com.example.ui.theme.StudioTheme
import com.example.ui.viewmodel.CreatorViewModel
import com.example.util.TitleDateFormatter

val platformsList = CreatorRepository.BUILT_IN_TITLE_PLATFORM_FILTERS

@Composable
fun TitleBankScreen(
    viewModel: CreatorViewModel,
    showAddDialogInitially: Boolean = false,
    onDismissAddDialog: () -> Unit = {}
) {
    val colors = StudioTheme.colors
    val context = LocalContext.current
    val allTitles by viewModel.allTitles.collectAsState()
    val customPlatforms by viewModel.allCustomPlatforms.collectAsState()
    val pendingFilter by viewModel.pendingFilterRequest.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedPlatform by remember { mutableStateOf("All") }
    var selectedUsageFilter by remember { mutableStateOf<TitleUsageStatus?>(null) }

    var itemToEdit by remember { mutableStateOf<TitleBankEntity?>(null) }
    var isAdding by remember { mutableStateOf(showAddDialogInitially) }
    var itemToDelete by remember { mutableStateOf<TitleBankEntity?>(null) }
    var itemToConfirmUse by remember { mutableStateOf<TitleBankEntity?>(null) }
    var itemToConfirmUndo by remember { mutableStateOf<TitleBankEntity?>(null) }
    var showManagePlatformsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(showAddDialogInitially) {
        if (showAddDialogInitially) isAdding = true
    }

    LaunchedEffect(pendingFilter) {
        val req = pendingFilter
        if (req != null && req.route == "titles") {
            req.platform?.let { selectedPlatform = it }
            req.titleUsageFilter?.let { selectedUsageFilter = it }
            viewModel.clearFilterRequest()
        }
    }

    val dynamicPlatformFilters = remember(allTitles, customPlatforms) {
        val extras = (customPlatforms.map { it.name } + allTitles.map { it.platform })
            .map { it.trim() }
            .filter { name ->
                name.isNotBlank() &&
                    platformsList.none { it.equals(name, ignoreCase = true) }
            }
            .distinctBy { it.lowercase() }
        platformsList + extras
    }

    // Apply platform + search first so usage chip counts accurately reflect visible scope
    val platformAndSearchFiltered = remember(allTitles, selectedPlatform, searchQuery) {
        allTitles.filter { item ->
            val matchesPlatform = if (selectedPlatform == "All") {
                true
            } else {
                item.platform.equals(selectedPlatform, ignoreCase = true)
            }
            val matchesSearch = if (searchQuery.isBlank()) {
                true
            } else {
                item.videoTitle.contains(searchQuery, ignoreCase = true) ||
                    item.description.contains(searchQuery, ignoreCase = true) ||
                    item.hashtags.contains(searchQuery, ignoreCase = true) ||
                    item.seoTags.contains(searchQuery, ignoreCase = true)
            }
            matchesPlatform && matchesSearch
        }
    }

    val filteredList = remember(platformAndSearchFiltered, selectedUsageFilter) {
        val usageFilter = selectedUsageFilter
        if (usageFilter == null) {
            platformAndSearchFiltered
        } else {
            platformAndSearchFiltered.filter { it.usageStatus == usageFilter }
        }
    }

    // Summary counts across all saved title packages
    val totalCount = allTitles.size
    val unusedTotal = remember(allTitles) { allTitles.count { it.usageStatus == TitleUsageStatus.UNUSED } }
    val partialTotal = remember(allTitles) { allTitles.count { it.usageStatus == TitleUsageStatus.PARTIALLY_USED } }
    val usedTotal = remember(allTitles) { allTitles.count { it.usageStatus == TitleUsageStatus.USED } }

    // Contextual usage chip counts matching active platform & search
    val scopeAllCount = platformAndSearchFiltered.size
    val scopeUnusedCount = remember(platformAndSearchFiltered) {
        platformAndSearchFiltered.count { it.usageStatus == TitleUsageStatus.UNUSED }
    }
    val scopePartialCount = remember(platformAndSearchFiltered) {
        platformAndSearchFiltered.count { it.usageStatus == TitleUsageStatus.PARTIALLY_USED }
    }
    val scopeUsedCount = remember(platformAndSearchFiltered) {
        platformAndSearchFiltered.count { it.usageStatus == TitleUsageStatus.USED }
    }

    fun copyToClipboard(label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "$label copied to clipboard!", Toast.LENGTH_SHORT).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("title_bank_screen")
    ) {
        StudioSearchField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = "Search titles, descriptions, hashtags...",
            modifier = Modifier.padding(horizontal = StudioSpacing.lg, vertical = StudioSpacing.sm)
        )

        // Title Bank Summary Cards Strip
        LazyRow(
            contentPadding = PaddingValues(horizontal = StudioSpacing.lg, vertical = StudioSpacing.xs),
            horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
            modifier = Modifier.testTag("title_summary_strip")
        ) {
            item {
                TitleSummaryMiniCard(
                    label = "Total Packages",
                    count = totalCount,
                    accent = colors.primary,
                    selected = selectedUsageFilter == null,
                    onClick = { selectedUsageFilter = null },
                    modifier = Modifier.testTag("summary_total_packages")
                )
            }
            item {
                TitleSummaryMiniCard(
                    label = "Unused",
                    count = unusedTotal,
                    accent = colors.cyan,
                    selected = selectedUsageFilter == TitleUsageStatus.UNUSED,
                    onClick = {
                        selectedUsageFilter =
                            if (selectedUsageFilter == TitleUsageStatus.UNUSED) null else TitleUsageStatus.UNUSED
                    },
                    modifier = Modifier.testTag("summary_unused_packages")
                )
            }
            item {
                TitleSummaryMiniCard(
                    label = "Partially Used",
                    count = partialTotal,
                    accent = colors.warning,
                    selected = selectedUsageFilter == TitleUsageStatus.PARTIALLY_USED,
                    onClick = {
                        selectedUsageFilter =
                            if (selectedUsageFilter == TitleUsageStatus.PARTIALLY_USED) null else TitleUsageStatus.PARTIALLY_USED
                    },
                    modifier = Modifier.testTag("summary_partial_packages")
                )
            }
            item {
                TitleSummaryMiniCard(
                    label = "Fully Used",
                    count = usedTotal,
                    accent = colors.success,
                    selected = selectedUsageFilter == TitleUsageStatus.USED,
                    onClick = {
                        selectedUsageFilter =
                            if (selectedUsageFilter == TitleUsageStatus.USED) null else TitleUsageStatus.USED
                    },
                    modifier = Modifier.testTag("summary_used_packages")
                )
            }
        }

        // Platform Filters + Manage Platforms Action
        LazyRow(
            contentPadding = PaddingValues(horizontal = StudioSpacing.lg, vertical = StudioSpacing.xs),
            horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(dynamicPlatformFilters, key = { "plat_$it" }) { platform ->
                StudioFilterChip(
                    selected = selectedPlatform.equals(platform, ignoreCase = true),
                    onClick = { selectedPlatform = platform },
                    label = platform,
                    selectedTint = colors.cyan
                )
            }
            item(key = "manage_platforms_chip") {
                OutlinedButton(
                    onClick = { showManagePlatformsDialog = true },
                    shape = RoundedCornerShape(StudioRadius.sm),
                    border = BorderStroke(StudioBorders.hairline, colors.primary.copy(alpha = 0.55f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 40.dp)
                        .testTag("manage_platforms_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Manage Platforms",
                        tint = colors.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Manage Platforms",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.primary
                    )
                }
            }
        }

        // Usage Status Filters with live counts
        LazyRow(
            contentPadding = PaddingValues(horizontal = StudioSpacing.lg, vertical = StudioSpacing.xs),
            horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
            modifier = Modifier.testTag("usage_filter_row")
        ) {
            item {
                StudioFilterChip(
                    selected = selectedUsageFilter == null,
                    onClick = { selectedUsageFilter = null },
                    label = "All ($scopeAllCount)",
                    selectedTint = colors.primary,
                    modifier = Modifier.testTag("usage_filter_all")
                )
            }
            item {
                StudioFilterChip(
                    selected = selectedUsageFilter == TitleUsageStatus.UNUSED,
                    onClick = { selectedUsageFilter = TitleUsageStatus.UNUSED },
                    label = "Unused ($scopeUnusedCount)",
                    selectedTint = colors.cyan,
                    modifier = Modifier.testTag("usage_filter_unused")
                )
            }
            item {
                StudioFilterChip(
                    selected = selectedUsageFilter == TitleUsageStatus.PARTIALLY_USED,
                    onClick = { selectedUsageFilter = TitleUsageStatus.PARTIALLY_USED },
                    label = "Partially Used ($scopePartialCount)",
                    selectedTint = colors.warning,
                    modifier = Modifier.testTag("usage_filter_partial")
                )
            }
            item {
                StudioFilterChip(
                    selected = selectedUsageFilter == TitleUsageStatus.USED,
                    onClick = { selectedUsageFilter = TitleUsageStatus.USED },
                    label = "Used ($scopeUsedCount)",
                    selectedTint = colors.success,
                    modifier = Modifier.testTag("usage_filter_used")
                )
            }
        }

        if (filteredList.isEmpty()) {
            StudioEmptyState(
                icon = Icons.Rounded.Title,
                title = "No saved titles or descriptions",
                subtitle = if (allTitles.isEmpty()) {
                    "Store viral title variations, SEO keywords, hashtags, and descriptions in one place."
                } else {
                    "No title packages match the selected platform, usage status, or search filter."
                },
                actionLabel = if (allTitles.isEmpty()) "Add Title Package" else "Reset Filters",
                onActionClick = {
                    if (allTitles.isEmpty()) {
                        isAdding = true
                    } else {
                        searchQuery = ""
                        selectedPlatform = "All"
                        selectedUsageFilter = null
                    }
                }
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(StudioSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(StudioSpacing.md)
            ) {
                items(filteredList, key = { it.id }) { item ->
                    TitleBankCardItem(
                        item = item,
                        onEdit = { itemToEdit = item },
                        onDelete = { itemToDelete = item },
                        onRequestUseTitle = { itemToConfirmUse = item },
                        onRequestUndoUsage = { itemToConfirmUndo = item },
                        onToggleComponent = { component, used ->
                            viewModel.toggleTitleComponentUsed(item, component, used)
                        },
                        onCopyTitle = { copyToClipboard("Title", item.videoTitle) },
                        onCopyDescription = { copyToClipboard("Description", item.description) },
                        onCopyHashtags = { copyToClipboard("Hashtags", item.hashtags) },
                        onCopyTags = { copyToClipboard("SEO Tags", item.seoTags) },
                        onCopyAll = {
                            val fullPackage = """
                                Title: ${item.videoTitle}
                                
                                Description:
                                ${item.description}
                                
                                Hashtags: ${item.hashtags}
                                SEO Tags: ${item.seoTags}
                            """.trimIndent()
                            copyToClipboard("Full Package", fullPackage)
                        }
                    )
                }
            }
        }
    }

    if (isAdding || itemToEdit != null) {
        val current = itemToEdit
        TitleBankEditDialog(
            item = current,
            customPlatforms = customPlatforms,
            onDismiss = {
                isAdding = false
                itemToEdit = null
                onDismissAddDialog()
            },
            onSave = { toSave ->
                viewModel.saveTitle(toSave)
                isAdding = false
                itemToEdit = null
                onDismissAddDialog()
            }
        )
    }

    if (showManagePlatformsDialog) {
        ManagePlatformsDialog(
            customPlatforms = customPlatforms,
            allTitles = allTitles,
            onAddPlatform = { name, onResult ->
                viewModel.addCustomPlatform(name, onResult)
            },
            onRenamePlatform = { platform, newName, updateTitles, onResult ->
                viewModel.renameCustomPlatform(platform, newName, updateTitles, onResult)
                if (selectedPlatform.equals(platform.name, ignoreCase = true) && updateTitles) {
                    selectedPlatform = newName.trim()
                }
            },
            onDeletePlatform = { platform, reassignTarget ->
                viewModel.deleteCustomPlatform(platform, reassignTarget) {
                    if (selectedPlatform.equals(platform.name, ignoreCase = true) && !reassignTarget.isNullOrBlank()) {
                        selectedPlatform = reassignTarget
                    }
                }
            },
            onDismiss = { showManagePlatformsDialog = false }
        )
    }

    itemToConfirmUse?.let { item ->
        UseTitleConfirmDialog(
            item = item,
            onConfirm = {
                viewModel.markFullTitlePackageUsed(item)
                itemToConfirmUse = null
            },
            onDismiss = { itemToConfirmUse = null }
        )
    }

    itemToConfirmUndo?.let { item ->
        UndoUsageConfirmDialog(
            item = item,
            onConfirm = {
                viewModel.undoAllTitleUsage(item)
                itemToConfirmUndo = null
            },
            onDismiss = { itemToConfirmUndo = null }
        )
    }

    itemToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            containerColor = colors.surfaceElevated,
            title = { Text("Delete Title Package", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete '${item.videoTitle}'?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteTitle(item)
                        itemToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.error),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { itemToDelete = null },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun TitleSummaryMiniCard(
    label: String,
    count: Int,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = StudioTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(StudioRadius.md),
        color = if (selected) accent.copy(alpha = 0.14f) else colors.surfaceCard,
        border = BorderStroke(
            width = if (selected) StudioBorders.medium else StudioBorders.hairline,
            color = if (selected) accent.copy(alpha = 0.7f) else colors.border
        ),
        modifier = modifier.defaultMinSize(minWidth = 104.dp, minHeight = 48.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = count.toString(),
                fontFamily = JetBrainsMonoFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TitleBankCardItem(
    item: TitleBankEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onRequestUseTitle: () -> Unit,
    onRequestUndoUsage: () -> Unit,
    onToggleComponent: (TitleComponentType, Boolean) -> Unit,
    onCopyTitle: () -> Unit,
    onCopyDescription: () -> Unit,
    onCopyHashtags: () -> Unit,
    onCopyTags: () -> Unit,
    onCopyAll: () -> Unit
) {
    val colors = StudioTheme.colors
    var showComponentTracker by remember(item.id) { mutableStateOf(false) }

    val usageStatus = item.usageStatus
    val usageBadgeColor = when (usageStatus) {
        TitleUsageStatus.USED -> colors.success
        TitleUsageStatus.PARTIALLY_USED -> colors.warning
        TitleUsageStatus.UNUSED -> colors.textSecondary
    }
    val savedDateText = remember(item.createdAt) {
        TitleDateFormatter.formatSavedDateTime(item.createdAt)
    }

    StudioCard(
        onClick = onEdit,
        modifier = Modifier.testTag("title_card_${item.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StudioBadge(text = item.platform, color = colors.primary)
                StudioBadge(
                    text = item.status,
                    color = if (item.status.equals("Ready", true)) colors.cyan else colors.secondary
                )
                StudioBadge(
                    text = when (usageStatus) {
                        TitleUsageStatus.USED -> "Used (4/4)"
                        TitleUsageStatus.PARTIALLY_USED -> "Partially Used (${item.usedComponentCount}/4)"
                        TitleUsageStatus.UNUSED -> "Unused"
                    },
                    color = usageBadgeColor,
                    leadingIcon = if (usageStatus == TitleUsageStatus.USED) Icons.Rounded.CheckCircle else null,
                    modifier = Modifier.testTag("usage_badge_${item.id}")
                )
            }

            Row {
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onDelete) {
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
            text = item.videoTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
        )

        Spacer(modifier = Modifier.height(4.dp))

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
                text = "Saved: $savedDateText",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted
            )
        }

        if (item.alternativeTitles.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Alt: ${item.alternativeTitles.replace("\n", " • ")}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.cyan,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (item.description.isNotBlank()) {
            Spacer(modifier = Modifier.height(StudioSpacing.sm))
            Surface(
                shape = RoundedCornerShape(StudioRadius.sm),
                color = colors.surfaceInput,
                border = BorderStroke(StudioBorders.hairline, colors.borderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        if (item.hashtags.isNotBlank()) {
            Spacer(modifier = Modifier.height(StudioSpacing.sm))
            Text(
                text = item.hashtags,
                style = MaterialTheme.typography.bodySmall,
                color = colors.violet,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (item.seoTags.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tag,
                    contentDescription = null,
                    tint = colors.textMuted,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = item.seoTags,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(StudioSpacing.md))

        // Existing Copy Actions Row (Preserved Intact)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                OutlinedButton(
                    onClick = onCopyTitle,
                    shape = RoundedCornerShape(StudioRadius.sm),
                    border = BorderStroke(StudioBorders.hairline, colors.border),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Title", fontSize = 11.sp)
                }
            }
            item {
                OutlinedButton(
                    onClick = onCopyDescription,
                    shape = RoundedCornerShape(StudioRadius.sm),
                    border = BorderStroke(StudioBorders.hairline, colors.border),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Desc", fontSize = 11.sp)
                }
            }
            item {
                OutlinedButton(
                    onClick = onCopyHashtags,
                    shape = RoundedCornerShape(StudioRadius.sm),
                    border = BorderStroke(StudioBorders.hairline, colors.border),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hashtags", fontSize = 11.sp)
                }
            }
            if (item.seoTags.isNotBlank()) {
                item {
                    OutlinedButton(
                        onClick = onCopyTags,
                        shape = RoundedCornerShape(StudioRadius.sm),
                        border = BorderStroke(StudioBorders.hairline, colors.border),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tags", fontSize = 11.sp)
                    }
                }
            }
            item {
                Button(
                    onClick = onCopyAll,
                    shape = RoundedCornerShape(StudioRadius.sm),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copy All", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(StudioSpacing.sm))
        HorizontalDivider(color = colors.borderSubtle, thickness = StudioBorders.hairline)
        Spacer(modifier = Modifier.height(StudioSpacing.sm))

        // Prominent Usage Action + Individual Component Tracking Drawer
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!item.isFullyUsed) {
                Button(
                    onClick = onRequestUseTitle,
                    shape = RoundedCornerShape(StudioRadius.sm),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.success),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("use_title_button_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DoneAll,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Use Title",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                OutlinedButton(
                    onClick = onRequestUndoUsage,
                    shape = RoundedCornerShape(StudioRadius.sm),
                    border = BorderStroke(StudioBorders.hairline, colors.warning.copy(alpha = 0.6f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("undo_usage_button_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = null,
                        tint = colors.warning,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Undo Usage",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.warning
                    )
                }
            }

            TextButton(
                onClick = { showComponentTracker = !showComponentTracker },
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("toggle_components_${item.id}")
            ) {
                Text(
                    text = "Track Parts (${item.usedComponentCount}/4)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.primary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = if (showComponentTracker) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (showComponentTracker) "Hide individual tracking" else "Show individual tracking",
                    tint = colors.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Historical or completed usage date summary
        if (item.isFullyUsed && item.completedUsedAt != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Completed Used: ${TitleDateFormatter.formatUsageDateTime(item.completedUsedAt)}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.success,
                fontWeight = FontWeight.Medium
            )
        } else if (usageStatus == TitleUsageStatus.UNUSED && item.latestHistoricalUsageAt != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = colors.textMuted,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "Previous usage history: ${TitleDateFormatter.formatUsageDateTime(item.latestHistoricalUsageAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textMuted
                )
            }
        }

        AnimatedVisibility(visible = showComponentTracker) {
            Surface(
                shape = RoundedCornerShape(StudioRadius.md),
                color = colors.surfaceInput,
                border = BorderStroke(StudioBorders.hairline, colors.borderSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StudioSpacing.sm)
                    .testTag("component_tracker_panel_${item.id}")
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Individual Component Usage",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )

                    ComponentUsageToggleRow(
                        label = "Title Used",
                        checked = item.isTitleUsed,
                        timestamp = item.titleUsedAt,
                        onCheckedChange = { onToggleComponent(TitleComponentType.TITLE, it) },
                        modifier = Modifier.testTag("comp_title_${item.id}")
                    )
                    ComponentUsageToggleRow(
                        label = "Description Used",
                        checked = item.isDescriptionUsed,
                        timestamp = item.descriptionUsedAt,
                        onCheckedChange = { onToggleComponent(TitleComponentType.DESCRIPTION, it) },
                        modifier = Modifier.testTag("comp_desc_${item.id}")
                    )
                    ComponentUsageToggleRow(
                        label = "Hashtags Used",
                        checked = item.isHashtagsUsed,
                        timestamp = item.hashtagsUsedAt,
                        onCheckedChange = { onToggleComponent(TitleComponentType.HASHTAGS, it) },
                        modifier = Modifier.testTag("comp_hashtags_${item.id}")
                    )
                    ComponentUsageToggleRow(
                        label = "SEO Tags Used",
                        checked = item.isSeoTagsUsed,
                        timestamp = item.seoTagsUsedAt,
                        onCheckedChange = { onToggleComponent(TitleComponentType.SEO_TAGS, it) },
                        modifier = Modifier.testTag("comp_seotags_${item.id}")
                    )

                    if (item.usedComponentCount in 1..3) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onRequestUseTitle,
                                shape = RoundedCornerShape(StudioRadius.sm),
                                border = BorderStroke(StudioBorders.hairline, colors.success.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp)
                            ) {
                                Text("Mark All as Used", fontSize = 11.sp, color = colors.success)
                            }
                            OutlinedButton(
                                onClick = onRequestUndoUsage,
                                shape = RoundedCornerShape(StudioRadius.sm),
                                border = BorderStroke(StudioBorders.hairline, colors.warning.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp)
                            ) {
                                Text("Reset Unused", fontSize = 11.sp, color = colors.warning)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ComponentUsageToggleRow(
    label: String,
    checked: Boolean,
    timestamp: Long?,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = StudioTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(
                    checkedColor = colors.success,
                    uncheckedColor = colors.textMuted
                )
            )
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (checked) FontWeight.Bold else FontWeight.Medium,
                    color = if (checked) colors.textPrimary else colors.textSecondary
                )
                if (timestamp != null && timestamp > 0L) {
                    Text(
                        text = if (checked) {
                            "Used: ${TitleDateFormatter.formatUsageDateTime(timestamp)}"
                        } else {
                            "Last used: ${TitleDateFormatter.formatUsageDateTime(timestamp)}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = if (checked) colors.success else colors.textMuted
                    )
                }
            }
        }
    }
}
