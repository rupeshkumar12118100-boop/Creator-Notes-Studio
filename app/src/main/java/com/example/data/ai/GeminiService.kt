package com.example.data.ai

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class GeminiService(private val context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("creator_ai_prefs", Context.MODE_PRIVATE)

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    fun getApiKey(): String {
        val customKey = prefs.getString("custom_gemini_api_key", "") ?: ""
        if (customKey.isNotBlank()) return customKey
        return try {
            val field = BuildConfig::class.java.getField("GEMINI_API_KEY")
            (field.get(null) as? String)?.trim() ?: ""
        } catch (_: Exception) {
            ""
        }
    }

    fun saveApiKey(key: String) {
        prefs.edit().putString("custom_gemini_api_key", key.trim()).apply()
    }

    suspend fun generateContent(
        tool: String,
        topic: String,
        platform: String,
        language: String,
        targetAudience: String,
        category: String,
        tone: String,
        additionalInstructions: String
    ): Result<String> = withContext(Dispatchers.IO) {
        val apiKey = getApiKey()

        val prompt = buildPrompt(
            tool = tool,
            topic = topic,
            platform = platform,
            language = language,
            targetAudience = targetAudience,
            category = category,
            tone = tone,
            additionalInstructions = additionalInstructions
        )

        if (apiKey.isBlank()) {
            // Provide high-quality local creator formula templates if no API key is set yet
            return@withContext Result.success(getFallbackCreativeTemplate(tool, topic, platform, language, tone))
        }

        try {
            val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey"

            val jsonBody = JSONObject().apply {
                val contents = JSONArray().apply {
                    val contentObj = JSONObject().apply {
                        val parts = JSONArray().apply {
                            put(JSONObject().apply { put("text", prompt) })
                        }
                        put("parts", parts)
                    }
                    put(contentObj)
                }
                put("contents", contents)
            }

            val request = Request.Builder()
                .url(url)
                .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string()

            if (!response.isSuccessful || responseBody.isNullOrBlank()) {
                val errorMsg = try {
                    val errJson = JSONObject(responseBody ?: "")
                    errJson.optJSONObject("error")?.optString("message") ?: "API Error ${response.code}"
                } catch (_: Exception) {
                    "Request failed with code ${response.code}"
                }
                return@withContext Result.failure(Exception(errorMsg))
            }

            val parsedJson = JSONObject(responseBody)
            val candidates = parsedJson.optJSONArray("candidates")
            if (candidates != null && candidates.length() > 0) {
                val firstCandidate = candidates.getJSONObject(0)
                val parts = firstCandidate.optJSONObject("content")?.optJSONArray("parts")
                if (parts != null && parts.length() > 0) {
                    val text = parts.getJSONObject(0).optString("text", "")
                    return@withContext Result.success(text)
                }
            }

            Result.failure(Exception("Empty response from AI service"))
        } catch (e: Exception) {
            Log.e("GeminiService", "AI generation error", e)
            Result.failure(e)
        }
    }

    private fun buildPrompt(
        tool: String,
        topic: String,
        platform: String,
        language: String,
        targetAudience: String,
        category: String,
        tone: String,
        additionalInstructions: String
    ): String {
        return """
            You are an elite, top-tier content strategist and creator advisor for digital video creators.
            
            Action Required: $tool
            Topic / Idea: $topic
            Target Platform: $platform
            Language: $language
            Audience: $targetAudience
            Content Category: $category
            Tone: $tone
            Additional Creator Instructions: $additionalInstructions
            
            Instructions:
            - Deliver actionable, high-CTR, high-engagement content.
            - Ensure output is clean, formatted with bullet points or numbered lists where suitable.
            - Do not include meta chatter or preamble like "Sure, here is...". Give direct results.
            - If language is Hindi or Hinglish, write in natural, modern, viral creator vocabulary.
        """.trimIndent()
    }

    private fun getFallbackCreativeTemplate(
        tool: String,
        topic: String,
        platform: String,
        language: String,
        tone: String
    ): String {
        val topicDisplay = if (topic.isBlank()) "Your Topic" else topic
        return when (tool) {
            "Generate YouTube Titles" -> """
                🔥 Viral High-CTR Titles for '$topicDisplay' ($platform):
                
                1. Why Nobody Is Talking About $topicDisplay (Shock Factor)
                2. I Tried $topicDisplay for 30 Days and This Happened
                3. The ONLY $topicDisplay Guide You'll Ever Need
                4. STOP Doing $topicDisplay Like This! (Costly Mistake)
                5. How I Mastered $topicDisplay in 10 Minutes a Day
                
                💡 Tip: Add your Gemini API key in Settings -> AI Configuration to generate infinite dynamic titles!
            """.trimIndent()

            "Generate Video Hooks" -> """
                ⚡ 3 High-Retention Hooks for '$topicDisplay':
                
                Hook 1 (Problem-Agitation):
                "If you're still struggling with $topicDisplay, chances are you're following advice from 3 years ago. Here's what actually works today."
                
                Hook 2 (Curiosity Gap):
                "What if I told you the single biggest mistake creators make with $topicDisplay takes just 60 seconds to fix?"
                
                Hook 3 (Proof / Transformation):
                "Before I figured this out, $topicDisplay was taking me hours. Watch what happens when you flip this one switch."
            """.trimIndent()

            "Suggest Hashtags" -> """
                🏷️ High-Reach Hashtags for '$topicDisplay':
                
                #${topicDisplay.replace(" ", "")} #ContentCreation #CreatorEconomy #VideoTips #ViralGrowth #TrendingNow #Shorts #TechReview #CreatorTips #DigitalStrategy
            """.trimIndent()

            "Suggest SEO Keywords" -> """
                🔍 SEO Keywords & Search Tags for '$topicDisplay':
                
                - $topicDisplay tutorial
                - best way to do $topicDisplay
                - $topicDisplay for beginners
                - $topicDisplay mistakes to avoid
                - how to master $topicDisplay 2026
                - $topicDisplay tips and tricks
            """.trimIndent()

            "Suggest Thumbnail Text" -> """
                🎨 High-Contrast Thumbnail Text Ideas:
                
                1. "DON'T DO THIS!" (Red badge)
                2. "FINALLY!" (Bold Yellow)
                3. "NEW METHOD" (Electric Cyan)
                4. "2X FASTER" (Green accent)
                5. "SECRET REVEALED" (White on dark navy)
            """.trimIndent()

            else -> """
                📝 AI Creator Suggestion for '$topicDisplay':
                
                Platform: $platform | Tone: $tone | Language: $language
                
                • Core Insight: Focus on delivering a clear, immediate payoff in the first 15 seconds.
                • Structure:
                  - 0:00 - 0:15: Visual Hook + Value Promise
                  - 0:15 - 1:30: Context & Why it matters now
                  - 1:30 - 6:00: 3 Actionable steps with visual demonstrations
                  - 6:00 - End: Recap + Subscription Call To Action
                  
                💡 To enable unlimited cloud AI generation with real-time reasoning, enter your Gemini API key in Settings -> AI Configuration!
            """.trimIndent()
        }
    }
}
