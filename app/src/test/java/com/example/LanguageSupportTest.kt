package com.example

import android.app.Application
import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.entity.IdeaEntity
import com.example.data.local.entity.NoteEntity
import com.example.data.local.entity.TitleBankEntity
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.EnglishStrings
import com.example.ui.i18n.HindiStrings
import com.example.ui.navigation.AppNavigation
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TitleBankScreen
import com.example.ui.theme.CreatorStudioTheme
import com.example.ui.viewmodel.CreatorViewModel
import com.example.ui.viewmodel.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w1000dp-h1600dp")
class LanguageSupportTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var app: Application

    @Before
    fun setup() {
        app = ApplicationProvider.getApplicationContext()
        app.getSharedPreferences("creator_studio_prefs", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()

        val db = AppDatabase.getInstance(app)
        runBlocking(Dispatchers.IO) {
            db.openHelper.writableDatabase
            kotlinx.coroutines.delay(200)
            db.creatorDao().clearAllNotes()
            db.creatorDao().clearAllIdeas()
            db.creatorDao().clearAllTitles()
            db.creatorDao().clearAllCustomPlatforms()
        }
    }

    @Test
    fun `first launch defaults to Hindi and persists language switches across ViewModel recreation`() {
        val initialViewModel = CreatorViewModel(app)
        assertEquals(AppLanguage.HINDI, initialViewModel.appLanguage.value)

        // Customize theme & content goals so we verify existing preferences stay intact
        initialViewModel.setThemeMode(ThemeMode.DARK)
        initialViewModel.updateContentGoals(weekly = 7, monthly = 28)

        initialViewModel.setAppLanguage(AppLanguage.ENGLISH)
        assertEquals(AppLanguage.ENGLISH, initialViewModel.appLanguage.value)

        val prefs = app.getSharedPreferences("creator_studio_prefs", Context.MODE_PRIVATE)
        assertEquals("en", prefs.getString("app_language", null))

        // Recreate ViewModel (simulates closing and reopening the app)
        val reopenedViewModel = CreatorViewModel(app)
        assertEquals(AppLanguage.ENGLISH, reopenedViewModel.appLanguage.value)
        assertEquals(ThemeMode.DARK, reopenedViewModel.themeMode.value)
        assertEquals(7, reopenedViewModel.weeklyGoalTarget.value)
        assertEquals(28, reopenedViewModel.monthlyGoalTarget.value)

        // Switch back to Hindi and verify persistence again
        reopenedViewModel.setAppLanguage(AppLanguage.HINDI)
        val thirdViewModel = CreatorViewModel(app)
        assertEquals(AppLanguage.HINDI, thirdViewModel.appLanguage.value)
        assertEquals("hi", prefs.getString("app_language", null))
    }

    @Test
    fun `instant switching in Settings updates open screen, navigation labels, and charts without restart`() {
        val viewModel = CreatorViewModel(app)

        composeRule.setContent {
            val activeLang by viewModel.appLanguage.collectAsState()
            CreatorStudioTheme(darkTheme = false, language = activeLang) {
                AppNavigation(
                    isDarkTheme = false,
                    onToggleDarkTheme = {},
                    viewModel = viewModel
                )
            }
        }
        composeRule.waitForIdle()

        // Default Hindi navigation & dashboard strings
        composeRule.onNodeWithText(HindiStrings.navDashboard).assertIsDisplayed()
        composeRule.onAllNodesWithText(HindiStrings.navTitles)[0].assertIsDisplayed()
        composeRule.onNodeWithText(HindiStrings.studioAnalyticsTitle).assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_screen")
            .performScrollToNode(hasText(HindiStrings.goalCompletionTitle))
        composeRule.onNodeWithText(HindiStrings.goalCompletionTitle).assertIsDisplayed()

        // Navigate via top bar overflow menu -> Settings
        composeRule.onNodeWithTag("app_bar_more_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("menu_settings_item").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText(HindiStrings.appLanguageTitle).assertIsDisplayed()
        composeRule.onNodeWithText(HindiStrings.backupManagementTitle).assertIsDisplayed()

        // Tap English chip — entire open Settings screen & Navigation rail update immediately
        composeRule.onNodeWithTag("language_chip_en").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText(EnglishStrings.screenTitleSettings).assertIsDisplayed()
        composeRule.onNodeWithText(EnglishStrings.backupManagementTitle).assertIsDisplayed()
        composeRule.onNodeWithText(EnglishStrings.navDashboard).assertIsDisplayed()
        composeRule.onNodeWithText(EnglishStrings.navTitles).assertIsDisplayed()

        // Navigate back to Dashboard and verify Analytics switched cleanly to English
        composeRule.onNodeWithText(EnglishStrings.navDashboard).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dashboard_screen")
            .performScrollToNode(hasText(EnglishStrings.studioAnalyticsTitle))
        composeRule.onNodeWithText(EnglishStrings.studioAnalyticsTitle).assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_screen")
            .performScrollToNode(hasText(EnglishStrings.goalCompletionTitle))
        composeRule.onNodeWithText(EnglishStrings.goalCompletionTitle).assertIsDisplayed()

        // Toggle back to Hindi via Dashboard -> Settings
        composeRule.onNodeWithText(EnglishStrings.navSettings).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("language_chip_hi").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText(HindiStrings.screenTitleSettings).assertIsDisplayed()
        composeRule.onNodeWithText(HindiStrings.navDashboard).assertIsDisplayed()
    }

    @Test
    fun `switching language never modifies user authored Hindi and English records`() {
        val viewModel = CreatorViewModel(app)
        val userHindiTitle = "BharatTube Creators की बल्ले-बल्ले! अब Monetization हुआ आसान 🔥"
        val userEnglishDesc = "Complete monetization breakdown for digital creators in 2026"
        val userNoteTitle = "My Custom Retention Hook Note"
        val userIdeaTitle = "10 Camera Angles in Small Room"
        val customPlatform = "MyChannelStudio"

        runBlocking(Dispatchers.IO) {
            viewModel.repository.addCustomPlatform(customPlatform)
            viewModel.repository.insertTitle(
                TitleBankEntity(
                    videoTitle = userHindiTitle,
                    description = userEnglishDesc,
                    hashtags = "#BharatTube #Monetization",
                    seoTags = "bharattube, monetization",
                    platform = customPlatform,
                    status = "Ready"
                )
            )
            viewModel.repository.insertNote(
                NoteEntity(
                    title = userNoteTitle,
                    content = "User note body stays identical.",
                    folder = "Video Hooks"
                )
            )
            viewModel.repository.insertIdea(
                IdeaEntity(
                    title = userIdeaTitle,
                    description = "Keep exact user text.",
                    platform = "YouTube",
                    priority = "High"
                )
            )
        }

        // Toggle language back and forth and render Title Bank in Dark Theme
        viewModel.setAppLanguage(AppLanguage.ENGLISH)
        viewModel.setAppLanguage(AppLanguage.HINDI)

        composeRule.setContent {
            val activeLang by viewModel.appLanguage.collectAsState()
            CreatorStudioTheme(darkTheme = true, language = activeLang) {
                TitleBankScreen(viewModel = viewModel)
            }
        }
        composeRule.waitUntil(timeoutMillis = 8000) {
            composeRule.onAllNodesWithText(userHindiTitle).fetchSemanticsNodes().isNotEmpty()
        }

        // Built-in UI is in Hindi, while user-authored content & custom platform remain untouched
        composeRule.onNodeWithText(HindiStrings.summaryTotalPackages).assertIsDisplayed()
        composeRule.onNodeWithText(userHindiTitle).assertIsDisplayed()
        composeRule.onNodeWithText(userEnglishDesc).assertIsDisplayed()
        composeRule.onNodeWithTag("platform_chip_$customPlatform").assertIsDisplayed()

        // Switch UI to English and verify user-authored Hindi title is STILL completely untouched
        composeRule.runOnUiThread { viewModel.setAppLanguage(AppLanguage.ENGLISH) }
        composeRule.waitForIdle()

        composeRule.onNodeWithText(EnglishStrings.summaryTotalPackages).assertIsDisplayed()
        composeRule.onNodeWithText(userHindiTitle).assertIsDisplayed()
        composeRule.onNodeWithText(userEnglishDesc).assertIsDisplayed()

        runBlocking(Dispatchers.IO) {
            val storedNotes = viewModel.repository.activeNotes.first()
            val storedIdeas = viewModel.repository.allIdeas.first()
            val storedTitles = viewModel.repository.allTitles.first()
            val storedPlatforms = viewModel.repository.allCustomPlatforms.first()

            assertTrue(storedNotes.any { it.title == userNoteTitle && it.content == "User note body stays identical." })
            assertTrue(storedIdeas.any { it.title == userIdeaTitle && it.description == "Keep exact user text." })
            assertTrue(storedTitles.any { it.videoTitle == userHindiTitle && it.description == userEnglishDesc && it.platform == customPlatform })
            assertTrue(storedPlatforms.any { it.name == customPlatform })
        }
    }

    @Test
    fun `dashboard analytics labels and circular rings render cleanly in both Hindi and English`() {
        val viewModel = CreatorViewModel(app)

        composeRule.setContent {
            val activeLang by viewModel.appLanguage.collectAsState()
            CreatorStudioTheme(darkTheme = false, language = activeLang) {
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigate = {},
                    onOpenAddNote = {},
                    onOpenAddIdea = {},
                    onOpenAddTitle = {}
                )
            }
        }
        composeRule.waitForIdle()

        // Hindi analytics labels visible immediately on default launch
        composeRule.onNodeWithText(HindiStrings.studioAnalyticsTitle).assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_screen")
            .performScrollToNode(hasText(HindiStrings.goalCompletionTitle))
        composeRule.onNodeWithText(HindiStrings.ringVideoProduction).assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_screen")
            .performScrollToNode(hasText(HindiStrings.titleUsageAnalyticsTitle))
        composeRule.onNodeWithText(HindiStrings.titleUsageAnalyticsTitle).assertIsDisplayed()

        // Switch to English dynamically
        composeRule.runOnUiThread { viewModel.setAppLanguage(AppLanguage.ENGLISH) }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("dashboard_screen")
            .performScrollToNode(hasText(EnglishStrings.studioAnalyticsTitle))
        composeRule.onNodeWithText(EnglishStrings.studioAnalyticsTitle).assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_screen")
            .performScrollToNode(hasText(EnglishStrings.goalCompletionTitle))
        composeRule.onNodeWithText(EnglishStrings.ringVideoProduction).assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_screen")
            .performScrollToNode(hasText(EnglishStrings.titleUsageAnalyticsTitle))
        composeRule.onNodeWithText(EnglishStrings.titleUsageAnalyticsTitle).assertIsDisplayed()
    }
}
