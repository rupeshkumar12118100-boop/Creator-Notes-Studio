package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.GeminiService
import com.example.data.local.AppDatabase
import com.example.data.local.entity.CustomPlatformEntity
import com.example.data.local.entity.IdeaEntity
import com.example.data.local.entity.NoteEntity
import com.example.data.local.entity.ResearchEntity
import com.example.data.local.entity.ResourceEntity
import com.example.data.local.entity.ScriptEntity
import com.example.data.local.entity.TaskEntity
import com.example.data.local.entity.ThumbnailPlanEntity
import com.example.data.local.entity.TitleBankEntity
import com.example.data.local.entity.TitleComponentType
import com.example.data.local.entity.VideoProjectEntity
import com.example.data.repository.CreatorRepository
import com.example.data.repository.DashboardStats
import com.example.ui.analytics.AnalyticsCalculator
import com.example.ui.analytics.AnalyticsFilterState
import com.example.ui.analytics.DashboardAnalyticsState
import com.example.ui.analytics.DateRangeFilter
import com.example.ui.analytics.ScreenFilterRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    DARK("Dark"),
    LIGHT("Light")
}

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Success(val content: String) : AiUiState
    data class Error(val message: String) : AiUiState
}

data class GlobalSearchResults(
    val notes: List<NoteEntity> = emptyList(),
    val ideas: List<IdeaEntity> = emptyList(),
    val titles: List<TitleBankEntity> = emptyList(),
    val scripts: List<ScriptEntity> = emptyList(),
    val projects: List<VideoProjectEntity> = emptyList(),
    val research: List<ResearchEntity> = emptyList(),
    val thumbnails: List<ThumbnailPlanEntity> = emptyList(),
    val tasks: List<TaskEntity> = emptyList()
) {
    val totalCount: Int
        get() = notes.size + ideas.size + titles.size + scripts.size + projects.size + research.size + thumbnails.size + tasks.size
}

private data class PrimaryEntitiesBundle(
    val notes: List<NoteEntity>,
    val ideas: List<IdeaEntity>,
    val titles: List<TitleBankEntity>,
    val scripts: List<ScriptEntity>,
    val projects: List<VideoProjectEntity>
)

private data class SecondaryEntitiesBundle(
    val tasks: List<TaskEntity>,
    val research: List<ResearchEntity>,
    val thumbnails: List<ThumbnailPlanEntity>,
    val resources: List<ResourceEntity>
)

