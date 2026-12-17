package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.GeminiService
import com.example.data.local.AppDatabase
import com.example.data.local.entity.CalendarEventEntity
import com.example.data.local.entity.CustomPlatformEntity
import com.example.data.local.entity.ExternalTrendEntity
import com.example.data.local.entity.IdeaEntity
import com.example.data.local.entity.MasterVideoEntity
import com.example.data.local.entity.NoteEntity
import com.example.data.local.entity.PerformanceSnapshotEntity
import com.example.data.local.entity.PlatformPublishingEntity
import com.example.data.local.entity.ResearchEntity
import com.example.data.local.entity.ResourceEntity
import com.example.data.local.entity.ScriptEntity
import com.example.data.local.entity.TargetPeriodType
import com.example.data.local.entity.TaskEntity
import com.example.data.local.entity.ThumbnailPlanEntity
import com.example.data.local.entity.TitleBankEntity
import com.example.data.local.entity.TitleComponentType
import com.example.data.local.entity.UploadTargetEntity
import com.example.data.local.entity.VideoProjectEntity
import com.example.data.repository.CreatorRepository
import com.example.data.repository.DashboardStats
import com.example.data.repository.PlannerRepository
import com.example.ui.analytics.AnalyticsCalculator
import com.example.ui.analytics.AnalyticsFilterState
import com.example.ui.analytics.DashboardAnalyticsState
import com.example.ui.analytics.DateRangeFilter
import com.example.ui.analytics.ScreenFilterRequest
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.PlannerStrings
import com.example.ui.i18n.StudioStrings
import com.example.ui.i18n.plannerStringsForLanguage
import com.example.ui.i18n.stringsForLanguage
import com.example.ui.planner.PlannerAnalyticsEngine
import com.example.ui.planner.PlannerDashboardState
import com.example.ui.planner.SmartRecommendationEngine
import com.example.ui.planner.SmartRecommendationItem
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

private data class AnalyticsPrefsBundle(
    val filter: AnalyticsFilterState,
    val weeklyGoal: Int,
    val monthlyGoal: Int,
    val language: AppLanguage
)

private data class PlannerCoreBundle(
    val masterVideos: List<MasterVideoEntity>,
    val publishingRecords: List<PlatformPublishingEntity>,
    val snapshots: List<PerformanceSnapshotEntity>,
    val calendarEvents: List<CalendarEventEntity>,
    val uploadTargets: List<UploadTargetEntity>
)

private data class PlannerMetaBundle(
    val trends: List<ExternalTrendEntity>,
    val customPlatforms: List<CustomPlatformEntity>,
    val selectedPlatform: String,
    val selectedVideoFilterId: Long?,
    val language: AppLanguage
)

