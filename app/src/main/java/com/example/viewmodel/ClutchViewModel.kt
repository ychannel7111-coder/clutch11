package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiVerdict
import com.example.data.AiVerificationResult
import com.example.data.AppTab
import com.example.data.AuthSession
import com.example.data.ClutchDb
import com.example.data.EconomyConfig
import com.example.data.FirebaseAiScreenshotVerifier
import com.example.data.MatchItem
import com.example.data.NewMatchDraft
import com.example.data.PaymentReceiptResult
import com.example.data.ReportPreset
import com.example.data.ScreenshotAiVerifier
import com.example.data.SessionStore
import com.example.data.SignUpOutcome
import com.example.data.SupabaseRepository
import com.example.data.ToastMessage
import com.example.data.ToastType
import com.example.data.UcPack
import com.example.data.UserProfile
import com.example.data.buildPrizeBreakup
import com.example.data.getTodayIST
import com.example.util.ImageUtils
import com.example.utils.AntiCheatHelper
import com.example.utils.MatchNotificationHelper
import com.example.utils.MatchTimeHelper
import com.example.utils.SquadPrizeHelper
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class ClutchUiState(
    val isConnecting: Boolean = true,
    val isRefreshing: Boolean = false,
    val authBusy: Boolean = false,
    val session: AuthSession? = null,
    val db: ClutchDb = ClutchDb(),
    val activeTab: AppTab = AppTab.HOME,
    val modeFilter: String = "All",
    val leaderboardSort: String = "wins",
    val toast: ToastMessage? = null,
    // Modals
    val watchLiveMatch: MatchItem? = null,
    val prizeModalMatch: MatchItem? = null,
    val joinModalMatch: MatchItem? = null,
    val proofModalMatch: MatchItem? = null,
    val reportModalOpen: Boolean = false,
    val reportPreset: ReportPreset = ReportPreset(),
    val adModalOpen: Boolean = false,
    val adTimer: Int = 0,
    val proModalOpen: Boolean = false,
    val referModalOpen: Boolean = false,
    val notifModalOpen: Boolean = false,
    val privacyModalOpen: Boolean = false,
    val guideModalOpen: Boolean = false,
    val proofUploading: Boolean = false,
    val aiChecking: Boolean = false,
    val aiCheckResult: AiVerificationResult? = null,
    val adminAiCheckingKey: String? = null,
    val adminAiResults: Map<String, AiVerificationResult> = emptyMap(),
    val playProActive: Boolean = false,
    val proReceiptScanning: Boolean = false,
    val proReceiptResult: PaymentReceiptResult? = null,
    val proSubmitting: Boolean = false,
    val profileSaving: Boolean = false,
    val playerCity: String = "",
    val checkInStreak: Int = 0
) {
    val currentUser: UserProfile
        get() {
            val base = db.users.find { it.id == db.currentUserId } ?: UserProfile(
                id = session?.userId ?: "guest",
                ign = "PLAYER"
            )
            return if (playProActive && !base.isPro) base.copy(isPro = true) else base
        }

    val needsBgmiSetup: Boolean
        get() {
            val loadedProfile = db.users.find { it.id == db.currentUserId } ?: return false
            if (isConnecting || loadedProfile.role == "admin" || loadedProfile.isBanned) return false
            val validPid = Regex("^\\d{8,12}$").matches(loadedProfile.playerId.trim())
            val trimmedIgn = loadedProfile.ign.trim()
            val autoIgn = trimmedIgn.isBlank() ||
                trimmedIgn.equals("PLAYER", ignoreCase = true) ||
                Regex("^PLAYER_[0-9A-F]{4}$", RegexOption.IGNORE_CASE).matches(trimmedIgn)
            return !validPid || autoIgn
        }

    val isSelfBanned: Boolean
        get() = currentUser.isBanned || (currentUser.playerId.isNotBlank() && db.bannedPlayerIds.contains(currentUser.playerId))

    val hasClaimedToday: Boolean
        get() = currentUser.lastCheckInDate == getTodayIST()

    val filteredMatches: List<MatchItem>
        get() = db.matches.filter { modeFilter == "All" || it.mode.equals(modeFilter, ignoreCase = true) }

    val joinedMatches: List<MatchItem>
        get() = db.matches.filter { it.joinedUserIds.contains(currentUser.id) }

    val pendingReqCount: Int
        get() = db.rewardRequests.count { it.status == "PENDING" } +
            db.proRequests.count { it.status == "PENDING" }

    val openReportsCount: Int
        get() = db.hackerReports.count { it.status == "OPEN" }

    val unreadNotifs: Int
        get() = db.notifications.count { !it.read }

    val activePrizeModalMatch: MatchItem?
        get() = prizeModalMatch?.let { modal -> db.matches.find { it.id == modal.id } ?: modal }
}

class ClutchViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = SupabaseRepository()
    private val sessionStore = SessionStore(application.applicationContext)
    private val aiVerifier: ScreenshotAiVerifier = FirebaseAiScreenshotVerifier()

    private val _uiState = MutableStateFlow(ClutchUiState())
    val uiState: StateFlow<ClutchUiState> = _uiState.asStateFlow()

    private var toastJob: Job? = null
    private var adTimerJob: Job? = null
    private var syncJob: Job? = null
    private var seenAlertIds: MutableSet<String> = mutableSetOf()
    private var alertsSeeded: Boolean = false
    private var autoMatchRunning: Boolean = false
    private var lastAutoAttemptDate: String = ""
    private val refreshInFlight = java.util.concurrent.atomic.AtomicBoolean(false)
    private var syncErrorCount: Int = 0
    @Volatile private var appInForeground: Boolean = true
    private var lastSyncAtMs: Long = 0L
    private var knownRole: String? = null
    private val activeActionLocks: MutableSet<String> = java.util.Collections.synchronizedSet(mutableSetOf())

    private fun launchLocked(key: String, block: suspend () -> Unit) {
        if (!activeActionLocks.add(key)) return
        viewModelScope.launch {
            try {
                block()
            } finally {
                activeActionLocks.remove(key)
            }
        }
    }

    init {
        restoreSession()
    }

    private fun restoreSession() {
        viewModelScope.launch {
            val savedCity = sessionStore.loadPlayerCity()
            val (streakDate, streakCount) = sessionStore.loadCheckInStreak()
            val today = getTodayIST()
            val yest = getYesterdayIST()
            val effectiveStreak = if (streakDate == today || streakDate == yest) streakCount else 0
            _uiState.update { it.copy(playerCity = savedCity, checkInStreak = effectiveStreak) }
            val saved = sessionStore.loadSession()
            if (saved != null) {
                val refreshed = repo.refreshSession(saved.refreshToken) ?: saved
                if (refreshed !== saved) sessionStore.saveSession(refreshed)
                _uiState.update { it.copy(session = refreshed) }
                refreshCloudData(refreshed, initial = true)
                startAutoSync()
            } else {
                _uiState.update { it.copy(isConnecting = false) }
            }
        }
    }

    private fun startAutoSync() {
        syncJob?.cancel()
        syncJob = viewModelScope.launch {
            while (true) {
                val intervalMs = when {
                    syncErrorCount <= 0 -> 45_000L
                    syncErrorCount == 1 -> 60_000L
                    syncErrorCount == 2 -> 90_000L
                    else -> 120_000L
                }
                delay(intervalMs)
                if (!appInForeground) continue
                val s = _uiState.value.session ?: break
                refreshCloudData(s, silent = true)
            }
        }
    }

    fun setAppForeground(inForeground: Boolean) {
        val wasForeground = appInForeground
        appInForeground = inForeground
        if (inForeground && !wasForeground) {
            val s = _uiState.value.session ?: return
            if (System.currentTimeMillis() - lastSyncAtMs > 30_000L) {
                viewModelScope.launch { refreshCloudData(s, silent = true) }
            }
        }
    }

    fun manualRefresh() {
        val s = _uiState.value.session ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            refreshCloudData(s)
            _uiState.update { it.copy(isRefreshing = false) }
        }
    }

    private suspend fun refreshCloudData(
        session: AuthSession,
        initial: Boolean = false,
        silent: Boolean = false
    ) {
        if (!refreshInFlight.compareAndSet(false, true)) return
        val shouldFetchAdminQueues = initial || knownRole == null || knownRole == "admin"
        val result = try {
            repo.fetchAllData(session, fetchAdminQueues = shouldFetchAdminQueues)
        } finally {
            refreshInFlight.set(false)
        }
        result.onSuccess { db ->
            syncErrorCount = 0
            lastSyncAtMs = System.currentTimeMillis()
            db.users.find { it.id == db.currentUserId }?.let { knownRole = it.role }
            val appCtx = getApplication<Application>().applicationContext
            if (!alertsSeeded) {
                seenAlertIds = sessionStore.loadSeenAlertIds().toMutableSet()
                // Seed existing alerts silently on initial open so login never spams old notifications.
                db.notifications.forEach { seenAlertIds.add("n_${it.id}") }
                db.matches.forEach { m ->
                    if (m.status.equals("UPCOMING", ignoreCase = true) || m.status.equals("LIVE", ignoreCase = true)) {
                        seenAlertIds.add("new_match_${m.id}")
                    }
                    if (m.status.equals("LIVE", ignoreCase = true) && m.joinedUserIds.contains(db.currentUserId)) {
                        seenAlertIds.add("live_${m.id}")
                    }
                    if (m.roomId.isNotBlank() && m.joinedUserIds.contains(db.currentUserId)) {
                        seenAlertIds.add("room_ready_${m.id}_${m.roomId}")
                    }
                }
                sessionStore.saveSeenAlertIds(seenAlertIds)
                alertsSeeded = true
            } else {
                var changed = false
                db.matches.forEach { match ->
                    if (match.status.equals("UPCOMING", ignoreCase = true) || match.status.equals("LIVE", ignoreCase = true)) {
                        val newKey = "new_match_${match.id}"
                        if (seenAlertIds.add(newKey)) {
                            changed = true
                            val startMs = MatchTimeHelper.parseMatchStartMillis(match.dateTime)
                            val remMin = MatchTimeHelper.minutesUntil(startMs)
                            val extraTime = if (remMin != null && remMin in 1..180) " • Starts in ${remMin}m!" else ""
                            MatchNotificationHelper.showCountdownAlert(
                                context = appCtx,
                                notificationId = newKey.hashCode(),
                                title = "New BGMI Match: ${match.title}",
                                message = "${match.mode} • ${match.map} • ${match.prizeUC} UC Prize • ${match.dateTime}$extraTime",
                                targetStartMillis = startMs
                            )
                        }
                    }
                    if (match.roomId.isNotBlank() && match.joinedUserIds.contains(db.currentUserId)) {
                        val roomKey = "room_ready_${match.id}_${match.roomId}"
                        if (seenAlertIds.add(roomKey)) {
                            changed = true
                            val passNote = if (match.roomPass.isNotBlank()) " • Pass: ${match.roomPass}" else ""
                            MatchNotificationHelper.showAlert(
                                appCtx,
                                roomKey.hashCode(),
                                "🔑 Room ID Ready: ${match.title}",
                                "Room ID: ${match.roomId}$passNote • Open ClutchZone & join BGMI lobby now!"
                            )
                        }
                    }
                    if (match.status.equals("LIVE", ignoreCase = true) && match.joinedUserIds.contains(db.currentUserId)) {
                        val key = "live_${match.id}"
                        if (seenAlertIds.add(key)) {
                            changed = true
                            MatchNotificationHelper.showAlert(
                                appCtx,
                                key.hashCode(),
                                "${match.title} is LIVE!",
                                if (match.roomId.isNotBlank()) "Room ID: ${match.roomId} • Open ClutchZone to join!" else "Open ClutchZone to check Room ID & Password."
                            )
                        }
                    }
                }
                db.notifications.forEach { notif ->
                    val key = "n_${notif.id}"
                    if (seenAlertIds.add(key)) {
                        changed = true
                        MatchNotificationHelper.showAlert(
                            appCtx,
                            key.hashCode(),
                            notif.title,
                            notif.body
                        )
                    }
                }
                if (changed) {
                    sessionStore.saveSeenAlertIds(seenAlertIds)
                }
            }

            // Always schedule background 20m/15m alarms and fire active countdown alert if within window
            var countdownChanged = false
            val nowMs = System.currentTimeMillis()
            db.matches.filter { it.status.equals("UPCOMING", ignoreCase = true) }.forEach { match ->
                val startMs = MatchTimeHelper.parseMatchStartMillis(match.dateTime, nowMs)
                if (startMs != null && startMs > nowMs) {
                    MatchNotificationHelper.scheduleCountdownAlarms(
                        context = appCtx,
                        matchId = match.id,
                        matchTitle = match.title,
                        matchMap = match.map,
                        targetStartMillis = startMs
                    )
                    val remMin = MatchTimeHelper.minutesUntil(startMs, nowMs)
                    if (remMin != null && remMin in 16..20) {
                        val cd20Key = "cd20_${match.id}"
                        if (seenAlertIds.add(cd20Key)) {
                            countdownChanged = true
                            MatchNotificationHelper.showCountdownAlert(
                                context = appCtx,
                                notificationId = cd20Key.hashCode(),
                                title = "⏱ $remMin min baki hai • ${match.title}",
                                message = "Match $remMin minute mein chalu hone wala hai (${match.map}). Ready ho jao!",
                                targetStartMillis = startMs
                            )
                        }
                    } else if (remMin != null && remMin in 1..15) {
                        val cd15Key = "cd15_${match.id}"
                        if (seenAlertIds.add(cd15Key)) {
                            countdownChanged = true
                            MatchNotificationHelper.showCountdownAlert(
                                context = appCtx,
                                notificationId = cd15Key.hashCode(),
                                title = "🔥 Sirf $remMin min baki hai • ${match.title}",
                                message = if (match.roomId.isNotBlank()) {
                                    "Room ID: ${match.roomId} • Open ClutchZone to join fast!"
                                } else {
                                    "Match $remMin minute mein chalu hoga! Room ID & Password ke liye ClutchZone kholein."
                                },
                                targetStartMillis = startMs
                            )
                        }
                    }
                }
            }
            if (countdownChanged) {
                sessionStore.saveSeenAlertIds(seenAlertIds)
            }

            _uiState.update { state ->
                val readIds = state.db.notifications.filter { it.read }.map { it.id }.toSet()
                val mergedNotifs = db.notifications.map { n ->
                    if (n.id in readIds) n.copy(read = true) else n
                }
                state.copy(
                    isConnecting = false,
                    db = db.copy(notifications = mergedNotifs)
                )
            }

            val me = db.users.find { it.id == db.currentUserId }
            val todayIst = getTodayIST()
            if (me?.role == "admin" &&
                db.economy.autoDailyMatchEnabled &&
                db.economy.autoMatchLastDate != todayIst &&
                lastAutoAttemptDate != todayIst &&
                !autoMatchRunning
            ) {
                viewModelScope.launch {
                    runAutoDailyMatchesIfDue(session, db)
                }
            }
        }.onFailure { err ->
            syncErrorCount = (syncErrorCount + 1).coerceAtMost(5)
            if (initial) {
                _uiState.update { it.copy(isConnecting = false) }
            }
            if (!silent) {
                showToast(err.message ?: "Could not sync data.", ToastType.ERROR)
            }
        }
    }

    fun showToast(message: String, type: ToastType = ToastType.SUCCESS) {
        toastJob?.cancel()
        val msg = ToastMessage(System.currentTimeMillis(), message, type)
        _uiState.update { it.copy(toast = msg) }
        toastJob = viewModelScope.launch {
            delay(3400L)
            _uiState.update { if (it.toast?.id == msg.id) it.copy(toast = null) else it }
        }
    }

    fun setActiveTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun setModeFilter(mode: String) {
        _uiState.update { it.copy(modeFilter = mode) }
    }

    fun setLeaderboardSort(sort: String) {
        _uiState.update { it.copy(leaderboardSort = sort) }
    }

    fun openAdminToggle() {
        val s = _uiState.value
        if (s.activeTab == AppTab.ADMIN) {
            setActiveTab(AppTab.HOME)
            return
        }
        if (s.currentUser.role != "admin") {
            showToast("Admin only access.", ToastType.ERROR)
            return
        }
        setActiveTab(AppTab.ADMIN)
    }

    // Auth
    fun login(email: String, password: String) {
        if (email.isBlank() || password.length < 6) {
            showToast("Enter valid email & 6+ char password.", ToastType.ERROR)
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(authBusy = true) }
            val result = repo.signIn(email, password)
            result.onSuccess { session ->
                sessionStore.saveSession(session)
                _uiState.update { it.copy(session = session, authBusy = false, isConnecting = true) }
                refreshCloudData(session, initial = true)
                startAutoSync()
            }.onFailure { err ->
                _uiState.update { it.copy(authBusy = false) }
                showToast(err.message ?: "Login failed.", ToastType.ERROR)
            }
        }
    }

    fun signUp(
        email: String,
        password: String,
        ign: String,
        playerId: String,
        onSwitchToLogin: () -> Unit
    ) {
        val cleanId = playerId.trim()
        if (ign.isBlank() || !Regex("^\\d{8,12}$").matches(cleanId)) {
            showToast("Enter valid BGMI IGN and 8–12 digit Player ID.", ToastType.ERROR)
            return
        }
        if (email.isBlank() || password.length < 6) {
            showToast("Enter valid email & 6+ char password.", ToastType.ERROR)
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(authBusy = true) }
            when (val outcome = repo.signUp(email, password, ign, cleanId)) {
                is SignUpOutcome.Authenticated -> {
                    sessionStore.saveSession(outcome.session)
                    _uiState.update {
                        it.copy(session = outcome.session, authBusy = false, isConnecting = true)
                    }
                    refreshCloudData(outcome.session, initial = true)
                    startAutoSync()
                    showToast("Account created! +100 Welcome Coins credited.")
                }
                SignUpOutcome.NeedsEmailVerification -> {
                    _uiState.update { it.copy(authBusy = false) }
                    showToast("Account created! Check email to verify & Login.", ToastType.INFO)
                    onSwitchToLogin()
                }
                is SignUpOutcome.Error -> {
                    _uiState.update { it.copy(authBusy = false) }
                    showToast(outcome.message, ToastType.ERROR)
                }
            }
        }
    }

    fun startOAuth(provider: String, openBrowser: (String) -> Unit) {
        if (provider != "google" && provider != "facebook") return
        viewModelScope.launch {
            _uiState.update { it.copy(authBusy = true) }
            try {
                val randomBytes = ByteArray(32)
                SecureRandom().nextBytes(randomBytes)
                val verifier = Base64.encodeToString(
                    randomBytes,
                    Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
                )
                val digest = MessageDigest.getInstance("SHA-256")
                    .digest(verifier.toByteArray(Charsets.US_ASCII))
                val challenge = Base64.encodeToString(
                    digest,
                    Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
                )
                sessionStore.savePkceVerifier(verifier)
                val url = repo.buildOAuthUrl(provider, challenge)
                _uiState.update { it.copy(authBusy = false) }
                openBrowser(url)
            } catch (e: Exception) {
                _uiState.update { it.copy(authBusy = false) }
                showToast(e.message ?: "Could not open login page.", ToastType.ERROR)
            }
        }
    }

    fun handleOAuthCallback(uri: Uri) {
        if (!uri.scheme.equals("clutch11", ignoreCase = true) ||
            !uri.host.equals("auth", ignoreCase = true)
        ) return

        val fragmentParams = parseUrlParams(uri.fragment)
        val errorDesc = uri.getQueryParameter("error_description")
            ?: fragmentParams["error_description"]
            ?: uri.getQueryParameter("error")
            ?: fragmentParams["error"]
        if (!errorDesc.isNullOrBlank()) {
            val friendly = if (errorDesc.contains("provider", ignoreCase = true) ||
                errorDesc.contains("unsupported", ignoreCase = true)
            ) {
                "Enable this login provider in Supabase Auth settings first."
            } else {
                errorDesc.replace("+", " ")
            }
            _uiState.update { it.copy(authBusy = false) }
            showToast(friendly, ToastType.ERROR)
            return
        }

        val authCode = uri.getQueryParameter("code")
        val implicitAccess = fragmentParams["access_token"]
        val implicitRefresh = fragmentParams["refresh_token"].orEmpty()

        viewModelScope.launch {
            _uiState.update { it.copy(authBusy = true) }
            val result = when {
                !authCode.isNullOrBlank() -> {
                    val verifier = sessionStore.consumePkceVerifier()
                    if (verifier.isNullOrBlank()) {
                        Result.failure(IllegalStateException("Login session expired. Please try again."))
                    } else {
                        repo.exchangePkceCode(authCode, verifier)
                    }
                }
                !implicitAccess.isNullOrBlank() -> {
                    sessionStore.consumePkceVerifier()
                    repo.fetchUserForAccessToken(implicitAccess, implicitRefresh)
                }
                else -> Result.failure(IllegalStateException("Login cancelled or incomplete."))
            }

            result.onSuccess { session ->
                sessionStore.saveSession(session)
                _uiState.update { it.copy(session = session, authBusy = false, isConnecting = true) }
                refreshCloudData(session, initial = true)
                startAutoSync()
                showToast("Login successful! Welcome to CLUTCHZONE.", ToastType.SUCCESS)
            }.onFailure { err ->
                _uiState.update { it.copy(authBusy = false) }
                showToast(err.message ?: "Social login failed.", ToastType.ERROR)
            }
        }
    }

    private fun parseUrlParams(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        return raw.split("&")
            .mapNotNull { pair ->
                val idx = pair.indexOf('=')
                if (idx <= 0) null
                else {
                    val k = Uri.decode(pair.substring(0, idx))
                    val v = Uri.decode(pair.substring(idx + 1))
                    k to v
                }
            }
            .toMap()
    }

    fun setPlayProActive(active: Boolean) {
        _uiState.update { it.copy(playProActive = active) }
    }

    fun deleteAccount(onOpenDeletionPortal: () -> Unit) {
        val state = _uiState.value
        val s = state.session ?: return
        viewModelScope.launch {
            val res = repo.callRpc(s.accessToken, "delete_own_account")
            if (res.ok) {
                syncJob?.cancel()
                sessionStore.clearSession()
                _uiState.update {
                    ClutchUiState(isConnecting = false, session = null)
                }
                showToast("Your account has been permanently deleted.", ToastType.INFO)
            } else {
                onOpenDeletionPortal()
                syncJob?.cancel()
                repo.signOut(s.accessToken)
                sessionStore.clearSession()
                _uiState.update {
                    ClutchUiState(isConnecting = false, session = null)
                }
            }
        }
    }

    fun logout() {
        syncJob?.cancel()
        knownRole = null
        lastSyncAtMs = 0L
        syncErrorCount = 0
        viewModelScope.launch {
            val token = _uiState.value.session?.accessToken
            if (!token.isNullOrBlank()) repo.signOut(token)
            sessionStore.clearSession()
            _uiState.update {
                ClutchUiState(isConnecting = false, session = null)
            }
        }
    }

    // Modals
    fun openWatchLive(match: MatchItem?) = _uiState.update { it.copy(watchLiveMatch = match) }
    fun openPrizeModal(match: MatchItem?) = _uiState.update { it.copy(prizeModalMatch = match) }
    fun openJoinModal(match: MatchItem?) = _uiState.update { it.copy(joinModalMatch = match) }
    private var lastCheckedProofKey: String = ""

    fun openProofModal(match: MatchItem?) = _uiState.update {
        lastCheckedProofKey = ""
        it.copy(proofModalMatch = match, aiCheckResult = null, aiChecking = false)
    }

    fun runScreenshotAiCheck(
        screenshotDataUrl: String,
        claimedRank: String,
        claimedKills: String,
        matchMode: String
    ) {
        viewModelScope.launch {
            val snapshot = _uiState.value
            val proofMatch = snapshot.proofModalMatch
            _uiState.update { it.copy(aiChecking = true, aiCheckResult = null) }
            try {
                val result = aiVerifier.verifyScreenshot(
                    screenshotDataUrl = screenshotDataUrl,
                    claimedRank = claimedRank,
                    claimedKills = claimedKills,
                    matchMode = matchMode,
                    expectedIgn = snapshot.currentUser.ign,
                    expectedMap = proofMatch?.map.orEmpty(),
                    expectedDateTime = proofMatch?.dateTime.orEmpty(),
                    expectedSquadPlayers = proofMatch?.joinedTeams?.get(snapshot.currentUser.id)?.players.orEmpty()
                )
                lastCheckedProofKey = "${proofMatch?.id.orEmpty()}|${screenshotDataUrl.hashCode()}|${claimedRank.trim()}|${claimedKills.trim()}"
                _uiState.update { it.copy(aiChecking = false, aiCheckResult = result) }
            } catch (e: TimeoutCancellationException) {
                Log.e("ClutchViewModel", "Result verification check timed out", e)
                _uiState.update {
                    it.copy(
                        aiChecking = false,
                        aiCheckResult = AiVerificationResult(
                            detectedRank = "—",
                            detectedKills = "—",
                            isAuthentic = false,
                            matchesClaim = false,
                            verdict = AiVerdict.ERROR,
                            statusLabel = "TIMED OUT",
                            summary = "Verification timed out. Please try again."
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ClutchViewModel", "Result verification check failed", e)
                _uiState.update {
                    it.copy(
                        aiChecking = false,
                        aiCheckResult = AiVerificationResult(
                            detectedRank = "—",
                            detectedKills = "—",
                            isAuthentic = false,
                            matchesClaim = false,
                            verdict = AiVerdict.ERROR,
                            statusLabel = "SCAN FAILED",
                            summary = e.localizedMessage ?: "Could not verify screenshot clearly. Please retry."
                        )
                    )
                }
            }
        }
    }

    fun adminRunScreenshotAiCheck(
        matchId: String,
        userId: String,
        screenshotDataUrl: String,
        claimedRank: String,
        claimedKills: String,
        matchMode: String
    ) {
        val key = "${matchId}_$userId"
        viewModelScope.launch {
            val snapshot = _uiState.value
            val targetMatch = snapshot.db.matches.find { it.id == matchId }
            val targetPlayer = snapshot.db.users.find { it.id == userId }
            _uiState.update { it.copy(adminAiCheckingKey = key) }
            try {
                val result = aiVerifier.verifyScreenshot(
                    screenshotDataUrl = screenshotDataUrl,
                    claimedRank = claimedRank,
                    claimedKills = claimedKills,
                    matchMode = matchMode,
                    expectedIgn = targetPlayer?.ign.orEmpty(),
                    expectedMap = targetMatch?.map.orEmpty(),
                    expectedDateTime = targetMatch?.dateTime.orEmpty(),
                    expectedSquadPlayers = targetMatch?.joinedTeams?.get(userId)?.players.orEmpty()
                )
                _uiState.update { state ->
                    state.copy(
                        adminAiCheckingKey = if (state.adminAiCheckingKey == key) null else state.adminAiCheckingKey,
                        adminAiResults = state.adminAiResults + (key to result)
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("ClutchViewModel", "Admin screenshot scan timed out", e)
                _uiState.update { it.copy(adminAiCheckingKey = null) }
                showToast("Screenshot check timed out. Please retry.", ToastType.ERROR)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ClutchViewModel", "Admin screenshot scan failed", e)
                _uiState.update { it.copy(adminAiCheckingKey = null) }
                showToast(e.localizedMessage ?: "Could not scan screenshot.", ToastType.ERROR)
            }
        }
    }
    fun openReportModal(preset: ReportPreset = ReportPreset()) =
        _uiState.update { it.copy(reportModalOpen = true, reportPreset = preset) }
    fun closeReportModal() = _uiState.update { it.copy(reportModalOpen = false) }
    fun openProModal() = _uiState.update {
        it.copy(proModalOpen = true, proReceiptScanning = false, proReceiptResult = null, proSubmitting = false)
    }

    fun closeProModal() = _uiState.update {
        it.copy(proModalOpen = false, proReceiptScanning = false, proReceiptResult = null, proSubmitting = false)
    }

    fun clearProReceiptResult() = _uiState.update { it.copy(proReceiptResult = null) }

    fun scanProPaymentReceipt(
        dataUrl: String,
        expectedPriceOverride: Int? = null,
        onUtrDetected: (String) -> Unit
    ) {
        val state = _uiState.value
        val expectedPrice = (expectedPriceOverride ?: state.db.economy.proPriceINR).coerceAtLeast(1)
        val expectedUpi = state.db.economy.proPaymentUrl.trim()
        viewModelScope.launch {
            _uiState.update { it.copy(proReceiptScanning = true, proReceiptResult = null) }
            try {
                val res = aiVerifier.verifyPaymentReceipt(
                    screenshotDataUrl = dataUrl,
                    expectedAmountINR = expectedPrice,
                    expectedUpiId = expectedUpi
                )
                _uiState.update { it.copy(proReceiptScanning = false, proReceiptResult = res) }
                if (res.detectedUtr.isNotBlank()) {
                    onUtrDetected(res.detectedUtr)
                }
                if (!res.isGenuineReceipt || !res.isSuccessStatus) {
                    showToast("Payment screenshot does not show a completed transfer.", ToastType.ERROR)
                } else if ((res.detectedAmountINR ?: 0) < expectedPrice) {
                    showToast("Receipt amount must be at least ₹$expectedPrice.", ToastType.ERROR)
                } else {
                    showToast("Receipt verified ✓ Tap Submit to finish.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(proReceiptScanning = false) }
                showToast(e.message ?: "Could not read receipt cleanly.", ToastType.ERROR)
            }
        }
    }

    fun submitProUpiRequest(
        utrInput: String,
        screenshotDataUrl: String?,
        selectedTier: String = "PRO",
        onSuccess: () -> Unit
    ) {
        val state = _uiState.value
        val s = state.session ?: return
        val normalizedTier = if (selectedTier.equals("ELITE", ignoreCase = true)) "ELITE" else "PRO"
        val expectedPrice = if (normalizedTier == "ELITE") {
            state.db.economy.elitePriceINR.coerceAtLeast(state.db.economy.proPriceINR)
        } else {
            state.db.economy.proPriceINR
        }

        if (state.db.proRequests.any { it.userId == state.currentUser.id && it.status == "PENDING" }) {
            showToast("You already have a pending PRO request under review.", ToastType.INFO)
            return
        }

        val cleanUtr = utrInput.trim().replace(" ", "").uppercase(Locale.US)
        if (cleanUtr.length !in 10..26 || !Regex("^[A-Z0-9]+$").matches(cleanUtr)) {
            showToast("Enter a valid 12-digit UTR / Transaction ID.", ToastType.ERROR)
            return
        }
        if (screenshotDataUrl.isNullOrBlank()) {
            showToast("Please upload your payment receipt screenshot first.", ToastType.ERROR)
            return
        }

        val dupUtr = state.db.proRequests.any {
            it.utr.replace(" ", "").equals(cleanUtr, ignoreCase = true)
        }
        if (dupUtr) {
            showToast("This UTR number has already been submitted by another user!", ToastType.ERROR)
            return
        }

        val imgHash = AntiCheatHelper.screenshotSha256(screenshotDataUrl)?.take(12).orEmpty()
        if (imgHash.isNotBlank() && state.db.proRequests.any { it.proofHash.equals(imgHash, ignoreCase = true) }) {
            showToast("Duplicate payment screenshot detected! Upload your own original receipt.", ToastType.ERROR)
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(proSubmitting = true) }
            try {
                val receipt = state.proReceiptResult ?: aiVerifier.verifyPaymentReceipt(
                    screenshotDataUrl = screenshotDataUrl,
                    expectedAmountINR = expectedPrice,
                    expectedUpiId = state.db.economy.proPaymentUrl.trim()
                ).also { scanned ->
                    _uiState.update { it.copy(proReceiptResult = scanned) }
                }

                if (!receipt.isGenuineReceipt || !receipt.isSuccessStatus) {
                    _uiState.update { it.copy(proSubmitting = false) }
                    showToast("Rejected: Screenshot does not show a completed UPI payment.", ToastType.ERROR)
                    return@launch
                }
                val paidAmt = receipt.detectedAmountINR ?: 0
                if (paidAmt < expectedPrice) {
                    _uiState.update { it.copy(proSubmitting = false) }
                    showToast("Rejected: Receipt shows ₹$paidAmt instead of ₹$expectedPrice.", ToastType.ERROR)
                    return@launch
                }
                if (receipt.detectedUtr.isNotBlank()) {
                    val dupDetected = state.db.proRequests.any {
                        it.utr.replace(" ", "").equals(receipt.detectedUtr, ignoreCase = true)
                    }
                    if (dupDetected) {
                        _uiState.update { it.copy(proSubmitting = false) }
                        showToast("This receipt's UTR (${receipt.detectedUtr}) was already used!", ToastType.ERROR)
                        return@launch
                    }
                    val digitsOnlyInput = cleanUtr.filter(Char::isDigit)
                    if (!cleanUtr.contains(receipt.detectedUtr) &&
                        !receipt.detectedUtr.contains(cleanUtr) &&
                        digitsOnlyInput != receipt.detectedUtr
                    ) {
                        _uiState.update { it.copy(proSubmitting = false) }
                        showToast(
                            "UTR mismatch! Screenshot shows ${receipt.detectedUtr}, not $cleanUtr.",
                            ToastType.ERROR
                        )
                        return@launch
                    }
                }

                val finalUtr = receipt.detectedUtr.ifBlank { cleanUtr }
                val payloadUtr = buildString {
                    append(finalUtr)
                    if (imgHash.isNotBlank()) append(" [H:$imgHash]")
                    append(" [T:$normalizedTier]")
                    append(" [V:1]")
                }
                val res = repo.submitProRequest(
                    accessToken = s.accessToken,
                    userId = state.currentUser.id,
                    ign = state.currentUser.ign,
                    amountINR = expectedPrice,
                    utrPayload = payloadUtr
                )
                _uiState.update { it.copy(proSubmitting = false) }
                if (!res.ok) {
                    showToast(res.message.ifBlank { "Could not submit $normalizedTier request." }, ToastType.ERROR)
                    return@launch
                }
                closeProModal()
                refreshCloudData(s)
                showToast("$normalizedTier request submitted! Admin will approve after checking ₹$expectedPrice.")
                onSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(proSubmitting = false) }
                showToast(e.message ?: "Receipt verification failed.", ToastType.ERROR)
            }
        }
    }
    fun openReferModal() = _uiState.update { it.copy(referModalOpen = true) }
    fun closeReferModal() = _uiState.update { it.copy(referModalOpen = false) }
    fun openGuideModal() = _uiState.update { it.copy(guideModalOpen = true) }
    fun closeGuideModal() = _uiState.update { it.copy(guideModalOpen = false) }

    fun openNotifications() {
        _uiState.update { state ->
            state.copy(
                notifModalOpen = true,
                db = state.db.copy(
                    notifications = state.db.notifications.map { it.copy(read = true) }
                )
            )
        }
    }

    fun closeNotifications() = _uiState.update { it.copy(notifModalOpen = false) }
    fun openPrivacyModal() = _uiState.update { it.copy(privacyModalOpen = true) }
    fun closePrivacyModal() = _uiState.update { it.copy(privacyModalOpen = false) }

    // Daily & Ad Rewards
    fun savePlayerCity(city: String) {
        val clean = city.trim().take(24)
        viewModelScope.launch {
            sessionStore.savePlayerCity(clean)
            _uiState.update { it.copy(playerCity = clean) }
            showToast(if (clean.isNotBlank()) "City/Clan updated: $clean" else "City/Clan cleared", ToastType.SUCCESS)
        }
    }

    private fun getYesterdayIST(): String {
        val cal = java.util.Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"))
        cal.add(java.util.Calendar.DAY_OF_YEAR, -1)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("Asia/Kolkata")
        return sdf.format(cal.time)
    }

    fun claimDailyCheckIn() {
        val s = _uiState.value.session ?: return
        launchLocked("daily_checkin") {
            val res = repo.callRpc(s.accessToken, "claim_daily_checkin")
            if (!res.ok) {
                showToast(res.message.ifBlank { "Already claimed today" }, ToastType.INFO)
                return@launchLocked
            }
            val today = getTodayIST()
            val yest = getYesterdayIST()
            val (lastDate, oldCount) = sessionStore.loadCheckInStreak()
            val newStreak = when (lastDate) {
                today -> oldCount.coerceAtLeast(1)
                yest -> (oldCount + 1).coerceAtLeast(1)
                else -> 1
            }
            sessionStore.saveCheckInStreak(today, newStreak)
            _uiState.update { it.copy(checkInStreak = newStreak) }
            refreshCloudData(s)
            showToast("+50 Coins claimed! 🔥 Day $newStreak Streak — Watch Ad for +25 bonus!")
        }
    }

    fun canWatchAd(): Boolean {
        val state = _uiState.value
        if (state.isSelfBanned) {
            showToast("Account banned.", ToastType.ERROR)
            return false
        }
        val today = getTodayIST()
        val adsDone = if (state.db.economy.lastAdDate == today) state.db.economy.adsWatchedTodayBySelf else 0
        if (adsDone >= state.db.economy.maxAdsPerDay) {
            showToast("Daily limit (${state.db.economy.maxAdsPerDay} Ads) reached!", ToastType.INFO)
            return false
        }
        return true
    }

    fun startWatchAd() {
        if (!canWatchAd()) return
        _uiState.update { it.copy(adModalOpen = true, adTimer = 5) }
        adTimerJob?.cancel()
        adTimerJob = viewModelScope.launch {
            for (sec in 4 downTo 0) {
                delay(1000L)
                _uiState.update { it.copy(adTimer = sec) }
            }
        }
    }

    fun closeAdModal() {
        adTimerJob?.cancel()
        _uiState.update { it.copy(adModalOpen = false, adTimer = 0) }
    }

    fun claimAdReward() {
        val state = _uiState.value
        if (state.adTimer > 0) return
        closeAdModal()
        claimAdRewardFromSdk()
    }

    fun claimAdRewardFromSdk() {
        val s = _uiState.value.session ?: return
        launchLocked("ad_reward") {
            val res = repo.callRpc(s.accessToken, "claim_ad_reward")
            if (!res.ok) {
                showToast(res.message.ifBlank { "Limit reached" }, ToastType.INFO)
                return@launchLocked
            }
            refreshCloudData(s)
            showToast("+25 Coins credited!")
        }
    }

    fun claimWelcomeReferral(code: String, onSuccess: () -> Unit) {
        val s = _uiState.value.session ?: return
        launchLocked("welcome_referral") {
            val params = JSONObject().put("p_code", code.trim().uppercase(Locale.US))
            val res = repo.callRpc(s.accessToken, "apply_referral_code", params)
            if (!res.ok) {
                showToast(res.message.ifBlank { "Invalid code" }, ToastType.ERROR)
                return@launchLocked
            }
            refreshCloudData(s)
            showToast("+50 Welcome Coins credited!")
            onSuccess()
        }
    }


    // Matches
    fun requestJoinMatch(match: MatchItem) {
        val state = _uiState.value
        val s = state.session ?: return
        if (state.isSelfBanned) {
            showToast("Account banned.", ToastType.ERROR)
            return
        }
        val isJoined = match.joinedUserIds.contains(state.currentUser.id)
        if (isJoined) {
            if (match.status == "LIVE") {
                showToast("Match is LIVE! Check Room ID.", ToastType.INFO)
                setActiveTab(AppTab.MY_MATCHES)
                return
            }
            if (match.status == "COMPLETED") {
                showToast("Match completed.", ToastType.INFO)
                return
            }
            viewModelScope.launch {
                val res = repo.callRpc(s.accessToken, "leave_match", JSONObject().put("p_match_id", match.id))
                if (!res.ok) {
                    showToast(res.message.ifBlank { "Error leaving match" }, ToastType.ERROR)
                    return@launch
                }
                refreshCloudData(s)
                showToast("Left ${match.title}. Coins refunded!", ToastType.INFO)
            }
            return
        }
        if (match.status == "COMPLETED") {
            showToast("Match ended.", ToastType.ERROR)
            return
        }
        if (match.filledSlots >= match.maxSlots) {
            showToast("Slots full!", ToastType.ERROR)
            return
        }
        if (state.currentUser.coins < match.entryCost) {
            showToast("Need ${match.entryCost} Coins!", ToastType.ERROR)
            return
        }
        if (match.mode == "SOLO") {
            confirmJoinWithTeam(match, state.currentUser.ign, listOf(state.currentUser.ign))
        } else {
            openJoinModal(match)
        }
    }

    fun confirmJoinWithTeam(match: MatchItem, teamName: String, players: List<String>) {
        val state = _uiState.value
        val s = state.session ?: return
        val selfPid = state.currentUser.playerId.trim()
        if (state.currentUser.role != "admin") {
            if (!Regex("^\\d{8,12}$").matches(selfPid)) {
                showToast("Set your valid 8–12 digit BGMI Player ID in Profile before joining!", ToastType.ERROR)
                return
            }
            if (state.db.bannedPlayerIds.contains(selfPid)) {
                showToast("Your BGMI Player ID is banned for Fair Play violations.", ToastType.ERROR)
                return
            }
        }
        val normalizedPlayers = players.map(AntiCheatHelper::normalizeIgn).filter { it.isNotBlank() }
        if (normalizedPlayers.isEmpty()) {
            showToast("Enter at least 1 valid IGN.", ToastType.ERROR)
            return
        }
        if (normalizedPlayers.distinct().size != normalizedPlayers.size) {
            showToast("Duplicate IGNs in the same squad are not allowed.", ToastType.ERROR)
            return
        }
        if (state.db.economy.requireRegisteredSquadmates && state.currentUser.role != "admin") {
            val requiredPlayers = when (match.mode) {
                "DUO" -> 2
                "SQUAD" -> 4
                else -> 1
            }
            if ((match.mode == "DUO" || match.mode == "SQUAD") && normalizedPlayers.size < requiredPlayers) {
                showToast(
                    "All $requiredPlayers ${match.mode} players must be filled! Every friend needs ClutchZone installed.",
                    ToastType.ERROR
                )
                return
            }
            for (ignCandidate in normalizedPlayers) {
                val member = state.db.users.find {
                    AntiCheatHelper.normalizeIgn(it.ign) == ignCandidate
                }
                if (member == null) {
                    showToast(
                        "'$ignCandidate' is not on ClutchZone yet! Share the app link so all squadmates register first.",
                        ToastType.ERROR
                    )
                    return
                }
                if (!Regex("^\\d{8,12}$").matches(member.playerId.trim())) {
                    showToast(
                        "'$ignCandidate' must save their BGMI Player ID in ClutchZone before joining.",
                        ToastType.ERROR
                    )
                    return
                }
            }
        }
        val bannedIgn = normalizedPlayers.firstOrNull { candidate ->
            state.db.users.any { it.isBanned && AntiCheatHelper.normalizeIgn(it.ign) == candidate }
        }
        if (bannedIgn != null) {
            showToast("Player '$bannedIgn' is banned for Fair Play violations.", ToastType.ERROR)
            return
        }
        val latestMatch = state.db.matches.find { it.id == match.id } ?: match
        val usersMap = state.db.users.associate { it.id to it.ign }
        val conflictIgn = AntiCheatHelper.findDuplicateIgnInMatch(
            match = latestMatch,
            selfUserId = state.currentUser.id,
            candidatePlayers = normalizedPlayers,
            usersById = usersMap
        )
        if (conflictIgn != null) {
            showToast(
                "Anti-Teaming: '$conflictIgn' is already registered in another slot of this match.",
                ToastType.ERROR
            )
            return
        }
        if (state.db.economy.antiCollusionStrict) {
            val collusionError = AntiCheatHelper.findFriendCollusionConflict(
                match = latestMatch,
                selfUserId = state.currentUser.id,
                candidatePlayers = normalizedPlayers,
                db = state.db
            )
            if (collusionError != null) {
                showToast(collusionError, ToastType.ERROR)
                return
            }
        }
        openJoinModal(null)
        launchLocked("join_match_${match.id}") {
            val netTag = AntiCheatHelper.fetchAnonymizedNetworkTag(match.id)
            if (netTag.isNotBlank() && state.db.economy.antiCollusionStrict) {
                val sameNetUid = AntiCheatHelper.findSameNetworkUser(latestMatch, state.currentUser.id, netTag)
                if (sameNetUid != null) {
                    showToast(
                        "Anti-Teaming: Another squad is already joined from this same Wi-Fi/Hotspot!",
                        ToastType.ERROR
                    )
                    return@launchLocked
                }
            }
            val cleanBaseTeam = teamName.trim().uppercase(Locale.US).ifBlank { state.currentUser.ign }
            val taggedTeamName = if (netTag.isNotBlank()) "$cleanBaseTeam [N:$netTag]" else cleanBaseTeam
            val playersArr = JSONArray().apply { normalizedPlayers.forEach { put(it) } }
            val params = JSONObject()
                .put("p_match_id", match.id)
                .put("p_team_name", taggedTeamName)
                .put("p_players", playersArr)
            val res = repo.callRpc(s.accessToken, "join_match", params)
            if (!res.ok) {
                showToast(res.message.ifBlank { "Join failed" }, ToastType.ERROR)
                return@launchLocked
            }
            refreshCloudData(s)
            showToast("Joined ${match.title}! -${match.entryCost} Coins")
        }
    }

    fun compressProofUri(uri: Uri, onReady: (String?) -> Unit) {
        viewModelScope.launch {
            lastCheckedProofKey = ""
            _uiState.update { it.copy(proofUploading = true, aiCheckResult = null) }
            val dataUrl = ImageUtils.compressUriToDataUrl(getApplication(), uri)
            _uiState.update { it.copy(proofUploading = false) }
            onReady(dataUrl)
        }
    }

    fun submitMatchProof(matchId: String, rank: String, kills: String, screenshot: String?) {
        val state = _uiState.value
        val s = state.session ?: return
        if (screenshot.isNullOrBlank()) {
            showToast("Please upload your BGMI result screenshot first!", ToastType.ERROR)
            return
        }
        val match = state.db.matches.find { it.id == matchId }
        if (match != null) {
            val dupUid = AntiCheatHelper.findDuplicateScreenshotUser(match, state.currentUser.id, screenshot)
            if (dupUid != null) {
                showToast(
                    "Duplicate screenshot detected! Each squad must submit its own original result.",
                    ToastType.ERROR
                )
                return
            }
        }
        val checkKey = "$matchId|${screenshot.hashCode()}|${rank.trim()}|${kills.trim()}"
        viewModelScope.launch {
            var verdictResult = if (lastCheckedProofKey == checkKey) state.aiCheckResult else null
            if (verdictResult == null || verdictResult.verdict == AiVerdict.ERROR) {
                _uiState.update { it.copy(aiChecking = true, aiCheckResult = null) }
                verdictResult = try {
                    aiVerifier.verifyScreenshot(
                        screenshotDataUrl = screenshot,
                        claimedRank = rank.trim(),
                        claimedKills = kills.trim(),
                        matchMode = match?.mode ?: "SQUAD",
                        expectedIgn = state.currentUser.ign,
                        expectedMap = match?.map.orEmpty(),
                        expectedDateTime = match?.dateTime.orEmpty(),
                        expectedSquadPlayers = match?.joinedTeams?.get(state.currentUser.id)?.players.orEmpty()
                    )
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w("ClutchViewModel", "Pre-submit screenshot check error; allowing manual admin review", e)
                    null
                }
                if (verdictResult != null) {
                    lastCheckedProofKey = checkKey
                }
                _uiState.update { it.copy(aiChecking = false, aiCheckResult = verdictResult) }
            }

            if (verdictResult != null) {
                when (verdictResult.verdict) {
                    AiVerdict.NOT_BGMI_RESULT -> {
                        showToast(
                            "Not a BGMI result screenshot! Sirf asli BGMI match end-screen upload karein.",
                            ToastType.ERROR
                        )
                        return@launch
                    }
                    AiVerdict.MISMATCH -> {
                        showToast(
                            "Stats mismatch! Screenshot shows Rank ${verdictResult.detectedRank}, ${verdictResult.detectedKills} Kills.",
                            ToastType.ERROR
                        )
                        return@launch
                    }
                    else -> Unit
                }
            }

            val params = JSONObject()
                .put("p_match_id", matchId)
                .put("p_rank", rank.trim())
                .put("p_kills", kills.trim())
                .put("p_screenshot", screenshot)
            val res = repo.callRpc(s.accessToken, "submit_match_proof", params)
            if (!res.ok) {
                showToast(res.message.ifBlank { "Failed to upload proof." }, ToastType.ERROR)
                return@launch
            }
            openProofModal(null)
            refreshCloudData(s)
            showToast("Result & Screenshot submitted!")
        }
    }

    fun submitHackerReport(suspectIgn: String, suspectPlayerId: String, matchTitle: String, reason: String) {
        val s = _uiState.value.session ?: return
        viewModelScope.launch {
            val params = JSONObject()
                .put("p_ign", suspectIgn.trim().uppercase(Locale.US))
                .put("p_player_id", suspectPlayerId.trim().ifBlank { "UNKNOWN" })
                .put("p_match_title", matchTitle.trim().ifBlank { "General Scrim" })
                .put("p_reason", reason)
            val res = repo.callRpc(s.accessToken, "submit_hacker_report", params)
            if (!res.ok) {
                showToast(res.message.ifBlank { "Could not submit report." }, ToastType.ERROR)
                return@launch
            }
            closeReportModal()
            refreshCloudData(s)
            showToast("Hacker report submitted!")
        }
    }

    fun redeemUcPack(pack: UcPack, targetPlayerId: String, onSuccess: () -> Unit) {
        val cleanId = targetPlayerId.trim()
        if (!Regex("^\\d{8,12}$").matches(cleanId)) {
            showToast("Enter valid 8–12 digit BGMI ID.", ToastType.ERROR)
            return
        }
        val s = _uiState.value.session ?: return
        launchLocked("redeem_uc_${pack.id}") {
            val params = JSONObject()
                .put("p_pack_id", pack.id)
                .put("p_player_id", cleanId)
            val res = repo.callRpc(s.accessToken, "redeem_uc_pack", params)
            if (!res.ok) {
                showToast(res.message.ifBlank { "Redemption failed." }, ToastType.ERROR)
                return@launchLocked
            }
            refreshCloudData(s)
            showToast("${pack.ucAmount} UC request submitted!")
            onSuccess()
        }
    }

    fun saveInitialBgmiProfile(newIgn: String, newPlayerId: String) {
        updateProfile(newIgn, newPlayerId) {}
    }

    fun updateProfile(newIgn: String, newPlayerId: String, onDone: () -> Unit) {
        val cleanIgn = newIgn.trim().uppercase(Locale.US)
        val cleanId = newPlayerId.trim()
        val isAutoIgn = cleanIgn.length < 2 ||
            cleanIgn.equals("PLAYER", ignoreCase = true) ||
            Regex("^PLAYER_[0-9A-F]{4}$", RegexOption.IGNORE_CASE).matches(cleanIgn)
        if (isAutoIgn) {
            showToast("Enter your real BGMI IGN (min 2 chars).", ToastType.ERROR)
            return
        }
        if (!Regex("^\\d{8,12}$").matches(cleanId)) {
            showToast("Enter valid 8–12 digit BGMI Player ID.", ToastType.ERROR)
            return
        }
        val state = _uiState.value
        val s = state.session ?: return
        if (state.db.bannedPlayerIds.contains(cleanId)) {
            showToast("This BGMI Player ID is banned for Fair Play violations.", ToastType.ERROR)
            return
        }
        val duplicateOwner = state.db.users.any {
            it.id != state.currentUser.id && it.playerId.trim() == cleanId
        }
        if (duplicateOwner) {
            showToast("This BGMI Player ID is already linked to another account.", ToastType.ERROR)
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(profileSaving = true) }
            try {
                val params = JSONObject()
                    .put("p_ign", cleanIgn)
                    .put("p_player_id", cleanId)
                val res = repo.callRpc(s.accessToken, "update_own_profile", params)
                if (!res.ok) {
                    showToast(res.message.ifBlank { "Update failed." }, ToastType.ERROR)
                    return@launch
                }
                refreshCloudData(s)
                showToast("BGMI Profile saved!")
                onDone()
            } finally {
                _uiState.update { it.copy(profileSaving = false) }
            }
        }
    }

    // Admin actions
    fun adminCreateMatch(draft: NewMatchDraft) {
        val s = _uiState.value.session ?: return
        val params = buildCreateMatchParams(draft)

        viewModelScope.launch {
            val res = repo.callRpc(s.accessToken, "admin_create_match", params)
            if (!res.ok) {
                showToast(res.message.ifBlank { "Create match failed." }, ToastType.ERROR)
                return@launch
            }
            refreshCloudData(s)
            showToast("Match published!")
        }
    }

    private fun buildCreateMatchParams(draft: NewMatchDraft): JSONObject {
        val slotUnit = when (draft.mode) {
            "SOLO" -> "Players"
            "DUO" -> "Duos"
            "TDM" -> "Teams"
            else -> "Squads"
        }
        val winnersLabel = when (draft.prizePreset) {
            "TOP5" -> "Top 5 Win"
            "TDM_MVP" -> "Winner + MVP"
            "WINNER_ALL" -> "1st Takes All"
            else -> "Top 3 Win"
        }
        val breakupArr = JSONArray().apply {
            buildPrizeBreakup(draft.prizeUC, draft.prizePreset).forEach { row ->
                put(
                    JSONObject()
                        .put("rank", row.rank)
                        .put("prize", row.prize)
                        .put("share", row.share)
                )
            }
        }
        return JSONObject()
            .put("p_title", draft.title.trim())
            .put("p_mode", draft.mode)
            .put("p_map", draft.map)
            .put("p_date_time", draft.dateTime.trim())
            .put("p_prize_uc", draft.prizeUC)
            .put("p_winners_label", winnersLabel)
            .put("p_prize_breakdown", breakupArr)
            .put("p_rules", draft.rules)
            .put("p_max_slots", draft.maxSlots)
            .put("p_slot_unit", slotUnit)
            .put("p_entry_cost", draft.entryCost)
            .put("p_status", draft.status)
    }

    private suspend fun runAutoDailyMatchesIfDue(session: AuthSession, db: ClutchDb) {
        if (autoMatchRunning) return
        val me = db.users.find { it.id == db.currentUserId } ?: return
        if (me.role != "admin") return
        val eco = db.economy
        val todayIst = getTodayIST()
        if (!eco.autoDailyMatchEnabled || eco.autoMatchLastDate == todayIst) return

        autoMatchRunning = true
        lastAutoAttemptDate = todayIst
        try {
            val shortSdf = SimpleDateFormat("dd MMM", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("Asia/Kolkata")
            }
            val dateLabel = shortSdf.format(Date())
            val prizeUc = eco.autoMatchPrizeUC.coerceAtLeast(0)

            val drafts = buildList {
                if (eco.autoMatchErangel) {
                    add(
                        NewMatchDraft(
                            title = "Night Squad Scrim • $dateLabel",
                            mode = "SQUAD",
                            map = "Erangel",
                            dateTime = "Today ($dateLabel) • 9:00 PM IST",
                            prizeUC = prizeUc,
                            prizePreset = "TOP3",
                            maxSlots = 25,
                            entryCost = 0,
                            rules = "Classic TPP • Mobile Only • No Emulator",
                            status = "UPCOMING"
                        )
                    )
                }
                if (eco.autoMatchLivik) {
                    add(
                        NewMatchDraft(
                            title = "Evening Duo Rush • $dateLabel",
                            mode = "DUO",
                            map = "Livik",
                            dateTime = "Today ($dateLabel) • 7:30 PM IST",
                            prizeUC = prizeUc,
                            prizePreset = "TOP3",
                            maxSlots = 24,
                            entryCost = 0,
                            rules = "Classic TPP • Mobile Only",
                            status = "UPCOMING"
                        )
                    )
                }
                if (eco.autoMatchTdm) {
                    add(
                        NewMatchDraft(
                            title = "Fast 4v4 TDM • $dateLabel",
                            mode = "TDM",
                            map = "Warehouse",
                            dateTime = "Today ($dateLabel) • 8:00 PM IST",
                            prizeUC = prizeUc,
                            prizePreset = "TDM_MVP",
                            maxSlots = 2,
                            entryCost = 0,
                            rules = "Warehouse TDM • No Shotgun / Grenade",
                            status = "UPCOMING"
                        )
                    )
                }
            }

            if (drafts.isEmpty()) return

            val existingTitles = db.matches.map { it.title.trim().lowercase(Locale.US) }.toSet()
            var createdCount = 0
            for (draft in drafts) {
                if (draft.title.trim().lowercase(Locale.US) in existingTitles) continue
                val res = repo.callRpc(session.accessToken, "admin_create_match", buildCreateMatchParams(draft))
                if (res.ok) createdCount++
            }

            val updatedEco = eco.copy(autoMatchLastDate = todayIst)
            repo.callRpc(
                session.accessToken,
                "admin_update_economy",
                JSONObject().put("p_economy", buildEconomyJson(updatedEco))
            )
            refreshCloudData(session, silent = true)
            if (createdCount > 0) {
                showToast("Auto Daily Match live! ($createdCount match added)")
            }
        } finally {
            autoMatchRunning = false
        }
    }

    fun adminUpdateMatch(matchId: String, status: String, roomId: String, roomPass: String) {
        val s = _uiState.value.session ?: return
        viewModelScope.launch {
            val params = JSONObject()
                .put("p_match_id", matchId)
                .put("p_status", status)
                .put("p_room_id", roomId)
                .put("p_room_pass", roomPass)
            val res = repo.callRpc(s.accessToken, "admin_update_match", params)
            if (!res.ok) {
                showToast(res.message.ifBlank { "Update failed." }, ToastType.ERROR)
                return@launch
            }
            refreshCloudData(s)
            showToast("Match updated!")
        }
    }

    fun adminDeleteMatch(matchId: String) {
        val s = _uiState.value.session ?: return
        viewModelScope.launch {
            val res = repo.callRpc(s.accessToken, "admin_delete_match", JSONObject().put("p_match_id", matchId))
            if (!res.ok) {
                showToast(res.message.ifBlank { "Delete failed." }, ToastType.ERROR)
                return@launch
            }
            refreshCloudData(s)
            showToast("Match deleted.", ToastType.INFO)
        }
    }

    fun adminVerifyWinner(matchId: String, userId: String, bonus: Int = 50) {
        adminVerifyWinnerWithSplit(
            matchId = matchId,
            captainUserId = userId,
            totalCoins = bonus,
            mvpIgn = null,
            mvpSharePercent = 40
        )
    }

    fun adminVerifyWinnerWithSplit(
        matchId: String,
        captainUserId: String,
        totalCoins: Int,
        mvpIgn: String?,
        mvpSharePercent: Int = 40
    ) {
        val state = _uiState.value
        val s = state.session ?: return
        val match = state.db.matches.find { it.id == matchId }
        if (match == null) {
            showToast("Match not found.", ToastType.ERROR)
            return
        }
        val plan = SquadPrizeHelper.buildSquadSplit(
            match = match,
            captainUserId = captainUserId,
            allUsers = state.db.users,
            economy = state.db.economy,
            ucPacks = state.db.ucPacks,
            totalCoins = totalCoins,
            mvpIgn = mvpIgn,
            mvpSharePercent = mvpSharePercent
        )
        val coinsByUserId = linkedMapOf<String, Int>()
        coinsByUserId[captainUserId] = 0
        plan.members.forEach { member ->
            val targetUid = member.userId ?: captainUserId
            coinsByUserId[targetUid] = (coinsByUserId[targetUid] ?: 0) + member.coins
        }
        val captainCoins = coinsByUserId[captainUserId] ?: 0

        viewModelScope.launch {
            val params = JSONObject()
                .put("p_match_id", matchId)
                .put("p_user_id", captainUserId)
                .put("p_bonus", captainCoins)
            val res = repo.callRpc(s.accessToken, "admin_verify_winner", params)
            if (!res.ok) {
                showToast(res.message.ifBlank { "Verify failed." }, ToastType.ERROR)
                return@launch
            }
            var creditedPlayers = 1
            var creditedCoins = captainCoins
            coinsByUserId.forEach { (uid, memberCoins) ->
                if (uid != captainUserId && memberCoins > 0) {
                    val adjParams = JSONObject()
                        .put("p_user_id", uid)
                        .put("p_coin_delta", memberCoins)
                        .put("p_win_delta", 1)
                        .put("p_toggle_pro", false)
                        .put("p_toggle_ban", false)
                    val adjRes = repo.callRpc(s.accessToken, "admin_adjust_user", adjParams)
                    if (adjRes.ok) {
                        creditedPlayers++
                        creditedCoins += memberCoins
                    }
                }
            }
            refreshCloudData(s)
            showToast(
                if (creditedPlayers > 1) {
                    "Verified! $creditedCoins Coins split across $creditedPlayers squad players."
                } else {
                    "Winner Verified (+$creditedCoins Coins)!"
                }
            )
        }
    }

    fun adminHandleReward(reqId: String, action: String) {
        val s = _uiState.value.session ?: return
        viewModelScope.launch {
            val params = JSONObject().put("p_req_id", reqId).put("p_action", action)
            val res = repo.callRpc(s.accessToken, "admin_handle_reward", params)
            if (!res.ok) {
                showToast(res.message.ifBlank { "Action failed." }, ToastType.ERROR)
                return@launch
            }
            refreshCloudData(s)
            showToast("UC Request updated!")
        }
    }

    fun adminHandlePro(reqId: String, action: String) {
        val state = _uiState.value
        val s = state.session ?: return
        val req = state.db.proRequests.find { it.id == reqId }
        viewModelScope.launch {
            val params = JSONObject().put("p_req_id", reqId).put("p_action", action)
            val res = repo.callRpc(s.accessToken, "admin_handle_pro", params)
            if (!res.ok) {
                showToast(res.message.ifBlank { "Action failed." }, ToastType.ERROR)
                return@launch
            }
            if (action == "APPROVE" && req != null && req.userId.isNotBlank()) {
                val thirtyDaysLater = System.currentTimeMillis() + THIRTY_DAYS_MS
                val newMap = state.db.economy.proExpiryMap.toMutableMap().apply {
                    put(req.userId, thirtyDaysLater)
                }
                val newTierMap = state.db.economy.userTierMap.toMutableMap().apply {
                    put(req.userId, if (req.tier.equals("ELITE", ignoreCase = true)) "ELITE" else "PRO")
                }
                repo.callRpc(
                    s.accessToken,
                    "admin_update_economy",
                    JSONObject().put("p_economy", buildEconomyJson(state.db.economy.copy(proExpiryMap = newMap, userTierMap = newTierMap)))
                )
            }
            refreshCloudData(s)
            showToast(
                if (action == "APPROVE") "${req?.tier ?: "PRO"} activated for 30 days!" else "Membership request rejected."
            )
        }
    }

    fun adminBanFromReport(reportId: String, playerId: String) {
        val s = _uiState.value.session ?: return
        viewModelScope.launch {
            val params = JSONObject()
                .put("p_player_id", playerId)
                .put("p_report_id", reportId)
                .put("p_dismiss", false)
            val res = repo.callRpc(s.accessToken, "admin_ban_player", params)
            if (!res.ok) {
                showToast(res.message.ifBlank { "Ban failed." }, ToastType.ERROR)
                return@launch
            }
            refreshCloudData(s)
            showToast("Hacker Banned!")
        }
    }

    fun adminDismissReport(reportId: String) {
        val s = _uiState.value.session ?: return
        viewModelScope.launch {
            val params = JSONObject()
                .put("p_player_id", JSONObject.NULL)
                .put("p_report_id", reportId)
                .put("p_dismiss", true)
            repo.callRpc(s.accessToken, "admin_ban_player", params)
            refreshCloudData(s)
            showToast("Report dismissed.", ToastType.INFO)
        }
    }

    fun adminBanCheaterUser(userId: String) {
        val state = _uiState.value
        val target = state.db.users.find { it.id == userId }
        if (target == null) {
            showToast("User not found.", ToastType.ERROR)
            return
        }
        if (target.id == state.currentUser.id) {
            showToast("Cannot ban your own admin account.", ToastType.ERROR)
            return
        }
        if (target.isBanned) {
            showToast("${target.ign} is already banned.", ToastType.INFO)
            return
        }
        adminAdjustUser(userId = userId, toggleBan = true)
    }

    fun adminBanColludingPair(userIdA: String, userIdB: String) {
        val state = _uiState.value
        val s = state.session ?: return
        val targets = listOf(userIdA, userIdB).distinct().mapNotNull { id ->
            state.db.users.find { it.id == id }
        }.filter { it.id != state.currentUser.id && !it.isBanned }

        if (targets.isEmpty()) {
            showToast("No eligible accounts to ban.", ToastType.INFO)
            return
        }
        viewModelScope.launch {
            var bannedCount = 0
            targets.forEach { target ->
                val params = JSONObject()
                    .put("p_user_id", target.id)
                    .put("p_coin_delta", 0)
                    .put("p_win_delta", 0)
                    .put("p_toggle_pro", false)
                    .put("p_toggle_ban", true)
                val res = repo.callRpc(s.accessToken, "admin_adjust_user", params)
                if (res.ok) bannedCount++
            }
            refreshCloudData(s)
            showToast(
                if (bannedCount > 0) "Banned $bannedCount colluding squad(s)!" else "Ban failed.",
                if (bannedCount > 0) ToastType.SUCCESS else ToastType.ERROR
            )
        }
    }

    fun adminRenewPro30Days(userId: String) {
        val state = _uiState.value
        val s = state.session ?: return
        viewModelScope.launch {
            val newMap = state.db.economy.proExpiryMap.toMutableMap().apply {
                put(userId, System.currentTimeMillis() + THIRTY_DAYS_MS)
            }
            val updatedEco = state.db.economy.copy(proExpiryMap = newMap)
            val res = repo.callRpc(
                s.accessToken,
                "admin_update_economy",
                JSONObject().put("p_economy", buildEconomyJson(updatedEco))
            )
            if (!res.ok) {
                showToast(res.message.ifBlank { "Renew failed." }, ToastType.ERROR)
                return@launch
            }
            refreshCloudData(s)
            showToast("PRO renewed for 30 days!")
        }
    }

    fun adminAdjustUser(
        userId: String,
        coinDelta: Int = 0,
        winDelta: Int = 0,
        togglePro: Boolean = false,
        toggleBan: Boolean = false
    ) {
        val state = _uiState.value
        val s = state.session ?: return
        val targetUser = state.db.users.find { it.id == userId }
        val turningProOn = togglePro && targetUser != null && !targetUser.isPro && !targetUser.proExpired
        viewModelScope.launch {
            val params = JSONObject()
                .put("p_user_id", userId)
                .put("p_coin_delta", coinDelta)
                .put("p_win_delta", winDelta)
                .put("p_toggle_pro", togglePro)
                .put("p_toggle_ban", toggleBan)
            val res = repo.callRpc(s.accessToken, "admin_adjust_user", params)
            if (!res.ok) {
                showToast(res.message.ifBlank { "Update failed." }, ToastType.ERROR)
                return@launch
            }
            if (togglePro) {
                val newMap = state.db.economy.proExpiryMap.toMutableMap()
                if (turningProOn) {
                    newMap[userId] = System.currentTimeMillis() + THIRTY_DAYS_MS
                } else {
                    newMap.remove(userId)
                }
                repo.callRpc(
                    s.accessToken,
                    "admin_update_economy",
                    JSONObject().put("p_economy", buildEconomyJson(state.db.economy.copy(proExpiryMap = newMap)))
                )
            }
            refreshCloudData(s)
            showToast(if (turningProOn) "PRO ON for 30 days!" else "User updated!")
        }
    }

    fun adminUpdateEconomy(updated: EconomyConfig) {
        val s = _uiState.value.session ?: return
        viewModelScope.launch {
            val cleanBannerId = updated.admobBannerUnitId.trim()
            if (cleanBannerId.isNotEmpty() && !com.example.ui.components.isValidAdMobUnitId(cleanBannerId)) {
                showToast("Invalid Banner Ad Unit ID (use ca-app-pub-.../...)", ToastType.ERROR)
                return@launch
            }
            val cleanRewardId = updated.admobRewardedUnitId.trim()
            if (cleanRewardId.isNotEmpty() && !com.example.ui.components.isValidAdMobUnitId(cleanRewardId)) {
                showToast("Invalid Rewarded Ad Unit ID (use ca-app-pub-.../...)", ToastType.ERROR)
                return@launch
            }
            val res = repo.callRpc(
                s.accessToken,
                "admin_update_economy",
                JSONObject().put("p_economy", buildEconomyJson(updated))
            )
            if (!res.ok) {
                showToast(res.message.ifBlank { "Save failed." }, ToastType.ERROR)
                return@launch
            }
            refreshCloudData(s)
            showToast("Settings saved!")
            if (updated.autoDailyMatchEnabled && updated.autoMatchLastDate != getTodayIST()) {
                lastAutoAttemptDate = ""
                val latestDb = _uiState.value.db
                runAutoDailyMatchesIfDue(s, latestDb.copy(economy = updated))
            }
        }
    }

    private fun buildEconomyJson(updated: EconomyConfig): JSONObject {
        val expiryJson = JSONObject().apply {
            updated.proExpiryMap.forEach { (userId, ts) ->
                if (ts > 0L) put(userId, ts)
            }
        }
        val tierJson = JSONObject().apply {
            updated.userTierMap.forEach { (userId, tier) ->
                if (tier == "PRO" || tier == "ELITE") put(userId, tier)
            }
        }
        return JSONObject()
            .put("totalAdViews", updated.totalAdViews)
            .put("adRatePerViewINR", updated.adRatePerViewINR)
            .put("sponsorMonthlyINR", updated.sponsorMonthlyINR)
            .put("proPriceINR", updated.proPriceINR)
            .put("elitePriceINR", updated.elitePriceINR)
            .put("giveawaySharePercent", updated.giveawaySharePercent)
            .put("maxAdsPerDay", updated.maxAdsPerDay)
            .put("latestVersionCode", updated.latestVersionCode)
            .put("latestVersionName", updated.latestVersionName)
            .put("updateUrl", updated.updateUrl)
            .put("updateMessage", updated.updateMessage)
            .put("partnerOfferTitle", updated.partnerOfferTitle)
            .put("partnerOfferUrl", updated.partnerOfferUrl)
            .put("homeSponsorTitle", updated.homeSponsorTitle)
            .put("homeSponsorSubtitle", updated.homeSponsorSubtitle)
            .put("homeSponsorUrl", updated.homeSponsorUrl)
            .put("dailyScrimSchedule", updated.dailyScrimSchedule)
            .put("proPaymentUrl", updated.proPaymentUrl.trim())
            .put("admobBannerUnitId", updated.admobBannerUnitId.trim())
            .put("admobRewardedUnitId", updated.admobRewardedUnitId.trim())
            .put("proExpiryMap", expiryJson)
            .put("userTierMap", tierJson)
            .put("autoDailyMatchEnabled", updated.autoDailyMatchEnabled)
            .put("autoMatchErangel", updated.autoMatchErangel)
            .put("autoMatchLivik", updated.autoMatchLivik)
            .put("autoMatchTdm", updated.autoMatchTdm)
            .put("autoMatchPrizeUC", updated.autoMatchPrizeUC)
            .put("autoMatchLastDate", updated.autoMatchLastDate)
            .put("antiCollusionStrict", updated.antiCollusionStrict)
            .put("requireRegisteredSquadmates", updated.requireRegisteredSquadmates)
    }

    companion object {
        private const val THIRTY_DAYS_MS = 30L * 24L * 60L * 60L * 1000L
    }
}
