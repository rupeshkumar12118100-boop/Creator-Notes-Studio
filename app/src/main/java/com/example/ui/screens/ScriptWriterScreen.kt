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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.ScriptEntity
import com.example.ui.components.StudioBadge
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioEmptyState
import com.example.ui.components.StudioFilterChip
import com.example.ui.components.StudioSearchField
import com.example.ui.components.studioTextFieldColors
import com.example.ui.i18n.AppLanguage
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.StudioBorders
import com.example.ui.theme.StudioRadius
import com.example.ui.theme.StudioSpacing
import com.example.ui.theme.StudioTheme
import com.example.ui.viewmodel.CreatorViewModel

@Composable
fun ScriptWriterScreen(
    viewModel: CreatorViewModel,
    showAddDialogInitially: Boolean = false,
    onDismissAddDialog: () -> Unit = {}
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    val context = LocalContext.current
    val allScripts by viewModel.allScripts.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var scriptToEdit by remember { mutableStateOf<ScriptEntity?>(null) }
    var isAdding by remember { mutableStateOf(showAddDialogInitially) }
    var scriptToDelete by remember { mutableStateOf<ScriptEntity?>(null) }

    LaunchedEffect(showAddDialogInitially) {
        if (showAddDialogInitially) isAdding = true
    }

    val filteredList = remember(allScripts, searchQuery) {
        allScripts.filter { script ->
            if (searchQuery.isBlank()) true else {
                script.videoTitle.contains(searchQuery, ignoreCase = true) ||
                    script.mainContent.contains(searchQuery, ignoreCase = true) ||
                    script.hook.contains(searchQuery, ignoreCase = true)
            }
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
        Toast.makeText(context, strings.fullScriptCopiedToast, Toast.LENGTH_SHORT).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("script_writer_screen")
    ) {
        StudioSearchField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = strings.scriptsSearchPlaceholder,
            modifier = Modifier.padding(horizontal = StudioSpacing.lg, vertical = StudioSpacing.sm)
        )

        if (filteredList.isEmpty()) {
            StudioEmptyState(
                icon = Icons.Rounded.EditNote,
                title = strings.noScriptsTitle,
                subtitle = strings.scriptsEmptySubtitle,
                actionLabel = strings.writeScriptAction,
                onActionClick = { isAdding = true }
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(StudioSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(StudioSpacing.md)
            ) {
                items(filteredList, key = { it.id }) { script ->
                    val totalWords = remember(script) { calculateWords(script) }
                    val totalChars = remember(script) { calculateChars(script) }

                    StudioCard(
                        onClick = { scriptToEdit = script },
                        modifier = Modifier.testTag("script_card_${script.id}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StudioBadge(text = script.platform, color = colors.primary)
                                StudioBadge(
                                    text = strings.statusBadgeLabel(script.status),
                                    color = if (script.status.equals("Completed", true)) colors.success else colors.warning
                                )
                            }

                            Row {
                                IconButton(onClick = { scriptToEdit = script }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = strings.edit,
                                        tint = colors.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(onClick = { scriptToDelete = script }) {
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
                            text = script.videoTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )

                        if (script.hook.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = colors.cyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = strings.scriptHookLine(script.hook),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.cyan,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(StudioSpacing.sm))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.wordsCharsCount(totalWords, totalChars),
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = colors.violet,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = script.targetDuration,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.violet,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(StudioSpacing.md))

                        OutlinedButton(
                            onClick = { copyScript(script) },
                            shape = RoundedCornerShape(StudioRadius.sm),
                            border = BorderStroke(StudioBorders.hairline, colors.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 44.dp)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.copyFullScriptBtn, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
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
            containerColor = colors.surfaceElevated,
            title = { Text(strings.deleteScriptTitle, fontWeight = FontWeight.Bold) },
            text = { Text(strings.deleteScriptConfirmMessage(script.videoTitle)) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteScript(script)
                        scriptToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.error)
                ) {
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(onClick = { scriptToDelete = null }) {
                    Text(strings.cancel)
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
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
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
    var language by remember {
        mutableStateOf(script?.language ?: if (strings.language == AppLanguage.HINDI) "हिंदी" else "English")
    }
    var status by remember { mutableStateOf(script?.status ?: "Draft") }

    val liveWords = remember(hook, intro, mainContent, importantPoints, conclusion, cta) {
        ("$hook $intro $mainContent $importantPoints $conclusion $cta")
            .trim().split("\\s+".toRegex()).count { it.isNotBlank() }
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
                Text(if (script == null) strings.newScriptTitle else strings.editScriptTitle, fontWeight = FontWeight.Bold)
                StudioBadge(text = strings.wordsCount(liveWords), color = colors.primary)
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
                        label = { Text(strings.videoTitleLabel) },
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
                            label = { Text(strings.platformLabel) },
                            colors = studioTextFieldColors(),
                            shape = RoundedCornerShape(StudioRadius.md),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = language,
                            onValueChange = { language = it },
                            label = { Text(strings.languageLabel) },
                            colors = studioTextFieldColors(),
                            shape = RoundedCornerShape(StudioRadius.md),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    OutlinedTextField(
                        value = hook,
                        onValueChange = { hook = it },
                        label = { Text(strings.hookInputLabel) },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                    )
                }
                item {
                    OutlinedTextField(
                        value = intro,
                        onValueChange = { intro = it },
                        label = { Text(strings.introInputLabel) },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                    )
                }
                item {
                    OutlinedTextField(
                        value = mainContent,
                        onValueChange = { mainContent = it },
                        label = { Text(strings.mainContentInputLabel) },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                    )
                }
                item {
                    OutlinedTextField(
                        value = importantPoints,
                        onValueChange = { importantPoints = it },
                        label = { Text(strings.importantPointsInputLabel) },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = conclusion,
                        onValueChange = { conclusion = it },
                        label = { Text(strings.conclusionInputLabel) },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = cta,
                        onValueChange = { cta = it },
                        label = { Text(strings.ctaInputLabel) },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = thumbnailText,
                        onValueChange = { thumbnailText = it },
                        label = { Text(strings.thumbnailTextIdeaLabel) },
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
                            value = targetDuration,
                            onValueChange = { targetDuration = it },
                            label = { Text(strings.targetDurationLabel) },
                            colors = studioTextFieldColors(),
                            shape = RoundedCornerShape(StudioRadius.md),
                            modifier = Modifier.weight(1f)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.statusLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Draft", "Completed").forEach { s ->
                                    StudioFilterChip(
                                        selected = status.equals(s, true),
                                        onClick = { status = s },
                                        label = strings.statusBadgeLabel(s),
                                        selectedTint = if (s == "Completed") colors.success else colors.warning
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val toSave = script?.copy(
                            videoTitle = title.trim(),
                            hook = hook,
                            introduction = intro,
                            mainContent = mainContent,
                            importantPoints = importantPoints,
                            conclusion = conclusion,
                            callToAction = cta,
                            thumbnailText = thumbnailText,
                            targetDuration = targetDuration,
                            platform = platform.trim().ifBlank { "YouTube" },
                            status = status,
                            language = language.trim().ifBlank { "English" },
                            updatedAt = System.currentTimeMillis()
                        ) ?: ScriptEntity(
                            videoTitle = title.trim(),
                            hook = hook,
                            introduction = intro,
                            mainContent = mainContent,
                            importantPoints = importantPoints,
                            conclusion = conclusion,
                            callToAction = cta,
                            thumbnailText = thumbnailText,
                            targetDuration = targetDuration,
                            platform = platform.trim().ifBlank { "YouTube" },
                            status = status,
                            language = language.trim().ifBlank { "English" }
                        )
                        onSave(toSave)
                    }
                },
                enabled = title.isNotBlank(),
                shape = RoundedCornerShape(StudioRadius.sm),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(strings.saveScriptBtn)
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
