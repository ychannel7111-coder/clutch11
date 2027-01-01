package com.example.data

import android.util.Log
import com.example.util.ImageUtils
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "ScreenshotAiVerifier"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

enum class AiVerdict {
    MATCH_VERIFIED,
    MISMATCH,
    SUSPICIOUS,
    NOT_BGMI_RESULT,
    ERROR
}

data class AiVerificationResult(
    val detectedRank: String,
    val detectedKills: String,
    val isAuthentic: Boolean,
    val matchesClaim: Boolean,
    val verdict: AiVerdict,
    val statusLabel: String,
    val summary: String,
    val detectedIgn: String = "UNKNOWN",
    val detectedMatchType: String = "UNKNOWN",
    val detectedTimestamp: String = "UNKNOWN",
    val ignMatches: Boolean = true,
    val campingFlag: Boolean = false,
    val esportsPoints: Int = 0,
    val teamingRedFlag: Boolean = false,
    val detectedTeammates: String = "UNKNOWN"
)

data class PaymentReceiptResult(
    val isGenuineReceipt: Boolean,
    val isSuccessStatus: Boolean,
    val detectedAmountINR: Int?,
    val detectedUtr: String,
    val detectedReceiver: String,
    val summary: String
)

interface ScreenshotAiVerifier {
    suspend fun verifyScreenshot(
        screenshotDataUrl: String,
        claimedRank: String,
        claimedKills: String,
        matchMode: String,
        expectedIgn: String = "",
        expectedMap: String = "",
        expectedDateTime: String = "",
        expectedSquadPlayers: List<String> = emptyList()
    ): AiVerificationResult

    suspend fun verifyPaymentReceipt(
        screenshotDataUrl: String,
        expectedAmountINR: Int,
        expectedUpiId: String = ""
    ): PaymentReceiptResult
}

/**
 * Real multimodal BGMI result screenshot verifier powered by Firebase AI Logic (Gemini Vision).
 * Uses gemini-4-hydrogen (LOW) with automatic transient failover to gemini-3.5-flash-lite (MINIMAL).
 */
class FirebaseAiScreenshotVerifier : ScreenshotAiVerifier {

    private val resultSchema = Schema.obj(
        properties = mapOf(
            "detectedRank" to Schema.string(description = "Exact rank shown on screenshot like #1, #2, VICTORY, DEFEAT, or UNKNOWN"),
            "detectedKills" to Schema.string(description = "Exact kills or finishes count visible for the player/team as digits, or UNKNOWN"),
            "detectedIgn" to Schema.string(description = "Exact player IGN/username visible on the result screen, or UNKNOWN"),
            "detectedMatchType" to Schema.string(description = "Visible match type such as Custom Room, Classic, Ranked, TDM, Arena, or UNKNOWN"),
            "detectedTimestamp" to Schema.string(description = "Date or time visible on the screenshot or career result, or UNKNOWN"),
            "detectedTeammates" to Schema.string(description = "Comma-separated visible teammate IGNs on the BGMI squad result screen, or UNKNOWN"),
            "teamingRedFlag" to Schema.boolean(description = "True if visible squad roster conflicts with expected players, teammate area looks cropped/hidden, or high rank shows suspiciously minimal engagement/damage"),
            "isAuthentic" to Schema.boolean(description = "True if this appears to be a genuine unedited BGMI match result screen"),
            "matchesClaim" to Schema.boolean(description = "True if the visible rank and kills reasonably match the player's claim"),
            "ignMatches" to Schema.boolean(description = "True if detectedIgn reasonably matches expectedIgn, or if expectedIgn is not provided or unreadable"),
            "verdict" to Schema.enumeration(
                values = listOf("MATCH_VERIFIED", "MISMATCH", "SUSPICIOUS", "NOT_BGMI_RESULT"),
                description = "Overall verification verdict"
            ),
            "summary" to Schema.string(description = "Short 1-2 sentence explanation in simple English for the player/admin covering rank, kills, IGN, squad roster, and any teaming/cheating red flags")
        )
    )

