package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.TitleBankEntity
import com.example.ui.components.StudioBadge
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioEmptyState
import com.example.ui.components.StudioFilterChip
import com.example.ui.components.StudioSearchField
import com.example.ui.components.studioTextFieldColors
import com.example.ui.theme.StudioBorders
import com.example.ui.theme.StudioRadius
import com.example.ui.theme.StudioSpacing
import com.example.ui.theme.StudioTheme
import com.example.ui.viewmodel.CreatorViewModel

val platformsList = listOf("All", "YouTube", "AtoPlay", "Bideo", "Soraivy", "Custom")

@Composable
fun TitleBankScreen(
    viewModel: CreatorViewModel,
    showAddDialogInitially: Boolean = false,
    onDismissAddDialog: () -> Unit = {}
) {
    val colors = StudioTheme.colors
    val context = LocalContext.current
    val allTitles by viewModel.allTitles.collectAsState()
    val pendingFilter by viewModel.pendingFilterRequest.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedPlatform by remember { mutableStateOf("All") }
    var itemToEdit by remember { mutableStateOf<TitleBankEntity?>(null) }
    var isAdding by remember { mutableStateOf(showAddDialogInitially) }
    var itemToDelete by remember { mutableStateOf<TitleBankEntity?>(null) }

    LaunchedEffect(showAddDialogInitially) {
        if (showAddDialogInitially) isAdding = true
    }

    LaunchedEffect(pendingFilter) {
        val req = pendingFilter
        if (req != null && req.route == "titles") {
            req.platform?.let { selectedPlatform = it }
            viewModel.clearFilterRequest()
        }
    }

    val filteredList = remember(allTitles, selectedPlatform, searchQuery) {
        allTitles.filter { item ->
            val matchesPlatform = if (selectedPlatform == "All") true else item.platform.equals(selectedPlatform, ignoreCase = true)
            val matchesSearch = if (searchQuery.isBlank()) true else {
                item.videoTitle.contains(searchQuery, ignoreCase = true) ||
                    item.description.contains(searchQuery, ignoreCase = true) ||
                    item.hashtags.contains(searchQuery, ignoreCase = true) ||
                    item.seoTags.contains(searchQuery, ignoreCase = true)
            }
            matchesPlatform && matchesSearch
        }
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

        LazyRow(
            contentPadding = PaddingValues(horizontal = StudioSpacing.lg, vertical = StudioSpacing.xs),
            horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
        ) {
            items(platformsList, key = { it }) { platform ->
                StudioFilterChip(
                    selected = selectedPlatform == platform,
                    onClick = { selectedPlatform = platform },
                    label = platform,
                    selectedTint = colors.cyan
                )
            }
            if (selectedPlatform !in platformsList && selectedPlatform != "All") {
                item {
                    StudioFilterChip(
                        selected = true,
                        onClick = { selectedPlatform = "All" },
                        label = "$selectedPlatform ×",
                        selectedTint = colors.primary
                    )
                }
            }
        }

        if (filteredList.isEmpty()) {
            StudioEmptyState(
                icon = Icons.Rounded.Title,
                title = "No saved titles or descriptions",
                subtitle = "Store viral title variations, SEO keywords, hashtags, and descriptions in one place.",
                actionLabel = "Add Title Package",
                onActionClick = { isAdding = true }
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
                    colors = ButtonDefaults.buttonColors(containerColor = colors.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun TitleBankCardItem(
    item: TitleBankEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onCopyTitle: () -> Unit,
    onCopyDescription: () -> Unit,
    onCopyHashtags: () -> Unit,
    onCopyTags: () -> Unit,
    onCopyAll: () -> Unit
) {
    val colors = StudioTheme.colors
    StudioCard(
        onClick = onEdit,
        modifier = Modifier.testTag("title_card_${item.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StudioBadge(text = item.platform, color = colors.primary)
                StudioBadge(
                    text = item.status,
                    color = if (item.status.equals("Ready", true)) colors.success else colors.secondary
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

        if (item.alternativeTitles.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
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
    }
}

@Composable
private fun TitleBankEditDialog(
    item: TitleBankEntity?,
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
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Primary Video Title") },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier.fillMaxWidth()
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
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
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
