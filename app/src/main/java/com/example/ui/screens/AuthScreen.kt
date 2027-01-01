package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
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
import com.example.BuildConfig
import com.example.R
import com.example.data.ToastMessage
import com.example.ui.components.ClutchLogo
import com.example.ui.components.PulsingDot
import com.example.ui.components.ToastOverlay
import com.example.ui.components.clutchTextFieldColors
import com.example.ui.components.primaryBrandButtonColors
import com.example.ui.theme.Amber300
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDim
import com.example.ui.theme.Emerald400
import com.example.ui.theme.FacebookBlue
import com.example.ui.theme.GoogleInk
import com.example.ui.theme.GoogleRed
import com.example.ui.theme.Surface850
import com.example.ui.theme.Surface900
import com.example.ui.theme.Surface950
import com.example.ui.theme.Zinc300
import com.example.ui.theme.Zinc400
import com.example.ui.theme.Zinc500
import com.example.ui.theme.Zinc800
import kotlinx.coroutines.delay

@Composable
fun ConnectingScreen() {
    val pulseTransition = rememberInfiniteTransition(label = "splash_pulse")
    val glowAlpha by pulseTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.62f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )
    val crestScale by pulseTransition.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "crest_scale"
    )

    val statusMessages = remember {
        listOf(
            "Syncing BGMI Scrim Lobbies...",
            "Verifying Fair Play Shield...",
            "Loading Live Match Countdowns..."
        )
    }
    var statusIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(900L)
            statusIndex = (statusIndex + 1) % statusMessages.size
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface950)
    ) {
        // Atmospheric gamer hero artwork backdrop
        Image(
            painter = painterResource(id = R.drawable.img_gamer_hero_bg_1798568236840),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.36f)
        )

        // Cinematic vignette + tactical HUD corner brackets
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Surface950.copy(alpha = 0.88f),
                            Surface950.copy(alpha = 0.45f),
                            Surface950.copy(alpha = 0.96f)
                        )
                    )
                )
                .drawBehind {
                    val bracketLen = 28.dp.toPx()
                    val pad = 20.dp.toPx()
                    val strokeW = 1.5.dp.toPx()
                    val hudColor = BrandOrange.copy(alpha = 0.28f)
                    // Top-left bracket
                    drawLine(hudColor, Offset(pad, pad), Offset(pad + bracketLen, pad), strokeW)
                    drawLine(hudColor, Offset(pad, pad), Offset(pad, pad + bracketLen), strokeW)
                    // Top-right bracket
                    drawLine(hudColor, Offset(size.width - pad, pad), Offset(size.width - pad - bracketLen, pad), strokeW)
                    drawLine(hudColor, Offset(size.width - pad, pad), Offset(size.width - pad, pad + bracketLen), strokeW)
                    // Subtle center radial ember glow
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(BrandOrange.copy(alpha = glowAlpha * 0.28f), Color.Transparent),
                            center = Offset(size.width / 2f, size.height * 0.42f),
                            radius = size.minDimension * 0.55f
                        ),
                        radius = size.minDimension * 0.55f,
                        center = Offset(size.width / 2f, size.height * 0.42f)
                    )
                }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Esports Edition Tag
            Surface(
                color = Surface900.copy(alpha = 0.82f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PulsingDot(color = BrandOrange, size = 7.dp)
                    Text(
                        text = "PRO BGMI ESPORTS ARENA",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Amber300,
                            letterSpacing = 1.2.sp
                        )
                    )
                }
            }

            // Center Brand Crest Showcase
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.scale(crestScale)
                ) {
                    Surface(
                        color = Surface950,
                        shape = RoundedCornerShape(30.dp),
                        border = BorderStroke(2.dp, BrandOrange.copy(alpha = glowAlpha)),
                        shadowElevation = 24.dp,
                        modifier = Modifier.size(136.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_clutchzone_logo),
                            contentDescription = "ClutchZone Tactical Helmet Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Color.White)) { append("CLUTCH") }
                            withStyle(SpanStyle(color = BrandOrange)) { append("ZONE") }
                        },
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 36.sp,
                            letterSpacing = 2.4.sp
                        )
                    )
                    Text(
                        text = "COMMUNITY SCRIMS & TOURNAMENTS",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = Zinc300,
                            letterSpacing = 1.6.sp
                        ),
                        textAlign = TextAlign.Center
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("Fair Play Shield", "Live Countdowns", "Fast UC").forEach { tag ->
                        Surface(
                            color = Surface850.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Zinc800)
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Zinc400,
                                    fontSize = 10.5.sp
                                ),
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // Bottom Tactical Loading Dock
            Surface(
                color = Surface900.copy(alpha = 0.9f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, Zinc800),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 380.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PulsingDot(color = Emerald400, size = 7.dp)
                            Text(
                                text = "CLOUD SERVER ONLINE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Emerald400,
                                    letterSpacing = 0.8.sp
                                )
                            )
                        }
                        Text(
                            text = "v${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.labelSmall.copy(color = Zinc500)
                        )
                    }

                    LinearProgressIndicator(
                        color = BrandOrange,
                        trackColor = Surface950,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                    )

                    Text(
                        text = statusMessages[statusIndex],
                        style = MaterialTheme.typography.bodySmall.copy(color = Zinc300),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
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
            .background(Surface950)
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_gamer_hero_bg_1798568236840),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.22f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(BrandOrange.copy(alpha = 0.14f), Surface950.copy(alpha = 0.9f)),
                        radius = 950f
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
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
                    Surface(
                        color = Surface950,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.5.dp, BrandOrange.copy(alpha = 0.55f)),
                        shadowElevation = 14.dp,
                        modifier = Modifier.size(78.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_clutchzone_logo),
                            contentDescription = "ClutchZone Tactical Helmet Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Color.White)) { append("CLUTCH") }
                            withStyle(SpanStyle(color = BrandOrange)) { append("ZONE") }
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
                                text = if (isSignup) "CREATE FREE ACCOUNT (+100 COINS)" else "LOGIN TO CLUTCHZONE",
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
