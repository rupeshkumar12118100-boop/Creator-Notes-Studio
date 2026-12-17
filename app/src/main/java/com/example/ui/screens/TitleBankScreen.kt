package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.rounded.MenuBook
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
import androidx.compose.material.icons.rounded.Visibility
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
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
    val strings = StudioTheme.strings
    val context = LocalContext.current
    val allTitles by viewModel.allTitles.collectAsState()
    val customPlatforms by viewModel.allCustomPlatforms.collectAsState()
    val pendingFilter by viewModel.pendingFilterRequest.collectAsState()
    val isTopCollapsed by viewModel.titleBankTopCollapsed.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedPlatform by remember { mutableStateOf("All") }
    var selectedUsageFilter by remember { mutableStateOf<TitleUsageStatus?>(null) }
    var expandedDescriptionIds by remember { mutableStateOf<Set<Long>>(emptySet()) }

    var itemToEdit by remember { mutableStateOf<TitleBankEntity?>(null) }
    var isAdding by remember { mutableStateOf(showAddDialogInitially) }
    var itemToDelete by remember { mutableStateOf<TitleBankEntity?>(null) }
    var itemToConfirmUse by remember { mutableStateOf<TitleBankEntity?>(null) }
    var itemToConfirmUndo by remember { mutableStateOf<TitleBankEntity?>(null) }
    var itemForFullViewer by remember { mutableStateOf<TitleBankEntity?>(null) }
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

    // Exact filter order:
    // 1. All, 2. BharatTube, 3. AtoPlay, 4. Soraivy, 5. Bideo
    // Followed by user-created custom platforms in creation order, then Customize,
    // and any legacy/retained record platforms (such as YouTube) if present in saved titles.
    val userCustomPlatformNames = remember(customPlatforms) {
        customPlatforms
            .map { it.name.trim() }
            .filter { name ->
                name.isNotBlank() &&
                    platformsList.none { it.equals(name, ignoreCase = true) } &&
                    !name.equals("Customize", ignoreCase = true)
            }
            .distinctBy { it.lowercase() }
    }

    val legacyOrRetainedPlatforms = remember(allTitles, userCustomPlatformNames) {
        allTitles
            .map { it.platform.trim() }
            .filter { name ->
                name.isNotBlank() &&
                    platformsList.none { it.equals(name, ignoreCase = true) } &&
                    userCustomPlatformNames.none { it.equals(name, ignoreCase = true) } &&
                    !name.equals("Customize", ignoreCase = true)
            }
            .distinctBy { it.lowercase() }
    }

    val orderedPlatformsBeforeCustomize = remember(userCustomPlatformNames) {
        platformsList + userCustomPlatformNames
    }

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

    val totalCount = allTitles.size
    val unusedTotal = remember(allTitles) { allTitles.count { it.usageStatus == TitleUsageStatus.UNUSED } }
    val partialTotal = remember(allTitles) { allTitles.count { it.usageStatus == TitleUsageStatus.PARTIALLY_USED } }
    val usedTotal = remember(allTitles) { allTitles.count { it.usageStatus == TitleUsageStatus.USED } }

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
        Toast.makeText(context, "$label ${strings.copiedToastSuffix}", Toast.LENGTH_SHORT).show()
    }

    fun buildFullPackageText(item: TitleBankEntity): String = """
        ${strings.clipLabelTitle}: ${item.videoTitle}
        
        ${strings.clipLabelDescription}:
        ${item.description}
        
        ${strings.clipLabelHashtags}: ${item.hashtags}
        ${strings.clipLabelSeoTags}: ${item.seoTags}
    """.trimIndent()

    val activePlatformDisplay = if (selectedPlatform == "All") strings.allLabel else selectedPlatform
    val hasActiveFilter = searchQuery.isNotBlank() ||
        selectedPlatform != "All" ||
        selectedUsageFilter != null

    val headerSwipeModifier = Modifier.pointerInput(isTopCollapsed) {
        var accumulatedDrag = 0f
        detectVerticalDragGestures(
            onDragStart = { accumulatedDrag = 0f },
            onVerticalDrag = { _, dragAmount ->
                accumulatedDrag += dragAmount
                if (accumulatedDrag < -28f && !isTopCollapsed) {
                    viewModel.setTitleBankTopCollapsed(true)
                    accumulatedDrag = 0f
                } else if (accumulatedDrag > 28f && isTopCollapsed) {
                    viewModel.setTitleBankTopCollapsed(false)
                    accumulatedDrag = 0f
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("title_bank_screen")
    ) {
        // Persistent Compact Control Strip to collapse / expand top Search + Summary + Filters
        Surface(
            color = colors.surface,
            modifier = Modifier
                .fillMaxWidth()
                .then(headerSwipeModifier)
                .testTag("title_bank_collapse_bar")
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable { viewModel.toggleTitleBankTopCollapsed() }
                        .padding(horizontal = StudioSpacing.lg, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = strings.collapsedFilterSummary(filteredList.size, activePlatformDisplay),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (hasActiveFilter) {
                            selectedUsageFilter?.let { status ->
                                StudioBadge(
                                    text = strings.titleUsageLabel(status),
                                    color = colors.primary
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .clickable { viewModel.toggleTitleBankTopCollapsed() }
                            .semantics {
                                contentDescription = if (isTopCollapsed) {
                                    strings.expandFiltersDesc
                                } else {
                                    strings.collapseFiltersDesc
                                }
                            }
                            .padding(horizontal = 6.dp)
                            .testTag("title_bank_collapse_toggle")
                    ) {
                        Text(
                            text = if (isTopCollapsed) strings.expandFiltersLabel else strings.collapseFiltersLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.primary
                        )
                        Icon(
                            imageVector = if (isTopCollapsed) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
                            contentDescription = if (isTopCollapsed) {
                                strings.expandFiltersDesc
                            } else {
                                strings.collapseFiltersDesc
                            },
                            tint = colors.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                HorizontalDivider(color = colors.borderSubtle, thickness = StudioBorders.hairline)
            }
        }

        AnimatedVisibility(
            visible = !isTopCollapsed,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(headerSwipeModifier)
                    .testTag("title_bank_top_panel")
            ) {
                StudioSearchField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = strings.titlesSearchPlaceholder,
                    modifier = Modifier.padding(horizontal = StudioSpacing.lg, vertical = StudioSpacing.xs)
                )

                // Title Bank Summary Cards Strip
                LazyRow(
                    contentPadding = PaddingValues(horizontal = StudioSpacing.lg, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
                    modifier = Modifier.testTag("title_summary_strip")
                ) {
                    item {
                        TitleSummaryMiniCard(
                            label = strings.summaryTotalPackages,
                            count = totalCount,
                            accent = colors.primary,
                            selected = selectedUsageFilter == null,
                            onClick = { selectedUsageFilter = null },
                            modifier = Modifier.testTag("summary_total_packages")
                        )
                    }
                    item {
                        TitleSummaryMiniCard(
                            label = strings.summaryUnused,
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
                            label = strings.summaryPartiallyUsed,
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
                            label = strings.summaryFullyUsed,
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

                // Exact Platform Filter Order: All -> BharatTube -> AtoPlay -> Soraivy -> Bideo -> [Custom...] -> Customize
                LazyRow(
                    contentPadding = PaddingValues(horizontal = StudioSpacing.lg, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.testTag("platform_filter_row")
                ) {
                    items(orderedPlatformsBeforeCustomize, key = { "plat_$it" }) { platform ->
                        StudioFilterChip(
                            selected = selectedPlatform.equals(platform, ignoreCase = true),
                            onClick = { selectedPlatform = platform },
                            label = if (platform == "All") strings.allLabel else platform,
                            selectedTint = colors.primary,
                            modifier = Modifier.testTag("platform_chip_$platform")
                        )
                    }
                    item(key = "customize_platforms_chip") {
                        OutlinedButton(
                            onClick = { showManagePlatformsDialog = true },
                            shape = RoundedCornerShape(StudioRadius.sm),
                            border = BorderStroke(StudioBorders.hairline, colors.primary.copy(alpha = 0.55f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("customize_platforms_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = strings.customizePlatformsDesc,
                                tint = colors.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.customizeChipLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.primary,
                                maxLines = 1
                            )
                        }
                    }
                    items(legacyOrRetainedPlatforms, key = { "legacy_plat_$it" }) { platform ->
                        StudioFilterChip(
                            selected = selectedPlatform.equals(platform, ignoreCase = true),
                            onClick = { selectedPlatform = platform },
                            label = platform,
                            selectedTint = colors.violet,
                            modifier = Modifier.testTag("platform_chip_$platform")
                        )
                    }
                }

                // Usage Status Filters with live counts
                LazyRow(
                    contentPadding = PaddingValues(horizontal = StudioSpacing.lg, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
                    modifier = Modifier.testTag("usage_filter_row")
                ) {
                    item {
                        StudioFilterChip(
                            selected = selectedUsageFilter == null,
                            onClick = { selectedUsageFilter = null },
                            label = strings.allCountLabel(scopeAllCount),
                            selectedTint = colors.primary,
                            modifier = Modifier.testTag("usage_filter_all")
                        )
                    }
                    item {
                        StudioFilterChip(
                            selected = selectedUsageFilter == TitleUsageStatus.UNUSED,
                            onClick = { selectedUsageFilter = TitleUsageStatus.UNUSED },
                            label = strings.unusedCountLabel(scopeUnusedCount),
                            selectedTint = colors.cyan,
                            modifier = Modifier.testTag("usage_filter_unused")
                        )
                    }
                    item {
                        StudioFilterChip(
                            selected = selectedUsageFilter == TitleUsageStatus.PARTIALLY_USED,
                            onClick = { selectedUsageFilter = TitleUsageStatus.PARTIALLY_USED },
                            label = strings.partialCountLabel(scopePartialCount),
                            selectedTint = colors.warning,
                            modifier = Modifier.testTag("usage_filter_partial")
                        )
                    }
                    item {
                        StudioFilterChip(
                            selected = selectedUsageFilter == TitleUsageStatus.USED,
                            onClick = { selectedUsageFilter = TitleUsageStatus.USED },
                            label = strings.usedCountLabel(scopeUsedCount),
                            selectedTint = colors.success,
                            modifier = Modifier.testTag("usage_filter_used")
                        )
                    }
                }
            }
        }

        if (filteredList.isEmpty()) {
            StudioEmptyState(
                icon = Icons.Rounded.Title,
                title = strings.noTitlesTitle,
                subtitle = if (allTitles.isEmpty()) {
                    strings.noTitlesEmptyDbSubtitle
                } else {
                    strings.noTitlesFilteredSubtitle
                },
                actionLabel = if (allTitles.isEmpty()) strings.addTitlePackageAction else strings.resetFiltersAction,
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
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("title_bank_list"),
                contentPadding = PaddingValues(
                    start = StudioSpacing.lg,
                    end = StudioSpacing.lg,
                    top = StudioSpacing.sm,
                    bottom = 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredList, key = { it.id }) { item ->
                    val isDescExpanded = expandedDescriptionIds.contains(item.id)
                    TitleBankCardItem(
                        item = item,
                        isDescriptionExpanded = isDescExpanded,
                        onToggleDescriptionExpand = {
                            expandedDescriptionIds = if (isDescExpanded) {
                                expandedDescriptionIds - item.id
                            } else {
                                expandedDescriptionIds + item.id
                            }
                        },
                        onOpenFullViewer = { itemForFullViewer = item },
                        onEdit = { itemToEdit = item },
                        onDelete = { itemToDelete = item },
                        onRequestUseTitle = { itemToConfirmUse = item },
                        onRequestUndoUsage = { itemToConfirmUndo = item },
                        onToggleComponent = { component, used ->
                            viewModel.toggleTitleComponentUsed(item, component, used)
                        },
                        onCopyTitle = { copyToClipboard(strings.clipLabelTitle, item.videoTitle) },
                        onCopyDescription = { copyToClipboard(strings.clipLabelDescription, item.description) },
                        onCopyHashtags = { copyToClipboard(strings.clipLabelHashtags, item.hashtags) },
                        onCopyTags = { copyToClipboard(strings.clipLabelSeoTags, item.seoTags) },
                        onCopyAll = {
                            copyToClipboard(strings.clipLabelFullPackage, buildFullPackageText(item))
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
            title = { Text(strings.deleteTitlePackageTitle, fontWeight = FontWeight.Bold) },
            text = { Text(strings.deleteConfirmMessage(item.videoTitle)) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteTitle(item)
                        itemToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.error),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { itemToDelete = null },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(strings.cancel)
                }
            }
        )
    }

    itemForFullViewer?.let { item ->
        FullTitleDescriptionViewerSheet(
            item = item,
            onCopyDescription = { copyToClipboard(strings.clipLabelDescription, item.description) },
            onCopyAll = { copyToClipboard(strings.clipLabelFullPackage, buildFullPackageText(item)) },
            onDismiss = { itemForFullViewer = null }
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
        modifier = modifier.defaultMinSize(minWidth = 84.dp, minHeight = 48.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = count.toString(),
                fontFamily = JetBrainsMonoFamily,
                fontSize = 16.sp,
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
    isDescriptionExpanded: Boolean,
    onToggleDescriptionExpand: () -> Unit,
    onOpenFullViewer: () -> Unit,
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
    val strings = StudioTheme.strings
    var showComponentTracker by remember(item.id) { mutableStateOf(false) }
    var hasDescriptionOverflow by remember(item.id, item.description) { mutableStateOf(false) }

    val isLongDescription = remember(item.description) {
        item.description.length > 140 || item.description.count { it == '\n' } >= 3
    }
    val showDescriptionControls = hasDescriptionOverflow || isLongDescription || isDescriptionExpanded

    val usageStatus = item.usageStatus
    val usageBadgeColor = when (usageStatus) {
        TitleUsageStatus.USED -> colors.success
        TitleUsageStatus.PARTIALLY_USED -> colors.warning
        TitleUsageStatus.UNUSED -> colors.textSecondary
    }
    val savedDateText = remember(item.createdAt, strings.language) {
        TitleDateFormatter.formatSavedDateTime(item.createdAt, strings.language)
    }

    // Semantic accents aligned with light & dark Studio themes
    val platformBadgeColor = if (colors.isDark) colors.violet else Color(0xFF7C3AED)
    val statusBadgeColor = if (item.status.equals("Ready", true)) {
        if (colors.isDark) colors.secondary else Color(0xFF2563EB)
    } else {
        colors.textSecondary
    }
    val descriptionBg = if (colors.isDark) colors.surface else Color(0xFFFDFDFF)
    val descriptionBorder = if (colors.isDark) colors.border else Color(0xFFCBD5E1)
    val descriptionTextColor = if (colors.isDark) colors.textSecondary else Color(0xFF334155)
    val hashtagColor = if (colors.isDark) Color(0xFFF472B6) else Color(0xFFDB2777)
    val copyAccent = if (colors.isDark) colors.violet else Color(0xFF6D28D9)
    val copyButtonBg = if (colors.isDark) colors.surfaceElevated else Color.White
    val copyButtonBorder = if (colors.isDark) colors.border else Color(0xFFD8D5F5)

    StudioCard(
        onClick = onEdit,
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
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
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                StudioBadge(text = item.platform, color = platformBadgeColor)
                StudioBadge(text = strings.statusBadgeLabel(item.status), color = statusBadgeColor)
                StudioBadge(
                    text = strings.titleUsageBadge(usageStatus, item.usedComponentCount),
                    color = usageBadgeColor,
                    leadingIcon = if (usageStatus == TitleUsageStatus.USED) Icons.Rounded.CheckCircle else null,
                    modifier = Modifier.testTag("usage_badge_${item.id}")
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onOpenFullViewer,
                    modifier = Modifier.testTag("open_viewer_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Visibility,
                        contentDescription = strings.viewFullPackageDesc,
                        tint = colors.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("edit_title_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = strings.edit,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_title_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = strings.delete,
                        tint = colors.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Bold Prominent Video Title (700 weight system font for crisp English, Hindi Devanagari & emoji rendering)
        Text(
            text = item.videoTitle,
            fontFamily = FontFamily.Default,
            fontSize = 17.5.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.15).sp,
            color = colors.textPrimary,
            modifier = Modifier.testTag("title_card_heading_${item.id}")
        )

        Spacer(modifier = Modifier.height(3.dp))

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
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = "${strings.altPrefixLabel} ${item.alternativeTitles.replace("\n", " • ")}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.cyan,
                fontWeight = FontWeight.Medium,
                maxLines = if (isDescriptionExpanded) Int.MAX_VALUE else 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Compact 3-4 line Description Preview Box (never truncates saved data; supports inline toggle & full viewer)
        if (item.description.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = descriptionBg,
                border = BorderStroke(1.dp, descriptionBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize()
                    .testTag("title_description_box_${item.id}")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = item.description,
                            fontFamily = FontFamily.Default,
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Normal,
                            color = descriptionTextColor,
                            maxLines = if (isDescriptionExpanded) Int.MAX_VALUE else 4,
                            overflow = TextOverflow.Ellipsis,
                            onTextLayout = { result ->
                                if (!isDescriptionExpanded) {
                                    hasDescriptionOverflow = result.hasVisualOverflow
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                        if (!isDescriptionExpanded && showDescriptionControls) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .height(16.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                descriptionBg.copy(alpha = 0.86f)
                                            )
                                        )
                                    )
                            )
                        }
                    }

                    if (showDescriptionControls) {
                        HorizontalDivider(
                            color = descriptionBorder.copy(alpha = 0.65f),
                            thickness = 0.5.dp
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = onToggleDescriptionExpand,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("toggle_desc_expand_${item.id}")
                            ) {
                                Icon(
                                    imageVector = if (isDescriptionExpanded) {
                                        Icons.Rounded.ExpandLess
                                    } else {
                                        Icons.Rounded.ExpandMore
                                    },
                                    contentDescription = null,
                                    tint = colors.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isDescriptionExpanded) strings.showLessLabel else strings.showMoreLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.primary
                                )
                            }

                            TextButton(
                                onClick = onOpenFullViewer,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("read_full_desc_${item.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = copyAccent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = strings.readFullDescriptionLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = copyAccent
                                )
                            }
                        }
                    }
                }
            }
        }

        if (item.hashtags.isNotBlank()) {
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = item.hashtags,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = hashtagColor,
                fontWeight = FontWeight.SemiBold,
                maxLines = if (isDescriptionExpanded) Int.MAX_VALUE else 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("title_hashtags_${item.id}")
            )
        }

        if (item.seoTags.isNotBlank()) {
            Spacer(modifier = Modifier.height(5.dp))
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tag,
                    contentDescription = null,
                    tint = colors.textMuted,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(13.dp)
                )
                Text(
                    text = item.seoTags,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                    maxLines = if (isDescriptionExpanded) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("title_seotags_${item.id}")
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Compact Pill Copy Buttons Row (Title, Desc, Hashtags, Tags if present, Copy All)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            OutlinedButton(
                onClick = onCopyTitle,
                shape = RoundedCornerShape(StudioRadius.pill),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = copyButtonBg,
                    contentColor = copyAccent
                ),
                border = BorderStroke(1.dp, copyButtonBorder),
                contentPadding = PaddingValues(horizontal = 11.dp, vertical = 4.dp),
                modifier = Modifier.testTag("copy_title_${item.id}")
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(13.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(strings.titleCopyBtn, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
            }

            OutlinedButton(
                onClick = onCopyDescription,
                shape = RoundedCornerShape(StudioRadius.pill),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = copyButtonBg,
                    contentColor = copyAccent
                ),
                border = BorderStroke(1.dp, copyButtonBorder),
                contentPadding = PaddingValues(horizontal = 11.dp, vertical = 4.dp),
                modifier = Modifier.testTag("copy_desc_${item.id}")
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(13.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(strings.descCopyBtn, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
            }

            OutlinedButton(
                onClick = onCopyHashtags,
                shape = RoundedCornerShape(StudioRadius.pill),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = copyButtonBg,
                    contentColor = copyAccent
                ),
                border = BorderStroke(1.dp, copyButtonBorder),
                contentPadding = PaddingValues(horizontal = 11.dp, vertical = 4.dp),
                modifier = Modifier.testTag("copy_hashtags_${item.id}")
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(13.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(strings.hashtagsCopyBtn, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
            }

            if (item.seoTags.isNotBlank()) {
                OutlinedButton(
                    onClick = onCopyTags,
                    shape = RoundedCornerShape(StudioRadius.pill),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = copyButtonBg,
                        contentColor = copyAccent
                    ),
                    border = BorderStroke(1.dp, copyButtonBorder),
                    contentPadding = PaddingValues(horizontal = 11.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("copy_tags_${item.id}")
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.tagsCopyBtn, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Button(
                onClick = onCopyAll,
                shape = RoundedCornerShape(StudioRadius.pill),
                colors = ButtonDefaults.buttonColors(
                    containerColor = copyAccent,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier.testTag("copy_all_${item.id}")
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(13.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(strings.copyAllBtn, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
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
                        text = strings.useTitleBtn,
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
                        text = strings.undoUsageBtn,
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
                    text = strings.trackPartsLabel(item.usedComponentCount),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.primary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = if (showComponentTracker) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (showComponentTracker) {
                        strings.hideIndividualTrackingDesc
                    } else {
                        strings.showIndividualTrackingDesc
                    },
                    tint = colors.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        if (item.isFullyUsed && item.completedUsedAt != null) {
            Spacer(modifier = Modifier.height(4.dp))
            val completedStr = remember(item.completedUsedAt, strings.language) {
                TitleDateFormatter.formatUsageDateTime(item.completedUsedAt, strings.language)
            }
            Text(
                text = strings.completedUsedDateLabel(completedStr),
                style = MaterialTheme.typography.labelSmall,
                color = colors.success,
                fontWeight = FontWeight.Medium
            )
        } else if (usageStatus == TitleUsageStatus.UNUSED && item.latestHistoricalUsageAt != null) {
            Spacer(modifier = Modifier.height(4.dp))
            val historyStr = remember(item.latestHistoricalUsageAt, strings.language) {
                TitleDateFormatter.formatUsageDateTime(item.latestHistoricalUsageAt, strings.language)
            }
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
                    text = strings.previousUsageHistoryLabel(historyStr),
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
                        text = strings.individualComponentUsageTitle,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )

                    ComponentUsageToggleRow(
                        label = strings.compTitleUsed,
                        checked = item.isTitleUsed,
                        timestamp = item.titleUsedAt,
                        onCheckedChange = { onToggleComponent(TitleComponentType.TITLE, it) },
                        modifier = Modifier.testTag("comp_title_${item.id}")
                    )
                    ComponentUsageToggleRow(
                        label = strings.compDescUsed,
                        checked = item.isDescriptionUsed,
                        timestamp = item.descriptionUsedAt,
                        onCheckedChange = { onToggleComponent(TitleComponentType.DESCRIPTION, it) },
                        modifier = Modifier.testTag("comp_desc_${item.id}")
                    )
                    ComponentUsageToggleRow(
                        label = strings.compHashtagsUsed,
                        checked = item.isHashtagsUsed,
                        timestamp = item.hashtagsUsedAt,
                        onCheckedChange = { onToggleComponent(TitleComponentType.HASHTAGS, it) },
                        modifier = Modifier.testTag("comp_hashtags_${item.id}")
                    )
                    ComponentUsageToggleRow(
                        label = strings.compSeoTagsUsed,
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
                                Text(strings.markAllAsUsedBtn, fontSize = 11.sp, color = colors.success)
                            }
                            OutlinedButton(
                                onClick = onRequestUndoUsage,
                                shape = RoundedCornerShape(StudioRadius.sm),
                                border = BorderStroke(StudioBorders.hairline, colors.warning.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp)
                            ) {
                                Text(strings.resetUnusedBtn, fontSize = 11.sp, color = colors.warning)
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
    val strings = StudioTheme.strings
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
                    val formattedTime = remember(timestamp, strings.language) {
                        TitleDateFormatter.formatUsageDateTime(timestamp, strings.language)
                    }
                    Text(
                        text = if (checked) {
                            strings.componentUsedTimestampLabel(formattedTime)
                        } else {
                            strings.componentLastUsedTimestampLabel(formattedTime)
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
