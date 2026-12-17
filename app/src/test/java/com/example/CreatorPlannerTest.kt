package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.entity.CalendarEventEntity
import com.example.data.local.entity.ExternalTrendEntity
import com.example.data.local.entity.IdeaEntity
import com.example.data.local.entity.MasterVideoEntity
import com.example.data.local.entity.PlatformPublishingEntity
import com.example.data.local.entity.TargetPeriodType
import com.example.data.local.entity.TitleBankEntity
import com.example.data.repository.CreatorRepository
import com.example.data.repository.PlannerRepository
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.EnglishPlannerStrings
import com.example.ui.i18n.HindiPlannerStrings
import com.example.ui.planner.PlannerAnalyticsEngine
import com.example.ui.planner.PlannerDateUtils
import com.example.ui.planner.SmartRecommendationEngine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w1000dp-h1600dp")
class CreatorPlannerTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private lateinit var db: AppDatabase
    private lateinit var creatorRepo: CreatorRepository
    private lateinit var plannerRepo: PlannerRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        creatorRepo = CreatorRepository(db.creatorDao(), db.plannerDao())
        plannerRepo = PlannerRepository(db.plannerDao(), db.creatorDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `1 master video published on 3 platforms counts 1 unique video and 3 platform uploads`() = runTest {
        val masterId = plannerRepo.saveMasterVideo(
            MasterVideoEntity(
                title = "Android CameraX Masterclass",
                mainTopic = "CameraX",
                category = "Tech",
                contentFormat = "Step-by-Step Guide",
                productionStatus = "Published"
            )
        )
        plannerRepo.savePublishingRecord(
            PlatformPublishingEntity(
                masterVideoId = masterId,
                platformName = "Soraivy",
                platformTitle = "CameraX on Soraivy",
                publishingStatus = "Published",
                publishedDate = System.currentTimeMillis(),
                views = 1200
            )
        )
        plannerRepo.savePublishingRecord(
            PlatformPublishingEntity(
                masterVideoId = masterId,
                platformName = "AtoPlay",
                platformTitle = "CameraX on AtoPlay",
                publishingStatus = "Published",
                publishedDate = System.currentTimeMillis(),
                views = 800
            )
        )
        plannerRepo.savePublishingRecord(
            PlatformPublishingEntity(
                masterVideoId = masterId,
                platformName = "BharatTube",
                platformTitle = "CameraX on BharatTube",
                publishingStatus = "Scheduled",
                scheduledDate = PlannerDateUtils.addDays(System.currentTimeMillis(), 2)
            )
        )

        val videos = plannerRepo.allMasterVideos.first()
        val records = plannerRepo.allPublishingRecords.first()
        val overview = PlannerAnalyticsEngine.buildOverviewStats(
            masterVideos = videos,
            publishingRecords = records,
            calendarEvents = emptyList(),
            uploadTargets = emptyList(),
            strings = EnglishPlannerStrings
        )

        assertEquals(1, overview.totalUniqueVideos)
        assertEquals(3, overview.totalPlatformUploads)
        assertEquals(2, overview.totalPublishedVideos)
        assertEquals(1, overview.scheduledVideos)
        assertEquals(2000L, overview.totalViews)
    }

    @Test
    fun `editing one platform publishing record leaves other platforms untouched`() = runTest {
        val masterId = plannerRepo.saveMasterVideo(MasterVideoEntity(title = "Studio Lighting"))
        val ytId = plannerRepo.savePublishingRecord(
            PlatformPublishingEntity(
                masterVideoId = masterId,
                platformName = "YouTube",
                platformTitle = "YT Title Original",
                publishingStatus = "Scheduled"
            )
        )
        val soraId = plannerRepo.savePublishingRecord(
            PlatformPublishingEntity(
                masterVideoId = masterId,
                platformName = "Soraivy",
                platformTitle = "Soraivy Title Original",
                publishingStatus = "Planned"
            )
        )

        val ytRecord = plannerRepo.allPublishingRecords.first().first { it.id == ytId }
        plannerRepo.savePublishingRecord(ytRecord.copy(platformTitle = "YT Title Updated", views = 4500L))

        val allAfter = plannerRepo.allPublishingRecords.first()
        val ytAfter = allAfter.first { it.id == ytId }
        val soraAfter = allAfter.first { it.id == soraId }

        assertEquals("YT Title Updated", ytAfter.platformTitle)
        assertEquals(4500L, ytAfter.views)
        assertEquals("Soraivy Title Original", soraAfter.platformTitle)
        assertEquals("Planned", soraAfter.publishingStatus)
        assertEquals(0L, soraAfter.views)
    }

    @Test
    fun `manual performance snapshots compute viewsGained and growthPercentage accurately over time`() = runTest {
        val masterId = plannerRepo.saveMasterVideo(MasterVideoEntity(title = "Compose Animations"))
        val recId = plannerRepo.savePublishingRecord(
            PlatformPublishingEntity(
                masterVideoId = masterId,
                platformName = "YouTube",
                platformTitle = "Compose Animations Guide",
                publishingStatus = "Published"
            )
        )

        val initialRecord = plannerRepo.allPublishingRecords.first().first { it.id == recId }
        plannerRepo.recordPerformanceSnapshot(
            record = initialRecord,
            newViews = 1000L,
            newLikes = 120L,
            newComments = 25L,
            newShares = 10L,
            newFollowersGained = 15L,
            snapshotDate = 1_700_000_000_000L
        )

        val afterFirst = plannerRepo.allPublishingRecords.first().first { it.id == recId }
        plannerRepo.recordPerformanceSnapshot(
            record = afterFirst,
            newViews = 1500L,
            newLikes = 180L,
            newComments = 40L,
            newShares = 18L,
            newFollowersGained = 22L,
            snapshotDate = 1_700_100_000_000L
        )

        val snaps = plannerRepo.allPerformanceSnapshots.first().filter { it.publishingRecordId == recId }
        assertEquals(2, snaps.size)
        assertEquals(1000L, snaps[0].viewsGained)
        assertEquals(1000L, snaps[1].previousViews)
        assertEquals(500L, snaps[1].viewsGained)
        assertEquals(50f, snaps[1].growthPercentage, 0.1f)

        val updatedRec = plannerRepo.allPublishingRecords.first().first { it.id == recId }
        assertEquals(1500L, updatedRec.views)
        assertEquals(180L, updatedRec.likes)
    }

    @Test
    fun `past due calendar tasks remain visible as Overdue and never auto complete without confirmation`() = runTest {
        val now = 1_750_000_000_000L
        val yesterday = PlannerDateUtils.addDays(PlannerDateUtils.startOfDayMillis(now), -2)
        val tomorrow = PlannerDateUtils.addDays(PlannerDateUtils.startOfDayMillis(now), 1)

        val eventId = plannerRepo.saveCalendarEvent(
            CalendarEventEntity(
                videoName = "Missed Upload Task",
                platform = "BharatTube",
                scheduledDate = yesterday,
                taskType = "Uploading",
                status = "Scheduled"
            )
        )
        val recordId = plannerRepo.savePublishingRecord(
            PlatformPublishingEntity(
                masterVideoId = plannerRepo.saveMasterVideo(MasterVideoEntity(title = "Overdue Video")),
                platformName = "BharatTube",
                platformTitle = "Overdue Video BharatTube",
                scheduledDate = yesterday,
                publishingStatus = "Scheduled"
            )
        )

        val events = plannerRepo.allCalendarEvents.first()
        val records = plannerRepo.allPublishingRecords.first()
        val targetList = PlannerAnalyticsEngine.buildTargetProgressList(
            platforms = listOf("BharatTube"),
            publishingRecords = records,
            uploadTargets = emptyList(),
            nowMillis = now
        )
        val queues = PlannerAnalyticsEngine.buildQueues(
            masterVideos = plannerRepo.allMasterVideos.first(),
            publishingRecords = records,
            calendarEvents = events,
            nowMillis = now
        )

        assertEquals(1, queues.overdueCalendarTasks.size)
        assertEquals(1, queues.overdueUploads.size)
        assertEquals(2, queues.missedCount)
        assertEquals(0, targetList.first { it.platformName == "ALL" }.dailyCompleted)

        // Reschedule restores non-overdue state; explicit confirmation marks Published
        val ev = events.first { it.id == eventId }
        plannerRepo.rescheduleCalendarEvent(ev, tomorrow)
        val afterResched = plannerRepo.allCalendarEvents.first().first { it.id == eventId }
        assertEquals("Scheduled", PlannerDateUtils.effectiveCalendarStatus(afterResched, now))

        val rec = records.first { it.id == recordId }
        plannerRepo.confirmPublishingRecordPublished(rec, now = now)
        val afterPub = plannerRepo.allPublishingRecords.first().first { it.id == recordId }
        assertEquals("Published", afterPub.publishingStatus)
    }

    @Test
    fun `smart recommendation engine reports insufficient data honestly and generates conversions when seeded`() = runTest {
        // Empty / minimal data -> insufficient data banner, no fake viral claims
        val emptyReport = SmartRecommendationEngine.analyzeAndRecommend(
            masterVideos = emptyList(),
            publishingRecords = emptyList(),
            snapshots = emptyList(),
            strings = HindiPlannerStrings
        )
        assertFalse(emptyReport.hasSufficientData)
        assertTrue(emptyReport.insufficientDataReason.isNotBlank())
        assertTrue(emptyReport.recommendations.isEmpty())

        // Seed 2 Master Videos with real views and snapshots
        val v1 = plannerRepo.saveMasterVideo(
            MasterVideoEntity(title = "Room DB Tutorial", mainTopic = "Android Room", category = "Tech", contentFormat = "Beginner Tutorial")
        )
        val v2 = plannerRepo.saveMasterVideo(
            MasterVideoEntity(title = "Compose Navigation Guide", mainTopic = "Compose Nav", category = "Tech", contentFormat = "Step-by-Step Guide")
        )
        val r1 = plannerRepo.savePublishingRecord(
            PlatformPublishingEntity(masterVideoId = v1, platformName = "YouTube", platformTitle = "Room DB Tutorial", publishingStatus = "Published", views = 8000L, likes = 450L)
        )
        val r2 = plannerRepo.savePublishingRecord(
            PlatformPublishingEntity(masterVideoId = v2, platformName = "Soraivy", platformTitle = "Compose Navigation", publishingStatus = "Published", views = 1800L, likes = 90L)
        )
        val rec1 = plannerRepo.allPublishingRecords.first().first { it.id == r1 }
        plannerRepo.recordPerformanceSnapshot(rec1, newViews = 9500L, newLikes = 520L, newComments = 60L, newShares = 30L, newFollowersGained = 80L)

        val report = SmartRecommendationEngine.analyzeAndRecommend(
            masterVideos = plannerRepo.allMasterVideos.first(),
            publishingRecords = plannerRepo.allPublishingRecords.first(),
            snapshots = plannerRepo.allPerformanceSnapshots.first(),
            strings = EnglishPlannerStrings
        )
        assertTrue(report.hasSufficientData)
        assertTrue(report.strongTopics.contains("Android Room"))
        assertTrue(report.recommendations.isNotEmpty())

        val firstRec = report.recommendations.first()
        assertEquals("YouTube", firstRec.positiveSignalPlatform)
        assertTrue(firstRec.whySuggested.isNotBlank())

        // Verify conversion workflows
        plannerRepo.convertRecommendationToIdea(firstRec)
        plannerRepo.convertRecommendationToTitle(firstRec)
        plannerRepo.convertRecommendationToScript(firstRec)
        plannerRepo.convertRecommendationToVideoProject(firstRec)
        plannerRepo.convertRecommendationToCalendarSchedule(firstRec)

        assertEquals(1, creatorRepo.allIdeas.first().size)
        assertEquals(1, creatorRepo.allTitles.first().size)
        assertEquals(1, creatorRepo.allScripts.first().size)
        assertEquals(1, creatorRepo.allVideoProjects.first().size)
        assertEquals(1, plannerRepo.allCalendarEvents.first().size)
    }

    @Test
    fun `json backup export and restore preserves all 6 planner tables and foreign keys`() = runTest {
        val ideaId = creatorRepo.insertIdea(IdeaEntity(title = "Seed Idea", description = "Seed Idea Description", platform = "AtoPlay", category = "Education"))
        val titleId = creatorRepo.insertTitle(TitleBankEntity(videoTitle = "Seed Title", platform = "Soraivy"))
        val idea = creatorRepo.allIdeas.first().first { it.id == ideaId }
        val mvId = plannerRepo.createMasterVideoFromIdea(idea)
        val recId = plannerRepo.allPublishingRecords.first().first { it.masterVideoId == mvId }.id
        val rec = plannerRepo.allPublishingRecords.first().first { it.id == recId }
        plannerRepo.recordPerformanceSnapshot(rec, newViews = 3200L, newLikes = 210L, newComments = 14L, newShares = 5L, newFollowersGained = 12L)
        plannerRepo.saveCalendarEvent(CalendarEventEntity(masterVideoId = mvId, videoName = "Seed Calendar Task", scheduledDate = 1_750_000_000_000L))
        plannerRepo.upsertUploadTarget("Soraivy", TargetPeriodType.DAILY, 2)
        plannerRepo.saveExternalTrend(ExternalTrendEntity(topicName = "AI Video Editing", platform = "YouTube", researchSource = "Manual Search"))

        val json = creatorRepo.exportAllDataAsJson()
        creatorRepo.clearAllData()

        assertEquals(0, plannerRepo.allMasterVideos.first().size)
        assertEquals(0, plannerRepo.allPublishingRecords.first().size)
        assertEquals(0, plannerRepo.allPerformanceSnapshots.first().size)
        assertEquals(0, plannerRepo.allCalendarEvents.first().size)
        assertEquals(0, plannerRepo.allUploadTargets.first().size)
        assertEquals(0, plannerRepo.allExternalTrends.first().size)

        val restored = creatorRepo.importBackupJson(json)
        assertTrue(restored.isSuccess)

        val restoredVideos = plannerRepo.allMasterVideos.first()
        val restoredRecords = plannerRepo.allPublishingRecords.first()
        val restoredSnaps = plannerRepo.allPerformanceSnapshots.first()
        assertEquals(1, restoredVideos.size)
        assertEquals(1, restoredRecords.size)
        assertEquals(restoredVideos.first().id, restoredRecords.first().masterVideoId)
        assertEquals(1, restoredSnaps.size)
        assertEquals(restoredRecords.first().id, restoredSnaps.first().publishingRecordId)
        assertEquals(1, plannerRepo.allCalendarEvents.first().size)
        assertEquals(1, plannerRepo.allUploadTargets.first().size)
        assertEquals(1, plannerRepo.allExternalTrends.first().size)
    }

    @Test
    fun `room migration 2 to 3 preserves existing v2 records and initializes all planner tables`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration_v2_v3_planner_test.db"
        context.deleteDatabase(dbName)

        val v2Helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(2) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL("CREATE TABLE IF NOT EXISTS `notes` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `content` TEXT NOT NULL, `folder` TEXT NOT NULL, `tags` TEXT NOT NULL, `colorHex` TEXT NOT NULL, `isPinned` INTEGER NOT NULL, `isFavorite` INTEGER NOT NULL, `isArchived` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `title_bank` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `videoTitle` TEXT NOT NULL, `alternativeTitles` TEXT NOT NULL, `description` TEXT NOT NULL, `hashtags` TEXT NOT NULL, `seoTags` TEXT NOT NULL, `keywords` TEXT NOT NULL, `platform` TEXT NOT NULL, `category` TEXT NOT NULL, `videoLink` TEXT NOT NULL, `status` TEXT NOT NULL, `notes` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, `isTitleUsed` INTEGER NOT NULL DEFAULT 0, `isDescriptionUsed` INTEGER NOT NULL DEFAULT 0, `isHashtagsUsed` INTEGER NOT NULL DEFAULT 0, `isSeoTagsUsed` INTEGER NOT NULL DEFAULT 0, `titleUsedAt` INTEGER, `descriptionUsedAt` INTEGER, `hashtagsUsedAt` INTEGER, `seoTagsUsedAt` INTEGER, `completedUsedAt` INTEGER)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `custom_platforms` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `ideas` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `description` TEXT NOT NULL, `platform` TEXT NOT NULL, `category` TEXT NOT NULL, `targetAudience` TEXT NOT NULL, `priority` TEXT NOT NULL, `potentialValue` TEXT NOT NULL, `researchNotes` TEXT NOT NULL, `referenceLinks` TEXT NOT NULL, `status` TEXT NOT NULL, `convertedProjectId` INTEGER, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `scripts` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `videoTitle` TEXT NOT NULL, `hook` TEXT NOT NULL, `introduction` TEXT NOT NULL, `mainContent` TEXT NOT NULL, `importantPoints` TEXT NOT NULL, `conclusion` TEXT NOT NULL, `callToAction` TEXT NOT NULL, `thumbnailText` TEXT NOT NULL, `targetDuration` TEXT NOT NULL, `platform` TEXT NOT NULL, `category` TEXT NOT NULL, `status` TEXT NOT NULL, `language` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `research` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `creatorName` TEXT NOT NULL, `channelName` TEXT NOT NULL, `channelUrl` TEXT NOT NULL, `videoUrl` TEXT NOT NULL, `videoTitle` TEXT NOT NULL, `thumbnailRefUrl` TEXT NOT NULL, `researchDate` TEXT NOT NULL, `whatILearned` TEXT NOT NULL, `strongPoints` TEXT NOT NULL, `weakPoints` TEXT NOT NULL, `opportunities` TEXT NOT NULL, `observations` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `thumbnail_plans` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `videoTitle` TEXT NOT NULL, `thumbnailText` TEXT NOT NULL, `designConcept` TEXT NOT NULL, `backgroundIdea` TEXT NOT NULL, `facialExpressionIdea` TEXT NOT NULL, `colorCombination` TEXT NOT NULL, `referenceUrl` TEXT NOT NULL, `designStatus` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `video_projects` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `platform` TEXT NOT NULL, `category` TEXT NOT NULL, `currentStage` INTEGER NOT NULL, `scheduledDate` INTEGER, `status` TEXT NOT NULL, `associatedIdeaId` INTEGER, `associatedScriptId` INTEGER, `notes` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `tasks` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `description` TEXT NOT NULL, `priority` TEXT NOT NULL, `dueDate` INTEGER, `category` TEXT NOT NULL, `relatedProjectId` INTEGER, `isCompleted` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `resources` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `category` TEXT NOT NULL, `description` TEXT NOT NULL, `url` TEXT NOT NULL, `tags` TEXT NOT NULL, `isPinned` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL)")
                        db.execSQL("INSERT INTO `notes` (`title`, `content`, `folder`, `tags`, `colorHex`, `isPinned`, `isFavorite`, `isArchived`, `createdAt`, `updatedAt`) VALUES ('V2 Preserved Note', 'Content', 'General', '', '#1E3A8A', 0, 0, 0, 1700000000000, 1700000000000)")
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )
        v2Helper.writableDatabase.close()
        v2Helper.close()

        val v3Db = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .addMigrations(AppDatabase.MIGRATION_2_3)
            .allowMainThreadQueries()
            .build()

        val notes = v3Db.creatorDao().getAllNotesDirect()
        assertEquals(1, notes.size)
        assertEquals("V2 Preserved Note", notes.first().title)

        val insertedMaster = v3Db.plannerDao().insertMasterVideo(MasterVideoEntity(title = "Post Migration Video"))
        assertTrue(insertedMaster > 0L)

        v3Db.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun `planner navigation and 7 submodule tabs render in Hindi and switch cleanly to English`() {
        // Default language is Hindi; click Planner navigation item
        composeRule.onNodeWithTag("nav_item_planner").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("creator_planner_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("planner_overview_tab").assertIsDisplayed()
        composeRule.onAllNodesWithText(HindiPlannerStrings.subOverview)[0].assertIsDisplayed()

        // Navigate across all 7 submodule tabs
        composeRule.onNodeWithTag("planner_tab_calendar").performClick()
        composeRule.onNodeWithTag("planner_calendar_tab").assertIsDisplayed()

        composeRule.onNodeWithTag("planner_tab_video_manager").performClick()
        composeRule.onNodeWithTag("planner_video_manager_tab").assertIsDisplayed()

        composeRule.onNodeWithTag("planner_tab_performance").performClick()
        composeRule.onNodeWithTag("planner_performance_tab").assertIsDisplayed()

        composeRule.onNodeWithTag("planner_tab_platform_intelligence").performClick()
        composeRule.onNodeWithTag("planner_platform_intelligence_tab").assertIsDisplayed()

        composeRule.onNodeWithTag("planner_tab_recommendations").performClick()
        composeRule.onNodeWithTag("planner_recommendations_tab").assertIsDisplayed()
        composeRule.onNodeWithTag("insufficient_data_notice").assertIsDisplayed()

        composeRule.onNodeWithTag("planner_tab_targets_queues").performClick()
        composeRule.onNodeWithTag("planner_targets_queues_tab").assertIsDisplayed()

        // Switch language to English in Settings and revisit Planner
        composeRule.onNodeWithTag("app_bar_more_button").performClick()
        composeRule.onNodeWithTag("menu_settings_item").performClick()
        composeRule.onNodeWithTag("language_chip_en").performClick()

        composeRule.onNodeWithTag("nav_item_planner").performClick()
        composeRule.onNodeWithTag("planner_overview_tab").assertIsDisplayed()
        composeRule.onNodeWithText(EnglishPlannerStrings.overviewUniqueVsUploadsBannerTitle).assertIsDisplayed()
    }
}
