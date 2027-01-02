package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ClutchDb
import com.example.data.EconomyConfig
import com.example.data.MatchItem
import com.example.data.NewMatchDraft
import com.example.data.UserProfile
import com.example.data.getTodayIST
import com.example.ui.components.clutchTextFieldColors
import com.example.ui.components.formatNumber
import com.example.ui.components.primaryBrandButtonColors
import com.example.ui.theme.Amber300
import com.example.ui.theme.Amber400
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDim
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Red400
import com.example.ui.theme.Red500
import com.example.ui.theme.Red600
import com.example.ui.theme.Red950
import com.example.ui.theme.Surface800
import com.example.ui.theme.Surface850
import com.example.ui.theme.Surface900
import com.example.ui.theme.Surface950
import com.example.ui.theme.Zinc300
import com.example.ui.theme.Zinc400
import com.example.ui.theme.Zinc700
import com.example.ui.theme.Zinc800
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import com.example.data.AiVerdict
import com.example.data.AiVerificationResult
import com.example.util.ImageUtils
import com.example.utils.AntiCheatHelper
import com.example.utils.CollusionPairAlert
import com.example.utils.MatchTimeHelper
import com.example.utils.SquadPrizeHelper
import kotlin.math.roundToInt

@Composable
fun AdminScreen(
    db: ClutchDb,
    onBack: () -> Unit,
    onCreateMatch: (NewMatchDraft) -> Unit,
    onUpdateMatch: (matchId: String, status: String, roomId: String, roomPass: String) -> Unit,
    onDeleteMatch: (matchId: String) -> Unit,
    onVerifyWinner: (matchId: String, userId: String, bonus: Int) -> Unit,
    onVerifyWinnerSplit: (matchId: String, captainUserId: String, totalCoins: Int, mvpIgn: String?, mvpSharePercent: Int) -> Unit = { mId, uId, total, _, _ ->
        onVerifyWinner(mId, uId, total)
    },
    onHandleReward: (reqId: String, action: String) -> Unit,
    onHandlePro: (reqId: String, action: String) -> Unit,
    onBanFromReport: (reportId: String, playerId: String) -> Unit,
    onDismissReport: (reportId: String) -> Unit,
    onAdjustUser: (userId: String, coinDelta: Int, winDelta: Int, togglePro: Boolean, toggleBan: Boolean) -> Unit,
    onBanTeamUser: (userId: String) -> Unit = {},
    onBanColludingPair: (userIdA: String, userIdB: String) -> Unit = { _, _ -> },
    onRenewPro: (userId: String) -> Unit = {},
    onUpdateEconomy: (EconomyConfig) -> Unit,
    adminAiCheckingKey: String? = null,
    adminAiResults: Map<String, AiVerificationResult> = emptyMap(),
    onAiCheckProof: (matchId: String, userId: String, screenshot: String, rank: String, kills: String, mode: String) -> Unit = { _, _, _, _, _, _ -> },
    onCopy: (text: String, label: String) -> Unit = { _, _ -> },
    onOpenUrl: (url: String) -> Unit = {},
    onShareText: (text: String) -> Unit = {},
    contentPadding: PaddingValues
) {
    BackHandler(onBack = onBack)

    var adminTab by remember { mutableStateOf("profit") }
    var payPendingOnly by remember { mutableStateOf(true) }
    var userSearchQuery by remember { mutableStateOf("") }
    var debouncedUserQuery by remember { mutableStateOf("") }
    LaunchedEffect(userSearchQuery) {
        kotlinx.coroutines.delay(250L)
        debouncedUserQuery = userSearchQuery
    }
    var sponsorInput by remember(db.economy.sponsorMonthlyINR) {
        mutableStateOf(db.economy.sponsorMonthlyINR.toString())
    }
    var proPriceInput by remember(db.economy.proPriceINR) {
        mutableStateOf(db.economy.proPriceINR.toString())
    }
    var elitePriceInput by remember(db.economy.elitePriceINR) {
        mutableStateOf(db.economy.elitePriceINR.toString())
    }
    var draft by remember { mutableStateOf(NewMatchDraft()) }
    var prizeUcText by remember { mutableStateOf("60") }
    var entryCostText by remember { mutableStateOf("10") }

    val eliteMembersCount = db.users.count { it.isPro && it.isElite }
    val proOnlyCount = db.users.count { it.isPro && !it.isElite }
    val proMembersCount = proOnlyCount + eliteMembersCount
    val adRev = (db.economy.totalAdViews * db.economy.adRatePerViewINR).roundToInt()
    val proRev = (proOnlyCount * db.economy.proPriceINR) + (eliteMembersCount * db.economy.elitePriceINR)
    val gross = adRev + proRev + db.economy.sponsorMonthlyINR
    val pool = ((gross * db.economy.giveawaySharePercent) / 100f).roundToInt()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = null,
                        tint = BrandOrange,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "ADMIN CONTROL",
                        style = MaterialTheme.typography.headlineLarge.copy(color = Color.White)
                    )
                }
                Text(
                    text = "Live Cloud Database Connected",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Zinc400)
                )
            }
        }

        val pendingPayCount = db.proRequests.count { it.status == "PENDING" } +
            db.rewardRequests.count { it.status == "PENDING" }
        val pendingBanCount = db.hackerReports.count { it.status == "PENDING" }

        // 5-Tab Bar
        item {
            Surface(
                color = Surface850,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Zinc800),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        "profit" to "Profit",
                        "matches" to "Match",
                        "rewards" to if (pendingPayCount > 0) "Pay ($pendingPayCount)" else "Pay",
                        "hackers" to if (pendingBanCount > 0) "Ban ($pendingBanCount)" else "Ban",
                        "users" to "Users"
                    ).forEach { (id, label) ->
                        val selected = adminTab == id
                        val hasAlert = (id == "rewards" && pendingPayCount > 0) || (id == "hackers" && pendingBanCount > 0)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) BrandOrange else Color.Transparent)
                                .clickable { adminTab = id }
                                .padding(vertical = 10.dp)
                                .testTag("admin_tab_$id"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = when {
                                        selected -> Color.White
                                        hasAlert -> Amber300
                                        else -> Zinc400
                                    },
                                    fontSize = 11.sp
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        when (adminTab) {
            "profit" -> {
                item {
                    Surface(
                        color = BrandOrangeDim,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = Surface900,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        "USER POOL (${db.economy.giveawaySharePercent}%)",
                                        style = MaterialTheme.typography.labelSmall.copy(color = Zinc400)
                                    )
                                    Text(
                                        "₹${formatNumber(pool)}",
                                        style = MaterialTheme.typography.headlineMedium.copy(color = Color.White)
                                    )
                                    Text(
                                        "Safe max: ~${(pool / 1.25f).roundToInt()} UC",
                                        style = MaterialTheme.typography.bodySmall.copy(color = Zinc400, fontSize = 10.sp)
                                    )
                                }
                            }
                            Surface(
                                color = Surface900,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Emerald400.copy(alpha = 0.45f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        "YOUR PROFIT (${100 - db.economy.giveawaySharePercent}%)",
                                        style = MaterialTheme.typography.labelSmall.copy(color = Emerald400)
                                    )
                                    Text(
                                        "₹${formatNumber(gross - pool)}",
                                        style = MaterialTheme.typography.headlineMedium.copy(color = Emerald400)
                                    )
                                    Text(
                                        "Aapki kamai",
                                        style = MaterialTheme.typography.bodySmall.copy(color = Emerald400.copy(alpha = 0.8f), fontSize = 10.sp)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    val coinsPerUc = remember(db.ucPacks) { SquadPrizeHelper.estimateCoinsPerUc(db.ucPacks) }
                    val safeMaxCoins = remember(pool, coinsPerUc) {
                        ((pool / 1.25f) * coinsPerUc).roundToInt().coerceAtLeast(0)
                    }
                    Surface(
                        color = Surface850,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Emerald400.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "SQUAD PRIZE SPLIT • ZERO LOSS RULE",
                                style = MaterialTheme.typography.labelSmall.copy(color = Emerald400)
                            )
                            Text(
                                text = "Winner Squad ke 4 players mein FIXED total budget split hota hai (e.g. 60 Coins = MVP 24 + 3 Teammates 12 each). Aapka 4× kharcha nahi hoga!",
                                style = MaterialTheme.typography.bodySmall.copy(color = Zinc300)
                            )
                            Text(
                                text = "Safe Giveaway Limit: ~$safeMaxCoins Coins total (₹$pool) • Your Profit: ₹${(gross - pool).coerceAtLeast(0)} (${100 - db.economy.giveawaySharePercent}%)",
                                style = MaterialTheme.typography.labelSmall.copy(color = Amber300)
                            )
                        }
                    }
                }

                item {
                    val downloadWebsite = db.economy.updateUrl.trim()
                        .takeIf { it.startsWith("https://", ignoreCase = true) }
                        ?: "https://ychannel7111-coder.github.io/clutchzone/"
                    Surface(
                        color = Surface850,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "GROWTH & APP DOWNLOAD KIT",
                                style = MaterialTheme.typography.labelSmall.copy(color = BrandOrange)
                            )
                            Text(
                                text = "Players: ${db.users.size} • PRO: $proMembersCount • Matches: ${db.matches.size} • Pending Pay: $pendingPayCount",
                                style = MaterialTheme.typography.bodySmall.copy(color = Zinc300)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        onShareText(
                                            "🔥 *CLUTCHZONE BGMI Scrims App* download karo aur roz FREE entry se UC jeeto!\n\n✅ Daily Classic & TDM Scrims\n✅ Live Countdown + Room ID Alerts\n✅ Winners List + Fast UC Payout\n\n📲 Direct APK Download:\n$downloadWebsite"
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Emerald600,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Text("Share App Link", style = MaterialTheme.typography.labelMedium)
                                }
                                Button(
                                    onClick = { onCopy(downloadWebsite, "Download Website") },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Surface950,
                                        contentColor = Amber300
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Copy Link", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }

                item {
                    Surface(
                        color = Surface850,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, Zinc800),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            EconomyLine("Ads (${db.economy.totalAdViews} views)", "₹$adRev")
                            EconomyLine("PRO ($proMembersCount × ₹${db.economy.proPriceINR})", "₹$proRev")
                            EconomyLine("Sponsors", "₹${db.economy.sponsorMonthlyINR}")

                            var sliderPercent by remember(db.economy.giveawaySharePercent) {
                                mutableStateOf(db.economy.giveawaySharePercent.toFloat())
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val pct = sliderPercent.roundToInt()
                                Text(
                                    text = "Profit: ${100 - pct}%  •  User: $pct%",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = Zinc300,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                                if (pct != 30) {
                                    SmallActionButton("Set 70/30", Emerald600, Color.White) {
                                        sliderPercent = 30f
                                        onUpdateEconomy(db.economy.copy(giveawaySharePercent = 30))
                                    }
                                }
                            }
                            Slider(
                                value = sliderPercent,
                                onValueChange = { sliderPercent = it },
                                onValueChangeFinished = {
                                    onUpdateEconomy(
                                        db.economy.copy(giveawaySharePercent = sliderPercent.roundToInt())
                                    )
                                },
                                valueRange = 20f..80f,
                                steps = 11,
                                colors = SliderDefaults.colors(
                                    thumbColor = BrandOrange,
                                    activeTrackColor = BrandOrange
                                )
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = sponsorInput,
                                    onValueChange = { sponsorInput = it.filter(Char::isDigit) },
                                    label = { Text("Sponsor (₹)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = clutchTextFieldColors(),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = proPriceInput,
                                    onValueChange = { proPriceInput = it.filter(Char::isDigit) },
                                    label = { Text("PRO (₹)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = clutchTextFieldColors(),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = elitePriceInput,
                                    onValueChange = { elitePriceInput = it.filter(Char::isDigit) },
                                    label = { Text("ELITE (₹)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = clutchTextFieldColors(),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Button(
                                onClick = {
                                    onUpdateEconomy(
                                        db.economy.copy(
                                            sponsorMonthlyINR = sponsorInput.toIntOrNull() ?: 0,
                                            proPriceINR = proPriceInput.toIntOrNull() ?: 49,
                                            elitePriceINR = elitePriceInput.toIntOrNull() ?: 99,
                                            giveawaySharePercent = sliderPercent.roundToInt()
                                        )
                                    )
                                },
                                colors = primaryBrandButtonColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("admin_save_economy_button")
                            ) {
                                Text("SAVE ECONOMY SETTINGS", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                item {
                    var bannerIdInput by remember(db.economy.admobBannerUnitId) {
                        mutableStateOf(db.economy.admobBannerUnitId)
                    }
                    var rewardIdInput by remember(db.economy.admobRewardedUnitId) {
                        mutableStateOf(db.economy.admobRewardedUnitId)
                    }
                    var maxAdsInput by remember(db.economy.maxAdsPerDay) {
                        mutableStateOf(db.economy.maxAdsPerDay.toString())
                    }

                    Surface(
                        color = Surface850,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, Amber400.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "ADMOB LIVE IDS & LIMITS",
                                style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                            )
                            Text(
                                text = "Update Banner & Rewarded Ad Unit IDs live without an app update. PRO users and Admins never see banner ads.",
                                style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                            )
                            OutlinedTextField(
                                value = bannerIdInput,
                                onValueChange = { bannerIdInput = it },
                                label = { Text("Banner Ad Unit ID (optional)") },
                                placeholder = { Text("ca-app-pub-.../...") },
                                singleLine = true,
                                colors = clutchTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_admob_banner_input")
                            )
                            OutlinedTextField(
                                value = rewardIdInput,
                                onValueChange = { rewardIdInput = it },
                                label = { Text("Rewarded Ad Unit ID (override)") },
                                placeholder = { Text("ca-app-pub-.../...") },
                                singleLine = true,
                                colors = clutchTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_admob_reward_input")
                            )
                            OutlinedTextField(
                                value = maxAdsInput,
                                onValueChange = { maxAdsInput = it.filter(Char::isDigit) },
                                label = { Text("Max Rewarded Ads / Day") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = clutchTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_max_ads_input")
                            )
                            Button(
                                onClick = {
                                    onUpdateEconomy(
                                        db.economy.copy(
                                            admobBannerUnitId = bannerIdInput.trim(),
                                            admobRewardedUnitId = rewardIdInput.trim(),
                                            maxAdsPerDay = (maxAdsInput.toIntOrNull() ?: 5).coerceIn(1, 20)
                                        )
                                    )
                                },
                                colors = primaryBrandButtonColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("admin_save_admob_ids_button")
                            ) {
                                Text("SAVE ADMOB SETTINGS", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                item {
                    var upiIdInput by remember(db.economy.proPaymentUrl) {
                        mutableStateOf(db.economy.proPaymentUrl)
                    }
                    Surface(
                        color = Surface850,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, Emerald400.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "PRO UPI PAYMENT (WHATSAPP APK MODE)",
                                style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                            )
                            Text(
                                text = "Enter your PhonePe / GPay UPI ID to accept ₹${db.economy.proPriceINR} PRO payments with screenshot + UTR check. Clear this box before Play Store upload to use Google Play Billing.",
                                style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                            )
                            OutlinedTextField(
                                value = upiIdInput,
                                onValueChange = { upiIdInput = it },
                                label = { Text("Your UPI ID (e.g. 9876543210@ybl)") },
                                placeholder = { Text("yourname@oksbi") },
                                singleLine = true,
                                colors = clutchTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_upi_id_input")
                            )
                            Button(
                                onClick = {
                                    onUpdateEconomy(db.economy.copy(proPaymentUrl = upiIdInput.trim()))
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Emerald600,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("admin_save_upi_button")
                            ) {
                                Text("SAVE PRO UPI ID", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                item {
                    var verCodeInput by remember(db.economy.latestVersionCode) {
                        mutableStateOf(
                            if (db.economy.latestVersionCode > 0) db.economy.latestVersionCode.toString() else ""
                        )
                    }
                    var verNameInput by remember(db.economy.latestVersionName) {
                        mutableStateOf(db.economy.latestVersionName)
                    }
                    var updateUrlInput by remember(db.economy.updateUrl) {
                        mutableStateOf(db.economy.updateUrl)
                    }
                    var updateMsgInput by remember(db.economy.updateMessage) {
                        mutableStateOf(db.economy.updateMessage)
                    }

                    Surface(
                        color = Surface850,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "APP UPDATE BROADCAST",
                                style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                            )
                            Text(
                                text = "Set a higher Version Code to prompt users. Use your download website URL now, or Play Store URL after launch.",
                                style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = verCodeInput,
                                    onValueChange = { verCodeInput = it.filter(Char::isDigit) },
                                    label = { Text("Version Code") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = clutchTextFieldColors(),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = verNameInput,
                                    onValueChange = { verNameInput = it },
                                    label = { Text("Version Name") },
                                    placeholder = { Text("3.0") },
                                    singleLine = true,
                                    colors = clutchTextFieldColors(),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            OutlinedTextField(
                                value = updateUrlInput,
                                onValueChange = { updateUrlInput = it },
                                label = { Text("Update Website or Play Store URL") },
                                placeholder = { Text("https://ychannel7111-coder.github.io/clutchzone/") },
                                singleLine = true,
                                colors = clutchTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = updateMsgInput,
                                onValueChange = { updateMsgInput = it },
                                label = { Text("What's New Note") },
                                singleLine = false,
                                maxLines = 3,
                                colors = clutchTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    onUpdateEconomy(
                                        db.economy.copy(
                                            latestVersionCode = verCodeInput.toIntOrNull() ?: 0,
                                            latestVersionName = verNameInput.trim(),
                                            updateUrl = updateUrlInput.trim(),
                                            updateMessage = updateMsgInput.trim()
                                        )
                                    )
                                },
                                colors = primaryBrandButtonColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("admin_save_update_button")
                            ) {
                                Text("SAVE UPDATE INFO", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                item {
                    var offerTitleInput by remember(db.economy.partnerOfferTitle) {
                        mutableStateOf(db.economy.partnerOfferTitle)
                    }
                    var offerUrlInput by remember(db.economy.partnerOfferUrl) {
                        mutableStateOf(db.economy.partnerOfferUrl)
                    }

                    Surface(
                        color = Surface850,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, Emerald400.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "PARTNER / AFFILIATE OFFER",
                                style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                            )
                            Text(
                                text = "Apna Amazon / EarnKaro / Sponsor link daalo — Rewards tab mein turant live dikhega aur commission aapka hoga.",
                                style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                            )
                            OutlinedTextField(
                                value = offerTitleInput,
                                onValueChange = { offerTitleInput = it },
                                label = { Text("Offer Title") },
                                placeholder = { Text("Best Gaming Cooler - 40% Off") },
                                singleLine = true,
                                colors = clutchTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = offerUrlInput,
                                onValueChange = { offerUrlInput = it },
                                label = { Text("Offer / Affiliate Link (https://...)") },
                                singleLine = true,
                                colors = clutchTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    onUpdateEconomy(
                                        db.economy.copy(
                                            partnerOfferTitle = offerTitleInput.trim(),
                                            partnerOfferUrl = offerUrlInput.trim()
                                        )
                                    )
                                },
                                colors = primaryBrandButtonColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("admin_save_partner_button")
                            ) {
                                Text("SAVE PARTNER OFFER", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                item {
                    var hsTitle by remember(db.economy.homeSponsorTitle) {
                        mutableStateOf(db.economy.homeSponsorTitle)
                    }
                    var hsSub by remember(db.economy.homeSponsorSubtitle) {
                        mutableStateOf(db.economy.homeSponsorSubtitle)
                    }
                    var hsUrl by remember(db.economy.homeSponsorUrl) {
                        mutableStateOf(db.economy.homeSponsorUrl)
                    }
                    var scheduleInput by remember(db.economy.dailyScrimSchedule) {
                        mutableStateOf(db.economy.dailyScrimSchedule)
                    }

                    Surface(
                        color = Surface850,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, Amber400.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "HOME SPONSOR & DAILY SCRIM TIME",
                                style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                            )
                            Text(
                                text = "Home screen pe local gaming shop / YT channel ka sponsor slot (₹500–₹2,000/week) aur fixed daily scrim timing set karo.",
                                style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                            )
                            OutlinedTextField(
                                value = scheduleInput,
                                onValueChange = { scheduleInput = it },
                                label = { Text("Fixed Scrim Timing Strip") },
                                placeholder = { Text("Daily 9:00 PM Scrim • Sunday Mega Lobby") },
                                singleLine = true,
                                colors = clutchTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = hsTitle,
                                onValueChange = { hsTitle = it },
                                label = { Text("Home Sponsor Title") },
                                placeholder = { Text("Sponsored by Nashik Esports") },
                                singleLine = true,
                                colors = clutchTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = hsSub,
                                onValueChange = { hsSub = it },
                                label = { Text("Sponsor Subtitle") },
                                placeholder = { Text("Gaming accessories • Tap for offer") },
                                singleLine = true,
                                colors = clutchTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = hsUrl,
                                onValueChange = { hsUrl = it },
                                label = { Text("Sponsor Link (https://...)") },
                                singleLine = true,
                                colors = clutchTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    onUpdateEconomy(
                                        db.economy.copy(
                                            dailyScrimSchedule = scheduleInput.trim(),
                                            homeSponsorTitle = hsTitle.trim(),
                                            homeSponsorSubtitle = hsSub.trim(),
                                            homeSponsorUrl = hsUrl.trim()
                                        )
                                    )
                                },
                                colors = primaryBrandButtonColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("admin_save_home_sponsor_button")
                            ) {
                                Text("SAVE SPONSOR & SCHEDULE", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                item {
                    Surface(
                        color = Surface850,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, Red500.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "ANTI-COLLUSION ENTRY LOCK",
                                    style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                                )
                                Text(
                                    text = "Blocks same Wi-Fi/hotspot networks, past squadmates, and repeat co-Top-3 pairs from joining the same match as separate squads.",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                                )
                            }
                            Switch(
                                checked = db.economy.antiCollusionStrict,
                                onCheckedChange = { enabled ->
                                    onUpdateEconomy(db.economy.copy(antiCollusionStrict = enabled))
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = BrandOrange
                                )
                            )
                        }
                    }
                }

                item {
                    Surface(
                        color = Surface850,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, Emerald400.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "SQUAD APP-DOWNLOAD LOCK",
                                    style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                                )
                                Text(
                                    text = "Requires all DUO (2) & SQUAD (4) teammates to install ClutchZone and save their BGMI ID before the team can join.",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                                )
                            }
                            Switch(
                                checked = db.economy.requireRegisteredSquadmates,
                                onCheckedChange = { enabled ->
                                    onUpdateEconomy(db.economy.copy(requireRegisteredSquadmates = enabled))
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = Emerald600
                                )
                            )
                        }
                    }
                }
            }

            "matches" -> {
                item {
                    var autoEnabled by remember(db.economy.autoDailyMatchEnabled) {
                        mutableStateOf(db.economy.autoDailyMatchEnabled)
                    }
                    var autoErangel by remember(db.economy.autoMatchErangel) {
                        mutableStateOf(db.economy.autoMatchErangel)
                    }
                    var autoLivik by remember(db.economy.autoMatchLivik) {
                        mutableStateOf(db.economy.autoMatchLivik)
                    }
                    var autoTdm by remember(db.economy.autoMatchTdm) {
                        mutableStateOf(db.economy.autoMatchTdm)
                    }
                    var autoPrizeInput by remember(db.economy.autoMatchPrizeUC) {
                        mutableStateOf(db.economy.autoMatchPrizeUC.toString())
                    }
                    val ranToday = db.economy.autoMatchLastDate == getTodayIST()

                    Surface(
                        color = Surface850,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(
                            1.dp,
                            if (autoEnabled) Emerald400.copy(alpha = 0.55f) else Zinc800
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "AUTO DAILY MATCH",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = if (autoEnabled) Emerald400 else Color.White
                                        )
                                    )
                                    Text(
                                        text = "App kholte hi roz automatic match live hoga (Room ID match time pe dalna)",
                                        style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                                    )
                                }
                                Switch(
                                    checked = autoEnabled,
                                    onCheckedChange = { autoEnabled = it },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = Emerald600
                                    ),
                                    modifier = Modifier.testTag("admin_auto_match_switch")
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterToggleChip(
                                    label = "Erangel 9PM",
                                    selected = autoErangel,
                                    onClick = { autoErangel = !autoErangel }
                                )
                                FilterToggleChip(
                                    label = "Livik 7:30PM",
                                    selected = autoLivik,
                                    onClick = { autoLivik = !autoLivik }
                                )
                                FilterToggleChip(
                                    label = "TDM 8PM",
                                    selected = autoTdm,
                                    onClick = { autoTdm = !autoTdm }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = autoPrizeInput,
                                    onValueChange = { autoPrizeInput = it.filter(Char::isDigit) },
                                    label = { Text("Prize (UC)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = clutchTextFieldColors(),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        onUpdateEconomy(
                                            db.economy.copy(
                                                autoDailyMatchEnabled = autoEnabled,
                                                autoMatchErangel = autoErangel,
                                                autoMatchLivik = autoLivik,
                                                autoMatchTdm = autoTdm,
                                                autoMatchPrizeUC = autoPrizeInput.toIntOrNull() ?: 60
                                            )
                                        )
                                    },
                                    colors = if (autoEnabled) {
                                        ButtonDefaults.buttonColors(
                                            containerColor = Emerald600,
                                            contentColor = Color.White
                                        )
                                    } else {
                                        primaryBrandButtonColors()
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .height(50.dp)
                                        .testTag("admin_save_auto_match_button")
                                ) {
                                    Text(
                                        text = if (autoEnabled) "SAVE & RUN" else "SAVE OFF",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }

                            Text(
                                text = when {
                                    !autoEnabled -> "Status: OFF • ON karke SAVE & RUN dabao"
                                    ranToday -> "Status: Aaj ke match add ho chuke hain ✓ (kal auto add honge)"
                                    else -> "Status: ON • SAVE & RUN dabate hi aaj ka match add hoga"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = if (autoEnabled && ranToday) Emerald400 else Amber300
                                )
                            )
                        }
                    }
                }

                item {
                    Surface(
                        color = Surface850,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "1-TAP DAILY MATCH TEMPLATES",
                                style = MaterialTheme.typography.titleSmall.copy(color = Color.White)
                            )
                            Text(
                                text = "Ek tap mein match ready — bina poora form bhare!",
                                style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SmallActionButton("Erangel Squad (9PM)", BrandOrange, Color.White) {
                                    onCreateMatch(
                                        NewMatchDraft(
                                            title = "Night Squad Scrim • Erangel",
                                            mode = "SQUAD",
                                            map = "Erangel",
                                            dateTime = "Tonight • 9:00 PM IST",
                                            prizeUC = 60,
                                            prizePreset = "TOP3",
                                            maxSlots = 25,
                                            entryCost = 0,
                                            rules = "Classic TPP • Mobile Only • No Emulator",
                                            status = "UPCOMING"
                                        )
                                    )
                                }
                                SmallActionButton("Livik Duo (7:30PM)", Emerald600, Color.White) {
                                    onCreateMatch(
                                        NewMatchDraft(
                                            title = "Evening Duo Rush • Livik",
                                            mode = "DUO",
                                            map = "Livik",
                                            dateTime = "Tonight • 7:30 PM IST",
                                            prizeUC = 60,
                                            prizePreset = "TOP3",
                                            maxSlots = 24,
                                            entryCost = 0,
                                            rules = "Classic TPP • Mobile Only",
                                            status = "UPCOMING"
                                        )
                                    )
                                }
                                SmallActionButton("TDM 4v4 (8PM)", Amber400.copy(alpha = 0.25f), Amber300) {
                                    onCreateMatch(
                                        NewMatchDraft(
                                            title = "Fast 4v4 TDM • Warehouse",
                                            mode = "TDM",
                                            map = "Warehouse",
                                            dateTime = "Tonight • 8:00 PM IST",
                                            prizeUC = 60,
                                            prizePreset = "TDM_MVP",
                                            maxSlots = 2,
                                            entryCost = 0,
                                            rules = "Warehouse TDM • No Shotgun / Grenade",
                                            status = "UPCOMING"
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Surface(
                        color = Surface850,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, Zinc800),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "+ CREATE MATCH",
                                style = MaterialTheme.typography.titleSmall.copy(color = Color.White)
                            )
                            OutlinedTextField(
                                value = draft.title,
                                onValueChange = { draft = draft.copy(title = it) },
                                label = { Text("Match Title") },
                                singleLine = true,
                                colors = clutchTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            ChipRow(
                                label = "Mode",
                                options = listOf("SQUAD", "DUO", "SOLO", "TDM"),
                                selected = draft.mode,
                                onSelect = { mode ->
                                    draft = if (mode == "TDM") {
                                        draft.copy(mode = mode, map = "Warehouse", maxSlots = 2, prizePreset = "TDM_MVP")
                                    } else {
                                        draft.copy(
                                            mode = mode,
                                            map = "Erangel",
                                            maxSlots = if (mode == "SOLO") 100 else 25,
                                            prizePreset = "TOP3"
                                        )
                                    }
                                }
                            )

                            ChipRow(
                                label = "Map",
                                options = listOf("Erangel", "Miramar", "Sanhok", "Livik", "Warehouse", "Hangar"),
                                selected = draft.map,
                                onSelect = { draft = draft.copy(map = it) }
                            )

                            OutlinedTextField(
                                value = draft.dateTime,
                                onValueChange = { draft = draft.copy(dateTime = it) },
                                label = { Text("Date & Time") },
                                singleLine = true,
                                colors = clutchTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    "+20m" to { MatchTimeHelper.formatIstOffsetTime(20) },
                                    "+30m" to { MatchTimeHelper.formatIstOffsetTime(30) },
                                    "+1h" to { MatchTimeHelper.formatIstOffsetTime(60) },
                                    "9:00 PM" to { "Today • 9:00 PM IST" },
                                    "10:00 PM" to { "Today • 10:00 PM IST" }
                                ).forEach { (chipLabel, timeProvider) ->
                                    SmallActionButton(
                                        text = chipLabel,
                                        bg = Surface950,
                                        fg = Amber300,
                                        onClick = { draft = draft.copy(dateTime = timeProvider()) }
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = prizeUcText,
                                    onValueChange = { prizeUcText = it.filter(Char::isDigit) },
                                    label = { Text("Prize UC") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = clutchTextFieldColors(),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = entryCostText,
                                    onValueChange = { entryCostText = it.filter(Char::isDigit) },
                                    label = { Text("Entry Coins") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = clutchTextFieldColors(),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Button(
                                onClick = {
                                    if (draft.title.isNotBlank()) {
                                        onCreateMatch(
                                            draft.copy(
                                                prizeUC = prizeUcText.toIntOrNull() ?: 60,
                                                entryCost = entryCostText.toIntOrNull() ?: 10
                                            )
                                        )
                                        draft = draft.copy(title = "")
                                    }
                                },
                                colors = primaryBrandButtonColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("admin_publish_match_button")
                            ) {
                                Text("PUBLISH MATCH", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                items(db.matches, key = { it.id }) { match ->
                    AdminMatchRow(
                        match = match,
                        db = db,
                        onUpdate = onUpdateMatch,
                        onDelete = onDeleteMatch,
                        onVerifySplit = onVerifyWinnerSplit,
                        onBanTeamUser = onBanTeamUser,
                        onBanColludingPair = onBanColludingPair,
                        adminAiCheckingKey = adminAiCheckingKey,
                        adminAiResults = adminAiResults,
                        onAiCheckProof = onAiCheckProof,
                        onCopy = onCopy,
                        onShareText = onShareText
                    )
                }
            }

            "rewards" -> {
                val pendingTotal = db.proRequests.count { it.status == "PENDING" } +
                    db.rewardRequests.count { it.status == "PENDING" }
                val totalPayCount = db.proRequests.size + db.rewardRequests.size
                val visibleProRequests = if (payPendingOnly) {
                    db.proRequests.filter { it.status == "PENDING" }
                } else {
                    db.proRequests.sortedBy { if (it.status == "PENDING") 0 else 1 }
                }
                val visibleRewardRequests = if (payPendingOnly) {
                    db.rewardRequests.filter { it.status == "PENDING" }
                } else {
                    db.rewardRequests.sortedBy { if (it.status == "PENDING") 0 else 1 }
                }

                item {
                    Surface(
                        color = Surface850,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "UC TOP-UP SHORTCUT (INDIA OFFICIAL)",
                                style = MaterialTheme.typography.labelLarge.copy(color = BrandOrange)
                            )
                            Text(
                                text = "Tap 'Accept & Send UC' on any request below to auto-copy Player ID, accept the request, and open UniPin BGMI (official India UC store).",
                                style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SmallActionButton("Open UniPin BGMI", BrandOrange, Color.White) {
                                    onOpenUrl("https://www.unipin.com/in/bgmi")
                                }
                                SmallActionButton("BGMI Official", Surface800, Color.White) {
                                    onOpenUrl("https://www.battlegroundsmobileindia.com")
                                }
                            }
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterToggleChip(
                            label = "Pending Only ($pendingTotal)",
                            selected = payPendingOnly,
                            onClick = { payPendingOnly = true }
                        )
                        FilterToggleChip(
                            label = "All History ($totalPayCount)",
                            selected = !payPendingOnly,
                            onClick = { payPendingOnly = false }
                        )
                    }
                }
                if (visibleProRequests.isEmpty() && visibleRewardRequests.isEmpty()) {
                    item {
                        EmptyAdminCard(
                            if (payPendingOnly) {
                                "All caught up! No pending PRO or UC requests."
                            } else {
                                "No pending PRO or UC requests."
                            }
                        )
                    }
                }
                items(visibleProRequests, key = { "pro_${it.id}" }) { pr ->
                    Surface(
                        color = Surface850,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Amber400.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "₹${pr.amountINR} ${pr.tier} • ${pr.ign}",
                                        style = MaterialTheme.typography.titleSmall.copy(color = Color.White)
                                    )
                                    Text(
                                        "UTR: ${pr.utr} • ${pr.status}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = Amber300)
                                    )
                                    if (pr.receiptVerified) {
                                        Text(
                                            "Receipt Checked ✓ (Unique Screenshot & ₹${pr.amountINR})",
                                            style = MaterialTheme.typography.labelSmall.copy(color = Emerald400)
                                        )
                                    }
                                }
                                SmallActionButton("Copy UTR", Surface800, Color.White) {
                                    onCopy(pr.utr, "UTR Number")
                                }
                            }
                            if (pr.status == "PENDING") {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SmallActionButton("Approve ${pr.tier}", Emerald600, Color.White) {
                                        onHandlePro(pr.id, "APPROVE")
                                    }
                                    SmallActionButton("Reject", Red600.copy(alpha = 0.22f), Red400) {
                                        onHandlePro(pr.id, "REJECT")
                                    }
                                }
                            }
                        }
                    }
                }
                items(visibleRewardRequests, key = { "rew_${it.id}" }) { req ->
                    Surface(
                        color = Surface850,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Zinc800),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${req.ucAmount} UC • ${req.ign}",
                                        style = MaterialTheme.typography.titleSmall.copy(color = Color.White)
                                    )
                                    Text(
                                        "ID: ${req.playerId} • ${req.status}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                                    )
                                }
                                SmallActionButton("Copy ID", Surface800, Color.White) {
                                    onCopy(req.playerId, "BGMI Player ID")
                                }
                            }
                            if (req.status == "PENDING") {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    SmallActionButton("Accept & Send UC", BrandOrange, Color.White) {
                                        onCopy(req.playerId, "BGMI Player ID")
                                        onHandleReward(req.id, "APPROVE")
                                        onOpenUrl("https://www.unipin.com/in/bgmi")
                                    }
                                    SmallActionButton("Sent", Emerald600, Color.White) {
                                        onHandleReward(req.id, "APPROVE")
                                    }
                                    SmallActionButton("Refund", Red600.copy(alpha = 0.22f), Red400) {
                                        onHandleReward(req.id, "REJECT")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "hackers" -> {
                item {
                    Surface(
                        color = Red950.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Red500.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Banned IDs: ${db.bannedPlayerIds.joinToString(", ").ifBlank { "None" }}",
                            style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFFFECACA)),
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                if (db.hackerReports.isEmpty()) {
                    item { EmptyAdminCard("No hacker reports submitted.") }
                } else {
                    items(db.hackerReports, key = { it.id }) { rep ->
                        Surface(
                            color = Surface850,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Zinc800),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${rep.suspectIgn} (${rep.status})",
                                        style = MaterialTheme.typography.titleSmall.copy(color = Color.White)
                                    )
                                    Text(
                                        "ID: ${rep.suspectPlayerId} • ${rep.reason}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                                    )
                                }
                                if (rep.status == "OPEN") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        SmallActionButton("Ban", Red600, Color.White) {
                                            onBanFromReport(rep.id, rep.suspectPlayerId)
                                        }
                                        SmallActionButton("Dismiss", Surface800, Zinc300) {
                                            onDismissReport(rep.id)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "users" -> {
                val query = debouncedUserQuery.trim()
                val filteredUsers = if (query.isBlank()) {
                    db.users
                } else {
                    db.users.filter { u ->
                        u.ign.contains(query, ignoreCase = true) ||
                            u.playerId.contains(query, ignoreCase = true)
                    }
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = userSearchQuery,
                            onValueChange = { userSearchQuery = it },
                            label = { Text("Search by BGMI IGN or Player ID") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "Search players",
                                    tint = Zinc400
                                )
                            },
                            trailingIcon = {
                                if (userSearchQuery.isNotBlank()) {
                                    IconButton(onClick = { userSearchQuery = "" }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Clear search",
                                            tint = Zinc400
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            colors = clutchTextFieldColors(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_user_search_input")
                        )
                        Text(
                            text = "Showing ${filteredUsers.size} of ${db.users.size} players",
                            style = MaterialTheme.typography.labelSmall.copy(color = Zinc400)
                        )
                    }
                }
                if (filteredUsers.isEmpty()) {
                    item {
                        EmptyAdminCard("No player matching \"$query\".")
                    }
                }
                items(filteredUsers, key = { it.id }) { user ->
                    Surface(
                        color = Surface850,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Zinc800),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = user.ign,
                                    style = MaterialTheme.typography.titleSmall.copy(color = Color.White)
                                )
                                if (user.proExpired) {
                                    Text(
                                        text = "[PRO EXPIRED]",
                                        style = MaterialTheme.typography.labelSmall.copy(color = Red400)
                                    )
                                } else if (user.isPro) {
                                    val daysLabel = user.proDaysLeft?.let { "${it}d left" } ?: "ACTIVE"
                                    Text(
                                        text = "[PRO • $daysLabel]",
                                        style = MaterialTheme.typography.labelSmall.copy(color = Amber300)
                                    )
                                }
                                if (user.isBanned) {
                                    Text(
                                        text = "[BANNED]",
                                        style = MaterialTheme.typography.labelSmall.copy(color = Red400)
                                    )
                                }
                            }
                            Text(
                                text = "ID: ${user.playerId.ifBlank { "-" }} • ${user.coins} Coins • ${user.wins} Wins",
                                style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SmallActionButton("+100", Emerald600.copy(alpha = 0.22f), Emerald400) {
                                    onAdjustUser(user.id, 100, 0, false, false)
                                }
                                SmallActionButton("+1 Win", BrandOrangeDim, BrandOrange) {
                                    onAdjustUser(user.id, 0, 1, false, false)
                                }
                                if (user.proExpired) {
                                    SmallActionButton("Renew 30d", Emerald600, Color.White) {
                                        onRenewPro(user.id)
                                    }
                                }
                                SmallActionButton(
                                    if (user.isPro || user.proExpired) "UnPRO" else "PRO 30d",
                                    Amber400.copy(alpha = 0.2f),
                                    Amber300
                                ) {
                                    onAdjustUser(user.id, 0, 0, true, false)
                                }
                                if (user.id != db.currentUserId) {
                                    SmallActionButton(
                                        if (user.isBanned) "Unban" else "Ban",
                                        Red600.copy(alpha = 0.25f),
                                        Red400
                                    ) {
                                        onAdjustUser(user.id, 0, 0, false, true)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminMatchRow(
    match: MatchItem,
    db: ClutchDb,
    onUpdate: (matchId: String, status: String, roomId: String, roomPass: String) -> Unit,
    onDelete: (matchId: String) -> Unit,
    onVerifySplit: (matchId: String, captainUserId: String, totalCoins: Int, mvpIgn: String?, mvpSharePercent: Int) -> Unit,
    onBanTeamUser: (userId: String) -> Unit,
    onBanColludingPair: (userIdA: String, userIdB: String) -> Unit,
    adminAiCheckingKey: String?,
    adminAiResults: Map<String, AiVerificationResult>,
    onAiCheckProof: (matchId: String, userId: String, screenshot: String, rank: String, kills: String, mode: String) -> Unit,
    onCopy: (text: String, label: String) -> Unit,
    onShareText: (text: String) -> Unit
) {
    var status by remember(match.status) { mutableStateOf(match.status) }
    var roomId by remember(match.roomId) { mutableStateOf(match.roomId) }
    var roomPass by remember(match.roomPass) { mutableStateOf(match.roomPass) }
    var showTeams by remember { mutableStateOf(false) }
    var confirmBanTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    var confirmPairBanTarget by remember { mutableStateOf<CollusionPairAlert?>(null) }
    var confirmFlaggedVerify by remember { mutableStateOf<Triple<String, String, List<String>>?>(null) }
    var verifySplitTarget by remember { mutableStateOf<Pair<String, String>?>(null) }

    confirmBanTarget?.let { (banUid, banName) ->
        AlertDialog(
            onDismissRequest = { confirmBanTarget = null },
            containerColor = Surface850,
            title = {
                Text(
                    "Ban $banName?",
                    style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                )
            },
            text = {
                Text(
                    "This permanently blocks $banName from joining ClutchZone matches or redeeming UC for teaming/cheating.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Zinc300)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmBanTarget = null
                        onBanTeamUser(banUid)
                    }
                ) {
                    Text("BAN TEAM", style = MaterialTheme.typography.labelLarge.copy(color = Red400))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmBanTarget = null }) {
                    Text("Cancel", style = MaterialTheme.typography.labelLarge.copy(color = Zinc400))
                }
            }
        )
    }

    confirmPairBanTarget?.let { pair ->
        AlertDialog(
            onDismissRequest = { confirmPairBanTarget = null },
            containerColor = Surface850,
            title = {
                Text(
                    "Ban Both Colluding Squads?",
                    style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                )
            },
            text = {
                Text(
                    "Ban ${pair.labelA} AND ${pair.labelB} for 8-player teaming/collusion (${pair.reason})?",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Zinc300)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmPairBanTarget = null
                        onBanColludingPair(pair.uidA, pair.uidB)
                    }
                ) {
                    Text("BAN BOTH", style = MaterialTheme.typography.labelLarge.copy(color = Red400))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmPairBanTarget = null }) {
                    Text("Cancel", style = MaterialTheme.typography.labelLarge.copy(color = Zinc400))
                }
            }
        )
    }

    confirmFlaggedVerify?.let { (verifyUid, teamLabel, alerts) ->
        AlertDialog(
            onDismissRequest = { confirmFlaggedVerify = null },
            containerColor = Surface850,
            title = {
                Text(
                    "Verify Flagged Team ($teamLabel)?",
                    style = MaterialTheme.typography.titleMedium.copy(color = Amber300)
                )
            },
            text = {
                Text(
                    "Anti-Teaming alerts found:\n• ${alerts.joinToString("\n• ")}\n\nConfirm only if you verified no teaming occurred.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Zinc300)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmFlaggedVerify = null
                        verifySplitTarget = verifyUid to teamLabel
                    }
                ) {
                    Text("VERIFY ANYWAY", style = MaterialTheme.typography.labelLarge.copy(color = BrandOrange))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmFlaggedVerify = null }) {
                    Text("Cancel", style = MaterialTheme.typography.labelLarge.copy(color = Zinc400))
                }
            }
        )
    }

    verifySplitTarget?.let { (captainUid, teamLabel) ->
        val team = match.joinedTeams[captainUid]
        val captain = db.users.find { it.id == captainUid }
        val roster = remember(captainUid, match.id, db.users) {
            team?.players
                ?.map { it.trim() }
                ?.filter { it.isNotBlank() }
                .orEmpty()
                .ifEmpty { listOf(captain?.ign?.ifBlank { teamLabel } ?: teamLabel) }
        }
        var budgetText by remember(captainUid, match.id) { mutableStateOf("60") }
        var selectedMvp by remember(captainUid, match.id) {
            mutableStateOf<String?>(if (roster.size > 1) roster.firstOrNull() else null)
        }
        var mvpSharePct by remember(captainUid, match.id) { mutableStateOf(40) }

        val parsedBudget = (budgetText.toIntOrNull() ?: 0).coerceIn(0, 5000)
        val plan = remember(parsedBudget, selectedMvp, mvpSharePct, captainUid, match.id, db.users, db.economy, db.ucPacks) {
            SquadPrizeHelper.buildSquadSplit(
                match = match,
                captainUserId = captainUid,
                allUsers = db.users,
                economy = db.economy,
                ucPacks = db.ucPacks,
                totalCoins = parsedBudget,
                mvpIgn = selectedMvp,
                mvpSharePercent = mvpSharePct
            )
        }

        AlertDialog(
            onDismissRequest = { verifySplitTarget = null },
            containerColor = Surface850,
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "Verify & Split Prize ($teamLabel)",
                        style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                    )
                    Text(
                        "Total budget sab ${plan.members.size} players mein split hoga (no 4× loss)",
                        style = MaterialTheme.typography.bodySmall.copy(color = Zinc400, fontSize = 11.sp)
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = budgetText,
                        onValueChange = { budgetText = it.filter(Char::isDigit) },
                        label = { Text("Total Squad Coin Budget") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = clutchTextFieldColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(40, 60, 80, 100, 150).forEach { preset ->
                            SmallActionButton(
                                text = "$preset Coins",
                                bg = if (parsedBudget == preset) BrandOrange else Surface950,
                                fg = if (parsedBudget == preset) Color.White else Zinc300
                            ) {
                                budgetText = preset.toString()
                            }
                        }
                    }

                    if (roster.size > 1) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "PICK MVP (MOST KILLS • EXTRA PRIZE)",
                                style = MaterialTheme.typography.labelSmall.copy(color = Amber300)
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                roster.forEach { ign ->
                                    val isSel = selectedMvp != null &&
                                        AntiCheatHelper.normalizeIgn(selectedMvp!!) == AntiCheatHelper.normalizeIgn(ign)
                                    SmallActionButton(
                                        text = ign,
                                        bg = if (isSel) BrandOrange else Surface950,
                                        fg = if (isSel) Color.White else Zinc300
                                    ) {
                                        selectedMvp = ign
                                    }
                                }
                                SmallActionButton(
                                    text = "Equal",
                                    bg = if (selectedMvp == null) Emerald600 else Surface950,
                                    fg = if (selectedMvp == null) Color.White else Zinc300
                                ) {
                                    selectedMvp = null
                                }
                            }
                        }

                        if (selectedMvp != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "MVP Share:",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Zinc400)
                                )
                                listOf(35, 40, 50).forEach { pct ->
                                    SmallActionButton(
                                        text = "$pct%",
                                        bg = if (mvpSharePct == pct) Amber400 else Surface950,
                                        fg = if (mvpSharePct == pct) Surface950 else Zinc300
                                    ) {
                                        mvpSharePct = pct
                                    }
                                }
                            }
                        }
                    }

                    Surface(
                        color = Surface950,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Zinc800),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            plan.members.forEach { m ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = buildString {
                                                append(m.ign)
                                                if (m.isMvp) append(" • MVP")
                                                else if (m.isCaptain) append(" • Cap")
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (m.isMvp) Amber300 else Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                        Text(
                                            text = if (m.userId != null) "ClutchZone ID ✓ (+1 Win)" else "Not on app → Captain",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = if (m.userId != null) Emerald400 else Zinc400,
                                                fontSize = 10.sp
                                            )
                                        )
                                    }
                                    Text(
                                        text = "+${m.coins} Coins",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = if (m.isMvp) Amber300 else BrandOrange,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    )
                                }
                            }
                        }
                    }

                    val profitColor = if (plan.isWithinProfitPool) Emerald400 else Amber300
                    Surface(
                        color = profitColor.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, profitColor.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (plan.isWithinProfitPool) {
                                "✓ Profit Safe: Total ${plan.totalCoins} Coins (~₹${plan.approxInrCost.roundToInt()}) inside ₹${plan.safeUserPoolInr} Pool • Your ${100 - db.economy.giveawaySharePercent}% profit safe!"
                            } else {
                                "⚠ Profit Alert: ${plan.totalCoins} Coins (~₹${plan.approxInrCost.roundToInt()}) > ₹${plan.safeUserPoolInr} Pool. Kam coins dein taaki nuksan na ho!"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(color = profitColor),
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        verifySplitTarget = null
                        onVerifySplit(match.id, captainUid, parsedBudget, selectedMvp, mvpSharePct)
                    }
                ) {
                    Text("PAY ALL & VERIFY", style = MaterialTheme.typography.labelLarge.copy(color = Emerald400))
                }
            },
            dismissButton = {
                TextButton(onClick = { verifySplitTarget = null }) {
                    Text("Cancel", style = MaterialTheme.typography.labelLarge.copy(color = Zinc400))
                }
            }
        )
    }

    Surface(
        color = Surface850,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Zinc800),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(match.title, style = MaterialTheme.typography.titleSmall.copy(color = Color.White))
                    Text(
                        "${match.filledSlots}/${match.maxSlots} Joined • ${match.prizeUC} UC",
                        style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Teams (${match.joinedUserIds.size})",
                        style = MaterialTheme.typography.labelSmall.copy(color = BrandOrange),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { showTeams = !showTeams }
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                    )
                    Text(
                        text = "Delete",
                        style = MaterialTheme.typography.labelSmall.copy(color = Red400),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onDelete(match.id) }
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                    )
                }
            }

            ChipRow(
                label = "Status",
                options = listOf("UPCOMING", "LIVE", "COMPLETED"),
                selected = status,
                onSelect = { status = it }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = roomId,
                    onValueChange = { roomId = it },
                    label = { Text("Room ID") },
                    singleLine = true,
                    colors = clutchTextFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = roomPass,
                    onValueChange = { roomPass = it },
                    label = { Text("Password") },
                    singleLine = true,
                    colors = clutchTextFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            if (showTeams && match.joinedUserIds.isNotEmpty()) {
                val colludingPairs = remember(match, db.hackerReports, db.matches) {
                    AntiCheatHelper.findColludingPairsInMatch(match, db)
                }
                Surface(
                    color = Surface950,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (colludingPairs.isNotEmpty()) {
                            Surface(
                                color = Red950.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Red500.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "COLLUSION RADAR (${colludingPairs.size} SUSPICIOUS PAIR${if (colludingPairs.size > 1) "S" else ""})",
                                        style = MaterialTheme.typography.labelSmall.copy(color = Red400)
                                    )
                                    colludingPairs.forEach { pair ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                                Text(
                                                    text = "${pair.labelA} ↔ ${pair.labelB}",
                                                    style = MaterialTheme.typography.labelSmall.copy(color = Color.White)
                                                )
                                                Text(
                                                    text = pair.reason,
                                                    style = MaterialTheme.typography.bodySmall.copy(color = Amber300, fontSize = 11.sp)
                                                )
                                            }
                                            SmallActionButton("Ban Both", Red600, Color.White) {
                                                confirmPairBanTarget = pair
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        match.joinedUserIds.forEachIndexed { slotIdx, uid ->
                            val u = db.users.find { it.id == uid }
                            val team = match.joinedTeams[uid]
                            val teamLabel = team?.teamName?.ifBlank { u?.ign } ?: (u?.ign ?: "Player")
                            val teamingAlerts = remember(match, uid, db.hackerReports, db.matches) {
                                AntiCheatHelper.computeTeamAlerts(match, uid, team, db)
                            }
                            Surface(
                                color = Surface900,
                                shape = RoundedCornerShape(10.dp),
                                border = if (teamingAlerts.isNotEmpty()) {
                                    BorderStroke(1.dp, Red500.copy(alpha = 0.5f))
                                } else {
                                    null
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Slot #${slotIdx + 1} • $teamLabel",
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                            val roster = team?.players?.filter { it.isNotBlank() }?.joinToString(" • ").orEmpty()
                                            if (roster.isNotBlank()) {
                                                Text(
                                                    text = "Squad: $roster",
                                                    style = MaterialTheme.typography.bodySmall.copy(color = Zinc400, fontSize = 11.sp)
                                                )
                                            }
                                            if (!team?.rank.isNullOrBlank() || !team?.kills.isNullOrBlank()) {
                                                Text(
                                                    text = "Claimed: Rank ${team?.rank?.ifBlank { "-" }} • ${team?.kills?.ifBlank { "0" }} Kills",
                                                    style = MaterialTheme.typography.labelSmall.copy(color = BrandOrange)
                                                )
                                            }
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            if (team?.verified == true) {
                                                Text(
                                                    "VERIFIED ✓",
                                                    style = MaterialTheme.typography.labelSmall.copy(color = Emerald400)
                                                )
                                            } else {
                                                SmallActionButton("Verify", BrandOrange, Color.White) {
                                                    val verifyWarnings = buildList {
                                                        if (team?.screenshot.isNullOrBlank()) {
                                                            add("No match result screenshot uploaded yet.")
                                                        }
                                                        addAll(teamingAlerts)
                                                    }
                                                    if (verifyWarnings.isNotEmpty()) {
                                                        confirmFlaggedVerify = Triple(uid, teamLabel, verifyWarnings)
                                                    } else {
                                                        verifySplitTarget = uid to teamLabel
                                                    }
                                                }
                                            }
                                            if (u?.isBanned == true) {
                                                Text(
                                                    "BANNED",
                                                    style = MaterialTheme.typography.labelSmall.copy(color = Red400)
                                                )
                                            } else if (uid != db.currentUserId) {
                                                SmallActionButton("Ban", Red600.copy(alpha = 0.25f), Red400) {
                                                    confirmBanTarget = uid to teamLabel
                                                }
                                            }
                                        }
                                    }
                                    if (teamingAlerts.isNotEmpty()) {
                                        Surface(
                                            color = Red950.copy(alpha = 0.45f),
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, Red500.copy(alpha = 0.45f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(8.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                teamingAlerts.forEach { alertMsg ->
                                                    Text(
                                                        text = "⚠ $alertMsg",
                                                        style = MaterialTheme.typography.labelSmall.copy(color = Amber300)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    val bmp = remember(team?.screenshot) {
                                        ImageUtils.decodeDataUrlBitmap(team?.screenshot)
                                    }
                                    if (bmp != null) {
                                        Image(
                                            bitmap = bmp.asImageBitmap(),
                                            contentDescription = "Result proof screenshot",
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(120.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                        )
                                        val aiKey = "${match.id}_$uid"
                                        val aiResult = adminAiResults[aiKey]
                                        val isChecking = adminAiCheckingKey == aiKey
                                        SmallActionButton(
                                            text = if (isChecking) "Scanning..." else "Scan Proof",
                                            bg = Surface800,
                                            fg = BrandOrange
                                        ) {
                                            if (!isChecking) {
                                                onAiCheckProof(
                                                    match.id,
                                                    uid,
                                                    team?.screenshot.orEmpty(),
                                                    team?.rank.orEmpty(),
                                                    team?.kills.orEmpty(),
                                                    match.mode
                                                )
                                            }
                                        }
                                        if (aiResult != null) {
                                            val accent = when (aiResult.verdict) {
                                                AiVerdict.MATCH_VERIFIED -> Emerald400
                                                AiVerdict.MISMATCH, AiVerdict.SUSPICIOUS -> Amber400
                                                AiVerdict.NOT_BGMI_RESULT, AiVerdict.ERROR -> Red400
                                            }
                                            Surface(
                                                color = accent.copy(alpha = 0.12f),
                                                shape = RoundedCornerShape(8.dp),
                                                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(8.dp),
                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    Text(
                                                        text = "${aiResult.statusLabel} • Rank ${aiResult.detectedRank} • ${aiResult.detectedKills} Kills • ${aiResult.esportsPoints} Pts",
                                                        style = MaterialTheme.typography.labelSmall.copy(color = accent)
                                                    )
                                                    Text(
                                                        text = "IGN: ${aiResult.detectedIgn} • Type: ${aiResult.detectedMatchType} • Time: ${aiResult.detectedTimestamp}",
                                                        style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                                                    )
                                                    if (aiResult.detectedTeammates != "UNKNOWN" && aiResult.detectedTeammates.isNotBlank()) {
                                                        Text(
                                                            text = "Squad on screen: ${aiResult.detectedTeammates}",
                                                            style = MaterialTheme.typography.bodySmall.copy(color = Zinc300)
                                                        )
                                                    }
                                                    if (!aiResult.ignMatches) {
                                                        Text(
                                                            text = "⚠ IGN mismatch! Check room slot list before approving.",
                                                            style = MaterialTheme.typography.labelSmall.copy(color = Red400)
                                                        )
                                                    }
                                                    if (aiResult.teamingRedFlag) {
                                                        Text(
                                                            text = "⚠ Possible squad teaming / roster mismatch! Inspect carefully.",
                                                            style = MaterialTheme.typography.labelSmall.copy(color = Red400)
                                                        )
                                                    }
                                                    if (aiResult.campingFlag) {
                                                        Text(
                                                            text = "⚠ High rank with ≤2 kills (camping) — verify esports points!",
                                                            style = MaterialTheme.typography.labelSmall.copy(color = Amber400)
                                                        )
                                                    }
                                                    Text(
                                                        text = aiResult.summary,
                                                        style = MaterialTheme.typography.bodySmall.copy(color = Zinc300)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState())
                ) {
                    SmallActionButton(
                        text = "Promote",
                        bg = Emerald600.copy(alpha = 0.25f),
                        fg = Emerald400
                    ) {
                        val slotsLeft = (match.maxSlots - match.filledSlots).coerceAtLeast(0)
                        val downloadUrl = db.economy.updateUrl.trim()
                            .takeIf { it.startsWith("https://", ignoreCase = true) }
                            ?: "https://ychannel7111-coder.github.io/clutchzone/"
                        onShareText(
                            "🔥 *${match.title}* (${match.mode} • ${match.map})\n🏆 Prize Pool: *${match.prizeUC} UC*\n⏰ Time: *${match.dateTime}*\n🎯 Slots Left: *$slotsLeft*\n\n📲 Install *CLUTCHZONE* & join FREE:\n$downloadUrl"
                        )
                    }
                    if (match.joinedUserIds.isNotEmpty()) {
                        SmallActionButton(
                            text = "Copy Roster (${match.joinedUserIds.size})",
                            bg = Surface800,
                            fg = Zinc300
                        ) {
                            val rosterSummary = match.joinedUserIds.mapIndexed { idx, uid ->
                                val u = db.users.find { it.id == uid }
                                val team = match.joinedTeams[uid]
                                val label = team?.teamName?.ifBlank { u?.ign } ?: (u?.ign ?: "Player")
                                val players = team?.players?.filter { it.isNotBlank() }?.joinToString(", ")
                                    ?: u?.ign.orEmpty()
                                "Slot #${idx + 1} ($label): $players"
                            }.joinToString("\n")
                            onCopy(rosterSummary, "Lobby Roster")
                        }
                    }
                }
                Button(
                    onClick = { onUpdate(match.id, status, roomId, roomPass) },
                    colors = primaryBrandButtonColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("SAVE", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun ChipRow(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall.copy(color = Zinc400))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            options.forEach { opt ->
                val isSel = opt == selected
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSel) BrandOrange else Surface950)
                        .clickable { onSelect(opt) }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = opt,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isSel) Color.White else Zinc400
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun EconomyLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(color = Zinc300))
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
private fun EmptyAdminCard(message: String) {
    Surface(
        color = Surface850,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Zinc800),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium.copy(color = Zinc400),
            modifier = Modifier.padding(20.dp)
        )
    }
}

@Composable
private fun SmallActionButton(
    text: String,
    bg: Color,
    fg: Color,
    onClick: () -> Unit
) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(color = fg, fontSize = 10.5.sp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun FilterToggleChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) Emerald600.copy(alpha = 0.22f) else Surface950,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) Emerald400 else Zinc700
        ),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = if (selected) "✓ $label" else label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (selected) Emerald400 else Zinc400,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}
