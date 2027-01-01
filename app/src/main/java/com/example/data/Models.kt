package com.example.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class AuthSession(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val email: String = ""
)

data class PrizeRow(
    val rank: String,
    val prize: String,
    val share: String
)

data class JoinedTeam(
    val teamName: String = "",
    val players: List<String> = emptyList(),
    val rank: String = "",
    val kills: String = "",
    val screenshot: String? = null,
    val verified: Boolean = false,
    val networkTag: String = ""
)

data class MatchItem(
    val id: String,
    val title: String,
    val mode: String,
    val map: String,
    val dateTime: String,
    val prizeUC: Int,
    val winnersLabel: String,
    val prizeBreakdown: List<PrizeRow>,
    val rules: String,
    val filledSlots: Int,
    val maxSlots: Int,
    val slotUnit: String,
    val entryCost: Int,
    val status: String,
    val streamUrl: String = "",
    val roomId: String = "",
    val roomPass: String = "",
    val joinedUserIds: List<String> = emptyList(),
    val joinedTeams: Map<String, JoinedTeam> = emptyMap()
)

data class UserProfile(
    val id: String,
    val ign: String,
    val playerId: String = "",
    val coins: Int = 0,
    val wins: Int = 0,
    val matchesPlayed: Int = 0,
    val totalCoinsEarned: Int = 0,
    val lastCheckInDate: String? = null,
    val isPro: Boolean = false,
    val isBanned: Boolean = false,
    val role: String = "player",
    val referralCode: String = "CLUTCH11",
    val referralsCount: Int = 0,
    val claimedWelcomeRef: Boolean = false,
    val adsWatchedToday: Int = 0,
    val lastAdDate: String? = null,
    val proDaysLeft: Int? = null,
    val proExpired: Boolean = false,
    val isElite: Boolean = false
)

data class UcPack(
    val id: String,
    val ucAmount: Int,
    val coinCost: Int,
    val label: String,
    val popular: Boolean = false
)

data class RewardRequest(
    val id: String,
    val userId: String,
    val ign: String,
    val playerId: String,
    val ucAmount: Int,
    val coinCost: Int,
    val status: String,
    val createdAt: String
)

data class ProRequest(
    val id: String,
    val userId: String,
    val ign: String,
    val amountINR: Int,
    val utr: String,
    val status: String,
    val createdAt: String,
    val proofHash: String = "",
    val receiptVerified: Boolean = false,
    val tier: String = "PRO"
)

data class HackerReport(
    val id: String,
    val suspectIgn: String,
    val suspectPlayerId: String,
    val matchTitle: String,
    val reason: String,
    val reportedBy: String,
    val status: String,
    val createdAt: String
)

data class CoinTransaction(
    val id: String,
    val userId: String,
    val title: String,
    val amount: Int,
    val type: String,
    val date: String
)

data class AppNotification(
    val id: String,
    val title: String,
    val body: String,
    val time: String,
    val read: Boolean = false
)

data class EconomyConfig(
    val totalAdViews: Int = 1420,
    val adRatePerViewINR: Double = 0.25,
    val sponsorMonthlyINR: Int = 500,
    val proPriceINR: Int = 49,
    val giveawaySharePercent: Int = 30,
    val adsWatchedTodayBySelf: Int = 0,
    val lastAdDate: String? = null,
    val maxAdsPerDay: Int = 5,
    val latestVersionCode: Int = 0,
    val latestVersionName: String = "",
    val updateUrl: String = "",
    val updateMessage: String = "",
    val partnerOfferTitle: String = "",
    val partnerOfferUrl: String = "",
    val proPaymentUrl: String = "",
    val admobBannerUnitId: String = "",
    val admobRewardedUnitId: String = "",
    val proExpiryMap: Map<String, Long> = emptyMap(),
    val autoDailyMatchEnabled: Boolean = false,
    val autoMatchErangel: Boolean = true,
    val autoMatchLivik: Boolean = false,
    val autoMatchTdm: Boolean = false,
    val autoMatchPrizeUC: Int = 60,
    val autoMatchLastDate: String = "",
    val antiCollusionStrict: Boolean = true,
    val requireRegisteredSquadmates: Boolean = true,
    val elitePriceINR: Int = 99,
    val userTierMap: Map<String, String> = emptyMap(),
    val homeSponsorTitle: String = "",
    val homeSponsorSubtitle: String = "",
    val homeSponsorUrl: String = "",
    val dailyScrimSchedule: String = "Daily 9:00 PM Scrim • Sunday Mega Lobby"
)