@OptIn(FlowPreview::class)
class CreatorViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getInstance(application)
    val repository = CreatorRepository(database.creatorDao(), database.plannerDao())
    val plannerRepository = PlannerRepository(database.plannerDao(), database.creatorDao())
    val geminiService = GeminiService(application)

    private val studioPrefs = application.getSharedPreferences("creator_studio_prefs", Context.MODE_PRIVATE)

    // Persisted Preferences (App Language, Theme Mode & Content Goals)
    private val _appLanguage = MutableStateFlow(
        AppLanguage.fromCode(studioPrefs.getString("app_language", null))
    )
    val appLanguage: StateFlow<AppLanguage> = _appLanguage.asStateFlow()

    private val currentStrings: StudioStrings
        get() = stringsForLanguage(_appLanguage.value)

    private val currentPlannerStrings: PlannerStrings
        get() = plannerStringsForLanguage(_appLanguage.value)

    fun setAppLanguage(language: AppLanguage) {
        if (_appLanguage.value == language) return
        _appLanguage.value = language
        studioPrefs.edit().putString("app_language", language.code).apply()
        emitFeedback(stringsForLanguage(language).languageChangedFeedback(language))
    }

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
        emitFeedback(currentStrings.feedbackGoalsUpdated)
    }

    private val _titleBankTopCollapsed = MutableStateFlow(
        studioPrefs.getBoolean("title_bank_top_collapsed", false)
    )
    val titleBankTopCollapsed: StateFlow<Boolean> = _titleBankTopCollapsed.asStateFlow()

    fun setTitleBankTopCollapsed(collapsed: Boolean) {
        if (_titleBankTopCollapsed.value == collapsed) return
        _titleBankTopCollapsed.value = collapsed
        studioPrefs.edit().putBoolean("title_bank_top_collapsed", collapsed).apply()
    }

    fun toggleTitleBankTopCollapsed() {
        setTitleBankTopCollapsed(!_titleBankTopCollapsed.value)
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

    // Creator Planner Data Streams
    val allMasterVideos: StateFlow<List<MasterVideoEntity>> = plannerRepository.allMasterVideos.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allPublishingRecords: StateFlow<List<PlatformPublishingEntity>> = plannerRepository.allPublishingRecords.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allPerformanceSnapshots: StateFlow<List<PerformanceSnapshotEntity>> = plannerRepository.allPerformanceSnapshots.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allCalendarEvents: StateFlow<List<CalendarEventEntity>> = plannerRepository.allCalendarEvents.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allUploadTargets: StateFlow<List<UploadTargetEntity>> = plannerRepository.allUploadTargets.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allExternalTrends: StateFlow<List<ExternalTrendEntity>> = plannerRepository.allExternalTrends.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    private val _selectedIntelligencePlatform = MutableStateFlow("YouTube")
    val selectedIntelligencePlatform: StateFlow<String> = _selectedIntelligencePlatform.asStateFlow()

    fun setSelectedIntelligencePlatform(platform: String) {
        _selectedIntelligencePlatform.value = platform
    }

    private val _selectedPerformanceVideoId = MutableStateFlow<Long?>(null)
    val selectedPerformanceVideoId: StateFlow<Long?> = _selectedPerformanceVideoId.asStateFlow()

    fun setSelectedPerformanceVideoId(masterVideoId: Long?) {
        _selectedPerformanceVideoId.value = masterVideoId
    }

    private val plannerCoreFlow = combine(
        plannerRepository.allMasterVideos,
        plannerRepository.allPublishingRecords,
        plannerRepository.allPerformanceSnapshots,
        plannerRepository.allCalendarEvents,
        plannerRepository.allUploadTargets
    ) { masterVideos, records, snapshots, events, targets ->
        PlannerCoreBundle(masterVideos, records, snapshots, events, targets)
    }

    private val plannerMetaFlow = combine(
        plannerRepository.allExternalTrends,
        repository.allCustomPlatforms,
        _selectedIntelligencePlatform,
        _selectedPerformanceVideoId,
        _appLanguage
    ) { trends, customPlatforms, selectedPlatform, selectedVideoId, lang ->
        PlannerMetaBundle(trends, customPlatforms, selectedPlatform, selectedVideoId, lang)
    }

    val plannerDashboardState: StateFlow<PlannerDashboardState> = combine(
        plannerCoreFlow,
        plannerMetaFlow
    ) { core, meta ->
        val pStrings = plannerStringsForLanguage(meta.language)
        val platforms = PlannerAnalyticsEngine.collectAvailablePlatforms(
            customPlatforms = meta.customPlatforms.map { it.name },
            records = core.publishingRecords,
            events = core.calendarEvents,
            targets = core.uploadTargets
        )
        val activePlatform = if (platforms.any { it.equals(meta.selectedPlatform, ignoreCase = true) }) {
            meta.selectedPlatform
        } else {
            platforms.firstOrNull() ?: "YouTube"
        }
        val now = System.currentTimeMillis()
        PlannerDashboardState(
            availablePlatforms = platforms,
            overview = PlannerAnalyticsEngine.buildOverviewStats(
                masterVideos = core.masterVideos,
                publishingRecords = core.publishingRecords,
                calendarEvents = core.calendarEvents,
                uploadTargets = core.uploadTargets,
                strings = pStrings,
                nowMillis = now
            ),
            selectedPlatformReport = PlannerAnalyticsEngine.buildPlatformAnalytics(
                selectedPlatform = activePlatform,
                masterVideos = core.masterVideos,
                publishingRecords = core.publishingRecords,
                snapshots = core.snapshots,
                nowMillis = now
            ),
            targetProgressList = PlannerAnalyticsEngine.buildTargetProgressList(
                platforms = platforms,
                publishingRecords = core.publishingRecords,
                uploadTargets = core.uploadTargets,
                nowMillis = now
            ),
            queues = PlannerAnalyticsEngine.buildQueues(
                masterVideos = core.masterVideos,
                publishingRecords = core.publishingRecords,
                calendarEvents = core.calendarEvents,
                nowMillis = now
            ),
            recommendationReport = SmartRecommendationEngine.analyzeAndRecommend(
                masterVideos = core.masterVideos,
                publishingRecords = core.publishingRecords,
                snapshots = core.snapshots,
                strings = pStrings
            ),
            comparisonRows = PlannerAnalyticsEngine.buildComparisonRows(
                masterVideos = core.masterVideos,
                publishingRecords = core.publishingRecords,
                snapshots = core.snapshots
            ),
            trendSummaryPoints = PlannerAnalyticsEngine.buildSnapshotTrendLine(
                snapshots = core.snapshots,
                filterMasterVideoId = meta.selectedVideoFilterId
            ),
            activeTrendsCount = meta.trends.count { it.status != "Completed" && it.status != "Expired" }
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlannerDashboardState())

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

    private val analyticsPrefsFlow = combine(
        _analyticsFilter,
        _weeklyGoalTarget,
        _monthlyGoalTarget,
        _appLanguage
    ) { filter, weeklyGoal, monthlyGoal, language ->
        AnalyticsPrefsBundle(filter, weeklyGoal, monthlyGoal, language)
    }

    val analyticsState: StateFlow<DashboardAnalyticsState> = combine(
        primaryEntitiesFlow,
        combine(repository.allTasks, repository.allCustomPlatforms) { tasks, platforms -> tasks to platforms },
        analyticsPrefsFlow
    ) { primary, (tasks, customPlatforms), prefs ->
        AnalyticsCalculator.calculate(
            notes = primary.notes,
            ideas = primary.ideas,
            titles = primary.titles,
            scripts = primary.scripts,
            projects = primary.projects,
            tasks = tasks,
            filter = prefs.filter,
            weeklyGoalTarget = prefs.weeklyGoal,
            monthlyGoalTarget = prefs.monthlyGoal,
            customPlatforms = customPlatforms,
            strings = stringsForLanguage(prefs.language)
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
                _aiState.value = AiUiState.Error(it.message ?: currentStrings.feedbackOperationFailed)
            }
        }
    }

    private fun localizePlatformError(raw: String?, platformName: String = ""): String {
        val strings = currentStrings
        val trimmed = platformName.trim()
        return when {
            raw == null -> strings.feedbackOperationFailed
            raw.contains("cannot be empty", ignoreCase = true) -> strings.feedbackPlatformEmpty
            raw.contains("built-in platform", ignoreCase = true) && raw.contains("deleted", ignoreCase = true) ->
                strings.feedbackBuiltInProtected
            raw.contains("built-in platform", ignoreCase = true) ->
                strings.builtInPlatformError(trimmed)
            raw.contains("already exists", ignoreCase = true) ->
                strings.platformAlreadyExistsError(trimmed)
            else -> raw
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
                emitFeedback(e.message ?: currentStrings.feedbackOperationFailed)
            } finally {
                _isBusy.value = false
            }
        }
    }

    // CRUD Actions
    fun saveNote(note: NoteEntity) = runSafely(
        if (note.id == 0L) currentStrings.feedbackNoteCreated else currentStrings.feedbackNoteUpdated
    ) {
        if (note.id == 0L) repository.insertNote(note) else repository.updateNote(note)
    }

    fun deleteNote(note: NoteEntity) = runSafely(currentStrings.feedbackNoteDeleted) {
        repository.deleteNote(note)
    }

    fun toggleNotePin(note: NoteEntity) = viewModelScope.launch {
        try {
            repository.updateNote(note.copy(isPinned = !note.isPinned, updatedAt = System.currentTimeMillis()))
        } catch (e: Exception) {
            emitFeedback(e.message ?: currentStrings.feedbackOperationFailed)
        }
    }

    fun toggleNoteFavorite(note: NoteEntity) = viewModelScope.launch {
        try {
            repository.updateNote(note.copy(isFavorite = !note.isFavorite, updatedAt = System.currentTimeMillis()))
        } catch (e: Exception) {
            emitFeedback(e.message ?: currentStrings.feedbackOperationFailed)
        }
    }

    fun toggleNoteArchive(note: NoteEntity) = viewModelScope.launch {
        try {
            val next = !note.isArchived
            repository.updateNote(note.copy(isArchived = next, updatedAt = System.currentTimeMillis()))
            emitFeedback(if (next) currentStrings.feedbackNoteArchived else currentStrings.feedbackNoteRestored)
        } catch (e: Exception) {
            emitFeedback(e.message ?: currentStrings.feedbackOperationFailed)
        }
    }

    // Title Bank Actions
    fun saveTitle(title: TitleBankEntity) = runSafely(
        if (title.id == 0L) currentStrings.feedbackTitleSaved else currentStrings.feedbackTitleUpdated
    ) {
        if (title.id == 0L) repository.insertTitle(title) else repository.updateTitle(title)
    }

    fun deleteTitle(title: TitleBankEntity) = runSafely(currentStrings.feedbackTitleDeleted) {
        repository.deleteTitle(title)
    }

    fun markFullTitlePackageUsed(item: TitleBankEntity) = viewModelScope.launch {
        try {
            repository.markFullTitlePackageUsed(item)
            emitFeedback(currentStrings.feedbackTitleMarkedUsed)
        } catch (e: Exception) {
            emitFeedback(e.message ?: currentStrings.feedbackOperationFailed)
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
            emitFeedback(e.message ?: currentStrings.feedbackOperationFailed)
        }
    }

    fun undoAllTitleUsage(item: TitleBankEntity) = viewModelScope.launch {
        try {
            repository.undoAllTitleUsage(item)
            emitFeedback(currentStrings.feedbackTitleRevertedUnused)
        } catch (e: Exception) {
            emitFeedback(e.message ?: currentStrings.feedbackOperationFailed)
        }
    }

    // Custom Platform Management Actions
    fun addCustomPlatform(name: String, onResult: (Boolean, String) -> Unit = { _, _ -> }) = viewModelScope.launch {
        val result = repository.addCustomPlatform(name)
        result.onSuccess {
            val trimmed = name.trim()
            val msg = currentStrings.addedPlatformFeedback(trimmed)
            emitFeedback(msg)
            onResult(true, msg)
        }.onFailure { err ->
            val msg = localizePlatformError(err.message, name)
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
            val msg = currentStrings.updatedPlatformFeedback(trimmed)
            emitFeedback(msg)
            onResult(true, msg)
        }.onFailure { err ->
            val msg = localizePlatformError(err.message, newName)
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
            emitFeedback(currentStrings.deletedPlatformFeedback(platform.name, reassignToPlatform))
            onComplete()
        }.onFailure { err ->
            emitFeedback(localizePlatformError(err.message, platform.name))
        }
    }

    // Idea Bank Actions
    fun saveIdea(idea: IdeaEntity) = runSafely(
        if (idea.id == 0L) currentStrings.feedbackIdeaSaved else currentStrings.feedbackIdeaUpdated
    ) {
        if (idea.id == 0L) repository.insertIdea(idea) else repository.updateIdea(idea)
    }

    fun deleteIdea(idea: IdeaEntity) = runSafely(currentStrings.feedbackIdeaDeleted) {
        repository.deleteIdea(idea)
    }

    fun convertIdeaToProject(idea: IdeaEntity, onComplete: (Long) -> Unit = {}) = viewModelScope.launch {
        try {
            val projectId = repository.convertIdeaToProject(idea)
            onComplete(projectId)
        } catch (e: Exception) {
            emitFeedback(e.message ?: currentStrings.feedbackOperationFailed)
        }
    }

    // Script Actions
    fun saveScript(script: ScriptEntity) = runSafely(
        if (script.id == 0L) currentStrings.feedbackScriptSaved else currentStrings.feedbackScriptUpdated
    ) {
        if (script.id == 0L) repository.insertScript(script) else repository.updateScript(script)
    }

    fun deleteScript(script: ScriptEntity) = runSafely(currentStrings.feedbackScriptDeleted) {
        repository.deleteScript(script)
    }

    // Video Project Actions
    fun saveVideoProject(project: VideoProjectEntity) = runSafely(
        if (project.id == 0L) currentStrings.feedbackProjectCreated else currentStrings.feedbackProjectUpdated
    ) {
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
            emitFeedback(e.message ?: currentStrings.feedbackOperationFailed)
        }
    }

    fun deleteVideoProject(project: VideoProjectEntity) = runSafely(currentStrings.feedbackProjectDeleted) {
        repository.deleteVideoProject(project)
    }

    // Research Actions
    fun saveResearch(research: ResearchEntity) = runSafely(
        if (research.id == 0L) currentStrings.feedbackResearchAdded else currentStrings.feedbackResearchUpdated
    ) {
        if (research.id == 0L) repository.insertResearch(research) else repository.updateResearch(research)
    }

    fun deleteResearch(research: ResearchEntity) = runSafely(currentStrings.feedbackResearchDeleted) {
        repository.deleteResearch(research)
    }

    // Thumbnail Actions
    fun saveThumbnailPlan(plan: ThumbnailPlanEntity) = runSafely(
        if (plan.id == 0L) currentStrings.feedbackThumbSaved else currentStrings.feedbackThumbUpdated
    ) {
        if (plan.id == 0L) repository.insertThumbnailPlan(plan) else repository.updateThumbnailPlan(plan)
    }

    fun deleteThumbnailPlan(plan: ThumbnailPlanEntity) = runSafely(currentStrings.feedbackThumbDeleted) {
        repository.deleteThumbnailPlan(plan)
    }

    // Task Actions
    fun saveTask(task: TaskEntity) = runSafely(
        if (task.id == 0L) currentStrings.feedbackTaskAdded else currentStrings.feedbackTaskUpdated
    ) {
        if (task.id == 0L) repository.insertTask(task) else repository.updateTask(task)
    }

    fun toggleTaskComplete(task: TaskEntity) = viewModelScope.launch {
        try {
            repository.updateTask(task.copy(isCompleted = !task.isCompleted))
        } catch (e: Exception) {
            emitFeedback(e.message ?: currentStrings.feedbackOperationFailed)
        }
    }

    fun deleteTask(task: TaskEntity) = runSafely(currentStrings.feedbackTaskDeleted) {
        repository.deleteTask(task)
    }

    // Resource Actions
    fun saveResource(resource: ResourceEntity) = runSafely(
        if (resource.id == 0L) currentStrings.feedbackResourceAdded else currentStrings.feedbackResourceUpdated
    ) {
        if (resource.id == 0L) repository.insertResource(resource) else repository.updateResource(resource)
    }

    fun deleteResource(resource: ResourceEntity) = runSafely(currentStrings.feedbackResourceDeleted) {
        repository.deleteResource(resource)
    }

    // Backup & Restore
    fun exportData(onResult: (String) -> Unit) = viewModelScope.launch {
        try {
            val json = repository.exportAllDataAsJson()
            onResult(json)
        } catch (e: Exception) {
            emitFeedback(e.message ?: currentStrings.feedbackOperationFailed)
        }
    }

    fun importData(json: String, onResult: (Boolean, String) -> Unit) = viewModelScope.launch {
        val res = repository.importBackupJson(json)
        res.onSuccess { count ->
            onResult(true, currentStrings.restoredItemsFeedback(count))
        }.onFailure { err ->
            onResult(false, err.message ?: currentStrings.feedbackOperationFailed)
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

    // ==================== CREATOR PLANNER ACTIONS ====================

    fun saveMasterVideo(video: MasterVideoEntity, onSaved: (Long) -> Unit = {}) = viewModelScope.launch {
        try {
            val savedId = plannerRepository.saveMasterVideo(video)
            emitFeedback(currentPlannerStrings.fbMasterVideoSaved)
            onSaved(savedId)
        } catch (e: Exception) {
            emitFeedback(e.message ?: currentStrings.feedbackOperationFailed)
        }
    }

    fun deleteMasterVideo(video: MasterVideoEntity) = runSafely(currentPlannerStrings.fbMasterVideoDeleted) {
        plannerRepository.deleteMasterVideo(video)
    }

    fun createMasterVideoFromIdea(idea: IdeaEntity, onSaved: (Long) -> Unit = {}) = viewModelScope.launch {
        try {
            val id = plannerRepository.createMasterVideoFromIdea(idea)
            emitFeedback(currentPlannerStrings.fbMasterVideoCreatedFromIdea)
            onSaved(id)
        } catch (e: Exception) {
            emitFeedback(e.message ?: currentStrings.feedbackOperationFailed)
        }
    }

    fun createMasterVideoFromTitle(titleItem: TitleBankEntity, onSaved: (Long) -> Unit = {}) = viewModelScope.launch {
        try {
            val id = plannerRepository.createMasterVideoFromTitle(titleItem)
            emitFeedback(currentPlannerStrings.fbMasterVideoCreatedFromTitle)
            onSaved(id)
        } catch (e: Exception) {
            emitFeedback(e.message ?: currentStrings.feedbackOperationFailed)
        }
    }

    fun savePublishingRecord(record: PlatformPublishingEntity, onSaved: (Long) -> Unit = {}) = viewModelScope.launch {
        try {
            val id = plannerRepository.savePublishingRecord(record)
            emitFeedback(currentPlannerStrings.fbPublishRecordSaved)
            onSaved(id)
        } catch (e: Exception) {
            emitFeedback(e.message ?: currentStrings.feedbackOperationFailed)
        }
    }

    fun deletePublishingRecord(record: PlatformPublishingEntity) = runSafely(currentPlannerStrings.fbPublishRecordDeleted) {
        plannerRepository.deletePublishingRecord(record)
    }

    fun confirmPublishingRecordPublished(record: PlatformPublishingEntity) = runSafely(currentPlannerStrings.fbMarkedPublished) {
        plannerRepository.confirmPublishingRecordPublished(record)
    }

    fun recordPerformanceSnapshot(
        record: PlatformPublishingEntity,
        views: Long,
        likes: Long,
        comments: Long,
        shares: Long,
        followersGained: Long,
        notes: String = ""
    ) = runSafely(currentPlannerStrings.fbSnapshotSaved) {
        plannerRepository.recordPerformanceSnapshot(
            record = record,
            newViews = views,
            newLikes = likes,
            newComments = comments,
            newShares = shares,
            newFollowersGained = followersGained,
            notes = notes
        )
    }

    fun saveCalendarEvent(event: CalendarEventEntity) = runSafely(currentPlannerStrings.fbCalendarEventSaved) {
        plannerRepository.saveCalendarEvent(event)
    }

    fun rescheduleCalendarEvent(event: CalendarEventEntity, newDateMillis: Long, newTime: String = event.scheduledTime) =
        runSafely(currentPlannerStrings.fbCalendarEventRescheduled) {
            plannerRepository.rescheduleCalendarEvent(event, newDateMillis, newTime)
        }

    fun confirmCalendarEventPublished(event: CalendarEventEntity) = runSafely(currentPlannerStrings.fbMarkedPublished) {
        plannerRepository.confirmCalendarEventPublished(event)
    }

    fun deleteCalendarEvent(event: CalendarEventEntity) = runSafely(currentPlannerStrings.fbCalendarEventDeleted) {
        plannerRepository.deleteCalendarEvent(event)
    }

    fun saveUploadTarget(platformName: String, periodType: TargetPeriodType, targetCount: Int) =
        runSafely(currentPlannerStrings.fbTargetSaved) {
            plannerRepository.upsertUploadTarget(platformName, periodType, targetCount)
        }

    fun deleteUploadTarget(target: UploadTargetEntity) = runSafely(currentPlannerStrings.fbTargetDeleted) {
        plannerRepository.deleteUploadTarget(target)
    }

    fun saveExternalTrend(trend: ExternalTrendEntity) = runSafely(currentPlannerStrings.fbTrendSaved) {
        plannerRepository.saveExternalTrend(trend)
    }

    fun deleteExternalTrend(trend: ExternalTrendEntity) = runSafely(currentPlannerStrings.fbTrendDeleted) {
        plannerRepository.deleteExternalTrend(trend)
    }

    fun convertTrendToIdea(trend: ExternalTrendEntity) = runSafely(currentPlannerStrings.fbConvertedToIdea) {
        plannerRepository.convertTrendToIdea(trend)
    }

    fun convertTrendToMasterVideo(trend: ExternalTrendEntity) = runSafely(currentPlannerStrings.fbTrendConvertedToVideo) {
        plannerRepository.convertTrendToMasterVideo(trend)
    }

    fun convertRecommendationToIdea(item: SmartRecommendationItem) = runSafely(currentPlannerStrings.fbConvertedToIdea) {
        plannerRepository.convertRecommendationToIdea(item)
    }

    fun convertRecommendationToTitle(item: SmartRecommendationItem) = runSafely(currentPlannerStrings.fbConvertedToTitle) {
        plannerRepository.convertRecommendationToTitle(item)
    }

    fun convertRecommendationToScript(item: SmartRecommendationItem) = runSafely(currentPlannerStrings.fbConvertedToScript) {
        plannerRepository.convertRecommendationToScript(item)
    }

    fun convertRecommendationToVideoProject(item: SmartRecommendationItem) = runSafely(currentPlannerStrings.fbConvertedToProject) {
        plannerRepository.convertRecommendationToVideoProject(item)
    }

    fun convertRecommendationToCalendarSchedule(item: SmartRecommendationItem) = runSafely(currentPlannerStrings.fbConvertedToCalendar) {
        plannerRepository.convertRecommendationToCalendarSchedule(item)
    }
}
