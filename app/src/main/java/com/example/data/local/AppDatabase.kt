package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
import com.example.data.local.entity.UploadTargetEntity
import com.example.data.local.entity.VideoProjectEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        NoteEntity::class,
        TitleBankEntity::class,
        CustomPlatformEntity::class,
        IdeaEntity::class,
        ScriptEntity::class,
        ResearchEntity::class,
        ThumbnailPlanEntity::class,
        VideoProjectEntity::class,
        TaskEntity::class,
        ResourceEntity::class,
        MasterVideoEntity::class,
        PlatformPublishingEntity::class,
        PerformanceSnapshotEntity::class,
        CalendarEventEntity::class,
        UploadTargetEntity::class,
        ExternalTrendEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun creatorDao(): CreatorDao
    abstract fun plannerDao(): PlannerDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE title_bank ADD COLUMN isTitleUsed INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE title_bank ADD COLUMN isDescriptionUsed INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE title_bank ADD COLUMN isHashtagsUsed INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE title_bank ADD COLUMN isSeoTagsUsed INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE title_bank ADD COLUMN titleUsedAt INTEGER")
                db.execSQL("ALTER TABLE title_bank ADD COLUMN descriptionUsedAt INTEGER")
                db.execSQL("ALTER TABLE title_bank ADD COLUMN hashtagsUsedAt INTEGER")
                db.execSQL("ALTER TABLE title_bank ADD COLUMN seoTagsUsedAt INTEGER")
                db.execSQL("ALTER TABLE title_bank ADD COLUMN completedUsedAt INTEGER")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS custom_platforms (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3: Migration = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS master_videos (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        alternativeTitles TEXT NOT NULL,
                        description TEXT NOT NULL,
                        hashtags TEXT NOT NULL,
                        seoTags TEXT NOT NULL,
                        script TEXT NOT NULL,
                        thumbnail TEXT NOT NULL,
                        mainTopic TEXT NOT NULL,
                        subtopic TEXT NOT NULL,
                        category TEXT NOT NULL,
                        contentFormat TEXT NOT NULL,
                        videoType TEXT NOT NULL,
                        researchNotes TEXT NOT NULL,
                        productionStatus TEXT NOT NULL,
                        linkedTitleId INTEGER,
                        linkedNoteId INTEGER,
                        linkedIdeaId INTEGER,
                        linkedScriptId INTEGER,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS platform_publishing_records (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        masterVideoId INTEGER NOT NULL,
                        platformName TEXT NOT NULL,
                        platformTitle TEXT NOT NULL,
                        platformDescription TEXT NOT NULL,
                        platformThumbnail TEXT NOT NULL,
                        scheduledDate INTEGER,
                        scheduledTime TEXT NOT NULL,
                        publishedDate INTEGER,
                        publishedTime TEXT NOT NULL,
                        videoUrl TEXT NOT NULL,
                        publishingStatus TEXT NOT NULL,
                        views INTEGER NOT NULL,
                        likes INTEGER NOT NULL,
                        comments INTEGER NOT NULL,
                        shares INTEGER NOT NULL,
                        followersGained INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        FOREIGN KEY(masterVideoId) REFERENCES master_videos(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_platform_publishing_records_masterVideoId ON platform_publishing_records (masterVideoId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_platform_publishing_records_platformName ON platform_publishing_records (platformName)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS performance_snapshots (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        publishingRecordId INTEGER NOT NULL,
                        masterVideoId INTEGER NOT NULL,
                        platformName TEXT NOT NULL,
                        snapshotDate INTEGER NOT NULL,
                        views INTEGER NOT NULL,
                        likes INTEGER NOT NULL,
                        comments INTEGER NOT NULL,
                        shares INTEGER NOT NULL,
                        followersGained INTEGER NOT NULL,
                        previousViews INTEGER NOT NULL,
                        viewsGained INTEGER NOT NULL,
                        growthPercentage REAL NOT NULL,
                        notes TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        FOREIGN KEY(publishingRecordId) REFERENCES platform_publishing_records(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_performance_snapshots_publishingRecordId ON performance_snapshots (publishingRecordId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_performance_snapshots_masterVideoId ON performance_snapshots (masterVideoId)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS calendar_events (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        masterVideoId INTEGER,
                        publishingRecordId INTEGER,
                        videoName TEXT NOT NULL,
                        topic TEXT NOT NULL,
                        category TEXT NOT NULL,
                        platform TEXT NOT NULL,
                        scheduledDate INTEGER NOT NULL,
                        scheduledTime TEXT NOT NULL,
                        taskType TEXT NOT NULL,
                        priority TEXT NOT NULL,
                        status TEXT NOT NULL,
                        notes TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_calendar_events_scheduledDate ON calendar_events (scheduledDate)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_calendar_events_masterVideoId ON calendar_events (masterVideoId)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS upload_targets (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        platformName TEXT NOT NULL,
                        targetType TEXT NOT NULL,
                        targetCount INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_upload_targets_platformName_targetType ON upload_targets (platformName, targetType)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS external_trend_research (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        topicName TEXT NOT NULL,
                        platform TEXT NOT NULL,
                        category TEXT NOT NULL,
                        researchSource TEXT NOT NULL,
                        researchDate INTEGER NOT NULL,
                        trendDescription TEXT NOT NULL,
                        potentialAngle TEXT NOT NULL,
                        priority TEXT NOT NULL,
                        researchNotes TEXT NOT NULL,
                        status TEXT NOT NULL,
                        linkedIdeaId INTEGER,
                        linkedMasterVideoId INTEGER,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "creator_notes_studio.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Populate initial creator starter data
                            CoroutineScope(Dispatchers.IO).launch {
                                populateInitialData(getInstance(context).creatorDao())
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private suspend fun populateInitialData(dao: CreatorDao) {
            val now = System.currentTimeMillis()

            // Seed Notes
            dao.insertNote(
                NoteEntity(
                    title = "YouTube CTR & Retention Blueprint",
                    content = "1. First 5 seconds: No intro logo, go straight to the payoff/hook.\n2. Pattern interrupt every 20-30 seconds (sound effect, zoom-in, B-roll).\n3. Keep thumbnail contrast high with maximum 3 words of text.\n4. End screen placement in the last 20 seconds with verbal bridge.",
                    folder = "YouTube",
                    tags = "CTR, Retention, Growth",
                    colorHex = "#1E3A8A",
                    isPinned = true,
                    isFavorite = true,
                    createdAt = now,
                    updatedAt = now
                )
            )

            dao.insertNote(
                NoteEntity(
                    title = "AtoPlay & Multi-Platform Strategy",
                    content = "Repurpose long-form YouTube tutorials into 3-5 minute condensed highlights for AtoPlay and regional platforms. Include platform-specific CTAs.",
                    folder = "AtoPlay",
                    tags = "MultiPlatform, Repurposing",
                    colorHex = "#581C87",
                    isPinned = false,
                    isFavorite = false,
                    createdAt = now - 3600000,
                    updatedAt = now - 3600000
                )
            )

            // Seed Titles
            dao.insertTitle(
                TitleBankEntity(
                    videoTitle = "I Built a Full Studio App with Gemini in 24 Hours",
                    alternativeTitles = "Building My Dream Creator App From Scratch\nWhy I Stopped Using Notion for Video Planning\nThe Ultimate Android Creator Setup",
                    description = "In this video, I walk through how I designed and built Creator Notes Studio—an all-in-one productivity workflow for YouTubers and video editors. Learn the tech stack, prompt engineering techniques, and lessons learned.",
                    hashtags = "#ContentCreator #AndroidDev #GeminiAI #IndieHacker",
                    seoTags = "creator notes, youtube workflow, android studio app, video production tracker, script writer app",
                    keywords = "creator workflow, video planner, script writing",
                    platform = "YouTube",
                    category = "Tech & Tools",
                    status = "Ready",
                    createdAt = now,
                    updatedAt = now
                )
            )

            // Seed Ideas
            dao.insertIdea(
                IdeaEntity(
                    title = "Top 10 Creator Tools You Didn't Know Existed",
                    description = "Showcase hidden gems for audio cleaning, thumbnail color grading, video teleprompting, and tag research.",
                    platform = "YouTube",
                    category = "Tools & Reviews",
                    targetAudience = "Aspiring YouTubers & Podcasters",
                    priority = "High",
                    potentialValue = "High viral potential / high search volume",
                    researchNotes = "Compare free alternatives to expensive subscription software.",
                    referenceLinks = "https://youtube.com",
                    status = "In Progress",
                    createdAt = now,
                    updatedAt = now
                )
            )

            // Seed Script
            dao.insertScript(
                ScriptEntity(
                    videoTitle = "How to Double Your Video Output Without Burning Out",
                    hook = "What if I told you the top creators don't work twice as hard—they just use a batching system that takes 2 hours on Sunday?",
                    introduction = "Welcome back to the channel. Today we're breaking down the Creator Batching System that turned my content schedule from chaotic to consistent.",
                    mainContent = "Step 1: Idea Brainstorming (30 minutes)\nStep 2: Bullet-point Scripting (45 minutes)\nStep 3: Studio Prep & Audio Check (15 minutes)\nStep 4: Rapid Batch Recording (60 minutes)",
                    importantPoints = "- Never write full scripts verbatim unless it's a technical demo.\n- Use conversational bullet points.\n- Record B-roll immediately after A-roll.",
                    conclusion = "Batching saved my channel and my sanity. Start this Sunday with just two videos.",
                    callToAction = "Hit subscribe and download my free Creator Notes checklist linked below!",
                    thumbnailText = "STOP BURNING OUT",
                    targetDuration = "8 mins",
                    platform = "YouTube",
                    category = "Productivity",
                    status = "Draft",
                    language = "English",
                    createdAt = now,
                    updatedAt = now
                )
            )

            // Seed Research
            dao.insertResearch(
                ResearchEntity(
                    creatorName = "Ali Abdaal",
                    channelName = "Ali Abdaal",
                    channelUrl = "https://youtube.com/@aliabdaal",
                    videoUrl = "https://youtube.com",
                    videoTitle = "How I Plan My Week",
                    thumbnailRefUrl = "",
                    researchDate = "2026-11-01",
                    whatILearned = "High lighting, clear visual props, and casual delivery make productivity advice feel achievable.",
                    strongPoints = "Clean chapter timestamps, animated b-roll diagrams, relatable personal anecdotes.",
                    weakPoints = "Can feel lengthy in the middle segment.",
                    opportunities = "Create a faster, 5-minute actionable version specifically tailored for mobile-first creators.",
                    observations = "Strong audience retention during screen recordings.",
                    createdAt = now
                )
            )

            // Seed Thumbnail Plan
            dao.insertThumbnailPlan(
                ThumbnailPlanEntity(
                    videoTitle = "How to Double Your Video Output Without Burning Out",
                    thumbnailText = "2X OUTPUT",
                    designConcept = "Split screen comparison: Tired chaotic creator vs relaxed smiling creator in clean studio.",
                    backgroundIdea = "Deep navy gradient with subtle purple ambient rim light.",
                    facialExpressionIdea = "Shocked / confident side by side.",
                    colorCombination = "Electric Yellow text with Neon Purple rim glow.",
                    referenceUrl = "",
                    designStatus = "In Progress",
                    createdAt = now
                )
            )

            // Seed Video Project (Production Tracker)
            dao.insertVideoProject(
                VideoProjectEntity(
                    title = "Top 10 Creator Tools You Didn't Know Existed",
                    platform = "YouTube",
                    category = "Tools & Reviews",
                    currentStage = 3, // Title Ready
                    scheduledDate = now + (86400000L * 3), // 3 days from now
                    status = "Scheduled",
                    notes = "Reach out to tool developers for demo accounts.",
                    createdAt = now,
                    updatedAt = now
                )
            )

            // Seed Tasks
            dao.insertTask(
                TaskEntity(
                    title = "Design thumbnail draft for Tools video",
                    description = "Render 3 color variations in Photoshop or Canva",
                    priority = "High",
                    dueDate = now + 86400000L,
                    category = "Thumbnail",
                    isCompleted = false,
                    createdAt = now
                )
            )

            dao.insertTask(
                TaskEntity(
                    title = "Record voiceover for Script B-roll",
                    description = "Ensure pop filter is adjusted and room acoustics checked",
                    priority = "Medium",
                    dueDate = now + (86400000L * 2),
                    category = "Recording",
                    isCompleted = false,
                    createdAt = now
                )
            )

            // Seed Resources
            dao.insertResource(
                ResourceEntity(
                    title = "YouTube Monetization Policy Guidelines",
                    category = "Platform Policies",
                    description = "Official advertiser-friendly content guidelines and copyright strike policies.",
                    url = "https://support.google.com/youtube/answer/1311392",
                    tags = "Monetization, Policy, Copyright",
                    isPinned = true,
                    createdAt = now
                )
            )

            dao.insertResource(
                ResourceEntity(
                    title = "Creator Studio Audio Library",
                    category = "Creator Tools",
                    description = "Royalty-free music and sound effects for video creators.",
                    url = "https://studio.youtube.com",
                    tags = "Music, SFX, Free",
                    isPinned = true,
                    createdAt = now
                )
            )
        }
    }
}
