package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.Lock
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MatchItem
import com.example.data.UserProfile
import com.example.ui.components.StatusPill
import com.example.ui.components.compactButtonPadding
import com.example.ui.components.primaryBrandButtonColors
import com.example.ui.components.statusColorTriple
import com.example.utils.MatchNotificationHelper
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDim
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Red400
import com.example.ui.theme.Red500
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MyMatchesScreen(
    matches: List<MatchItem>,
    currentUser: UserProfile,
    onBrowseMatches: () -> Unit,
    onCopy: (text: String, label: String) -> Unit,
    onToggleJoin: (MatchItem) -> Unit,
    onWatchLive: (MatchItem) -> Unit,
    onOpenProof: (MatchItem) -> Unit,
    onSharePoster: (MatchItem) -> Unit = {},
    onReportHacker: (matchTitle: String) -> Unit,
    contentPadding: PaddingValues
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "MY MATCHES",
                        style = MaterialTheme.typography.headlineLarge.copy(color = Color.White)
                    )
                    Text(
                        text = "Room ID, Slot #, Result Proof & Anti-Teaming Report.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Zinc400)
                    )
                }
                StatusPill(
                    text = "${matches.size} Joined",
                    bg = Surface800,
                    border = Zinc700,
                    textColor = Zinc300
                )
            }
        }

        if (matches.isEmpty()) {
            item {
                Surface(
                    color = Surface850,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, Zinc800),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .background(BrandOrangeDim, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.GpsFixed,
                                contentDescription = null,
                                tint = BrandOrange,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Text(
                            text = "No Joined Scrims Yet",
                            style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                        )
                        Button(
                            onClick = onBrowseMatches,
                            colors = primaryBrandButtonColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("my_matches_browse_button")
                        ) {
                            Text("BROWSE MATCHES", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        } else {
            items(matches, key = { it.id }) { match ->
                val isLive = match.status == "LIVE"
                val isCompleted = match.status == "COMPLETED"
                val myTeam = match.joinedTeams[currentUser.id]
                val slotNumber = match.joinedUserIds.indexOf(currentUser.id).let { if (it >= 0) it + 1 else null }
                val (sBg, sBorder, sText) = statusColorTriple(match.status)

                Surface(
                    color = Surface850,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(
                        if (isLive) 1.5.dp else 1.dp,
                        if (isLive) BrandOrange.copy(alpha = 0.6f) else Zinc800
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StatusPill(match.mode, Surface800, Zinc700, Zinc300)
                                    StatusPill(match.status, sBg, sBorder, sText)
                                }
                                Text(
                                    text = match.title,
                                    style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                                )
                                Text(
                                    text = "${match.map} • ${match.dateTime}",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = Zinc400)
                                )
                            }
                            StatusPill(
                                text = "${match.prizeUC} UC",
                                bg = BrandOrangeDim,
                                border = BrandOrange.copy(alpha = 0.35f),
                                textColor = BrandOrange
                            )
                        }

                        if (myTeam != null && myTeam.players.isNotEmpty()) {
                            Surface(
                                color = Surface900,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Zinc800),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                FlowRow(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${myTeam.teamName}:",
                                        style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                                    )
                                    myTeam.players.forEach { player ->
                                        Box(
                                            modifier = Modifier
                                                .background(Surface800, RoundedCornerShape(6.dp))
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = player,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = Zinc200,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (isLive) {
                            Surface(
                                color = Surface950,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (slotNumber != null) {
                                                "LIVE ROOM • YOUR SLOT #$slotNumber"
                                            } else {
                                                "LIVE ROOM CREDENTIALS"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(color = BrandOrange)
                                        )
                                        Text(
                                            text = "Stream",
                                            style = MaterialTheme.typography.bodySmall.copy(color = Zinc300),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clickable { onWatchLive(match) }
                                                .padding(horizontal = 6.dp)
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CredentialBox(
                                            label = "Room ID",
                                            value = match.roomId.ifBlank { "Pending..." },
                                            canCopy = match.roomId.isNotBlank(),
                                            onCopy = { onCopy(match.roomId, "Room ID") },
                                            modifier = Modifier.weight(1f)
                                        )
                                        CredentialBox(
                                            label = "Password",
                                            value = match.roomPass.ifBlank { "Pending..." },
                                            canCopy = match.roomPass.isNotBlank(),
                                            onCopy = { onCopy(match.roomPass, "Password") },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    val context = LocalContext.current
                                    Button(
                                        onClick = {
                                            if (match.roomId.isNotBlank()) {
                                                onCopy(match.roomId, "Room ID")
                                            }
                                            MatchNotificationHelper.showRoomNotification(
                                                context = context,
                                                matchId = match.id,
                                                matchTitle = match.title,
                                                roomId = match.roomId,
                                                roomPass = match.roomPass
                                            )
                                            val launchIntent = context.packageManager
                                                .getLaunchIntentForPackage("com.pubg.imobile")
                                            if (launchIntent != null) {
                                                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                context.startActivity(launchIntent)
                                            } else {
                                                Toast.makeText(
                                                    context,
                                                    "BGMI app is phone par install nahi mila",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                                try {
                                                    val storeIntent = Intent(
                                                        Intent.ACTION_VIEW,
                                                        Uri.parse("market://details?id=com.pubg.imobile")
                                                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                    context.startActivity(storeIntent)
                                                } catch (_: Exception) {
                                                    // Ignore if no store handler exists.
                                                }
                                            }
                                        },
                                        colors = primaryBrandButtonColors(),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("open_bgmi_${match.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.SportsEsports,
                                            contentDescription = "Open BGMI",
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = if (match.roomId.isNotBlank()) {
                                                "OPEN BGMI (Copy Room ID)"
                                            } else {
                                                "OPEN BGMI"
                                            },
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                    if (slotNumber != null) {
                                        Text(
                                            text = "Anti-Teaming: Sit strictly in Slot #$slotNumber. Sharing Room ID or teaming with other squads = permanent ban.",
                                            style = MaterialTheme.typography.bodySmall.copy(color = Zinc400, fontSize = 11.sp)
                                        )
                                    }
                                }
                            }
                        } else {
                            Surface(
                                color = Surface900,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Zinc800),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Lock,
                                            contentDescription = null,
                                            tint = Zinc400,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (isCompleted) "Match completed." else "Room ID hidden until LIVE.",
                                            style = MaterialTheme.typography.bodyMedium.copy(color = Zinc400)
                                        )
                                    }
                                    if (match.status == "UPCOMING") {
                                        Surface(
                                            color = Red500.copy(alpha = 0.14f),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { onToggleJoin(match) }
                                                .testTag("leave_match_${match.id}")
                                        ) {
                                            Text(
                                                text = "Leave & Refund",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = Red400,
                                                    fontSize = 10.5.sp
                                                ),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (isLive || isCompleted) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = Red500.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, Red500.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onReportHacker(match.title) }
                                        .testTag("report_hacker_${match.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Warning,
                                            contentDescription = "Report Cheat or Teaming",
                                            tint = Red400,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Report Cheat / Team",
                                            style = MaterialTheme.typography.labelSmall.copy(color = Red400)
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (!myTeam?.screenshot.isNullOrBlank()) {
                                        Surface(
                                            color = BrandOrangeDim,
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.5f)),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { onSharePoster(match) }
                                                .testTag("share_poster_${match.id}")
                                        ) {
                                            Text(
                                                text = if (myTeam?.verified == true) "Poster ✓" else "Poster",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = BrandOrange,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp)
                                            )
                                        }
                                    }
                                    Button(
                                        onClick = { onOpenProof(match) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Surface800,
                                            contentColor = Color.White
                                        ),
                                        border = BorderStroke(1.dp, Zinc700),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = compactButtonPadding(),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("upload_proof_${match.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Upload,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = if (!myTeam?.screenshot.isNullOrBlank()) "Update" else "Upload Proof",
                                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp)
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

@Composable
private fun CredentialBox(
    label: String,
    value: String,
    canCopy: Boolean,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(Surface850, RoundedCornerShape(10.dp))
            .border(1.dp, Zinc800, RoundedCornerShape(10.dp))
            .padding(start = 10.dp, top = 4.dp, bottom = 4.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelSmall.copy(color = Zinc500, fontSize = 9.5.sp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(color = Color.White),
                maxLines = 1
            )
        }
        if (canCopy) {
            IconButton(onClick = onCopy) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = "Copy $label",
                    tint = Zinc300,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
