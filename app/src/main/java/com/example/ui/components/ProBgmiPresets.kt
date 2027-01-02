package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.Amber300
import com.example.ui.theme.Amber400
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDim
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Purple300
import com.example.ui.theme.Surface800
import com.example.ui.theme.Surface850
import com.example.ui.theme.Surface900
import com.example.ui.theme.Surface950
import com.example.ui.theme.Zinc100
import com.example.ui.theme.Zinc300
import com.example.ui.theme.Zinc400
import com.example.ui.theme.Zinc500
import com.example.ui.theme.Zinc700
import com.example.ui.theme.Zinc800

data class ProSensiRow(
    val scope: String,
    val camera: Int,
    val ads: Int,
    val gyro: Int
)

data class EsportsProProfile(
    val ign: String,
    val role: String,
    val clawType: String,
    val gyroStyle: String,
    val note: String,
    val rows: List<ProSensiRow>
)

private data class HudButtonSpec(
    val label: String,
    val xFrac: Float,
    val yFrac: Float,
    val sizeDp: Float,
    val color: Color
)

private val CyanAccent = Color(0xFF38BDF8)

private fun buildRows(
    noScope: Triple<Int, Int, Int>,
    redDot: Triple<Int, Int, Int>,
    s2x: Triple<Int, Int, Int>,
    s3x: Triple<Int, Int, Int>,
    s4x: Triple<Int, Int, Int>,
    s6x: Triple<Int, Int, Int>,
    s8x: Triple<Int, Int, Int>
): List<ProSensiRow> = listOf(
    ProSensiRow("TPP No Scope", noScope.first, noScope.second, noScope.third),
    ProSensiRow("Red Dot / Holo", redDot.first, redDot.second, redDot.third),
    ProSensiRow("2x Scope", s2x.first, s2x.second, s2x.third),
    ProSensiRow("3x Scope", s3x.first, s3x.second, s3x.third),
    ProSensiRow("4x Scope", s4x.first, s4x.second, s4x.third),
    ProSensiRow("6x (3x Spray)", s6x.first, s6x.second, s6x.third),
    ProSensiRow("8x Scope", s8x.first, s8x.second, s8x.third)
)

