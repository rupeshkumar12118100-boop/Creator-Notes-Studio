package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.NoteEntity
import com.example.ui.components.StudioBadge
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioEmptyState
import com.example.ui.components.StudioFilterChip
import com.example.ui.components.StudioSearchField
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

val noteFolders = listOf(
    "All",
    "General Ideas",
    "YouTube",
    "AtoPlay",
    "Bideo",
    "Monetization",
    "Platform Updates",
    "Research",
    "Personal Notes"
)

val noteColors = listOf(
    "#1E3A8A", // Navy
    "#581C87", // Purple
    "#0E7490", // Cyan
    "#065F46", // Emerald
    "#9F1239", // Rose
    "#92400E"  // Amber
)

@Composable
fun NotesScreen(
    viewModel: CreatorViewModel,
    showAddDialogInitially: Boolean = false,
    onDismissAddDialog: () -> Unit = {}
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    val activeNotes by viewModel.activeNotes.collectAsState()
    val archivedNotes by viewModel.archivedNotes.collectAsState()
    val pendingFilter by viewModel.pendingFilterRequest.collectAsState()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var selectedFolder by remember { mutableStateOf("All") }
    var showArchivedOnly by remember { mutableStateOf(false) }
    var showFavoritesOnly by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    var noteToEdit by remember { mutableStateOf<NoteEntity?>(null) }
    var isCreatingNote by remember { mutableStateOf(showAddDialogInitially) }
    var noteToDelete by remember { mutableStateOf<NoteEntity?>(null) }

    LaunchedEffect(showAddDialogInitially) {
        if (showAddDialogInitially) isCreatingNote = true
    }

    LaunchedEffect(pendingFilter) {
        val req = pendingFilter
        if (req != null && req.route == "notes") {
            req.categoryOrFolder?.let { folder ->
                val idx = noteFolders.indexOfFirst { it.equals(folder, ignoreCase = true) }
                if (idx >= 0) {
                    selectedTabIndex = idx
                    selectedFolder = noteFolders[idx]
                } else {
                    selectedTabIndex = 0
                    selectedFolder = folder
                }
            }
            viewModel.clearFilterRequest()
        }
    }

    val rawList = if (showArchivedOnly) archivedNotes else activeNotes
    val filteredNotes = remember(rawList, selectedFolder, showFavoritesOnly, searchQuery) {
        rawList.filter { note ->
            val matchesFolder = if (selectedFolder == "All") true else note.folder.equals(selectedFolder, ignoreCase = true)
            val matchesFav = if (showFavoritesOnly) note.isFavorite else true
            val matchesSearch = if (searchQuery.isBlank()) true else {
                note.title.contains(searchQuery, ignoreCase = true) ||
                    note.content.contains(searchQuery, ignoreCase = true) ||
                    note.tags.contains(searchQuery, ignoreCase = true)
            }
            matchesFolder && matchesFav && matchesSearch
        }
    }

    val dateFormatter = remember(strings.language) {
        SimpleDateFormat("MMM dd, yyyy • hh:mm a", strings.language.toJavaLocale())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("notes_screen")
    ) {
        StudioSearchField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = strings.notesSearchPlaceholder,
            modifier = Modifier
                .padding(horizontal = StudioSpacing.lg, vertical = StudioSpacing.sm)
                .testTag("notes_search_field")
        )

        ScrollableTabRow(
            selectedTabIndex = selectedTabIndex,
            edgePadding = StudioSpacing.lg,
            containerColor = colors.background,
            contentColor = colors.primary,
            indicator = { tabPositions ->
                if (selectedTabIndex < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                        color = colors.primary
                    )
                }
            },
            divider = {}
        ) {
            noteFolders.forEachIndexed { index, folder ->
                val selected = selectedTabIndex == index
                Tab(
                    selected = selected,
                    onClick = {
                        selectedTabIndex = index
                        selectedFolder = folder
                    },
                    text = {
                        Text(
                            text = strings.noteFolderLabel(folder),
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) colors.primary else colors.textSecondary
                        )
                    }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = StudioSpacing.lg, vertical = StudioSpacing.xs),
            horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StudioFilterChip(
                selected = showFavoritesOnly,
                onClick = { showFavoritesOnly = !showFavoritesOnly },
                label = strings.favoritesLabel,
                leadingIcon = if (showFavoritesOnly) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                selectedTint = colors.error
            )

            StudioFilterChip(
                selected = showArchivedOnly,
                onClick = { showArchivedOnly = !showArchivedOnly },
                label = if (showArchivedOnly) strings.archivedLabel else strings.activeLabel,
                leadingIcon = if (showArchivedOnly) Icons.Rounded.Archive else Icons.Rounded.Unarchive,
                selectedTint = colors.cyan
            )

            if (selectedFolder !in noteFolders && selectedFolder != "All") {
                StudioFilterChip(
                    selected = true,
                    onClick = { selectedFolder = "All"; selectedTabIndex = 0 },
                    label = "${strings.noteFolderLabel(selectedFolder)} ×",
                    selectedTint = colors.violet
                )
            }
        }

        if (filteredNotes.isEmpty()) {
            StudioEmptyState(
                icon = Icons.Rounded.Description,
                title = if (showArchivedOnly) strings.noArchivedNotesTitle else strings.noNotesFoundTitle,
                subtitle = strings.notesEmptySubtitle,
                actionLabel = if (!showArchivedOnly) strings.createNoteLabel else null,
                onActionClick = if (!showArchivedOnly) ({ isCreatingNote = true }) else null
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(StudioSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(StudioSpacing.md)
            ) {
                items(filteredNotes, key = { it.id }) { note ->
                    NoteCardItem(
                        note = note,
                        dateStr = dateFormatter.format(Date(note.updatedAt)),
                        onEdit = { noteToEdit = note },
                        onDelete = { noteToDelete = note },
                        onTogglePin = { viewModel.toggleNotePin(note) },
                        onToggleFavorite = { viewModel.toggleNoteFavorite(note) },
                        onToggleArchive = { viewModel.toggleNoteArchive(note) }
                    )
                }
            }
        }
    }

    if (isCreatingNote || noteToEdit != null) {
        val initialNote = noteToEdit
        NoteEditDialog(
            note = initialNote,
            onDismiss = {
                isCreatingNote = false
                noteToEdit = null
                onDismissAddDialog()
            },
            onSave = { updatedNote ->
                viewModel.saveNote(updatedNote)
                isCreatingNote = false
                noteToEdit = null
                onDismissAddDialog()
            }
        )
    }

    noteToDelete?.let { note ->
        AlertDialog(
            onDismissRequest = { noteToDelete = null },
            containerColor = colors.surfaceElevated,
            title = { Text(strings.deleteNoteTitle, fontWeight = FontWeight.Bold) },
            text = { Text(strings.deleteConfirmMessage(note.title)) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteNote(note)
                        noteToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.error)
                ) {
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(onClick = { noteToDelete = null }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
private fun NoteCardItem(
    note: NoteEntity,
    dateStr: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleArchive: () -> Unit
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    val labelColor = remember(note.colorHex) {
        try {
            Color(android.graphics.Color.parseColor(note.colorHex))
        } catch (_: Exception) {
            Color(0xFF6366F1)
        }
    }

    StudioCard(
        onClick = onEdit,
        borderColor = if (note.isPinned) colors.primary.copy(alpha = 0.5f) else colors.border,
        modifier = Modifier.testTag("note_card_${note.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(labelColor)
                )
                StudioBadge(text = strings.noteFolderLabel(note.folder), color = colors.primary)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onTogglePin) {
                    Icon(
                        imageVector = if (note.isPinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                        contentDescription = strings.pinNoteDesc,
                        tint = if (note.isPinned) colors.primary else colors.textMuted,
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (note.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = strings.favoriteNoteDesc,
                        tint = if (note.isFavorite) colors.error else colors.textMuted,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(StudioSpacing.xs))

        Text(
            text = note.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = note.content,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )

        if (note.tags.isNotBlank()) {
            Spacer(modifier = Modifier.height(StudioSpacing.sm))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Label,
                    contentDescription = null,
                    tint = colors.cyan,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = note.tags,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.cyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(StudioSpacing.sm))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = dateStr,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted
            )

            Row {
                IconButton(onClick = onToggleArchive) {
                    Icon(
                        imageVector = if (note.isArchived) Icons.Rounded.Unarchive else Icons.Rounded.Archive,
                        contentDescription = strings.archiveDesc,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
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
    }
}

@Composable
private fun NoteEditDialog(
    note: NoteEntity?,
    onDismiss: () -> Unit,
    onSave: (NoteEntity) -> Unit
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    var title by remember { mutableStateOf(note?.title ?: "") }
    var content by remember { mutableStateOf(note?.content ?: "") }
    var folder by remember { mutableStateOf(note?.folder ?: "General Ideas") }
    var tags by remember { mutableStateOf(note?.tags ?: "") }
    var colorHex by remember { mutableStateOf(note?.colorHex ?: "#1E3A8A") }
    var isPinned by remember { mutableStateOf(note?.isPinned ?: false) }
    var isFavorite by remember { mutableStateOf(note?.isFavorite ?: false) }
    val wordCount = remember(content) {
        content.trim().split("\\s+".toRegex()).count { it.isNotBlank() }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (note == null) strings.createNoteLabel else strings.editNoteLabel,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = strings.wordsCount(wordCount),
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.primary
                )
            }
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
                        label = { Text(strings.noteTitleLabel) },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("note_title_input"),
                        singleLine = true
                    )
                }
                item {
                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        label = { Text(strings.noteContentLabel) },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .testTag("note_content_input")
                    )
                }
                item {
                    OutlinedTextField(
                        value = folder,
                        onValueChange = { folder = it },
                        label = { Text(strings.folderCategoryLabel) },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
                item {
                    OutlinedTextField(
                        value = tags,
                        onValueChange = { tags = it },
                        label = { Text(strings.tagsCommaLabel) },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)) {
                        StudioFilterChip(
                            selected = isPinned,
                            onClick = { isPinned = !isPinned },
                            label = strings.pinnedChipLabel,
                            leadingIcon = Icons.Rounded.PushPin
                        )
                        StudioFilterChip(
                            selected = isFavorite,
                            onClick = { isFavorite = !isFavorite },
                            label = strings.favoriteChipLabel,
                            leadingIcon = Icons.Rounded.Favorite,
                            selectedTint = colors.error
                        )
                    }
                }
                item {
                    Text(
                        text = strings.labelColorTitle,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(noteColors) { hex ->
                            val isSelected = colorHex == hex
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(android.graphics.Color.parseColor(hex)))
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) Color.White else colors.border,
                                        shape = CircleShape
                                    )
                                    .clickable { colorHex = hex }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val toSave = note?.copy(
                            title = title.trim(),
                            content = content,
                            folder = folder.trim().ifBlank { "General Ideas" },
                            tags = tags.trim(),
                            colorHex = colorHex,
                            isPinned = isPinned,
                            isFavorite = isFavorite,
                            updatedAt = System.currentTimeMillis()
                        ) ?: NoteEntity(
                            title = title.trim(),
                            content = content,
                            folder = folder.trim().ifBlank { "General Ideas" },
                            tags = tags.trim(),
                            colorHex = colorHex,
                            isPinned = isPinned,
                            isFavorite = isFavorite
                        )
                        onSave(toSave)
                    }
                },
                enabled = title.isNotBlank(),
                shape = RoundedCornerShape(StudioRadius.sm),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("save_note_button")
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
