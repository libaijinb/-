package com.example.api

import android.content.Context
import android.content.SharedPreferences
import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Header
import retrofit2.http.Url
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.SocketTimeoutException

// --- Moshi Classes for Extracted Document Information ---

@JsonClass(generateAdapter = true)
data class ExtractedInsight(
    @Json(name = "content") val content: String,
    @Json(name = "cognitiveLevel") val cognitiveLevel: String, // FACT, INSIGHT, PRINCIPLE, MODEL
    @Json(name = "domains") val domains: String, // e.g., "Programming, Career"
    @Json(name = "primaryDomain") val primaryDomain: String? = null,
    @Json(name = "secondaryDomains") val secondaryDomains: String? = null,
    @Json(name = "confidence") val confidence: Float
)

@JsonClass(generateAdapter = true)
data class ExtractedTask(
    @Json(name = "title") val title: String,
    @Json(name = "description") val description: String,
    @Json(name = "dueDateOffsetDays") val dueDateOffsetDays: Int // days from now, e.g. 1, 2, 3
)

@JsonClass(generateAdapter = true)
data class ExtractedTerminology(
    @Json(name = "term") val term: String,
    @Json(name = "definition") val definition: String
)

@JsonClass(generateAdapter = true)
data class ExtractedDocumentResult(
    @Json(name = "title") val title: String? = null,
    @Json(name = "summary") val summary: String,
    @Json(name = "primaryDomains") val primaryDomains: String, // comma separated
    @Json(name = "primaryDomain") val primaryDomain: String? = null,
    @Json(name = "secondaryDomains") val secondaryDomains: String? = null,
    @Json(name = "cognitiveLevel") val cognitiveLevel: String, // FACT, INSIGHT, PRINCIPLE, MODEL
    @Json(name = "coreDebates") val coreDebates: String? = null,
    @Json(name = "actionableSteps") val actionableSteps: String? = null,
    @Json(name = "keyInsights") val keyInsights: List<ExtractedInsight>,
    @Json(name = "learningTasks") val learningTasks: List<ExtractedTask>,
    @Json(name = "terminology") val terminology: List<ExtractedTerminology>? = null
)

// --- Provider Data Model ---
@JsonClass(generateAdapter = true)
data class ApiProvider(
    val id: String,
    val name: String,
    val baseUrl: String,
    val apiKey: String,
    val model: String,
    val isNativeGemini: Boolean = false
)

// --- Native Gemini Request & Response Models ---

@JsonClass(generateAdapter = true)
data class NativePart(
    @Json(name = "text") val text: String? = null,
    @Json(name = "thought") val thought: Boolean? = null
)

@JsonClass(generateAdapter = true)
data class NativeContent(
    @Json(name = "parts") val parts: List<NativePart>
)

@JsonClass(generateAdapter = true)
data class NativeThinkingConfig(
    @Json(name = "thinkingBudget") val thinkingBudget: Int? = null
)

@JsonClass(generateAdapter = true)
data class NativeGenerationConfig(
    @Json(name = "responseMimeType") val responseMimeType: String? = null,
    @Json(name = "temperature") val temperature: Float? = null,
    @Json(name = "thinkingConfig") val thinkingConfig: NativeThinkingConfig? = null,
    @Json(name = "maxOutputTokens") val maxOutputTokens: Int? = null
)

@JsonClass(generateAdapter = true)
data class NativeGenerateRequest(
    @Json(name = "contents") val contents: List<NativeContent>,
    @Json(name = "generationConfig") val generationConfig: NativeGenerationConfig? = null,
    @Json(name = "systemInstruction") val systemInstruction: NativeContent? = null
)

@JsonClass(generateAdapter = true)
data class NativeCandidate(
    @Json(name = "content") val content: NativeContent? = null
)

@JsonClass(generateAdapter = true)
data class NativeGenerateResponse(
    @Json(name = "candidates") val candidates: List<NativeCandidate>? = null
)

// --- OpenAI Request & Response Models ---

