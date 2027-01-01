package com.example.ui.modals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserProfile
import com.example.ui.components.ClutchLogo
import com.example.ui.components.clutchTextFieldColors
import com.example.ui.components.primaryBrandButtonColors
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Surface850
import com.example.ui.theme.Surface900
import com.example.ui.theme.Surface950
import com.example.ui.theme.Zinc300
import com.example.ui.theme.Zinc400
import com.example.ui.theme.Zinc800

@Composable
fun BgmiProfileSetupOverlay(
    currentUser: UserProfile,
    saving: Boolean,
    onSave: (ign: String, playerId: String) -> Unit,
    onLogout: () -> Unit
) {
    val initialIgn = remember(currentUser.id) {
        val trimmed = currentUser.ign.trim()
        val isAuto = trimmed.isBlank() ||
            trimmed.equals("PLAYER", ignoreCase = true) ||
            Regex("^PLAYER_[0-9A-F]{4}$", RegexOption.IGNORE_CASE).matches(trimmed)
        if (isAuto) "" else trimmed.uppercase()
    }
    var ign by rememberSaveable(currentUser.id) { mutableStateOf(initialIgn) }
    var playerId by rememberSaveable(currentUser.id) {
        mutableStateOf(currentUser.playerId.filter(Char::isDigit).take(12))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(BrandOrange.copy(alpha = 0.16f), Surface950.copy(alpha = 0.98f)),
                    radius = 950f
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = Surface900,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.4f)),
                shadowElevation = 20.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .background(BrandOrange.copy(alpha = 0.14f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        ClutchLogo(modifier = Modifier.size(42.dp))
                    }

                    Text(
                        text = "COMPLETE BGMI PROFILE",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp
                        ),
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Enter your real BGMI Name (IGN) and 8–12 digit Player ID once to unlock matches, Room IDs & UC rewards.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Zinc400),
                        textAlign = TextAlign.Center
                    )

                    OutlinedTextField(
                        value = ign,
                        onValueChange = { ign = it.uppercase().take(24) },
                        label = { Text("BGMI IGN (e.g. RAVEN_OP)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        colors = clutchTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setup_ign_input")
                    )

                    OutlinedTextField(
                        value = playerId,
                        onValueChange = { playerId = it.filter(Char::isDigit).take(12) },
                        label = { Text("BGMI Player ID (8–12 Digits)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = clutchTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setup_player_id_input")
                    )

                    Surface(
                        color = Surface850,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Zinc800),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = "Fair Play check",
                                tint = Emerald400,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "One Player ID per account. Used to verify your match screenshots & send UC rewards.",
                                style = MaterialTheme.typography.bodySmall.copy(color = Zinc300)
                            )
                        }
                    }

                    Spacer(Modifier.height(2.dp))

                    Button(
                        onClick = { onSave(ign, playerId) },
                        enabled = !saving,
                        colors = primaryBrandButtonColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("setup_save_button")
                    ) {
                        if (saving) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Text(
                                text = "SAVE & ENTER CLUTCHZONE",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    TextButton(
                        onClick = onLogout,
                        enabled = !saving,
                        modifier = Modifier.testTag("setup_logout_button")
                    ) {
                        Text(
                            text = "Use another account (Logout)",
                            style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                        )
                    }
                }
            }
        }
    }
}
