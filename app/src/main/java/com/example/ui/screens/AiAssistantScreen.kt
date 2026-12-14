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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import com.example.data.local.entity.NoteEntity
import com.example.data.local.entity.TitleBankEntity
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioFilterChip
import com.example.ui.components.StudioIconBadge
import com.example.ui.components.studioTextFieldColors
import com.example.ui.theme.StudioBorders
import com.example.ui.theme.StudioRadius
import com.example.ui.theme.StudioSpacing
import com.example.ui.theme.StudioTheme
import com.example.ui.viewmodel.AiUiState
import com.example.ui.viewmodel.CreatorViewModel

val aiToolsList = listOf(
    "Generate YouTube Titles",
    "Generate Video Hooks",
    "Generate Video Ideas",
    "Generate Descriptions",
    "Suggest SEO Keywords",
    "Suggest Hashtags",
    "Suggest Thumbnail Text",
    "Generate Video Scripts",
    "Improve Existing Titles",
    "Improve Descriptions",
    "Analyze Content Ideas"
)

val aiToneList = listOf("Engaging", "High Energy", "Professional", "Curious", "Humorous", "Educational")

@Composable
fun AiAssistantScreen(
    viewModel: CreatorViewModel,
    onNavigateToSettings: () -> Unit
) {
    val colors = StudioTheme.colors
    val context = LocalContext.current
    val aiState by viewModel.aiState.collectAsState()

    var selectedTool by remember { mutableStateOf("Generate YouTube Titles") }
    var topic by remember { mutableStateOf("") }
    var platform by remember { mutableStateOf("YouTube") }
    var language by remember { mutableStateOf("English") }
    var targetAudience by remember { mutableStateOf("Tech & Digital Creators") }
    var category by remember { mutableStateOf("Tech & Tutorials") }
    var tone by remember { mutableStateOf("Engaging") }
    var instructions by remember { mutableStateOf("") }

    var editableResult by remember { mutableStateOf("") }

    LaunchedEffect(aiState) {
        if (aiState is AiUiState.Success) {
            editableResult = (aiState as AiUiState.Success).content
        }
    }

    fun copyText(text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("AI Generated Content", text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "Copied to clipboard!", Toast.LENGTH_SHORT).show()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ai_assistant_screen"),
        contentPadding = PaddingValues(StudioSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(StudioSpacing.md)
    ) {
        item {
            StudioCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(StudioSpacing.md)
                    ) {
                        StudioIconBadge(
                            icon = Icons.Rounded.AutoAwesome,
                            tint = colors.violet,
                            size = 42.dp,
                            iconSize = 22.dp
                        )
                        Column {
                            Text(
                                text = "Gemini Creator Assistant",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Generate viral titles, hooks, SEO keywords, and scripts.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }

                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "AI Settings",
                            tint = colors.primary
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Select Creator Tool",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)) {
                items(aiToolsList, key = { it }) { tool ->
                    StudioFilterChip(
                        selected = selectedTool == tool,
                        onClick = { selectedTool = tool },
                        label = tool,
                        selectedTint = colors.primary
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = topic,
                onValueChange = { topic = it },
                label = { Text("Topic / Video Concept / Draft Title") },
                placeholder = { Text("e.g. How I Built a Creator App with Gemini") },
                colors = studioTextFieldColors(),
                shape = RoundedCornerShape(StudioRadius.md),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_topic_input")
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
                    value = language,
                    onValueChange = { language = it },
                    label = { Text("Language") },
                    placeholder = { Text("English / Hindi") },
                    colors = studioTextFieldColors(),
                    shape = RoundedCornerShape(StudioRadius.md),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = targetAudience,
                    onValueChange = { targetAudience = it },
                    label = { Text("Target Audience") },
                    colors = studioTextFieldColors(),
                    shape = RoundedCornerShape(StudioRadius.md),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category") },
                    colors = studioTextFieldColors(),
                    shape = RoundedCornerShape(StudioRadius.md),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Text(
                text = "Desired Tone",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.textSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)) {
                items(aiToneList, key = { it }) { t ->
                    StudioFilterChip(
                        selected = tone == t,
                        onClick = { tone = t },
                        label = t,
                        selectedTint = colors.violet
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = instructions,
                onValueChange = { instructions = it },
                label = { Text("Additional Custom Instructions (Optional)") },
                placeholder = { Text("e.g. Keep under 60 chars, emphasize high CTR") },
                colors = studioTextFieldColors(),
                shape = RoundedCornerShape(StudioRadius.md),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Button(
                onClick = {
                    viewModel.generateAiContent(
                        tool = selectedTool,
                        topic = topic,
                        platform = platform,
                        language = language,
                        targetAudience = targetAudience,
                        category = category,
                        tone = tone,
                        additionalInstructions = instructions
                    )
                },
                shape = RoundedCornerShape(StudioRadius.md),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 50.dp)
                    .testTag("ai_generate_button"),
                enabled = aiState !is AiUiState.Loading
            ) {
                if (aiState is AiUiState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generating with AI...")
                } else {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generate Results", fontWeight = FontWeight.Bold)
                }
            }
        }

        when (val state = aiState) {
            is AiUiState.Success -> {
                val currentText = editableResult.ifEmpty { state.content }
                item {
                    StudioCard(borderColor = colors.success.copy(alpha = 0.45f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = colors.success,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Generated Output (Editable)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                            }
                            IconButton(onClick = { copyText(currentText) }) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = "Copy",
                                    tint = colors.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = currentText,
                            onValueChange = { editableResult = it },
                            colors = studioTextFieldColors(),
                            shape = RoundedCornerShape(StudioRadius.md),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                        )

                        Spacer(modifier = Modifier.height(StudioSpacing.md))

                        Text(
                            text = "Save Output Directly To:",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    viewModel.saveNote(
                                        NoteEntity(
                                            title = "$selectedTool: ${topic.ifBlank { "Creator Output" }}",
                                            content = currentText,
                                            folder = "General Ideas",
                                            tags = "AI, $platform"
                                        )
                                    )
                                    Toast.makeText(context, "Saved to Quick Notes!", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(StudioRadius.sm),
                                border = BorderStroke(StudioBorders.hairline, colors.border),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp)
                            ) {
                                Text("Notes", fontSize = 12.sp)
                            }

                            OutlinedButton(
                                onClick = {
                                    viewModel.saveIdea(
                                        IdeaEntity(
                                            title = topic.ifBlank { "AI Video Concept" },
                                            description = currentText,
                                            platform = platform,
                                            category = category,
                                            priority = "High"
                                        )
                                    )
                                    Toast.makeText(context, "Saved to Idea Bank!", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(StudioRadius.sm),
                                border = BorderStroke(StudioBorders.hairline, colors.border),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp)
                            ) {
                                Text("Ideas", fontSize = 12.sp)
                            }

                            OutlinedButton(
                                onClick = {
                                    viewModel.saveTitle(
                                        TitleBankEntity(
                                            videoTitle = topic.ifBlank { "AI Generated Title" },
                                            description = currentText,
                                            platform = platform,
                                            category = category
                                        )
                                    )
                                    Toast.makeText(context, "Saved to Title Bank!", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(StudioRadius.sm),
                                border = BorderStroke(StudioBorders.hairline, colors.border),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp)
                            ) {
                                Text("Titles", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            is AiUiState.Error -> {
                item {
                    StudioCard(borderColor = colors.error.copy(alpha = 0.5f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = colors.error,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "AI Notice: ${state.message}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.error
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tip: You can add your Gemini API key in Settings -> AI Configuration to enable cloud AI, or use offline creator formulas.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }

            else -> {}
        }
    }
}
