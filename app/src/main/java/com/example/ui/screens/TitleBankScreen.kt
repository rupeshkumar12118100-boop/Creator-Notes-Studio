package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.material3.OutlinedCard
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.TitleBankEntity
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentPink
import com.example.ui.theme.PrimaryPurple
import com.example.ui.viewmodel.CreatorViewModel

val platformsList = listOf("All", "YouTube", "AtoPlay", "Bideo", "Soraivy", "Custom")

@Composable
fun TitleBankScreen(
    viewModel: CreatorViewModel,
    showAddDialogInitially: Boolean = false,
    onDismissAddDialog: () -> Unit = {}
) {
    val context = LocalContext.current
    val allTitles by viewModel.allTitles.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedPlatform by remember { mutableStateOf("All") }
    var itemToEdit by remember { mutableStateOf<TitleBankEntity?>(null) }
    var isAdding by remember { mutableStateOf(showAddDialogInitially) }
    var itemToDelete by remember { mutableStateOf<TitleBankEntity?>(null) }

    val filteredList = allTitles.filter { item ->
        val matchesPlatform = if (selectedPlatform == "All") true else item.platform == selectedPlatform
        val matchesSearch = if (searchQuery.isBlank()) true else {
            item.videoTitle.contains(searchQuery, ignoreCase = true) ||
            item.description.contains(searchQuery, ignoreCase = true) ||
            item.hashtags.contains(searchQuery, ignoreCase = true) ||
            item.seoTags.contains(searchQuery, ignoreCase = true)
        }
        matchesPlatform && matchesSearch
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
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search titles, descriptions, hashtags...") },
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
            items(platformsList) { platform ->
                FilterChip(
                    selected = selectedPlatform == platform,
                    onClick = { selectedPlatform = platform },
                    label = { Text(platform) }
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
                    Text(
                        text = "No saved titles or descriptions.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tap the + button to store your first video title package.",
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
            title = { Text("Delete Title Package") },
            text = { Text("Are you sure you want to delete '${item.videoTitle}'?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteTitle(item)
                        itemToDelete = null
                    }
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
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
            .testTag("title_card_${item.id}"),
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
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = item.platform,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = item.status,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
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

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.videoTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (item.alternativeTitles.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Alt: ${item.alternativeTitles.replace("\n", " • ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = AccentCyan
                )
            }

            if (item.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedCard(
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (item.hashtags.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = item.hashtags,
                    style = MaterialTheme.typography.bodySmall,
                    color = AccentPink,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (item.seoTags.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Tags: ${item.seoTags}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Copy action buttons
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item {
                    OutlinedButton(
                        onClick = onCopyTitle,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Title", fontSize = 11.sp)
                    }
                }
                item {
                    OutlinedButton(
                        onClick = onCopyDescription,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Desc", fontSize = 11.sp)
                    }
                }
                item {
                    OutlinedButton(
                        onClick = onCopyHashtags,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Hashtags", fontSize = 11.sp)
                    }
                }
                item {
                    Button(
                        onClick = onCopyAll,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Copy All", fontSize = 11.sp)
                    }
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
        title = { Text(if (item == null) "Save Title & Description" else "Edit Title Package") },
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
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = altTitles,
                        onValueChange = { altTitles = it },
                        label = { Text("Alternative Titles (one per line)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Video Description") },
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
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = seoTags,
                        onValueChange = { seoTags = it },
                        label = { Text("SEO Search Tags (comma-separated)") },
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
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = status,
                            onValueChange = { status = it },
                            label = { Text("Status") },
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
                            videoTitle = title,
                            alternativeTitles = altTitles,
                            description = description,
                            hashtags = hashtags,
                            seoTags = seoTags,
                            platform = platform,
                            category = category,
                            status = status,
                            updatedAt = System.currentTimeMillis()
                        ) ?: TitleBankEntity(
                            videoTitle = title,
                            alternativeTitles = altTitles,
                            description = description,
                            hashtags = hashtags,
                            seoTags = seoTags,
                            platform = platform,
                            category = category,
                            status = status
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
