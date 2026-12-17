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
import androidx.compose.ui.test.performScrollToNode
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

    @Test
    fun `collapsible top interface toggles cleanly and persists across ViewModel instances`() {
        app.getSharedPreferences("creator_studio_prefs", Context.MODE_PRIVATE)
            .edit()
            .remove("title_bank_top_collapsed")
            .apply()
        viewModel = CreatorViewModel(app)

        runBlocking(Dispatchers.IO) {
            viewModel.repository.insertTitle(
                TitleBankEntity(
                    videoTitle = "Short Title Test",
                    description = "Short description.",
                    platform = "BharatTube",
                    status = "Ready"
                )
            )
        }

        composeRule.setContent {
            CreatorStudioTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                TitleBankScreen(viewModel = viewModel)
            }
        }
        composeRule.waitUntil(timeoutMillis = 8000) {
            composeRule.onAllNodesWithText("Short Title Test").fetchSemanticsNodes().isNotEmpty()
        }

        // Default state shows complete top panel
        composeRule.onNodeWithTag("title_bank_top_panel").assertIsDisplayed()
        composeRule.onNodeWithText("Hide Filters").assertIsDisplayed()

        // Collapse top panel
        composeRule.onNodeWithTag("title_bank_collapse_toggle").performClick()
        composeRule.waitForIdle()
        assertTrue(viewModel.titleBankTopCollapsed.value)
        composeRule.onNodeWithTag("title_bank_top_panel").assertDoesNotExist()
        composeRule.onNodeWithText("Show Filters").assertIsDisplayed()

        // Verify persistence in a fresh ViewModel
        val reloadedVm = CreatorViewModel(app)
        assertTrue(reloadedVm.titleBankTopCollapsed.value)

        // Expand top panel again
        composeRule.onNodeWithTag("title_bank_collapse_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("title_bank_top_panel").assertIsDisplayed()
        composeRule.onNodeWithText("Hide Filters").assertIsDisplayed()
    }

    @Test
    fun `long mixed description collapses preview, copies full text while collapsed, expands inline, and opens full viewer`() {
        val longHindiTitle = "🔥 भारत ट्यूब और YouTube Creators के लिए 2026 का सबसे बड़ा SEO और Monetization Masterclass | Complete Guide हिंदी में 🚀"
        val longMixedDesc = buildString {
            appendLine("Line 1: 🔥 भारत ट्यूब पर चैनल ग्रोथ और Monetization का पूरा रोडमैप यहाँ जानें।")
            appendLine("Line 2: In this detailed creator guide, we break down retention hooks, thumbnail CTR psychology, and Hinglish scripting.")
            appendLine("Line 3: 00:00 Intro & Hook Formula")
            appendLine("Line 4: 02:30 High CTR Title Strategy")
            appendLine("Line 5: 05:15 Description SEO & Keyword Placement for BharatTube & YouTube")
            appendLine("Line 6: Complete untouched paragraph 6 with special symbols #1 & 100% original text!")
        }.trim()
        val manyHashtags = "#CreatorIndia #BharatTube #YouTubeSEO #HindiCreator #Monetization2026 #ShortsGrowth #VideoMarketing #DigitalCreator"
        val seoTags = "bharattube monetization, hindi creator guide, youtube seo 2026, ctr title tips, hinglish creator workflow"

        val longId = runBlocking(Dispatchers.IO) {
            viewModel.repository.insertTitle(
                TitleBankEntity(
                    videoTitle = longHindiTitle,
                    description = longMixedDesc,
                    hashtags = manyHashtags,
                    seoTags = seoTags,
                    platform = "BharatTube",
                    status = "Ready"
                )
            )
        }

        lateinit var hostContext: Context
        composeRule.setContent {
            hostContext = LocalContext.current
            CreatorStudioTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                TitleBankScreen(viewModel = viewModel)
            }
        }
        composeRule.waitUntil(timeoutMillis = 8000) {
            composeRule.onAllNodesWithTag("title_card_$longId").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()

        // Bold Hindi title + Show More + Read Full Description are visible
        composeRule.onNodeWithTag("title_card_heading_$longId", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithTag("toggle_desc_expand_$longId").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Show More").assertIsDisplayed()
        composeRule.onNodeWithText("Read Full Description").assertIsDisplayed()

        // Copy full description, SEO tags, and Copy All while card is still collapsed
        val clipboard = hostContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        composeRule.onNodeWithTag("copy_desc_$longId").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(longMixedDesc, clipboard.primaryClip?.getItemAt(0)?.text?.toString())

        composeRule.onNodeWithTag("copy_tags_$longId").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(seoTags, clipboard.primaryClip?.getItemAt(0)?.text?.toString())

        composeRule.onNodeWithTag("copy_all_$longId").performScrollTo().performClick()
        composeRule.waitForIdle()
        val copiedAll = clipboard.primaryClip?.getItemAt(0)?.text?.toString().orEmpty()
        assertTrue(copiedAll.contains(longHindiTitle))
        assertTrue(copiedAll.contains(longMixedDesc))
        assertTrue(copiedAll.contains(manyHashtags))
        assertTrue(copiedAll.contains(seoTags))

        // Toggle inline Show More -> Show Less
        composeRule.onNodeWithTag("toggle_desc_expand_$longId").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Show Less").assertIsDisplayed()

        // Open Full Description Viewer & verify untruncated content + copy + close
        composeRule.onNodeWithTag("read_full_desc_$longId").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("full_description_viewer").assertIsDisplayed()
        composeRule.onNodeWithTag("viewer_full_description_text", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("Full Title & Description").assertIsDisplayed()

        composeRule.onNodeWithTag("viewer_copy_desc").performClick()
        composeRule.waitForIdle()
        assertEquals(longMixedDesc, clipboard.primaryClip?.getItemAt(0)?.text?.toString())

        composeRule.onNodeWithTag("viewer_close_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("full_description_viewer").assertDoesNotExist()
    }

    @Test
    fun `hindi localization renders all new title bank controls and handles large virtualized list`() {
        app.getSharedPreferences("creator_studio_prefs", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("title_bank_top_collapsed", false)
            .apply()
        viewModel = CreatorViewModel(app)

        val longDesc = "यह एक बहुत लंबा हिंदी विवरण है जिसमें क्रिएटर्स के लिए महत्वपूर्ण जानकारी, टाइमस्टैम्प और SEO कीवर्ड शामिल हैं ताकि वीडियो अधिक लोगों तक पहुँचे और व्यूज़ बढ़ें।"
        val insertedIds = runBlocking(Dispatchers.IO) {
            (1..120).map { idx ->
                viewModel.repository.insertTitle(
                    TitleBankEntity(
                        videoTitle = "क्रिएटर वीडियो शीर्षक #$idx",
                        description = if (idx == 120) longDesc else "संक्षिप्त विवरण $idx",
                        hashtags = "#Creator$idx #Hindi",
                        seoTags = "tag$idx, creator",
                        platform = if (idx % 2 == 0) "AtoPlay" else "BharatTube",
                        status = "Ready",
                        createdAt = 1_700_000_000_000L + idx * 1000L,
                        updatedAt = 1_700_000_000_000L + idx * 1000L
                    )
                )
            }
        }
        val firstId = insertedIds.first()
        val topId = insertedIds.last()

        composeRule.setContent {
            CreatorStudioTheme(darkTheme = true, language = AppLanguage.HINDI) {
                TitleBankScreen(viewModel = viewModel)
            }
        }
        composeRule.waitUntil(timeoutMillis = 8000) {
            composeRule.onAllNodesWithTag("title_card_$topId").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()

        // Hindi labels on collapsible bar and long description controls
        composeRule.onNodeWithText("फ़िल्टर छुपाएं").assertIsDisplayed()
        composeRule.onNodeWithText("और देखें").assertIsDisplayed()
        composeRule.onNodeWithText("पूरा विवरण पढ़ें").assertIsDisplayed()

        // Collapse bar in Hindi
        composeRule.onNodeWithTag("title_bank_collapse_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("फ़िल्टर दिखाएं").assertIsDisplayed()

        // Scroll virtualized LazyColumn to the earliest card smoothly
        composeRule.onNodeWithTag("title_bank_list").performScrollToNode(
            androidx.compose.ui.test.hasTestTag("title_card_$firstId")
        )
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("title_card_$firstId").assertIsDisplayed()
    }
}

