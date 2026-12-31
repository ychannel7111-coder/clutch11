package com.example.utils

import com.example.data.ClutchDb
import com.example.data.JoinedTeam
import com.example.data.MatchItem
import java.security.MessageDigest
import java.util.Locale

object AntiCheatHelper {

    fun normalizeIgn(raw: String): String =
        raw.trim().uppercase(Locale.US).replace(Regex("\\s+"), " ")

    fun screenshotSha256(dataUrl: String?): String? {
        val raw = dataUrl?.trim()?.takeIf { it.isNotBlank() } ?: return null
        val payload = raw.substringAfter(",", raw)
        if (payload.length < 32) return null
        return try {
            val digest = MessageDigest.getInstance("SHA-256").digest(payload.toByteArray(Charsets.UTF_8))
            digest.joinToString("") { "%02x".format(it) }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Returns the conflicting IGN if any player in [candidatePlayers] is already registered
     * under another team slot in [match].
     */
    fun findDuplicateIgnInMatch(
        match: MatchItem,
        selfUserId: String,
        candidatePlayers: List<String>,
        usersById: Map<String, String> = emptyMap()
    ): String? {
        val cleanCandidates = candidatePlayers.map(::normalizeIgn).filter { it.isNotBlank() }.toSet()
        if (cleanCandidates.isEmpty()) return null

        match.joinedTeams.forEach { (otherUid, otherTeam) ->
            if (otherUid == selfUserId) return@forEach
            val otherIgns = buildSet {
                otherTeam.players.forEach { p ->
                    val n = normalizeIgn(p)
                    if (n.isNotBlank()) add(n)
                }
                usersById[otherUid]?.let { leaderIgn ->
                    val n = normalizeIgn(leaderIgn)
                    if (n.isNotBlank()) add(n)
                }
            }
            val matchConflict = cleanCandidates.firstOrNull { it in otherIgns }
            if (matchConflict != null) return matchConflict
        }
        return null
    }

    /**
     * Returns the conflicting userId if [candidateScreenshot] has the exact same SHA-256
     * as another team's uploaded proof in the same match.
     */
    fun findDuplicateScreenshotUser(
        match: MatchItem,
        selfUserId: String,
        candidateScreenshot: String?
    ): String? {
        val targetHash = screenshotSha256(candidateScreenshot) ?: return null
        return match.joinedTeams.entries.firstOrNull { (uid, team) ->
            uid != selfUserId && screenshotSha256(team.screenshot) == targetHash
        }?.key
    }

    /**
     * Computes live anti-teaming & integrity alerts for a single team inside [match].
     */
    fun computeTeamAlerts(
        match: MatchItem,
        uid: String,
        team: JoinedTeam?,
        db: ClutchDb
    ): List<String> {
        val alerts = mutableListOf<String>()
        val user = db.users.find { it.id == uid }
        val userIgns = buildSet {
            user?.ign?.let { n -> normalizeIgn(n).takeIf { it.isNotBlank() }?.let(::add) }
            team?.players?.forEach { p -> normalizeIgn(p).takeIf { it.isNotBlank() }?.let(::add) }
        }

        // 1. Duplicate screenshot across two different slots in the same match
        if (!team?.screenshot.isNullOrBlank()) {
            val dupUid = findDuplicateScreenshotUser(match, uid, team?.screenshot)
            if (dupUid != null) {
                val dupName = db.users.find { it.id == dupUid }?.ign ?: "another team"
                alerts += "Duplicate screenshot shared with $dupName"
            }
        }

        // 2. Overlapping player IGN across two different slots in the same match
        val usersMap = db.users.associate { it.id to it.ign }
        val dupIgn = findDuplicateIgnInMatch(
            match = match,
            selfUserId = uid,
            candidatePlayers = userIgns.toList(),
            usersById = usersMap
        )
        if (dupIgn != null) {
            alerts += "Player '$dupIgn' appears in multiple slots"
        }

        // 3. Open Teaming or Fair Play reports against any IGN in this squad
        val openReports = db.hackerReports.filter { rep ->
            rep.status == "OPEN" && (
                normalizeIgn(rep.suspectIgn) in userIgns ||
                    userIgns.any { ign -> rep.reason.uppercase(Locale.US).contains(ign) }
                )
        }
        if (openReports.isNotEmpty()) {
            val hasTeaming = openReports.any { it.reason.contains("team", ignoreCase = true) }
            alerts += if (hasTeaming) {
                "Open TEAMING report against this squad"
            } else {
                "Open Fair Play report (${openReports.first().reason})"
            }
        }

        // 4. Repeat co-lobby low-kill win / collusion check across recent matches
        val otherUidsInMatch = match.joinedUserIds.filter { it != uid }
        val suspiciousPartner = otherUidsInMatch.firstOrNull { otherUid ->
            val sharedMatches = db.matches.filter { m ->
                m.joinedUserIds.contains(uid) && m.joinedUserIds.contains(otherUid)
            }
            if (sharedMatches.size < 2) return@firstOrNull false
            val selfRank = team?.rank?.filter(Char::isDigit)?.toIntOrNull()
            val selfKills = team?.kills?.filter(Char::isDigit)?.toIntOrNull()
            val otherTeam = match.joinedTeams[otherUid]
            val otherRank = otherTeam?.rank?.filter(Char::isDigit)?.toIntOrNull()
            val otherKills = otherTeam?.kills?.filter(Char::isDigit)?.toIntOrNull()
            val bothTop3 = (selfRank != null && selfRank in 1..3) && (otherRank != null && otherRank in 1..3)
            val lowKillTop = (selfRank != null && selfRank in 1..2 && (selfKills ?: 99) <= 2) ||
                (otherRank != null && otherRank in 1..2 && (otherKills ?: 99) <= 2)
            bothTop3 || lowKillTop
        }
        if (suspiciousPartner != null) {
            val partnerIgn = db.users.find { it.id == suspiciousPartner }?.ign ?: "another squad"
            alerts += "Frequent co-top finisher with $partnerIgn — verify no teaming"
        }

        return alerts
    }
}
