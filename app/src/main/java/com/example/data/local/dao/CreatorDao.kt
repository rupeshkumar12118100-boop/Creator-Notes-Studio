package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.CustomPlatformEntity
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

@Dao
interface CreatorDao {

    // Notes
    @Query("SELECT * FROM notes WHERE isArchived = 0 ORDER BY isPinned DESC, updatedAt DESC")
    fun getActiveNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE isArchived = 1 ORDER BY updatedAt DESC")
    fun getArchivedNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE isFavorite = 1 AND isArchived = 0 ORDER BY updatedAt DESC")
    fun getFavoriteNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getNoteById(id: Long): NoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity): Long

    @Update
    suspend fun updateNote(note: NoteEntity)

    @Delete
    suspend fun deleteNote(note: NoteEntity)

    @Query("DELETE FROM notes")
    suspend fun clearAllNotes()

    // Title Bank
    @Query("SELECT * FROM title_bank ORDER BY updatedAt DESC")
    fun getAllTitles(): Flow<List<TitleBankEntity>>

    @Query("SELECT * FROM title_bank WHERE id = :id")
    suspend fun getTitleById(id: Long): TitleBankEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTitle(title: TitleBankEntity): Long

    @Update
    suspend fun updateTitle(title: TitleBankEntity)

    @Delete
    suspend fun deleteTitle(title: TitleBankEntity)

    @Query("DELETE FROM title_bank")
    suspend fun clearAllTitles()

    @Query("SELECT COUNT(*) FROM title_bank WHERE LOWER(platform) = LOWER(:platformName)")
    suspend fun countTitlesForPlatform(platformName: String): Int

    @Query("UPDATE title_bank SET platform = :newPlatform, updatedAt = :updatedAt WHERE LOWER(platform) = LOWER(:oldPlatform)")
    suspend fun reassignTitlePlatform(oldPlatform: String, newPlatform: String, updatedAt: Long)

    // Custom Platforms (preserve user-added order)
    @Query("SELECT * FROM custom_platforms ORDER BY createdAt ASC, id ASC")
    fun getAllCustomPlatforms(): Flow<List<CustomPlatformEntity>>

    @Query("SELECT * FROM custom_platforms WHERE LOWER(name) = LOWER(:name) LIMIT 1")
    suspend fun getCustomPlatformByName(name: String): CustomPlatformEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomPlatform(platform: CustomPlatformEntity): Long

    @Update
    suspend fun updateCustomPlatform(platform: CustomPlatformEntity)

    @Delete
    suspend fun deleteCustomPlatform(platform: CustomPlatformEntity)

    @Query("DELETE FROM custom_platforms")
    suspend fun clearAllCustomPlatforms()

    // Ideas
    @Query("SELECT * FROM ideas ORDER BY updatedAt DESC")
    fun getAllIdeas(): Flow<List<IdeaEntity>>

    @Query("SELECT * FROM ideas WHERE id = :id")
    suspend fun getIdeaById(id: Long): IdeaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIdea(idea: IdeaEntity): Long

    @Update
    suspend fun updateIdea(idea: IdeaEntity)

    @Delete
    suspend fun deleteIdea(idea: IdeaEntity)

    @Query("DELETE FROM ideas")
    suspend fun clearAllIdeas()

    // Scripts
    @Query("SELECT * FROM scripts ORDER BY updatedAt DESC")
    fun getAllScripts(): Flow<List<ScriptEntity>>

    @Query("SELECT * FROM scripts WHERE id = :id")
    suspend fun getScriptById(id: Long): ScriptEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScript(script: ScriptEntity): Long

    @Update
    suspend fun updateScript(script: ScriptEntity)

    @Delete
    suspend fun deleteScript(script: ScriptEntity)

    @Query("DELETE FROM scripts")
    suspend fun clearAllScripts()

    // Research
    @Query("SELECT * FROM research ORDER BY createdAt DESC")
    fun getAllResearch(): Flow<List<ResearchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResearch(research: ResearchEntity): Long

    @Update
    suspend fun updateResearch(research: ResearchEntity)

    @Delete
    suspend fun deleteResearch(research: ResearchEntity)

    @Query("DELETE FROM research")
    suspend fun clearAllResearch()

    // Thumbnail Plans
    @Query("SELECT * FROM thumbnail_plans ORDER BY createdAt DESC")
    fun getAllThumbnailPlans(): Flow<List<ThumbnailPlanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertThumbnailPlan(plan: ThumbnailPlanEntity): Long

    @Update
    suspend fun updateThumbnailPlan(plan: ThumbnailPlanEntity)

    @Delete
    suspend fun deleteThumbnailPlan(plan: ThumbnailPlanEntity)

    @Query("DELETE FROM thumbnail_plans")
    suspend fun clearAllThumbnailPlans()

    // Video Projects / Calendar
    @Query("SELECT * FROM video_projects ORDER BY updatedAt DESC")
    fun getAllVideoProjects(): Flow<List<VideoProjectEntity>>

    @Query("SELECT * FROM video_projects WHERE scheduledDate IS NOT NULL ORDER BY scheduledDate ASC")
    fun getScheduledProjects(): Flow<List<VideoProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideoProject(project: VideoProjectEntity): Long

    @Update
    suspend fun updateVideoProject(project: VideoProjectEntity)

    @Delete
    suspend fun deleteVideoProject(project: VideoProjectEntity)

    @Query("DELETE FROM video_projects")
    suspend fun clearAllVideoProjects()

    // Tasks
    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, createdAt DESC")
    fun getAllTasks(): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("DELETE FROM tasks")
    suspend fun clearAllTasks()

    // Resources
    @Query("SELECT * FROM resources ORDER BY isPinned DESC, createdAt DESC")
    fun getAllResources(): Flow<List<ResourceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResource(resource: ResourceEntity): Long

    @Update
    suspend fun updateResource(resource: ResourceEntity)

    @Delete
    suspend fun deleteResource(resource: ResourceEntity)

    @Query("DELETE FROM resources")
    suspend fun clearAllResources()

    // Direct fetch for Backup/Restore
    @Query("SELECT * FROM notes")
    suspend fun getAllNotesDirect(): List<NoteEntity>

    @Query("SELECT * FROM title_bank")
    suspend fun getAllTitlesDirect(): List<TitleBankEntity>

    @Query("SELECT * FROM ideas")
    suspend fun getAllIdeasDirect(): List<IdeaEntity>

    @Query("SELECT * FROM scripts")
    suspend fun getAllScriptsDirect(): List<ScriptEntity>

    @Query("SELECT * FROM research")
    suspend fun getAllResearchDirect(): List<ResearchEntity>

    @Query("SELECT * FROM thumbnail_plans")
    suspend fun getAllThumbnailsDirect(): List<ThumbnailPlanEntity>

    @Query("SELECT * FROM video_projects")
    suspend fun getAllProjectsDirect(): List<VideoProjectEntity>

    @Query("SELECT * FROM tasks")
    suspend fun getAllTasksDirect(): List<TaskEntity>

    @Query("SELECT * FROM resources")
    suspend fun getAllResourcesDirect(): List<ResourceEntity>

    @Query("SELECT * FROM custom_platforms")
    suspend fun getAllCustomPlatformsDirect(): List<CustomPlatformEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllNotes(notes: List<NoteEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllCustomPlatforms(platforms: List<CustomPlatformEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllTitles(titles: List<TitleBankEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllIdeas(ideas: List<IdeaEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllScripts(scripts: List<ScriptEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllResearch(list: List<ResearchEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllThumbnails(list: List<ThumbnailPlanEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllProjects(list: List<VideoProjectEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllTasks(list: List<TaskEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllResources(list: List<ResourceEntity>)
}
