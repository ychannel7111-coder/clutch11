package com.example

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppTab
import com.example.data.ReportPreset
import com.example.data.ToastType
import com.example.ui.components.ClutchBottomNav
import com.example.ui.components.ClutchTopHeader
import com.example.ui.components.ToastOverlay
import com.example.ui.modals.AdRewardModal
import com.example.ui.modals.AppGuideModal
import com.example.ui.modals.BgmiProfileSetupOverlay
import com.example.ui.modals.JoinSquadModal
import com.example.ui.modals.LiveCastModal
import com.example.ui.modals.NotificationsModal
import com.example.ui.modals.PrivacyPolicyModal
import com.example.ui.modals.PrizeBreakupModal
import com.example.ui.modals.ProPaymentModal
import com.example.ui.modals.ReferModal
import com.example.ui.modals.ReportHackerModal
import com.example.ui.modals.SubmitProofModal
import com.example.ui.modals.UpdateAvailableModal
import com.example.utils.AppUpdateHelper
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.BgmiToolsScreen
import com.example.ui.screens.CloudAuthScreen
import com.example.ui.screens.ConnectingScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.MyMatchesScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.Clutch11Theme
import com.example.ui.theme.Surface850
import com.example.ui.theme.Surface900
import com.example.ui.theme.Surface950
import com.example.utils.MatchNotificationHelper
import com.example.utils.PlayBillingManager
import com.example.utils.RewardedAdManager
import com.example.utils.configureAppCheck
import com.example.viewmodel.ClutchViewModel
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : ComponentActivity() {
    private val pendingOAuthUri = MutableStateFlow<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must run before setContent, ViewModels, or any Firebase operation.
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        MatchNotificationHelper.ensureChannel(applicationContext)
        captureOAuthUri(intent)
        setContent {
            Clutch11Theme {
                Clutch11App(
                    pendingOAuthUri = pendingOAuthUri,
                    onConsumeOAuthUri = { pendingOAuthUri.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        captureOAuthUri(intent)
    }

    private fun captureOAuthUri(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme.equals("clutch11", ignoreCase = true) &&
            data.host.equals("auth", ignoreCase = true)
        ) {
            pendingOAuthUri.value = data
            intent.data = null
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Clutch11App(
    pendingOAuthUri: MutableStateFlow<Uri?>,
    onConsumeOAuthUri: () -> Unit,
    viewModel: ClutchViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val oauthUri by pendingOAuthUri.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? Activity
    val lifecycleOwner = LocalLifecycleOwner.current
    val adManager = remember(context) { RewardedAdManager(context.applicationContext) }
    val billingManager = remember(context) { PlayBillingManager(context.applicationContext) }
    val billingState by billingManager.state.collectAsStateWithLifecycle()
    var askedNotifPermission by rememberSaveable { mutableStateOf(false) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    DisposableEffect(billingManager, lifecycleOwner) {
        billingManager.startConnection()
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                billingManager.restorePurchases(userInitiated = false)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            billingManager.release()
        }
    }

    LaunchedEffect(Unit) {
        adManager.initialize()
    }

    LaunchedEffect(billingState.hasActivePro) {
        viewModel.setPlayProActive(billingState.hasActivePro)
    }

    LaunchedEffect(billingState.statusMessage) {
        val msg = billingState.statusMessage ?: return@LaunchedEffect
        val type = if (msg.contains("unlocked", ignoreCase = true)) ToastType.SUCCESS else ToastType.INFO
        viewModel.showToast(msg, type)
        billingManager.clearMessage()
    }

    LaunchedEffect(state.db.economy.admobRewardedUnitId) {
        adManager.updateAdUnitId(state.db.economy.admobRewardedUnitId)
    }

    LaunchedEffect(oauthUri) {
        val uri = oauthUri ?: return@LaunchedEffect
        onConsumeOAuthUri()
        viewModel.handleOAuthCallback(uri)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> viewModel.setAppForeground(true)
                Lifecycle.Event.ON_STOP -> viewModel.setAppForeground(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(state.session != null) {
        if (state.session != null && !askedNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (!MatchNotificationHelper.hasNotificationPermission(context)) {
                askedNotifPermission = true
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    fun triggerWatchAd() {
        if (!viewModel.canWatchAd()) return
        adManager.showAd(
            activity = activity,
            onRewardEarned = { viewModel.claimAdRewardFromSdk() },
            onUnavailable = { viewModel.startWatchAd() }
        )
    }

    fun copyToClipboard(text: String, label: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText(label, text))
        viewModel.showToast("$label copied: $text", ToastType.SUCCESS)
    }

    fun shareText(text: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        try {
            context.startActivity(Intent.createChooser(sendIntent, "Share via"))
        } catch (_: Exception) {
            copyToClipboard(text, "Invite Message")
        }
    }

    fun openBrowserUrl(rawUrl: String) {
        val url = rawUrl.trim()
        if (!com.example.utils.AppUpdateHelper.isValidHttpsUrl(url)) {
            viewModel.showToast("Link is not configured yet.", ToastType.INFO)
            return
        }
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: Exception) {
            viewModel.showToast("Could not open browser.", ToastType.ERROR)
        }
    }

    fun launchUpiPayment(upiId: String, amountINR: Int) {
        val cleanUpi = upiId.trim()
        if (!cleanUpi.contains("@")) {
            viewModel.showToast("Admin UPI ID is not configured yet.", ToastType.ERROR)
            return
        }
        val upiUri = "upi://pay?pa=${Uri.encode(cleanUpi)}&pn=${Uri.encode("ClutchZone PRO")}&tn=${Uri.encode("ClutchZone PRO 30 Days")}&am=$amountINR&cu=INR"
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(upiUri))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: Exception) {
            copyToClipboard(cleanUpi, "UPI ID")
            viewModel.showToast("No UPI app opened directly — UPI ID copied! Pay ₹$amountINR in PhonePe/GPay.", ToastType.INFO)
        }
    }

    when {
        state.isConnecting -> ConnectingScreen()
        state.session == null -> CloudAuthScreen(
            busy = state.authBusy,
            toast = state.toast,
            onLogin = viewModel::login,
            onSignUp = viewModel::signUp,
            onGoogleLogin = {
                viewModel.startOAuth("google") { url -> openBrowserUrl(url) }
            },
            onFacebookLogin = {
                viewModel.startOAuth("facebook") { url -> openBrowserUrl(url) }
            },
            onOpenPrivacy = viewModel::openPrivacyModal
        )
        else -> {
            // Back button on secondary tabs (including Admin) returns to Home
            if (state.activeTab != AppTab.HOME) {
                BackHandler { viewModel.setActiveTab(AppTab.HOME) }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Surface950),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxSize()
                        .background(Surface900)
                ) {
                    ClutchTopHeader(
                        currentUser = state.currentUser,
                        isSelfBanned = state.isSelfBanned,
                        activeTab = state.activeTab,
                        unreadNotifs = state.unreadNotifs,
                        pendingAdminAlerts = state.pendingReqCount + state.openReportsCount,
                        onLogoClick = { viewModel.setActiveTab(AppTab.HOME) },
                        onNotifClick = viewModel::openNotifications,
                        onAdminClick = viewModel::openAdminToggle,
                        onCoinsClick = { viewModel.setActiveTab(AppTab.REWARDS) },
                        onProfileClick = { viewModel.setActiveTab(AppTab.PROFILE) }
                    )

                    val listPadding = PaddingValues(
                        start = 14.dp,
                        end = 14.dp,
                        top = 14.dp,
                        bottom = 24.dp
                    )

                    val pullState = rememberPullToRefreshState()
                    PullToRefreshBox(
                        isRefreshing = state.isRefreshing,
                        onRefresh = viewModel::manualRefresh,
                        state = pullState,
                        indicator = {
                            PullToRefreshDefaults.Indicator(
                                state = pullState,
                                isRefreshing = state.isRefreshing,
                                containerColor = Surface850,
                                color = BrandOrange,
                                modifier = Modifier.align(Alignment.TopCenter)
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Crossfade(targetState = state.activeTab, label = "tab_crossfade") { tab ->
                            when (tab) {
                                AppTab.HOME -> HomeScreen(
                                    matches = state.filteredMatches,
                                    currentUser = state.currentUser,
                                    economy = state.db.economy,
                                    isSelfBanned = state.isSelfBanned,
                                    modeFilter = state.modeFilter,
                                    hasClaimedToday = state.hasClaimedToday,
                                    checkInStreak = state.checkInStreak,
                                    proMembersCount = state.db.users.count { it.isPro },
                                    isLoading = state.isRefreshing,
                                    onModeFilterChange = viewModel::setModeFilter,
                                    onDailyCheckIn = viewModel::claimDailyCheckIn,
                                    onWatchAd = ::triggerWatchAd,
                                    onOpenRefer = viewModel::openReferModal,
                                    onOpenPro = viewModel::openProModal,
                                    onToggleJoin = viewModel::requestJoinMatch,
                                    onGoToMyMatches = { viewModel.setActiveTab(AppTab.MY_MATCHES) },
                                    onOpenTools = { viewModel.setActiveTab(AppTab.TOOLS) },
                                    onOpenGuide = viewModel::openGuideModal,
                                    onWatchLive = viewModel::openWatchLive,
                                    onOpenPrizeBreakup = viewModel::openPrizeModal,
                                    onShareMatch = { match ->
                                        val downloadUrl = state.db.economy.updateUrl.trim()
                                            .takeIf { com.example.utils.AppUpdateHelper.isValidHttpsUrl(it) }
                                            ?: "https://ychannel7111-coder.github.io/clutchzone/"
                                        shareText(
                                            "Join *${match.title}* (${match.mode} • ${match.map}) on CLUTCHZONE! Prize Pool: *${match.prizeUC} UC* — Entry FREE! Code: *${state.currentUser.referralCode}*\n\nDownload CLUTCHZONE:\n$downloadUrl"
                                        )
                                    },
                                    onOpenUrl = ::openBrowserUrl,
                                    contentPadding = listPadding
                                )

                                AppTab.MY_MATCHES -> MyMatchesScreen(
                                    matches = state.joinedMatches,
                                    currentUser = state.currentUser,
                                    onBrowseMatches = { viewModel.setActiveTab(AppTab.HOME) },
                                    onCopy = ::copyToClipboard,
                                    onToggleJoin = viewModel::requestJoinMatch,
                                    onWatchLive = viewModel::openWatchLive,
                                    onOpenProof = viewModel::openProofModal,
                                    onSharePoster = { match ->
                                        val myTeam = match.joinedTeams[state.currentUser.id]
                                        val cleanTeam = myTeam?.teamName?.replace(Regex("\\s*\\[N:[^\\]]+\\]"), "")?.trim()
                                            ?.ifBlank { state.currentUser.ign } ?: state.currentUser.ign
                                        val roster = myTeam?.players?.filter { it.isNotBlank() }?.joinToString(" • ")
                                            ?.ifBlank { state.currentUser.ign } ?: state.currentUser.ign
                                        val downloadUrl = state.db.economy.updateUrl.trim()
                                            .takeIf { AppUpdateHelper.isValidHttpsUrl(it) }
                                            ?: "https://ychannel7111-coder.github.io/clutchzone/"
                                        val ok = com.example.utils.WinnerPosterHelper.shareWinnerPoster(
                                            context = context,
                                            data = com.example.utils.WinnerPosterHelper.PosterData(
                                                matchTitle = match.title,
                                                modeAndMap = "${match.mode} • ${match.map}",
                                                dateTime = match.dateTime,
                                                teamName = cleanTeam,
                                                squadRoster = roster,
                                                rank = myTeam?.rank?.ifBlank { "TOP" } ?: "TOP",
                                                kills = myTeam?.kills?.ifBlank { "0" } ?: "0",
                                                prizeUC = match.prizeUC,
                                                referralCode = state.currentUser.referralCode,
                                                isPro = state.currentUser.isPro,
                                                isElite = state.currentUser.isElite,
                                                cityOrClan = state.playerCity,
                                                downloadUrl = downloadUrl
                                            )
                                        )
                                        if (!ok) viewModel.showToast("Could not generate poster image.", ToastType.ERROR)
                                    },
                                    onReportHacker = { matchTitle ->
                                        viewModel.openReportModal(ReportPreset(matchTitle = matchTitle))
                                    },
                                    contentPadding = listPadding
                                )

                                AppTab.REWARDS -> RewardsScreen(
                                    currentUser = state.currentUser,
                                    ucPacks = state.db.ucPacks,
                                    rewardRequests = state.db.rewardRequests.filter {
                                        it.userId == state.currentUser.id
                                    },
                                    proPriceINR = state.db.economy.proPriceINR,
                                    partnerOfferTitle = state.db.economy.partnerOfferTitle,
                                    partnerOfferUrl = state.db.economy.partnerOfferUrl,
                                    onRedeem = viewModel::redeemUcPack,
                                    onWatchAd = ::triggerWatchAd,
                                    onOpenRefer = viewModel::openReferModal,
                                    onOpenPro = viewModel::openProModal,
                                    contentPadding = listPadding
                                )

                                AppTab.LEADERBOARD -> LeaderboardScreen(
                                    users = state.db.users,
                                    matches = state.db.matches,
                                    rewardRequests = state.db.rewardRequests,
                                    currentUserId = state.currentUser.id,
                                    sortBy = state.leaderboardSort,
                                    onSortByChange = viewModel::setLeaderboardSort,
                                    onReportPlayer = { player ->
                                        viewModel.openReportModal(
                                            ReportPreset(
                                                ign = player.ign,
                                                playerId = player.playerId,
                                                matchTitle = "Leaderboard Review"
                                            )
                                        )
                                    },
                                    onShareWinnerPoster = { matchTitle, modeAndMap, dateTime, teamName, squadRoster, rank, kills, prizeUC, isPro, isElite ->
                                        val downloadUrl = state.db.economy.updateUrl.trim()
                                            .takeIf { AppUpdateHelper.isValidHttpsUrl(it) }
                                            ?: "https://ychannel7111-coder.github.io/clutchzone/"
                                        val ok = com.example.utils.WinnerPosterHelper.shareWinnerPoster(
                                            context = context,
                                            data = com.example.utils.WinnerPosterHelper.PosterData(
                                                matchTitle = matchTitle,
                                                modeAndMap = modeAndMap,
                                                dateTime = dateTime,
                                                teamName = teamName,
                                                squadRoster = squadRoster,
                                                rank = rank,
                                                kills = kills,
                                                prizeUC = prizeUC,
                                                referralCode = state.currentUser.referralCode,
                                                isPro = isPro,
                                                isElite = isElite,
                                                cityOrClan = state.playerCity,
                                                downloadUrl = downloadUrl
                                            )
                                        )
                                        if (!ok) viewModel.showToast("Could not generate poster image.", ToastType.ERROR)
                                    },
                                    contentPadding = listPadding
                                )

                                AppTab.PROFILE -> ProfileScreen(
                                    currentUser = state.currentUser,
                                    proPriceINR = state.db.economy.proPriceINR,
                                    elitePriceINR = state.db.economy.elitePriceINR,
                                    playerCity = state.playerCity,
                                    transactions = state.db.transactions.filter {
                                        it.userId == state.currentUser.id
                                    },
                                    onUpdateProfile = viewModel::updateProfile,
                                    onSaveCity = viewModel::savePlayerCity,
                                    onOpenAdmin = viewModel::openAdminToggle,
                                    onOpenPro = viewModel::openProModal,
                                    onOpenRefer = viewModel::openReferModal,
                                    onOpenReport = { viewModel.openReportModal(ReportPreset()) },
                                    onOpenPrivacy = viewModel::openPrivacyModal,
                                    onOpenGuide = viewModel::openGuideModal,
                                    onLogout = viewModel::logout,
                                    onDeleteAccount = {
                                        viewModel.deleteAccount {
                                            openBrowserUrl("https://ychannel7111-coder.github.io/clutchzone/delete-account.html")
                                        }
                                    },
                                    contentPadding = listPadding
                                )

                                AppTab.TOOLS -> BgmiToolsScreen(
                                    defaultIgn = state.currentUser.ign,
                                    isPro = state.currentUser.isPro,
                                    onOpenPro = viewModel::openProModal,
                                    onBack = { viewModel.setActiveTab(AppTab.HOME) },
                                    onCopy = ::copyToClipboard,
                                    contentPadding = listPadding
                                )

                                AppTab.ADMIN -> AdminScreen(
                                    db = state.db,
                                    onBack = { viewModel.setActiveTab(AppTab.HOME) },
                                    onCreateMatch = viewModel::adminCreateMatch,
                                    onUpdateMatch = viewModel::adminUpdateMatch,
                                    onDeleteMatch = viewModel::adminDeleteMatch,
                                    onVerifyWinner = viewModel::adminVerifyWinner,
                                    onVerifyWinnerSplit = viewModel::adminVerifyWinnerWithSplit,
                                    onHandleReward = viewModel::adminHandleReward,
                                    onHandlePro = viewModel::adminHandlePro,
                                    onBanFromReport = viewModel::adminBanFromReport,
                                    onDismissReport = viewModel::adminDismissReport,
                                    onAdjustUser = viewModel::adminAdjustUser,
                                    onBanTeamUser = viewModel::adminBanCheaterUser,
                                    onBanColludingPair = viewModel::adminBanColludingPair,
                                    onRenewPro = viewModel::adminRenewPro30Days,
                                    onUpdateEconomy = viewModel::adminUpdateEconomy,
                                    adminAiCheckingKey = state.adminAiCheckingKey,
                                    adminAiResults = state.adminAiResults,
                                    onAiCheckProof = viewModel::adminRunScreenshotAiCheck,
                                    onCopy = ::copyToClipboard,
                                    onOpenUrl = ::openBrowserUrl,
                                    onShareText = ::shareText,
                                    contentPadding = listPadding
                                )
                            }
                        }
                    }

                    if (!state.currentUser.isPro && state.activeTab != AppTab.ADMIN) {
                        com.example.ui.components.AdMobBannerSlot(
                            adUnitId = state.db.economy.admobBannerUnitId
                        )
                    }

                    ClutchBottomNav(
                        activeTab = state.activeTab,
                        joinedMatchesCount = state.joinedMatches.size,
                        onSelectTab = viewModel::setActiveTab
                    )
                }

                if (state.needsBgmiSetup) {
                    BackHandler(enabled = true) { }
                    BgmiProfileSetupOverlay(
                        currentUser = state.currentUser,
                        saving = state.profileSaving,
                        onSave = viewModel::saveInitialBgmiProfile,
                        onLogout = viewModel::logout
                    )
                }

                ToastOverlay(
                    toast = state.toast,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(top = 68.dp)
                        .widthIn(max = 460.dp)
                )
            }

            // Modals
            state.joinModalMatch?.let { match ->
                JoinSquadModal(
                    match = match,
                    currentUser = state.currentUser,
                    allUsers = state.db.users,
                    requireRegisteredSquadmates = state.db.economy.requireRegisteredSquadmates,
                    onShareAppInvite = {
                        val downloadUrl = state.db.economy.updateUrl.trim()
                            .takeIf { AppUpdateHelper.isValidHttpsUrl(it) }
                            ?: "https://ychannel7111-coder.github.io/clutchzone/"
                        shareText(
                            "Install *CLUTCHZONE* to play BGMI Squad/Duo Scrims with our team & win free UC! Use my referral code *${state.currentUser.referralCode}* after login.\n\nDownload APK:\n$downloadUrl"
                        )
                    },
                    onClose = { viewModel.openJoinModal(null) },
                    onConfirm = { teamName, players ->
                        viewModel.confirmJoinWithTeam(match, teamName, players)
                    }
                )
            }

            state.proofModalMatch?.let { match ->
                SubmitProofModal(
                    existingTeam = match.joinedTeams[state.currentUser.id],
                    uploading = state.proofUploading,
                    aiChecking = state.aiChecking,
                    aiCheckResult = state.aiCheckResult,
                    onPickUri = viewModel::compressProofUri,
                    onRunAiCheck = { shot, r, k ->
                        viewModel.runScreenshotAiCheck(shot, r, k, match.mode)
                    },
                    onClose = { viewModel.openProofModal(null) },
                    onSubmit = { rank, kills, shot ->
                        viewModel.submitMatchProof(match.id, rank, kills, shot)
                    }
                )
            }

            if (state.reportModalOpen) {
                ReportHackerModal(
                    preset = state.reportPreset,
                    onClose = viewModel::closeReportModal,
                    onSubmit = viewModel::submitHackerReport
                )
            }

            if (state.referModalOpen) {
                ReferModal(
                    currentUser = state.currentUser,
                    appDownloadUrl = state.db.economy.updateUrl,
                    onClose = viewModel::closeReferModal,
                    onCopy = ::copyToClipboard,
                    onShareWhatsApp = ::shareText,
                    onClaimWelcome = viewModel::claimWelcomeReferral
                )
            }

            if (state.proModalOpen) {
                ProPaymentModal(
                    currentUser = state.currentUser,
                    priceINR = state.db.economy.proPriceINR,
                    elitePriceINR = state.db.economy.elitePriceINR,
                    adminUpiId = state.db.economy.proPaymentUrl,
                    hasPendingRequest = state.db.proRequests.any {
                        it.userId == state.currentUser.id && it.status == "PENDING"
                    },
                    uploadingReceipt = state.proofUploading,
                    scanningReceipt = state.proReceiptScanning,
                    submittingUpi = state.proSubmitting,
                    receiptResult = state.proReceiptResult,
                    billingState = billingState,
                    onClose = viewModel::closeProModal,
                    onPayViaUpi = ::launchUpiPayment,
                    onCopyUpi = ::copyToClipboard,
                    onPickReceiptUri = viewModel::compressProofUri,
                    onScanReceipt = { dataUrl, expectedAmt, onUtr ->
                        viewModel.scanProPaymentReceipt(dataUrl, expectedAmt, onUtr)
                    },
                    onClearReceiptResult = viewModel::clearProReceiptResult,
                    onSubmitUpiRequest = { utr, shot, tier ->
                        viewModel.submitProUpiRequest(utr, shot, tier) {}
                    },
                    onSubscribeClick = {
                        billingManager.launchSubscriptionPurchase(activity, state.currentUser.id)
                    },
                    onRestorePurchase = {
                        billingManager.restorePurchases(userInitiated = true)
                    },
                    onManageSubscription = {
                        openBrowserUrl(
                            "https://play.google.com/store/account/subscriptions?package=${context.packageName}&sku=${PlayBillingManager.PRO_SUBSCRIPTION_ID}"
                        )
                    }
                )
            }

            if (state.notifModalOpen) {
                NotificationsModal(
                    notifications = state.db.notifications,
                    matches = state.db.matches,
                    onClose = viewModel::closeNotifications
                )
            }

            if (state.adModalOpen) {
                AdRewardModal(
                    timer = state.adTimer,
                    onClose = viewModel::closeAdModal,
                    onClaim = viewModel::claimAdReward
                )
            }

            state.activePrizeModalMatch?.let { match ->
                PrizeBreakupModal(
                    match = match,
                    isJoined = match.joinedUserIds.contains(state.currentUser.id),
                    onClose = { viewModel.openPrizeModal(null) },
                    onJoinClick = {
                        viewModel.openPrizeModal(null)
                        viewModel.requestJoinMatch(match)
                    }
                )
            }

            state.watchLiveMatch?.let { match ->
                LiveCastModal(
                    match = match,
                    onClose = { viewModel.openWatchLive(null) }
                )
            }
        }
    }

    if (state.privacyModalOpen) {
        PrivacyPolicyModal(onClose = viewModel::closePrivacyModal)
    }

    if (state.guideModalOpen) {
        AppGuideModal(onClose = viewModel::closeGuideModal)
    }

    val installedVersion = remember(context) { AppUpdateHelper.getInstalledVersion(context) }
    var dismissedUpdateCode by rememberSaveable { mutableStateOf(0) }
    val remoteCode = state.db.economy.latestVersionCode
    val remoteUrl = state.db.economy.updateUrl
    if (
        remoteCode > installedVersion.versionCode &&
        dismissedUpdateCode < remoteCode
    ) {
        val isWebsiteUpdate = AppUpdateHelper.isValidHttpsUrl(remoteUrl) &&
            !AppUpdateHelper.isPlayStoreUpdateUrl(remoteUrl)
        UpdateAvailableModal(
            currentVersionName = installedVersion.versionName,
            latestVersionName = state.db.economy.latestVersionName,
            latestVersionCode = remoteCode,
            updateMessage = state.db.economy.updateMessage,
            isWebsiteUpdate = isWebsiteUpdate,
            onUpdateOnPlay = {
                AppUpdateHelper.openUpdateDestination(
                    context = context,
                    rawUrl = remoteUrl
                )
                dismissedUpdateCode = remoteCode
            },
            onDismiss = { dismissedUpdateCode = remoteCode }
        )
    }
}
