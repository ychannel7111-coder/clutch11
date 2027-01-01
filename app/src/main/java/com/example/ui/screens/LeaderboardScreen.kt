package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MatchItem
import com.example.data.RewardRequest
import com.example.data.UserProfile
import com.example.ui.components.formatNumber
import com.example.ui.theme.Amber300
import com.example.ui.theme.Amber400
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDim
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Surface800
import com.example.ui.theme.Surface850
import com.example.ui.theme.Surface900
import com.example.ui.theme.Zinc300
import com.example.ui.theme.Zinc400
import com.example.ui.theme.Zinc500
import com.example.ui.theme.Zinc800

private data class VerifiedWinnerEntry(
    val matchId: String,
    val matchTitle: String,
    val modeAndMap: String,
    val dateTime: String,
    val prizeUC: Int,
    val userId: String,
    val teamName: String,
    val squadRoster: String,
    val rank: String,
    val kills: String
)

private data class ClanLeaderboardEntry(
    val clanName: String,
    val matchesPlayed: Int,
    val verifiedWins: Int,
    val totalKills: Int,
    val sampleMembers: String
)

@Composable
fun LeaderboardScreen(
    users: List<UserProfile>,
    matches: List<MatchItem> = emptyList(),
    rewardRequests: List<RewardRequest> = emptyList(),
    currentUserId: String,
    sortBy: String,
    onSortByChange: (String) -> Unit,
    onReportPlayer: (UserProfile) -> Unit,
    onShareWinnerPoster: (matchTitle: String, modeAndMap: String, dateTime: String, teamName: String, squadRoster: String, rank: String, kills: String, prizeUC: Int, isPro: Boolean, isElite: Boolean) -> Unit = { _, _, _, _, _, _, _, _, _, _ -> },
    contentPadding: PaddingValues
) {
    val ranked = remember(users, sortBy) {
        users.filter { !it.isBanned }.sortedWith { a, b ->
            if (sortBy == "coins") {
                val c = b.totalCoinsEarned.compareTo(a.totalCoinsEarned)
                if (c != 0) c else b.wins.compareTo(a.wins)
            } else {
                val w = b.wins.compareTo(a.wins)
                if (w != 0) w else b.totalCoinsEarned.compareTo(a.totalCoinsEarned)
            }
        }
    }
    val myRank = ranked.indexOfFirst { it.id == currentUserId } + 1

    val matchWinners = remember(matches, users) {
        val usersMap = users.associateBy { it.id }
        buildList {
            matches.forEach { match ->
                match.joinedTeams.forEach { (uid, team) ->
                    if (team.verified) {
                        val leaderIgn = usersMap[uid]?.ign ?: "Player"
                        val cleanTeam = team.teamName.replace(Regex("\\s*\\[N:[^\\]]+\\]"), "").trim()
                            .ifBlank { leaderIgn }
                        val roster = team.players.filter { it.isNotBlank() }.joinToString(" • ")
                            .ifBlank { leaderIgn }
                        add(
                            VerifiedWinnerEntry(
                                matchId = match.id,
                                matchTitle = match.title,
                                modeAndMap = "${match.mode} • ${match.map}",
                                dateTime = match.dateTime,
                                prizeUC = match.prizeUC,
                                userId = uid,
                                teamName = cleanTeam,
                                squadRoster = roster,
                                rank = team.rank.ifBlank { "#1" },
                                kills = team.kills.ifBlank { "0" }
                            )
                        )
                    }
                }
            }
        }.sortedWith(compareBy { it.rank.filter(Char::isDigit).toIntOrNull() ?: 99 })
    }

    val clanRankings = remember(matches) {
        data class Acc(var matches: Int = 0, var wins: Int = 0, var kills: Int = 0, val members: MutableSet<String> = linkedSetOf())
        val map = linkedMapOf<String, Acc>()
        matches.forEach { m ->
            m.joinedTeams.values.forEach { team ->
                val clean = team.teamName.replace(Regex("\\s*\\[N:[^\\]]+\\]"), "").trim().uppercase()
                if (clean.isBlank()) return@forEach
                val acc = map.getOrPut(clean) { Acc() }
                acc.matches += 1
                if (team.verified) {
                    val rankNum = team.rank.filter(Char::isDigit).toIntOrNull() ?: 99
                    if (rankNum == 1) acc.wins += 1
                    acc.kills += team.kills.filter(Char::isDigit).toIntOrNull() ?: 0
                }
                team.players.filter { it.isNotBlank() }.forEach { acc.members.add(it) }
            }
        }
        map.entries.map { (name, acc) ->
            ClanLeaderboardEntry(
                clanName = name,
                matchesPlayed = acc.matches,
                verifiedWins = acc.wins,
                totalKills = acc.kills,
                sampleMembers = acc.members.take(4).joinToString(" • ").ifBlank { "Squad Roster" }
            )
        }.sortedWith(
            compareByDescending<ClanLeaderboardEntry> { it.verifiedWins }
                .thenByDescending { it.totalKills }
                .thenByDescending { it.matchesPlayed }
        )
    }

    val deliveredPayouts = remember(rewardRequests) {
        rewardRequests.filter {
            it.status.equals("DELIVERED", ignoreCase = true) ||
                it.status.equals("APPROVED", ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (sortBy == "winners") "WINNERS LIST" else "LEADERBOARD",
                            style = MaterialTheme.typography.headlineLarge.copy(color = Color.White)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Your Rank:",
                                style = MaterialTheme.typography.bodyMedium.copy(color = Zinc400)
                            )
                            Text(
                                text = if (myRank > 0) "#$myRank" else "-",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = BrandOrange,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }

                Surface(
                    color = Surface850,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Zinc800),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SortTogglePill(
                            label = "Winners (${matchWinners.size})",
                            selected = sortBy == "winners",
                            onClick = { onSortByChange("winners") },
                            testTag = "leaderboard_sort_winners"
                        )
                        SortTogglePill(
                            label = "Clans (${clanRankings.size})",
                            selected = sortBy == "clans",
                            onClick = { onSortByChange("clans") },
                            testTag = "leaderboard_sort_clans"
                        )
                        SortTogglePill(
                            label = "By Wins",
                            selected = sortBy == "wins",
                            onClick = { onSortByChange("wins") },
                            testTag = "leaderboard_sort_wins"
                        )
                        SortTogglePill(
                            label = "By Coins",
                            selected = sortBy == "coins",
                            onClick = { onSortByChange("coins") },
                            testTag = "leaderboard_sort_coins"
                        )
                    }
                }
            }
        }

        if (sortBy == "winners") {
            if (matchWinners.isEmpty() && deliveredPayouts.isEmpty()) {
                val careerWinners = ranked.filter { it.wins > 0 }
                if (careerWinners.isEmpty()) {
                    item {
                        Surface(
                            color = Surface850,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Zinc800),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = Amber400,
                                    modifier = Modifier.size(32.dp)
                                )
                                Text(
                                    text = "No verified match winners yet. Join a match and win the first Chicken Dinner!",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = Zinc400)
                                )
                            }
                        }
                    }
                } else {
                    itemsIndexed(careerWinners, key = { _, u -> "cw_${u.id}" }) { idx, player ->
                        WinnerSummaryCard(
                            rankLabel = "#${idx + 1}",
                            title = player.ign,
                            subtitle = "ID ${player.playerId.ifBlank { "-" }} • ${player.wins} Wins",
                            rightBadge = "${formatNumber(player.totalCoinsEarned)} Coins",
                            isSelf = player.id == currentUserId
                        )
                    }
                }
            } else {
                if (matchWinners.isNotEmpty()) {
                    item {
                        Text(
                            text = "VERIFIED MATCH WINNERS",
                            style = MaterialTheme.typography.labelLarge.copy(color = Amber300)
                        )
                    }
                    items(matchWinners, key = { "${it.matchId}_${it.userId}" }) { w ->
                        Surface(
                            color = if (w.userId == currentUserId) BrandOrangeDim else Surface850,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Amber400.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .background(Amber400, RoundedCornerShape(8.dp))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = w.rank,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = Color.Black,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            )
                                        }
                                        Text(
                                            text = w.teamName,
                                            style = MaterialTheme.typography.titleSmall.copy(color = Color.White),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Verified,
                                            contentDescription = "Verified winner",
                                            tint = Emerald400,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${w.prizeUC} UC Pool",
                                            style = MaterialTheme.typography.labelSmall.copy(color = Emerald400)
                                        )
                                    }
                                }
                                Text(
                                    text = "Squad: ${w.squadRoster}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Zinc300)
                                )
                                Text(
                                    text = "${w.matchTitle} (${w.modeAndMap}) • ${w.kills} Kills • ${w.dateTime}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                                )
                                val winnerUser = users.find { it.id == w.userId }
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Surface(
                                        color = BrandOrangeDim,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.55f)),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                onShareWinnerPoster(
                                                    w.matchTitle,
                                                    w.modeAndMap,
                                                    w.dateTime,
                                                    w.teamName,
                                                    w.squadRoster,
                                                    w.rank,
                                                    w.kills,
                                                    w.prizeUC,
                                                    winnerUser?.isPro == true,
                                                    winnerUser?.isElite == true
                                                )
                                            }
                                            .testTag("winner_share_poster_${w.matchId}_${w.userId}")
                                    ) {
                                        Text(
                                            text = "📸 SHARE POSTER",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = BrandOrange,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (deliveredPayouts.isNotEmpty()) {
                    item {
                        Text(
                            text = "RECENT UC DELIVERED",
                            style = MaterialTheme.typography.labelLarge.copy(color = Emerald400)
                        )
                    }
                    items(deliveredPayouts, key = { "del_${it.id}" }) { req ->
                        val maskedPid = if (req.playerId.length >= 6) {
                            "${req.playerId.take(4)}****${req.playerId.takeLast(2)}"
                        } else {
                            req.playerId
                        }
                        WinnerSummaryCard(
                            rankLabel = "${req.ucAmount} UC",
                            title = req.ign,
                            subtitle = "BGMI ID $maskedPid • Delivered ✓",
                            rightBadge = "UC SENT",
                            isSelf = req.userId == currentUserId
                        )
                    }
                }
            }
        } else if (sortBy == "clans") {
            if (clanRankings.isEmpty()) {
                item {
                    Surface(
                        color = Surface850,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Zinc800),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No squad/clan entries yet. Join a Duo or Squad match to put your Clan on the leaderboard!",
                            style = MaterialTheme.typography.bodyMedium.copy(color = Zinc400),
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
            } else {
                item {
                    Text(
                        text = "TOP CLANS & SQUADS",
                        style = MaterialTheme.typography.labelLarge.copy(color = BrandOrange)
                    )
                }
                itemsIndexed(clanRankings, key = { _, c -> "clan_${c.clanName}" }) { idx, clan ->
                    val badgeBg = when (idx) {
                        0 -> Amber400
                        1 -> Zinc300
                        2 -> Color(0xFFD97706)
                        else -> Surface800
                    }
                    val badgeFg = if (idx <= 1) Color.Black else Color.White
                    Surface(
                        color = Surface850,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, if (idx == 0) Amber400.copy(alpha = 0.5f) else Zinc800),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(badgeBg, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "#${idx + 1}",
                                    style = MaterialTheme.typography.titleSmall.copy(color = badgeFg)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = clan.clanName,
                                    style = MaterialTheme.typography.titleSmall.copy(color = Color.White),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = clan.sampleMembers,
                                    style = MaterialTheme.typography.bodySmall.copy(color = Zinc400),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${clan.verifiedWins} Wins",
                                    style = MaterialTheme.typography.titleSmall.copy(color = Amber300)
                                )
                                Text(
                                    text = "${clan.totalKills} Kills • ${clan.matchesPlayed}M",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            if (matchWinners.isNotEmpty() || deliveredPayouts.isNotEmpty()) {
                item {
                    Surface(
                        color = Amber400.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Amber400.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSortByChange("winners") }
                            .testTag("leaderboard_winners_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = "Winners",
                                    tint = Amber400,
                                    modifier = Modifier.size(22.dp)
                                )
                                Column {
                                    Text(
                                        text = "OFFICIAL WINNERS LIST (${matchWinners.size})",
                                        style = MaterialTheme.typography.labelLarge.copy(color = Color.White)
                                    )
                                    Text(
                                        text = "Tap to see recent match winners & UC delivered proof",
                                        style = MaterialTheme.typography.bodySmall.copy(color = Amber300)
                                    )
                                }
                            }
                            Text(
                                text = "VIEW →",
                                style = MaterialTheme.typography.labelLarge.copy(color = Amber400)
                            )
                        }
                    }
                }
            }

            if (ranked.isEmpty()) {
                item {
                    Surface(
                        color = Surface850,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Zinc800),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No ranked players yet.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = Zinc400),
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
            } else {
                itemsIndexed(ranked, key = { _, u -> u.id }) { idx, player ->
                    val isSelf = player.id == currentUserId
                    val (badgeBg, badgeText) = when (idx) {
                        0 -> Amber400 to Color.Black
                        1 -> Zinc300 to Color.Black
                        2 -> Color(0xFFD97706) to Color.White
                        else -> Surface800 to Zinc400
                    }
                    Surface(
                        color = if (isSelf) BrandOrangeDim else Surface850,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, if (isSelf) BrandOrange.copy(alpha = 0.65f) else Zinc800),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(badgeBg, RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "#${idx + 1}",
                                        style = MaterialTheme.typography.titleSmall.copy(color = badgeText)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = player.ign,
                                            style = MaterialTheme.typography.titleSmall.copy(color = Color.White),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (player.isPro) {
                                            Box(
                                                modifier = Modifier
                                                    .background(
                                                        if (player.isElite) Amber400 else BrandOrangeDim,
                                                        RoundedCornerShape(4.dp)
                                                    )
                                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                                            ) {
                                                Text(
                                                    text = if (player.isElite) "ELITE" else "PRO",
                                                    color = if (player.isElite) Color.Black else Amber300,
                                                    fontSize = 8.5.sp,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = "ID ${player.playerId.ifBlank { "-" }}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = if (sortBy == "wins") {
                                            "${player.wins} Wins"
                                        } else {
                                            "${formatNumber(player.totalCoinsEarned)} Coins"
                                        },
                                        style = MaterialTheme.typography.titleSmall.copy(color = Color.White)
                                    )
                                    Text(
                                        text = if (sortBy == "wins") {
                                            "${formatNumber(player.totalCoinsEarned)} Coins"
                                        } else {
                                            "${player.wins} Wins"
                                        },
                                        style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                                    )
                                }
                                if (!isSelf) {
                                    IconButton(
                                        onClick = { onReportPlayer(player) },
                                        modifier = Modifier.testTag("report_player_${player.id}")
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .background(Surface900, RoundedCornerShape(8.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Warning,
                                                contentDescription = "Report ${player.ign}",
                                                tint = Zinc500,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                } else {
                                    Box(modifier = Modifier.size(8.dp))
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
private fun WinnerSummaryCard(
    rankLabel: String,
    title: String,
    subtitle: String,
    rightBadge: String,
    isSelf: Boolean
) {
    Surface(
        color = if (isSelf) BrandOrangeDim else Surface850,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Emerald600.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .background(Emerald600.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = rankLabel,
                        style = MaterialTheme.typography.labelSmall.copy(color = Emerald400)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(color = Color.White),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                    )
                }
            }
            Text(
                text = rightBadge,
                style = MaterialTheme.typography.labelSmall.copy(color = Emerald400)
            )
        }
    }
}

@Composable
private fun SortTogglePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) BrandOrange else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                color = if (selected) Color.White else Zinc400,
                fontSize = 11.sp
            )
        )
    }
}

