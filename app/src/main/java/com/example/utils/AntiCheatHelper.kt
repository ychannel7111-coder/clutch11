package com.example.utils

import com.example.data.ClutchDb
import com.example.data.JoinedTeam
import com.example.data.MatchItem
import java.security.MessageDigest
import java.util.Locale

data class CollusionPairAlert(
    val uidA: String,
    val uidB: String,
    val labelA: String,
    val labelB: String,
    val reason: String
)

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

    private fun teamIgnsFor(uid: String, team: JoinedTeam?, usersById: Map<String, String>): Set<String> = buildSet {
        usersById[uid]?.let { normalizeIgn(it).takeIf(String::isNotBlank)?.let(::add) }
        team?.players?.forEach { normalizeIgn(it).takeIf(String::isNotBlank)?.let(::add) }
    }

    /**
     * Collects all IGNs that [uid] or [candidateIgns] have played alongside on the SAME squad
     * across previous matches in [db].
     */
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
            val otherIgns = teamIgnsFor(otherUid, otherTeam, usersById)
            val matchConflict = cleanCandidates.firstOrNull { it in otherIgns }
            if (matchConflict != null) return matchConflict
        }
        return null
    }

    /**
     * Checks if [selfUserId] / [candidatePlayers] share past-squad teammate history OR
     * repeat Top-3 co-lobby collusion history with an existing squad in [match].
     * Returns a user-facing rejection reason if strict collusion lock triggers.
     */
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

            // 1. Past teammates splitting into 2 separate squads in the same lobby
            val sharedPastFriend = (selfCircle intersect otherIgns).firstOrNull()
                ?: (otherCircle intersect selfIgns).firstOrNull()
            if (sharedPastFriend != null) {
                return "Anti-Collusion Lock: Past teammate '$sharedPastFriend' is linked with another squad already in this lobby."
            }

            // 2. Two squads that co-played >= 2 earlier matches AND both finished Top 3 together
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
     * Detects pairs of squads inside [match] showing signs of 8-man collusion / location sharing.
     */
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

                // Duplicate proof screenshot
                val hashA = screenshotSha256(teamA?.screenshot)
                val hashB = screenshotSha256(teamB?.screenshot)
                if (hashA != null && hashA == hashB) {
                    reasons += "Identical winner screenshot shared"
                }

                // Overlapping current roster IGN
                val overlapNow = (ignsA intersect ignsB).firstOrNull()
                if (overlapNow != null) {
                    reasons += "Shared IGN '$overlapNow' in both slots"
                }

                // Shared past-match teammate history (8-player split squads)
                val circleA = historicalSquadCircleFor(uidA, ignsA, match.id, db)
                val circleB = historicalSquadCircleFor(uidB, ignsB, match.id, db)
                val sharedPast = (circleA intersect ignsB).firstOrNull() ?: (circleB intersect ignsA).firstOrNull()
                if (sharedPast != null) {
                    reasons += "Past squadmates (linked via $sharedPast)"
                }

                // Frequent co-lobby + Top-3 finish
                val sharedMatchCount = db.matches.count { m ->
                    m.joinedUserIds.contains(uidA) && m.joinedUserIds.contains(uidB)
                }
                val rA = teamA?.rank?.filter(Char::isDigit)?.toIntOrNull()
                val rB = teamB?.rank?.filter(Char::isDigit)?.toIntOrNull()
                if (sharedMatchCount >= 2 && rA != null && rA in 1..3 && rB != null && rB in 1..3) {
                    reasons += "Joined $sharedMatchCount matches together & both Top 3"
                }

                // Open report naming both squads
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
        val usersById = db.users.associate { it.id to it.ign }
        val userIgns = teamIgnsFor(uid, team, usersById)

        // 1. Duplicate screenshot across two different slots in the same match
        if (!team?.screenshot.isNullOrBlank()) {
            val dupUid = findDuplicateScreenshotUser(match, uid, team?.screenshot)
            if (dupUid != null) {
                val dupName = usersById[dupUid] ?: "another team"
                alerts += "Duplicate screenshot shared with $dupName"
            }
        }

        // 2. Overlapping player IGN across two different slots in the same match
        val dupIgn = findDuplicateIgnInMatch(
            match = match,
            selfUserId = uid,
            candidatePlayers = userIgns.toList(),
            usersById = usersById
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

        // 4. Pairwise collusion flags involving this team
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
