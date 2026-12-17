package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioFilterChip
import com.example.ui.components.StudioGradientCard
import com.example.ui.components.StudioIconBadge
import com.example.ui.components.studioTextFieldColors
import com.example.ui.i18n.AppLanguage
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.StudioBorders
import com.example.ui.theme.StudioRadius
import com.example.ui.theme.StudioSpacing
import com.example.ui.theme.StudioTheme
import com.example.ui.viewmodel.CreatorViewModel
import com.example.ui.viewmodel.ThemeMode

@Composable
fun SettingsScreen(
    viewModel: CreatorViewModel,
    isDarkTheme: Boolean,
    onToggleDarkTheme: (Boolean) -> Unit,
    themeMode: ThemeMode = if (isDarkTheme) ThemeMode.DARK else ThemeMode.LIGHT,
    onThemeModeChange: (ThemeMode) -> Unit = { mode ->
        onToggleDarkTheme(mode == ThemeMode.DARK)
    }
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    val context = LocalContext.current

    val currentLanguage by viewModel.appLanguage.collectAsState()
    val savedWeeklyGoal by viewModel.weeklyGoalTarget.collectAsState()
    val savedMonthlyGoal by viewModel.monthlyGoalTarget.collectAsState()

    var geminiApiKey by remember { mutableStateOf(viewModel.geminiService.getApiKey()) }
    var weeklyGoalInput by remember(savedWeeklyGoal) { mutableStateOf(savedWeeklyGoal.toString()) }
    var monthlyGoalInput by remember(savedMonthlyGoal) { mutableStateOf(savedMonthlyGoal.toString()) }
    var showExportDialog by remember { mutableStateOf(false) }
    var exportedJsonText by remember { mutableStateOf("") }
    var showImportDialog by remember { mutableStateOf(false) }
    var importJsonInput by remember { mutableStateOf("") }
    var showClearConfirmDialog by remember { mutableStateOf(false) }

    fun shareExportedData(json: String) {
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, json)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, strings.shareBackupChooserTitle)
        context.startActivity(shareIntent)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(StudioSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(StudioSpacing.lg)
    ) {
        // App Language / ऐप की भाषा Selector Card
        item {
            StudioCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.md)
                ) {
                    StudioIconBadge(
                        icon = Icons.Rounded.Language,
                        tint = colors.cyan,
                        size = 38.dp,
                        iconSize = 20.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.appLanguageTitle,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = strings.appLanguageSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(StudioSpacing.md))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        StudioFilterChip(
                            selected = currentLanguage == lang,
                            onClick = { viewModel.setAppLanguage(lang) },
                            label = lang.displayName,
                            selectedTint = colors.primary,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("language_chip_${lang.code}")
                        )
                    }
                }
            }
        }

        // APK Download Instructions Card (Highlighted & Preserved)
        item {
            StudioGradientCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Android,
                        contentDescription = null,
                        tint = Color(0xFF34D399),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.downloadApkTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = strings.downloadApkDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        // Appearance (Preserves Dark Theme switch + adds System/Dark/Light mode selector)
        item {
            StudioCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(StudioSpacing.md)
                    ) {
                        StudioIconBadge(
                            icon = Icons.Rounded.Palette,
                            tint = colors.primary,
                            size = 38.dp,
                            iconSize = 20.dp
                        )
                        Column {
                            Text(
                                text = strings.darkThemeTitle,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = strings.darkThemeSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }
                    Switch(
                        checked = isDarkTheme,
                        onCheckedChange = onToggleDarkTheme,
                        modifier = Modifier.testTag("dark_theme_switch")
                    )
                }

                Spacer(modifier = Modifier.height(StudioSpacing.md))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        StudioFilterChip(
                            selected = themeMode == mode,
                            onClick = { onThemeModeChange(mode) },
                            label = strings.themeModeLabel(mode),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Content Goals Configuration (Drives Dashboard Progress Rings)
        item {
            StudioCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.md)
                ) {
                    StudioIconBadge(
                        icon = Icons.Rounded.Flag,
                        tint = colors.success,
                        size = 38.dp,
                        iconSize = 20.dp
                    )
                    Column {
                        Text(
                            text = strings.dashboardGoalsTitle,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = strings.dashboardGoalsSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(StudioSpacing.md))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
                ) {
                    OutlinedTextField(
                        value = weeklyGoalInput,
                        onValueChange = { weeklyGoalInput = it.filter { ch -> ch.isDigit() } },
                        label = { Text(strings.weeklyGoalLabel) },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = monthlyGoalInput,
                        onValueChange = { monthlyGoalInput = it.filter { ch -> ch.isDigit() } },
                        label = { Text(strings.monthlyGoalLabel) },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(StudioSpacing.md))

                OutlinedButton(
                    onClick = {
                        val w = weeklyGoalInput.toIntOrNull() ?: savedWeeklyGoal
                        val m = monthlyGoalInput.toIntOrNull() ?: savedMonthlyGoal
                        viewModel.updateContentGoals(w, m)
                    },
                    shape = RoundedCornerShape(StudioRadius.sm),
                    border = BorderStroke(StudioBorders.hairline, colors.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(strings.saveContentGoalsBtn, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // AI Configuration (Preserved)
        item {
            StudioCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.md)
                ) {
                    StudioIconBadge(
                        icon = Icons.Rounded.AutoAwesome,
                        tint = colors.violet,
                        size = 38.dp,
                        iconSize = 20.dp
                    )
                    Text(
                        text = strings.geminiConfigTitle,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }

                Spacer(modifier = Modifier.height(StudioSpacing.sm))

                Text(
                    text = strings.geminiConfigDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )

                Spacer(modifier = Modifier.height(StudioSpacing.md))

                OutlinedTextField(
                    value = geminiApiKey,
                    onValueChange = { geminiApiKey = it },
                    label = { Text(strings.geminiApiKeyLabel) },
                    placeholder = { Text("AIzaSy...") },
                    colors = studioTextFieldColors(),
                    shape = RoundedCornerShape(StudioRadius.md),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(StudioSpacing.md))

                Button(
                    onClick = {
                        viewModel.geminiService.saveApiKey(geminiApiKey)
                        Toast.makeText(context, strings.apiKeySavedToast, Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(StudioRadius.sm),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(strings.saveAiConfigBtn, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Backup and Data Management (Preserved)
        item {
            StudioCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.md)
                ) {
                    StudioIconBadge(
                        icon = Icons.Rounded.Backup,
                        tint = colors.cyan,
                        size = 38.dp,
                        iconSize = 20.dp
                    )
                    Text(
                        text = strings.backupManagementTitle,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }

                Spacer(modifier = Modifier.height(StudioSpacing.sm))

                Text(
                    text = strings.backupManagementDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )

                Spacer(modifier = Modifier.height(StudioSpacing.md))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            viewModel.exportData { json ->
                                exportedJsonText = json
                                showExportDialog = true
                            }
                        },
                        shape = RoundedCornerShape(StudioRadius.sm),
                        border = BorderStroke(StudioBorders.hairline, colors.border),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.exportJsonBtn, fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            importJsonInput = ""
                            showImportDialog = true
                        },
                        shape = RoundedCornerShape(StudioRadius.sm),
                        border = BorderStroke(StudioBorders.hairline, colors.border),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.importJsonBtn, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(StudioSpacing.sm))

                Button(
                    onClick = { showClearConfirmDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.error),
                    shape = RoundedCornerShape(StudioRadius.sm),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.clearAllDataBtn, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // App Information (Preserved)
        item {
            StudioCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.md)
                ) {
                    StudioIconBadge(
                        icon = Icons.Rounded.Info,
                        tint = colors.primary,
                        size = 38.dp,
                        iconSize = 20.dp
                    )
                    Text(
                        text = strings.appInfoTitle,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }
                Spacer(modifier = Modifier.height(StudioSpacing.sm))
                Text(
                    text = strings.appVersionLine,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
                Text(
                    text = strings.appTagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
                Text(
                    text = strings.appArchLine,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
                Text(
                    text = strings.appOfflineLine,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
        }
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            containerColor = colors.surfaceElevated,
            title = { Text(strings.exportedBackupTitle, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(
                        text = strings.exportedBackupSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = exportedJsonText,
                        onValueChange = {},
                        readOnly = true,
                        textStyle = TextStyle(fontFamily = JetBrainsMonoFamily, fontSize = 11.sp),
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText(strings.exportedBackupTitle, exportedJsonText))
                        Toast.makeText(context, strings.backupJsonCopiedToast, Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.copy)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { shareExportedData(exportedJsonText) },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.share)
                }
            }
        )
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            containerColor = colors.surfaceElevated,
            title = { Text(strings.importBackupTitle, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(
                        text = strings.importBackupSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = importJsonInput,
                        onValueChange = { importJsonInput = it },
                        placeholder = { Text(strings.importJsonPlaceholder) },
                        textStyle = TextStyle(fontFamily = JetBrainsMonoFamily, fontSize = 11.sp),
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (importJsonInput.isNotBlank()) {
                            viewModel.importData(importJsonInput) { success, msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                if (success) showImportDialog = false
                            }
                        }
                    },
                    enabled = importJsonInput.isNotBlank(),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(strings.restoreBtn)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showImportDialog = false },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(strings.cancel)
                }
            }
        )
    }

    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            containerColor = colors.surfaceElevated,
            title = { Text(strings.clearAllDialogTitle, fontWeight = FontWeight.Bold) },
            text = { Text(strings.clearAllDialogMessage) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearAllData {
                            Toast.makeText(context, strings.allDataClearedToast, Toast.LENGTH_SHORT).show()
                            showClearConfirmDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.error),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(strings.yesDeleteAllBtn)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showClearConfirmDialog = false },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(strings.cancel)
                }
            }
        )
    }
}