val ESPORTS_PRO_PROFILES: List<EsportsProProfile> = listOf(
    EsportsProProfile(
        ign = "JONATHAN",
        role = "Assaulter",
        clawType = "2-Finger",
        gyroStyle = "Full Gyro",
        note = "High close-range gyro for rapid jiggle & hipfire tracing.",
        rows = buildRows(
            Triple(120, 120, 300), Triple(55, 55, 300), Triple(38, 36, 260),
            Triple(28, 25, 240), Triple(20, 18, 200), Triple(15, 13, 140), Triple(12, 10, 90)
        )
    ),
    EsportsProProfile(
        ign = "SouLGoblin",
        role = "Entry Fragger",
        clawType = "5-Finger",
        gyroStyle = "Full Gyro",
        note = "Fast aggressive flicks with tight M416/AUG 3x & 4x sprays.",
        rows = buildRows(
            Triple(135, 125, 400), Triple(62, 56, 380), Triple(42, 38, 340),
            Triple(28, 25, 290), Triple(22, 19, 235), Triple(16, 14, 175), Triple(12, 10, 105)
        )
    ),
    EsportsProProfile(
        ign = "SC0UTOP",
        role = "IGL / Assaulter",
        clawType = "4-Finger",
        gyroStyle = "Full Gyro",
        note = "Classic balanced 4-finger claw suited for mid-range beam sprays.",
        rows = buildRows(
            Triple(118, 110, 325), Triple(52, 48, 300), Triple(36, 34, 275),
            Triple(26, 24, 235), Triple(19, 17, 195), Triple(14, 12, 150), Triple(11, 9, 85)
        )
    ),
    EsportsProProfile(
        ign = "SPOWER",
        role = "Entry Fragger",
        clawType = "5-Finger",
        gyroStyle = "Full Gyro",
        note = "Ultra-high close-quarters gyro built for fast TDM & push fights.",
        rows = buildRows(
            Triple(140, 132, 400), Triple(64, 58, 390), Triple(44, 40, 355),
            Triple(30, 26, 295), Triple(23, 20, 240), Triple(16, 14, 185), Triple(12, 10, 110)
        )
    ),
    EsportsProProfile(
        ign = "SouLMortaL",
        role = "IGL / Support",
        clawType = "4-Finger",
        gyroStyle = "Full Gyro",
        note = "Smooth, controlled sensitivity focused on stable endgame sprays.",
        rows = buildRows(
            Triple(108, 102, 290), Triple(48, 45, 265), Triple(34, 31, 240),
            Triple(24, 21, 205), Triple(18, 16, 170), Triple(13, 11, 130), Triple(10, 9, 80)
        )
    ),
    EsportsProProfile(
        ign = "NEYOO",
        role = "Assaulter",
        clawType = "4-Finger",
        gyroStyle = "Full Gyro",
        note = "Snappy hipfire + balanced 3x/4x recoil control.",
        rows = buildRows(
            Triple(126, 118, 350), Triple(56, 52, 325), Triple(39, 36, 295),
            Triple(27, 24, 250), Triple(21, 18, 210), Triple(15, 13, 160), Triple(11, 10, 95)
        )
    ),
    EsportsProProfile(
        ign = "ZGOD",
        role = "Support / Fragger",
        clawType = "4-Finger",
        gyroStyle = "Full Gyro",
        note = "High consistency preset for AR-DMR hybrid support role.",
        rows = buildRows(
            Triple(120, 114, 330), Triple(54, 50, 310), Triple(37, 34, 280),
            Triple(26, 23, 240), Triple(20, 18, 200), Triple(14, 13, 155), Triple(11, 9, 90)
        )
    ),
    EsportsProProfile(
        ign = "CLUTCHGOD",
        role = "IGL / Assaulter",
        clawType = "4-Finger",
        gyroStyle = "Full Gyro",
        note = "Reliable all-round tournament sensi with quick peek control.",
        rows = buildRows(
            Triple(124, 116, 340), Triple(55, 51, 315), Triple(38, 35, 290),
            Triple(26, 24, 245), Triple(20, 17, 205), Triple(15, 13, 155), Triple(11, 10, 90)
        )
    ),
    EsportsProProfile(
        ign = "ADMINO",
        role = "Assaulter",
        clawType = "4-Finger",
        gyroStyle = "Full Gyro",
        note = "Fast close-mid spray tracking ideal for high-refresh phones.",
        rows = buildRows(
            Triple(130, 122, 375), Triple(60, 54, 350), Triple(41, 37, 315),
            Triple(28, 25, 270), Triple(21, 19, 220), Triple(15, 13, 165), Triple(12, 10, 100)
        )
    ),
    EsportsProProfile(
        ign = "SouLManya",
        role = "IGL",
        clawType = "4-Finger",
        gyroStyle = "Full Gyro",
        note = "Steady mid-range laser preset for call-outs and zone holds.",
        rows = buildRows(
            Triple(116, 108, 320), Triple(52, 48, 295), Triple(36, 33, 265),
            Triple(25, 22, 230), Triple(19, 17, 190), Triple(14, 12, 145), Triple(11, 9, 85)
        )
    ),
    EsportsProProfile(
        ign = "SouLNakul",
        role = "Assaulter",
        clawType = "4-Finger",
        gyroStyle = "Full Gyro",
        note = "Responsive ADS gyro tuned for rapid target switching.",
        rows = buildRows(
            Triple(128, 120, 360), Triple(58, 52, 335), Triple(40, 36, 300),
            Triple(27, 24, 255), Triple(21, 18, 215), Triple(15, 13, 160), Triple(11, 10, 95)
        )
    ),
    EsportsProProfile(
        ign = "SouLAkop",
        role = "Support / Fragger",
        clawType = "5-Finger",
        gyroStyle = "Full Gyro",
        note = "5-finger layout pairing crisp bolt-action shots with fast sprays.",
        rows = buildRows(
            Triple(132, 122, 370), Triple(58, 53, 345), Triple(40, 36, 310),
            Triple(28, 24, 265), Triple(21, 18, 215), Triple(15, 13, 160), Triple(12, 10, 100)
        )
    ),
    EsportsProProfile(
        ign = "SouLRegaltos",
        role = "Assaulter",
        clawType = "4-Finger",
        gyroStyle = "Full Gyro",
        note = "Crisp Red Dot & 3x spraying profile for mobile claw users.",
        rows = buildRows(
            Triple(122, 114, 345), Triple(54, 50, 320), Triple(38, 35, 285),
            Triple(26, 23, 245), Triple(20, 18, 200), Triple(15, 13, 150), Triple(11, 9, 88)
        )
    ),
    EsportsProProfile(
        ign = "SNAX",
        role = "Mid-Range / Burst",
        clawType = "4-Finger",
        gyroStyle = "Full Gyro",
        note = "Famous DP-28 / M416 burst recoil stability setup.",
        rows = buildRows(
            Triple(115, 108, 315), Triple(50, 46, 290), Triple(35, 32, 260),
            Triple(24, 22, 225), Triple(18, 16, 185), Triple(14, 12, 145), Triple(10, 9, 80)
        )
    ),
    EsportsProProfile(
        ign = "SAUMRAJ",
        role = "IGL",
        clawType = "4-Finger",
        gyroStyle = "Full Gyro",
        note = "Balanced tactical sensi for consistent multi-fight control.",
        rows = buildRows(
            Triple(118, 112, 325), Triple(53, 49, 305), Triple(37, 34, 275),
            Triple(25, 23, 235), Triple(19, 17, 195), Triple(14, 12, 150), Triple(11, 9, 85)
        )
    ),
    EsportsProProfile(
        ign = "DeltaPG",
        role = "Fragger",
        clawType = "5-Finger",
        gyroStyle = "Full Gyro",
        note = "Fast 5-finger crouch-shoot + jiggle responsiveness.",
        rows = buildRows(
            Triple(138, 128, 395), Triple(62, 56, 370), Triple(42, 38, 335),
            Triple(29, 25, 280), Triple(22, 19, 230), Triple(16, 14, 175), Triple(12, 10, 102)
        )
    ),
    EsportsProProfile(
        ign = "PUKAR",
        role = "Assaulter",
        clawType = "4-Finger",
        gyroStyle = "Full Gyro",
        note = "Sharp mid-range spray control with smooth tracking.",
        rows = buildRows(
            Triple(125, 118, 355), Triple(57, 52, 330), Triple(39, 36, 295),
            Triple(27, 24, 255), Triple(20, 18, 210), Triple(15, 13, 158), Triple(11, 10, 92)
        )
    ),
    EsportsProProfile(
        ign = "DESTRO",
        role = "IGL / Assaulter",
        clawType = "4-Finger",
        gyroStyle = "Full Gyro",
        note = "Tactical low-jitter recoil control for late-circle clutches.",
        rows = buildRows(
            Triple(119, 110, 330), Triple(52, 48, 305), Triple(36, 33, 275),
            Triple(25, 23, 235), Triple(19, 17, 195), Triple(14, 12, 148), Triple(11, 9, 86)
        )
    ),
    EsportsProProfile(
        ign = "MAC",
        role = "Support",
        clawType = "4-Finger",
        gyroStyle = "Full Gyro",
        note = "Clean long-range DMR & M416 spray balance.",
        rows = buildRows(
            Triple(114, 106, 310), Triple(50, 46, 285), Triple(35, 32, 255),
            Triple(24, 22, 220), Triple(18, 16, 182), Triple(14, 12, 142), Triple(10, 9, 80)
        )
    ),
    EsportsProProfile(
        ign = "MAVI",
        role = "IGL / Frag",
        clawType = "4-Finger",
        gyroStyle = "Full Gyro",
        note = "Signature calm sprays & fast nade/utility positioning.",
        rows = buildRows(
            Triple(116, 108, 318), Triple(51, 47, 295), Triple(35, 33, 268),
            Triple(25, 22, 228), Triple(19, 17, 188), Triple(14, 12, 145), Triple(10, 9, 82)
        )
    )
)

