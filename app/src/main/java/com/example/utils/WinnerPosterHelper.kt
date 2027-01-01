package com.example.utils

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object WinnerPosterHelper {

    data class PosterData(
        val matchTitle: String,
        val modeAndMap: String,
        val dateTime: String,
        val teamName: String,
        val squadRoster: String,
        val rank: String,
        val kills: String,
        val prizeUC: Int,
        val referralCode: String,
        val isPro: Boolean = false,
        val isElite: Boolean = false,
        val cityOrClan: String = "",
        val downloadUrl: String = "https://ychannel7111-coder.github.io/clutchzone/"
    )

    fun shareWinnerPoster(context: Context, data: PosterData): Boolean {
        return try {
            val bitmap = renderPosterBitmap(data)
            val posterDir = File(context.cacheDir, "posters").apply { mkdirs() }
            // Keep cache tidy
            posterDir.listFiles()?.forEach { f ->
                if (System.currentTimeMillis() - f.lastModified() > 24 * 60 * 60 * 1000L) {
                    f.delete()
                }
            }
            val file = File(posterDir, "clutch11_winner_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            bitmap.recycle()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val caption = buildString {
                append("🏆 *${data.rank}* in *${data.matchTitle}* on CLUTCHZONE!\n")
                append("Squad: *${data.teamName}* • *${data.kills} Kills* • Prize Pool: *${data.prizeUC} UC*\n")
                if (data.referralCode.isNotBlank()) {
                    append("Use my code *${data.referralCode}* for +50 Welcome Coins!\n")
                }
                append("\nPlay FREE BGMI Scrims:\n${data.downloadUrl}")
            }

            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, caption)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(sendIntent, "Share Winner Poster"))
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun renderPosterBitmap(data: PosterData): Bitmap {
        val w = 1080
        val h = 1350
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)

        val orange = Color.parseColor("#FF5B22")
        val amber = Color.parseColor("#FBBF24")
        val emerald = Color.parseColor("#34D399")
        val darkBgTop = Color.parseColor("#111319")
        val darkBgBot = Color.parseColor("#090A0E")
        val cardBg = Color.parseColor("#151923")
        val muted = Color.parseColor("#A1A1AA")
        val accentGold = if (data.isElite) amber else orange

        // Base gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, 0f, h.toFloat(), darkBgTop, darkBgBot, Shader.TileMode.CLAMP)
        }
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        // Subtle radial glow top-right
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = android.graphics.RadialGradient(
                w * 0.8f, 220f, 650f,
                intArrayOf(Color.argb(95, Color.red(accentGold), Color.green(accentGold), Color.blue(accentGold)), Color.TRANSPARENT),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), glowPaint)

        // Outer HUD border
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            color = Color.argb(120, Color.red(accentGold), Color.green(accentGold), Color.blue(accentGold))
        }
        c.drawRoundRect(RectF(42f, 42f, w - 42f, h - 42f), 40f, 40f, borderPaint)

        // Tactical corner brackets
        val bracketPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 10f
            color = accentGold
            strokeCap = Paint.Cap.ROUND
        }
        val bLen = 64f
        // TL
        c.drawLine(42f, 96f, 42f, 42f + 36f, bracketPaint)
        c.drawLine(78f, 42f, 118f, 42f, bracketPaint)
        // TR
        c.drawLine(w - 118f, 42f, w - 78f, 42f, bracketPaint)
        c.drawLine(w - 42f, 78f, w - 42f, 118f, bracketPaint)
        // BL
        c.drawLine(42f, h - 118f, 42f, h - 78f, bracketPaint)
        c.drawLine(78f, h - 42f, 118f, h - 42f, bracketPaint)
        // BR
        c.drawLine(w - 118f, h - 42f, w - 78f, h - 42f, bracketPaint)
        c.drawLine(w - 42f, h - 118f, w - 42f, h - 78f, bracketPaint)

        // Brand Header
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 54f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        val brandAccentPaint = Paint(brandPaint).apply { color = orange }
        val wClutch = brandPaint.measureText("CLUTCH")
        val w11 = brandAccentPaint.measureText("ZONE")
        val startBrandX = (w - (wClutch + w11)) / 2f
        c.drawText("CLUTCH", startBrandX, 148f, brandPaint)
        c.drawText("ZONE", startBrandX + wClutch, 148f, brandAccentPaint)

        val subHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = amber
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.22f
        }
        c.drawText("OFFICIAL BGMI CHAMPION", w / 2f, 198f, subHeaderPaint)

        // Rank Badge Circle/Pill
        val badgeRect = RectF(w / 2f - 170f, 248f, w / 2f + 170f, 388f)
        val badgeFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                badgeRect.left, badgeRect.top, badgeRect.right, badgeRect.bottom,
                if (data.isElite) Color.parseColor("#F59E0B") else orange,
                if (data.isElite) Color.parseColor("#FDE047") else Color.parseColor("#FF8547"),
                Shader.TileMode.CLAMP
            )
        }
        c.drawRoundRect(badgeRect, 36f, 36f, badgeFill)

        val rankTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (data.isElite) Color.BLACK else Color.WHITE
            textSize = 84f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        c.drawText(data.rank.ifBlank { "#1" }, w / 2f, 348f, rankTextPaint)

        // PRO / ELITE Crown Seal
        if (data.isPro || data.isElite) {
            val sealRect = RectF(w / 2f - 180f, 412f, w / 2f + 180f, 464f)
            val sealBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(45, 251, 191, 36)
            }
            val sealBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2.5f
                color = amber
            }
            c.drawRoundRect(sealRect, 26f, 26f, sealBg)
            c.drawRoundRect(sealRect, 26f, 26f, sealBorder)
            val sealText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = amber
                textSize = 24f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                letterSpacing = 0.08f
            }
            c.drawText(
                if (data.isElite) "★ ELITE CLAN PASS CHAMPION ★" else "★ VERIFIED PRO CHAMPION ★",
                w / 2f, 447f, sealText
            )
        }

        // Team Name
        val teamPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 68f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val clippedTeam = TextUtils.ellipsize(data.teamName.uppercase(), teamPaint, w - 160f, TextUtils.TruncateAt.END).toString()
        c.drawText(clippedTeam, w / 2f, 576f, teamPaint)

        if (data.cityOrClan.isNotBlank()) {
            val cityPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = emerald
                textSize = 28f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            c.drawText("📍 ${data.cityOrClan.uppercase()}", w / 2f, 622f, cityPaint)
        }

        // Stats Card Grid (3 cells: Kills, Prize Pool, Mode)
        val statsTop = 670f
        val statsRect = RectF(78f, statsTop, w - 78f, statsTop + 180f)
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cardBg }
        val cardStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
            color = Color.parseColor("#2A2F3D")
        }
        c.drawRoundRect(statsRect, 28f, 28f, cardPaint)
        c.drawRoundRect(statsRect, 28f, 28f, cardStroke)

        val colW = (w - 156f) / 3f
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2A2F3D")
            strokeWidth = 2f
        }
        c.drawLine(78f + colW, statsTop + 34f, 78f + colW, statsTop + 146f, dividerPaint)
        c.drawLine(78f + colW * 2, statsTop + 34f, 78f + colW * 2, statsTop + 146f, dividerPaint)

        fun drawStatCell(colIdx: Int, label: String, value: String, valueColor: Int) {
            val cx = 78f + colW * colIdx + colW / 2f
            val valPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = valueColor
                textSize = 48f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val safeVal = TextUtils.ellipsize(value, valPaint, colW - 24f, TextUtils.TruncateAt.END).toString()
            c.drawText(safeVal, cx, statsTop + 92f, valPaint)
            val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = muted
                textSize = 22f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                letterSpacing = 0.1f
            }
            c.drawText(label, cx, statsTop + 136f, lblPaint)
        }
        drawStatCell(0, "KILLS", data.kills.ifBlank { "0" }, orange)
        drawStatCell(1, "PRIZE POOL", "${data.prizeUC} UC", amber)
        drawStatCell(2, "VERIFIED", "✓ LIVE", emerald)

        // Match Details Card
        val matchCard = RectF(78f, 886f, w - 78f, 1086f)
        c.drawRoundRect(matchCard, 28f, 28f, cardPaint)
        c.drawRoundRect(matchCard, 28f, 28f, cardStroke)

        val matchLabel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = muted
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.12f
        }
        c.drawText("MATCH DETAILS", 120f, 938f, matchLabel)

        val matchTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 38f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val safeTitle = TextUtils.ellipsize(data.matchTitle, matchTitlePaint, w - 240f, TextUtils.TruncateAt.END).toString()
        c.drawText(safeTitle, 120f, 988f, matchTitlePaint)

        val matchMetaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D4D4D8")
            textSize = 26f
        }
        val safeMeta = TextUtils.ellipsize("${data.modeAndMap} • ${data.dateTime}", matchMetaPaint, w - 240f, TextUtils.TruncateAt.END).toString()
        c.drawText(safeMeta, 120f, 1028f, matchMetaPaint)

        val squadPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = amber
            textSize = 24f
        }
        val safeSquad = TextUtils.ellipsize("Squad: ${data.squadRoster}", squadPaint, w - 240f, TextUtils.TruncateAt.END).toString()
        c.drawText(safeSquad, 120f, 1062f, squadPaint)

        // Bottom CTA Banner
        val ctaRect = RectF(78f, 1134f, w - 78f, 1268f)
        val ctaFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(ctaRect.left, ctaRect.top, ctaRect.right, ctaRect.bottom, Color.parseColor("#1D1412"), Color.parseColor("#171A24"), Shader.TileMode.CLAMP)
        }
        c.drawRoundRect(ctaRect, 28f, 28f, ctaFill)
        c.drawRoundRect(ctaRect, 28f, 28f, borderPaint)

        val ctaTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 32f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        c.drawText("JOIN FREE BGMI SCRIMS & WIN UC", w / 2f, 1188f, ctaTitle)

        val refPart = if (data.referralCode.isNotBlank()) "Code: ${data.referralCode} (+50 Coins)  •  " else ""
        val ctaSub = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = orange
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        c.drawText("${refPart}ychannel7111-coder.github.io/clutchzone", w / 2f, 1234f, ctaSub)

        return bmp
    }
}
