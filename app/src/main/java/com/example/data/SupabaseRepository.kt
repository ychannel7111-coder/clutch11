package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

sealed class SignUpOutcome {
    data class Authenticated(val session: AuthSession) : SignUpOutcome()
    data object NeedsEmailVerification : SignUpOutcome()
    data class Error(val message: String) : SignUpOutcome()
}

data class RpcOutcome(
    val ok: Boolean,
    val message: String = ""
)

class SupabaseRepository {

    private val baseUrl: String = ClutchConfig.SUPABASE_URL.trimEnd('/')
    private val anonKey: String = ClutchConfig.SUPABASE_PUBLISHABLE_KEY

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private val client = OkHttpClient.Builder()
        .connectionPool(okhttp3.ConnectionPool(8, 5, TimeUnit.MINUTES))
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .callTimeout(30, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    val isConfigured: Boolean
        get() = baseUrl.startsWith("http") && anonKey.isNotBlank()

    suspend fun signUp(
        email: String,
        password: String,
        ign: String,
        playerId: String
    ): SignUpOutcome = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext SignUpOutcome.Error("Supabase backend not configured.")
        try {
            val payload = JSONObject().apply {
                put("email", email.trim())
                put("password", password)
                put("data", JSONObject().apply {
                    put("ign", ign.trim().uppercase(Locale.US))
                    put("player_id", playerId.trim())
                })
            }
            val request = Request.Builder()
                .url("$baseUrl/auth/v1/signup")
                .addHeader("apikey", anonKey)
                .addHeader("Content-Type", "application/json")
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                val json = raw.toJsonObjectOrNull() ?: JSONObject()
                if (!response.isSuccessful) {
                    return@withContext SignUpOutcome.Error(extractAuthError(json, "Sign up failed."))
                }
                val accessToken = json.optString("access_token", "")
                val refreshToken = json.optString("refresh_token", "")
                val userObj = json.optJSONObject("user")
                val userId = userObj?.optString("id", "").orEmpty().ifBlank { json.optString("id", "") }
                if (accessToken.isNotBlank() && userId.isNotBlank()) {
                    SignUpOutcome.Authenticated(
                        AuthSession(
                            accessToken = accessToken,
                            refreshToken = refreshToken,
                            userId = userId,
                            email = userObj?.optString("email", email).orEmpty()
                        )
                    )
                } else {
                    SignUpOutcome.NeedsEmailVerification
                }
            }
        } catch (e: Exception) {
            SignUpOutcome.Error(e.message ?: "Connection error")
        }
    }

    suspend fun signIn(email: String, password: String): Result<AuthSession> =
        withContext(Dispatchers.IO) {
            if (!isConfigured) return@withContext Result.failure(IllegalStateException("Backend not configured."))
            try {
                val payload = JSONObject().apply {
                    put("email", email.trim())
                    put("password", password)
                }
                val request = Request.Builder()
                    .url("$baseUrl/auth/v1/token?grant_type=password")
                    .addHeader("apikey", anonKey)
                    .addHeader("Content-Type", "application/json")
                    .post(payload.toString().toRequestBody(jsonMediaType))
                    .build()

                client.newCall(request).execute().use { response ->
                    val raw = response.body?.string().orEmpty()
                    val json = raw.toJsonObjectOrNull() ?: JSONObject()
                    if (!response.isSuccessful) {
                        return@withContext Result.failure(
                            IllegalStateException(extractAuthError(json, "Invalid email or password."))
                        )
                    }
                    val accessToken = json.optString("access_token", "")
                    val refreshToken = json.optString("refresh_token", "")
                    val userObj = json.optJSONObject("user")
                    val userId = userObj?.optString("id", "").orEmpty()
                    if (accessToken.isBlank() || userId.isBlank()) {
                        return@withContext Result.failure(IllegalStateException("Invalid login response."))
                    }
                    Result.success(
                        AuthSession(
                            accessToken = accessToken,
                            refreshToken = refreshToken,
                            userId = userId,
                            email = userObj?.optString("email", email).orEmpty()
                        )
                    )
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun refreshSession(refreshToken: String): AuthSession? = withContext(Dispatchers.IO) {
        if (!isConfigured || refreshToken.isBlank()) return@withContext null
        try {
            val payload = JSONObject().put("refresh_token", refreshToken)
            val request = Request.Builder()
                .url("$baseUrl/auth/v1/token?grant_type=refresh_token")
                .addHeader("apikey", anonKey)
                .addHeader("Content-Type", "application/json")
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                val json = response.body?.string().orEmpty().toJsonObjectOrNull() ?: return@withContext null
                val access = json.optString("access_token", "")
                val refresh = json.optString("refresh_token", refreshToken)
                val userObj = json.optJSONObject("user")
                val uid = userObj?.optString("id", "").orEmpty()
                if (access.isBlank() || uid.isBlank()) null
                else AuthSession(access, refresh, uid, userObj?.optString("email", "").orEmpty())
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun signOut(accessToken: String) = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("$baseUrl/auth/v1/logout")
                .addHeader("apikey", anonKey)
                .addHeader("Authorization", "Bearer $accessToken")
                .post("{}".toRequestBody(jsonMediaType))
                .build()
            client.newCall(request).execute().close()
        } catch (_: Exception) {
            // Best effort server logout
        }
    }

    fun buildOAuthUrl(provider: String, codeChallenge: String): String {
        val redirect = URLEncoder.encode(OAUTH_REDIRECT_URI, "UTF-8")
        val challenge = URLEncoder.encode(codeChallenge, "UTF-8")
        return "$baseUrl/auth/v1/authorize?provider=$provider&redirect_to=$redirect&code_challenge=$challenge&code_challenge_method=s256"
    }

    suspend fun exchangePkceCode(authCode: String, codeVerifier: String): Result<AuthSession> =
        withContext(Dispatchers.IO) {
            if (!isConfigured) return@withContext Result.failure(IllegalStateException("Backend not configured."))
            try {
                val payload = JSONObject()
                    .put("auth_code", authCode)
                    .put("code_verifier", codeVerifier)
                val request = Request.Builder()
                    .url("$baseUrl/auth/v1/token?grant_type=pkce")
                    .addHeader("apikey", anonKey)
                    .addHeader("Content-Type", "application/json")
                    .post(payload.toString().toRequestBody(jsonMediaType))
                    .build()

                client.newCall(request).execute().use { response ->
                    val raw = response.body?.string().orEmpty()
                    val json = raw.toJsonObjectOrNull() ?: JSONObject()
                    if (!response.isSuccessful) {
                        return@withContext Result.failure(
                            IllegalStateException(extractAuthError(json, "Social login failed."))
                        )
                    }
                    val accessToken = json.optString("access_token", "")
                    val refreshToken = json.optString("refresh_token", "")
                    val userObj = json.optJSONObject("user")
                    val userId = userObj?.optString("id", "").orEmpty()
                    if (accessToken.isBlank() || userId.isBlank()) {
                        return@withContext Result.failure(IllegalStateException("Invalid OAuth session."))
                    }
                    Result.success(
                        AuthSession(
                            accessToken = accessToken,
                            refreshToken = refreshToken,
                            userId = userId,
                            email = userObj?.optString("email", "").orEmpty()
                        )
                    )
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun fetchUserForAccessToken(accessToken: String, refreshToken: String): Result<AuthSession> =
        withContext(Dispatchers.IO) {
            if (!isConfigured || accessToken.isBlank()) {
                return@withContext Result.failure(IllegalStateException("Missing access token."))
            }
            try {
                val request = Request.Builder()
                    .url("$baseUrl/auth/v1/user")
                    .addHeader("apikey", anonKey)
                    .addHeader("Authorization", "Bearer $accessToken")
                    .get()
                    .build()

                client.newCall(request).execute().use { response ->
                    val raw = response.body?.string().orEmpty()
                    val json = raw.toJsonObjectOrNull() ?: JSONObject()
                    if (!response.isSuccessful) {
                        return@withContext Result.failure(
                            IllegalStateException(extractAuthError(json, "Could not fetch user profile."))
                        )
                    }
                    val userId = json.optString("id", "")
                    if (userId.isBlank()) {
                        return@withContext Result.failure(IllegalStateException("Invalid user profile."))
                    }
                    Result.success(
                        AuthSession(
                            accessToken = accessToken,
                            refreshToken = refreshToken,
                            userId = userId,
                            email = json.optString("email", "")
                        )
                    )
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    companion object {
        const val OAUTH_REDIRECT_URI = "clutch11://auth/callback"
    }

    suspend fun fetchAllData(
        session: AuthSession,
        fetchAdminQueues: Boolean = true
    ): Result<ClutchDb> = coroutineScope {
        try {
            val token = session.accessToken
            val uid = session.userId

            val cfgDef = async { getArray("app_config?select=*&key=eq.economy", token) }
            val banDef = async { getArray("banned_player_ids?select=player_id&limit=500", token) }
            val profDef = async { getArray("profiles?select=*&order=wins.desc&limit=250", token) }
            val matchDef = async { getArray("matches?select=*&order=created_at.desc&limit=60", token) }
            val entryDef = async { getArray("match_entries?select=*&limit=500", token) }
            val roomDef = async { getArray("match_rooms?select=*&limit=60", token) }
            val packDef = async { getArray("uc_packs?select=*&order=uc_amount.asc&limit=30", token) }
            val rewDef = async {
                val limit = if (fetchAdminQueues) 100 else 60
                getArray("reward_requests?select=*&order=created_at.desc&limit=$limit", token)
            }
            val proDef = async {
                if (fetchAdminQueues) {
                    getArray("pro_requests?select=*&order=created_at.desc&limit=100", token)
                } else {
                    getArray("pro_requests?select=*&user_id=eq.$uid&order=created_at.desc&limit=20", token)
                }
            }
            val repDef = async {
                if (fetchAdminQueues) {
                    getArray("hacker_reports?select=*&order=created_at.desc&limit=100", token)
                } else {
                    JSONArray()
                }
            }
            val txDef = async { getArray("transactions?select=*&user_id=eq.$uid&order=created_at.desc&limit=50", token) }
            val notifDef = async { getArray("notifications?select=*&order=created_at.desc&limit=20", token) }

            val cfgArr = cfgDef.await()
            val banArr = banDef.await()
            val profArr = profDef.await()
            val matchArr = matchDef.await()
            val entryArr = entryDef.await()
            val roomArr = roomDef.await()
            val packArr = packDef.await()
            val rewArr = rewDef.await()
            val proArr = proDef.await()
            val repArr = repDef.await()
            val txArr = txDef.await()
            val notifArr = notifDef.await()

            // Group entries by match_id
            val entriesByMatch = mutableMapOf<String, MutableList<JSONObject>>()
            for (i in 0 until entryArr.length()) {
                val e = entryArr.optJSONObject(i) ?: continue
                val mid = e.optString("match_id", "")
                if (mid.isNotBlank()) entriesByMatch.getOrPut(mid) { mutableListOf() }.add(e)
            }

            // Map rooms by match_id
            val roomsByMatch = mutableMapOf<String, JSONObject>()
            for (i in 0 until roomArr.length()) {
                val r = roomArr.optJSONObject(i) ?: continue
                val mid = r.optString("match_id", "")
                if (mid.isNotBlank()) roomsByMatch[mid] = r
            }

            val matches = buildList {
                for (i in 0 until matchArr.length()) {
                    val m = matchArr.optJSONObject(i) ?: continue
                    val mid = m.optString("id", "")
                    val entries = entriesByMatch[mid].orEmpty()
                    val teams = mutableMapOf<String, JoinedTeam>()
                    val joinedIds = mutableListOf<String>()

                    for (e in entries) {
                        val eUid = e.optString("user_id", "")
                        if (eUid.isBlank()) continue
                        joinedIds.add(eUid)
                        val playersJson = e.optJSONArray("players")
                        val players = buildList {
                            if (playersJson != null) {
                                for (pIdx in 0 until playersJson.length()) {
                                    val name = playersJson.optString(pIdx, "")
                                    if (name.isNotBlank()) add(name)
                                }
                            }
                        }
                        val shot = if (e.isNull("screenshot_url")) null else e.optString("screenshot_url", "").ifBlank { null }
                        val rawTeamName = e.optString("team_name", "")
                        val netMatch = Regex("\\s*\\[N:([A-Za-z0-9]+)\\]\\s*$").find(rawTeamName)
                        val cleanTeamName = if (netMatch != null) {
                            rawTeamName.removeRange(netMatch.range).trim()
                        } else {
                            rawTeamName
                        }
                        val netTag = netMatch?.groupValues?.getOrNull(1).orEmpty()
                        teams[eUid] = JoinedTeam(
                            teamName = cleanTeamName,
                            players = players,
                            rank = e.optString("rank_achieved", ""),
                            kills = if (e.isNull("kills")) "" else e.optString("kills", ""),
                            screenshot = shot,
                            verified = e.optBoolean("verified", false),
                            networkTag = netTag
                        )
                    }

                    val rm = roomsByMatch[mid]
                    val prizeUC = m.optInt("prize_uc", 0)
                    val breakdown = parsePrizeBreakdown(m.optJSONArray("prize_breakdown"), prizeUC)

                    add(
                        MatchItem(
                            id = mid,
                            title = m.optString("title", "BGMI Scrim"),
                            mode = m.optString("mode", "SQUAD"),
                            map = m.optString("map", "Erangel"),
                            dateTime = m.optString("date_time", ""),
                            prizeUC = prizeUC,
                            winnersLabel = m.optString("winners_label", "Top 3 Win"),
                            prizeBreakdown = breakdown,
                            rules = if (m.isNull("rules")) "" else m.optString("rules", ""),
                            filledSlots = entries.size,
                            maxSlots = m.optInt("max_slots", 25).coerceAtLeast(1),
                            slotUnit = m.optString("slot_unit", "Squads"),
                            entryCost = m.optInt("entry_cost", 0),
                            status = m.optString("status", "UPCOMING"),
                            streamUrl = if (m.isNull("stream_url")) "" else m.optString("stream_url", ""),
                            roomId = rm?.optString("room_id", "").orEmpty(),
                            roomPass = rm?.optString("room_pass", "").orEmpty(),
                            joinedUserIds = joinedIds,
                            joinedTeams = teams
                        )
                    )
                }
            }

            val users = buildList {
                var hasSelf = false
                for (i in 0 until profArr.length()) {
                    val u = profArr.optJSONObject(i) ?: continue
                    val uId = u.optString("id", "")
                    if (uId == uid) hasSelf = true
                    add(
                        UserProfile(
                            id = uId,
                            ign = u.optString("ign", "PLAYER"),
                            playerId = if (u.isNull("player_id")) "" else u.optString("player_id", ""),
                            coins = u.optInt("coins", 0),
                            wins = u.optInt("wins", 0),
                            matchesPlayed = u.optInt("matches_played", 0),
                            totalCoinsEarned = u.optInt("total_coins_earned", 0),
                            lastCheckInDate = if (u.isNull("last_checkin_date")) null else u.optString("last_checkin_date", ""),
                            isPro = u.optBoolean("is_pro", false),
                            isBanned = u.optBoolean("is_banned", false),
                            role = u.optString("role", "player"),
                            referralCode = u.optString("referral_code", "CLUTCH11"),
                            referralsCount = u.optInt("referrals_count", 0),
                            claimedWelcomeRef = u.optBoolean("claimed_welcome_ref", false),
                            adsWatchedToday = u.optInt("ads_watched_today", 0),
                            lastAdDate = if (u.isNull("last_ad_date")) null else u.optString("last_ad_date", "")
                        )
                    )
                }
                if (!hasSelf && uid.isNotBlank()) {
                    val selfArr = getArray("profiles?select=*&id=eq.$uid&limit=1", token)
                    val u = selfArr.optJSONObject(0)
                    if (u != null) {
                        add(
                            UserProfile(
                                id = u.optString("id", ""),
                                ign = u.optString("ign", "PLAYER"),
                                playerId = if (u.isNull("player_id")) "" else u.optString("player_id", ""),
                                coins = u.optInt("coins", 0),
                                wins = u.optInt("wins", 0),
                                matchesPlayed = u.optInt("matches_played", 0),
                                totalCoinsEarned = u.optInt("total_coins_earned", 0),
                                lastCheckInDate = if (u.isNull("last_checkin_date")) null else u.optString("last_checkin_date", ""),
                                isPro = u.optBoolean("is_pro", false),
                                isBanned = u.optBoolean("is_banned", false),
                                role = u.optString("role", "player"),
                                referralCode = u.optString("referral_code", "CLUTCH11"),
                                referralsCount = u.optInt("referrals_count", 0),
                                claimedWelcomeRef = u.optBoolean("claimed_welcome_ref", false),
                                adsWatchedToday = u.optInt("ads_watched_today", 0),
                                lastAdDate = if (u.isNull("last_ad_date")) null else u.optString("last_ad_date", "")
                            )
                        )
                    }
                }
            }

            val bannedIds = buildList {
                for (i in 0 until banArr.length()) {
                    val b = banArr.optJSONObject(i) ?: continue
                    val pid = b.optString("player_id", "")
                    if (pid.isNotBlank()) add(pid)
                }
            }

            val ecoJson = cfgArr.optJSONObject(0)?.optJSONObject("value")
            val expiryMapObj = ecoJson?.optJSONObject("proExpiryMap")
            val proExpiryMap = buildMap<String, Long> {
                if (expiryMapObj != null) {
                    val keys = expiryMapObj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val ts = expiryMapObj.optLong(k, 0L)
                        if (ts > 0L) put(k, ts)
                    }
                }
            }
            val tierMapObj = ecoJson?.optJSONObject("userTierMap")
            val userTierMap = buildMap<String, String> {
                if (tierMapObj != null) {
                    val keys = tierMapObj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val v = tierMapObj.optString(k, "").uppercase()
                        if (v == "ELITE" || v == "PRO") put(k, v)
                    }
                }
            }
            val nowMs = System.currentTimeMillis()
            val dayMs = 24L * 60L * 60L * 1000L
            val usersWithExpiry = users.map { user ->
                val exp = proExpiryMap[user.id]
                val tier = userTierMap[user.id]
                if (!user.isPro || exp == null || user.role == "admin") {
                    user.copy(isElite = user.isPro && tier == "ELITE")
                } else {
                    val remainingMs = exp - nowMs
                    if (remainingMs <= 0L) {
                        user.copy(isPro = false, isElite = false, proDaysLeft = 0, proExpired = true)
                    } else {
                        val daysLeft = ((remainingMs + dayMs - 1L) / dayMs).toInt().coerceAtLeast(1)
                        user.copy(
                            isPro = true,
                            isElite = tier == "ELITE",
                            proDaysLeft = daysLeft,
                            proExpired = false
                        )
                    }
                }
            }

            val me = usersWithExpiry.find { it.id == uid }
            val economy = EconomyConfig(
                totalAdViews = ecoJson?.optInt("totalAdViews", 1420) ?: 1420,
                adRatePerViewINR = ecoJson?.optDouble("adRatePerViewINR", 0.25) ?: 0.25,
                sponsorMonthlyINR = ecoJson?.optInt("sponsorMonthlyINR", 500) ?: 500,
                proPriceINR = ecoJson?.optInt("proPriceINR", 49) ?: 49,
                giveawaySharePercent = ecoJson?.optInt("giveawaySharePercent", 30) ?: 30,
                adsWatchedTodayBySelf = me?.adsWatchedToday ?: 0,
                lastAdDate = me?.lastAdDate,
                maxAdsPerDay = ecoJson?.optInt("maxAdsPerDay", 5) ?: 5,
                latestVersionCode = ecoJson?.optInt("latestVersionCode", 0) ?: 0,
                latestVersionName = ecoJson?.optString("latestVersionName", "") ?: "",
                updateUrl = ecoJson?.optString("updateUrl", "") ?: "",
                updateMessage = ecoJson?.optString("updateMessage", "") ?: "",
                partnerOfferTitle = ecoJson?.optString("partnerOfferTitle", "") ?: "",
                partnerOfferUrl = ecoJson?.optString("partnerOfferUrl", "") ?: "",
                proPaymentUrl = ecoJson?.optString("proPaymentUrl", "") ?: "",
                admobBannerUnitId = ecoJson?.optString("admobBannerUnitId", "") ?: "",
                admobRewardedUnitId = ecoJson?.optString("admobRewardedUnitId", "") ?: "",
                proExpiryMap = proExpiryMap,
                autoDailyMatchEnabled = ecoJson?.optBoolean("autoDailyMatchEnabled", false) ?: false,
                autoMatchErangel = ecoJson?.optBoolean("autoMatchErangel", true) ?: true,
                autoMatchLivik = ecoJson?.optBoolean("autoMatchLivik", false) ?: false,
                autoMatchTdm = ecoJson?.optBoolean("autoMatchTdm", false) ?: false,
                autoMatchPrizeUC = ecoJson?.optInt("autoMatchPrizeUC", 60) ?: 60,
                autoMatchLastDate = ecoJson?.optString("autoMatchLastDate", "") ?: "",
                antiCollusionStrict = ecoJson?.optBoolean("antiCollusionStrict", true) ?: true,
                requireRegisteredSquadmates = ecoJson?.optBoolean("requireRegisteredSquadmates", true) ?: true,
                elitePriceINR = ecoJson?.optInt("elitePriceINR", 99) ?: 99,
                userTierMap = userTierMap,
                homeSponsorTitle = ecoJson?.optString("homeSponsorTitle", "") ?: "",
                homeSponsorSubtitle = ecoJson?.optString("homeSponsorSubtitle", "") ?: "",
                homeSponsorUrl = ecoJson?.optString("homeSponsorUrl", "") ?: "",
                dailyScrimSchedule = ecoJson?.optString("dailyScrimSchedule", "Daily 9:00 PM Scrim • Sunday Mega Lobby")
                    ?.ifBlank { "Daily 9:00 PM Scrim • Sunday Mega Lobby" }
                    ?: "Daily 9:00 PM Scrim • Sunday Mega Lobby"
            )

            val ucPacks = buildList {
                for (i in 0 until packArr.length()) {
                    val p = packArr.optJSONObject(i) ?: continue
                    add(
                        UcPack(
                            id = p.optString("id", ""),
                            ucAmount = p.optInt("uc_amount", 60),
                            coinCost = p.optInt("coin_cost", 1000),
                            label = p.optString("label", "UC Pack"),
                            popular = p.optBoolean("popular", false)
                        )
                    )
                }
            }

            val rewardRequests = buildList {
                for (i in 0 until rewArr.length()) {
                    val r = rewArr.optJSONObject(i) ?: continue
                    add(
                        RewardRequest(
                            id = r.optString("id", ""),
                            userId = r.optString("user_id", ""),
                            ign = r.optString("ign", ""),
                            playerId = r.optString("player_id", ""),
                            ucAmount = r.optInt("uc_amount", 0),
                            coinCost = r.optInt("coin_cost", 0),
                            status = r.optString("status", "PENDING"),
                            createdAt = formatDateShort(r.optString("created_at", ""))
                        )
                    )
                }
            }

            val proRequests = buildList {
                for (i in 0 until proArr.length()) {
                    val p = proArr.optJSONObject(i) ?: continue
                    val rawUtr = p.optString("utr", "")
                    val hashMatch = Regex("\\s*\\[H:([A-Za-z0-9]+)\\]").find(rawUtr)
                    val tierMatch = Regex("\\s*\\[T:(PRO|ELITE)\\]").find(rawUtr)
                    val verifiedFlag = rawUtr.contains("[V:1]")
                    val cleanUtr = rawUtr
                        .replace(Regex("\\s*\\[H:[A-Za-z0-9]+\\]"), "")
                        .replace(Regex("\\s*\\[T:(PRO|ELITE)\\]"), "")
                        .replace(Regex("\\s*\\[V:[01]\\]"), "")
                        .trim()
                    val amt = p.optInt("amount_inr", 49)
                    val tier = tierMatch?.groupValues?.getOrNull(1)
                        ?: if (amt >= (ecoJson?.optInt("elitePriceINR", 99) ?: 99)) "ELITE" else "PRO"
                    add(
                        ProRequest(
                            id = p.optString("id", ""),
                            userId = p.optString("user_id", ""),
                            ign = p.optString("ign", ""),
                            amountINR = amt,
                            utr = cleanUtr,
                            status = p.optString("status", "PENDING"),
                            createdAt = formatDateShort(p.optString("created_at", "")),
                            proofHash = hashMatch?.groupValues?.getOrNull(1).orEmpty(),
                            receiptVerified = verifiedFlag,
                            tier = tier
                        )
                    )
                }
            }

            val hackerReports = buildList {
                for (i in 0 until repArr.length()) {
                    val r = repArr.optJSONObject(i) ?: continue
                    add(
                        HackerReport(
                            id = r.optString("id", ""),
                            suspectIgn = r.optString("suspect_ign", ""),
                            suspectPlayerId = r.optString("suspect_player_id", "UNKNOWN"),
                            matchTitle = r.optString("match_title", ""),
                            reason = r.optString("reason", ""),
                            reportedBy = r.optString("reported_by", ""),
                            status = r.optString("status", "OPEN"),
                            createdAt = formatDateShort(r.optString("created_at", ""))
                        )
                    )
                }
            }

            val transactions = buildList {
                for (i in 0 until txArr.length()) {
                    val t = txArr.optJSONObject(i) ?: continue
                    add(
                        CoinTransaction(
                            id = t.optString("id", ""),
                            userId = t.optString("user_id", ""),
                            title = t.optString("title", ""),
                            amount = t.optInt("amount", 0),
                            type = t.optString("type", ""),
                            date = formatDateTimeShort(t.optString("created_at", ""))
                        )
                    )
                }
            }

            val notifications = buildList {
                for (i in 0 until notifArr.length()) {
                    val n = notifArr.optJSONObject(i) ?: continue
                    add(
                        AppNotification(
                            id = n.optString("id", ""),
                            title = n.optString("title", ""),
                            body = n.optString("body", ""),
                            time = formatTimeShort(n.optString("created_at", "")),
                            read = false
                        )
                    )
                }
            }

            Result.success(
                ClutchDb(
                    currentUserId = uid,
                    bannedPlayerIds = bannedIds,
                    economy = economy,
                    notifications = notifications,
                    hackerReports = hackerReports,
                    proRequests = proRequests,
                    users = usersWithExpiry,
                    matches = matches,
                    ucPacks = ucPacks,
                    transactions = transactions,
                    rewardRequests = rewardRequests
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun callRpc(
        accessToken: String,
        rpcName: String,
        params: JSONObject = JSONObject()
    ): RpcOutcome = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("$baseUrl/rest/v1/rpc/$rpcName")
                .addHeader("apikey", anonKey)
                .addHeader("Authorization", "Bearer $accessToken")
                .addHeader("Content-Type", "application/json")
                .post(params.toString().toRequestBody(jsonMediaType))
                .build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val err = raw.toJsonObjectOrNull()?.let {
                        it.optString("message", "").ifBlank { it.optString("error", "Request failed.") }
                    } ?: "Request failed (${response.code})"
                    return@withContext RpcOutcome(false, err)
                }
                val json = raw.toJsonObjectOrNull()
                if (json != null && json.has("ok")) {
                    RpcOutcome(json.optBoolean("ok", false), json.optString("message", ""))
                } else {
                    RpcOutcome(true, "")
                }
            }
        } catch (e: Exception) {
            RpcOutcome(false, e.message ?: "Network error")
        }
    }

    suspend fun submitProRequest(
        accessToken: String,
        userId: String,
        ign: String,
        amountINR: Int,
        utrPayload: String
    ): RpcOutcome = withContext(Dispatchers.IO) {
        val rpcTwoParams = JSONObject()
            .put("p_utr", utrPayload)
            .put("p_amount_inr", amountINR)
        val firstTry = callRpc(accessToken, "submit_pro_request", rpcTwoParams)
        if (firstTry.ok) return@withContext firstTry

        val errLower = firstTry.message.lowercase(Locale.US)
        val missingFn = "could not find" in errLower || "pgrst202" in errLower || "404" in errLower
        if (!missingFn) return@withContext firstTry

        val secondTry = callRpc(
            accessToken,
            "submit_pro_request",
            JSONObject().put("p_utr", utrPayload)
        )
        if (secondTry.ok) return@withContext secondTry

        // Fallback to direct PostgREST insert on pro_requests if RLS permits
        try {
            val payload = JSONObject()
                .put("user_id", userId)
                .put("ign", ign)
                .put("amount_inr", amountINR)
                .put("utr", utrPayload)
                .put("status", "PENDING")
            val request = Request.Builder()
                .url("$baseUrl/rest/v1/pro_requests")
                .addHeader("apikey", anonKey)
                .addHeader("Authorization", "Bearer $accessToken")
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=minimal")
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    RpcOutcome(true, "")
                } else {
                    val raw = response.body?.string().orEmpty()
                    val msg = raw.toJsonObjectOrNull()?.optString("message", "").orEmpty()
                        .ifBlank { "Could not submit PRO request (${response.code})." }
                    RpcOutcome(false, msg)
                }
            }
        } catch (e: Exception) {
            RpcOutcome(false, e.message ?: "Network error")
        }
    }

    private suspend fun getArray(pathAndQuery: String, accessToken: String): JSONArray =
        withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url("$baseUrl/rest/v1/$pathAndQuery")
                .addHeader("apikey", anonKey)
                .addHeader("Authorization", "Bearer $accessToken")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext JSONArray()
                val raw = response.body?.string().orEmpty()
                try {
                    JSONArray(raw)
                } catch (_: Exception) {
                    JSONArray()
                }
            }
        }

    private fun parsePrizeBreakdown(arr: JSONArray?, totalUC: Int): List<PrizeRow> {
        if (arr == null || arr.length() == 0) return buildPrizeBreakup(totalUC)
        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                add(
                    PrizeRow(
                        rank = obj.optString("rank", "#${i + 1}"),
                        prize = obj.optString("prize", ""),
                        share = obj.optString("share", "")
                    )
                )
            }
        }.ifEmpty { buildPrizeBreakup(totalUC) }
    }

    private fun extractAuthError(json: JSONObject, fallback: String): String {
        return json.optString("msg", "")
            .ifBlank { json.optString("error_description", "") }
            .ifBlank { json.optString("message", "") }
            .ifBlank { json.optString("error", fallback) }
    }

    private fun String.toJsonObjectOrNull(): JSONObject? {
        if (isBlank()) return null
        return try {
            JSONObject(this)
        } catch (_: Exception) {
            null
        }
    }

    private fun parseIsoDate(iso: String): java.util.Date? {
        if (iso.isBlank()) return null
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSSSSXXX",
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'"
        )
        for (p in patterns) {
            try {
                val sdf = SimpleDateFormat(p, Locale.US)
                sdf.timeZone = TimeZone.getTimeZone("UTC")
                return sdf.parse(iso)
            } catch (_: Exception) {
            }
        }
        return null
    }

    private fun formatDateShort(iso: String): String {
        val d = parseIsoDate(iso) ?: return iso.take(10)
        return SimpleDateFormat("MMM d, yyyy", Locale.US).format(d)
    }

    private fun formatDateTimeShort(iso: String): String {
        val d = parseIsoDate(iso) ?: return iso.take(16)
        return SimpleDateFormat("MMM d, hh:mm a", Locale.US).format(d)
    }

    private fun formatTimeShort(iso: String): String {
        val d = parseIsoDate(iso) ?: return ""
        return SimpleDateFormat("hh:mm a", Locale.US).format(d)
    }
}
