package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppTab
import com.example.data.ReportPreset
import com.example.data.ToastType
import com.example.ui.components.ClutchBottomNav
import com.example.ui.components.ClutchTopHeader
import com.example.ui.components.ToastOverlay
import com.example.ui.modals.AdRewardModal
import com.example.ui.modals.JoinSquadModal
import com.example.ui.modals.LiveCastModal
import com.example.ui.modals.NotificationsModal
import com.example.ui.modals.PrizeBreakupModal
import com.example.ui.modals.ProPaymentModal
import com.example.ui.modals.ReferModal
import com.example.ui.modals.ReportHackerModal
import com.example.ui.modals.SubmitProofModal
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.CloudAuthScreen
import com.example.ui.screens.ConnectingScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.MyMatchesScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.theme.Clutch11Theme
import com.example.ui.theme.Surface900
import com.example.ui.theme.Surface950
import com.example.viewmodel.ClutchViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Clutch11Theme {
                Clutch11App()
            }
        }
    }
}

@Composable
private fun Clutch11App(viewModel: ClutchViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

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

    fun openUpiLink(uriString: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uriString))
            context.startActivity(intent)
        } catch (_: Exception) {
            viewModel.showToast("No UPI app found on device. Copy UPI ID instead.", ToastType.INFO)
        }
    }

    when {
        state.isConnecting -> ConnectingScreen()
        state.session == null -> CloudAuthScreen(
            busy = state.authBusy,
            toast = state.toast,
            onLogin = viewModel::login,
            onSignUp = viewModel::signUp
        )
        else -> {
            // Back button on secondary tabs returns to Home
            if (state.activeTab != AppTab.HOME && state.activeTab != AppTab.ADMIN) {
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

                    Box(modifier = Modifier.weight(1f)) {
                        Crossfade(targetState = state.activeTab, label = "tab_crossfade") { tab ->
                            when (tab) {
                                AppTab.HOME -> HomeScreen(
                                    matches = state.filteredMatches,
                                    currentUser = state.currentUser,
                                    economy = state.db.economy,
                                    isSelfBanned = state.isSelfBanned,
                                    modeFilter = state.modeFilter,
                                    hasClaimedToday = state.hasClaimedToday,
                                    onModeFilterChange = viewModel::setModeFilter,
                                    onDailyCheckIn = viewModel::claimDailyCheckIn,
                                    onWatchAd = viewModel::startWatchAd,
                                    onOpenRefer = viewModel::openReferModal,
                                    onOpenPro = viewModel::openProModal,
                                    onToggleJoin = viewModel::requestJoinMatch,
                                    onGoToMyMatches = { viewModel.setActiveTab(AppTab.MY_MATCHES) },
                                    onWatchLive = viewModel::openWatchLive,
                                    onOpenPrizeBreakup = viewModel::openPrizeModal,
                                    onShareMatch = { match ->
                                        shareText(
                                            "Join *${match.title}* (${match.mode} • ${match.map}) on CLUTCH11! Prize Pool: *${match.prizeUC} UC* — Entry FREE! Code: *${state.currentUser.referralCode}*"
                                        )
                                    },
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
                                    onRedeem = viewModel::redeemUcPack,
                                    onWatchAd = viewModel::startWatchAd,
                                    onOpenRefer = viewModel::openReferModal,
                                    contentPadding = listPadding
                                )

                                AppTab.LEADERBOARD -> LeaderboardScreen(
                                    users = state.db.users,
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
                                    contentPadding = listPadding
                                )

                                AppTab.PROFILE -> ProfileScreen(
                                    currentUser = state.currentUser,
                                    proPriceINR = state.db.economy.proPriceINR,
                                    transactions = state.db.transactions.filter {
                                        it.userId == state.currentUser.id
                                    },
                                    onUpdateProfile = viewModel::updateProfile,
                                    onOpenAdmin = viewModel::openAdminToggle,
                                    onOpenPro = viewModel::openProModal,
                                    onOpenRefer = viewModel::openReferModal,
                                    onOpenReport = { viewModel.openReportModal(ReportPreset()) },
                                    onLogout = viewModel::logout,
                                    contentPadding = listPadding
                                )

                                AppTab.ADMIN -> AdminScreen(
                                    db = state.db,
                                    onBack = { viewModel.setActiveTab(AppTab.HOME) },
                                    onCreateMatch = viewModel::adminCreateMatch,
                                    onUpdateMatch = viewModel::adminUpdateMatch,
                                    onDeleteMatch = viewModel::adminDeleteMatch,
                                    onVerifyWinner = viewModel::adminVerifyWinner,
                                    onHandleReward = viewModel::adminHandleReward,
                                    onHandlePro = viewModel::adminHandlePro,
                                    onBanFromReport = viewModel::adminBanFromReport,
                                    onDismissReport = viewModel::adminDismissReport,
                                    onAdjustUser = viewModel::adminAdjustUser,
                                    onUpdateEconomy = viewModel::adminUpdateEconomy,
                                    contentPadding = listPadding
                                )
                            }
                        }
                    }

                    ClutchBottomNav(
                        activeTab = state.activeTab,
                        joinedMatchesCount = state.joinedMatches.size,
                        onSelectTab = viewModel::setActiveTab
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
                    onPickUri = viewModel::compressProofUri,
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
                    onClose = viewModel::closeProModal,
                    onCopy = ::copyToClipboard,
                    onOpenUpi = ::openUpiLink,
                    onSubmitUtr = viewModel::submitProUtr
                )
            }

            if (state.notifModalOpen) {
                NotificationsModal(
                    notifications = state.db.notifications,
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
}
