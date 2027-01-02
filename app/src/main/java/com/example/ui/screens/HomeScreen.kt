package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import com.example.utils.BgmiLauncher
import com.example.utils.MatchTimeHelper
import kotlinx.coroutines.delay
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.EconomyConfig
import com.example.data.MatchItem
import com.example.data.UserProfile
import com.example.data.getTodayIST
import com.example.ui.components.ClutchSkeletonCard
import com.example.ui.components.CoinIcon
import com.example.ui.components.PulsingDot
import com.example.ui.components.StatusPill
import com.example.ui.components.compactButtonPadding
import com.example.ui.components.primaryBrandButtonColors
import com.example.ui.theme.Amber300
import com.example.ui.theme.Amber400
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDim
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Purple300
import com.example.ui.theme.Purple500
import com.example.ui.theme.Red400
import com.example.ui.theme.Red500
import com.example.ui.theme.Red950
import com.example.ui.theme.Surface800
import com.example.ui.theme.Surface850
import com.example.ui.theme.Surface900
import com.example.ui.theme.Surface950
import com.example.ui.theme.Zinc200
import com.example.ui.theme.Zinc300
import com.example.ui.theme.Zinc400
import com.example.ui.theme.Zinc500
import com.example.ui.theme.Zinc700
import com.example.ui.theme.Zinc800

