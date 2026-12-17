package com.example.data.repository

import com.example.data.local.dao.CreatorDao
import com.example.data.local.dao.PlannerDao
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
import com.example.data.local.entity.TaskEntity
import com.example.data.local.entity.ThumbnailPlanEntity
import com.example.data.local.entity.TitleBankEntity
import com.example.data.local.entity.TitleComponentType
import com.example.data.local.entity.UploadTargetEntity
import com.example.data.local.entity.VideoProjectEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class DashboardStats(
    val totalNotes: Int = 0,
    val totalIdeas: Int = 0,
    val totalSavedTitles: Int = 0,
    val totalScripts: Int = 0,
    val totalVideoProjects: Int = 0,
    val totalDraftVideos: Int = 0,
    val totalPublishedVideos: Int = 0,
    val totalUpcomingVideos: Int = 0,
    val totalFavoriteNotes: Int = 0,
    val totalPinnedNotes: Int = 0,
    val totalPendingTasks: Int = 0,
    val totalCompletedTasks: Int = 0
)

class CreatorRepository(
    private val dao: CreatorDao,
    private val plannerDao: PlannerDao? = null
) {

    // Notes
    val activeNotes: Flow<List<NoteEntity>> = dao.getActiveNotes()
    val archivedNotes: Flow<List<NoteEntity>> = dao.getArchivedNotes()
    val favoriteNotes: Flow<List<NoteEntity>> = dao.getFavoriteNotes()

    suspend fun insertNote(note: NoteEntity): Long = withContext(Dispatchers.IO) { dao.insertNote(note) }
    suspend fun updateNote(note: NoteEntity) = withContext(Dispatchers.IO) { dao.updateNote(note) }
    suspend fun deleteNote(note: NoteEntity) = withContext(Dispatchers.IO) { dao.deleteNote(note) }

    // Title Bank
    val allTitles: Flow<List<TitleBankEntity>> = dao.getAllTitles()
    suspend fun insertTitle(title: TitleBankEntity): Long = withContext(Dispatchers.IO) { dao.insertTitle(title) }
    suspend fun updateTitle(title: TitleBankEntity) = withContext(Dispatchers.IO) { dao.updateTitle(title) }
    suspend fun deleteTitle(title: TitleBankEntity) = withContext(Dispatchers.IO) { dao.deleteTitle(title) }

    suspend fun markFullTitlePackageUsed(
        item: TitleBankEntity,
        now: Long = System.currentTimeMillis()
    ): TitleBankEntity = withContext(Dispatchers.IO) {
        val updated = item.copy(
            isTitleUsed = true,
            isDescriptionUsed = true,
            isHashtagsUsed = true,
            isSeoTagsUsed = true,
            titleUsedAt = if (item.isTitleUsed) (item.titleUsedAt ?: now) else now,
            descriptionUsedAt = if (item.isDescriptionUsed) (item.descriptionUsedAt ?: now) else now,
            hashtagsUsedAt = if (item.isHashtagsUsed) (item.hashtagsUsedAt ?: now) else now,
            seoTagsUsedAt = if (item.isSeoTagsUsed) (item.seoTagsUsedAt ?: now) else now,
            completedUsedAt = now,
            updatedAt = now
        )
        dao.updateTitle(updated)
        updated
    }

    suspend fun toggleTitleComponentUsed(
        item: TitleBankEntity,
        component: TitleComponentType,
        used: Boolean,
        now: Long = System.currentTimeMillis()
    ): TitleBankEntity = withContext(Dispatchers.IO) {
        val intermediate = when (component) {
            TitleComponentType.TITLE -> item.copy(
                isTitleUsed = used,
                titleUsedAt = if (used) now else item.titleUsedAt
            )
            TitleComponentType.DESCRIPTION -> item.copy(
                isDescriptionUsed = used,
                descriptionUsedAt = if (used) now else item.descriptionUsedAt
            )
            TitleComponentType.HASHTAGS -> item.copy(
                isHashtagsUsed = used,
                hashtagsUsedAt = if (used) now else item.hashtagsUsedAt
            )
            TitleComponentType.SEO_TAGS -> item.copy(
                isSeoTagsUsed = used,
                seoTagsUsedAt = if (used) now else item.seoTagsUsedAt
            )
        }
        val completedAt = if (intermediate.isFullyUsed) now else intermediate.completedUsedAt
        val updated = intermediate.copy(
            completedUsedAt = completedAt,
            updatedAt = now
        )
        dao.updateTitle(updated)
        updated
    }

    suspend fun undoAllTitleUsage(
        item: TitleBankEntity,
        now: Long = System.currentTimeMillis()
    ): TitleBankEntity = withContext(Dispatchers.IO) {
        // Retain historical usage timestamps instead of erasing history
        val updated = item.copy(
            isTitleUsed = false,
            isDescriptionUsed = false,
            isHashtagsUsed = false,
            isSeoTagsUsed = false,
            updatedAt = now
        )
        dao.updateTitle(updated)
        updated
    }

    // Custom Platforms
    val allCustomPlatforms: Flow<List<CustomPlatformEntity>> = dao.getAllCustomPlatforms()

    suspend fun countTitlesForPlatform(platformName: String): Int = withContext(Dispatchers.IO) {
        dao.countTitlesForPlatform(platformName)
    }

    suspend fun addCustomPlatform(rawName: String): Result<Long> = withContext(Dispatchers.IO) {
        val trimmed = rawName.trim()
        if (trimmed.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Platform name cannot be empty"))
        }
        if (PROTECTED_BUILT_IN_PLATFORMS.any { it.equals(trimmed, ignoreCase = true) } ||
            trimmed.equals("Customize", ignoreCase = true)
        ) {
            return@withContext Result.failure(IllegalArgumentException("'$trimmed' is a built-in platform"))
        }
        if (dao.getCustomPlatformByName(trimmed) != null) {
            return@withContext Result.failure(IllegalArgumentException("Platform '$trimmed' already exists"))
        }
        val now = System.currentTimeMillis()
        val id = dao.insertCustomPlatform(
            CustomPlatformEntity(name = trimmed, createdAt = now, updatedAt = now)
        )
        Result.success(id)
    }

    suspend fun renameCustomPlatform(
        platform: CustomPlatformEntity,
        newRawName: String,
        updateAssociatedTitles: Boolean = true
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val trimmed = newRawName.trim()
        if (trimmed.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Platform name cannot be empty"))
        }
        if (PROTECTED_BUILT_IN_PLATFORMS.any { it.equals(trimmed, ignoreCase = true) } ||
            trimmed.equals("Customize", ignoreCase = true)
        ) {
            return@withContext Result.failure(IllegalArgumentException("'$trimmed' is a built-in platform"))
        }
        val conflict = dao.getCustomPlatformByName(trimmed)
        if (conflict != null && conflict.id != platform.id) {
            return@withContext Result.failure(IllegalArgumentException("Platform '$trimmed' already exists"))
        }
        val now = System.currentTimeMillis()
        dao.updateCustomPlatform(platform.copy(name = trimmed, updatedAt = now))
        if (updateAssociatedTitles && platform.name != trimmed) {
            dao.reassignTitlePlatform(platform.name, trimmed, now)
        }
        Result.success(Unit)
    }

    suspend fun deleteCustomPlatform(
        platform: CustomPlatformEntity,
        reassignToPlatform: String?
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (PROTECTED_BUILT_IN_PLATFORMS.any { it.equals(platform.name.trim(), ignoreCase = true) }) {
            return@withContext Result.failure(IllegalArgumentException("Built-in platforms cannot be deleted"))
        }
        val now = System.currentTimeMillis()
        val target = reassignToPlatform?.trim()
        if (!target.isNullOrBlank() && !target.equals(platform.name, ignoreCase = true)) {
            dao.reassignTitlePlatform(platform.name, target, now)
        }
        dao.deleteCustomPlatform(platform)
        Result.success(Unit)
    }

    companion object {
        val BUILT_IN_TITLE_PLATFORM_FILTERS = listOf("All", "BharatTube", "AtoPlay", "Soraivy", "Bideo")
        val BUILT_IN_TITLE_PLATFORMS = listOf("BharatTube", "AtoPlay", "Soraivy", "Bideo", "YouTube")
        val PROTECTED_BUILT_IN_PLATFORMS = listOf("All", "BharatTube", "AtoPlay", "Soraivy", "Bideo", "YouTube", "Custom")
    }

    // Ideas
    val allIdeas: Flow<List<IdeaEntity>> = dao.getAllIdeas()
    suspend fun insertIdea(idea: IdeaEntity): Long = withContext(Dispatchers.IO) { dao.insertIdea(idea) }
    suspend fun updateIdea(idea: IdeaEntity) = withContext(Dispatchers.IO) { dao.updateIdea(idea) }
    suspend fun deleteIdea(idea: IdeaEntity) = withContext(Dispatchers.IO) { dao.deleteIdea(idea) }

    suspend fun convertIdeaToProject(idea: IdeaEntity): Long = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val project = VideoProjectEntity(
            title = idea.title,
            platform = idea.platform,
            category = idea.category,
            currentStage = 1, // Idea Saved
            status = "Draft",
            associatedIdeaId = idea.id,
            notes = "Converted from Idea: ${idea.description}\nTarget Audience: ${idea.targetAudience}",
            createdAt = now,
            updatedAt = now
        )
        val projectId = dao.insertVideoProject(project)
        dao.updateIdea(idea.copy(status = "Converted", convertedProjectId = projectId, updatedAt = now))
        projectId
    }

    // Scripts
    val allScripts: Flow<List<ScriptEntity>> = dao.getAllScripts()
    suspend fun insertScript(script: ScriptEntity): Long = withContext(Dispatchers.IO) { dao.insertScript(script) }
    suspend fun updateScript(script: ScriptEntity) = withContext(Dispatchers.IO) { dao.updateScript(script) }
    suspend fun deleteScript(script: ScriptEntity) = withContext(Dispatchers.IO) { dao.deleteScript(script) }

    // Research
    val allResearch: Flow<List<ResearchEntity>> = dao.getAllResearch()
    suspend fun insertResearch(research: ResearchEntity): Long = withContext(Dispatchers.IO) { dao.insertResearch(research) }
    suspend fun updateResearch(research: ResearchEntity) = withContext(Dispatchers.IO) { dao.updateResearch(research) }
    suspend fun deleteResearch(research: ResearchEntity) = withContext(Dispatchers.IO) { dao.deleteResearch(research) }

    // Thumbnails
    val allThumbnails: Flow<List<ThumbnailPlanEntity>> = dao.getAllThumbnailPlans()
    suspend fun insertThumbnailPlan(plan: ThumbnailPlanEntity): Long = withContext(Dispatchers.IO) { dao.insertThumbnailPlan(plan) }
    suspend fun updateThumbnailPlan(plan: ThumbnailPlanEntity) = withContext(Dispatchers.IO) { dao.updateThumbnailPlan(plan) }
    suspend fun deleteThumbnailPlan(plan: ThumbnailPlanEntity) = withContext(Dispatchers.IO) { dao.deleteThumbnailPlan(plan) }

    // Video Projects / Calendar
    val allVideoProjects: Flow<List<VideoProjectEntity>> = dao.getAllVideoProjects()
    val scheduledProjects: Flow<List<VideoProjectEntity>> = dao.getScheduledProjects()
    suspend fun insertVideoProject(project: VideoProjectEntity): Long = withContext(Dispatchers.IO) { dao.insertVideoProject(project) }
    suspend fun updateVideoProject(project: VideoProjectEntity) = withContext(Dispatchers.IO) { dao.updateVideoProject(project) }
    suspend fun deleteVideoProject(project: VideoProjectEntity) = withContext(Dispatchers.IO) { dao.deleteVideoProject(project) }

    // Tasks
    val allTasks: Flow<List<TaskEntity>> = dao.getAllTasks()
    suspend fun insertTask(task: TaskEntity): Long = withContext(Dispatchers.IO) { dao.insertTask(task) }
    suspend fun updateTask(task: TaskEntity) = withContext(Dispatchers.IO) { dao.updateTask(task) }
    suspend fun deleteTask(task: TaskEntity) = withContext(Dispatchers.IO) { dao.deleteTask(task) }

    // Resources
    val allResources: Flow<List<ResourceEntity>> = dao.getAllResources()
    suspend fun insertResource(resource: ResourceEntity): Long = withContext(Dispatchers.IO) { dao.insertResource(resource) }
    suspend fun updateResource(resource: ResourceEntity) = withContext(Dispatchers.IO) { dao.updateResource(resource) }
    suspend fun deleteResource(resource: ResourceEntity) = withContext(Dispatchers.IO) { dao.deleteResource(resource) }

    // Data Export to JSON (runs on Dispatchers.IO, covers all studio entities + custom platforms)
    suspend fun exportAllDataAsJson(): String = withContext(Dispatchers.IO) {
        val root = JSONObject()
        root.put("version", 3)
        root.put("appName", "Creator Notes Studio")
        root.put("exportTime", System.currentTimeMillis())

        val notes = dao.getAllNotesDirect()
        val notesArray = JSONArray()
        for (n in notes) {
            notesArray.put(JSONObject().apply {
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
            })
        }
        root.put("notes", notesArray)

        val customPlatforms = dao.getAllCustomPlatformsDirect()
        val customPlatformsArray = JSONArray()
        for (cp in customPlatforms) {
            customPlatformsArray.put(JSONObject().apply {
                put("name", cp.name)
                put("createdAt", cp.createdAt)
                put("updatedAt", cp.updatedAt)
            })
        }
        root.put("customPlatforms", customPlatformsArray)

        val titles = dao.getAllTitlesDirect()
        val titlesArray = JSONArray()
        for (t in titles) {
            titlesArray.put(JSONObject().apply {
                put("videoTitle", t.videoTitle)
                put("alternativeTitles", t.alternativeTitles)
                put("description", t.description)
                put("hashtags", t.hashtags)
                put("seoTags", t.seoTags)
                put("keywords", t.keywords)
                put("platform", t.platform)
                put("category", t.category)
                put("videoLink", t.videoLink)
                put("status", t.status)
                put("notes", t.notes)
                put("createdAt", t.createdAt)
                put("updatedAt", t.updatedAt)
                put("isTitleUsed", t.isTitleUsed)
                put("isDescriptionUsed", t.isDescriptionUsed)
                put("isHashtagsUsed", t.isHashtagsUsed)
                put("isSeoTagsUsed", t.isSeoTagsUsed)
                t.titleUsedAt?.let { put("titleUsedAt", it) }
                t.descriptionUsedAt?.let { put("descriptionUsedAt", it) }
                t.hashtagsUsedAt?.let { put("hashtagsUsedAt", it) }
                t.seoTagsUsedAt?.let { put("seoTagsUsedAt", it) }
                t.completedUsedAt?.let { put("completedUsedAt", it) }
            })
        }
        root.put("titles", titlesArray)

        val ideas = dao.getAllIdeasDirect()
        val ideasArray = JSONArray()
        for (i in ideas) {
            ideasArray.put(JSONObject().apply {
                put("title", i.title)
                put("description", i.description)
                put("platform", i.platform)
                put("category", i.category)
                put("targetAudience", i.targetAudience)
                put("priority", i.priority)
                put("potentialValue", i.potentialValue)
                put("researchNotes", i.researchNotes)
                put("referenceLinks", i.referenceLinks)
                put("status", i.status)
                put("createdAt", i.createdAt)
                put("updatedAt", i.updatedAt)
            })
        }
        root.put("ideas", ideasArray)

        val scripts = dao.getAllScriptsDirect()
        val scriptsArray = JSONArray()
        for (s in scripts) {
            scriptsArray.put(JSONObject().apply {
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
                put("category", s.category)
                put("status", s.status)
                put("language", s.language)
                put("createdAt", s.createdAt)
                put("updatedAt", s.updatedAt)
            })
        }
        root.put("scripts", scriptsArray)

        val projects = dao.getAllProjectsDirect()
        val projectsArray = JSONArray()
        for (p in projects) {
            projectsArray.put(JSONObject().apply {
                put("title", p.title)
                put("platform", p.platform)
                put("category", p.category)
                put("currentStage", p.currentStage)
                put("scheduledDate", p.scheduledDate ?: 0L)
                put("status", p.status)
                put("notes", p.notes)
                put("createdAt", p.createdAt)
                put("updatedAt", p.updatedAt)
            })
        }
        root.put("projects", projectsArray)

        val tasks = dao.getAllTasksDirect()
        val tasksArray = JSONArray()
        for (tk in tasks) {
            tasksArray.put(JSONObject().apply {
                put("title", tk.title)
                put("description", tk.description)
                put("priority", tk.priority)
                put("category", tk.category)
                put("dueDate", tk.dueDate ?: 0L)
                put("isCompleted", tk.isCompleted)
                put("createdAt", tk.createdAt)
            })
        }
        root.put("tasks", tasksArray)

        val researchList = dao.getAllResearchDirect()
        val researchArray = JSONArray()
        for (r in researchList) {
            researchArray.put(JSONObject().apply {
                put("creatorName", r.creatorName)
                put("channelName", r.channelName)
                put("channelUrl", r.channelUrl)
                put("videoUrl", r.videoUrl)
                put("videoTitle", r.videoTitle)
                put("thumbnailRefUrl", r.thumbnailRefUrl)
                put("researchDate", r.researchDate)
                put("whatILearned", r.whatILearned)
                put("strongPoints", r.strongPoints)
                put("weakPoints", r.weakPoints)
                put("opportunities", r.opportunities)
                put("observations", r.observations)
                put("createdAt", r.createdAt)
            })
        }
        root.put("research", researchArray)

        val thumbnails = dao.getAllThumbnailsDirect()
        val thumbnailsArray = JSONArray()
        for (th in thumbnails) {
            thumbnailsArray.put(JSONObject().apply {
                put("videoTitle", th.videoTitle)
                put("thumbnailText", th.thumbnailText)
                put("designConcept", th.designConcept)
                put("backgroundIdea", th.backgroundIdea)
                put("facialExpressionIdea", th.facialExpressionIdea)
                put("colorCombination", th.colorCombination)
                put("referenceUrl", th.referenceUrl)
                put("designStatus", th.designStatus)
                put("createdAt", th.createdAt)
            })
        }
        root.put("thumbnails", thumbnailsArray)

        val resources = dao.getAllResourcesDirect()
        val resourcesArray = JSONArray()
        for (res in resources) {
            resourcesArray.put(JSONObject().apply {
                put("title", res.title)
                put("category", res.category)
                put("description", res.description)
                put("url", res.url)
                put("tags", res.tags)
                put("isPinned", res.isPinned)
                put("createdAt", res.createdAt)
            })
        }
        root.put("resources", resourcesArray)

        if (plannerDao != null) {
            val masterVideosArray = JSONArray()
            for (mv in plannerDao.getAllMasterVideosDirect()) {
                masterVideosArray.put(JSONObject().apply {
                    put("id", mv.id)
                    put("title", mv.title)
                    put("alternativeTitles", mv.alternativeTitles)
                    put("description", mv.description)
                    put("hashtags", mv.hashtags)
                    put("seoTags", mv.seoTags)
                    put("script", mv.script)
                    put("thumbnail", mv.thumbnail)
                    put("mainTopic", mv.mainTopic)
                    put("subtopic", mv.subtopic)
                    put("category", mv.category)
                    put("contentFormat", mv.contentFormat)
                    put("videoType", mv.videoType)
                    put("researchNotes", mv.researchNotes)
                    put("productionStatus", mv.productionStatus)
                    mv.linkedTitleId?.let { put("linkedTitleId", it) }
                    mv.linkedNoteId?.let { put("linkedNoteId", it) }
                    mv.linkedIdeaId?.let { put("linkedIdeaId", it) }
                    mv.linkedScriptId?.let { put("linkedScriptId", it) }
                    put("createdAt", mv.createdAt)
                    put("updatedAt", mv.updatedAt)
                })
            }
            root.put("masterVideos", masterVideosArray)

            val publishingArray = JSONArray()
            for (pr in plannerDao.getAllPublishingRecordsDirect()) {
                publishingArray.put(JSONObject().apply {
                    put("id", pr.id)
                    put("masterVideoId", pr.masterVideoId)
                    put("platformName", pr.platformName)
                    put("platformTitle", pr.platformTitle)
                    put("platformDescription", pr.platformDescription)
                    put("platformThumbnail", pr.platformThumbnail)
                    pr.scheduledDate?.let { put("scheduledDate", it) }
                    put("scheduledTime", pr.scheduledTime)
                    pr.publishedDate?.let { put("publishedDate", it) }
                    put("publishedTime", pr.publishedTime)
                    put("videoUrl", pr.videoUrl)
                    put("publishingStatus", pr.publishingStatus)
                    put("views", pr.views)
                    put("likes", pr.likes)
                    put("comments", pr.comments)
                    put("shares", pr.shares)
                    put("followersGained", pr.followersGained)
                    put("createdAt", pr.createdAt)
                    put("updatedAt", pr.updatedAt)
                })
            }
            root.put("platformPublishingRecords", publishingArray)

            val snapshotsArray = JSONArray()
            for (sn in plannerDao.getAllPerformanceSnapshotsDirect()) {
                snapshotsArray.put(JSONObject().apply {
                    put("publishingRecordId", sn.publishingRecordId)
                    put("masterVideoId", sn.masterVideoId)
                    put("platformName", sn.platformName)
                    put("snapshotDate", sn.snapshotDate)
                    put("views", sn.views)
                    put("likes", sn.likes)
                    put("comments", sn.comments)
                    put("shares", sn.shares)
                    put("followersGained", sn.followersGained)
                    put("previousViews", sn.previousViews)
                    put("viewsGained", sn.viewsGained)
                    put("growthPercentage", sn.growthPercentage.toDouble())
                    put("notes", sn.notes)
                    put("createdAt", sn.createdAt)
                })
            }
            root.put("performanceSnapshots", snapshotsArray)

            val calendarArray = JSONArray()
            for (ce in plannerDao.getAllCalendarEventsDirect()) {
                calendarArray.put(JSONObject().apply {
                    ce.masterVideoId?.let { put("masterVideoId", it) }
                    ce.publishingRecordId?.let { put("publishingRecordId", it) }
                    put("videoName", ce.videoName)
                    put("topic", ce.topic)
                    put("category", ce.category)
                    put("platform", ce.platform)
                    put("scheduledDate", ce.scheduledDate)
                    put("scheduledTime", ce.scheduledTime)
                    put("taskType", ce.taskType)
                    put("priority", ce.priority)
                    put("status", ce.status)
                    put("notes", ce.notes)
                    put("createdAt", ce.createdAt)
                    put("updatedAt", ce.updatedAt)
                })
            }
            root.put("calendarEvents", calendarArray)

            val targetsArray = JSONArray()
            for (ut in plannerDao.getAllUploadTargetsDirect()) {
                targetsArray.put(JSONObject().apply {
                    put("platformName", ut.platformName)
                    put("targetType", ut.targetType)
                    put("targetCount", ut.targetCount)
                    put("updatedAt", ut.updatedAt)
                })
            }
            root.put("uploadTargets", targetsArray)

            val trendsArray = JSONArray()
            for (tr in plannerDao.getAllExternalTrendsDirect()) {
                trendsArray.put(JSONObject().apply {
                    put("topicName", tr.topicName)
                    put("platform", tr.platform)
                    put("category", tr.category)
                    put("researchSource", tr.researchSource)
                    put("researchDate", tr.researchDate)
                    put("trendDescription", tr.trendDescription)
                    put("potentialAngle", tr.potentialAngle)
                    put("priority", tr.priority)
                    put("researchNotes", tr.researchNotes)
                    put("status", tr.status)
                    tr.linkedIdeaId?.let { put("linkedIdeaId", it) }
                    tr.linkedMasterVideoId?.let { put("linkedMasterVideoId", it) }
                    put("createdAt", tr.createdAt)
                    put("updatedAt", tr.updatedAt)
                })
            }
            root.put("externalTrends", trendsArray)
        }

        root.toString(2)
    }

    // Data Import from JSON (backward-compatible with v1 backups and supports all 9 entities)
    suspend fun importBackupJson(jsonString: String): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val root = JSONObject(jsonString)
            var count = 0
            val now = System.currentTimeMillis()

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
                            isArchived = obj.optBoolean("isArchived", false),
                            createdAt = obj.optLong("createdAt", now).takeIf { it > 0 } ?: now,
                            updatedAt = obj.optLong("updatedAt", now).takeIf { it > 0 } ?: now
                        )
                    )
                }
                if (list.isNotEmpty()) dao.insertAllNotes(list)
                count += list.size
            }

            if (root.has("customPlatforms")) {
                val array = root.getJSONArray("customPlatforms")
                val toInsert = mutableListOf<CustomPlatformEntity>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val name = obj.optString("name", "").trim()
                    if (name.isNotBlank() && dao.getCustomPlatformByName(name) == null) {
                        toInsert.add(
                            CustomPlatformEntity(
                                name = name,
                                createdAt = obj.optLong("createdAt", now).takeIf { it > 0L } ?: now,
                                updatedAt = obj.optLong("updatedAt", now).takeIf { it > 0L } ?: now
                            )
                        )
                    }
                }
                if (toInsert.isNotEmpty()) dao.insertAllCustomPlatforms(toInsert)
                count += toInsert.size
            }

            if (root.has("titles")) {
                val array = root.getJSONArray("titles")
                val list = mutableListOf<TitleBankEntity>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val rawCreated = obj.optLong("createdAt", 0L).takeIf { it > 0L } ?: 0L
                    val rawUpdated = obj.optLong("updatedAt", 0L).takeIf { it > 0L } ?: rawCreated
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
                            videoLink = obj.optString("videoLink", ""),
                            status = obj.optString("status", "Idea"),
                            notes = obj.optString("notes", ""),
                            createdAt = rawCreated,
                            updatedAt = rawUpdated,
                            isTitleUsed = obj.optBoolean("isTitleUsed", false),
                            isDescriptionUsed = obj.optBoolean("isDescriptionUsed", false),
                            isHashtagsUsed = obj.optBoolean("isHashtagsUsed", false),
                            isSeoTagsUsed = obj.optBoolean("isSeoTagsUsed", false),
                            titleUsedAt = obj.optLong("titleUsedAt", 0L).takeIf { it > 0L },
                            descriptionUsedAt = obj.optLong("descriptionUsedAt", 0L).takeIf { it > 0L },
                            hashtagsUsedAt = obj.optLong("hashtagsUsedAt", 0L).takeIf { it > 0L },
                            seoTagsUsedAt = obj.optLong("seoTagsUsedAt", 0L).takeIf { it > 0L },
                            completedUsedAt = obj.optLong("completedUsedAt", 0L).takeIf { it > 0L }
                        )
                    )
                }
                if (list.isNotEmpty()) dao.insertAllTitles(list)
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
                            targetAudience = obj.optString("targetAudience", ""),
                            priority = obj.optString("priority", "Medium"),
                            potentialValue = obj.optString("potentialValue", ""),
                            researchNotes = obj.optString("researchNotes", ""),
                            referenceLinks = obj.optString("referenceLinks", ""),
                            status = obj.optString("status", "New"),
                            createdAt = obj.optLong("createdAt", now).takeIf { it > 0 } ?: now,
                            updatedAt = obj.optLong("updatedAt", now).takeIf { it > 0 } ?: now
                        )
                    )
                }
                if (list.isNotEmpty()) dao.insertAllIdeas(list)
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
                            category = obj.optString("category", "General"),
                            status = obj.optString("status", "Draft"),
                            language = obj.optString("language", "English"),
                            createdAt = obj.optLong("createdAt", now).takeIf { it > 0 } ?: now,
                            updatedAt = obj.optLong("updatedAt", now).takeIf { it > 0 } ?: now
                        )
                    )
                }
                if (list.isNotEmpty()) dao.insertAllScripts(list)
                count += list.size
            }

            if (root.has("projects")) {
                val array = root.getJSONArray("projects")
                val list = mutableListOf<VideoProjectEntity>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val sched = obj.optLong("scheduledDate", 0L).takeIf { it > 0L }
                    list.add(
                        VideoProjectEntity(
                            title = obj.optString("title", "Untitled Project"),
                            platform = obj.optString("platform", "YouTube"),
                            category = obj.optString("category", "General"),
                            currentStage = obj.optInt("currentStage", 1).coerceIn(1, 8),
                            scheduledDate = sched,
                            status = obj.optString("status", "Draft"),
                            notes = obj.optString("notes", ""),
                            createdAt = obj.optLong("createdAt", now).takeIf { it > 0 } ?: now,
                            updatedAt = obj.optLong("updatedAt", now).takeIf { it > 0 } ?: now
                        )
                    )
                }
                if (list.isNotEmpty()) dao.insertAllProjects(list)
                count += list.size
            }

            if (root.has("tasks")) {
                val array = root.getJSONArray("tasks")
                val list = mutableListOf<TaskEntity>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val due = obj.optLong("dueDate", 0L).takeIf { it > 0L }
                    list.add(
                        TaskEntity(
                            title = obj.optString("title", "Untitled Task"),
                            description = obj.optString("description", ""),
                            priority = obj.optString("priority", "Medium"),
                            category = obj.optString("category", "Production"),
                            dueDate = due,
                            isCompleted = obj.optBoolean("isCompleted", false),
                            createdAt = obj.optLong("createdAt", now).takeIf { it > 0 } ?: now
                        )
                    )
                }
                if (list.isNotEmpty()) dao.insertAllTasks(list)
                count += list.size
            }

            if (root.has("research")) {
                val array = root.getJSONArray("research")
                val list = mutableListOf<ResearchEntity>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(
                        ResearchEntity(
                            creatorName = obj.optString("creatorName", "Creator"),
                            channelName = obj.optString("channelName", ""),
                            channelUrl = obj.optString("channelUrl", ""),
                            videoUrl = obj.optString("videoUrl", ""),
                            videoTitle = obj.optString("videoTitle", "Research Video"),
                            thumbnailRefUrl = obj.optString("thumbnailRefUrl", ""),
                            researchDate = obj.optString("researchDate", ""),
                            whatILearned = obj.optString("whatILearned", ""),
                            strongPoints = obj.optString("strongPoints", ""),
                            weakPoints = obj.optString("weakPoints", ""),
                            opportunities = obj.optString("opportunities", ""),
                            observations = obj.optString("observations", ""),
                            createdAt = obj.optLong("createdAt", now).takeIf { it > 0 } ?: now
                        )
                    )
                }
                if (list.isNotEmpty()) dao.insertAllResearch(list)
                count += list.size
            }

            if (root.has("thumbnails")) {
                val array = root.getJSONArray("thumbnails")
                val list = mutableListOf<ThumbnailPlanEntity>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(
                        ThumbnailPlanEntity(
                            videoTitle = obj.optString("videoTitle", "Untitled Video"),
                            thumbnailText = obj.optString("thumbnailText", ""),
                            designConcept = obj.optString("designConcept", ""),
                            backgroundIdea = obj.optString("backgroundIdea", ""),
                            facialExpressionIdea = obj.optString("facialExpressionIdea", ""),
                            colorCombination = obj.optString("colorCombination", ""),
                            referenceUrl = obj.optString("referenceUrl", ""),
                            designStatus = obj.optString("designStatus", "Concept"),
                            createdAt = obj.optLong("createdAt", now).takeIf { it > 0 } ?: now
                        )
                    )
                }
                if (list.isNotEmpty()) dao.insertAllThumbnails(list)
                count += list.size
            }

            if (root.has("resources")) {
                val array = root.getJSONArray("resources")
                val list = mutableListOf<ResourceEntity>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(
                        ResourceEntity(
                            title = obj.optString("title", "Resource"),
                            category = obj.optString("category", "Creator Tools"),
                            description = obj.optString("description", ""),
                            url = obj.optString("url", ""),
                            tags = obj.optString("tags", ""),
                            isPinned = obj.optBoolean("isPinned", false),
                            createdAt = obj.optLong("createdAt", now).takeIf { it > 0 } ?: now
                        )
                    )
                }
                if (list.isNotEmpty()) dao.insertAllResources(list)
                count += list.size
            }

            if (plannerDao != null) {
                val masterIdMap = mutableMapOf<Long, Long>()
                val recordIdMap = mutableMapOf<Long, Long>()

                if (root.has("masterVideos")) {
                    val array = root.getJSONArray("masterVideos")
                    for (i in 0 until array.length()) {
                        val obj = array.getJSONObject(i)
                        val oldId = obj.optLong("id", 0L)
                        val newId = plannerDao.insertMasterVideo(
                            MasterVideoEntity(
                                title = obj.optString("title", "Untitled Video"),
                                alternativeTitles = obj.optString("alternativeTitles", ""),
                                description = obj.optString("description", ""),
                                hashtags = obj.optString("hashtags", ""),
                                seoTags = obj.optString("seoTags", ""),
                                script = obj.optString("script", ""),
                                thumbnail = obj.optString("thumbnail", ""),
                                mainTopic = obj.optString("mainTopic", ""),
                                subtopic = obj.optString("subtopic", ""),
                                category = obj.optString("category", "General"),
                                contentFormat = obj.optString("contentFormat", "Step-by-Step Guide"),
                                videoType = obj.optString("videoType", "Long Video"),
                                researchNotes = obj.optString("researchNotes", ""),
                                productionStatus = obj.optString("productionStatus", "Idea"),
                                linkedTitleId = obj.optLong("linkedTitleId", 0L).takeIf { it > 0L },
                                linkedNoteId = obj.optLong("linkedNoteId", 0L).takeIf { it > 0L },
                                linkedIdeaId = obj.optLong("linkedIdeaId", 0L).takeIf { it > 0L },
                                linkedScriptId = obj.optLong("linkedScriptId", 0L).takeIf { it > 0L },
                                createdAt = obj.optLong("createdAt", now).takeIf { it > 0L } ?: now,
                                updatedAt = obj.optLong("updatedAt", now).takeIf { it > 0L } ?: now
                            )
                        )
                        if (oldId > 0L) masterIdMap[oldId] = newId
                        count++
                    }
                }

                if (root.has("platformPublishingRecords")) {
                    val array = root.getJSONArray("platformPublishingRecords")
                    for (i in 0 until array.length()) {
                        val obj = array.getJSONObject(i)
                        val oldRecId = obj.optLong("id", 0L)
                        val oldMasterId = obj.optLong("masterVideoId", 0L)
                        val resolvedMasterId = masterIdMap[oldMasterId] ?: continue
                        val newRecId = plannerDao.insertPublishingRecord(
                            PlatformPublishingEntity(
                                masterVideoId = resolvedMasterId,
                                platformName = obj.optString("platformName", "YouTube"),
                                platformTitle = obj.optString("platformTitle", "Untitled"),
                                platformDescription = obj.optString("platformDescription", ""),
                                platformThumbnail = obj.optString("platformThumbnail", ""),
                                scheduledDate = obj.optLong("scheduledDate", 0L).takeIf { it > 0L },
                                scheduledTime = obj.optString("scheduledTime", ""),
                                publishedDate = obj.optLong("publishedDate", 0L).takeIf { it > 0L },
                                publishedTime = obj.optString("publishedTime", ""),
                                videoUrl = obj.optString("videoUrl", ""),
                                publishingStatus = obj.optString("publishingStatus", "Planned"),
                                views = obj.optLong("views", 0L),
                                likes = obj.optLong("likes", 0L),
                                comments = obj.optLong("comments", 0L),
                                shares = obj.optLong("shares", 0L),
                                followersGained = obj.optLong("followersGained", 0L),
                                createdAt = obj.optLong("createdAt", now).takeIf { it > 0L } ?: now,
                                updatedAt = obj.optLong("updatedAt", now).takeIf { it > 0L } ?: now
                            )
                        )
                        if (oldRecId > 0L) recordIdMap[oldRecId] = newRecId
                        count++
                    }
                }

                if (root.has("performanceSnapshots")) {
                    val array = root.getJSONArray("performanceSnapshots")
                    val list = mutableListOf<PerformanceSnapshotEntity>()
                    for (i in 0 until array.length()) {
                        val obj = array.getJSONObject(i)
                        val resolvedRecId = recordIdMap[obj.optLong("publishingRecordId", 0L)] ?: continue
                        val resolvedMasterId = masterIdMap[obj.optLong("masterVideoId", 0L)] ?: continue
                        list.add(
                            PerformanceSnapshotEntity(
                                publishingRecordId = resolvedRecId,
                                masterVideoId = resolvedMasterId,
                                platformName = obj.optString("platformName", "YouTube"),
                                snapshotDate = obj.optLong("snapshotDate", now).takeIf { it > 0L } ?: now,
                                views = obj.optLong("views", 0L),
                                likes = obj.optLong("likes", 0L),
                                comments = obj.optLong("comments", 0L),
                                shares = obj.optLong("shares", 0L),
                                followersGained = obj.optLong("followersGained", 0L),
                                previousViews = obj.optLong("previousViews", 0L),
                                viewsGained = obj.optLong("viewsGained", 0L),
                                growthPercentage = obj.optDouble("growthPercentage", 0.0).toFloat(),
                                notes = obj.optString("notes", ""),
                                createdAt = obj.optLong("createdAt", now).takeIf { it > 0L } ?: now
                            )
                        )
                    }
                    if (list.isNotEmpty()) plannerDao.insertAllPerformanceSnapshots(list)
                    count += list.size
                }

                if (root.has("calendarEvents")) {
                    val array = root.getJSONArray("calendarEvents")
                    val list = mutableListOf<CalendarEventEntity>()
                    for (i in 0 until array.length()) {
                        val obj = array.getJSONObject(i)
                        val oldMv = obj.optLong("masterVideoId", 0L).takeIf { it > 0L }
                        val oldPr = obj.optLong("publishingRecordId", 0L).takeIf { it > 0L }
                        list.add(
                            CalendarEventEntity(
                                masterVideoId = oldMv?.let { masterIdMap[it] },
                                publishingRecordId = oldPr?.let { recordIdMap[it] },
                                videoName = obj.optString("videoName", "Scheduled Task"),
                                topic = obj.optString("topic", ""),
                                category = obj.optString("category", "General"),
                                platform = obj.optString("platform", "YouTube"),
                                scheduledDate = obj.optLong("scheduledDate", now).takeIf { it > 0L } ?: now,
                                scheduledTime = obj.optString("scheduledTime", "10:00"),
                                taskType = obj.optString("taskType", "Video Creation"),
                                priority = obj.optString("priority", "Medium"),
                                status = obj.optString("status", "Planned"),
                                notes = obj.optString("notes", ""),
                                createdAt = obj.optLong("createdAt", now).takeIf { it > 0L } ?: now,
                                updatedAt = obj.optLong("updatedAt", now).takeIf { it > 0L } ?: now
                            )
                        )
                    }
                    if (list.isNotEmpty()) plannerDao.insertAllCalendarEvents(list)
                    count += list.size
                }

                if (root.has("uploadTargets")) {
                    val array = root.getJSONArray("uploadTargets")
                    for (i in 0 until array.length()) {
                        val obj = array.getJSONObject(i)
                        val plat = obj.optString("platformName", "ALL")
                        val type = obj.optString("targetType", "DAILY")
                        val existing = plannerDao.getUploadTarget(plat, type)
                        plannerDao.insertUploadTarget(
                            UploadTargetEntity(
                                id = existing?.id ?: 0L,
                                platformName = plat,
                                targetType = type,
                                targetCount = obj.optInt("targetCount", 1),
                                updatedAt = obj.optLong("updatedAt", now).takeIf { it > 0L } ?: now
                            )
                        )
                        count++
                    }
                }

                if (root.has("externalTrends")) {
                    val array = root.getJSONArray("externalTrends")
                    val list = mutableListOf<ExternalTrendEntity>()
                    for (i in 0 until array.length()) {
                        val obj = array.getJSONObject(i)
                        val oldMv = obj.optLong("linkedMasterVideoId", 0L).takeIf { it > 0L }
                        list.add(
                            ExternalTrendEntity(
                                topicName = obj.optString("topicName", "Trend Topic"),
                                platform = obj.optString("platform", "YouTube"),
                                category = obj.optString("category", "General"),
                                researchSource = obj.optString("researchSource", ""),
                                researchDate = obj.optLong("researchDate", now).takeIf { it > 0L } ?: now,
                                trendDescription = obj.optString("trendDescription", ""),
                                potentialAngle = obj.optString("potentialAngle", ""),
                                priority = obj.optString("priority", "Medium"),
                                researchNotes = obj.optString("researchNotes", ""),
                                status = obj.optString("status", "New"),
                                linkedIdeaId = obj.optLong("linkedIdeaId", 0L).takeIf { it > 0L },
                                linkedMasterVideoId = oldMv?.let { masterIdMap[it] },
                                createdAt = obj.optLong("createdAt", now).takeIf { it > 0L } ?: now,
                                updatedAt = obj.optLong("updatedAt", now).takeIf { it > 0L } ?: now
                            )
                        )
                    }
                    if (list.isNotEmpty()) plannerDao.insertAllExternalTrends(list)
                    count += list.size
                }
            }

            Result.success(count)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun clearAllData() = withContext(Dispatchers.IO) {
        dao.clearAllNotes()
        dao.clearAllTitles()
        dao.clearAllCustomPlatforms()
        dao.clearAllIdeas()
        dao.clearAllScripts()
        dao.clearAllResearch()
        dao.clearAllThumbnailPlans()
        dao.clearAllVideoProjects()
        dao.clearAllTasks()
        dao.clearAllResources()
        plannerDao?.clearAllPerformanceSnapshots()
        plannerDao?.clearAllPublishingRecords()
        plannerDao?.clearAllCalendarEvents()
        plannerDao?.clearAllUploadTargets()
        plannerDao?.clearAllExternalTrends()
        plannerDao?.clearAllMasterVideos()
    }
}
