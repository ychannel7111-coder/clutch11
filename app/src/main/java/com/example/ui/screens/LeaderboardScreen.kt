package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import com.example.data.UserProfile
import com.example.ui.components.formatNumber
import com.example.ui.theme.Amber400
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDim
import com.example.ui.theme.Red400
import com.example.ui.theme.Surface800
import com.example.ui.theme.Surface850
import com.example.ui.theme.Surface900
import com.example.ui.theme.Zinc300
import com.example.ui.theme.Zinc400
import com.example.ui.theme.Zinc500
import com.example.ui.theme.Zinc800

@Composable
fun LeaderboardScreen(
    users: List<UserProfile>,
    currentUserId: String,
    sortBy: String,
    onSortByChange: (String) -> Unit,
    onReportPlayer: (UserProfile) -> Unit,
    contentPadding: PaddingValues
) {
    val ranked = remember(users, sortBy) {
        users.filter { !it.isBanned }.sortedWith { a, b ->
            if (sortBy == "wins") {
                val w = b.wins.compareTo(a.wins)
                if (w != 0) w else b.totalCoinsEarned.compareTo(a.totalCoinsEarned)
            } else {
                val c = b.totalCoinsEarned.compareTo(a.totalCoinsEarned)
                if (c != 0) c else b.wins.compareTo(a.wins)
            }
        }
    }
    val myRank = ranked.indexOfFirst { it.id == currentUserId } + 1

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "LEADERBOARD",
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

                Surface(
                    color = Surface850,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Zinc800)
                ) {
                    Row(modifier = Modifier.padding(4.dp)) {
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
                                                .background(Amber400, RoundedCornerShape(4.dp))
                                                .padding(horizontal = 5.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = "PRO",
                                                color = Color.Black,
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
