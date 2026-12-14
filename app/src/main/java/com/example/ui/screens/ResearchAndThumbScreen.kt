package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.ResearchEntity
import com.example.data.local.entity.ThumbnailPlanEntity
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentPink
import com.example.ui.theme.PrimaryPurple
import com.example.ui.viewmodel.CreatorViewModel

@Composable
fun ResearchAndThumbScreen(
    viewModel: CreatorViewModel,
    showAddDialogInitially: Boolean = false,
    onDismissAddDialog: () -> Unit = {}
) {
    val researchList by viewModel.allResearch.collectAsState()
    val thumbList by viewModel.allThumbnails.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Research, 1: Thumbnails

    var isAdding by remember { mutableStateOf(showAddDialogInitially) }
    var researchToEdit by remember { mutableStateOf<ResearchEntity?>(null) }
    var thumbToEdit by remember { mutableStateOf<ThumbnailPlanEntity?>(null) }
    var itemToDeleteResearch by remember { mutableStateOf<ResearchEntity?>(null) }
    var itemToDeleteThumb by remember { mutableStateOf<ThumbnailPlanEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("research_thumb_screen")
    ) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Competitor Research (${researchList.size})") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Thumbnails (${thumbList.size})") }
            )
        }

        if (selectedTab == 0) {
            // Competitor Analysis List
            if (researchList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Psychology,
                            contentDescription = null,
                            modifier = Modifier.size(44.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No competitor research records.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Analyze top creators in your niche to spot opportunities.",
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
                    items(researchList, key = { it.id }) { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { researchToEdit = item },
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
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = item.creatorName,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                    Row {
                                        IconButton(onClick = { researchToEdit = item }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp))
                                        }
                                        IconButton(onClick = { itemToDeleteResearch = item }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = item.videoTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                if (item.whatILearned.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "💡 What I Learned: ${item.whatILearned}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                if (item.strongPoints.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "✅ Strengths: ${item.strongPoints}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AccentEmerald
                                    )
                                }

                                if (item.opportunities.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "🚀 New Opportunity: ${item.opportunities}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AccentCyan,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Thumbnail plans list
            if (thumbList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Image,
                            contentDescription = null,
                            modifier = Modifier.size(44.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No thumbnail concepts saved.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Plan high-CTR thumbnail texts, color schemes, and concepts.",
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
                    items(thumbList, key = { it.id }) { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { thumbToEdit = item },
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
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = PrimaryPurple.copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = item.designStatus,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = PrimaryPurple,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                    Row {
                                        IconButton(onClick = { thumbToEdit = item }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp))
                                        }
                                        IconButton(onClick = { itemToDeleteThumb = item }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = item.videoTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surface
                                ) {
                                    Text(
                                        text = "TEXT ON THUMBNAIL: \"${item.thumbnailText}\"",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = AccentPink,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                }

                                if (item.designConcept.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Concept: ${item.designConcept}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                if (item.colorCombination.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "🎨 Colors: ${item.colorCombination}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AccentCyan
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add / Edit Dialogs
    if (isAdding || researchToEdit != null) {
        val current = researchToEdit
        ResearchEditDialog(
            research = current,
            onDismiss = {
                isAdding = false
                researchToEdit = null
                onDismissAddDialog()
            },
            onSave = { toSave ->
                viewModel.saveResearch(toSave)
                isAdding = false
                researchToEdit = null
                onDismissAddDialog()
            }
        )
    }

    if (thumbToEdit != null) {
        ThumbnailEditDialog(
            plan = thumbToEdit,
            onDismiss = { thumbToEdit = null },
            onSave = { toSave ->
                viewModel.saveThumbnailPlan(toSave)
                thumbToEdit = null
            }
        )
    }

    itemToDeleteResearch?.let { item ->
        AlertDialog(
            onDismissRequest = { itemToDeleteResearch = null },
            title = { Text("Delete Research") },
            text = { Text("Delete research entry for '${item.videoTitle}'?") },
            confirmButton = {
                Button(onClick = {
                    viewModel.deleteResearch(item)
                    itemToDeleteResearch = null
                }) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToDeleteResearch = null }) { Text("Cancel") }
            }
        )
    }

    itemToDeleteThumb?.let { item ->
        AlertDialog(
            onDismissRequest = { itemToDeleteThumb = null },
            title = { Text("Delete Thumbnail Plan") },
            text = { Text("Delete thumbnail plan for '${item.videoTitle}'?") },
            confirmButton = {
                Button(onClick = {
                    viewModel.deleteThumbnailPlan(item)
                    itemToDeleteThumb = null
                }) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToDeleteThumb = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ResearchEditDialog(
    research: ResearchEntity?,
    onDismiss: () -> Unit,
    onSave: (ResearchEntity) -> Unit
) {
    var creatorName by remember { mutableStateOf(research?.creatorName ?: "") }
    var videoTitle by remember { mutableStateOf(research?.videoTitle ?: "") }
    var whatILearned by remember { mutableStateOf(research?.whatILearned ?: "") }
    var strongPoints by remember { mutableStateOf(research?.strongPoints ?: "") }
    var weakPoints by remember { mutableStateOf(research?.weakPoints ?: "") }
    var opportunities by remember { mutableStateOf(research?.opportunities ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (research == null) "Add Research" else "Edit Research") },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = creatorName,
                        onValueChange = { creatorName = it },
                        label = { Text("Creator / Channel Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = videoTitle,
                        onValueChange = { videoTitle = it },
                        label = { Text("Video Title / Topic") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = whatILearned,
                        onValueChange = { whatILearned = it },
                        label = { Text("What I Learned") },
                        modifier = Modifier.fillMaxWidth().height(90.dp)
                    )
                }
                item {
                    OutlinedTextField(
                        value = strongPoints,
                        onValueChange = { strongPoints = it },
                        label = { Text("Strong Points (Pacing, Editing, Visuals)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = opportunities,
                        onValueChange = { opportunities = it },
                        label = { Text("New Video Opportunity For Me") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (creatorName.isNotBlank() && videoTitle.isNotBlank()) {
                    val toSave = research?.copy(
                        creatorName = creatorName,
                        videoTitle = videoTitle,
                        whatILearned = whatILearned,
                        strongPoints = strongPoints,
                        opportunities = opportunities
                    ) ?: ResearchEntity(
                        creatorName = creatorName,
                        videoTitle = videoTitle,
                        whatILearned = whatILearned,
                        strongPoints = strongPoints,
                        opportunities = opportunities
                    )
                    onSave(toSave)
                }
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun ThumbnailEditDialog(
    plan: ThumbnailPlanEntity?,
    onDismiss: () -> Unit,
    onSave: (ThumbnailPlanEntity) -> Unit
) {
    var title by remember { mutableStateOf(plan?.videoTitle ?: "") }
    var text by remember { mutableStateOf(plan?.thumbnailText ?: "") }
    var concept by remember { mutableStateOf(plan?.designConcept ?: "") }
    var colors by remember { mutableStateOf(plan?.colorCombination ?: "") }
    var status by remember { mutableStateOf(plan?.designStatus ?: "Concept") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (plan == null) "New Thumbnail Plan" else "Edit Thumbnail") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Video Title") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Thumbnail Bold Text (Max 3-4 words)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = concept,
                    onValueChange = { concept = it },
                    label = { Text("Design Concept & Facial Expression") },
                    modifier = Modifier.fillMaxWidth().height(80.dp)
                )
                OutlinedTextField(
                    value = colors,
                    onValueChange = { colors = it },
                    label = { Text("Color Combination (e.g. Yellow & Navy)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isNotBlank()) {
                    val toSave = plan?.copy(
                        videoTitle = title,
                        thumbnailText = text,
                        designConcept = concept,
                        colorCombination = colors,
                        designStatus = status
                    ) ?: ThumbnailPlanEntity(
                        videoTitle = title,
                        thumbnailText = text,
                        designConcept = concept,
                        colorCombination = colors,
                        designStatus = status
                    )
                    onSave(toSave)
                }
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
