package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CreatorStudioTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: CreatorRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = CreatorRepository(db.creatorDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `json export and import preserves all nine studio modules`() = runTest {
        repository.insertNote(NoteEntity(title = "Test Note", content = "Body", folder = "YouTube"))
        repository.insertTitle(TitleBankEntity(videoTitle = "Best Video Title", platform = "YouTube"))
        repository.insertIdea(IdeaEntity(title = "Great Idea", description = "Detailed idea angle", priority = "High"))
        repository.insertScript(ScriptEntity(videoTitle = "Script 1", status = "Completed"))
        repository.insertVideoProject(VideoProjectEntity(title = "Project 1", currentStage = 5, status = "Scheduled"))
        repository.insertTask(TaskEntity(title = "Edit audio", isCompleted = true))
        repository.insertResearch(ResearchEntity(creatorName = "Creator A", videoTitle = "Vid A"))
        repository.insertThumbnailPlan(ThumbnailPlanEntity(videoTitle = "Thumb 1", thumbnailText = "WOW"))
        repository.insertResource(ResourceEntity(title = "Audio Lib", url = "https://example.com"))

        val json = repository.exportAllDataAsJson()
        repository.clearAllData()

        assertEquals(0, repository.activeNotes.first().size)
        assertEquals(0, repository.allVideoProjects.first().size)

        val importResult = repository.importBackupJson(json)
        assertTrue(importResult.isSuccess)
        assertEquals(9, importResult.getOrNull())

        assertEquals(1, repository.activeNotes.first().size)
        assertEquals(1, repository.allTitles.first().size)
        assertEquals(1, repository.allIdeas.first().size)
        assertEquals(1, repository.allScripts.first().size)
        assertEquals(1, repository.allVideoProjects.first().size)
        assertEquals(5, repository.allVideoProjects.first().first().currentStage)
        assertEquals(1, repository.allTasks.first().size)
        assertEquals(true, repository.allTasks.first().first().isCompleted)
        assertEquals(1, repository.allResearch.first().size)
        assertEquals(1, repository.allThumbnails.first().size)
        assertEquals(1, repository.allResources.first().size)
    }

    @Test
    fun `converting idea creates stage 1 video project and marks idea converted`() = runTest {
        val id = repository.insertIdea(
            IdeaEntity(title = "Mobile Studio Tour", description = "Desk tour", platform = "YouTube", priority = "High")
        )
        val savedIdea = repository.allIdeas.first().first { it.id == id }
        val projectId = repository.convertIdeaToProject(savedIdea)

        assertTrue(projectId > 0)
        val updatedIdea = repository.allIdeas.first().first { it.id == id }
        assertEquals("Converted", updatedIdea.status)
        assertEquals(projectId, updatedIdea.convertedProjectId)

        val projects = repository.allVideoProjects.first()
        assertEquals(1, projects.size)
        assertEquals(1, projects.first().currentStage)
        assertEquals("Mobile Studio Tour", projects.first().title)
    }
}
