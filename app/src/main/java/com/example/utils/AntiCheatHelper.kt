package com.example.utils

import com.example.data.ClutchDb
import com.example.data.JoinedTeam
import com.example.data.MatchItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.TimeUnit

data class CollusionPairAlert(
    val uidA: String,
    val uidB: String,
    val labelA: String,
    val labelB: String,
    val reason: String
)

object AntiCheatHelper {

    private val netClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(2500, TimeUnit.MILLISECONDS)
            .readTimeout(2500, TimeUnit.MILLISECONDS)
            .callTimeout(3000, TimeUnit.MILLISECONDS)
            .build()
    }

    fun normalizeIgn(raw: String): String =
        raw.trim().uppercase(Locale.US).replace(Regex("\\s+"), " ")

    /**
     * Computes a one-way salted 8-character hash of the player's current public IP
     * for same-Wi-Fi / hotspot anti-teaming checks without ever storing raw IP addresses.
     */
    suspend fun fetchAnonymizedNetworkTag(matchId: String): String = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder()
                .url("https://api.ipify.org?format=text")
                .get()
                .build()
            netClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext ""
                val ip = resp.body?.string()?.trim().orEmpty()
                if (ip.length < 7 || ip.length > 64) return@withContext ""
                val digest = MessageDigest.getInstance("SHA-256")
                    .digest("c11_${matchId}_$ip".toByteArray(Charsets.UTF_8))
                digest.take(4).joinToString("") { "%02X".format(it) }
            }
        } catch (_: Exception) {
            ""
        }
    }

    fun findSameNetworkUser(match: MatchItem, selfUserId: String, netTag: String): String? {
        if (netTag.isBlank()) return null
        return match.joinedTeams.entries.firstOrNull { (uid, team) ->
            uid != selfUserId && team.networkTag.isNotBlank() && team.networkTag.equals(netTag, ignoreCase = true)
        }?.key
    }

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

    private fun teamIgnsFor(uid: String, team: JoinedTeam?, usersById: Map<String, String>): Set<String> = buildSet {
        usersById[uid]?.let { normalizeIgn(it).takeIf(String::isNotBlank)?.let(::add) }
        team?.players?.forEach { normalizeIgn(it).takeIf(String::isNotBlank)?.let(::add) }
    }

    private fun historicalSquadCircleFor(
        uid: String,
        candidateIgns: Set<String>,
        excludeMatchId: String,
        db: ClutchDb
    ): Set<String> {
        val usersById = db.users.associate { it.id to it.ign }
        val circle = mutableSetOf<String>()
        db.matches.forEach { m ->
            if (m.id == excludeMatchId) return@forEach
            m.joinedTeams.forEach { (otherUid, team) ->
                val squadIgns = teamIgnsFor(otherUid, team, usersById)
                if (otherUid == uid || squadIgns.any { it in candidateIgns }) {
                    circle.addAll(squadIgns)
                }
            }
        }
        return circle
    }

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
            val otherIgns = teamIgnsFor(otherUid, otherTeam, usersById)
            val matchConflict = cleanCandidates.firstOrNull { it in otherIgns }
            if (matchConflict != null) return matchConflict
        }
        return null
    }

    fun findFriendCollusionConflict(
        match: MatchItem,
        selfUserId: String,
        candidatePlayers: List<String>,
        db: ClutchDb
    ): String? {
        val usersById = db.users.associate { it.id to it.ign }
        val selfIgns = buildSet {
            usersById[selfUserId]?.let { normalizeIgn(it).takeIf(String::isNotBlank)?.let(::add) }
            candidatePlayers.forEach { normalizeIgn(it).takeIf(String::isNotBlank)?.let(::add) }
        }
        val selfCircle = historicalSquadCircleFor(selfUserId, selfIgns, match.id, db)

        for (otherUid in match.joinedUserIds) {
            if (otherUid == selfUserId) continue
            val otherTeam = match.joinedTeams[otherUid]
            val otherIgns = teamIgnsFor(otherUid, otherTeam, usersById)
            val otherCircle = historicalSquadCircleFor(otherUid, otherIgns, match.id, db)

            val sharedPastFriend = (selfCircle intersect otherIgns).firstOrNull()
                ?: (otherCircle intersect selfIgns).firstOrNull()
            if (sharedPastFriend != null) {
                return "Anti-Collusion Lock: Past teammate '$sharedPastFriend' is linked with another squad already in this lobby."
            }

            val repeatTopCoFinishCount = db.matches.count { past ->
                if (past.id == match.id) return@count false
                if (!past.joinedUserIds.contains(selfUserId) || !past.joinedUserIds.contains(otherUid)) return@count false
                val r1 = past.joinedTeams[selfUserId]?.rank?.filter(Char::isDigit)?.toIntOrNull()
                val r2 = past.joinedTeams[otherUid]?.rank?.filter(Char::isDigit)?.toIntOrNull()
                (r1 != null && r1 in 1..3) && (r2 != null && r2 in 1..3)
            }
            if (repeatTopCoFinishCount >= 2) {
                return "Anti-Collusion Lock: Frequent co-top finisher pair detected in this lobby. Join another match."
            }
        }
        return null
    }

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

    fun findColludingPairsInMatch(match: MatchItem, db: ClutchDb): List<CollusionPairAlert> {
        val usersById = db.users.associate { it.id to it.ign }
        val uids = match.joinedUserIds
        if (uids.size < 2) return emptyList()

        val pairs = mutableListOf<CollusionPairAlert>()
        for (i in 0 until uids.size) {
            for (j in i + 1 until uids.size) {
                val uidA = uids[i]
                val uidB = uids[j]
                val teamA = match.joinedTeams[uidA]
                val teamB = match.joinedTeams[uidB]
                val ignsA = teamIgnsFor(uidA, teamA, usersById)
                val ignsB = teamIgnsFor(uidB, teamB, usersById)
                val labelA = "Slot #${i + 1} (${teamA?.teamName?.ifBlank { usersById[uidA] } ?: usersById[uidA] ?: "Team A"})"
                val labelB = "Slot #${j + 1} (${teamB?.teamName?.ifBlank { usersById[uidB] } ?: usersById[uidB] ?: "Team B"})"

                val reasons = mutableListOf<String>()

                if (teamA?.networkTag?.isNotBlank() == true &&
                    teamA.networkTag.equals(teamB?.networkTag, ignoreCase = true)
                ) {
                    reasons += "Same Wi-Fi / Hotspot network in same match"
                }

                val hashA = screenshotSha256(teamA?.screenshot)
                val hashB = screenshotSha256(teamB?.screenshot)
                if (hashA != null && hashA == hashB) {
                    reasons += "Identical winner screenshot shared"
                }

                val overlapNow = (ignsA intersect ignsB).firstOrNull()
                if (overlapNow != null) {
                    reasons += "Shared IGN '$overlapNow' in both slots"
                }

                val circleA = historicalSquadCircleFor(uidA, ignsA, match.id, db)
                val circleB = historicalSquadCircleFor(uidB, ignsB, match.id, db)
                val sharedPast = (circleA intersect ignsB).firstOrNull() ?: (circleB intersect ignsA).firstOrNull()
                if (sharedPast != null) {
                    reasons += "Past squadmates (linked via $sharedPast)"
                }

                val sharedMatchCount = db.matches.count { m ->
                    m.joinedUserIds.contains(uidA) && m.joinedUserIds.contains(uidB)
                }
                val rA = teamA?.rank?.filter(Char::isDigit)?.toIntOrNull()
                val rB = teamB?.rank?.filter(Char::isDigit)?.toIntOrNull()
                if (sharedMatchCount >= 2 && rA != null && rA in 1..3 && rB != null && rB in 1..3) {
                    reasons += "Joined $sharedMatchCount matches together & both Top 3"
                }

                val linkedReport = db.hackerReports.firstOrNull { rep ->
                    rep.status == "OPEN" && (
                        (ignsA.any { normalizeIgn(rep.suspectIgn) == it } &&
                            ignsB.any { rep.reason.uppercase(Locale.US).contains(it) }) ||
                            (ignsB.any { normalizeIgn(rep.suspectIgn) == it } &&
                                ignsA.any { rep.reason.uppercase(Locale.US).contains(it) })
                        )
                }
                if (linkedReport != null) {
                    reasons += "Reported together for teaming/location sharing"
                }

                if (reasons.isNotEmpty()) {
                    pairs += CollusionPairAlert(
                        uidA = uidA,
                        uidB = uidB,
                        labelA = labelA,
                        labelB = labelB,
                        reason = reasons.joinToString(" • ")
                    )
                }
            }
        }
        return pairs
    }

    fun computeTeamAlerts(
        match: MatchItem,
        uid: String,
        team: JoinedTeam?,
        db: ClutchDb
    ): List<String> {
        val alerts = mutableListOf<String>()
        val usersById = db.users.associate { it.id to it.ign }
        val userIgns = teamIgnsFor(uid, team, usersById)

        if (team?.networkTag?.isNotBlank() == true) {
            val sameNetUid = findSameNetworkUser(match, uid, team.networkTag)
            if (sameNetUid != null) {
                val otherName = usersById[sameNetUid] ?: "another squad"
                alerts += "Same Wi-Fi / Hotspot network as $otherName"
            }
        }

        if (!team?.screenshot.isNullOrBlank()) {
            val dupUid = findDuplicateScreenshotUser(match, uid, team?.screenshot)
            if (dupUid != null) {
                val dupName = usersById[dupUid] ?: "another team"
                alerts += "Duplicate screenshot shared with $dupName"
            }
        }

        val dupIgn = findDuplicateIgnInMatch(
            match = match,
            selfUserId = uid,
            candidatePlayers = userIgns.toList(),
            usersById = usersById
        )
        if (dupIgn != null) {
            alerts += "Player '$dupIgn' appears in multiple slots"
        }

        val openReports = db.hackerReports.filter { rep ->
            rep.status == "OPEN" && (
                normalizeIgn(rep.suspectIgn) in userIgns ||
                    userIgns.any { ign -> rep.reason.uppercase(Locale.US).contains(ign) }
                )
        }
        if (openReports.size >= 2) {
            alerts += "MULTI-PLAYER ALERT: ${openReports.size} players reported this squad!"
        } else if (openReports.isNotEmpty()) {
            val hasTeaming = openReports.any {
                it.reason.contains("team", ignoreCase = true) ||
                    it.reason.contains("location", ignoreCase = true)
            }
            alerts += if (hasTeaming) {
                "Open TEAMING / LOCATION SHARING report"
            } else {
                "Open Fair Play report (${openReports.first().reason})"
            }
        }

        val pairReasons = findColludingPairsInMatch(match, db)
            .filter { it.uidA == uid || it.uidB == uid }
            .map { pair ->
                val partnerLabel = if (pair.uidA == uid) pair.labelB else pair.labelA
                "Linked with $partnerLabel: ${pair.reason}"
            }
        alerts.addAll(pairReasons)

        return alerts.distinct()
    }
}
