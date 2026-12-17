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
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import com.example.data.local.entity.TitleComponentType
import com.example.data.local.entity.TitleUsageStatus
import com.example.util.TitleDateFormatter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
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
    fun `json export and import preserves all modules, custom platforms, and title usage tracking`() = runTest {
        repository.addCustomPlatform("Instagram")
        repository.insertNote(NoteEntity(title = "Test Note", content = "Body", folder = "YouTube"))
        val titleId = repository.insertTitle(
            TitleBankEntity(
                videoTitle = "Best Video Title",
                platform = "Instagram",
                status = "Ready",
                isTitleUsed = true,
                isDescriptionUsed = false,
                isHashtagsUsed = true,
                isSeoTagsUsed = false,
                titleUsedAt = 1_700_000_001_000L,
                hashtagsUsedAt = 1_700_000_002_000L,
                createdAt = 1_700_000_000_000L
            )
        )
        assertTrue(titleId > 0)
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
        assertEquals(0, repository.allCustomPlatforms.first().size)

        val importResult = repository.importBackupJson(json)
        assertTrue(importResult.isSuccess)
        assertEquals(10, importResult.getOrNull())

        assertEquals(1, repository.allCustomPlatforms.first().size)
        assertEquals("Instagram", repository.allCustomPlatforms.first().first().name)

        val restoredTitle = repository.allTitles.first().first()
        assertEquals("Instagram", restoredTitle.platform)
        assertEquals("Ready", restoredTitle.status)
        assertEquals(TitleUsageStatus.PARTIALLY_USED, restoredTitle.usageStatus)
        assertTrue(restoredTitle.isTitleUsed)
        assertFalse(restoredTitle.isDescriptionUsed)
        assertTrue(restoredTitle.isHashtagsUsed)
        assertEquals(1_700_000_001_000L, restoredTitle.titleUsedAt)
        assertEquals(1_700_000_000_000L, restoredTitle.createdAt)
    }

    @Test
    fun `legacy backup without createdAt keeps date unavailable instead of fabricating`() = runTest {
        val legacyJson = """
            {
              "version": 1,
              "titles": [
                {
                  "videoTitle": "Legacy Title",
                  "platform": "YouTube",
                  "status": "Ready"
                }
              ]
            }
        """.trimIndent()
        val result = repository.importBackupJson(legacyJson)
        assertTrue(result.isSuccess)
        val title = repository.allTitles.first().first()
        assertEquals(0L, title.createdAt)
        assertEquals("Date unavailable", TitleDateFormatter.formatSavedDateTime(title.createdAt))
        assertEquals(TitleUsageStatus.UNUSED, title.usageStatus)
    }

    @Test
    fun `custom platforms CRUD, rename propagation, and safe delete preserve title records`() = runTest {
        assertTrue(repository.addCustomPlatform("YouTube").isFailure)
        assertTrue(repository.addCustomPlatform("BharatTube").isFailure)
        assertTrue(repository.addCustomPlatform("AtoPlay").isFailure)
        assertTrue(repository.addCustomPlatform("Soraivy").isFailure)
        assertTrue(repository.addCustomPlatform("Bideo").isFailure)
        assertTrue(repository.addCustomPlatform("   ").isFailure)
        val bharatId = repository.addCustomPlatform("Instagram").getOrThrow()
        assertTrue(repository.addCustomPlatform("instagram").isFailure)
        repository.addCustomPlatform("Moj").getOrThrow()

        // Built-in platforms cannot be deleted even if a record existed
        assertTrue(
            repository.deleteCustomPlatform(
                com.example.data.local.entity.CustomPlatformEntity(id = 999L, name = "BharatTube"),
                reassignToPlatform = null
            ).isFailure
        )

        repository.insertTitle(TitleBankEntity(videoTitle = "Hindi Tech", platform = "Instagram", status = "Ready"))
        repository.insertTitle(TitleBankEntity(videoTitle = "Short Clip", platform = "Moj", status = "Draft"))

        val instaPlatform = repository.allCustomPlatforms.first().first { it.id == bharatId }
        assertTrue(repository.renameCustomPlatform(instaPlatform, "Instagram Reels", updateAssociatedTitles = true).isSuccess)

        val renamedTitle = repository.allTitles.first().first { it.videoTitle == "Hindi Tech" }
        assertEquals("Instagram Reels", renamedTitle.platform)

        // Delete with reassignment -> title moved to BharatTube, not deleted
        val updatedInsta = repository.allCustomPlatforms.first().first { it.id == bharatId }
        repository.deleteCustomPlatform(updatedInsta, reassignToPlatform = "BharatTube")
        assertEquals(1, repository.allCustomPlatforms.first().size)
        val reassignedTitle = repository.allTitles.first().first { it.videoTitle == "Hindi Tech" }
        assertEquals("BharatTube", reassignedTitle.platform)

        // Delete with retain label -> title retains "Moj"
        val mojPlatform = repository.allCustomPlatforms.first().first { it.name == "Moj" }
        repository.deleteCustomPlatform(mojPlatform, reassignToPlatform = null)
        assertEquals(0, repository.allCustomPlatforms.first().size)
        val retainedTitle = repository.allTitles.first().first { it.videoTitle == "Short Clip" }
        assertEquals("Moj", retainedTitle.platform)
    }

    @Test
    fun `usage tracking toggles, full usage, and undo retain historical timestamps`() = runTest {
        val id = repository.insertTitle(
            TitleBankEntity(
                videoTitle = "Creator Productivity System",
                description = "Full guide",
                hashtags = "#Creator",
                seoTags = "productivity, youtube",
                status = "Ready"
            )
        )
        var item = repository.allTitles.first().first { it.id == id }
        assertEquals(TitleUsageStatus.UNUSED, item.usageStatus)

        // Toggle 1 component -> Partially Used
        item = repository.toggleTitleComponentUsed(item, TitleComponentType.TITLE, true, now = 1000L)
        assertEquals(TitleUsageStatus.PARTIALLY_USED, item.usageStatus)
        assertEquals(1, item.usedComponentCount)
        assertEquals(1000L, item.titleUsedAt)
        assertEquals("Ready", item.status)

        // Mark full package used -> Used (4/4)
        item = repository.markFullTitlePackageUsed(item, now = 2000L)
        assertEquals(TitleUsageStatus.USED, item.usageStatus)
        assertEquals(4, item.usedComponentCount)
        assertEquals(2000L, item.completedUsedAt)
        assertEquals(1000L, item.titleUsedAt) // preserved original title timestamp
        assertEquals(2000L, item.descriptionUsedAt)

        // Undo back to Unused -> booleans reset, historical dates preserved
        item = repository.undoAllTitleUsage(item, now = 3000L)
        assertEquals(TitleUsageStatus.UNUSED, item.usageStatus)
        assertEquals(0, item.usedComponentCount)
        assertNotNull(item.completedUsedAt)
        assertEquals(2000L, item.completedUsedAt)
        assertEquals(1000L, item.titleUsedAt)
        assertEquals("Ready", item.status)
    }

    @Test
    fun `room migration 1 to 2 preserves existing v1 title bank records safely`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration_test_creator_studio.db"
        context.deleteDatabase(dbName)

        // Build exact v1 schema and seed a v1 title_bank record
        val v1Helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL("CREATE TABLE IF NOT EXISTS `notes` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `content` TEXT NOT NULL, `folder` TEXT NOT NULL, `tags` TEXT NOT NULL, `colorHex` TEXT NOT NULL, `isPinned` INTEGER NOT NULL, `isFavorite` INTEGER NOT NULL, `isArchived` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `title_bank` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `videoTitle` TEXT NOT NULL, `alternativeTitles` TEXT NOT NULL, `description` TEXT NOT NULL, `hashtags` TEXT NOT NULL, `seoTags` TEXT NOT NULL, `keywords` TEXT NOT NULL, `platform` TEXT NOT NULL, `category` TEXT NOT NULL, `videoLink` TEXT NOT NULL, `status` TEXT NOT NULL, `notes` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `ideas` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `description` TEXT NOT NULL, `platform` TEXT NOT NULL, `category` TEXT NOT NULL, `targetAudience` TEXT NOT NULL, `priority` TEXT NOT NULL, `potentialValue` TEXT NOT NULL, `researchNotes` TEXT NOT NULL, `referenceLinks` TEXT NOT NULL, `status` TEXT NOT NULL, `convertedProjectId` INTEGER, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `scripts` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `videoTitle` TEXT NOT NULL, `hook` TEXT NOT NULL, `introduction` TEXT NOT NULL, `mainContent` TEXT NOT NULL, `importantPoints` TEXT NOT NULL, `conclusion` TEXT NOT NULL, `callToAction` TEXT NOT NULL, `thumbnailText` TEXT NOT NULL, `targetDuration` TEXT NOT NULL, `platform` TEXT NOT NULL, `category` TEXT NOT NULL, `status` TEXT NOT NULL, `language` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `research` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `creatorName` TEXT NOT NULL, `channelName` TEXT NOT NULL, `channelUrl` TEXT NOT NULL, `videoUrl` TEXT NOT NULL, `videoTitle` TEXT NOT NULL, `thumbnailRefUrl` TEXT NOT NULL, `researchDate` TEXT NOT NULL, `whatILearned` TEXT NOT NULL, `strongPoints` TEXT NOT NULL, `weakPoints` TEXT NOT NULL, `opportunities` TEXT NOT NULL, `observations` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `thumbnail_plans` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `videoTitle` TEXT NOT NULL, `thumbnailText` TEXT NOT NULL, `designConcept` TEXT NOT NULL, `backgroundIdea` TEXT NOT NULL, `facialExpressionIdea` TEXT NOT NULL, `colorCombination` TEXT NOT NULL, `referenceUrl` TEXT NOT NULL, `designStatus` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `video_projects` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `platform` TEXT NOT NULL, `category` TEXT NOT NULL, `currentStage` INTEGER NOT NULL, `scheduledDate` INTEGER, `status` TEXT NOT NULL, `associatedIdeaId` INTEGER, `associatedScriptId` INTEGER, `notes` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `tasks` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `description` TEXT NOT NULL, `priority` TEXT NOT NULL, `dueDate` INTEGER, `category` TEXT NOT NULL, `relatedProjectId` INTEGER, `isCompleted` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `resources` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `category` TEXT NOT NULL, `description` TEXT NOT NULL, `url` TEXT NOT NULL, `tags` TEXT NOT NULL, `isPinned` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL)")
                        db.execSQL(
                            "INSERT INTO `title_bank` (`videoTitle`, `alternativeTitles`, `description`, `hashtags`, `seoTags`, `keywords`, `platform`, `category`, `videoLink`, `status`, `notes`, `createdAt`, `updatedAt`) " +
                                "VALUES ('Existing V1 Title', '', 'Old desc', '#v1', 'v1 tag', '', 'YouTube', 'Tech', '', 'Ready', '', 1700000000000, 1700000000000)"
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )
        v1Helper.writableDatabase.close()
        v1Helper.close()

        // Open with current Room database + MIGRATION_1_2 + MIGRATION_2_3
        val migratedDb = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3)
            .allowMainThreadQueries()
            .build()

        val migratedTitles = migratedDb.creatorDao().getAllTitlesDirect()
        assertEquals(1, migratedTitles.size)
        val existing = migratedTitles.first()
        assertEquals("Existing V1 Title", existing.videoTitle)
        assertEquals("Ready", existing.status)
        assertEquals(TitleUsageStatus.UNUSED, existing.usageStatus)
        assertEquals(1_700_000_000_000L, existing.createdAt)

        migratedDb.close()
        context.deleteDatabase(dbName)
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
