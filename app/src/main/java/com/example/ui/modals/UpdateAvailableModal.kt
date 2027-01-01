package com.example.ui.modals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.ui.components.primaryBrandButtonColors
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDim
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Surface850
import com.example.ui.theme.Surface900
import com.example.ui.theme.Zinc300
import com.example.ui.theme.Zinc400
import com.example.ui.theme.Zinc800

@Composable
fun UpdateAvailableModal(
    currentVersionName: String,
    latestVersionName: String,
    latestVersionCode: Int,
    updateMessage: String,
    isWebsiteUpdate: Boolean = false,
    onUpdateOnPlay: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = Surface850,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(BrandOrangeDim, RoundedCornerShape(16.dp))
                        .border(1.dp, BrandOrange.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = "Update Available",
                        tint = BrandOrange,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "UPDATE AVAILABLE",
                        style = MaterialTheme.typography.titleLarge.copy(color = Color.White)
                    )
                    Surface(
                        color = Surface900,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Zinc800)
                    ) {
                        Text(
                            text = "v$currentVersionName  →  v${latestVersionName.ifBlank { latestVersionCode.toString() }}",
                            style = MaterialTheme.typography.labelSmall.copy(color = Emerald400),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                Text(
                    text = updateMessage.ifBlank {
                        if (isWebsiteUpdate) {
                            "A new version of ClutchZone is ready with the latest features, anti-cheat upgrades, and fixes."
                        } else {
                            "A new version of ClutchZone is available on Google Play with the latest matches and improvements."
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(color = Zinc300),
                    textAlign = TextAlign.Center
                )

                Button(
                    onClick = onUpdateOnPlay,
                    colors = primaryBrandButtonColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("download_update_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (isWebsiteUpdate) "DOWNLOAD UPDATE" else "UPDATE ON GOOGLE PLAY",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("dismiss_update_button")
                ) {
                    Text(
                        text = "Later",
                        style = MaterialTheme.typography.labelLarge.copy(color = Zinc400)
                    )
                }
            }
        }
    }
}
