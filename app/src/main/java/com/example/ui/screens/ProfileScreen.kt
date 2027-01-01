package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CoinTransaction
import com.example.data.UserProfile
import com.example.ui.components.clutchTextFieldColors
import com.example.ui.components.formatNumber
import com.example.ui.components.primaryBrandButtonColors
import com.example.ui.theme.Amber300
import com.example.ui.theme.Amber400
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDim
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Red400
import com.example.ui.theme.Red500
import com.example.ui.theme.Red950
import com.example.ui.theme.Surface800
import com.example.ui.theme.Surface850
import com.example.ui.theme.Surface900
import com.example.ui.theme.Zinc200
import com.example.ui.theme.Zinc300
import com.example.ui.theme.Zinc400
import com.example.ui.theme.Zinc500
import com.example.ui.theme.Zinc700
import com.example.ui.theme.Zinc800

@Composable
fun ProfileScreen(
    currentUser: UserProfile,
    proPriceINR: Int,
    elitePriceINR: Int = 99,
    playerCity: String = "",
    transactions: List<CoinTransaction>,
    onUpdateProfile: (ign: String, playerId: String, onDone: () -> Unit) -> Unit,
    onSaveCity: (String) -> Unit = {},
    onOpenAdmin: () -> Unit,
    onOpenPro: () -> Unit,
    onOpenRefer: () -> Unit,
    onOpenReport: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenGuide: () -> Unit = {},
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit,
    contentPadding: PaddingValues
) {
    var editing by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var ign by remember { mutableStateOf(currentUser.ign) }
    var playerId by remember { mutableStateOf(currentUser.playerId) }
    var cityInput by remember { mutableStateOf(playerCity) }

    LaunchedEffect(currentUser.ign, currentUser.playerId, playerCity) {
        ign = currentUser.ign
        playerId = currentUser.playerId
        cityInput = playerCity
    }

    val showAdmin = currentUser.role == "admin"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Header + Edit Form + Stats
        item {
            Surface(
                color = Surface850,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Zinc800),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .background(
                                        if (currentUser.isPro) {
                                            Brush.linearGradient(listOf(Amber400, BrandOrange))
                                        } else {
                                            Brush.linearGradient(listOf(BrandOrange, Color(0xFFC2410C)))
                                        },
                                        RoundedCornerShape(16.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = currentUser.ign.firstOrNull()?.uppercaseChar()?.toString() ?: "P",
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        color = if (currentUser.isPro) Color.Black else Color.White
                                    )
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = currentUser.ign,
                                    style = MaterialTheme.typography.titleLarge.copy(color = Color.White),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = buildString {
                                        append("BGMI ID: ${currentUser.playerId.ifBlank { "Not Set" }}")
                                        if (playerCity.isNotBlank()) append(" • $playerCity")
                                    },
                                    style = MaterialTheme.typography.bodyMedium.copy(color = Zinc400),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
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
                                .clickable { editing = !editing }
                                .testTag("profile_edit_toggle_button")
                        ) {
                            Text(
                                text = if (editing) "Cancel" else "Edit ID",
                                style = MaterialTheme.typography.labelMedium.copy(color = Zinc200),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    AnimatedVisibility(visible = editing) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(Zinc800)
                            )
                            OutlinedTextField(
                                value = ign,
                                onValueChange = { ign = it.uppercase() },
                                label = { Text("BGMI IGN") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                                colors = clutchTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_ign_input")
                            )
                            OutlinedTextField(
                                value = playerId,
                                onValueChange = { playerId = it.filter(Char::isDigit).take(12) },
                                label = { Text("BGMI Player ID") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = clutchTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_player_id_input")
                            )
                            OutlinedTextField(
                                value = cityInput,
                                onValueChange = { cityInput = it.take(24) },
                                label = { Text("City / Clan Tag (Shown on Poster)") },
                                placeholder = { Text("e.g. Nashik • Team Alpha") },
                                singleLine = true,
                                colors = clutchTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_city_input")
                            )
                            Button(
                                onClick = {
                                    onSaveCity(cityInput)
                                    onUpdateProfile(ign, playerId) { editing = false }
                                },
                                colors = primaryBrandButtonColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("profile_save_button")
                            ) {
                                Text("SAVE DETAILS", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatBox(
                            value = currentUser.matchesPlayed.toString(),
                            label = "MATCHES",
                            valueColor = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                        StatBox(
                            value = currentUser.wins.toString(),
                            label = "WINS",
                            valueColor = BrandOrange,
                            modifier = Modifier.weight(1f)
                        )
                        StatBox(
                            value = formatNumber(currentUser.totalCoinsEarned),
                            label = "EARNED",
                            valueColor = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // PRO & Invite Squad cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = Amber400.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Amber400.copy(alpha = 0.42f)),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenPro)
                        .testTag("profile_pro_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WorkspacePremium,
                                contentDescription = null,
                                tint = Amber300,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = when {
                                    currentUser.isElite -> "ELITE PASS"
                                    currentUser.isPro -> "CLUTCHZONE PRO"
                                    else -> "PRO / ELITE"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = Amber300,
                                    fontSize = 11.sp
                                )
                            )
                        }
                        Text(
                            text = when {
                                currentUser.isElite -> "ELITE Active ✓"
                                currentUser.isPro -> "PRO Active • Upgrade ₹$elitePriceINR"
                                else -> "₹$proPriceINR PRO • ₹$elitePriceINR ELITE"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(color = Zinc400),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    color = Emerald500.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.42f)),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenRefer)
                        .testTag("profile_refer_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = null,
                                tint = Emerald400,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "INVITE SQUAD",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = Emerald400,
                                    fontSize = 11.sp
                                )
                            )
                        }
                        Text(
                            text = "+100 Coins/friend",
                            style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                        )
                    }
                }
            }
        }

        // Anti-Cheat Report CTA
        item {
            ActionRowCard(
                title = "ANTI-CHEAT HACKER REPORT",
                subtitle = "Report cheaters & config users",
                icon = Icons.Rounded.Warning,
                accent = Red400,
                bg = Red950.copy(alpha = 0.35f),
                border = Red500.copy(alpha = 0.35f),
                onClick = onOpenReport,
                testTag = "profile_report_card"
            )
        }

        if (showAdmin) {
            item {
                ActionRowCard(
                    title = "Admin Control Dashboard",
                    subtitle = "Matches, Bans, Payouts & Revenue",
                    icon = Icons.Outlined.Shield,
                    accent = BrandOrange,
                    bg = BrandOrangeDim,
                    border = BrandOrange.copy(alpha = 0.45f),
                    onClick = onOpenAdmin,
                    testTag = "profile_admin_card"
                )
            }
        }

        item {
            ActionRowCard(
                title = "App Guide & Benefits (6 Languages)",
                subtitle = "English • हिंदी • मराठी • ಕನ್ನಡ • తెలుగు • தமிழ்",
                icon = Icons.Rounded.Translate,
                accent = Amber400,
                bg = Surface850,
                border = Amber400.copy(alpha = 0.35f),
                onClick = onOpenGuide,
                testTag = "profile_guide_card"
            )
        }

        item {
            ActionRowCard(
                title = "Privacy Policy & Fair Play",
                subtitle = "Rules, data use & account deletion info",
                icon = Icons.Outlined.Policy,
                accent = Zinc300,
                bg = Surface850,
                border = Zinc800,
                onClick = onOpenPrivacy,
                testTag = "profile_privacy_card"
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onLogout,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Surface800,
                        contentColor = Zinc300
                    ),
                    border = BorderStroke(1.dp, Zinc700),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("profile_logout_button")
                ) {
                    Text("LOGOUT", style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    border = BorderStroke(1.dp, Red500.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("profile_delete_account_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteForever,
                        contentDescription = null,
                        tint = Red400,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        " DELETE ACCOUNT",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = Red400,
                            fontSize = 11.sp
                        ),
                        maxLines = 1
                    )
                }
            }
        }

        item {
            Text(
                text = "TRANSACTION HISTORY",
                style = MaterialTheme.typography.titleSmall.copy(
                    color = Zinc300,
                    letterSpacing = 0.8.sp
                )
            )
        }

        if (transactions.isEmpty()) {
            item {
                Surface(
                    color = Surface850,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Zinc800),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No coin transactions yet.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Zinc400),
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(transactions, key = { it.id }) { tx ->
                Surface(
                    color = Surface850,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Zinc800),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tx.title,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = Color.White,
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = tx.date,
                                style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                            )
                        }
                        Text(
                            text = if (tx.amount >= 0) "+${tx.amount}" else "${tx.amount}",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = if (tx.amount >= 0) Emerald400 else Red400
                            )
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Independent community esports platform. Not affiliated with KRAFTON, Inc. No real-money gambling or entry deposits.",
                style = MaterialTheme.typography.bodySmall.copy(color = Zinc500, fontSize = 10.sp),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = Surface850,
            titleContentColor = Color.White,
            textContentColor = Zinc300,
            title = { Text("Delete Account?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "This will initiate permanent deletion of your ClutchZone profile, IGN, coin balance, and match history. Active Google Play subscriptions must also be cancelled in Google Play Store.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Zinc300)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDC2626),
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("confirm_delete_account_button")
                ) {
                    Text("DELETE ACCOUNT", style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel", style = MaterialTheme.typography.labelLarge.copy(color = Zinc400))
                }
            }
        )
    }
}

@Composable
private fun StatBox(
    value: String,
    label: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Surface900,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Zinc800),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = MaterialTheme.typography.titleLarge.copy(color = valueColor))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(color = Zinc400, fontSize = 9.5.sp)
            )
        }
    }
}

@Composable
private fun ActionRowCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    bg: Color,
    border: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, border),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(color = Color.White)
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = accent
            )
        }
    }
}
