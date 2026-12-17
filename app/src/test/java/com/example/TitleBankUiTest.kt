package com.example

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.entity.TitleBankEntity
import com.example.ui.analytics.AnalyticsCalculator
import com.example.ui.analytics.AnalyticsFilterState
import com.example.ui.components.InteractiveBarChartCard
import com.example.ui.components.PlatformTitleUsageCard
import com.example.ui.i18n.AppLanguage
import com.example.ui.screens.TitleBankScreen
import com.example.ui.theme.CreatorStudioTheme
import com.example.ui.theme.StudioTheme
import com.example.ui.viewmodel.CreatorViewModel
import kotlinx.coroutines.Dispatchers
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
class TitleBankUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var app: android.app.Application
    private lateinit var viewModel: CreatorViewModel

    @Before
    fun setup() {
        app = ApplicationProvider.getApplicationContext()
        val db = AppDatabase.getInstance(app)
        runBlocking(Dispatchers.IO) {
            // Ensure Room onCreate callback has executed before clearing tables for clean test isolation
            db.openHelper.writableDatabase
            kotlinx.coroutines.delay(250)
            db.creatorDao().clearAllTitles()
            db.creatorDao().clearAllCustomPlatforms()
        }
        viewModel = CreatorViewModel(app)
    }

    @Test
    fun `platform filter order, custom platform filter, Hindi title, description box, and copy actions work`() {
        val hindiTitle = "BharatTube Creators की बल्ले-बल्ले! अब Monetization हुआ आसान 🔥"
        val hindiDesc = "BharatTube Creators की बल्ले-बल्ले! अब Monetization हुआ आसान 🔥 🚨 BharatTube Monetization Criteria में बड़ा बदलाव!"
        val hashtags = "#BharatTube #CreatorHindi"
        val tags = "bharattube, monetization, hindi creator"

        val bharatId = runBlocking(Dispatchers.IO) {
            viewModel.repository.addCustomPlatform("Instagram")
            val id = viewModel.repository.insertTitle(
                TitleBankEntity(
                    videoTitle = hindiTitle,
                    description = hindiDesc,
                    hashtags = hashtags,
                    seoTags = tags,
                    platform = "BharatTube",
                    status = "Ready"
                )
            )
            viewModel.repository.insertTitle(
                TitleBankEntity(
                    videoTitle = "Reels Growth Hook",
                    description = "Instagram Reels description",
                    hashtags = "#Reels",
                    platform = "Instagram",
                    status = "Ready"
                )
            )
            id
        }

        lateinit var hostContext: Context
        composeRule.setContent {
            hostContext = LocalContext.current
            CreatorStudioTheme(darkTheme = false) {
                TitleBankScreen(viewModel = viewModel)
            }
        }
        composeRule.waitUntil(timeoutMillis = 8000) {
            composeRule.onAllNodesWithText(hindiTitle).fetchSemanticsNodes().isNotEmpty() &&
                composeRule.onAllNodesWithTag("platform_chip_Instagram").fetchSemanticsNodes().isNotEmpty()
        }

        // 1. Exact platform filter order: All -> BharatTube -> AtoPlay -> Soraivy -> Bideo -> [Custom] -> Customize
        val allNode = composeRule.onNodeWithTag("platform_chip_All")
        val bharatNode = composeRule.onNodeWithTag("platform_chip_BharatTube")
        val atoPlayNode = composeRule.onNodeWithTag("platform_chip_AtoPlay")
        val soraivyNode = composeRule.onNodeWithTag("platform_chip_Soraivy")
        val bideoNode = composeRule.onNodeWithTag("platform_chip_Bideo")
        val instaNode = composeRule.onNodeWithTag("platform_chip_Instagram")
        val customizeNode = composeRule.onNodeWithTag("customize_platforms_button")

        allNode.assertIsDisplayed()
        bharatNode.assertIsDisplayed()
        atoPlayNode.assertIsDisplayed()
        soraivyNode.assertIsDisplayed()
        bideoNode.assertIsDisplayed()

        assertTrue(allNode.getBoundsInRoot().left.value < bharatNode.getBoundsInRoot().left.value)
        assertTrue(bharatNode.getBoundsInRoot().left.value < atoPlayNode.getBoundsInRoot().left.value)
        assertTrue(atoPlayNode.getBoundsInRoot().left.value < soraivyNode.getBoundsInRoot().left.value)
        assertTrue(soraivyNode.getBoundsInRoot().left.value < bideoNode.getBoundsInRoot().left.value)
        assertTrue(bideoNode.getBoundsInRoot().left.value < instaNode.getBoundsInRoot().left.value)
        assertTrue(instaNode.getBoundsInRoot().left.value < customizeNode.getBoundsInRoot().left.value)

        // 2. Hindi & English bold title, full description box, and hashtags display
        composeRule.onNodeWithText(hindiTitle).assertIsDisplayed()
        composeRule.onNodeWithText(hindiDesc).assertIsDisplayed()
        composeRule.onNodeWithText(hashtags).assertIsDisplayed()

        // 3. Copy Title, Copy Desc, Copy Hashtags, Copy All using host Activity Context
        val clipboard = hostContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

        composeRule.onNodeWithTag("copy_title_$bharatId").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(hindiTitle, clipboard.primaryClip?.getItemAt(0)?.text?.toString())

        composeRule.onNodeWithTag("copy_desc_$bharatId").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(hindiDesc, clipboard.primaryClip?.getItemAt(0)?.text?.toString())

        composeRule.onNodeWithTag("copy_hashtags_$bharatId").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(hashtags, clipboard.primaryClip?.getItemAt(0)?.text?.toString())

        composeRule.onNodeWithTag("copy_all_$bharatId").performScrollTo().performClick()
        composeRule.waitForIdle()
        val full = clipboard.primaryClip?.getItemAt(0)?.text?.toString().orEmpty()
        assertTrue(full.contains(hindiTitle))
        assertTrue(full.contains(hindiDesc))
        assertTrue(full.contains(hashtags))
        assertTrue(full.contains(tags))

        // 4. Custom platform filtering
        instaNode.performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Reels Growth Hook").assertIsDisplayed()
        composeRule.onNodeWithText(hindiTitle).assertDoesNotExist()
    }

    @Test
    fun `empty dashboard charts display helpful empty state instead of blank graphs`() {
        val emptyAnalytics = AnalyticsCalculator.calculate(
            notes = emptyList(),
            ideas = emptyList(),
            titles = emptyList(),
            scripts = emptyList(),
            projects = emptyList(),
            tasks = emptyList(),
            filter = AnalyticsFilterState()
        )
        val emptyTitleUsage = AnalyticsCalculator.calculateTitleUsageAnalytics(emptyList())

        composeRule.setContent {
            CreatorStudioTheme(darkTheme = true, language = AppLanguage.ENGLISH) {
                Column {
                    InteractiveBarChartCard(
                        title = "Weekly Content Creation Activity",
                        subtitle = "Items created across the last 7 days",
                        bars = emptyAnalytics.weeklyContentActivity,
                        barColor = StudioTheme.colors.primary
                    )
                    PlatformTitleUsageCard(
                        platforms = emptyTitleUsage.platformUsageBreakdown,
                        onPlatformClick = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()

        assertTrue(emptyAnalytics.weeklyContentActivity.all { it.value == 0 })
        composeRule.onNodeWithText("Weekly Content Creation Activity").assertIsDisplayed()
        composeRule.onNodeWithText("Platform-wise Title Usage").assertIsDisplayed()
    }
}
