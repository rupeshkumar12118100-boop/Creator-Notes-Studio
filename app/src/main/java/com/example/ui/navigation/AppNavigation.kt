package com.example.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Title
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.i18n.StudioStrings
import com.example.ui.planner.CreatorPlannerScreen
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
import com.example.ui.theme.StudioBorders
import com.example.ui.theme.StudioRadius
import com.example.ui.theme.StudioTheme
import com.example.ui.viewmodel.CreatorViewModel
import com.example.ui.viewmodel.ThemeMode
import kotlinx.coroutines.flow.collectLatest

enum class MainDestination(
    val route: String,
    val title: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
) {
    DASHBOARD("dashboard", "Dashboard", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    NOTES("notes", "Notes", Icons.Rounded.Description, Icons.Outlined.Description),
    IDEAS("ideas", "Ideas", Icons.Rounded.Lightbulb, Icons.Outlined.Lightbulb),
    TITLES("titles", "Titles", Icons.Rounded.Title, Icons.Outlined.Title),
    PRODUCTION("production", "Tracker", Icons.Rounded.Movie, Icons.Outlined.Movie),
    PLANNER("planner", "Planner", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth);

    fun localizedTitle(strings: StudioStrings): String = when (this) {
        DASHBOARD -> strings.navDashboard
        NOTES -> strings.navNotes
        IDEAS -> strings.navIdeas
        TITLES -> strings.navTitles
        PRODUCTION -> strings.navTracker
        PLANNER -> strings.navPlanner
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(
    isDarkTheme: Boolean,
    onToggleDarkTheme: (Boolean) -> Unit,
    viewModel: CreatorViewModel = viewModel(),
    themeMode: ThemeMode = if (isDarkTheme) ThemeMode.DARK else ThemeMode.LIGHT,
    onThemeModeChange: (ThemeMode) -> Unit = { mode ->
        onToggleDarkTheme(mode == ThemeMode.DARK)
    }
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    var currentScreen by remember { mutableStateOf("dashboard") }
    var showMoreMenu by remember { mutableStateOf(false) }

    // Dialog trigger flags across all creation screens
    var showAddNoteDialog by remember { mutableStateOf(false) }
    var showAddIdeaDialog by remember { mutableStateOf(false) }
    var showAddTitleDialog by remember { mutableStateOf(false) }
    var showAddScriptDialog by remember { mutableStateOf(false) }
    var showAddProjectDialog by remember { mutableStateOf(false) }
    var showAddResearchDialog by remember { mutableStateOf(false) }
    var showAddTaskDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.uiFeedback.collectLatest { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    if (currentScreen != "dashboard") {
        BackHandler {
            currentScreen = "dashboard"
        }
    }

    val screenTitle = when (currentScreen) {
        "dashboard" -> strings.screenTitleDashboard
        "notes" -> strings.screenTitleNotes
        "ideas" -> strings.screenTitleIdeas
        "titles" -> strings.screenTitleTitles
        "scripts" -> strings.screenTitleScripts
        "production" -> strings.screenTitleProduction
        "planner" -> strings.screenTitlePlanner
        "ai_assistant" -> strings.screenTitleAiAssistant
        "research" -> strings.screenTitleResearch
        "tasks" -> strings.screenTitleTasks
        "global_search" -> strings.screenTitleGlobalSearch
        "settings" -> strings.screenTitleSettings
        else -> strings.appTitle
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        val useRail = maxWidth >= 640.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail) {
                NavigationRail(
                    containerColor = colors.surface,
                    modifier = Modifier.fillMaxHeight(),
                    header = {
                        Box(
                            modifier = Modifier
                                .padding(top = 12.dp, bottom = 8.dp)
                                .size(40.dp)
                                .clip(RoundedCornerShape(StudioRadius.md))
                                .background(colors.primary.copy(alpha = 0.16f))
                                .border(StudioBorders.hairline, colors.primary.copy(alpha = 0.35f), RoundedCornerShape(StudioRadius.md)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = strings.appTitle,
                                tint = colors.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                ) {
                    MainDestination.entries.forEach { destination ->
                        val selected = currentScreen == destination.route
                        val destLabel = destination.localizedTitle(strings)
                        NavigationRailItem(
                            selected = selected,
                            onClick = { currentScreen = destination.route },
                            modifier = Modifier.testTag("nav_item_${destination.route}"),
                            icon = {
                                Icon(
                                    imageVector = if (selected) destination.activeIcon else destination.inactiveIcon,
                                    contentDescription = destLabel
                                )
                            },
                            label = { Text(destLabel, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = colors.primary,
                                selectedTextColor = colors.primary,
                                indicatorColor = colors.primary.copy(alpha = 0.14f),
                                unselectedIconColor = colors.textSecondary,
                                unselectedTextColor = colors.textSecondary
                            )
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    NavigationRailItem(
                        selected = currentScreen == "scripts",
                        onClick = { currentScreen = "scripts" },
                        icon = { Icon(Icons.Rounded.EditNote, contentDescription = strings.navScripts) },
                        label = { Text(strings.navScripts, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = colors.primary,
                            selectedTextColor = colors.primary,
                            indicatorColor = colors.primary.copy(alpha = 0.14f),
                            unselectedIconColor = colors.textSecondary,
                            unselectedTextColor = colors.textSecondary
                        )
                    )
                    NavigationRailItem(
                        selected = currentScreen == "settings",
                        onClick = { currentScreen = "settings" },
                        icon = { Icon(Icons.Rounded.Settings, contentDescription = strings.navSettings) },
                        label = { Text(strings.navSettings, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = colors.primary,
                            selectedTextColor = colors.primary,
                            indicatorColor = colors.primary.copy(alpha = 0.14f),
                            unselectedIconColor = colors.textSecondary,
                            unselectedTextColor = colors.textSecondary
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
                VerticalDivider(color = colors.borderSubtle, thickness = StudioBorders.hairline)
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = colors.background,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    Column {
                        TopAppBar(
                            title = {
                                Text(
                                    text = screenTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = colors.surface,
                                titleContentColor = colors.textPrimary
                            ),
                            actions = {
                                IconButton(
                                    onClick = { currentScreen = "global_search" },
                                    modifier = Modifier.testTag("app_bar_search_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = strings.actionGlobalSearch,
                                        tint = colors.textPrimary
                                    )
                                }
                                IconButton(
                                    onClick = { currentScreen = "ai_assistant" },
                                    modifier = Modifier.testTag("app_bar_ai_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = strings.actionAiAssistant,
                                        tint = colors.primary
                                    )
                                }
                                Box {
                                    IconButton(
                                        onClick = { showMoreMenu = true },
                                        modifier = Modifier.testTag("app_bar_more_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MoreVert,
                                            contentDescription = strings.actionMore,
                                            tint = colors.textPrimary
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = showMoreMenu,
                                        onDismissRequest = { showMoreMenu = false },
                                        containerColor = colors.surfaceElevated
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text(strings.menuScriptWriter) },
                                            leadingIcon = {
                                                Icon(Icons.Rounded.EditNote, contentDescription = null, tint = colors.violet)
                                            },
                                            onClick = {
                                                currentScreen = "scripts"
                                                showMoreMenu = false
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text(strings.menuResearchThumbs) },
                                            leadingIcon = {
                                                Icon(Icons.Rounded.Psychology, contentDescription = null, tint = colors.cyan)
                                            },
                                            onClick = {
                                                currentScreen = "research"
                                                showMoreMenu = false
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text(strings.menuTasksResources) },
                                            leadingIcon = {
                                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = colors.success)
                                            },
                                            onClick = {
                                                currentScreen = "tasks"
                                                showMoreMenu = false
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text(strings.menuSettingsApk) },
                                            leadingIcon = {
                                                Icon(Icons.Rounded.Settings, contentDescription = null, tint = colors.primary)
                                            },
                                            onClick = {
                                                currentScreen = "settings"
                                                showMoreMenu = false
                                            },
                                            modifier = Modifier.testTag("menu_settings_item")
                                        )
                                    }
                                }
                            }
                        )
                        HorizontalDivider(color = colors.borderSubtle, thickness = StudioBorders.hairline)
                    }
                },
                bottomBar = {
                    if (!useRail) {
                        Column(modifier = Modifier.background(colors.surface)) {
                            HorizontalDivider(color = colors.borderSubtle, thickness = StudioBorders.hairline)
                            NavigationBar(
                                modifier = Modifier.navigationBarsPadding(),
                                containerColor = colors.surface,
                                tonalElevation = 0.dp
                            ) {
                                MainDestination.entries.forEach { destination ->
                                    val selected = currentScreen == destination.route
                                    val destLabel = destination.localizedTitle(strings)
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { currentScreen = destination.route },
                                        modifier = Modifier.testTag("nav_item_${destination.route}"),
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) destination.activeIcon else destination.inactiveIcon,
                                                contentDescription = destLabel
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = destLabel,
                                                fontSize = 10.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = colors.primary,
                                            selectedTextColor = colors.primary,
                                            indicatorColor = colors.primary.copy(alpha = 0.14f),
                                            unselectedIconColor = colors.textSecondary,
                                            unselectedTextColor = colors.textSecondary
                                        )
                                    )
                                }
                            }
                        }
                    }
                },
                floatingActionButton = {
                    val fabConfig: Pair<String, () -> Unit>? = when (currentScreen) {
                        "notes" -> "fab_add_note" to { showAddNoteDialog = true }
                        "ideas" -> "fab_add_idea" to { showAddIdeaDialog = true }
                        "titles" -> "fab_add_title" to { showAddTitleDialog = true }
                        "scripts" -> "fab_add_script" to { showAddScriptDialog = true }
                        "production" -> "fab_add_project" to { showAddProjectDialog = true }
                        "research" -> "fab_add_research" to { showAddResearchDialog = true }
                        "tasks" -> "fab_add_task" to { showAddTaskDialog = true }
                        else -> null
                    }
                    if (fabConfig != null) {
                        FloatingActionButton(
                            onClick = fabConfig.second,
                            containerColor = colors.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            shape = RoundedCornerShape(StudioRadius.lg),
                            modifier = Modifier.testTag(fabConfig.first)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = strings.createNewContentDesc)
                        }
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
                            viewModel = viewModel,
                            showAddDialogInitially = showAddScriptDialog,
                            onDismissAddDialog = { showAddScriptDialog = false }
                        )
                        "production" -> ProductionTrackerScreen(
                            viewModel = viewModel,
                            showAddDialogInitially = showAddProjectDialog,
                            onDismissAddDialog = { showAddProjectDialog = false }
                        )
                        "planner" -> CreatorPlannerScreen(viewModel = viewModel)
                        "ai_assistant" -> AiAssistantScreen(
                            viewModel = viewModel,
                            onNavigateToSettings = { currentScreen = "settings" }
                        )
                        "research" -> ResearchAndThumbScreen(
                            viewModel = viewModel,
                            showAddDialogInitially = showAddResearchDialog,
                            onDismissAddDialog = { showAddResearchDialog = false }
                        )
                        "tasks" -> TaskAndResourceScreen(
                            viewModel = viewModel,
                            showAddDialogInitially = showAddTaskDialog,
                            onDismissAddDialog = { showAddTaskDialog = false }
                        )
                        "global_search" -> GlobalSearchScreen(
                            viewModel = viewModel,
                            onNavigate = { route -> currentScreen = route }
                        )
                        "settings" -> SettingsScreen(
                            viewModel = viewModel,
                            isDarkTheme = isDarkTheme,
                            onToggleDarkTheme = onToggleDarkTheme,
                            themeMode = themeMode,
                            onThemeModeChange = onThemeModeChange
                        )
                    }
                }
            }
        }
    }
}
