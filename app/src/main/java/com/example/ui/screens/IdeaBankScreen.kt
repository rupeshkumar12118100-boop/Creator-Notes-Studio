package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.IdeaEntity
import com.example.ui.components.StudioBadge
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioEmptyState
import com.example.ui.components.StudioFilterChip
import com.example.ui.components.StudioSearchField
import com.example.ui.components.studioTextFieldColors
import com.example.ui.theme.StudioRadius
import com.example.ui.theme.StudioSpacing
import com.example.ui.theme.StudioTheme
import com.example.ui.viewmodel.CreatorViewModel

val priorityFilters = listOf("All", "High", "Medium", "Low")

@Composable
fun IdeaBankScreen(
    viewModel: CreatorViewModel,
    showAddDialogInitially: Boolean = false,
    onDismissAddDialog: () -> Unit = {}
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    val context = LocalContext.current
    val allIdeas by viewModel.allIdeas.collectAsState()
    val pendingFilter by viewModel.pendingFilterRequest.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf("All") }
    var ideaToEdit by remember { mutableStateOf<IdeaEntity?>(null) }
    var isAdding by remember { mutableStateOf(showAddDialogInitially) }
    var ideaToDelete by remember { mutableStateOf<IdeaEntity?>(null) }

    LaunchedEffect(showAddDialogInitially) {
        if (showAddDialogInitially) isAdding = true
    }

    LaunchedEffect(pendingFilter) {
        val req = pendingFilter
        if (req != null && req.route == "ideas") {
            req.priority?.let { priority ->
                if (priority in priorityFilters) selectedPriority = priority
            }
            viewModel.clearFilterRequest()
        }
    }

    val filteredList = remember(allIdeas, selectedPriority, searchQuery) {
        allIdeas.filter { idea ->
            val matchesPriority = if (selectedPriority == "All") true else idea.priority.equals(selectedPriority, ignoreCase = true)
            val matchesSearch = if (searchQuery.isBlank()) true else {
                idea.title.contains(searchQuery, ignoreCase = true) ||
                    idea.description.contains(searchQuery, ignoreCase = true) ||
                    idea.targetAudience.contains(searchQuery, ignoreCase = true)
            }
            matchesPriority && matchesSearch
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("idea_bank_screen")
    ) {
        StudioSearchField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = strings.ideasSearchPlaceholder,
            modifier = Modifier.padding(horizontal = StudioSpacing.lg, vertical = StudioSpacing.sm)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = StudioSpacing.lg, vertical = StudioSpacing.xs),
            horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
        ) {
            items(priorityFilters, key = { it }) { p ->
                val chipColor = when (p) {
                    "High" -> colors.error
                    "Medium" -> colors.cyan
                    "Low" -> colors.success
                    else -> colors.primary
                }
                StudioFilterChip(
                    selected = selectedPriority == p,
                    onClick = { selectedPriority = p },
                    label = if (p == "All") strings.allLabel else strings.priorityChipLabel(p),
                    selectedTint = chipColor
                )
            }
        }

        if (filteredList.isEmpty()) {
            StudioEmptyState(
                icon = Icons.Rounded.Lightbulb,
                title = strings.noIdeasTitle,
                subtitle = strings.ideasEmptySubtitle,
                actionLabel = strings.captureIdeaAction,
                onActionClick = { isAdding = true }
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(StudioSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(StudioSpacing.md)
            ) {
                items(filteredList, key = { it.id }) { idea ->
                    IdeaCardItem(
                        idea = idea,
                        onEdit = { ideaToEdit = idea },
                        onDelete = { ideaToDelete = idea },
                        onConvertToProject = {
                            viewModel.convertIdeaToProject(idea) {
                                Toast.makeText(
                                    context,
                                    strings.ideaConvertedToast,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    )
                }
            }
        }
    }

    if (isAdding || ideaToEdit != null) {
        val current = ideaToEdit
        IdeaEditDialog(
            idea = current,
            onDismiss = {
                isAdding = false
                ideaToEdit = null
                onDismissAddDialog()
            },
            onSave = { toSave ->
                viewModel.saveIdea(toSave)
                isAdding = false
                ideaToEdit = null
                onDismissAddDialog()
            }
        )
    }

    ideaToDelete?.let { idea ->
        AlertDialog(
            onDismissRequest = { ideaToDelete = null },
            containerColor = colors.surfaceElevated,
            title = { Text(strings.deleteIdeaTitle, fontWeight = FontWeight.Bold) },
            text = { Text(strings.deleteConfirmMessage(idea.title)) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteIdea(idea)
                        ideaToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.error)
                ) {
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(onClick = { ideaToDelete = null }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
private fun IdeaCardItem(
    idea: IdeaEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onConvertToProject: () -> Unit
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    val priorityColor = when {
        idea.priority.equals("High", true) -> colors.error
        idea.priority.equals("Medium", true) -> colors.cyan
        else -> colors.success
    }

    StudioCard(
        onClick = onEdit,
        modifier = Modifier.testTag("idea_card_${idea.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                StudioBadge(text = strings.priorityChipLabel(idea.priority), color = priorityColor)
                StudioBadge(text = idea.platform, color = colors.primary)
                if (idea.status == "Converted") {
                    StudioBadge(text = strings.statusBadgeLabel("Converted"), color = colors.success)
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
            text = idea.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
        )

        if (idea.description.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = idea.description,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
        }

        if (idea.targetAudience.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Group,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = strings.ideaAudienceLine(idea.targetAudience),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.primary
                )
            }
        }

        if (idea.potentialValue.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = colors.cyan,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = strings.ideaValueLine(idea.potentialValue),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.cyan
                )
            }
        }

        if (idea.status != "Converted") {
            Spacer(modifier = Modifier.height(StudioSpacing.md))
            Button(
                onClick = onConvertToProject,
                shape = RoundedCornerShape(StudioRadius.sm),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.convertToVideoProjectAction, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun IdeaEditDialog(
    idea: IdeaEntity?,
    onDismiss: () -> Unit,
    onSave: (IdeaEntity) -> Unit
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    var title by remember { mutableStateOf(idea?.title ?: "") }
    var description by remember { mutableStateOf(idea?.description ?: "") }
    var platform by remember { mutableStateOf(idea?.platform ?: "YouTube") }
    var category by remember { mutableStateOf(idea?.category ?: "General") }
    var targetAudience by remember { mutableStateOf(idea?.targetAudience ?: "General Audience") }
    var priority by remember { mutableStateOf(idea?.priority ?: "Medium") }
    var potentialValue by remember { mutableStateOf(idea?.potentialValue ?: "") }
    var researchNotes by remember { mutableStateOf(idea?.researchNotes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        title = {
            Text(
                text = if (idea == null) strings.captureVideoIdeaTitle else strings.editIdeaTitle,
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
                        label = { Text(strings.ideaTitleInputLabel) },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text(strings.ideaDescInputLabel) },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                    )
                }
                item {
                    Text(
                        text = strings.priorityLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)) {
                        listOf("High", "Medium", "Low").forEach { level ->
                            StudioFilterChip(
                                selected = priority.equals(level, ignoreCase = true),
                                onClick = { priority = level },
                                label = strings.priorityLabel(level),
                                selectedTint = when (level) {
                                    "High" -> colors.error
                                    "Medium" -> colors.cyan
                                    else -> colors.success
                                }
                            )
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
                            value = category,
                            onValueChange = { category = it },
                            label = { Text(strings.categoryLabel) },
                            colors = studioTextFieldColors(),
                            shape = RoundedCornerShape(StudioRadius.md),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    OutlinedTextField(
                        value = targetAudience,
                        onValueChange = { targetAudience = it },
                        label = { Text(strings.targetAudienceLabel) },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = potentialValue,
                        onValueChange = { potentialValue = it },
                        label = { Text(strings.potentialValueLabel) },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = researchNotes,
                        onValueChange = { researchNotes = it },
                        label = { Text(strings.ideaResearchNotesLabel) },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val toSave = idea?.copy(
                            title = title.trim(),
                            description = description,
                            platform = platform.trim().ifBlank { "YouTube" },
                            category = category.trim().ifBlank { "General" },
                            targetAudience = targetAudience,
                            priority = priority,
                            potentialValue = potentialValue,
                            researchNotes = researchNotes,
                            updatedAt = System.currentTimeMillis()
                        ) ?: IdeaEntity(
                            title = title.trim(),
                            description = description,
                            platform = platform.trim().ifBlank { "YouTube" },
                            category = category.trim().ifBlank { "General" },
                            targetAudience = targetAudience,
                            priority = priority,
                            potentialValue = potentialValue,
                            researchNotes = researchNotes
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
