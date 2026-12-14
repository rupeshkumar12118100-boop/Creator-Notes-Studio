package com.example.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GlobalSearchScreen
import com.example.ui.screens.IdeaBankScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.ProductionTrackerScreen
import com.example.ui.screens.ResearchAndThumbScreen
import com.example.ui.screens.ScriptWriterScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TaskAndResourceScreen
import com.example.ui.screens.TitleBankScreen
import com.example.ui.theme.PrimaryPurple
import com.example.ui.viewmodel.CreatorViewModel

enum class MainDestination(val route: String, val title: String, val icon: ImageVector) {
    DASHBOARD("dashboard", "Dashboard", Icons.Default.Dashboard),
    NOTES("notes", "Notes", Icons.Default.Description),
    IDEAS("ideas", "Ideas", Icons.Default.Lightbulb),
    TITLES("titles", "Titles", Icons.Default.Title),
    PRODUCTION("production", "Tracker", Icons.Default.Movie)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(
    isDarkTheme: Boolean,
    onToggleDarkTheme: (Boolean) -> Unit,
    viewModel: CreatorViewModel = viewModel()
) {
    var currentScreen by remember { mutableStateOf("dashboard") }
    var showMoreMenu by remember { mutableStateOf(false) }

    // Dialog trigger flags when opened from quick actions
    var showAddNoteDialog by remember { mutableStateOf(false) }
    var showAddIdeaDialog by remember { mutableStateOf(false) }
    var showAddTitleDialog by remember { mutableStateOf(false) }

    // Intercept back presses on secondary screens
    if (currentScreen != "dashboard") {
        BackHandler {
            currentScreen = "dashboard"
        }
    }

    val screenTitle = when (currentScreen) {
        "dashboard" -> "Creator Notes Studio"
        "notes" -> "Quick Notes"
        "ideas" -> "Video Idea Bank"
        "titles" -> "Title & Description Bank"
        "scripts" -> "Video Script Writer"
        "production" -> "Production & Calendar"
        "ai_assistant" -> "Gemini AI Assistant"
        "research" -> "Research & Thumbnails"
        "tasks" -> "Tasks & Resources"
        "global_search" -> "Search Studio"
        "settings" -> "Settings & APK"
        else -> "Creator Notes Studio"
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = screenTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                ),
                actions = {
                    IconButton(
                        onClick = { currentScreen = "global_search" },
                        modifier = Modifier.testTag("app_bar_search_button")
                    ) {
                        Icon(Icons.Default.Search, contentDescription = "Global Search")
                    }
                    IconButton(
                        onClick = { currentScreen = "ai_assistant" },
                        modifier = Modifier.testTag("app_bar_ai_button")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "AI Assistant", tint = PrimaryPurple)
                    }
                    Box {
                        IconButton(onClick = { showMoreMenu = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "More")
                        }
                        DropdownMenu(
                            expanded = showMoreMenu,
                            onDismissRequest = { showMoreMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Video Script Writer") },
                                onClick = {
                                    currentScreen = "scripts"
                                    showMoreMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Research & Thumbnails") },
                                onClick = {
                                    currentScreen = "research"
                                    showMoreMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Tasks & Resources") },
                                onClick = {
                                    currentScreen = "tasks"
                                    showMoreMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Settings & APK Download") },
                                onClick = {
                                    currentScreen = "settings"
                                    showMoreMenu = false
                                }
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier.navigationBarsPadding(),
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                MainDestination.values().forEach { destination ->
                    NavigationBarItem(
                        selected = currentScreen == destination.route,
                        onClick = { currentScreen = destination.route },
                        icon = {
                            Icon(destination.icon, contentDescription = destination.title)
                        },
                        label = { Text(destination.title, fontSize = 11.sp) }
                    )
                }
            }
        },
        floatingActionButton = {
            // Contextual FAB based on screen
            when (currentScreen) {
                "notes" -> {
                    FloatingActionButton(
                        onClick = { showAddNoteDialog = true },
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("fab_add_note")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Create Note")
                    }
                }
                "ideas" -> {
                    FloatingActionButton(
                        onClick = { showAddIdeaDialog = true },
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("fab_add_idea")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Capture Idea")
                    }
                }
                "titles" -> {
                    FloatingActionButton(
                        onClick = { showAddTitleDialog = true },
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("fab_add_title")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Save Title")
                    }
                }
                "scripts" -> {
                    FloatingActionButton(
                        onClick = { currentScreen = "scripts" },
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "New Script")
                    }
                }
                else -> {}
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                "dashboard" -> DashboardScreen(
                    viewModel = viewModel,
                    onNavigate = { route -> currentScreen = route },
                    onOpenAddNote = {
                        currentScreen = "notes"
                        showAddNoteDialog = true
                    },
                    onOpenAddIdea = {
                        currentScreen = "ideas"
                        showAddIdeaDialog = true
                    },
                    onOpenAddTitle = {
                        currentScreen = "titles"
                        showAddTitleDialog = true
                    }
                )
                "notes" -> NotesScreen(
                    viewModel = viewModel,
                    showAddDialogInitially = showAddNoteDialog,
                    onDismissAddDialog = { showAddNoteDialog = false }
                )
                "ideas" -> IdeaBankScreen(
                    viewModel = viewModel,
                    showAddDialogInitially = showAddIdeaDialog,
                    onDismissAddDialog = { showAddIdeaDialog = false }
                )
                "titles" -> TitleBankScreen(
                    viewModel = viewModel,
                    showAddDialogInitially = showAddTitleDialog,
                    onDismissAddDialog = { showAddTitleDialog = false }
                )
                "scripts" -> ScriptWriterScreen(
                    viewModel = viewModel
                )
                "production" -> ProductionTrackerScreen(
                    viewModel = viewModel
                )
                "ai_assistant" -> AiAssistantScreen(
                    viewModel = viewModel,
                    onNavigateToSettings = { currentScreen = "settings" }
                )
                "research" -> ResearchAndThumbScreen(
                    viewModel = viewModel
                )
                "tasks" -> TaskAndResourceScreen(
                    viewModel = viewModel
                )
                "global_search" -> GlobalSearchScreen(
                    viewModel = viewModel,
                    onNavigate = { route -> currentScreen = route }
                )
                "settings" -> SettingsScreen(
                    viewModel = viewModel,
                    isDarkTheme = isDarkTheme,
                    onToggleDarkTheme = onToggleDarkTheme
                )
            }
        }
    }
}
