package com.example.ui.components

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.Surface950
import com.example.ui.theme.Zinc800
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

private val ADMOB_UNIT_ID_REGEX = Regex("^ca-app-pub-\\d{16}/\\d{10}$")

fun isValidAdMobUnitId(rawId: String): Boolean {
    return ADMOB_UNIT_ID_REGEX.matches(rawId.trim())
}

/**
 * Policy-safe Google AdMob Banner slot placed above the bottom navigation bar.
 * Strictly hidden for PRO users and Admin screens by the caller.
 */
@Composable
fun AdMobBannerSlot(
    adUnitId: String,
    modifier: Modifier = Modifier
) {
    val cleanId = adUnitId.trim()
    if (!isValidAdMobUnitId(cleanId) || LocalInspectionMode.current) return

    val context = LocalContext.current
    val adView = remember(context, cleanId) {
        try {
            AdView(context).apply {
                setAdSize(AdSize.BANNER)
                this.adUnitId = cleanId
                loadAd(AdRequest.Builder().build())
            }
        } catch (e: Exception) {
            Log.w("AdMobBannerSlot", "Banner init skipped: ${e.message}")
            null
        }
    }

    if (adView == null) return

    DisposableEffect(adView) {
        onDispose {
            try {
                adView.destroy()
            } catch (_: Exception) {
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Surface950)
            .testTag("admob_banner_slot"),
        contentAlignment = Alignment.Center
    ) {
        HorizontalDivider(
            color = Zinc800,
            thickness = 1.dp,
            modifier = Modifier.align(Alignment.TopCenter)
        )
        AndroidView(
            factory = { adView },
            modifier = Modifier
                .padding(vertical = 4.dp)
                .height(50.dp)
        )
    }
}
