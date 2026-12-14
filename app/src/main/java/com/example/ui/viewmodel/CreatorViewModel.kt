package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.GeminiService
import com.example.data.local.AppDatabase
import com.example.data.local.entity.IdeaEntity
import com.example.data.local.entity.NoteEntity
import com.example.data.local.entity.ResearchEntity
import com.example.data.local.entity.ResourceEntity
import com.example.data.local.entity.ScriptEntity
import com.example.data.local.entity.TaskEntity
import com.example.data.local.entity.ThumbnailPlanEntity
import com.example.data.local.entity.TitleBankEntity
import com.example.data.local.entity.VideoProjectEntity
import com.example.data.repository.CreatorRepository
import com.example.data.repository.DashboardStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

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

class CreatorViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getInstance(application)
    val repository = CreatorRepository(database.creatorDao())
    val geminiService = GeminiService(application)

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

    // Computed Dashboard Stats from actual database records
    val dashboardStats: StateFlow<DashboardStats> = combine(
        activeNotes,
        allIdeas,
        allTitles,
        allScripts,
        allVideoProjects
    ) { notes, ideas, titles, scripts, projects ->
        val currentTasks = allTasks.value
        DashboardStats(
            totalNotes = notes.size,
            totalIdeas = ideas.size,
            totalSavedTitles = titles.size,
            totalScripts = scripts.size,
            totalDraftVideos = projects.count { it.status == "Draft" },
            totalPublishedVideos = projects.count { it.currentStage == 8 || it.status == "Published" },
            totalUpcomingVideos = projects.count { it.scheduledDate != null && it.scheduledDate > System.currentTimeMillis() },
            totalFavoriteNotes = notes.count { it.isFavorite },
            totalPinnedNotes = notes.count { it.isPinned },
            totalPendingTasks = currentTasks.count { !it.isCompleted },
            totalCompletedTasks = currentTasks.count { it.isCompleted }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardStats())

    // Search
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    val searchResults: StateFlow<GlobalSearchResults> = combine(
        _searchQuery,
        activeNotes,
        allIdeas,
        allTitles,
        allScripts
    ) { query, notes, ideas, titles, scripts ->
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            GlobalSearchResults()
        } else {
            val projects = allVideoProjects.value
            val research = allResearch.value
            val thumbnails = allThumbnails.value
            val tasks = allTasks.value
            GlobalSearchResults(
                notes = notes.filter { it.title.lowercase().contains(q) || it.content.lowercase().contains(q) || it.tags.lowercase().contains(q) },
                ideas = ideas.filter { it.title.lowercase().contains(q) || it.description.lowercase().contains(q) },
                titles = titles.filter { it.videoTitle.lowercase().contains(q) || it.description.lowercase().contains(q) || it.seoTags.lowercase().contains(q) },
                scripts = scripts.filter { it.videoTitle.lowercase().contains(q) || it.mainContent.lowercase().contains(q) || it.hook.lowercase().contains(q) },
                projects = projects.filter { it.title.lowercase().contains(q) || it.platform.lowercase().contains(q) },
                research = research.filter { it.videoTitle.lowercase().contains(q) || it.creatorName.lowercase().contains(q) || it.whatILearned.lowercase().contains(q) },
                thumbnails = thumbnails.filter { it.videoTitle.lowercase().contains(q) || it.thumbnailText.lowercase().contains(q) },
                tasks = tasks.filter { it.title.lowercase().contains(q) || it.description.lowercase().contains(q) }
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GlobalSearchResults())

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

    // CRUD Actions
    fun saveNote(note: NoteEntity) = viewModelScope.launch {
        if (note.id == 0L) repository.insertNote(note) else repository.updateNote(note)
    }

    fun deleteNote(note: NoteEntity) = viewModelScope.launch {
        repository.deleteNote(note)
    }

    fun toggleNotePin(note: NoteEntity) = viewModelScope.launch {
        repository.updateNote(note.copy(isPinned = !note.isPinned, updatedAt = System.currentTimeMillis()))
    }

    fun toggleNoteFavorite(note: NoteEntity) = viewModelScope.launch {
        repository.updateNote(note.copy(isFavorite = !note.isFavorite, updatedAt = System.currentTimeMillis()))
    }

    fun toggleNoteArchive(note: NoteEntity) = viewModelScope.launch {
        repository.updateNote(note.copy(isArchived = !note.isArchived, updatedAt = System.currentTimeMillis()))
    }

    // Title Bank Actions
    fun saveTitle(title: TitleBankEntity) = viewModelScope.launch {
        if (title.id == 0L) repository.insertTitle(title) else repository.updateTitle(title)
    }

    fun deleteTitle(title: TitleBankEntity) = viewModelScope.launch {
        repository.deleteTitle(title)
    }

    // Idea Bank Actions
    fun saveIdea(idea: IdeaEntity) = viewModelScope.launch {
        if (idea.id == 0L) repository.insertIdea(idea) else repository.updateIdea(idea)
    }

    fun deleteIdea(idea: IdeaEntity) = viewModelScope.launch {
        repository.deleteIdea(idea)
    }

    fun convertIdeaToProject(idea: IdeaEntity, onComplete: (Long) -> Unit = {}) = viewModelScope.launch {
        val projectId = repository.convertIdeaToProject(idea)
        onComplete(projectId)
    }

    // Script Actions
    fun saveScript(script: ScriptEntity) = viewModelScope.launch {
        if (script.id == 0L) repository.insertScript(script) else repository.updateScript(script)
    }

    fun deleteScript(script: ScriptEntity) = viewModelScope.launch {
        repository.deleteScript(script)
    }

    // Video Project Actions
    fun saveVideoProject(project: VideoProjectEntity) = viewModelScope.launch {
        if (project.id == 0L) repository.insertVideoProject(project) else repository.updateVideoProject(project)
    }

    fun updateProjectStage(project: VideoProjectEntity, newStage: Int) = viewModelScope.launch {
        val newStatus = if (newStage >= 8) "Published" else project.status
        repository.updateVideoProject(project.copy(currentStage = newStage, status = newStatus, updatedAt = System.currentTimeMillis()))
    }

    fun deleteVideoProject(project: VideoProjectEntity) = viewModelScope.launch {
        repository.deleteVideoProject(project)
    }

    // Research Actions
    fun saveResearch(research: ResearchEntity) = viewModelScope.launch {
        if (research.id == 0L) repository.insertResearch(research) else repository.updateResearch(research)
    }

    fun deleteResearch(research: ResearchEntity) = viewModelScope.launch {
        repository.deleteResearch(research)
    }

    // Thumbnail Actions
    fun saveThumbnailPlan(plan: ThumbnailPlanEntity) = viewModelScope.launch {
        if (plan.id == 0L) repository.insertThumbnailPlan(plan) else repository.updateThumbnailPlan(plan)
    }

    fun deleteThumbnailPlan(plan: ThumbnailPlanEntity) = viewModelScope.launch {
        repository.deleteThumbnailPlan(plan)
    }

    // Task Actions
    fun saveTask(task: TaskEntity) = viewModelScope.launch {
        if (task.id == 0L) repository.insertTask(task) else repository.updateTask(task)
    }

    fun toggleTaskComplete(task: TaskEntity) = viewModelScope.launch {
        repository.updateTask(task.copy(isCompleted = !task.isCompleted))
    }

    fun deleteTask(task: TaskEntity) = viewModelScope.launch {
        repository.deleteTask(task)
    }

    // Resource Actions
    fun saveResource(resource: ResourceEntity) = viewModelScope.launch {
        if (resource.id == 0L) repository.insertResource(resource) else repository.updateResource(resource)
    }

    fun deleteResource(resource: ResourceEntity) = viewModelScope.launch {
        repository.deleteResource(resource)
    }

    // Backup & Restore
    fun exportData(onResult: (String) -> Unit) = viewModelScope.launch {
        val json = repository.exportAllDataAsJson()
        onResult(json)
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
        repository.clearAllData()
        onComplete()
    }
}