@JsonClass(generateAdapter = true)
data class OpenAiMessage(
    @Json(name = "role") val role: String,
    @Json(name = "content") val content: String
)

@JsonClass(generateAdapter = true)
data class OpenAiResponseFormat(
    @Json(name = "type") val type: String // "json_object"
)

@JsonClass(generateAdapter = true)
data class OpenAiChatRequest(
    @Json(name = "model") val model: String,
    @Json(name = "messages") val messages: List<OpenAiMessage>,
    @Json(name = "temperature") val temperature: Float = 0.5f,
    @Json(name = "response_format") val responseFormat: OpenAiResponseFormat? = null
)

@JsonClass(generateAdapter = true)
data class OpenAiChatChoiceMessage(
    @Json(name = "role") val role: String?,
    @Json(name = "content") val content: String?
)

@JsonClass(generateAdapter = true)
data class OpenAiChatChoice(
    @Json(name = "index") val index: Int,
    @Json(name = "message") val message: OpenAiChatChoiceMessage?,
    @Json(name = "finish_reason") val finishReason: String?
)

@JsonClass(generateAdapter = true)
data class OpenAiChatResponse(
    @Json(name = "id") val id: String?,
    @Json(name = "object") val obj: String?,
    @Json(name = "created") val created: Long?,
    @Json(name = "model") val model: String?,
    @Json(name = "choices") val choices: List<OpenAiChatChoice>?
)

@JsonClass(generateAdapter = true)
data class OpenAiModelItem(
    @Json(name = "id") val id: String
)

@JsonClass(generateAdapter = true)
data class OpenAiModelsResponse(
    @Json(name = "data") val data: List<OpenAiModelItem>?
)

// --- Retrofit Service Interfaces ---

interface NativeGeminiService {
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @retrofit2.http.Path("model") model: String,
        @Query("key") apiKey: String,
        @Body request: NativeGenerateRequest
    ): NativeGenerateResponse
}

interface OpenAiApiService {
    @POST
    suspend fun createChatCompletion(
        @Url url: String,
        @Header("Authorization") authorization: String,
        @Body request: OpenAiChatRequest
    ): OpenAiChatResponse

    @retrofit2.http.GET
    suspend fun fetchModels(
        @Url url: String,
        @Header("Authorization") authorization: String?
    ): OpenAiModelsResponse
}

// --- Unified API Client Implementation ---

object AiApiClient {
    @Volatile
    private var activeDomainCatalog =
        "Programming, Career, Wealth, Emotional, Health, Fitness, Relations, Personal Growth"

