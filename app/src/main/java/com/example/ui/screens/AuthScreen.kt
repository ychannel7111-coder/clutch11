package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ToastMessage
import com.example.ui.components.ClutchLogo
import com.example.ui.components.ToastOverlay
import com.example.ui.components.clutchTextFieldColors
import com.example.ui.components.primaryBrandButtonColors
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.FacebookBlue
import com.example.ui.theme.GoogleInk
import com.example.ui.theme.GoogleRed
import com.example.ui.theme.Surface900
import com.example.ui.theme.Surface950
import com.example.ui.theme.Zinc400
import com.example.ui.theme.Zinc500
import com.example.ui.theme.Zinc800

@Composable
fun ConnectingScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface950),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            ClutchLogo(modifier = Modifier.size(56.dp))
            Text(
                text = "CONNECTING TO CLUTCH11...",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.White,
                    letterSpacing = 1.sp
                ),
                textAlign = TextAlign.Center
            )
            CircularProgressIndicator(
                color = BrandOrange,
                strokeWidth = 3.dp,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
fun CloudAuthScreen(
    busy: Boolean,
    toast: ToastMessage?,
    onLogin: (email: String, password: String) -> Unit,
    onSignUp: (email: String, password: String, ign: String, playerId: String, onDone: () -> Unit) -> Unit,
    onGoogleLogin: () -> Unit = {},
    onFacebookLogin: () -> Unit = {},
    onOpenPrivacy: () -> Unit = {}
) {
    var isSignup by rememberSaveable { mutableStateOf(false) }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var ign by rememberSaveable { mutableStateOf("") }
    var playerId by rememberSaveable { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(BrandOrange.copy(alpha = 0.14f), Surface950),
                    radius = 900f
                )
            )
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = Surface900,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Zinc800),
                shadowElevation = 16.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ClutchLogo(modifier = Modifier.size(54.dp))
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Color.White)) { append("CLUTCH") }
                            withStyle(SpanStyle(color = BrandOrange)) { append("11") }
                        },
                        style = MaterialTheme.typography.displayMedium.copy(letterSpacing = 1.6.sp)
                    )
                    Text(
                        text = "Play Free BGMI Scrims & Win UC Giveaways",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Zinc400),
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(2.dp))

                    AnimatedVisibility(visible = isSignup) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = ign,
                                onValueChange = { ign = it.uppercase() },
                                label = { Text("BGMI IGN (e.g. RAVEN_OP)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                                colors = clutchTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_ign_input")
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
                                    .testTag("auth_player_id_input")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = clutchTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_email_input")
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password (min 6 chars)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = clutchTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_password_input")
                    )

                    Button(
                        onClick = {
                            if (isSignup) {
                                onSignUp(email, password, ign, playerId) { isSignup = false }
                            } else {
                                onLogin(email, password)
                            }
                        },
                        enabled = !busy,
                        colors = primaryBrandButtonColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("auth_submit_button")
                    ) {
                        if (busy) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Text(
                                text = if (isSignup) "CREATE FREE ACCOUNT (+100 COINS)" else "LOGIN TO CLUTCH11",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = Zinc800)
                        Text(
                            text = "OR FAST LOGIN",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Zinc500,
                                letterSpacing = 0.8.sp
                            )
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f), color = Zinc800)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onGoogleLogin,
                            enabled = !busy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = GoogleInk
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("auth_google_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .background(GoogleRed.copy(alpha = 0.12f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "G",
                                    color = GoogleRed,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                )
                            }
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = "Google",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = GoogleInk,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                        }

                        Button(
                            onClick = onFacebookLogin,
                            enabled = !busy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FacebookBlue,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("auth_facebook_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .background(Color.White.copy(alpha = 0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "f",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                            }
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = "Facebook",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                        }
                    }

                    TextButton(
                        onClick = { isSignup = !isSignup },
                        modifier = Modifier.testTag("auth_toggle_mode_button")
                    ) {
                        Text(
                            text = if (isSignup) "Already have an account? Login" else "New player? Create Free Account",
                            style = MaterialTheme.typography.bodyMedium.copy(color = Zinc400)
                        )
                    }

                    TextButton(
                        onClick = onOpenPrivacy,
                        modifier = Modifier.testTag("auth_privacy_button")
                    ) {
                        Text(
                            text = "Privacy Policy & Fair Play Rules",
                            style = MaterialTheme.typography.bodySmall.copy(color = BrandOrange)
                        )
                    }
                }
            }
        }

        ToastOverlay(
            toast = toast,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 16.dp)
        )
    }
}