private val FOUR_FINGER_ZONES = listOf(
    HudButtonSpec("FIRE", 0.14f, 0.22f, 44f, BrandOrange),
    HudButtonSpec("PEEK L", 0.27f, 0.24f, 28f, BrandOrange),
    HudButtonSpec("PEEK R", 0.36f, 0.24f, 28f, BrandOrange),
    HudButtonSpec("JOY", 0.15f, 0.72f, 46f, CyanAccent),
    HudButtonSpec("BAG", 0.08f, 0.56f, 24f, CyanAccent),
    HudButtonSpec("SCOPE", 0.86f, 0.22f, 40f, Emerald400),
    HudButtonSpec("CROUCH", 0.78f, 0.42f, 30f, Emerald400),
    HudButtonSpec("JUMP", 0.89f, 0.52f, 32f, Amber400),
    HudButtonSpec("PRONE", 0.80f, 0.74f, 28f, Amber400),
    HudButtonSpec("RELOAD", 0.67f, 0.77f, 26f, Amber400),
    HudButtonSpec("AIM", 0.72f, 0.60f, 30f, Amber400)
)

private val FIVE_FINGER_ZONES = listOf(
    HudButtonSpec("FIRE", 0.12f, 0.22f, 42f, BrandOrange),
    HudButtonSpec("CROUCH", 0.25f, 0.18f, 32f, BrandOrange),
    HudButtonSpec("JUMP", 0.25f, 0.36f, 30f, BrandOrange),
    HudButtonSpec("JOY", 0.14f, 0.73f, 44f, CyanAccent),
    HudButtonSpec("BAG", 0.07f, 0.56f, 22f, CyanAccent),
    HudButtonSpec("SCOPE", 0.88f, 0.18f, 38f, Purple300),
    HudButtonSpec("PEEK L", 0.74f, 0.20f, 28f, Emerald400),
    HudButtonSpec("PEEK R", 0.74f, 0.37f, 28f, Emerald400),
    HudButtonSpec("FIRE 2", 0.88f, 0.40f, 30f, Emerald400),
    HudButtonSpec("PRONE", 0.85f, 0.74f, 28f, Amber400),
    HudButtonSpec("RELOAD", 0.71f, 0.76f, 26f, Amber400),
    HudButtonSpec("AIM", 0.76f, 0.58f, 30f, Amber400)
)

