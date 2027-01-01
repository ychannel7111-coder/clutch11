package com.example.ui.modals

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.AiVerdict
import com.example.data.AiVerificationResult
import com.example.data.AppNotification
import com.example.data.ClutchConfig
import com.example.data.JoinedTeam
import com.example.data.MatchItem
import com.example.data.PaymentReceiptResult
import com.example.data.ReportPreset
import com.example.data.UserProfile
import com.example.data.buildPrizeBreakup
import com.example.ui.components.CoinIcon
import com.example.ui.components.PulsingDot
import com.example.ui.components.clutchTextFieldColors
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
import com.example.util.ImageUtils
import com.example.utils.AppUpdateHelper
import com.example.utils.PlayBillingState

@Composable
fun JoinSquadModal(
    match: MatchItem,
    currentUser: UserProfile,
    allUsers: List<UserProfile> = emptyList(),
    requireRegisteredSquadmates: Boolean = true,
    onShareAppInvite: () -> Unit = {},
    onClose: () -> Unit,
    onConfirm: (teamName: String, players: List<String>) -> Unit
) {
    val playerCount = if (match.mode == "DUO") 2 else 4
    val strictFullSquad = requireRegisteredSquadmates &&
        currentUser.role != "admin" &&
        (match.mode == "DUO" || match.mode == "SQUAD")
    var teamName by remember { mutableStateOf("TEAM ${currentUser.ign}") }
    var formError by remember { mutableStateOf<String?>(null) }
    val players = remember {
        mutableStateListOf<String>().apply {
            repeat(playerCount) { i -> add(if (i == 0) currentUser.ign else "") }
        }
    }

    Dialog(onDismissRequest = onClose) {
        Surface(
            color = Surface850,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Zinc700),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "${match.mode} REGISTRATION • SLOT #${match.filledSlots + 1}",
                            style = MaterialTheme.typography.labelSmall.copy(color = BrandOrange)
                        )
                        Text(
                            match.title,
                            style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                        )
                    }
                    IconButton(onClick = onClose) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Zinc400)
                    }
                }

                Surface(
                    color = Red500.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Red500.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (strictFullSquad) {
                            "App-Only Squad Lock: All $playerCount players must have ClutchZone installed with a saved BGMI ID. Outsiders in BGMI room will be kicked."
                        } else {
                            "Anti-Teaming Policy: Sit strictly in Slot #${match.filledSlots + 1}. Duplicate IGNs or teaming with other squads = permanent ban."
                        },
                        style = MaterialTheme.typography.bodySmall.copy(color = Amber300),
                        modifier = Modifier.padding(10.dp)
                    )
                }

                OutlinedTextField(
                    value = teamName,
                    onValueChange = { teamName = it.uppercase() },
                    label = { Text("Team Name") },
                    singleLine = true,
                    colors = clutchTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("PLAYERS IGN", style = MaterialTheme.typography.labelSmall.copy(color = Zinc400))
                    if (requireRegisteredSquadmates) {
                        androidx.compose.material3.TextButton(
                            onClick = onShareAppInvite,
                            modifier = Modifier.testTag("join_share_app_button")
                        ) {
                            Icon(
                                Icons.Rounded.Share,
                                contentDescription = "Share ClutchZone link",
                                tint = BrandOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Send App Link to Friends",
                                style = MaterialTheme.typography.labelSmall.copy(color = BrandOrange)
                            )
                        }
                    }
                }

                players.forEachIndexed { i, value ->
                    val normalized = com.example.utils.AntiCheatHelper.normalizeIgn(value)
                    val matchedUser = if (normalized.isNotBlank()) {
                        allUsers.find { com.example.utils.AntiCheatHelper.normalizeIgn(it.ign) == normalized }
                    } else null
                    val hasValidPid = matchedUser != null && Regex("^\\d{8,12}$").matches(matchedUser.playerId.trim())

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedTextField(
                            value = value,
                            onValueChange = {
                                players[i] = it.uppercase()
                                formError = null
                            },
                            label = {
                                Text(
                                    when {
                                        i == 0 -> "Player 1 (Leader)"
                                        strictFullSquad -> "Player ${i + 1} IGN (Must have ClutchZone)"
                                        else -> "Player ${i + 1} (Optional)"
                                    }
                                )
                            },
                            singleLine = true,
                            colors = clutchTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (requireRegisteredSquadmates && normalized.isNotBlank() && allUsers.isNotEmpty()) {
                            when {
                                matchedUser == null -> Text(
                                    text = "✗ Not on ClutchZone yet — share app link above",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Red400)
                                )
                                matchedUser.isBanned -> Text(
                                    text = "✗ Player is banned for Fair Play violations",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Red400)
                                )
                                !hasValidPid -> Text(
                                    text = "! Registered, but friend hasn't saved BGMI ID yet",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Amber300)
                                )
                                else -> Text(
                                    text = "✓ Verified App User • ID ${matchedUser.playerId}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Emerald400)
                                )
                            }
                        }
                    }
                }

                if (formError != null) {
                    Text(
                        text = formError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall.copy(color = Red400)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row {
                        Text("Entry: ", style = MaterialTheme.typography.bodyMedium.copy(color = Zinc400))
                        Text(
                            "${match.entryCost} Coins",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = BrandOrange,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Button(
                        onClick = {
                            val clean = players.map { com.example.utils.AntiCheatHelper.normalizeIgn(it) }.filter { it.isNotBlank() }
                            val enforceRegistered = requireRegisteredSquadmates && currentUser.role != "admin"
                            val missingRegistered = if (enforceRegistered && allUsers.isNotEmpty()) {
                                clean.firstOrNull { ignName ->
                                    val u = allUsers.find { com.example.utils.AntiCheatHelper.normalizeIgn(it.ign) == ignName }
                                    u == null || !Regex("^\\d{8,12}$").matches(u.playerId.trim())
                                }
                            } else null

                            when {
                                clean.isEmpty() -> formError = "Enter at least 1 player IGN."
                                clean.distinct().size != clean.size -> formError = "Duplicate player IGNs are not allowed in the same squad."
                                strictFullSquad && clean.size < playerCount -> formError = "Enter all $playerCount ${match.mode} teammates (every player must install ClutchZone)."
                                missingRegistered != null -> formError = "'$missingRegistered' must install ClutchZone & save their BGMI ID first."
                                else -> {
                                    formError = null
                                    onConfirm(teamName.trim().ifBlank { currentUser.ign }, clean)
                                }
                            }
                        },
                        colors = primaryBrandButtonColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("join_squad_confirm_button")
                    ) {
                        Text("CONFIRM & JOIN", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun SubmitProofModal(
    existingTeam: JoinedTeam?,
    uploading: Boolean,
    aiChecking: Boolean = false,
    aiCheckResult: AiVerificationResult? = null,
    onPickUri: (Uri, onResult: (String?) -> Unit) -> Unit,
    onRunAiCheck: (screenshot: String, rank: String, kills: String) -> Unit = { _, _, _ -> },
    onClose: () -> Unit,
    onSubmit: (rank: String, kills: String, screenshot: String?) -> Unit
) {
    var rank by remember { mutableStateOf(existingTeam?.rank.orEmpty()) }
    var kills by remember { mutableStateOf(existingTeam?.kills.orEmpty()) }
    var screenshot by remember { mutableStateOf(existingTeam?.screenshot) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickUri(uri) { encoded ->
                if (encoded != null) screenshot = encoded
            }
        }
    }

    Dialog(onDismissRequest = onClose) {
        Surface(
            color = Surface850,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Zinc700),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Submit Match Result",
                        style = MaterialTheme.typography.titleLarge.copy(color = Color.White)
                    )
                    IconButton(onClick = onClose) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Zinc400)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = rank,
                        onValueChange = { rank = it },
                        label = { Text("Rank (e.g. #1)") },
                        singleLine = true,
                        colors = clutchTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = kills,
                        onValueChange = { kills = it.filter(Char::isDigit) },
                        label = { Text("Finishes") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = clutchTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = "Sirf asli BGMI Chicken Dinner / Scoreboard screenshot upload karein — koi aur photo automatic reject ho jaayegi.",
                    style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                )

                val bmp = remember(screenshot) { ImageUtils.decodeDataUrlBitmap(screenshot) }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp)
                        .background(Surface950, RoundedCornerShape(14.dp))
                        .border(1.5.dp, Zinc700, RoundedCornerShape(14.dp))
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            picker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .padding(14.dp)
                        .testTag("proof_pick_image_box"),
                    contentAlignment = Alignment.Center
                ) {
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Selected match result screenshot",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Upload,
                                contentDescription = null,
                                tint = BrandOrange,
                                modifier = Modifier.size(26.dp)
                            )
                            Text(
                                text = if (uploading) "Compressing..." else "Tap to Upload Screenshot",
                                style = MaterialTheme.typography.bodyMedium.copy(color = Zinc300)
                            )
                        }
                    }
                }

                if (!screenshot.isNullOrBlank()) {
                    OutlinedButton(
                        onClick = { onRunAiCheck(screenshot.orEmpty(), rank, kills) },
                        enabled = !aiChecking && !uploading,
                        border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("proof_ai_check_button")
                    ) {
                        Text(
                            text = if (aiChecking) "CHECKING SCREENSHOT..." else "SCAN & VERIFY RESULT",
                            style = MaterialTheme.typography.labelLarge.copy(color = BrandOrange)
                        )
                    }
                }

                if (aiCheckResult != null) {
                    val accent = when (aiCheckResult.verdict) {
                        AiVerdict.MATCH_VERIFIED -> Emerald400
                        AiVerdict.MISMATCH, AiVerdict.SUSPICIOUS -> Amber400
                        AiVerdict.NOT_BGMI_RESULT, AiVerdict.ERROR -> Red400
                    }
                    Surface(
                        color = accent.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${aiCheckResult.statusLabel} • Rank ${aiCheckResult.detectedRank} • ${aiCheckResult.detectedKills} Kills • ${aiCheckResult.esportsPoints} Pts",
                                style = MaterialTheme.typography.labelMedium.copy(color = accent)
                            )
                            Text(
                                text = "IGN: ${aiCheckResult.detectedIgn} • Type: ${aiCheckResult.detectedMatchType} • Time: ${aiCheckResult.detectedTimestamp}",
                                style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                            )
                            if (aiCheckResult.detectedTeammates != "UNKNOWN" && aiCheckResult.detectedTeammates.isNotBlank()) {
                                Text(
                                    text = "Squad on screen: ${aiCheckResult.detectedTeammates}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Zinc300)
                                )
                            }
                            if (!aiCheckResult.ignMatches) {
                                Text(
                                    text = "⚠ Screenshot IGN does not match your profile IGN.",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Red400)
                                )
                            }
                            if (aiCheckResult.teamingRedFlag) {
                                Text(
                                    text = "⚠ Teaming / roster review flagged — admin will check squad & match logs.",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Amber400)
                                )
                            }
                            if (aiCheckResult.campingFlag) {
                                Text(
                                    text = "⚠ Low-kill high rank (≤2 kills): Final score uses Rank + Kills points.",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Amber400)
                                )
                            }
                            Text(
                                text = aiCheckResult.summary,
                                style = MaterialTheme.typography.bodySmall.copy(color = Zinc300)
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        if (rank.isNotBlank() && kills.isNotBlank() && !screenshot.isNullOrBlank()) {
                            onSubmit(rank, kills, screenshot)
                        }
                    },
                    enabled = !uploading && !aiChecking && rank.isNotBlank() && kills.isNotBlank() && !screenshot.isNullOrBlank(),
                    colors = primaryBrandButtonColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("proof_submit_button")
                ) {
                    Text(
                        text = if (aiChecking) "VERIFYING BGMI SCREENSHOT..." else "SUBMIT PROOF",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
fun ReportHackerModal(
    preset: ReportPreset,
    onClose: () -> Unit,
    onSubmit: (ign: String, playerId: String, matchTitle: String, reason: String) -> Unit
) {
    var ign by remember(preset) { mutableStateOf(preset.ign) }
    var partnerIgn by remember { mutableStateOf("") }
    var evidenceNote by remember { mutableStateOf("") }
    var playerId by remember(preset) { mutableStateOf(preset.playerId) }
    var matchTitle by remember(preset) { mutableStateOf(preset.matchTitle) }
    val reasons = listOf(
        "Teaming / Location Sharing (8-Man)",
        "Aimbot / Auto-Headshot",
        "ESP / Wallhack",
        "Config / Magic Bullet",
        "Emulator / Other"
    )
    var reason by remember { mutableStateOf(reasons.first()) }
    val isTeamingSelected = reason.startsWith("Teaming")

    Dialog(onDismissRequest = onClose) {
        Surface(
            color = Surface850,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Red500.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = Red400,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            "Report Cheat / Teaming",
                            style = MaterialTheme.typography.titleLarge.copy(color = Color.White)
                        )
                    }
                    IconButton(onClick = onClose) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Zinc400)
                    }
                }

                OutlinedTextField(
                    value = ign,
                    onValueChange = { ign = it.uppercase() },
                    label = { Text(if (isTeamingSelected) "1st Suspect / Squad IGN" else "Suspect BGMI IGN") },
                    singleLine = true,
                    colors = clutchTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (isTeamingSelected) {
                    OutlinedTextField(
                        value = partnerIgn,
                        onValueChange = { partnerIgn = it.uppercase() },
                        label = { Text("2nd Teaming Squad / Partner IGN (Optional)") },
                        singleLine = true,
                        colors = clutchTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = evidenceNote,
                        onValueChange = { evidenceNote = it },
                        label = { Text("What happened? (e.g. didn't shoot each other)") },
                        singleLine = true,
                        colors = clutchTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = playerId,
                    onValueChange = { playerId = it },
                    label = { Text("Suspect Player ID (Optional)") },
                    singleLine = true,
                    colors = clutchTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = matchTitle,
                    onValueChange = { matchTitle = it },
                    label = { Text("Match Name") },
                    singleLine = true,
                    colors = clutchTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("VIOLATION TYPE", style = MaterialTheme.typography.labelSmall.copy(color = Zinc400))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    reasons.forEach { r ->
                        val selected = r == reason
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) Red600 else Surface950)
                                .clickable { reason = r }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                r,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (selected) Color.White else Zinc400
                                )
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        if (ign.isNotBlank()) {
                            val cleanPartner = partnerIgn.trim().uppercase()
                            val cleanNote = evidenceNote.trim()
                            val parts = buildList {
                                add(reason)
                                if (isTeamingSelected && cleanPartner.isNotBlank()) add("Partner: $cleanPartner")
                                if (isTeamingSelected && cleanNote.isNotBlank()) add("Note: $cleanNote")
                            }
                            onSubmit(ign, playerId, matchTitle, parts.joinToString(" • "))
                        }
                    },
                    enabled = ign.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Red600,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("report_submit_button")
                ) {
                    Text("SUBMIT REPORT", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun ReferModal(
    currentUser: UserProfile,
    appDownloadUrl: String = "",
    onClose: () -> Unit,
    onCopy: (text: String, label: String) -> Unit,
    onShareWhatsApp: (String) -> Unit,
    onClaimWelcome: (code: String, onSuccess: () -> Unit) -> Unit
) {
    var friendCode by remember { mutableStateOf("") }
    val cleanDownloadUrl = appDownloadUrl.trim()
        .takeIf { AppUpdateHelper.isValidHttpsUrl(it) }
        ?: "https://ychannel7111-coder.github.io/clutchzone/"

    Dialog(onDismissRequest = onClose) {
        Surface(
            color = Surface850,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Zinc700),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Share,
                            contentDescription = null,
                            tint = BrandOrange,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            "Refer & Earn +100",
                            style = MaterialTheme.typography.titleLarge.copy(color = Color.White)
                        )
                    }
                    IconButton(onClick = onClose) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Zinc400)
                    }
                }

                Text(
                    "Invite your BGMI squad! You get +100 Coins and they get +50 Welcome Coins.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Zinc300)
                )

                // Squad Referral Milestone Ladder (real referralsCount)
                val refs = currentUser.referralsCount.coerceAtLeast(0)
                Surface(
                    color = Surface900,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Amber400.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SQUAD MILESTONE LADDER",
                                style = MaterialTheme.typography.labelSmall.copy(color = Amber300)
                            )
                            Text(
                                text = "$refs Invited",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Emerald400,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        val steps = listOf(
                            1 to "+100 Coins",
                            3 to "Squad Free Entry",
                            5 to "Captain Bonus",
                            10 to "30d PRO Trial"
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            steps.forEach { (goal, reward) ->
                                val unlocked = refs >= goal
                                Surface(
                                    color = if (unlocked) Emerald600.copy(alpha = 0.22f) else Surface950,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (unlocked) Emerald400.copy(alpha = 0.6f) else Zinc800
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = if (unlocked) "✓ $goal" else "$goal Friends",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (unlocked) Emerald400 else Zinc400,
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            maxLines = 1
                                        )
                                        Text(
                                            text = reward,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (unlocked) Color.White else Zinc500,
                                                fontSize = 7.5.sp
                                            ),
                                            maxLines = 1,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                        val progress = (refs.toFloat() / 10f).coerceIn(0.05f, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .background(Surface950, RoundedCornerShape(50))
                                .clip(RoundedCornerShape(50))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progress)
                                    .height(6.dp)
                                    .background(
                                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                                            listOf(BrandOrange, Amber400)
                                        ),
                                        RoundedCornerShape(50)
                                    )
                            )
                        }
                    }
                }

                Surface(
                    color = Surface950,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("YOUR CODE", style = MaterialTheme.typography.labelSmall.copy(color = Zinc400))
                            Text(
                                currentUser.referralCode,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    letterSpacing = 0.6.sp
                                ),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        Button(
                            onClick = { onCopy(currentUser.referralCode, "Referral Code") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Surface800,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy referral code", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Copy",
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                if (!currentUser.claimedWelcomeRef) {
                    Surface(
                        color = Surface900,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Zinc800),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "HAVE A FRIEND'S CODE? (+50 COINS)",
                                style = MaterialTheme.typography.labelSmall.copy(color = Emerald400)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = friendCode,
                                    onValueChange = { friendCode = it.uppercase() },
                                    placeholder = { Text("Friend's code") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                                    colors = clutchTextFieldColors(),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        onClaimWelcome(friendCode) { friendCode = "" }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Emerald600,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Apply", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }

                if (cleanDownloadUrl != null) {
                    Text(
                        "App download link will be included automatically ✓",
                        style = MaterialTheme.typography.labelSmall.copy(color = Emerald400),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Button(
                    onClick = {
                        val linkPart = if (cleanDownloadUrl != null) {
                            "\n\nDownload CLUTCHZONE:\n$cleanDownloadUrl"
                        } else {
                            ""
                        }
                        val text = "Join me on CLUTCHZONE! Play FREE BGMI Classic & TDM scrims and win UC giveaways. Use code *${currentUser.referralCode}* for +50 Coins!$linkPart"
                        onShareWhatsApp(text)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Emerald600,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("refer_share_button")
                ) {
                    Text("SHARE WITH SQUAD", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun ProPaymentModal(
    currentUser: UserProfile,
    priceINR: Int,
    elitePriceINR: Int = 99,
    adminUpiId: String = "",
    hasPendingRequest: Boolean = false,
    uploadingReceipt: Boolean = false,
    scanningReceipt: Boolean = false,
    submittingUpi: Boolean = false,
    receiptResult: PaymentReceiptResult? = null,
    billingState: PlayBillingState,
    onClose: () -> Unit,
    onPayViaUpi: (upiId: String, amountINR: Int) -> Unit = { _, _ -> },
    onCopyUpi: (text: String, label: String) -> Unit = { _, _ -> },
    onPickReceiptUri: (Uri, (String?) -> Unit) -> Unit = { _, _ -> },
    onScanReceipt: (String, Int, (String) -> Unit) -> Unit = { _, _, _ -> },
    onClearReceiptResult: () -> Unit = {},
    onSubmitUpiRequest: (utr: String, screenshot: String?, tier: String) -> Unit = { _, _, _ -> },
    onSubscribeClick: () -> Unit,
    onRestorePurchase: () -> Unit,
    onManageSubscription: () -> Unit
) {
    val safeElitePrice = elitePriceINR.coerceAtLeast(priceINR)
    var selectedTier by remember { mutableStateOf("ELITE") }
    val activePriceINR = if (selectedTier == "ELITE") safeElitePrice else priceINR
    val displayPrice = billingState.formattedPrice.ifBlank { "₹$activePriceINR/month" }
    val cleanUpiId = adminUpiId.trim()
    val useDirectUpi = cleanUpiId.contains("@") && cleanUpiId.length >= 5

    var utrInput by remember { mutableStateOf("") }
    var receiptShot by remember { mutableStateOf<String?>(null) }
    val receiptPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickReceiptUri(uri) { dataUrl ->
                if (!dataUrl.isNullOrBlank()) {
                    receiptShot = dataUrl
                    onClearReceiptResult()
                    onScanReceipt(dataUrl, activePriceINR) { detectedUtr ->
                        if (detectedUtr.isNotBlank()) {
                            utrInput = detectedUtr
                        }
                    }
                }
            }
        }
    }

    Dialog(onDismissRequest = onClose) {
        Surface(
            color = Surface850,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Amber400.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(Amber400.copy(alpha = 0.2f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.WorkspacePremium, contentDescription = null, tint = Amber400)
                        }
                        Column {
                            Text(
                                text = if (selectedTier == "ELITE") "ELITE CLAN PASS" else "CLUTCHZONE PRO",
                                style = MaterialTheme.typography.titleLarge.copy(color = Color.White)
                            )
                            Text(
                                text = "₹$activePriceINR / 30 Days • Instant VIP Unlock",
                                style = MaterialTheme.typography.bodySmall.copy(color = Amber300)
                            )
                        }
                    }
                    IconButton(onClick = onClose) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Zinc400)
                    }
                }

                // 2-Tier Plan Selector (₹49 PRO vs ₹99 ELITE)
                if (!currentUser.isElite) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val isProSel = selectedTier == "PRO"
                        Surface(
                            color = if (isProSel) BrandOrangeDim else Surface900,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                if (isProSel) 1.6.dp else 1.dp,
                                if (isProSel) BrandOrange else Zinc800
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    selectedTier = "PRO"
                                    onClearReceiptResult()
                                }
                                .testTag("plan_select_pro")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "PRO PASS",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (isProSel) BrandOrange else Zinc400,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "₹$priceINR/mo",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                                Text(
                                    text = "Ad-Free + Sensi",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Zinc400, fontSize = 10.sp)
                                )
                            }
                        }

                        val isEliteSel = selectedTier == "ELITE"
                        Surface(
                            color = if (isEliteSel) Amber400.copy(alpha = 0.16f) else Surface900,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                if (isEliteSel) 1.8.dp else 1.dp,
                                if (isEliteSel) Amber400 else Zinc800
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    selectedTier = "ELITE"
                                    onClearReceiptResult()
                                }
                                .testTag("plan_select_elite")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "ELITE PASS",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Amber300,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    )
                                    Box(
                                        modifier = Modifier
                                            .background(Amber400, RoundedCornerShape(4.dp))
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = "BEST",
                                            color = Color.Black,
                                            fontSize = 7.5.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                                Text(
                                    text = "₹$safeElitePrice/mo",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                                Text(
                                    text = "All PRO + VIP Perks",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Amber300, fontSize = 10.sp)
                                )
                            }
                        }
                    }
                }

                Surface(
                    color = Surface900,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (selectedTier == "ELITE") Amber400.copy(alpha = 0.45f) else Zinc800),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProPerk("100% Ad-Free Experience (Zero Banners)")
                        ProPerk("4-Finger & 5-Finger Pro Claw HUD Layouts")
                        ProPerk("20 Esports Pro Sensitivity Setups & Gyro Presets")
                        ProPerk("Golden PRO Badge & Royal Clan Names")
                        if (selectedTier == "ELITE") {
                            ProPerk("★ ELITE Gold Avatar Crown & Leaderboard Flex")
                            ProPerk("★ Gold-Seal Champion Story Poster (1-Tap Share)")
                            ProPerk("★ Priority Slot Alerts & Exclusive Sunday Lobbies")
                            ProPerk("★ Direct Admin Fast-Track Proof Verification")
                        }
                    }
                }

                if (currentUser.isElite || (currentUser.isPro && selectedTier == "PRO")) {
                    Surface(
                        color = Emerald400.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Emerald400.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val tierName = if (currentUser.isElite) "ELITE CLAN PASS" else "CLUTCHZONE PRO"
                        val activeText = currentUser.proDaysLeft?.let { days ->
                            "$tierName ACTIVE ✓ ($days days remaining)"
                        } ?: "$tierName ACTIVE ✓"
                        Text(
                            activeText,
                            style = MaterialTheme.typography.labelLarge.copy(color = Emerald400),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(14.dp)
                        )
                    }

                    if (billingState.hasActivePro) {
                        OutlinedButton(
                            onClick = onManageSubscription,
                            border = BorderStroke(1.dp, Zinc700),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("pro_manage_subscription_button")
                        ) {
                            Text(
                                "MANAGE IN GOOGLE PLAY",
                                style = MaterialTheme.typography.labelLarge.copy(color = Zinc200)
                            )
                        }
                    }
                } else if (useDirectUpi) {
                    if (hasPendingRequest) {
                        Surface(
                            color = Amber400.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Amber400.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Your ₹$priceINR PRO request is under verification. Once the UTR matches in Admin's PhonePe/GPay history, PRO unlocks automatically for 30 days.",
                                style = MaterialTheme.typography.bodySmall.copy(color = Amber300),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    } else {
                        // Step 1: Pay via PhonePe / GPay / Copy UPI ID
                        Surface(
                            color = Surface900,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    "STEP 1 • PAY ₹$activePriceINR VIA PHONEPE / GPAY",
                                    style = MaterialTheme.typography.labelSmall.copy(color = BrandOrange)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                        Text("UPI ID", style = MaterialTheme.typography.labelSmall.copy(color = Zinc400))
                                        Text(
                                            text = cleanUpiId,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                    Button(
                                        onClick = { onCopyUpi(cleanUpiId, "UPI ID") },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Surface800,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp),
                                        modifier = Modifier.height(48.dp).testTag("pro_copy_upi_button")
                                    ) {
                                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy UPI ID", modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Copy", style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
                                    }
                                }
                                Button(
                                    onClick = { onPayViaUpi(cleanUpiId, activePriceINR) },
                                    colors = primaryBrandButtonColors(),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("pro_pay_upi_intent_button")
                                ) {
                                    Text(
                                        "OPEN PHONEPE / GPAY • PAY ₹$activePriceINR",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }

                        // Step 2: Upload Receipt & Verify UTR (Anti-Fake Check)
                        Surface(
                            color = Surface900,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Zinc800),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    "STEP 2 • UPLOAD PAYMENT RECEIPT & UTR",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Amber300)
                                )
                                Text(
                                    "Duplicate screenshots, edited receipts, or reused UTRs are automatically blocked.",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Zinc400, fontSize = 11.5.sp)
                                )

                                OutlinedButton(
                                    onClick = {
                                        receiptPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    enabled = !uploadingReceipt && !scanningReceipt && !submittingUpi,
                                    border = BorderStroke(1.dp, if (receiptShot != null) Emerald400.copy(alpha = 0.6f) else Zinc700),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("pro_pick_receipt_button")
                                ) {
                                    Icon(Icons.Outlined.Upload, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = when {
                                            uploadingReceipt -> "PROCESSING SCREENSHOT..."
                                            scanningReceipt -> "VERIFYING RECEIPT..."
                                            receiptShot != null -> "CHANGE PAYMENT SCREENSHOT ✓"
                                            else -> "UPLOAD PAYMENT SCREENSHOT"
                                        },
                                        style = MaterialTheme.typography.labelLarge.copy(color = Color.White)
                                    )
                                }

                                val bmp = remember(receiptShot) { ImageUtils.decodeDataUrlBitmap(receiptShot) }
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = "Uploaded payment receipt",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(140.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                }

                                if (receiptResult != null) {
                                    val valid = receiptResult.isGenuineReceipt &&
                                        receiptResult.isSuccessStatus &&
                                        (receiptResult.detectedAmountINR ?: 0) >= activePriceINR
                                    Surface(
                                        color = if (valid) Emerald400.copy(alpha = 0.14f) else Red500.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(
                                            1.dp,
                                            if (valid) Emerald400.copy(alpha = 0.45f) else Red500.copy(alpha = 0.45f)
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = if (valid) {
                                                    "Receipt Verified ✓ • ₹${receiptResult.detectedAmountINR} • UTR ${receiptResult.detectedUtr.ifBlank { "Checked" }}"
                                                } else {
                                                    "Receipt Alert ⚠ • ${receiptResult.summary}"
                                                },
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = if (valid) Emerald400 else Red400
                                                )
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = utrInput,
                                    onValueChange = { utrInput = it.filter { ch -> ch.isLetterOrDigit() }.take(26) },
                                    label = { Text("12-Digit UTR / UPI Ref No") },
                                    placeholder = { Text("e.g. 412345678901") },
                                    singleLine = true,
                                    colors = clutchTextFieldColors(),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("pro_utr_input")
                                )

                                Button(
                                    onClick = { onSubmitUpiRequest(utrInput, receiptShot, selectedTier) },
                                    enabled = !uploadingReceipt && !scanningReceipt && !submittingUpi,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Emerald600,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("pro_submit_upi_button")
                                ) {
                                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (submittingUpi) "CHECKING & SUBMITTING..." else "ACTIVATE $selectedTier (₹$activePriceINR)",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                } else {
                    if (billingState.isPendingPurchase) {
                        Surface(
                            color = Amber400.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Amber400.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Your Google Play payment is pending confirmation. PRO perks will unlock automatically once Google Play confirms it.",
                                style = MaterialTheme.typography.bodySmall.copy(color = Amber300),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Surface(
                        color = Surface900,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Emerald400.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Rounded.VerifiedUser,
                                contentDescription = "Google Play protected billing",
                                tint = Emerald400,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Instant activation via Google Play (UPI, Cards, NetBanking & Play Balance).",
                                style = MaterialTheme.typography.bodySmall.copy(color = Zinc200)
                            )
                        }
                    }

                    Button(
                        onClick = onSubscribeClick,
                        enabled = !billingState.isLoading,
                        colors = primaryBrandButtonColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("pro_pay_secure_button")
                    ) {
                        Icon(
                            Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (billingState.isLoading) "CONNECTING TO PLAY..." else "SUBSCRIBE • $displayPrice",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    OutlinedButton(
                        onClick = onRestorePurchase,
                        enabled = !billingState.isLoading,
                        border = BorderStroke(1.dp, Zinc700),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("pro_restore_purchase_button")
                    ) {
                        Text(
                            text = "RESTORE PURCHASE",
                            style = MaterialTheme.typography.labelLarge.copy(color = Zinc200)
                        )
                    }

                    Text(
                        text = "Monthly subscription bills via Google Play and auto-renews unless cancelled at least 24 hours before renewal in Google Play Store → Subscriptions.",
                        style = MaterialTheme.typography.bodySmall.copy(color = Zinc400, fontSize = 11.sp),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun ProPerk(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(Icons.Rounded.Check, contentDescription = null, tint = Amber400, modifier = Modifier.size(16.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium.copy(color = Zinc200))
    }
}

@Composable
fun NotificationsModal(
    notifications: List<AppNotification>,
    matches: List<MatchItem> = emptyList(),
    onClose: () -> Unit
) {
    var nowMs by remember { mutableStateOf(System.currentTimeMillis()) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(1000L)
            nowMs = System.currentTimeMillis()
        }
    }

    val activeMatches = remember(matches) {
        matches.filter {
            it.status.equals("UPCOMING", ignoreCase = true) ||
                it.status.equals("LIVE", ignoreCase = true)
        }
    }

    Dialog(onDismissRequest = onClose) {
        Surface(
            color = Surface850,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Zinc700),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .heightIn(max = 500.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Outlined.Notifications, contentDescription = null, tint = BrandOrange)
                        Text(
                            "Alerts & Updates",
                            style = MaterialTheme.typography.titleLarge.copy(color = Color.White)
                        )
                    }
                    IconButton(onClick = onClose) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Zinc400)
                    }
                }

                if (notifications.isEmpty() && activeMatches.isEmpty()) {
                    Text(
                        "No notifications yet.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Zinc400),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp)
                    )
                } else {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (activeMatches.isNotEmpty()) {
                            Text(
                                text = "MATCH SCHEDULE & LIVE COUNTDOWN",
                                style = MaterialTheme.typography.labelSmall.copy(color = BrandOrange)
                            )
                            activeMatches.forEach { m ->
                                val startMs = com.example.utils.MatchTimeHelper.parseMatchStartMillis(m.dateTime, nowMs)
                                val countdown = com.example.utils.MatchTimeHelper.formatCountdown(startMs, nowMs)
                                val isLive = m.status.equals("LIVE", ignoreCase = true)
                                Surface(
                                    color = if (isLive) Red600.copy(alpha = 0.14f) else BrandOrangeDim,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isLive) Red500.copy(alpha = 0.5f) else BrandOrange.copy(alpha = 0.45f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = m.title,
                                                style = MaterialTheme.typography.titleSmall.copy(color = Color.White),
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = when {
                                                    isLive -> "LIVE NOW"
                                                    countdown != null -> "⏱ $countdown"
                                                    else -> "UPCOMING"
                                                },
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = if (isLive) Red400 else Amber300,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                        }
                                        Text(
                                            text = "${m.mode} • ${m.map} • ${m.prizeUC} UC • ${m.dateTime}",
                                            style = MaterialTheme.typography.bodySmall.copy(color = Zinc300)
                                        )
                                    }
                                }
                            }
                        }

                        if (notifications.isNotEmpty()) {
                            Text(
                                text = "ACCOUNT & REWARD ALERTS",
                                style = MaterialTheme.typography.labelSmall.copy(color = Zinc400),
                                modifier = Modifier.padding(top = if (activeMatches.isNotEmpty()) 4.dp else 0.dp)
                            )
                        }
                        notifications.forEach { n ->
                            Surface(
                                color = Surface900,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Zinc800),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            n.title,
                                            style = MaterialTheme.typography.titleSmall.copy(color = Color.White),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            n.time,
                                            style = MaterialTheme.typography.bodySmall.copy(color = Zinc500)
                                        )
                                    }
                                    Text(n.body, style = MaterialTheme.typography.bodyMedium.copy(color = Zinc400))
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
fun AdRewardModal(
    timer: Int,
    onClose: () -> Unit,
    onClaim: () -> Unit
) {
    Dialog(onDismissRequest = onClose) {
        Surface(
            color = Surface850,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Surface900)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Outlined.Tv, contentDescription = null, tint = BrandOrange, modifier = Modifier.size(18.dp))
                        Text("Sponsored Ad", style = MaterialTheme.typography.labelLarge.copy(color = Zinc300))
                    }
                    Text(
                        text = if (timer > 0) "Reward in ${timer}s" else "Ready!",
                        style = MaterialTheme.typography.labelLarge.copy(color = BrandOrange)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .background(BrandOrangeDim, RoundedCornerShape(16.dp))
                            .border(1.dp, BrandOrange, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        CoinIcon(modifier = Modifier.size(32.dp))
                    }
                    Text(
                        text = if (timer > 0) "Loading Sponsor Ad..." else "Reward Ready!",
                        style = MaterialTheme.typography.titleLarge.copy(color = Color.White)
                    )
                    Text(
                        text = "Ad revenue funds free BGMI UC giveaways without player deposits.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Zinc400),
                        textAlign = TextAlign.Center
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Surface900)
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onClose,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Surface800,
                            contentColor = Zinc400
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Close", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = onClaim,
                        enabled = timer <= 0,
                        colors = primaryBrandButtonColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("ad_claim_reward_button")
                    ) {
                        Text(
                            if (timer > 0) "WAIT ${timer}S..." else "CLAIM +25 COINS",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PrizeBreakupModal(
    match: MatchItem,
    isJoined: Boolean,
    onClose: () -> Unit,
    onJoinClick: () -> Unit
) {
    val rows = remember(match) {
        match.prizeBreakdown.ifEmpty { buildPrizeBreakup(match.prizeUC) }
    }

    Dialog(onDismissRequest = onClose) {
        Surface(
            color = Surface850,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, Zinc700),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Surface900)
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "PRIZE POOL BREAKUP",
                            style = MaterialTheme.typography.labelSmall.copy(color = BrandOrange)
                        )
                        Text(
                            match.title,
                            style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                        )
                    }
                    IconButton(onClick = onClose) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Zinc400)
                    }
                }

                Column(
                    modifier = Modifier
                        .padding(18.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        color = BrandOrangeDim,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("TOTAL POOL", style = MaterialTheme.typography.labelSmall.copy(color = Zinc400))
                                Text(
                                    "${match.prizeUC} UC",
                                    style = MaterialTheme.typography.displayMedium.copy(color = Color.White)
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Box(
                                    modifier = Modifier
                                        .background(BrandOrange.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        match.winnersLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(color = BrandOrange)
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Entry: ${match.entryCost} Coins",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                                )
                            }
                        }
                    }

                    Surface(
                        color = Surface900,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Zinc800),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            rows.forEachIndexed { idx, row ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        val (bg, fg) = when (idx) {
                                            0 -> Amber400 to Color.Black
                                            1 -> Zinc300 to Color.Black
                                            else -> Surface800 to Zinc300
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .background(bg, RoundedCornerShape(8.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                "${idx + 1}",
                                                style = MaterialTheme.typography.labelSmall.copy(color = fg)
                                            )
                                        }
                                        Text(
                                            row.rank,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = Zinc200,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        )
                                    }
                                    Text(
                                        row.prize,
                                        style = MaterialTheme.typography.titleSmall.copy(color = BrandOrange)
                                    )
                                }
                                if (idx < rows.lastIndex) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(1.dp)
                                            .background(Zinc800)
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Surface900)
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${match.filledSlots}/${match.maxSlots} ${match.slotUnit}",
                        style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                    )
                    Button(
                        onClick = onJoinClick,
                        colors = primaryBrandButtonColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(
                            if (isJoined) "JOINED ✓" else "JOIN (${match.entryCost} COINS)",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LiveCastModal(
    match: MatchItem,
    onClose: () -> Unit
) {
    Dialog(onDismissRequest = onClose) {
        Surface(
            color = Surface850,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Zinc700),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PulsingDot(Red500, 9.dp)
                        Text(
                            "CLUTCHZONE LIVE CAST",
                            style = MaterialTheme.typography.titleSmall.copy(color = Color.White)
                        )
                    }
                    IconButton(onClick = onClose) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Zinc400)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .background(
                            Brush.radialGradient(
                                listOf(BrandOrange.copy(alpha = 0.25f), Surface950)
                            )
                        )
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(BrandOrangeDim, CircleShape)
                                .border(1.5.dp, BrandOrange, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = BrandOrange,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Text(
                            match.title,
                            style = MaterialTheme.typography.titleMedium.copy(color = Color.White),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            "${match.map} • ${match.mode} • ${match.prizeUC} UC",
                            style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Surface900)
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = onClose,
                        colors = primaryBrandButtonColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("CLOSE", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
