package com.example.data.repository

import com.example.data.local.dao.CreatorDao
import com.example.data.local.entity.IdeaEntity
import com.example.data.local.entity.NoteEntity
import com.example.data.local.entity.ResearchEntity
import com.example.data.local.entity.ResourceEntity
import com.example.data.local.entity.ScriptEntity
import com.example.data.local.entity.TaskEntity
import com.example.data.local.entity.ThumbnailPlanEntity
import com.example.data.local.entity.TitleBankEntity
import com.example.data.local.entity.VideoProjectEntity
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

data class DashboardStats(
    val totalNotes: Int = 0,
    val totalIdeas: Int = 0,
    val totalSavedTitles: Int = 0,
    val totalScripts: Int = 0,
    val totalDraftVideos: Int = 0,
    val totalPublishedVideos: Int = 0,
    val totalUpcomingVideos: Int = 0,
    val totalFavoriteNotes: Int = 0,
    val totalPinnedNotes: Int = 0,
    val totalPendingTasks: Int = 0,
    val totalCompletedTasks: Int = 0
)

class CreatorRepository(private val dao: CreatorDao) {

    // Notes
    val activeNotes: Flow<List<NoteEntity>> = dao.getActiveNotes()
    val archivedNotes: Flow<List<NoteEntity>> = dao.getArchivedNotes()
    val favoriteNotes: Flow<List<NoteEntity>> = dao.getFavoriteNotes()

    suspend fun insertNote(note: NoteEntity): Long = dao.insertNote(note)
    suspend fun updateNote(note: NoteEntity) = dao.updateNote(note)
    suspend fun deleteNote(note: NoteEntity) = dao.deleteNote(note)

    // Title Bank
    val allTitles: Flow<List<TitleBankEntity>> = dao.getAllTitles()
    suspend fun insertTitle(title: TitleBankEntity): Long = dao.insertTitle(title)
    suspend fun updateTitle(title: TitleBankEntity) = dao.updateTitle(title)
    suspend fun deleteTitle(title: TitleBankEntity) = dao.deleteTitle(title)

    // Ideas
    val allIdeas: Flow<List<IdeaEntity>> = dao.getAllIdeas()
    suspend fun insertIdea(idea: IdeaEntity): Long = dao.insertIdea(idea)
    suspend fun updateIdea(idea: IdeaEntity) = dao.updateIdea(idea)
    suspend fun deleteIdea(idea: IdeaEntity) = dao.deleteIdea(idea)