    private val systemPrompt = content {
        text(
            "You are ClutchZone's strict esports referee. Inspect BGMI (Battlegrounds Mobile India) match end-screen screenshots carefully. " +
                "Detect: (1) Rank (or VICTORY/DEFEAT for TDM), (2) Kills/Finishes count, (3) Player IGN/name, (4) Visible teammate IGNs on the squad scoreboard, (5) Match Type (Custom Room vs Classic/Arena), and (6) Date/Time if visible. " +
                "Flag screenshots that are not BGMI result screens, are blurry/cropped to hide teammate names/numbers/IGN, look visibly edited/tampered, belong to a different player IGN or unregistered teammates (possible squad teaming/ringers), or show #1-#2 placement with abnormally low kills/damage. " +
                "Compare detected values strictly against the player's claimed Rank, Finishes, Expected IGN, and Registered Squad Roster."
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = resultSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary Gemini model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary Gemini model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    override suspend fun verifyScreenshot(
        screenshotDataUrl: String,
        claimedRank: String,
        claimedKills: String,
        matchMode: String,
        expectedIgn: String,
        expectedMap: String,
        expectedDateTime: String,
        expectedSquadPlayers: List<String>
    ): AiVerificationResult {
        val bitmap = ImageUtils.decodeDataUrlBitmap(screenshotDataUrl)
            ?: throw IllegalArgumentException("Could not decode the uploaded screenshot image.")

        val safeRank = claimedRank.ifBlank { "not specified" }
        val safeKills = claimedKills.ifBlank { "not specified" }
        val safeIgn = expectedIgn.ifBlank { "not specified" }
        val safeMap = expectedMap.ifBlank { "not specified" }
        val safeTime = expectedDateTime.ifBlank { "not specified" }
        val safeSquad = expectedSquadPlayers.filter { it.isNotBlank() }.joinToString(", ").ifBlank { "not specified" }

        val prompt = content {
            image(bitmap)
            text(
                "Match mode: $matchMode | Map: $safeMap | Scheduled: $safeTime. " +
                    "Expected player IGN: $safeIgn | Registered squad IGNs: $safeSquad. " +
                    "Player claimed Rank: $safeRank, Finishes/Kills: $safeKills. " +
                    "Verify authenticity, rank, kills, visible IGN & squad teammates match (anti-teaming), match type (Custom Room vs Classic), and visible timestamp."
            )
        }

        val jsonText = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("Could not read screenshot clearly. Please upload a sharper result image.")
        }

        val json = JSONObject(jsonText)
        val detectedRank = json.optString("detectedRank", "UNKNOWN")
        val detectedKills = json.optString("detectedKills", "UNKNOWN")
        val detectedIgn = json.optString("detectedIgn", "UNKNOWN")
        val detectedMatchType = json.optString("detectedMatchType", "UNKNOWN")
        val detectedTimestamp = json.optString("detectedTimestamp", "UNKNOWN")
        val detectedTeammates = json.optString("detectedTeammates", "UNKNOWN")
        val rawTeamingFlag = json.optBoolean("teamingRedFlag", false)
        val isAuthentic = json.optBoolean("isAuthentic", false)
        val matchesClaim = json.optBoolean("matchesClaim", false)
        val rawIgnMatches = json.optBoolean("ignMatches", true)
        val ignMatches = expectedIgn.isBlank() ||
            detectedIgn.equals("UNKNOWN", ignoreCase = true) ||
            rawIgnMatches

        val parsedRank = Regex("\\d+").find(detectedRank)?.value?.toIntOrNull()
        val parsedKills = Regex("\\d+").find(detectedKills)?.value?.toIntOrNull() ?: 0
        val isTdm = matchMode.contains("TDM", ignoreCase = true)
        val placementPoints = if (isTdm) 0 else when (parsedRank) {
            1 -> 10
            2 -> 6
            3 -> 5
            4 -> 4
            5 -> 3
            6 -> 2
            7, 8 -> 1
            else -> 0
        }
        val esportsPoints = placementPoints + parsedKills
        val campingFlag = !isTdm && parsedRank != null && parsedRank in 1..3 && parsedKills <= 2
        val teamingRedFlag = rawTeamingFlag || (!isTdm && parsedRank == 1 && parsedKills <= 1)

        val verdictStr = json.optString("verdict", "SUSPICIOUS")
        var verdict = when (verdictStr) {
            "MATCH_VERIFIED" -> AiVerdict.MATCH_VERIFIED
            "MISMATCH" -> AiVerdict.MISMATCH
            "NOT_BGMI_RESULT" -> AiVerdict.NOT_BGMI_RESULT
            else -> AiVerdict.SUSPICIOUS
        }
        if (verdict == AiVerdict.MATCH_VERIFIED && expectedIgn.isNotBlank() && !ignMatches) {
            verdict = AiVerdict.MISMATCH
        }

        val statusLabel = when {
            expectedIgn.isNotBlank() && !ignMatches -> "IGN MISMATCH ⚠"
            teamingRedFlag -> "REVIEW TEAMING ⚠"
            verdict == AiVerdict.MATCH_VERIFIED -> "RESULT VERIFIED ✓"
            verdict == AiVerdict.MISMATCH -> "MISMATCH ⚠"
            verdict == AiVerdict.NOT_BGMI_RESULT -> "NOT BGMI RESULT ✕"
            verdict == AiVerdict.SUSPICIOUS -> "NEEDS REVIEW ⚠"
            else -> "CHECK FAILED"
        }

        return AiVerificationResult(
            detectedRank = detectedRank,
            detectedKills = detectedKills,
            isAuthentic = isAuthentic,
            matchesClaim = matchesClaim,
            verdict = verdict,
            statusLabel = statusLabel,
            summary = json.optString("summary", "Inspection complete."),
            detectedIgn = detectedIgn,
            detectedMatchType = detectedMatchType,
            detectedTimestamp = detectedTimestamp,
            ignMatches = ignMatches,
            campingFlag = campingFlag,
            esportsPoints = esportsPoints,
            teamingRedFlag = teamingRedFlag,
            detectedTeammates = detectedTeammates
        )
    }

    private val receiptSchema = Schema.obj(
        properties = mapOf(
            "isGenuineReceipt" to Schema.boolean(description = "True if image is a genuine UPI payment app receipt from PhonePe, Google Pay, Paytm, BHIM, or bank UPI"),
            "isSuccessStatus" to Schema.boolean(description = "True ONLY if the receipt clearly shows Completed, Paid, or Payment Successful (false for Pending, Processing, Failed, or Declined)"),
            "detectedAmountINR" to Schema.integer(description = "Exact rupee amount paid as an integer (e.g. 49), or 0 if unreadable"),
            "detectedUtr" to Schema.string(description = "Exact 12-digit UTR or UPI Ref Number visible on the receipt (digits only), or empty string if unreadable"),
            "detectedReceiver" to Schema.string(description = "Payee name or UPI ID shown on the receipt, or UNKNOWN"),
            "summary" to Schema.string(description = "Short 1-sentence verification note in simple English")
        )
    )

    private val receiptModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = receiptSchema
                maxOutputTokens = 1024
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            systemInstruction = content {
                text(
                    "You inspect Indian UPI payment receipt screenshots (PhonePe, Google Pay, Paytm, BHIM, Amazon Pay, bank apps). " +
                        "Extract strictly: whether it is a genuine completed UPI receipt, the exact rupee amount paid, the exact 12-digit UTR / UPI Reference Number (digits only, strip spaces), and receiver name/UPI. " +
                        "Flag failed, pending, cropped, or edited images as isSuccessStatus=false or isGenuineReceipt=false."
                )
            }
        )
    }

    override suspend fun verifyPaymentReceipt(
        screenshotDataUrl: String,
        expectedAmountINR: Int,
        expectedUpiId: String
    ): PaymentReceiptResult {
        val bitmap = ImageUtils.decodeDataUrlBitmap(screenshotDataUrl)
            ?: throw IllegalArgumentException("Could not decode the payment screenshot.")

        val safeUpi = expectedUpiId.ifBlank { "not specified" }
        val prompt = content {
            image(bitmap)
            text(
                "Expected payment amount: INR $expectedAmountINR. Expected receiver UPI: $safeUpi. " +
                    "Verify if this is a successful completed UPI payment receipt and extract the exact 12-digit UTR / UPI Ref No."
            )
        }

        val jsonText = withTimeout(PRIMARY_TIMEOUT_MS) {
            val buffer = StringBuilder()
            receiptModel.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) buffer.append(delta)
            }
            buffer.toString()
        }
        if (jsonText.isBlank()) {
            throw IllegalStateException("Could not read payment receipt clearly. Upload a clear full screenshot.")
        }
        val json = JSONObject(jsonText)
        val rawUtr = json.optString("detectedUtr", "").filter(Char::isDigit)
        val amount = json.optInt("detectedAmountINR", 0).takeIf { it > 0 }
        return PaymentReceiptResult(
            isGenuineReceipt = json.optBoolean("isGenuineReceipt", false),
            isSuccessStatus = json.optBoolean("isSuccessStatus", false),
            detectedAmountINR = amount,
            detectedUtr = rawUtr,
            detectedReceiver = json.optString("detectedReceiver", "UNKNOWN"),
            summary = json.optString("summary", "Receipt scanned.")
        )
    }
}