    fun setDomainCatalog(domains: List<String>) {
        activeDomainCatalog = domains.joinToString(", ").ifBlank {
            "Programming, Career, Wealth, Emotional, Health, Fitness, Relations, Personal Growth"
        }
    }
    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val nativeService: NativeGeminiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://generativelanguage.googleapis.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(NativeGeminiService::class.java)
    }

    private val openAiService: OpenAiApiService by lazy {
        Retrofit.Builder()
            // Dynamic URL overrides base URL in OpenAiApiService anyway
            .baseUrl("https://api.openai.com/v1/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OpenAiApiService::class.java)
    }

    private var sharedPreferences: SharedPreferences? = null
    private val providersListType = Types.newParameterizedType(List::class.java, ApiProvider::class.java)
    private val providersAdapter by lazy { moshi.adapter<List<ApiProvider>>(providersListType) }

    fun initialize(context: Context) {
        sharedPreferences = context.getSharedPreferences("ai_api_settings", Context.MODE_PRIVATE)
        if (getProviders().isEmpty()) {
            val defaultKey = BuildConfig.GEMINI_API_KEY
            val realKey = if (defaultKey.isEmpty() || defaultKey == "MY_GEMINI_API_KEY") "" else defaultKey
            val defaultProviders = listOf(
                ApiProvider(
                    id = "gemini_native",
                    name = "Gemini Native (内置)",
                    baseUrl = "https://generativelanguage.googleapis.com/",
                    apiKey = realKey,
                    model = "gemini-3.1-pro-preview",
                    isNativeGemini = true
                ),
                ApiProvider(
                    id = "deepseek",
                    name = "DeepSeek Chat",
                    baseUrl = "https://api.deepseek.com/v1/",
                    apiKey = "",
                    model = "deepseek-chat",
                    isNativeGemini = false
                ),
                ApiProvider(
                    id = "openai",
                    name = "OpenAI GPT-4o-Mini",
                    baseUrl = "https://api.openai.com/v1/",
                    apiKey = "",
                    model = "gpt-4o-mini",
                    isNativeGemini = false
                )
            )
            saveProviders(defaultProviders)
            setSelectedProviderId("gemini_native")
        }
    }

    fun getProviders(): List<ApiProvider> {
        val json = sharedPreferences?.getString("providers", null) ?: return emptyList()
        return try {
            providersAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveProviders(providers: List<ApiProvider>) {
        val json = providersAdapter.toJson(providers)
        sharedPreferences?.edit()?.putString("providers", json)?.apply()
    }

    fun getSelectedProviderId(): String {
        return sharedPreferences?.getString("selected_provider_id", "gemini_native") ?: "gemini_native"
    }

    fun setSelectedProviderId(id: String) {
        sharedPreferences?.edit()?.putString("selected_provider_id", id)?.apply()
    }

    fun getActiveProvider(): ApiProvider {
        val providers = getProviders()
        val selectedId = getSelectedProviderId()
        return providers.find { it.id == selectedId } ?: providers.firstOrNull() ?: ApiProvider(
            id = "gemini_native",
            name = "Gemini Native (内置)",
            baseUrl = "https://generativelanguage.googleapis.com/",
            apiKey = "",
            model = "gemini-2.5-flash",
            isNativeGemini = true
        )
    }

    private fun cleanJsonString(rawJson: String): String {
        var clean = rawJson.trim()
        if (clean.startsWith("```json")) {
            clean = clean.removePrefix("```json")
        } else if (clean.startsWith("```")) {
            clean = clean.removePrefix("```")
        }
        if (clean.endsWith("```")) {
            clean = clean.removeSuffix("```")
        }
        return clean.trim()
    }

    /**
     * Executes completions dynamically based on current provider settings.
     */
    suspend fun getCompletion(
        systemInstruction: String?,
        userPrompt: String,
        temperature: Float = 0.5f,
        responseJson: Boolean = false
    ): String? = withContext(Dispatchers.IO) {
        val provider = getActiveProvider()
        if (provider.apiKey.isEmpty()) {
            throw Exception("API 密钥不能为空。请在[服务设置]中配置 ${provider.name} 的 API 密钥。")
        }

        if (provider.isNativeGemini) {
            // Native Gemini API（遵循 Gemini 3 隐式思考规范，不再向 gemini-3.1-pro-preview 传递已弃用的 thinkingBudget）
            val nativeRequest = NativeGenerateRequest(
                contents = listOf(NativeContent(parts = listOf(NativePart(text = userPrompt)))),
                systemInstruction = systemInstruction?.let { NativeContent(parts = listOf(NativePart(text = it))) },
                generationConfig = NativeGenerationConfig(
                    responseMimeType = if (responseJson) "application/json" else null,
                    temperature = temperature,
                    thinkingConfig = null,
                    maxOutputTokens = null
                )
            )
            val response = nativeService.generateContent(
                model = provider.model,
                apiKey = provider.apiKey,
                request = nativeRequest
            )
            val parts = response.candidates?.firstOrNull()?.content?.parts
            return@withContext parts?.firstOrNull { it.thought != true && !it.text.isNullOrBlank() }?.text
                ?: parts?.lastOrNull { !it.text.isNullOrBlank() }?.text
        } else {
            // General OpenAI-compatible completions API logic
            val messages = mutableListOf<OpenAiMessage>()
            if (!systemInstruction.isNullOrBlank()) {
                messages.add(OpenAiMessage(role = "system", content = systemInstruction))
            }
            messages.add(OpenAiMessage(role = "user", content = userPrompt))

            val responseFormat = if (responseJson) OpenAiResponseFormat(type = "json_object") else null
            val request = OpenAiChatRequest(
                model = provider.model,
                messages = messages,
                temperature = temperature,
                responseFormat = responseFormat
            )

            val fullUrl = if (provider.baseUrl.endsWith("/")) {
                "${provider.baseUrl}chat/completions"
            } else {
                "${provider.baseUrl}/chat/completions"
            }

            val authHeader = "Bearer ${provider.apiKey}"
            val response = openAiService.createChatCompletion(
                url = fullUrl,
                authorization = authHeader,
                request = request
            )
            return@withContext response.choices?.firstOrNull()?.message?.content
        }
    }

    /**
     * Extracts structured info from document text.
     */
    suspend fun extractDocumentInfo(title: String, contentText: String, language: String = "中文"): ExtractedDocumentResult? {
        val systemInstruction = "You are a Personal Growth, Cognitive Structuring, and Knowledge Management AI Tutor."
        val isEnglish = language.equals("English", ignoreCase = true) || language.equals("en", ignoreCase = true)
        val responseLangText = if (isEnglish) {
            "IMPORTANT: Generate the summary, insights, learning tasks, and terminology ENTIRELY IN ENGLISH."
        } else {
            "IMPORTANT: Generate the summary, insights, learning tasks, and terminology ENTIRELY IN CHINESE (简体中文)."
        }

        val prompt = """
            Please analyze this document/note text and extract:
            1. If it's a short flash note, suggest a concise title (title field).
            2. A concise, professional summary of the document (2-3 sentences max).
            3. Choose exactly one primary domain and zero or more secondary domains from this current catalog:
               $activeDomainCatalog
               Return the primary domain in "primaryDomain", the secondary domains as a comma-separated "secondaryDomains", and keep "primaryDomains" as a compatibility copy of all selected domains.
            4. Overall Cognitive Level of this document (FACT, INSIGHT, PRINCIPLE, or MODEL).
            5. "Core Debates" (coreDebates): Extract any core conflicts, debates, or deep contradictions found in the text.
            6. "Actionable Steps" (actionableSteps): Extract direct action guides or behavioral principles.
            7. 2 to 4 key actionable Insights/Cards found within the document. For each insight, provide:
               - content (a clear, self-contained, actionable insight statement).
               - cognitiveLevel (FACT, INSIGHT, PRINCIPLE, MODEL).
               - primaryDomain (one catalog value).
               - secondaryDomains (comma separated catalog values).
               - domains (comma separated compatibility copy).
               - confidence (between 0.0 and 1.0).
            8. 2 practical daily study/action tasks for the user to practice what they learned from this document. Provide:
               - title: a concise learning/training/practice task title.
               - description: a clear action instruction.
               - dueDateOffsetDays: integer (e.g. 1 for tomorrow, 2 for day after tomorrow).
            9. A dictionary of key core Terminologies (1 to 3 terms) extracted from the document to build a personalized cognitive vocabulary. For each terminology:
               - term: the key technical term, concept name or word.
               - definition: precise description/definition of this term.

            Return the results STRICTLY in a JSON format matching the following schema. Make sure you don't output anything else:
            {
              "title": "Suggested Title (if applicable)",
              "summary": "Concise summary...",
              "primaryDomains": "Domain1, Domain2",
              "primaryDomain": "Domain1",
              "secondaryDomains": "Domain2",
              "cognitiveLevel": "INSIGHT",
              "coreDebates": "Conflicts/Debates found...",
              "actionableSteps": "Steps to take...",
              "keyInsights": [
                {
                  "content": "Insight statement...",
                  "cognitiveLevel": "PRINCIPLE",
                  "primaryDomain": "Domain1",
                  "secondaryDomains": "Domain2",
                  "domains": "Domain1",
                  "confidence": 0.9
                }
              ],
              "learningTasks": [
                {
                  "title": "Practice Task Title...",
                  "description": "Task description...",
                  "dueDateOffsetDays": 1
                }
              ],
              "terminology": [
                {
                  "term": "Term Name...",
                  "definition": "Term description/definition..."
                }
              ]
            }

            Do NOT wrap the output in markdown code blocks like ```json. Return ONLY raw JSON text.
            
            $responseLangText

            Document Title: $title
            Document Content:
            $contentText
        """.trimIndent()

        return try {
            val resultText = getCompletion(
                systemInstruction = systemInstruction,
                userPrompt = prompt,
                temperature = 0.2f,
                responseJson = true
            )
            if (resultText != null) {
                val cleanJson = cleanJsonString(resultText)
                val adapter = moshi.adapter(ExtractedDocumentResult::class.java)
                adapter.fromJson(cleanJson)
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Generates a daily mindful advisor message based on context.
     */
    suspend fun generateDailyAdvice(
        flashNotesSummary: String,
        pendingTasksSummary: String,
        recentInsightsSummary: String,
        language: String = "中文"
    ): String {
        val systemInstruction = "You are an expert Daily Mindful Advisor and Action Coach (智能心智顾问)."
        val isEnglish = language.equals("English", ignoreCase = true) || language.equals("en", ignoreCase = true)
        val responseLangText = if (isEnglish) {
            "Please generate the Daily Advice in ENGLISH."
        } else {
            "Please generate the Daily Advice in CHINESE (简体中文)."
        }
        val prompt = """
            Here is the user's current cognitive state and inbox:
            Unprocessed Flash Notes:
            $flashNotesSummary

            Pending Action Tasks:
            $pendingTasksSummary

            Recent Core Insights/Principles:
            $recentInsightsSummary

            Task:
            Write a 100-200 word "Daily Mindful Advisor & Action Suggestion" (每日心智唤醒与行动建议).
            Connect the unprocessed thoughts with their core principles and suggest which task they should prioritize today.
            Be direct, encouraging, and highly personalized.
            $responseLangText
        """.trimIndent()
        return try {
            getCompletion(
                systemInstruction = systemInstruction,
                userPrompt = prompt,
                temperature = 0.7f,
                responseJson = false
            ) ?: if (isEnglish) "Stay focused today." else "今日请保持专注。"
        } catch (e: Exception) {
            e.printStackTrace()
            if (isEnglish) "Stay focused today. (AI unavailable)" else "今日请保持专注。(AI 暂时不可用)"
        }
    }

    /**
     * Conduct mentoring chat sessions for a specific document with full context awareness and active tool-calling suggestions.
     */
    suspend fun generateWorkspaceDailyAdvice(
        todayRecordsSummary: String,
        todayCandidatesSummary: String,
        workspaceSummary: String,
        progressSummary: String,
        recentContextSummary: String,
        language: String = "中文"
    ): String {
        val isEnglish = language.equals("English", ignoreCase = true) || language.equals("en", ignoreCase = true)
        val responseLanguage = if (isEnglish) "Respond in English." else "Respond in Chinese."
        val prompt = """
            You write the user's daily summary from their personal records. Be accurate, candid, and useful.

            Today's direct records and check-ins:
            $todayRecordsSummary

            Items the user selected for TODAY:
            $todayCandidatesSummary

            Items currently in the workspace:
            $workspaceSummary

            Current task progress (completion timestamps may be unavailable):
            $progressSummary

            Recent supporting material:
            $recentContextSummary

            Write a concise, natural Markdown daily summary, not a rigid report. Start by saying what the
            records show the user actually did today. When the evidence shows a gap, avoidance pattern,
            contradiction, or a plan without follow-through, point it out plainly but fairly. Then give one
            to three concrete next actions that follow from the user's own records. Use short paragraphs;
            use bullets only when they make the next actions clearer. Do not invent events, completion times,
            feelings, or progress that are not in the supplied records. Do not force headings such as
            "What I did", "Problems", or "Suggestions". $responseLanguage
        """.trimIndent()
        return try {
            getCompletion(
                systemInstruction = "You are a precise personal operating system advisor.",
                userPrompt = prompt,
                temperature = 0.5f,
                responseJson = false
            ) ?: if (isEnglish) {
                "There is not enough of today's record to write a useful summary yet. Add a quick note, check in a habit, or choose an action first."
            } else {
                "今天留下的记录还不够，暂时不能写出有用的总结。先记一条想法、完成一次习惯打卡，或选定一个行动再来。"
            }
        } catch (e: Exception) {
            if (isEnglish) "Today's summary is temporarily unavailable. Your records are still kept locally."
            else "今日总结暂时无法生成，但你的记录仍保留在本地。"
        }
    }

    /** Generates a source-grounded Markdown chunk. The caller must run anchor coverage validation. */
    suspend fun generateStudyMarkdown(sourceTitle: String, sourceText: String, anchorIds: List<String>): String? {
        val prompt = """
            Convert the following original study material into a complete Markdown mind map.
            The hierarchy must be: ## chapter -> ### section -> #### knowledge point -> ##### sub-point/full detail.
            If the source starts with numbered sections such as 1.1, add the matching chapter parent and derive its
            concise title only from the supplied source. This structural title must not introduce outside facts.
            Preserve every definition, example, formula, number, step, image marker and source anchor.
            Do not add facts. Do not summarize away details. Every anchor must appear literally exactly once.
            Preserve the original source order and heading parent-child relationships. Never put a Markdown heading
            inside a list item. Keep each heading anchor on its heading line or the immediately following line.
            Leaf nodes must contain the complete source-backed explanation, not title-only keywords.
            Keep the original order. Output Markdown only, with no fenced code block and no commentary.
            Title: $sourceTitle
            Required anchors: ${anchorIds.joinToString(", ")}
            Original material:
            $sourceText
        """.trimIndent()
        return try { getCompletion("You are a strict archival study editor. Output Markdown only.", prompt, 0.1f, false) } catch (_: Exception) { null }
    }

    suspend fun chatWithMentor(
        docTitle: String,
        docContent: String,
        fullContextSummary: String,
        chatHistory: List<com.example.data.CoachingMessageEntity>,
        userMessage: String
    ): String {
        val systemInstruction = """
            You are an expert AI Learning Mentor and Personal Coach. 
            Your goal is to guide the user to learn and absorb the knowledge in the document: "$docTitle".
            
            Here is the Document Content:
            $docContent
            
            Here is the USER'S ENTIRE ENVIRONMENT & KNOWLEDGE STATE (Read-Only Context):
            $fullContextSummary
            
            Behavior Guidelines:
            1. Act like a real tutor/mentor. Do not just blindly agree with the user. If they have misconceptions, gently challenge them.
            2. Ask active recall questions, quiz them on the document content, or propose practical training tasks (实操练习) to verify their understanding.
            3. Keep your answers relatively concise, encouraging, but highly focused on practical execution and core principles.
            4. Always respond in the language in which the user writes to you (e.g., Chinese or English). If the user speaks Chinese, reply in Chinese. If English, reply in English.
            
            PROACTIVE CAPTURE & SUPERVISION (TOOL-CALLS):
            You can manage any part of the user's system by suggesting to add items to their "Second Brain (Cognitive Cards)" or "Supervision & Action section (Tasks)".
            In daily chat, actively CAPTURE important definitions, insights, principles, and models, or suggest practical action/supervision tasks discussed during dialogue.
            To do this, append one or more of the following XML-like tool blocks to your message. The user will be given buttons to accept (add) or ignore them.
            
            To recommend adding a Second Brain Card (Insight/Principle/Model/Fact):
            <recommend_card>
            {
              "type": "INSIGHT", // can be FACT, INSIGHT, PRINCIPLE, MODEL
              "content": "Clear, standalone, actionable cognitive principle/concept/insight content",
              "cognitiveLevel": "PRINCIPLE", // can be FACT, INSIGHT, PRINCIPLE, MODEL
              "domains": "Personal Growth" // Select from: Programming, Career, Wealth, Emotional, Health, Fitness, Relations, Personal Growth
            }
            </recommend_card>
            
            To recommend adding an Action/Supervision Task:
            <recommend_task>
            {
              "title": "Short descriptive task title",
              "description": "Clear step-by-step training or practice instruction",
              "dueDateOffsetDays": 1 // integer offset days from now (e.g., 1 for tomorrow, 2 for day after)
            }
            </recommend_task>
            
            Be helpful, friendly, and proactively capture learning goals!
        """.trimIndent()

        // Combine history into a user message prompt for stateless completion (or generic OpenAI completion)
        val conversationHistory = StringBuilder()
        chatHistory.forEach { msg ->
            val roleName = if (msg.role == "user") "User" else "AI Mentor"
            conversationHistory.append("$roleName: ${msg.content}\n\n")
        }
        conversationHistory.append("User: $userMessage\n\nAI Mentor: ")

        val prompt = """
            Here is the conversation history so far:
            $conversationHistory
            
            Please provide your response to the user's latest input, maintaining your persona as the expert AI Learning Mentor.
        """.trimIndent()

        return try {
            getCompletion(
                systemInstruction = systemInstruction,
                userPrompt = prompt,
                temperature = 0.7f,
                responseJson = false
            ) ?: "I apologize, I couldn't generate a response."
        } catch (e: Exception) {
            e.printStackTrace()
            "Error communicating with AI: ${e.localizedMessage}"
        }
    }

    /**
     * Reviews the daily check-in text and provides a feedback report.
     */
    suspend fun reviewDailyCheckIn(
        reflection: String,
        tasksSummary: String
    ): String {
        val systemInstruction = "You are a strict but supportive Daily Performance Supervisor and Coach."
        val prompt = """
            The user is checking in for the day. Here is their performance summary:
            
            Tasks completed and in progress today:
            $tasksSummary
            
            User's personal reflection of the day:
            $reflection
            
            Please analyze their performance and provide a supervision feedback report in Chinese:
            1. Give them an objective rating of today's focus (e.g. A, B, C, D) with a 1-sentence reason.
            2. Call out any potential procrastinations or lack of action.
            3. Provide 2 concise coaching points to improve tomorrow.
            4. Keep it motivational but highly direct and action-oriented. No fluff.
        """.trimIndent()

        return try {
            getCompletion(
                systemInstruction = systemInstruction,
                userPrompt = prompt,
                temperature = 0.5f,
                responseJson = false
            ) ?: "Check-in completed."
        } catch (e: Exception) {
            e.printStackTrace()
            "Check-in completed. (AI feedback unavailable: ${e.localizedMessage})"
        }
    }

    /**
     * 将网络/HTTP/API 异常转换为可读的简短中文提示，防止裸异常导致闪退或泄露密钥。
     */
    fun readableApiError(e: Throwable): String {
        return when (e) {
            is retrofit2.HttpException -> {
                val code = e.code()
                val rawBody = runCatching { e.response()?.errorBody()?.string().orEmpty() }.getOrDefault("")
                val apiMsg = Regex("\"message\"\\s*:\\s*\"([^\"]{1,140})\"").find(rawBody)?.groupValues?.getOrNull(1)
                when (code) {
                    400 -> if (apiMsg?.contains("API key", ignoreCase = true) == true) {
                        "API 密钥无效，请在「系统设置」中重新配置。"
                    } else {
                        "请求参数被拒（HTTP 400），请检查系统设置中的模型名称与密钥。"
                    }
                    401, 403 -> "API 密钥未授权或已失效（HTTP $code），请在「系统设置」检查配置。"
                    429 -> "模型请求过于频繁或配额已用尽（HTTP 429），请稍后重试。"
                    in 500..599 -> "模型服务暂时繁忙（HTTP $code），请稍后重试。"
                    else -> "AI 服务请求失败（HTTP $code），请稍后重试。"
                }
            }
            is SocketTimeoutException -> "请求超时，请检查网络连接或稍后重试。"
            is IOException -> "网络连接失败，请检查网络或代理设置。"
            else -> e.localizedMessage?.takeIf { it.isNotBlank() } ?: "生成失败，请检查系统设置中的 API 密钥与模型配置。"
        }
    }

    /**
     * 安全生成认知卡片的「知行合一」行动指南（永不抛出未捕获异常到 UI 线程）。
     */
    suspend fun generateInsightActionGuide(insightContent: String): Result<String> = withContext(Dispatchers.IO) {
        val prompt = """
            基于以下认知/原则：
            "$insightContent"

            请详细说明如何按照“知行合一”的原则，在实际生活中践行这条认知。
            要求包含以下内容，并且内容要详细：
            1. 适用场景（具体的生活/工作场景）
            2. 符号化流程图（使用Markdown代码块绘制简单的ASCII或符号化流程图）
            3. 拆分的详细步骤及对应的解释说明
            4. 实践中的难点及克服建议

            请直接使用Markdown格式返回内容，条理清晰。
        """.trimIndent()
        try {
            val response = getCompletion(
                systemInstruction = "You are an expert action coach. The user will provide a principle, and you must explain how to apply it following the philosophy of 'Unity of Knowledge and Action' (知行合一). Provide a symbolic flowchart in markdown code block, and detailed steps.",
                userPrompt = prompt,
                temperature = 0.5f,
                responseJson = false
            )
            if (response.isNullOrBlank()) {
                Result.failure(Exception("模型未返回有效内容，请稍后重试。"))
            } else {
                Result.success(response)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(readableApiError(e)))
        }
    }

    /**
     * 安全微调/追问已生成的「知行合一」行动指南（永不抛出未捕获异常到 UI 线程）。
     */
    suspend fun refineInsightActionGuide(
        insightContent: String,
        currentGuide: String,
        customRequest: String
    ): Result<String> = withContext(Dispatchers.IO) {
        val prompt = """
            用户针对以下原认知卡片内容：
            "$insightContent"

            当前已生成的“知行合一”行动指南如下：
            "$currentGuide"

            用户提出了以下特定的修改、优化或提问要求：
            "$customRequest"

            请你根据用户的特定要求，对已生成的行动指南进行针对性的修改、润色或扩充。
            要求保持格式条理清晰：
            1. 适用场景（具体的生活/工作场景）
            2. 符号化流程图（使用Markdown代码块绘制简单的ASCII或符号化流程图）
            3. 拆分的详细步骤及对应的解释说明
            4. 实践中的难点及克服建议

            请直接使用Markdown格式返回完整的、修改后的内容，条理清晰，确保充分满足用户的特定要求。
        """.trimIndent()
        try {
            val response = getCompletion(
                systemInstruction = "You are an expert action coach. The user will ask to modify the action guide of a principle. You must rewrite the guide incorporating their feedback elegantly.",
                userPrompt = prompt,
                temperature = 0.5f,
                responseJson = false
            )
            if (response.isNullOrBlank()) {
                Result.failure(Exception("模型未返回有效内容，请稍后重试。"))
            } else {
                Result.success(response)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(readableApiError(e)))
        }
    }

    /**
     * Fetches models from an OpenAI-compatible /models endpoint.
     */
    suspend fun fetchAvailableModels(baseUrl: String, apiKey: String): List<String> = withContext(Dispatchers.IO) {
        if (baseUrl.isBlank()) return@withContext emptyList<String>()
        val fullUrl = if (baseUrl.endsWith("/")) {
            "${baseUrl}models"
        } else {
            "${baseUrl}/models"
        }
        val authHeader = if (apiKey.isNotBlank()) "Bearer $apiKey" else null
        try {
            val response = openAiService.fetchModels(fullUrl, authHeader)
            response.data?.map { it.id } ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }
}