    suspend fun convertIdeaToProject(idea: IdeaEntity): Long {
        val project = VideoProjectEntity(
            title = idea.title,
            platform = idea.platform,
            category = idea.category,
            currentStage = 1, // Idea Saved
            status = "Draft",
            associatedIdeaId = idea.id,
            notes = "Converted from Idea: ${idea.description}\nTarget Audience: ${idea.targetAudience}",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        val projectId = dao.insertVideoProject(project)
        dao.updateIdea(idea.copy(status = "Converted", convertedProjectId = projectId, updatedAt = System.currentTimeMillis()))
        return projectId
    }

    // Scripts
    val allScripts: Flow<List<ScriptEntity>> = dao.getAllScripts()
    suspend fun insertScript(script: ScriptEntity): Long = dao.insertScript(script)
    suspend fun updateScript(script: ScriptEntity) = dao.updateScript(script)
    suspend fun deleteScript(script: ScriptEntity) = dao.deleteScript(script)

    // Research
    val allResearch: Flow<List<ResearchEntity>> = dao.getAllResearch()
    suspend fun insertResearch(research: ResearchEntity): Long = dao.insertResearch(research)
    suspend fun updateResearch(research: ResearchEntity) = dao.updateResearch(research)
    suspend fun deleteResearch(research: ResearchEntity) = dao.deleteResearch(research)

    // Thumbnails
    val allThumbnails: Flow<List<ThumbnailPlanEntity>> = dao.getAllThumbnailPlans()
    suspend fun insertThumbnailPlan(plan: ThumbnailPlanEntity): Long = dao.insertThumbnailPlan(plan)
    suspend fun updateThumbnailPlan(plan: ThumbnailPlanEntity) = dao.updateThumbnailPlan(plan)
    suspend fun deleteThumbnailPlan(plan: ThumbnailPlanEntity) = dao.deleteThumbnailPlan(plan)

    // Video Projects / Calendar
    val allVideoProjects: Flow<List<VideoProjectEntity>> = dao.getAllVideoProjects()
    val scheduledProjects: Flow<List<VideoProjectEntity>> = dao.getScheduledProjects()
    suspend fun insertVideoProject(project: VideoProjectEntity): Long = dao.insertVideoProject(project)
    suspend fun updateVideoProject(project: VideoProjectEntity) = dao.updateVideoProject(project)
    suspend fun deleteVideoProject(project: VideoProjectEntity) = dao.deleteVideoProject(project)

    // Tasks
    val allTasks: Flow<List<TaskEntity>> = dao.getAllTasks()
    suspend fun insertTask(task: TaskEntity): Long = dao.insertTask(task)
    suspend fun updateTask(task: TaskEntity) = dao.updateTask(task)
    suspend fun deleteTask(task: TaskEntity) = dao.deleteTask(task)

    // Resources
    val allResources: Flow<List<ResourceEntity>> = dao.getAllResources()
    suspend fun insertResource(resource: ResourceEntity): Long = dao.insertResource(resource)
    suspend fun updateResource(resource: ResourceEntity) = dao.updateResource(resource)
    suspend fun deleteResource(resource: ResourceEntity) = dao.deleteResource(resource)

    // Data Export to JSON
    suspend fun exportAllDataAsJson(): String {
        val root = JSONObject()
        root.put("version", 1)
        root.put("appName", "Creator Notes Studio")
        root.put("exportTime", System.currentTimeMillis())

        val notes = dao.getAllNotesDirect()
        val notesArray = JSONArray()
        for (n in notes) {
            val obj = JSONObject().apply {
                put("title", n.title)
                put("content", n.content)
                put("folder", n.folder)
                put("tags", n.tags)
                put("colorHex", n.colorHex)
                put("isPinned", n.isPinned)
                put("isFavorite", n.isFavorite)
                put("isArchived", n.isArchived)
                put("createdAt", n.createdAt)
                put("updatedAt", n.updatedAt)
            }
            notesArray.put(obj)
        }
        root.put("notes", notesArray)

        val titles = dao.getAllTitlesDirect()
        val titlesArray = JSONArray()
        for (t in titles) {
            val obj = JSONObject().apply {
                put("videoTitle", t.videoTitle)
                put("alternativeTitles", t.alternativeTitles)
                put("description", t.description)
                put("hashtags", t.hashtags)
                put("seoTags", t.seoTags)
                put("keywords", t.keywords)
                put("platform", t.platform)
                put("category", t.category)
                put("status", t.status)
                put("createdAt", t.createdAt)
            }
            titlesArray.put(obj)
        }
        root.put("titles", titlesArray)

        val ideas = dao.getAllIdeasDirect()
        val ideasArray = JSONArray()
        for (i in ideas) {
            val obj = JSONObject().apply {
                put("title", i.title)
                put("description", i.description)
                put("platform", i.platform)
                put("category", i.category)
                put("priority", i.priority)
                put("status", i.status)
                put("createdAt", i.createdAt)
            }
            ideasArray.put(obj)
        }
        root.put("ideas", ideasArray)

        val scripts = dao.getAllScriptsDirect()
        val scriptsArray = JSONArray()
        for (s in scripts) {
            val obj = JSONObject().apply {
                put("videoTitle", s.videoTitle)
                put("hook", s.hook)
                put("introduction", s.introduction)
                put("mainContent", s.mainContent)
                put("importantPoints", s.importantPoints)
                put("conclusion", s.conclusion)
                put("callToAction", s.callToAction)
                put("thumbnailText", s.thumbnailText)
                put("targetDuration", s.targetDuration)
                put("platform", s.platform)
                put("status", s.status)
                put("language", s.language)
                put("createdAt", s.createdAt)
            }
            scriptsArray.put(obj)
        }
        root.put("scripts", scriptsArray)

        val projects = dao.getAllProjectsDirect()
        val projectsArray = JSONArray()
        for (p in projects) {
            val obj = JSONObject().apply {
                put("title", p.title)
                put("platform", p.platform)
                put("currentStage", p.currentStage)
                put("scheduledDate", p.scheduledDate ?: 0L)
                put("status", p.status)
            }
            projectsArray.put(obj)
        }
        root.put("projects", projectsArray)

        val tasks = dao.getAllTasksDirect()
        val tasksArray = JSONArray()
        for (tk in tasks) {
            val obj = JSONObject().apply {
                put("title", tk.title)
                put("priority", tk.priority)
                put("isCompleted", tk.isCompleted)
                put("createdAt", tk.createdAt)
            }
            tasksArray.put(obj)
        }
        root.put("tasks", tasksArray)

        return root.toString(2)
    }

    // Data Import from JSON
    suspend fun importBackupJson(jsonString: String): Result<Int> {
        return try {
            val root = JSONObject(jsonString)
            var count = 0

            if (root.has("notes")) {
                val array = root.getJSONArray("notes")
                val list = mutableListOf<NoteEntity>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(
                        NoteEntity(
                            title = obj.optString("title", "Untitled Note"),
                            content = obj.optString("content", ""),
                            folder = obj.optString("folder", "General Ideas"),
                            tags = obj.optString("tags", ""),
                            colorHex = obj.optString("colorHex", "#1E3A8A"),
                            isPinned = obj.optBoolean("isPinned", false),
                            isFavorite = obj.optBoolean("isFavorite", false),
                            isArchived = obj.optBoolean("isArchived", false)
                        )
                    )
                }
                dao.insertAllNotes(list)
                count += list.size
            }

            if (root.has("titles")) {
                val array = root.getJSONArray("titles")
                val list = mutableListOf<TitleBankEntity>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(
                        TitleBankEntity(
                            videoTitle = obj.optString("videoTitle", "Untitled Title"),
                            alternativeTitles = obj.optString("alternativeTitles", ""),
                            description = obj.optString("description", ""),
                            hashtags = obj.optString("hashtags", ""),
                            seoTags = obj.optString("seoTags", ""),
                            keywords = obj.optString("keywords", ""),
                            platform = obj.optString("platform", "YouTube"),
                            category = obj.optString("category", "General"),
                            status = obj.optString("status", "Idea")
                        )
                    )
                }
                dao.insertAllTitles(list)
                count += list.size
            }

            if (root.has("ideas")) {
                val array = root.getJSONArray("ideas")
                val list = mutableListOf<IdeaEntity>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(
                        IdeaEntity(
                            title = obj.optString("title", "New Idea"),
                            description = obj.optString("description", ""),
                            platform = obj.optString("platform", "YouTube"),
                            category = obj.optString("category", "General"),
                            priority = obj.optString("priority", "Medium"),
                            status = obj.optString("status", "New")
                        )
                    )
                }
                dao.insertAllIdeas(list)
                count += list.size
            }

