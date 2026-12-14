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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.ScriptEntity
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentPink
import com.example.ui.theme.PrimaryPurple
import com.example.ui.viewmodel.CreatorViewModel

@Composable
fun ScriptWriterScreen(
    viewModel: CreatorViewModel,
    showAddDialogInitially: Boolean = false,
    onDismissAddDialog: () -> Unit = {}
) {
    val context = LocalContext.current
    val allScripts by viewModel.allScripts.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var scriptToEdit by remember { mutableStateOf<ScriptEntity?>(null) }
    var isAdding by remember { mutableStateOf(showAddDialogInitially) }
    var scriptToDelete by remember { mutableStateOf<ScriptEntity?>(null) }

    val filteredList = allScripts.filter { script ->
        if (searchQuery.isBlank()) true else {
            script.videoTitle.contains(searchQuery, ignoreCase = true) ||
            script.mainContent.contains(searchQuery, ignoreCase = true) ||
            script.hook.contains(searchQuery, ignoreCase = true)
        }
    }

    fun copyScript(script: ScriptEntity) {
        val full = """
            TITLE: ${script.videoTitle}
            PLATFORM: ${script.platform} | DURATION: ${script.targetDuration} | LANGUAGE: ${script.language}
            
            [HOOK]
            ${script.hook}
            
            [INTRO]
            ${script.introduction}
            
            [MAIN CONTENT]
            ${script.mainContent}
            
            [IMPORTANT POINTS]
            ${script.importantPoints}
            
            [CONCLUSION]
            ${script.conclusion}
            
            [CALL TO ACTION]
            ${script.callToAction}
            
            [THUMBNAIL TEXT]
            ${script.thumbnailText}
        """.trimIndent()

        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Full Script", full)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "Full video script copied!", Toast.LENGTH_SHORT).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("script_writer_screen")
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search scripts by title, hook, or text...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            singleLine = true
        )

        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Movie,
                        contentDescription = null,
                        modifier = Modifier.size(44.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No scripts written yet.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Craft high-retention hooks and video scripts. Tap + to start.",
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
                items(filteredList, key = { it.id }) { script ->
                    val totalWords = calculateWords(script)
                    val totalChars = calculateChars(script)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { scriptToEdit = script }
                            .testTag("script_card_${script.id}"),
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
                                            text = script.platform,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (script.status == "Completed") AccentEmerald.copy(alpha = 0.2f) else AccentPink.copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = script.status,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (script.status == "Completed") AccentEmerald else AccentPink,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                Row {
                                    IconButton(onClick = { scriptToEdit = script }, modifier = Modifier.size(32.dp)) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp))
                                    }
                                    IconButton(onClick = { scriptToDelete = script }, modifier = Modifier.size(32.dp)) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = script.videoTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            if (script.hook.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "⚡ Hook: \"${script.hook}\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AccentCyan,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text(
                                    text = "$totalWords words • $totalChars chars",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "⏱️ ~${script.targetDuration}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PrimaryPurple,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedButton(
                                onClick = { copyScript(script) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Copy Full Script", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (isAdding || scriptToEdit != null) {
        val current = scriptToEdit
        ScriptEditDialog(
            script = current,
            onDismiss = {
                isAdding = false
                scriptToEdit = null
                onDismissAddDialog()
            },
            onSave = { toSave ->
                viewModel.saveScript(toSave)
                isAdding = false
                scriptToEdit = null
                onDismissAddDialog()
            }
        )
    }

    scriptToDelete?.let { script ->
        AlertDialog(
            onDismissRequest = { scriptToDelete = null },
            title = { Text("Delete Script") },
            text = { Text("Are you sure you want to delete script '${script.videoTitle}'?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteScript(script)
                        scriptToDelete = null
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { scriptToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

private fun calculateWords(script: ScriptEntity): Int {
    val full = "${script.hook} ${script.introduction} ${script.mainContent} ${script.importantPoints} ${script.conclusion} ${script.callToAction}"
    return full.trim().split("\\s+".toRegex()).count { it.isNotBlank() }
}

private fun calculateChars(script: ScriptEntity): Int {
    val full = "${script.hook} ${script.introduction} ${script.mainContent} ${script.importantPoints} ${script.conclusion} ${script.callToAction}"
    return full.length
}

@Composable
private fun ScriptEditDialog(
    script: ScriptEntity?,
    onDismiss: () -> Unit,
    onSave: (ScriptEntity) -> Unit
) {
    var title by remember { mutableStateOf(script?.videoTitle ?: "") }
    var hook by remember { mutableStateOf(script?.hook ?: "") }
    var intro by remember { mutableStateOf(script?.introduction ?: "") }
    var mainContent by remember { mutableStateOf(script?.mainContent ?: "") }
    var importantPoints by remember { mutableStateOf(script?.importantPoints ?: "") }
    var conclusion by remember { mutableStateOf(script?.conclusion ?: "") }
    var cta by remember { mutableStateOf(script?.callToAction ?: "") }
    var thumbnailText by remember { mutableStateOf(script?.thumbnailText ?: "") }
    var targetDuration by remember { mutableStateOf(script?.targetDuration ?: "10 mins") }
    var platform by remember { mutableStateOf(script?.platform ?: "YouTube") }
    var language by remember { mutableStateOf(script?.language ?: "English") }
    var status by remember { mutableStateOf(script?.status ?: "Draft") }

    val liveWords = ("$hook $intro $mainContent $importantPoints $conclusion $cta")
        .trim().split("\\s+".toRegex()).count { it.isNotBlank() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (script == null) "New Script" else "Edit Script")
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "$liveWords words",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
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
                        label = { Text("Video Title") },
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
                            value = language,
                            onValueChange = { language = it },
                            label = { Text("Language (Hindi/Eng)") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    OutlinedTextField(
                        value = hook,
                        onValueChange = { hook = it },
                        label = { Text("⚡ The Hook (0:00 - 0:15)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                    )
                }
                item {
                    OutlinedTextField(
                        value = intro,
                        onValueChange = { intro = it },
                        label = { Text("Introduction & Value Promise") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                    )
                }
                item {
                    OutlinedTextField(
                        value = mainContent,
                        onValueChange = { mainContent = it },
                        label = { Text("Main Content / Chapters") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                    )
                }
                item {
                    OutlinedTextField(
                        value = importantPoints,
                        onValueChange = { importantPoints = it },
                        label = { Text("Important Points & B-Roll Cues") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = conclusion,
                        onValueChange = { conclusion = it },
                        label = { Text("Conclusion & Recap") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = cta,
                        onValueChange = { cta = it },
                        label = { Text("Call To Action (Subscribe/Download)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = targetDuration,
                            onValueChange = { targetDuration = it },
                            label = { Text("Target Duration") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = status,
                            onValueChange = { status = it },
                            label = { Text("Status (Draft/Completed)") },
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
                        val toSave = script?.copy(
                            videoTitle = title,
                            hook = hook,
                            introduction = intro,
                            mainContent = mainContent,
                            importantPoints = importantPoints,
                            conclusion = conclusion,
                            callToAction = cta,
                            thumbnailText = thumbnailText,
                            targetDuration = targetDuration,
                            platform = platform,
                            status = status,
                            language = language,
                            updatedAt = System.currentTimeMillis()
                        ) ?: ScriptEntity(
                            videoTitle = title,
                            hook = hook,
                            introduction = intro,
                            mainContent = mainContent,
                            importantPoints = importantPoints,
                            conclusion = conclusion,
                            callToAction = cta,
                            thumbnailText = thumbnailText,
                            targetDuration = targetDuration,
                            platform = platform,
                            status = status,
                            language = language
                        )
                        onSave(toSave)
                    }
                }
            ) {
                Text("Save Script")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