data class ClutchDb(
    val currentUserId: String = "",
    val bannedPlayerIds: List<String> = emptyList(),
    val economy: EconomyConfig = EconomyConfig(),
    val notifications: List<AppNotification> = emptyList(),
    val hackerReports: List<HackerReport> = emptyList(),
    val proRequests: List<ProRequest> = emptyList(),
    val users: List<UserProfile> = emptyList(),
    val matches: List<MatchItem> = emptyList(),
    val ucPacks: List<UcPack> = emptyList(),
    val transactions: List<CoinTransaction> = emptyList(),
    val rewardRequests: List<RewardRequest> = emptyList()
)

data class NewMatchDraft(
    val title: String = "",
    val mode: String = "SQUAD",
    val map: String = "Erangel",
    val dateTime: String = "Tonight • 10:00 PM IST",
    val prizeUC: Int = 60,
    val prizePreset: String = "TOP3",
    val maxSlots: Int = 25,
    val entryCost: Int = 10,
    val rules: String = "Classic TPP • Mobile Only • Strictly No Teaming",
    val status: String = "UPCOMING"
)

data class ToastMessage(
    val id: Long,
    val message: String,
    val type: ToastType = ToastType.SUCCESS
)

enum class ToastType { SUCCESS, ERROR, INFO }

enum class AppTab(val label: String) {
    HOME("Home"),
    MY_MATCHES("Matches"),
    REWARDS("Rewards"),
    LEADERBOARD("Ranks"),
    PROFILE("Profile"),
    TOOLS("Tools"),
    ADMIN("Admin")
}

data class ReportPreset(
    val ign: String = "",
    val playerId: String = "",
    val matchTitle: String = ""
)

fun getTodayIST(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    sdf.timeZone = TimeZone.getTimeZone("Asia/Kolkata")
    return sdf.format(Date())
}

fun buildPrizeBreakup(totalUC: Int, preset: String = "TOP3"): List<PrizeRow> {
    val total = totalUC.coerceAtLeast(0)
    return when (preset) {
        "TDM_MVP" -> {
            val win = Math.round(total * 0.8f)
            listOf(
                PrizeRow("Winning Team (40 Kills)", "$win UC", "80%"),
                PrizeRow("Match MVP (Most Kills)", "${total - win} UC", "20%")
            )
        }
        "TOP5" -> {
            val r1 = Math.round(total * 0.40f)
            val r2 = Math.round(total * 0.25f)
            val r3 = Math.round(total * 0.15f)
            val r4 = Math.round(total * 0.10f)
            listOf(
                PrizeRow("#1 Rank (Chicken Dinner)", "$r1 UC", "40%"),
                PrizeRow("#2 Rank", "$r2 UC", "25%"),
                PrizeRow("#3 Rank", "$r3 UC", "15%"),
                PrizeRow("#4 Rank", "$r4 UC", "10%"),
                PrizeRow("#5 Rank", "${total - r1 - r2 - r3 - r4} UC", "10%")
            )
        }
        "WINNER_ALL" -> listOf(
            PrizeRow("#1 Winner Takes All", "$total UC", "100%")
        )
        else -> {
            val r1 = Math.round(total * 0.50f)
            val r2 = Math.round(total * 0.30f)
            listOf(
                PrizeRow("#1 Rank (Winner)", "$r1 UC", "50%"),
                PrizeRow("#2 Rank", "$r2 UC", "30%"),
                PrizeRow("#3 Rank", "${total - r1 - r2} UC", "20%")
            )
        }
    }
}
