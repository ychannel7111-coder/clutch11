package com.example.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.pm.PackageInfoCompat

data class InstalledAppVersion(
    val versionCode: Int,
    val versionName: String
)

object AppUpdateHelper {
    fun getInstalledVersion(context: Context): InstalledAppVersion {
        return try {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            InstalledAppVersion(
                versionCode = PackageInfoCompat.getLongVersionCode(info).toInt(),
                versionName = info.versionName ?: "1.0"
            )
        } catch (_: Exception) {
            InstalledAppVersion(versionCode = 1, versionName = "1.0")
        }
    }

    fun isValidHttpsUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (!trimmed.startsWith("https://", ignoreCase = true) || trimmed.length <= 12) return false
        return try {
            val uri = Uri.parse(trimmed)
            uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()
        } catch (_: Exception) {
            false
        }
    }

    fun isPlayStoreUpdateUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (!isValidHttpsUrl(trimmed)) return false
        val host = Uri.parse(trimmed).host.orEmpty().lowercase()
        return host == "play.google.com" || host.endsWith(".play.google.com")
    }

    fun openUpdateDestination(context: Context, rawUrl: String = "") {
        val trimmed = rawUrl.trim()
        if (isValidHttpsUrl(trimmed) && !isPlayStoreUpdateUrl(trimmed)) {
            try {
                val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(trimmed))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(webIntent)
                return
            } catch (_: Exception) {
                Toast.makeText(context, "Unable to open update page.", Toast.LENGTH_SHORT).show()
                return
            }
        }
        openPlayStoreUpdate(context, trimmed)
    }

    fun openPlayStoreUpdate(context: Context, rawUrl: String = "") {
        val packageName = context.packageName
        val marketUri = Uri.parse("market://details?id=$packageName")
        val fallbackWebUrl = if (isPlayStoreUpdateUrl(rawUrl)) {
            rawUrl.trim()
        } else {
            "https://play.google.com/store/apps/details?id=$packageName"
        }

        try {
            val marketIntent = Intent(Intent.ACTION_VIEW, marketUri)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(marketIntent)
            return
        } catch (_: Exception) {
            // Fall back to Google Play web listing.
        }

        try {
            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(fallbackWebUrl))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(webIntent)
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to open Google Play Store.", Toast.LENGTH_SHORT).show()
        }
    }
}
