package com.example.utils

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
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

    fun startApkDownloadOrOpen(
        context: Context,
        rawUrl: String,
        versionName: String
    ) {
        val url = rawUrl.trim()
        if (!isValidHttpsUrl(url)) {
            Toast.makeText(context, "Invalid update link.", Toast.LENGTH_SHORT).show()
            return
        }

        val uri = Uri.parse(url)
        val looksLikeDirectApk = url.substringBefore("?").endsWith(".apk", ignoreCase = true)

        if (looksLikeDirectApk) {
            try {
                val safeVer = versionName.ifBlank { "latest" }.replace(Regex("[^A-Za-z0-9._-]"), "_")
                val fileName = "Clutch11-v$safeVer.apk"
                val request = DownloadManager.Request(uri)
                    .setTitle("Clutch11 v$safeVer Update")
                    .setDescription("Downloading latest Clutch11 APK...")
                    .setMimeType("application/vnd.android.package-archive")
                    .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                    .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                    .setAllowedOverMetered(true)
                    .setAllowedOverRoaming(true)

                val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
                if (manager != null) {
                    manager.enqueue(request)
                    Toast.makeText(
                        context,
                        "Update download shuru! Notification complete hone par tap karke install karo.",
                        Toast.LENGTH_LONG
                    ).show()
                    return
                }
            } catch (_: Exception) {
                // Fall back to opening the HTTPS URL in the browser.
            }
        }

        try {
            val viewIntent = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(viewIntent)
        } catch (_: Exception) {
            Toast.makeText(context, "Browser open nahi ho paya.", Toast.LENGTH_SHORT).show()
        }
    }
}
