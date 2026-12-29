package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.clutchTextFieldColors
import com.example.ui.components.primaryBrandButtonColors
import com.example.ui.theme.Amber400
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDim
import com.example.ui.theme.Emerald400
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
import com.example.utils.BgmiLauncher

private data class SensiRow(
    val scope: String,
    val camera: Int,
    val ads: Int,
    val gyro: Int
)

private data class SensiPreset(
    val id: String,
    val label: String,
    val subtitle: String,
    val rows: List<SensiRow>
)

private data class WeaponInfo(
    val name: String,
    val category: String,
    val ammo: String,
    val damage: Int,
    val fireRate: Float,
    val rangeScore: Float,
    val bestCombo: String
)

private val SENSI_PRESETS = listOf(
    SensiPreset(
        id = "4f_gyro",
        label = "4F Full Gyro",
        subtitle = "Zero-recoil spray preset for 4-finger claw + always-on gyroscope.",
        rows = listOf(
            SensiRow("TPP No Scope", 120, 110, 350),
            SensiRow("Red Dot / Holo", 55, 50, 320),
            SensiRow("2x Scope", 38, 35, 300),
            SensiRow("3x Scope", 26, 25, 250),
            SensiRow("4x Scope", 20, 18, 210),
            SensiRow("6x (3x Spray)", 15, 14, 160),
            SensiRow("8x Scope", 12, 10, 95)
        )
    ),
    SensiPreset(
        id = "3f_half",
        label = "3F Half Gyro",
        subtitle = "Balanced thumb + claw control with ADS gyroscope assist.",
        rows = listOf(
            SensiRow("TPP No Scope", 110, 100, 280),
            SensiRow("Red Dot / Holo", 48, 45, 250),
            SensiRow("2x Scope", 35, 32, 220),
            SensiRow("3x Scope", 24, 22, 185),
            SensiRow("4x Scope", 18, 16, 155),
            SensiRow("6x (3x Spray)", 14, 12, 120),
            SensiRow("8x Scope", 10, 9, 80)
        )
    ),
    SensiPreset(
        id = "2f_nongyro",
        label = "2F Non-Gyro",
        subtitle = "Classic thumb players — smooth recoil pull without gyroscope.",
        rows = listOf(
            SensiRow("TPP No Scope", 105, 95, 0),
            SensiRow("Red Dot / Holo", 52, 50, 0),
            SensiRow("2x Scope", 38, 34, 0),
            SensiRow("3x Scope", 28, 24, 0),
            SensiRow("4x Scope", 22, 18, 0),
            SensiRow("6x (3x Spray)", 16, 13, 0),
            SensiRow("8x Scope", 12, 10, 0)
        )
    )
)

private val WEAPON_GUIDE = listOf(
    WeaponInfo("M416", "Assault Rifle", "5.56mm", 41, 0.80f, 0.85f, "Compensator • Vertical Grip • Tactical Stock"),
    WeaponInfo("AKM", "Assault Rifle", "7.62mm", 48, 0.72f, 0.65f, "Compensator • Red Dot (Close-Mid Shred)"),
    WeaponInfo("M762 Beryl", "Assault Rifle", "7.62mm", 46, 0.82f, 0.70f, "Compensator • Half/Vertical Grip • Ext. QD"),
    WeaponInfo("SCAR-L", "Assault Rifle", "5.56mm", 41, 0.76f, 0.80f, "Compensator • Angled Grip • 3x/4x Spray"),
    WeaponInfo("UMP45", "SMG", ".45 ACP", 41, 0.84f, 0.50f, "Laser Sight / Vertical Grip • Red Dot"),
    WeaponInfo("DBS", "Shotgun", "12 Gauge", 198, 0.62f, 0.25f, "Best for Close TDM / House Push fights"),
    WeaponInfo("Groza", "Airdrop AR", "7.62mm", 48, 0.90f, 0.68f, "Suppressor • Ext. Quickdraw Mag"),
    WeaponInfo("AWM", "Sniper", ".300 Mag", 105, 0.25f, 1.00f, "Suppressor • Cheek Pad • 8x Scope")
)