@OptIn(FlowPreview::class)
class CreatorViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getInstance(application)
    val repository = CreatorRepository(database.creatorDao())
    val geminiService = GeminiService(application)

    private val studioPrefs = application.getSharedPreferences("creator_studio_prefs", Context.MODE_PRIVATE)

    // Persisted Preferences (Theme Mode & Content Goals)
    private val _themeMode = MutableStateFlow(
        ThemeMode.entries.firstOrNull {
            it.name == studioPrefs.getString("theme_mode", ThemeMode.SYSTEM.name)
        } ?: ThemeMode.SYSTEM
    )
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        studioPrefs.edit().putString("theme_mode", mode.name).apply()
    }

    private val _weeklyGoalTarget = MutableStateFlow(
        studioPrefs.getInt("weekly_goal_target", 5).coerceIn(1, 50)
    )
    val weeklyGoalTarget: StateFlow<Int> = _weeklyGoalTarget.asStateFlow()

    private val _monthlyGoalTarget = MutableStateFlow(
        studioPrefs.getInt("monthly_goal_target", 20).coerceIn(1, 200)
    )
    val monthlyGoalTarget: StateFlow<Int> = _monthlyGoalTarget.asStateFlow()

    fun updateContentGoals(weekly: Int, monthly: Int) {
        val safeWeekly = weekly.coerceIn(1, 50)
        val safeMonthly = monthly.coerceIn(1, 200)
        _weeklyGoalTarget.value = safeWeekly
        _monthlyGoalTarget.value = safeMonthly
        studioPrefs.edit()
            .putInt("weekly_goal_target", safeWeekly)
            .putInt("monthly_goal_target", safeMonthly)
            .apply()
        emitFeedback("Content goals updated")
    }

    // Operation state & feedback events
    private val _uiFeedback = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val uiFeedback: SharedFlow<String> = _uiFeedback.asSharedFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private fun emitFeedback(message: String) {
        _uiFeedback.tryEmit(message)
    }

    // Data streams
    val activeNotes: StateFlow<List<NoteEntity>> = repository.activeNotes.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val archivedNotes: StateFlow<List<NoteEntity>> = repository.archivedNotes.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val favoriteNotes: StateFlow<List<NoteEntity>> = repository.favoriteNotes.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allTitles: StateFlow<List<TitleBankEntity>> = repository.allTitles.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allCustomPlatforms: StateFlow<List<CustomPlatformEntity>> = repository.allCustomPlatforms.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allIdeas: StateFlow<List<IdeaEntity>> = repository.allIdeas.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allScripts: StateFlow<List<ScriptEntity>> = repository.allScripts.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allResearch: StateFlow<List<ResearchEntity>> = repository.allResearch.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allThumbnails: StateFlow<List<ThumbnailPlanEntity>> = repository.allThumbnails.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allVideoProjects: StateFlow<List<VideoProjectEntity>> = repository.allVideoProjects.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val scheduledProjects: StateFlow<List<VideoProjectEntity>> = repository.scheduledProjects.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allTasks: StateFlow<List<TaskEntity>> = repository.allTasks.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allResources: StateFlow<List<ResourceEntity>> = repository.allResources.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    private val primaryEntitiesFlow = combine(
        repository.activeNotes,
        repository.allIdeas,
        repository.allTitles,
        repository.allScripts,
        repository.allVideoProjects
    ) { notes, ideas, titles, scripts, projects ->
        PrimaryEntitiesBundle(notes, ideas, titles, scripts, projects)
    }

    private val secondaryEntitiesFlow = combine(
        repository.allTasks,
        repository.allResearch,
        repository.allThumbnails,
        repository.allResources
    ) { tasks, research, thumbnails, resources ->
        SecondaryEntitiesBundle(tasks, research, thumbnails, resources)
    }

    // Reactive Dashboard Stats across all tables (computed off main thread)
    val dashboardStats: StateFlow<DashboardStats> = combine(
        primaryEntitiesFlow,
        repository.allTasks
    ) { primary, tasks ->
        val now = System.currentTimeMillis()
        DashboardStats(
            totalNotes = primary.notes.size,
            totalIdeas = primary.ideas.size,
            totalSavedTitles = primary.titles.size,
            totalScripts = primary.scripts.size,
            totalVideoProjects = primary.projects.size,
            totalDraftVideos = primary.projects.count { it.status == "Draft" },
            totalPublishedVideos = primary.projects.count { it.currentStage >= 8 || it.status.equals("Published", ignoreCase = true) },
            totalUpcomingVideos = primary.projects.count { it.scheduledDate != null && it.scheduledDate > now },
            totalFavoriteNotes = primary.notes.count { it.isFavorite },
            totalPinnedNotes = primary.notes.count { it.isPinned },
            totalPendingTasks = tasks.count { !it.isCompleted },
            totalCompletedTasks = tasks.count { it.isCompleted }
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardStats())

    // Interactive Analytics Filters & Computed Analytics State
    private val _analyticsFilter = MutableStateFlow(AnalyticsFilterState())
    val analyticsFilter: StateFlow<AnalyticsFilterState> = _analyticsFilter.asStateFlow()

    fun setAnalyticsDateRange(range: DateRangeFilter) {
        _analyticsFilter.value = _analyticsFilter.value.copy(dateRange = range)
    }

    fun setAnalyticsPlatform(platform: String) {
        _analyticsFilter.value = _analyticsFilter.value.copy(selectedPlatform = platform)
    }

    fun setAnalyticsCategory(category: String) {
        _analyticsFilter.value = _analyticsFilter.value.copy(selectedCategory = category)
    }

    fun resetAnalyticsFilters() {
        _analyticsFilter.value = AnalyticsFilterState()
    }

    val analyticsState: StateFlow<DashboardAnalyticsState> = combine(
        primaryEntitiesFlow,
        combine(repository.allTasks, repository.allCustomPlatforms) { tasks, platforms -> tasks to platforms },
        _analyticsFilter,
        _weeklyGoalTarget,
        _monthlyGoalTarget
    ) { primary, (tasks, customPlatforms), filter, weeklyGoal, monthlyGoal ->
        AnalyticsCalculator.calculate(
            notes = primary.notes,
            ideas = primary.ideas,
            titles = primary.titles,
            scripts = primary.scripts,
            projects = primary.projects,
            tasks = tasks,
            filter = filter,
            weeklyGoalTarget = weeklyGoal,
            monthlyGoalTarget = monthlyGoal,
            customPlatforms = customPlatforms
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardAnalyticsState())

    // Filter Handoff from Dashboard Analytics clicks
    private val _pendingFilterRequest = MutableStateFlow<ScreenFilterRequest?>(null)
    val pendingFilterRequest: StateFlow<ScreenFilterRequest?> = _pendingFilterRequest.asStateFlow()

    fun dispatchFilterRequest(request: ScreenFilterRequest) {
        _pendingFilterRequest.value = request
    }

    fun clearFilterRequest() {
        _pendingFilterRequest.value = null
    }

    // Debounced Reactive Search across ALL tables
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    val searchResults: StateFlow<GlobalSearchResults> = combine(
        _searchQuery.debounce(180),
        primaryEntitiesFlow,
        secondaryEntitiesFlow
    ) { query, primary, secondary ->
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            GlobalSearchResults()
        } else {
            GlobalSearchResults(
                notes = primary.notes.filter {
                    it.title.lowercase().contains(q) ||
                        it.content.lowercase().contains(q) ||
                        it.tags.lowercase().contains(q) ||
                        it.folder.lowercase().contains(q)
                },
                ideas = primary.ideas.filter {
                    it.title.lowercase().contains(q) ||
                        it.description.lowercase().contains(q) ||
                        it.targetAudience.lowercase().contains(q)
                },
                titles = primary.titles.filter {
                    it.videoTitle.lowercase().contains(q) ||
                        it.description.lowercase().contains(q) ||
                        it.seoTags.lowercase().contains(q) ||
                        it.hashtags.lowercase().contains(q)
                },
                scripts = primary.scripts.filter {
                    it.videoTitle.lowercase().contains(q) ||
                        it.mainContent.lowercase().contains(q) ||
                        it.hook.lowercase().contains(q)
                },
                projects = primary.projects.filter {
                    it.title.lowercase().contains(q) ||
                        it.platform.lowercase().contains(q) ||
                        it.notes.lowercase().contains(q)
                },
                research = secondary.research.filter {
                    it.videoTitle.lowercase().contains(q) ||
                        it.creatorName.lowercase().contains(q) ||
                        it.whatILearned.lowercase().contains(q)
                },
                thumbnails = secondary.thumbnails.filter {
                    it.videoTitle.lowercase().contains(q) ||
                        it.thumbnailText.lowercase().contains(q) ||
                        it.designConcept.lowercase().contains(q)
                },
                tasks = secondary.tasks.filter {
                    it.title.lowercase().contains(q) ||
                        it.description.lowercase().contains(q) ||
                        it.category.lowercase().contains(q)
                }
            )
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GlobalSearchResults())

    // AI State
    private val _aiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiState: StateFlow<AiUiState> = _aiState.asStateFlow()

    fun resetAiState() {
        _aiState.value = AiUiState.Idle
    }

    fun generateAiContent(
        tool: String,
        topic: String,
        platform: String,
        language: String,
        targetAudience: String,
        category: String,
        tone: String,
        additionalInstructions: String
    ) {
        if (_aiState.value is AiUiState.Loading) return
        viewModelScope.launch {
            _aiState.value = AiUiState.Loading
            val result = geminiService.generateContent(
                tool = tool,
                topic = topic,
                platform = platform,
                language = language,
                targetAudience = targetAudience,
                category = category,
                tone = tone,
                additionalInstructions = additionalInstructions
            )
            result.onSuccess {
                _aiState.value = AiUiState.Success(it)
            }.onFailure {
                _aiState.value = AiUiState.Error(it.message ?: "Failed to generate content")
            }
        }
    }

    private inline fun runSafely(
        successMessage: String? = null,
        crossinline block: suspend () -> Unit
    ) {
        viewModelScope.launch {
            if (_isBusy.value) return@launch
            _isBusy.value = true
            try {
                block()
                if (successMessage != null) emitFeedback(successMessage)
            } catch (e: Exception) {
                emitFeedback(e.message ?: "Operation failed")
            } finally {
                _isBusy.value = false
            }
        }
    }

    // CRUD Actions
    fun saveNote(note: NoteEntity) = runSafely(if (note.id == 0L) "Note created" else "Note updated") {
        if (note.id == 0L) repository.insertNote(note) else repository.updateNote(note)
    }

    fun deleteNote(note: NoteEntity) = runSafely("Note deleted") {
        repository.deleteNote(note)
    }

    fun toggleNotePin(note: NoteEntity) = viewModelScope.launch {
        try {
            repository.updateNote(note.copy(isPinned = !note.isPinned, updatedAt = System.currentTimeMillis()))
        } catch (e: Exception) {
            emitFeedback(e.message ?: "Could not update pin state")
        }
    }

    fun toggleNoteFavorite(note: NoteEntity) = viewModelScope.launch {
        try {
            repository.updateNote(note.copy(isFavorite = !note.isFavorite, updatedAt = System.currentTimeMillis()))
        } catch (e: Exception) {
            emitFeedback(e.message ?: "Could not update favorite state")
        }
    }

    fun toggleNoteArchive(note: NoteEntity) = viewModelScope.launch {
        try {
            val next = !note.isArchived
            repository.updateNote(note.copy(isArchived = next, updatedAt = System.currentTimeMillis()))
            emitFeedback(if (next) "Note archived" else "Note restored")
        } catch (e: Exception) {
            emitFeedback(e.message ?: "Could not update archive state")
        }
    }

    // Title Bank Actions
    fun saveTitle(title: TitleBankEntity) = runSafely(if (title.id == 0L) "Title package saved" else "Title package updated") {
        if (title.id == 0L) repository.insertTitle(title) else repository.updateTitle(title)
    }

    fun deleteTitle(title: TitleBankEntity) = runSafely("Title package deleted") {
        repository.deleteTitle(title)
    }

    fun markFullTitlePackageUsed(item: TitleBankEntity) = viewModelScope.launch {
        try {
            repository.markFullTitlePackageUsed(item)
            emitFeedback("Marked title package as Used")
        } catch (e: Exception) {
            emitFeedback(e.message ?: "Could not update usage status")
        }
    }

    fun toggleTitleComponentUsed(
        item: TitleBankEntity,
        component: TitleComponentType,
        used: Boolean
    ) = viewModelScope.launch {
        try {
            repository.toggleTitleComponentUsed(item, component, used)
        } catch (e: Exception) {
            emitFeedback(e.message ?: "Could not update component usage")
        }
    }

    fun undoAllTitleUsage(item: TitleBankEntity) = viewModelScope.launch {
        try {
            repository.undoAllTitleUsage(item)
            emitFeedback("Reverted to Unused (usage history retained)")
        } catch (e: Exception) {
            emitFeedback(e.message ?: "Could not revert usage status")
        }
    }

    // Custom Platform Management Actions
    fun addCustomPlatform(name: String, onResult: (Boolean, String) -> Unit = { _, _ -> }) = viewModelScope.launch {
        val result = repository.addCustomPlatform(name)
        result.onSuccess {
            val trimmed = name.trim()
            emitFeedback("Added platform '$trimmed'")
            onResult(true, "Added platform '$trimmed'")
        }.onFailure { err ->
            val msg = err.message ?: "Could not add platform"
            emitFeedback(msg)
            onResult(false, msg)
        }
    }

    fun renameCustomPlatform(
        platform: CustomPlatformEntity,
        newName: String,
        updateAssociatedTitles: Boolean = true,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) = viewModelScope.launch {
        val result = repository.renameCustomPlatform(platform, newName, updateAssociatedTitles)
        result.onSuccess {
            val trimmed = newName.trim()
            emitFeedback("Updated platform to '$trimmed'")
            onResult(true, "Updated platform to '$trimmed'")
        }.onFailure { err ->
            val msg = err.message ?: "Could not update platform"
            emitFeedback(msg)
            onResult(false, msg)
        }
    }

    fun deleteCustomPlatform(
        platform: CustomPlatformEntity,
        reassignToPlatform: String?,
        onComplete: () -> Unit = {}
    ) = viewModelScope.launch {
        val result = repository.deleteCustomPlatform(platform, reassignToPlatform)
        result.onSuccess {
            val suffix = if (!reassignToPlatform.isNullOrBlank()) {
                "Records reassigned to $reassignToPlatform."
            } else {
                "Existing records preserved."
            }
            emitFeedback("Deleted '${platform.name}'. $suffix")
            onComplete()
        }.onFailure { err ->
            emitFeedback(err.message ?: "Could not delete platform")
        }
    }

    // Idea Bank Actions
    fun saveIdea(idea: IdeaEntity) = runSafely(if (idea.id == 0L) "Idea saved" else "Idea updated") {
        if (idea.id == 0L) repository.insertIdea(idea) else repository.updateIdea(idea)
    }

    fun deleteIdea(idea: IdeaEntity) = runSafely("Idea deleted") {
        repository.deleteIdea(idea)
    }

    fun convertIdeaToProject(idea: IdeaEntity, onComplete: (Long) -> Unit = {}) = viewModelScope.launch {
        try {
            val projectId = repository.convertIdeaToProject(idea)
            onComplete(projectId)
        } catch (e: Exception) {
            emitFeedback(e.message ?: "Could not convert idea")
        }
    }

    // Script Actions
    fun saveScript(script: ScriptEntity) = runSafely(if (script.id == 0L) "Script saved" else "Script updated") {
        if (script.id == 0L) repository.insertScript(script) else repository.updateScript(script)
    }

    fun deleteScript(script: ScriptEntity) = runSafely("Script deleted") {
        repository.deleteScript(script)
    }

    // Video Project Actions
    fun saveVideoProject(project: VideoProjectEntity) = runSafely(if (project.id == 0L) "Project created" else "Project updated") {
        if (project.id == 0L) repository.insertVideoProject(project) else repository.updateVideoProject(project)
    }

    fun updateProjectStage(project: VideoProjectEntity, newStage: Int) = viewModelScope.launch {
        try {
            val clamped = newStage.coerceIn(1, 8)
            val newStatus = if (clamped >= 8) "Published" else if (project.status == "Published") "Scheduled" else project.status
            repository.updateVideoProject(
                project.copy(
                    currentStage = clamped,
                    status = newStatus,
                    updatedAt = System.currentTimeMillis()
                )
            )
        } catch (e: Exception) {
            emitFeedback(e.message ?: "Failed to update stage")
        }
    }

    fun deleteVideoProject(project: VideoProjectEntity) = runSafely("Project deleted") {
        repository.deleteVideoProject(project)
    }

    // Research Actions
    fun saveResearch(research: ResearchEntity) = runSafely(if (research.id == 0L) "Research added" else "Research updated") {
        if (research.id == 0L) repository.insertResearch(research) else repository.updateResearch(research)
    }

    fun deleteResearch(research: ResearchEntity) = runSafely("Research deleted") {
        repository.deleteResearch(research)
    }

    // Thumbnail Actions
    fun saveThumbnailPlan(plan: ThumbnailPlanEntity) = runSafely(if (plan.id == 0L) "Thumbnail plan saved" else "Thumbnail plan updated") {
        if (plan.id == 0L) repository.insertThumbnailPlan(plan) else repository.updateThumbnailPlan(plan)
    }

    fun deleteThumbnailPlan(plan: ThumbnailPlanEntity) = runSafely("Thumbnail plan deleted") {
        repository.deleteThumbnailPlan(plan)
    }

    // Task Actions
    fun saveTask(task: TaskEntity) = runSafely(if (task.id == 0L) "Task added" else "Task updated") {
        if (task.id == 0L) repository.insertTask(task) else repository.updateTask(task)
    }

    fun toggleTaskComplete(task: TaskEntity) = viewModelScope.launch {
        try {
            repository.updateTask(task.copy(isCompleted = !task.isCompleted))
        } catch (e: Exception) {
            emitFeedback(e.message ?: "Failed to update task")
        }
    }

    fun deleteTask(task: TaskEntity) = runSafely("Task deleted") {
        repository.deleteTask(task)
    }

    // Resource Actions
    fun saveResource(resource: ResourceEntity) = runSafely(if (resource.id == 0L) "Resource added" else "Resource updated") {
        if (resource.id == 0L) repository.insertResource(resource) else repository.updateResource(resource)
    }

    fun deleteResource(resource: ResourceEntity) = runSafely("Resource deleted") {
        repository.deleteResource(resource)
    }

    // Backup & Restore
    fun exportData(onResult: (String) -> Unit) = viewModelScope.launch {
        try {
            val json = repository.exportAllDataAsJson()
            onResult(json)
        } catch (e: Exception) {
            emitFeedback(e.message ?: "Export failed")
        }
    }

    fun importData(json: String, onResult: (Boolean, String) -> Unit) = viewModelScope.launch {
        val res = repository.importBackupJson(json)
        res.onSuccess { count ->
            onResult(true, "Successfully restored $count items.")
        }.onFailure { err ->
            onResult(false, err.message ?: "Failed to parse backup JSON")
        }
    }

    fun clearAllData(onComplete: () -> Unit) = viewModelScope.launch {
        try {
            repository.clearAllData()
            onComplete()
        } catch (e: Exception) {
            emitFeedback(e.message ?: "Failed to clear data")
        }
    }
}
