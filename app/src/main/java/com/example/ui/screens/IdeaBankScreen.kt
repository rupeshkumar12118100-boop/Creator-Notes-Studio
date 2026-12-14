package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.IdeaEntity
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentPink
import com.example.ui.theme.PrimaryPurple
import com.example.ui.viewmodel.CreatorViewModel

val priorityFilters = listOf("All", "High", "Medium", "Low")

@Composable
fun IdeaBankScreen(
    viewModel: CreatorViewModel,
    showAddDialogInitially: Boolean = false,
    onDismissAddDialog: () -> Unit = {}
) {
    val context = LocalContext.current
    val allIdeas by viewModel.allIdeas.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf("All") }
    var ideaToEdit by remember { mutableStateOf<IdeaEntity?>(null) }
    var isAdding by remember { mutableStateOf(showAddDialogInitially) }
    var ideaToDelete by remember { mutableStateOf<IdeaEntity?>(null) }

    val filteredList = allIdeas.filter { idea ->
        val matchesPriority = if (selectedPriority == "All") true else idea.priority == selectedPriority
        val matchesSearch = if (searchQuery.isBlank()) true else {
            idea.title.contains(searchQuery, ignoreCase = true) ||
            idea.description.contains(searchQuery, ignoreCase = true) ||
            idea.targetAudience.contains(searchQuery, ignoreCase = true)
        }
        matchesPriority && matchesSearch
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("idea_bank_screen")
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search video concepts and ideas...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            singleLine = true
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(priorityFilters) { p ->
                FilterChip(
                    selected = selectedPriority == p,
                    onClick = { selectedPriority = p },
                    label = { Text("$p Priority") }
                )
            }
        }

        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Lightbulb,
                        contentDescription = null,
                        modifier = Modifier.size(44.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No ideas saved yet.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Record inspiration before it fades! Tap + to save an idea.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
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
                                    "Idea converted to Video Production Pipeline!",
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
            title = { Text("Delete Idea") },
            text = { Text("Are you sure you want to delete '${idea.title}'?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteIdea(idea)
                        ideaToDelete = null
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { ideaToDelete = null }) {
                    Text("Cancel")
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
    val priorityColor = when (idea.priority) {
        "High" -> AccentPink
        "Medium" -> AccentCyan
        else -> AccentEmerald
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
            .testTag("idea_card_${idea.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = priorityColor.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "${idea.priority} Priority",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = priorityColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = idea.platform,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    if (idea.status == "Converted") {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = AccentEmerald.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "Converted",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = AccentEmerald,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = idea.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (idea.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = idea.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (idea.targetAudience.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "🎯 Audience: ${idea.targetAudience}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (idea.potentialValue.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "💎 Value: ${idea.potentialValue}",
                    style = MaterialTheme.typography.bodySmall,
                    color = AccentCyan
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (idea.status != "Converted") {
                Button(
                    onClick = onConvertToProject,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Convert to Video Project", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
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
        title = { Text(if (idea == null) "Capture Video Idea" else "Edit Idea") },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Idea Title / Concept") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Core Description / Angle") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                    )
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = priority,
                            onValueChange = { priority = it },
                            label = { Text("Priority (High/Med/Low)") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = platform,
                            onValueChange = { platform = it },
                            label = { Text("Platform") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    OutlinedTextField(
                        value = targetAudience,
                        onValueChange = { targetAudience = it },
                        label = { Text("Target Audience") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = potentialValue,
                        onValueChange = { potentialValue = it },
                        label = { Text("Potential Viral / Business Value") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = researchNotes,
                        onValueChange = { researchNotes = it },
                        label = { Text("Research Notes & Reference Links") },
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
                            title = title,
                            description = description,
                            platform = platform,
                            category = category,
                            targetAudience = targetAudience,
                            priority = priority,
                            potentialValue = potentialValue,
                            researchNotes = researchNotes,
                            updatedAt = System.currentTimeMillis()
                        ) ?: IdeaEntity(
                            title = title,
                            description = description,
                            platform = platform,
                            category = category,
                            targetAudience = targetAudience,
                            priority = priority,
                            potentialValue = potentialValue,
                            researchNotes = researchNotes
                        )
                        onSave(toSave)
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