private val CHECKLIST_ITEMS = listOf(
    "Do Not Disturb (DND) ON",
    "Brightness 80%+ & Auto-Rotate OFF",
    "Earphones Connected (Footsteps)",
    "Wi-Fi / 5G Signal Stable"
)

@Composable
fun BgmiToolsScreen(
    defaultIgn: String,
    onBack: () -> Unit,
    onCopy: (String, String) -> Unit,
    contentPadding: PaddingValues
) {
    val context = LocalContext.current
    var activeSection by remember { mutableIntStateOf(0) } // 0=Sensi, 1=Guns, 2=Names
    var selectedPresetIdx by remember { mutableIntStateOf(0) }
    var nameInput by remember(defaultIgn) { mutableStateOf(defaultIgn.ifBlank { "ClutchPro" }) }
    val checkedStates = remember { mutableStateListOf(false, false, false, false) }

    val selectedPreset = SENSI_PRESETS[selectedPresetIdx]
    val stylishNames = remember(nameInput) {
        val clean = nameInput.trim().ifBlank { "ClutchPro" }.take(14)
        listOf(
            "々${clean}ッ",
            "乡${clean}亗",
            "么${clean}メ",
            "『${clean}』",
            "父${clean}父",
            "★${clean}★",
            "ツ${clean}乡",
            "乛${clean}乛"
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("tools_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to Home",
                        tint = Zinc100
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "BGMI PRO HUB",
                        style = MaterialTheme.typography.headlineSmall.copy(color = Color.White),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Daily Sensi, Guns, Names & Quick Launch",
                        style = MaterialTheme.typography.bodySmall.copy(color = Zinc400),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    color = BrandOrange,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { BgmiLauncher.openBgmi(context) }
                        .testTag("tools_top_launch_bgmi")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SportsEsports,
                            contentDescription = "Open BGMI",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "PLAY",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        // Section Tabs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ToolTabChip(
                    label = "Sensi",
                    icon = Icons.Rounded.Tune,
                    selected = activeSection == 0,
                    onClick = { activeSection = 0 },
                    modifier = Modifier.weight(1f).testTag("tool_tab_sensi")
                )
                ToolTabChip(
                    label = "Guns",
                    icon = Icons.Rounded.GpsFixed,
                    selected = activeSection == 1,
                    onClick = { activeSection = 1 },
                    modifier = Modifier.weight(1f).testTag("tool_tab_guns")
                )
                ToolTabChip(
                    label = "Names",
                    icon = Icons.Rounded.AutoAwesome,
                    selected = activeSection == 2,
                    onClick = { activeSection = 2 },
                    modifier = Modifier.weight(1f).testTag("tool_tab_names")
                )
            }
        }

        // Active Section Content
        when (activeSection) {
            0 -> {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SENSI_PRESETS.forEachIndexed { idx, preset ->
                            val selected = idx == selectedPresetIdx
                            Surface(
                                color = if (selected) BrandOrangeDim else Surface850,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) BrandOrange else Zinc800
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { selectedPresetIdx = idx }
                                    .testTag("sensi_preset_${preset.id}")
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = preset.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (selected) BrandOrange else Zinc300,
                                            fontSize = 10.5.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Surface(
                        color = Surface850,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Zinc800),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = selectedPreset.subtitle,
                                style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Surface950, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Text("SCOPE", style = MaterialTheme.typography.labelSmall.copy(color = Zinc500), modifier = Modifier.weight(1.7f))
                                Text("CAM", style = MaterialTheme.typography.labelSmall.copy(color = Zinc500), modifier = Modifier.weight(0.75f))
                                Text("ADS", style = MaterialTheme.typography.labelSmall.copy(color = Zinc500), modifier = Modifier.weight(0.75f))
                                Text("GYRO", style = MaterialTheme.typography.labelSmall.copy(color = Zinc500), modifier = Modifier.weight(0.8f))
                            }
                            selectedPreset.rows.forEach { row ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = row.scope,
                                        style = MaterialTheme.typography.bodyMedium.copy(color = Zinc100),
                                        modifier = Modifier.weight(1.7f)
                                    )
                                    Text(
                                        text = "${row.camera}%",
                                        style = MaterialTheme.typography.bodyMedium.copy(color = Zinc300),
                                        modifier = Modifier.weight(0.75f)
                                    )
                                    Text(
                                        text = "${row.ads}%",
                                        style = MaterialTheme.typography.bodyMedium.copy(color = Amber400),
                                        modifier = Modifier.weight(0.75f)
                                    )
                                    Text(
                                        text = if (row.gyro == 0) "OFF" else "${row.gyro}%",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = if (row.gyro == 0) Zinc500 else Emerald400,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        modifier = Modifier.weight(0.8f)
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    val summary = buildString {
                                        appendLine("CLUTCH11 BGMI Sensi (${selectedPreset.label}):")
                                        selectedPreset.rows.forEach {
                                            val g = if (it.gyro == 0) "OFF" else "${it.gyro}%"
                                            appendLine("${it.scope}: Cam ${it.camera}% | ADS ${it.ads}% | Gyro $g")
                                        }
                                    }
                                    onCopy(summary.trim(), "Sensitivity Preset")
                                },
                                colors = primaryBrandButtonColors(),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("copy_sensi_preset")
                            ) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("COPY ${selectedPreset.label.uppercase()}", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            1 -> {
                items(WEAPON_GUIDE, key = { it.name }) { weapon ->
                    Surface(
                        color = Surface850,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Zinc800),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = weapon.name,
                                        style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                                    )
                                    Text(
                                        text = "${weapon.category} • ${weapon.ammo}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .background(BrandOrangeDim, RoundedCornerShape(8.dp))
                                        .border(1.dp, BrandOrange.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "${weapon.damage} DMG",
                                        style = MaterialTheme.typography.labelSmall.copy(color = BrandOrange)
                                    )
                                }
                            }
                            StatBar(label = "Fire Rate", progress = weapon.fireRate, color = Amber400)
                            StatBar(label = "Range", progress = weapon.rangeScore, color = Emerald400)
                            Text(
                                text = "Best Setup: ${weapon.bestCombo}",
                                style = MaterialTheme.typography.bodySmall.copy(color = Zinc300)
                            )
                        }
                    }
                }
            }

            2 -> {
                item {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Enter Your BGMI Name") },
                        singleLine = true,
                        colors = clutchTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("stylish_name_input")
                    )
                }

                items(stylishNames) { styled ->
                    Surface(
                        color = Surface850,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Zinc800),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onCopy(styled, "Stylish Name") }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = styled,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = "Copy stylish name",
                                tint = BrandOrange,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Pre-Match Quick Checklist + Launch BGMI CTA
        item {
            Surface(
                color = Surface900,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .background(Brush.verticalGradient(listOf(Surface850, Surface950)))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "PRE-MATCH CHECKLIST",
                        style = MaterialTheme.typography.labelSmall.copy(color = BrandOrange)
                    )
                    CHECKLIST_ITEMS.forEachIndexed { idx, label ->
                        val checked = checkedStates[idx]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { checkedStates[idx] = !checked }
                                .padding(vertical = 4.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (checked) Emerald400 else Zinc500,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = if (checked) Emerald400 else Zinc300
                                )
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = { BgmiLauncher.openBgmi(context) },
                        colors = primaryBrandButtonColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("tools_bottom_launch_bgmi")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SportsEsports,
                            contentDescription = "Launch BGMI",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("LAUNCH BGMI NOW", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolTabChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) BrandOrange else Surface850,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (selected) BrandOrange else Zinc700),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else Zinc300,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = if (selected) Color.White else Zinc300,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun StatBar(label: String, progress: Float, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(color = Zinc400),
            modifier = Modifier.width(64.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(Surface800)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(color)
            )
        }
    }
}