@Composable
fun HomeScreen(
    matches: List<MatchItem>,
    currentUser: UserProfile,
    economy: EconomyConfig,
    isSelfBanned: Boolean,
    modeFilter: String,
    hasClaimedToday: Boolean,
    checkInStreak: Int = 0,
    proMembersCount: Int = 0,
    isLoading: Boolean = false,
    onModeFilterChange: (String) -> Unit,
    onDailyCheckIn: () -> Unit,
    onWatchAd: () -> Unit,
    onOpenRefer: () -> Unit,
    onOpenPro: () -> Unit,
    onToggleJoin: (MatchItem) -> Unit,
    onGoToMyMatches: () -> Unit,
    onOpenTools: () -> Unit,
    onOpenGuide: () -> Unit = {},
    onWatchLive: (MatchItem) -> Unit,
    onOpenPrizeBreakup: (MatchItem) -> Unit,
    onShareMatch: (MatchItem) -> Unit,
    onOpenUrl: (String) -> Unit = {},
    contentPadding: PaddingValues
) {
    val filters = listOf("All", "Solo", "Duo", "Squad", "TDM")
    val today = getTodayIST()
    val adsToday = if (economy.lastAdDate == today) economy.adsWatchedTodayBySelf else 0
    val liveMatchCount = matches.count { it.status.equals("LIVE", ignoreCase = true) }
    val activePrizePoolUc = matches
        .filter { !it.status.equals("COMPLETED", ignoreCase = true) }
        .sumOf { it.prizeUC }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface950)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            BrandOrange.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.82f, 40.dp.toPx()),
                        radius = size.width * 0.95f
                    ),
                    radius = size.width * 0.95f,
                    center = Offset(size.width * 0.82f, 40.dp.toPx())
                )
            }
    ) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (isSelfBanned) {
            item {
                Surface(
                    color = Red950.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Red500.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = "Banned alert",
                            tint = Red400,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Your BGMI ID is permanently banned by Fair Play Shield.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFFFECACA))
                        )
                    }
                }
            }
        }

        // Hero Banner with generated artwork & real live arena stats
        item {
            HeroBannerCard(
                isPro = currentUser.isPro,
                liveCount = liveMatchCount,
                prizePoolUc = activePrizePoolUc,
                userWins = currentUser.wins,
                onOpenPro = onOpenPro,
                onGoToMyMatches = onGoToMyMatches
            )
        }

        // Quick Launch BGMI & Pro Tools 2-col row
        item {
            val context = LocalContext.current
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickEarnCard(
                    title = "Play BGMI",
                    subtitle = "1-Tap Launch",
                    accent = BrandOrange,
                    icon = Icons.Rounded.SportsEsports,
                    onClick = { BgmiLauncher.openBgmi(context) },
                    testTag = "home_launch_bgmi_card",
                    modifier = Modifier.weight(1f)
                )
                QuickEarnCard(
                    title = if (currentUser.isPro) "VIP Pro Hub" else "Pro Tools",
                    subtitle = "Sensi & Claw",
                    accent = if (currentUser.isPro) Amber400 else Emerald400,
                    icon = Icons.Rounded.Tune,
                    onClick = onOpenTools,
                    testTag = "home_open_tools_card",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // New Player Guide & 6-Language Switcher Card
        item {
            Surface(
                color = Surface850,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Amber400.copy(alpha = 0.42f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenGuide)
                    .testTag("home_open_guide_card")
            ) {
                Row(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                listOf(Amber400.copy(alpha = 0.12f), Surface850, Surface900)
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(Amber400.copy(alpha = 0.18f), RoundedCornerShape(12.dp))
                            .border(1.dp, Amber400.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = "New Player Guide & Languages",
                            tint = Amber300,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            text = "New Player Guide & Benefits",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("EN", "हि", "मर", "ಕ", "తె", "த").forEach { code ->
                                Box(
                                    modifier = Modifier
                                        .background(Surface950.copy(alpha = 0.85f), RoundedCornerShape(5.dp))
                                        .border(1.dp, Amber400.copy(alpha = 0.25f), RoundedCornerShape(5.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = code,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Amber300,
                                            fontSize = 9.5.sp
                                        ),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Amber300
                    )
                }
            }
        }

        // Daily Check-In Bonus Card
        item {
            val accentColor = if (hasClaimedToday) Emerald400 else BrandOrange
            Surface(
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (hasClaimedToday) Emerald400.copy(alpha = 0.28f) else BrandOrange.copy(alpha = 0.48f)
                ),
                color = Surface850,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                if (hasClaimedToday) {
                                    listOf(Surface850, Surface900)
                                } else {
                                    listOf(BrandOrangeDim.copy(alpha = 0.22f), Surface850, Surface800)
                                }
                            )
                        )
                        .padding(15.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(accentColor.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
                                .border(1.dp, accentColor.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            CoinIcon(modifier = Modifier.size(22.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (checkInStreak > 0) "Daily Check-in • 🔥${checkInStreak}d" else "Daily Check-in",
                                    style = MaterialTheme.typography.titleMedium.copy(color = Color.White),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f).padding(end = 6.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .background(accentColor.copy(alpha = 0.16f), RoundedCornerShape(50))
                                        .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(50))
                                        .padding(horizontal = 9.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = if (hasClaimedToday) "DONE ✓" else "+50 COINS",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = accentColor,
                                            fontSize = 9.5.sp
                                        ),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = if (hasClaimedToday) {
                                    "Watch 1 quick video ad for +25 bonus coins ($adsToday/${economy.maxAdsPerDay})"
                                } else {
                                    "Free +50 coins daily • Streak bonus"
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(color = Zinc400),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    val canWatchBonusAd = adsToday < economy.maxAdsPerDay
                    Button(
                        onClick = if (hasClaimedToday) onWatchAd else onDailyCheckIn,
                        enabled = if (hasClaimedToday) canWatchBonusAd else true,
                        colors = if (hasClaimedToday && canWatchBonusAd) {
                            ButtonDefaults.buttonColors(
                                containerColor = Amber400,
                                contentColor = Surface950
                            )
                        } else {
                            primaryBrandButtonColors()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("daily_checkin_button")
                    ) {
                        when {
                            hasClaimedToday && canWatchBonusAd -> {
                                Icon(
                                    imageVector = Icons.Outlined.Tv,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("WATCH AD → +25 BONUS COINS", style = MaterialTheme.typography.labelLarge)
                            }
                            hasClaimedToday -> {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("ALL DAILY BONUSES CLAIMED", style = MaterialTheme.typography.labelLarge)
                            }
                            else -> {
                                Text("CLAIM +50 COINS", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }

        // Watch Ad & Refer Squad 2-col row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickEarnCard(
                    title = "Watch Ad",
                    subtitle = "+25 Coins ($adsToday/${economy.maxAdsPerDay})",
                    accent = BrandOrange,
                    icon = Icons.Outlined.Tv,
                    onClick = onWatchAd,
                    testTag = "watch_ad_card",
                    modifier = Modifier.weight(1f)
                )
                QuickEarnCard(
                    title = "Refer Squad",
                    subtitle = "+100 / Friend",
                    accent = Emerald400,
                    icon = Icons.Rounded.Share,
                    onClick = onOpenRefer,
                    testTag = "refer_squad_card",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (!currentUser.isElite) {
            item {
                val isUpsellElite = currentUser.isPro && !currentUser.isElite
                val cardBorder = if (isUpsellElite) Amber400.copy(alpha = 0.65f) else Purple500.copy(alpha = 0.55f)
                val cardTint = if (isUpsellElite) Amber400.copy(alpha = 0.14f) else Purple500.copy(alpha = 0.16f)
                val badgeBg = if (isUpsellElite) Amber400 else Purple500
                val badgeFg = if (isUpsellElite) Color.Black else Color.White
                val safeElite = economy.elitePriceINR.coerceAtLeast(economy.proPriceINR)
                Surface(
                    color = Surface850,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.2.dp, cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenPro)
                        .testTag("home_pro_banner_card")
                ) {
                    Column(
                        modifier = Modifier
                            .background(Brush.horizontalGradient(listOf(cardTint, Surface850, Surface900)))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(cardTint, RoundedCornerShape(12.dp))
                                    .border(1.dp, cardBorder, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.WorkspacePremium,
                                    contentDescription = "Upgrade Membership",
                                    tint = if (isUpsellElite) Amber300 else Purple300,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isUpsellElite) "UPGRADE TO ELITE PASS" else "PRO & ELITE CLAN PASS",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                                Text(
                                    text = if (proMembersCount > 0) {
                                        "$proMembersCount VIP players active • Unlock now"
                                    } else {
                                        "Zero Ads • Priority Slots • Gold Champion Seal"
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(color = Zinc300),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                color = badgeBg,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = if (isUpsellElite) "₹$safeElite" else "₹${economy.proPriceINR}+",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = badgeFg,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("No Ads", "Pro Sensi", "Gold Poster", "VIP Lobbies").forEach { perk ->
                                Box(
                                    modifier = Modifier
                                        .background(Surface950.copy(alpha = 0.78f), RoundedCornerShape(6.dp))
                                        .border(1.dp, Zinc800, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 7.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = perk,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (isUpsellElite) Amber300 else Purple300,
                                            fontSize = 9.sp
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Admin-controlled Home Sponsor / Partner Banner
        val activeSponsorUrl = economy.homeSponsorUrl.trim()
            .takeIf { com.example.utils.AppUpdateHelper.isValidHttpsUrl(it) }
            ?: economy.partnerOfferUrl.trim().takeIf { com.example.utils.AppUpdateHelper.isValidHttpsUrl(it) }
        if (activeSponsorUrl != null) {
            val activeSponsorTitle = economy.homeSponsorTitle.ifBlank {
                economy.partnerOfferTitle.ifBlank { "Featured Arena Sponsor" }
            }
            val activeSponsorSub = economy.homeSponsorSubtitle.ifBlank {
                "Sponsored partner • Tap to explore offer"
            }
            item {
                Surface(
                    color = Surface850,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Emerald400.copy(alpha = 0.38f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOpenUrl(activeSponsorUrl) }
                        .testTag("home_sponsor_card")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = Emerald500.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "SPONSOR",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Emerald400,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activeSponsorTitle,
                                style = MaterialTheme.typography.titleSmall.copy(color = Color.White),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = activeSponsorSub,
                                style = MaterialTheme.typography.bodySmall.copy(color = Zinc400, fontSize = 10.5.sp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Open sponsor",
                            tint = Emerald400
                        )
                    }
                }
            }
        }

        // Fixed Daily Scrim Schedule Strip (Habit Builder)
        if (economy.dailyScrimSchedule.isNotBlank()) {
            item {
                Surface(
                    color = Surface900,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.32f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AccessTime,
                            contentDescription = null,
                            tint = BrandOrange,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = economy.dailyScrimSchedule,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = Zinc200,
                                fontWeight = FontWeight.SemiBold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Upcoming Matches Header + Mode Filter Pills
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(5.dp)
                                .height(20.dp)
                                .background(
                                    Brush.verticalGradient(listOf(BrandOrange, Amber400)),
                                    RoundedCornerShape(4.dp)
                                )
                        )
                        Text(
                            text = "UPCOMING MATCHES",
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = Color.White,
                                letterSpacing = 0.8.sp
                            )
                        )
                    }
                    Surface(
                        color = Surface850,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Zinc800)
                    ) {
                        Text(
                            text = "${matches.size} OPEN",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = BrandOrange,
                                fontSize = 9.5.sp
                            ),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }

                Surface(
                    color = Surface850,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Zinc800),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .horizontalScroll(rememberScrollState())
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        filters.forEach { tab ->
                            val selected = modeFilter == tab
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (selected) {
                                            Brush.horizontalGradient(listOf(BrandOrange, Color(0xFFFF7A2F)))
                                        } else {
                                            Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                        }
                                    )
                                    .clickable { onModeFilterChange(tab) }
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                                    .testTag("mode_filter_${tab.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tab,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = if (selected) Color.White else Zinc400,
                                        fontSize = 12.sp
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        if (matches.isEmpty()) {
            if (isLoading) {
                items(2) {
                    ClutchSkeletonCard()
                }
            } else {
                item {
                    Surface(
                        color = Surface850,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, Zinc800),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No matches found for this mode yet.",
                            style = MaterialTheme.typography.bodyLarge.copy(color = Zinc400),
                            modifier = Modifier.padding(32.dp)
                        )
                    }
                }
            }
        } else {
            items(matches, key = { it.id }) { match ->
                MatchCard(
                    match = match,
                    isJoined = match.joinedUserIds.contains(currentUser.id),
                    needsCoinsForEntry = !match.joinedUserIds.contains(currentUser.id) &&
                        match.entryCost > 0 &&
                        currentUser.coins < match.entryCost,
                    onWatchAdToEarn = onWatchAd,
                    onOpenPrizeBreakup = { onOpenPrizeBreakup(match) },
                    onWatchLive = { onWatchLive(match) },
                    onShareMatch = { onShareMatch(match) },
                    onToggleJoin = { onToggleJoin(match) }
                )
            }
        }
    }
    }
}

@Composable
private fun HeroBannerCard(
    isPro: Boolean,
    liveCount: Int,
    prizePoolUc: Int,
    userWins: Int,
    onOpenPro: () -> Unit,
    onGoToMyMatches: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_gamer_hero_bg_1798568236840)
    } else null

    Surface(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.2.dp, BrandOrange.copy(alpha = 0.52f)),
        shadowElevation = 14.dp,
        color = Surface850,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            AsyncImage(
                model = R.drawable.img_gamer_hero_bg_1798568236840,
                contentDescription = "Gamer playing mobile game banner",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            // Readability vignette + tactical esports HUD brackets
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Surface950.copy(alpha = 0.90f),
                                Surface950.copy(alpha = 0.52f),
                                Color.Transparent
                            )
                        )
                    )
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Surface950.copy(alpha = 0.25f),
                                Color.Transparent,
                                Surface950.copy(alpha = 0.72f)
                            )
                        )
                    )
                    .drawBehind {
                        val len = 16.dp.toPx()
                        val pad = 10.dp.toPx()
                        val sw = 1.6.dp.toPx()
                        val hud = BrandOrange.copy(alpha = 0.6f)
                        drawLine(hud, Offset(pad, pad), Offset(pad + len, pad), sw)
                        drawLine(hud, Offset(pad, pad), Offset(pad, pad + len), sw)
                        drawLine(hud, Offset(size.width - pad, pad), Offset(size.width - pad - len, pad), sw)
                        drawLine(hud, Offset(size.width - pad, pad), Offset(size.width - pad, pad + len), sw)
                    }
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Surface950.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PulsingDot(BrandOrange, 6.dp)
                            Text(
                                text = "ZERO DEPOSIT • FAIR PLAY",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = BrandOrange,
                                    fontSize = 9.5.sp,
                                    letterSpacing = 0.6.sp
                                ),
                                maxLines = 1
                            )
                        }
                    }

                    if (!isPro) {
                        Surface(
                            color = Amber400.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, Amber400.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onOpenPro)
                                .testTag("hero_go_pro_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.WorkspacePremium,
                                    contentDescription = "Go PRO",
                                    tint = Amber300,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "GO PRO",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Amber300,
                                        fontSize = 9.5.sp
                                    )
                                )
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = "PLAY FREE.",
                        style = MaterialTheme.typography.displayMedium.copy(
                            color = Color.White,
                            fontSize = 28.sp,
                            lineHeight = 30.sp,
                            letterSpacing = 0.8.sp
                        )
                    )
                    Text(
                        text = "CLUTCH THE UC.",
                        style = MaterialTheme.typography.displayMedium.copy(
                            color = BrandOrange,
                            fontSize = 28.sp,
                            lineHeight = 30.sp,
                            letterSpacing = 0.8.sp
                        )
                    )
                }

                Text(
                    text = "Daily BGMI scrims with UC giveaways. Join with virtual coins, no deposits ever.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Zinc200),
                    modifier = Modifier.fillMaxWidth(0.82f)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.horizontalGradient(listOf(BrandOrange, Color(0xFFFF7A2F)))
                            )
                            .border(1.dp, Color(0xFFFFB285).copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            .clickable(onClick = onGoToMyMatches)
                            .height(48.dp)
                            .padding(horizontal = 18.dp)
                            .testTag("hero_my_matches_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "MY MATCHES",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = Color.White,
                                    letterSpacing = 0.8.sp
                                )
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Live Esports Stats Ribbon (Real DB values only)
                Surface(
                    color = Surface950.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Zinc800.copy(alpha = 0.9f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HeroStatCell(
                            label = "LIVE NOW",
                            value = "$liveCount Match${if (liveCount == 1) "" else "es"}",
                            valueColor = if (liveCount > 0) Emerald400 else Zinc200
                        )
                        Box(modifier = Modifier.width(1.dp).height(24.dp).background(Zinc800))
                        HeroStatCell(
                            label = "PRIZE POOL",
                            value = "$prizePoolUc UC",
                            valueColor = Amber300
                        )
                        Box(modifier = Modifier.width(1.dp).height(24.dp).background(Zinc800))
                        HeroStatCell(
                            label = "YOUR WINS",
                            value = "$userWins",
                            valueColor = BrandOrange
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroStatCell(
    label: String,
    value: String,
    valueColor: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                color = valueColor,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            ),
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = Zinc400,
                fontSize = 8.5.sp,
                letterSpacing = 0.6.sp
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun QuickEarnCard(
    title: String,
    subtitle: String,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Surface850,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.30f)),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(accent.copy(alpha = 0.12f), Surface850, Surface900)
                    )
                )
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(accent.copy(alpha = 0.18f), RoundedCornerShape(10.dp))
                    .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(19.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(color = Color.White),
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(color = Zinc300, fontSize = 10.5.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MatchCard(
    match: MatchItem,
    isJoined: Boolean,
    needsCoinsForEntry: Boolean,
    onWatchAdToEarn: () -> Unit,
    onOpenPrizeBreakup: () -> Unit,
    onWatchLive: () -> Unit,
    onShareMatch: () -> Unit,
    onToggleJoin: () -> Unit
) {
    val isLive = match.status.equals("LIVE", ignoreCase = true)
    val slotsLeft = (match.maxSlots - match.filledSlots).coerceAtLeast(0)
    val progress = (match.filledSlots.toFloat() / match.maxSlots.coerceAtLeast(1)).coerceIn(0.04f, 1f)

    Surface(
        color = Surface850,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = if (isLive) 1.5.dp else 1.dp,
            color = if (isLive) BrandOrange.copy(alpha = 0.55f) else Zinc800
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("match_card_${match.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top badges + prize pool button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val isTdm = match.mode.equals("TDM", ignoreCase = true)
                    StatusPill(
                        text = match.mode,
                        bg = if (isTdm) Purple500.copy(alpha = 0.16f) else Surface800,
                        border = if (isTdm) Purple500.copy(alpha = 0.45f) else Zinc700,
                        textColor = if (isTdm) Purple300 else Zinc200
                    )
                    if (isLive) {
                        Surface(
                            color = Red500.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, Red500.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                PulsingDot(Red500, 6.dp)
                                Text(
                                    text = "LIVE",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Red400)
                                )
                            }
                        }
                    }
                }

                Surface(
                    color = BrandOrangeDim,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenPrizeBreakup)
                        .testTag("match_prize_button_${match.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "Prize pool",
                            tint = BrandOrange,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${match.prizeUC} UC",
                            style = MaterialTheme.typography.labelLarge.copy(color = BrandOrange)
                        )
                        Text(
                            text = "| ${match.winnersLabel}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color(0xFFFDBA74),
                                fontSize = 10.sp
                            ),
                            maxLines = 1
                        )
                    }
                }
            }

            // Title & meta
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = match.title,
                    style = MaterialTheme.typography.titleLarge.copy(color = Color.White),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val targetStartMillis = remember(match.dateTime, match.status) {
                    if (!isLive && match.status.equals("UPCOMING", ignoreCase = true)) {
                        MatchTimeHelper.parseMatchStartMillis(match.dateTime)
                    } else null
                }
                var nowMs by remember(targetStartMillis) { mutableLongStateOf(System.currentTimeMillis()) }
                LaunchedEffect(targetStartMillis) {
                    if (targetStartMillis != null) {
                        while (true) {
                            nowMs = System.currentTimeMillis()
                            if (targetStartMillis - nowMs <= -120_000L) break
                            delay(1000L)
                        }
                    }
                }
                val countdownLabel = remember(targetStartMillis, nowMs) {
                    val target = targetStartMillis ?: return@remember null
                    val diff = target - nowMs
                    if (diff > 6 * 60 * 60 * 1000L) null
                    else MatchTimeHelper.formatCountdown(target, nowMs)
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = BrandOrange,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(match.map, style = MaterialTheme.typography.bodyMedium.copy(color = Zinc400))
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AccessTime,
                            contentDescription = null,
                            tint = Zinc500,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(match.dateTime, style = MaterialTheme.typography.bodyMedium.copy(color = Zinc400))
                    }
                    if (!countdownLabel.isNullOrBlank()) {
                        Surface(
                            color = Amber400.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, Amber400.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = "⏱ $countdownLabel",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Amber300,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                if (match.rules.isNotBlank()) {
                    Text(
                        text = match.rules,
                        style = MaterialTheme.typography.bodySmall.copy(color = Zinc500)
                    )
                }
            }

            // Slots progress bar
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${match.filledSlots}/${match.maxSlots} ${match.slotUnit}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Zinc300,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Text(
                        text = "$slotsLeft left",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = if (slotsLeft <= 3) BrandOrange else Zinc400,
                            fontWeight = if (slotsLeft <= 3) FontWeight.Bold else FontWeight.Medium
                        )
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .background(Surface950, RoundedCornerShape(50))
                        .border(1.dp, Zinc800, RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(8.dp)
                            .background(
                                Brush.horizontalGradient(listOf(BrandOrange, Color(0xFFFB923C))),
                                RoundedCornerShape(50)
                            )
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Zinc800.copy(alpha = 0.85f))
            )

            // Footer actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "FREE",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = Emerald400,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = " • ${match.entryCost} Coins",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Zinc300)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Surface900,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Zinc700),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onShareMatch)
                            .testTag("match_share_${match.id}")
                    ) {
                        Box(
                            modifier = Modifier.padding(9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Share match",
                                tint = Emerald400,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Surface(
                        color = Surface800,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Zinc700),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onWatchLive)
                            .testTag("match_live_${match.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = BrandOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Live",
                                style = MaterialTheme.typography.labelMedium.copy(color = Zinc200)
                            )
                        }
                    }

                    Button(
                        onClick = if (needsCoinsForEntry) onWatchAdToEarn else onToggleJoin,
                        colors = when {
                            isJoined -> ButtonDefaults.buttonColors(
                                containerColor = Emerald500.copy(alpha = 0.16f),
                                contentColor = Emerald400
                            )
                            needsCoinsForEntry -> ButtonDefaults.buttonColors(
                                containerColor = Amber400,
                                contentColor = Surface950
                            )
                            else -> primaryBrandButtonColors()
                        },
                        border = if (isJoined) BorderStroke(1.dp, Emerald500.copy(alpha = 0.55f)) else null,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = compactButtonPadding(),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("match_join_${match.id}")
                    ) {
                        when {
                            isJoined -> {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("JOINED", style = MaterialTheme.typography.labelLarge)
                            }
                            needsCoinsForEntry -> {
                                Text("+25 AD", style = MaterialTheme.typography.labelLarge)
                            }
                            else -> {
                                Text("JOIN", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
    }
}