            if (root.has("scripts")) {
                val array = root.getJSONArray("scripts")
                val list = mutableListOf<ScriptEntity>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(
                        ScriptEntity(
                            videoTitle = obj.optString("videoTitle", "Untitled Script"),
                            hook = obj.optString("hook", ""),
                            introduction = obj.optString("introduction", ""),
                            mainContent = obj.optString("mainContent", ""),
                            importantPoints = obj.optString("importantPoints", ""),
                            conclusion = obj.optString("conclusion", ""),
                            callToAction = obj.optString("callToAction", ""),
                            thumbnailText = obj.optString("thumbnailText", ""),
                            targetDuration = obj.optString("targetDuration", "10 mins"),
                            platform = obj.optString("platform", "YouTube"),
                            status = obj.optString("status", "Draft"),
                            language = obj.optString("language", "English")
                        )
                    )
                }
                dao.insertAllScripts(list)
                count += list.size
            }

            Result.success(count)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun clearAllData() {
        dao.clearAllNotes()
        dao.clearAllTitles()
        dao.clearAllIdeas()
        dao.clearAllScripts()
        dao.clearAllResearch()
        dao.clearAllThumbnailPlans()
        dao.clearAllVideoProjects()
        dao.clearAllTasks()
        dao.clearAllResources()
    }
}
