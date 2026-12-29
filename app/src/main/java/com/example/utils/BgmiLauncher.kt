package com.example.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object BgmiLauncher {
    const val BGMI_PACKAGE = "com.pubg.imobile"

    fun openBgmi(context: Context): Boolean {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(BGMI_PACKAGE)
        return if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
            true
        } else {
            Toast.makeText(
                context,
                "BGMI app is phone par install nahi mila",
                Toast.LENGTH_SHORT
            ).show()
            try {
                val storeIntent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("market://details?id=$BGMI_PACKAGE")
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(storeIntent)
            } catch (_: Exception) {
                // Ignore if no app store handler is available.
            }
            false
        }
    }
}