@Composable
fun ProClawLayoutsSection(
    isPro: Boolean,
    onOpenPro: () -> Unit,
    onCopy: (String, String) -> Unit
) {
    var selectedLayout by remember { mutableIntStateOf(0) } // 0 = 4-Finger, 1 = 5-Finger
    val isFiveFinger = selectedLayout == 1
    val zones = if (isFiveFinger) FIVE_FINGER_ZONES else FOUR_FINGER_ZONES
    val title = if (isFiveFinger) "5-FINGER PRO CLAW" else "4-FINGER PRO CLAW"

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Layout Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LayoutToggleChip(
                label = "4-Finger Layout",
                selected = !isFiveFinger,
                locked = !isPro,
                onClick = { selectedLayout = 0 },
                modifier = Modifier
                    .weight(1f)
                    .testTag("layout_chip_4f")
            )
            LayoutToggleChip(
                label = "5-Finger Layout",
                selected = isFiveFinger,
                locked = !isPro,
                onClick = { selectedLayout = 1 },
                modifier = Modifier
                    .weight(1f)
                    .testTag("layout_chip_5f")
            )
        }

        // HUD Diagram Card
        Surface(
            color = Surface850,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Amber400.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = "PRO layout",
                            tint = Amber400,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall.copy(color = Color.White)
                        )
                    }
                    Surface(
                        color = if (isPro) Emerald400.copy(alpha = 0.16f) else Amber400.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = if (isPro) "UNLOCKED" else "PRO ₹49",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isPro) Emerald400 else Amber300,
                                fontSize = 10.sp
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Landscape Phone HUD Blueprint
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(2.0f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Surface950)
                        .border(1.dp, Zinc700, RoundedCornerShape(12.dp))
                ) {
                    val containerW = maxWidth
                    val containerH = maxHeight

                    // Grid lines
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stepX = size.width / 8f
                        val stepY = size.height / 4f
                        for (i in 1..7) {
                            drawLine(
                                color = Zinc800.copy(alpha = 0.55f),
                                start = Offset(stepX * i, 0f),
                                end = Offset(stepX * i, size.height),
                                strokeWidth = 1f
                            )
                        }
                        for (j in 1..3) {
                            drawLine(
                                color = Zinc800.copy(alpha = 0.55f),
                                start = Offset(0f, stepY * j),
                                end = Offset(size.width, stepY * j),
                                strokeWidth = 1f
                            )
                        }
                        // Center crosshair hint
                        drawCircle(
                            color = Zinc500.copy(alpha = 0.45f),
                            radius = 6f,
                            center = Offset(size.width / 2f, size.height / 2f)
                        )
                    }

                    // Control zones (dimmed behind lock for non-PRO)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(if (isPro) 1f else 0.22f)
                    ) {
                        zones.forEach { zone ->
                            val btnSize = zone.sizeDp.dp
                            val xOffset = (containerW * zone.xFrac) - (btnSize / 2)
                            val yOffset = (containerH * zone.yFrac) - (btnSize / 2)
                            Box(
                                modifier = Modifier
                                    .offset(x = xOffset, y = yOffset)
                                    .size(btnSize)
                                    .background(zone.color.copy(alpha = 0.24f), CircleShape)
                                    .border(1.5.dp, zone.color, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = zone.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White,
                                        fontSize = 7.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    if (!isPro) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.45f))
                                .clickable(onClick = onOpenPro),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Locked",
                                    tint = Amber400,
                                    modifier = Modifier.size(30.dp)
                                )
                                Text(
                                    text = "PRO EXCLUSIVE LAYOUT",
                                    style = MaterialTheme.typography.labelLarge.copy(color = Color.White)
                                )
                                Text(
                                    text = "Unlock 4F & 5F HUD blueprints + 20 Pro Sensi",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Amber300),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                if (isPro) {
                    // Finger Color Legend
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LegendPill("L-Index", BrandOrange)
                        LegendPill("L-Thumb", CyanAccent)
                        LegendPill("R-Index", Emerald400)
                        if (isFiveFinger) LegendPill("R-Middle", Purple300)
                        LegendPill("R-Thumb", Amber400)
                    }

                    Surface(
                        color = Surface900,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Zinc800),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "PRO SETUP TIPS",
                                style = MaterialTheme.typography.labelSmall.copy(color = Amber400)
                            )
                            if (isFiveFinger) {
                                TipLine("• Left Index: Fire + Crouch + Jump (instant crouch-shoot)")
                                TipLine("• Right Middle: Scope ADS • Right Index: Peek L/R + Extra Fire")
                                TipLine("• Joystick size: 70–85% • Button transparency: 30–40%")
                                TipLine("• Practice 10 min/day in Training Ground hipfire + jiggle drills.")
                            } else {
                                TipLine("• Left Index: Fire + Peek L/R • Right Index: Scope + Crouch")
                                TipLine("• Left Thumb: Joystick • Right Thumb: Aim, Jump, Prone, Reload")
                                TipLine("• Fire button size: 120–145% • Scope transparency: 35–45%")
                                TipLine("• Set Peek & Open Scope to HOLD for fastest reactions.")
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val summary = if (isFiveFinger) {
                                "CLUTCHZONE 5-Finger Pro Claw Setup:\n" +
                                    "L-Index: Fire + Crouch + Jump\n" +
                                    "L-Thumb: Joystick (75%) + Bag\n" +
                                    "R-Middle: Scope ADS\n" +
                                    "R-Index: Peek L/R + Extra Fire\n" +
                                    "R-Thumb: Aim, Prone, Reload\n" +
                                    "Tip: Transparency 30-40%, Peek & Scope on HOLD."
                            } else {
                                "CLUTCHZONE 4-Finger Pro Claw Setup:\n" +
                                    "L-Index: Fire (130%) + Peek L/R\n" +
                                    "L-Thumb: Joystick + Bag\n" +
                                    "R-Index: Scope + Crouch\n" +
                                    "R-Thumb: Aim, Jump, Prone, Reload\n" +
                                    "Tip: Transparency 35-45%, Peek & Scope on HOLD."
                            }
                            onCopy(summary, title)
                        },
                        colors = primaryBrandButtonColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("copy_claw_layout_button")
                    ) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("COPY $title GUIDE", style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    Button(
                        onClick = onOpenPro,
                        colors = primaryBrandButtonColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("unlock_pro_layouts_button")
                    ) {
                        Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("UNLOCK PRO PASS (₹49)", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun EsportsProSensiSection(
    isPro: Boolean,
    onOpenPro: () -> Unit,
    onCopy: (String, String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var debouncedQuery by remember { mutableStateOf("") }
    LaunchedEffect(searchQuery) {
        delay(250L)
        debouncedQuery = searchQuery
    }
    var filterIdx by remember { mutableIntStateOf(0) } // 0=All, 1=4-Finger, 2=5-Finger, 3=2-Finger
    var expandedIgn by remember { mutableStateOf<String?>(ESPORTS_PRO_PROFILES.first().ign) }

    val filters = listOf("All", "4-Finger", "5-Finger", "2-Finger")
    val filtered = remember(debouncedQuery, filterIdx) {
        val q = debouncedQuery.trim().lowercase()
        ESPORTS_PRO_PROFILES.filter { pro ->
            val matchFilter = filterIdx == 0 || pro.clawType == filters[filterIdx]
            val matchQuery = q.isEmpty() ||
                pro.ign.lowercase().contains(q) ||
                pro.role.lowercase().contains(q)
            matchFilter && matchQuery
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (!isPro) {
            Surface(
                color = Amber400.copy(alpha = 0.12f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Amber400.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = "PRO Pack",
                            tint = Amber400,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "20 BGMI ESPORTS PRO SENSITIVITIES",
                            style = MaterialTheme.typography.titleSmall.copy(color = Color.White)
                        )
                    }
                    Text(
                        text = "Unlock Jonathan, SouLGoblin, SC0UTOP, SPOWER, SouLMortaL & 15 more pro reference presets with ₹49 PRO Pass.",
                        style = MaterialTheme.typography.bodySmall.copy(color = Amber300)
                    )
                    Button(
                        onClick = onOpenPro,
                        colors = primaryBrandButtonColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("unlock_pro_players_button")
                    ) {
                        Text("UNLOCK ALL 20 PROS — ₹49", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Search input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search player (e.g. Jonathan, Goblin)") },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = Zinc400)
            },
            singleLine = true,
            colors = clutchTextFieldColors(),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pro_player_search_input")
        )

        // Claw Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filters.forEachIndexed { idx, label ->
                val selected = filterIdx == idx
                Surface(
                    color = if (selected) BrandOrangeDim else Surface850,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, if (selected) BrandOrange else Zinc800),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable { filterIdx = idx }
                        .testTag("pro_filter_${label.lowercase()}")
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (selected) BrandOrange else Zinc300
                        ),
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Text(
            text = "Reference presets inspired by public esports playstyles — tweak ±10% for your device. Not affiliated with Krafton or players.",
            style = MaterialTheme.typography.bodySmall.copy(color = Zinc500, fontSize = 11.sp)
        )

        filtered.forEach { pro ->
            val isExpanded = isPro && expandedIgn == pro.ign
            Surface(
                color = Surface850,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    1.dp,
                    if (isExpanded) Amber400.copy(alpha = 0.55f) else Zinc800
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        if (isPro) {
                            expandedIgn = if (expandedIgn == pro.ign) null else pro.ign
                        } else {
                            onOpenPro()
                        }
                    }
                    .testTag("pro_card_${pro.ign.lowercase()}")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = pro.ign,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    color = if (pro.clawType == "5-Finger") Purple300.copy(alpha = 0.16f) else BrandOrangeDim,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = pro.clawType,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (pro.clawType == "5-Finger") Purple300 else BrandOrange,
                                            fontSize = 9.5.sp
                                        ),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${pro.role} • ${pro.gyroStyle}",
                                style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                            )
                        }

                        if (isPro) {
                            Icon(
                                imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = "Toggle sensitivity",
                                tint = Amber400
                            )
                        } else {
                            Surface(
                                color = Amber400.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = "Locked",
                                        tint = Amber400,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "PRO",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Amber300,
                                            fontSize = 10.sp
                                        )
                                    )
                                }
                            }
                        }
                    }

                    if (!isPro) {
                        Text(
                            text = "CAM •••%   •   ADS •••%   •   GYRO •••%",
                            style = MaterialTheme.typography.labelSmall.copy(color = Zinc500)
                        )
                    }

                    AnimatedVisibility(visible = isExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = pro.note,
                                style = MaterialTheme.typography.bodySmall.copy(color = Zinc300)
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Surface950, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Text("SCOPE", style = MaterialTheme.typography.labelSmall.copy(color = Zinc500), modifier = Modifier.weight(1.7f))
                                Text("CAM", style = MaterialTheme.typography.labelSmall.copy(color = Zinc500), modifier = Modifier.weight(0.75f))
                                Text("ADS", style = MaterialTheme.typography.labelSmall.copy(color = Zinc500), modifier = Modifier.weight(0.75f))
                                Text("GYRO", style = MaterialTheme.typography.labelSmall.copy(color = Zinc500), modifier = Modifier.weight(0.8f))
                            }
                            pro.rows.forEach { row ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(row.scope, style = MaterialTheme.typography.bodySmall.copy(color = Zinc100), modifier = Modifier.weight(1.7f))
                                    Text("${row.camera}%", style = MaterialTheme.typography.bodySmall.copy(color = Zinc300), modifier = Modifier.weight(0.75f))
                                    Text("${row.ads}%", style = MaterialTheme.typography.bodySmall.copy(color = Amber400), modifier = Modifier.weight(0.75f))
                                    Text("${row.gyro}%", style = MaterialTheme.typography.bodySmall.copy(color = Emerald400, fontWeight = FontWeight.SemiBold), modifier = Modifier.weight(0.8f))
                                }
                            }
                            Button(
                                onClick = {
                                    val text = buildString {
                                        appendLine("CLUTCHZONE PRO — ${pro.ign} (${pro.clawType}, ${pro.gyroStyle}):")
                                        pro.rows.forEach {
                                            appendLine("${it.scope}: Cam ${it.camera}% | ADS ${it.ads}% | Gyro ${it.gyro}%")
                                        }
                                    }.trim()
                                    onCopy(text, "${pro.ign} Sensi")
                                },
                                colors = primaryBrandButtonColors(),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("copy_pro_${pro.ign.lowercase()}")
                            ) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("COPY ${pro.ign.uppercase()} SENSI", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LayoutToggleChip(
    label: String,
    selected: Boolean,
    locked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) Amber400.copy(alpha = 0.16f) else Surface850,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (selected) Amber400 else Zinc800),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (locked) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "PRO locked",
                    tint = Amber400,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = if (selected) Amber300 else Zinc300
                ),
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun LegendPill(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .background(Surface800, RoundedCornerShape(50))
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, CircleShape)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = Zinc100, fontSize = 10.sp),
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun TipLine(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall.copy(color = Zinc300, fontSize = 11.5.sp)
    )
}
