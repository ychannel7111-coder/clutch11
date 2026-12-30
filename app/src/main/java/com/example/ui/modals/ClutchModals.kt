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

@Composable
fun JoinSquadModal(
    match: MatchItem,
    currentUser: UserProfile,
    onClose: () -> Unit,
    onConfirm: (teamName: String, players: List<String>) -> Unit
) {
    val playerCount = if (match.mode == "DUO") 2 else 4
    var teamName by remember { mutableStateOf("TEAM ${currentUser.ign}") }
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
                            "${match.mode} REGISTRATION",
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

                OutlinedTextField(
                    value = teamName,
                    onValueChange = { teamName = it.uppercase() },
                    label = { Text("Team Name") },
                    singleLine = true,
                    colors = clutchTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("PLAYERS IGN", style = MaterialTheme.typography.labelSmall.copy(color = Zinc400))
                players.forEachIndexed { i, value ->
                    OutlinedTextField(
                        value = value,
                        onValueChange = { players[i] = it.uppercase() },
                        label = {
                            Text(if (i == 0) "Player 1 (Leader)" else "Player ${i + 1} (Optional)")
                        },
                        singleLine = true,
                        colors = clutchTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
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
                            val clean = players.map { it.trim().uppercase() }.filter { it.isNotBlank() }
                            if (clean.isNotEmpty()) {
                                onConfirm(teamName.trim().ifBlank { currentUser.ign }, clean)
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
                            text = if (aiChecking) "GEMINI VISION ANALYZING..." else "AI VERIFY SCREENSHOT (GEMINI)",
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
                            if (!aiCheckResult.ignMatches) {
                                Text(
                                    text = "⚠ Screenshot IGN does not match your profile IGN.",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Red400)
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
                        if (rank.isNotBlank() && kills.isNotBlank()) {
                            onSubmit(rank, kills, screenshot)
                        }
                    },
                    enabled = !uploading && rank.isNotBlank() && kills.isNotBlank(),
                    colors = primaryBrandButtonColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("proof_submit_button")
                ) {
                    Text("SUBMIT PROOF", style = MaterialTheme.typography.labelLarge)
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
    var playerId by remember(preset) { mutableStateOf(preset.playerId) }
    var matchTitle by remember(preset) { mutableStateOf(preset.matchTitle) }
    val reasons = listOf(
        "Aimbot / Auto-Headshot",
        "ESP / Wallhack",
        "Config / Magic Bullet",
        "Emulator / Teaming"
    )
    var reason by remember { mutableStateOf(reasons.first()) }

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
                            "Report Hacker",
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
                    label = { Text("Suspect BGMI IGN") },
                    singleLine = true,
                    colors = clutchTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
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

                Text("REASON", style = MaterialTheme.typography.labelSmall.copy(color = Zinc400))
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
                        if (ign.isNotBlank()) onSubmit(ign, playerId, matchTitle, reason)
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
    val cleanDownloadUrl = appDownloadUrl.trim().takeIf { AppUpdateHelper.isValidHttpsUrl(it) }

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
                            "\n\nDownload CLUTCH11:\n$cleanDownloadUrl"
                        } else {
                            ""
                        }
                        val text = "Join me on CLUTCH11! Play FREE BGMI Classic & TDM scrims and win UC giveaways. Use code *${currentUser.referralCode}* for +50 Coins!$linkPart"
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
    proPaymentUrl: String,
    onClose: () -> Unit,
    onOpenCheckout: (String) -> Unit,
    onSubmitOrderRef: (String) -> Unit
) {
    var orderRef by remember { mutableStateOf("") }
    val hasSafeCheckout = AppUpdateHelper.isValidHttpsUrl(proPaymentUrl)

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
                            Text("CLUTCH11 PRO", style = MaterialTheme.typography.titleLarge.copy(color = Color.White))
                            Text(
                                "₹$priceINR/month • Feature Pass",
                                style = MaterialTheme.typography.bodySmall.copy(color = Amber300)
                            )
                        }
                    }
                    IconButton(onClick = onClose) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Zinc400)
                    }
                }

                Surface(
                    color = Surface900,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Zinc800),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProPerk("100% Ad-Free Experience (Zero Banners)")
                        ProPerk("4-Finger & 5-Finger Pro Claw HUD Layouts")
                        ProPerk("20 BGMI Esports Pro Players Sensi (Jonathan, Goblin, Scout & more)")
                        ProPerk("Golden PRO Badge, VIP Sensi & Royal Clan Names")
                    }
                }

                if (currentUser.isPro) {
                    Surface(
                        color = Emerald400.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Emerald400.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val activeText = currentUser.proDaysLeft?.let { days ->
                            "CLUTCH11 PRO ACTIVE ✓ ($days din baki)"
                        } ?: "CLUTCH11 PRO ACTIVE ✓"
                        Text(
                            activeText,
                            style = MaterialTheme.typography.labelLarge.copy(color = Emerald400),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else {
                    Surface(
                        color = Surface900,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Emerald400.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.VerifiedUser,
                                    contentDescription = "Verified safe checkout",
                                    tint = Emerald400,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    "PRO lene ke 3 aasaan steps",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = Emerald400,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }

                            ProStepRow("1", "Neeche orange button dabao aur ₹$priceINR pay karo (GPay / PhonePe / Paytm / Card).")
                            ProStepRow("2", "Pay hone ke baad jo Order ID / Message aaye, use neeche likho.")
                            ProStepRow("3", "Green 'Bhejo' button dabao — Admin turant PRO ON kar dega!")

                            if (hasSafeCheckout) {
                                Button(
                                    onClick = { onOpenCheckout(proPaymentUrl) },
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
                                        "1. ₹$priceINR PAY KARO",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            } else {
                                Surface(
                                    color = Amber400.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, Amber400.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        "Abhi online link chalu nahi hai.\nDirect ₹$priceINR pay karke Admin ko apna BGMI name batao — woh 2 second mein PRO ON kar dega!",
                                        style = MaterialTheme.typography.bodySmall.copy(color = Amber300),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        "2. PAY KE BAAD ORDER ID YAHAN LIKHO",
                        style = MaterialTheme.typography.labelSmall.copy(color = Zinc300)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = orderRef,
                            onValueChange = { orderRef = it },
                            placeholder = {
                                Text(
                                    "Order ID likho",
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            singleLine = true,
                            colors = clutchTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pro_order_ref_input")
                        )
                        Button(
                            onClick = { onSubmitOrderRef(orderRef) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Emerald600,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("pro_submit_order_button")
                        ) {
                            Text(
                                "Bhejo",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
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
private fun ProStepRow(stepNumber: String, text: String) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .background(Emerald400.copy(alpha = 0.2f), CircleShape)
                .border(1.dp, Emerald400.copy(alpha = 0.55f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stepNumber,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Emerald400,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(color = Zinc200),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun NotificationsModal(
    notifications: List<AppNotification>,
    onClose: () -> Unit
) {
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
                    .heightIn(max = 460.dp),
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

                if (notifications.isEmpty()) {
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
                            "CLUTCH11 LIVE CAST",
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
