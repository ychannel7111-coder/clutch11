package com.example.ui.modals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.ui.components.primaryBrandButtonColors
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.Surface800
import com.example.ui.theme.Surface850
import com.example.ui.theme.Surface900
import com.example.ui.theme.Zinc300
import com.example.ui.theme.Zinc400
import com.example.ui.theme.Zinc800

@Composable
fun PrivacyPolicyModal(onClose: () -> Unit) {
    Dialog(onDismissRequest = onClose) {
        Surface(
            color = Surface850,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Zinc800),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Surface900)
                        .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Policy,
                            contentDescription = null,
                            tint = BrandOrange,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Privacy Policy & Fair Play",
                            style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                        )
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("privacy_close_button")) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close privacy policy",
                            tint = Zinc300
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PolicySection(
                        title = "1. Community Platform Disclaimer",
                        body = "ClutchZone is an independent esports community app. It is not affiliated with, endorsed by, or sponsored by KRAFTON, Inc. or BGMI."
                    )
                    PolicySection(
                        title = "2. No Real-Money Gambling",
                        body = "Matches use free virtual coins earned through daily check-ins, rewarded ads, and referrals. There are no real-money match entry deposits or wagering."
                    )
                    PolicySection(
                        title = "3. Data We Collect",
                        body = "We store your email (for login), BGMI IGN, Player ID, match entries, coin transaction history, and screenshots you voluntarily upload for result verification. We do not access your contacts or full photo library."
                    )
                    PolicySection(
                        title = "4. Ads & Optional PRO Membership",
                        body = "ClutchZone displays Google AdMob rewarded and banner ads to support free community tournaments. Optional PRO memberships are billed securely through Google Play Billing and can be cancelled anytime in Google Play Store."
                    )
                    PolicySection(
                        title = "5. Anti-Cheat & Fair Play",
                        body = "Emulators (in mobile lobbies), hacks, config files, same-network multi-squad teaming, and edited screenshots lead to permanent Player ID bans and forfeited rewards. One-way anonymized network hashes may be checked during match entry strictly to prevent teaming (raw IPs are never stored)."
                    )
                    PolicySection(
                        title = "6. Account & Data Deletion",
                        body = "You can permanently delete your account directly from Profile → Delete Account inside the app, or request deletion online at any time."
                    )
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
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("privacy_accept_button")
                    ) {
                        Text("UNDERSTOOD", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun PolicySection(title: String, body: String) {
    Surface(
        color = Surface800,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Zinc800),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(color = BrandOrange)
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall.copy(color = Zinc300)
            )
        }
    }
}
