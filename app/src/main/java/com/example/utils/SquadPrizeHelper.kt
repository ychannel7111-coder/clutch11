package com.example.utils

import com.example.data.EconomyConfig
import com.example.data.MatchItem
import com.example.data.UcPack
import com.example.data.UserProfile
import kotlin.math.roundToInt

data class SquadMemberPayout(
    val ign: String,
    val userId: String?,
    val coins: Int,
    val isCaptain: Boolean,
    val isMvp: Boolean
)

data class SquadPayoutPlan(
    val members: List<SquadMemberPayout>,
    val totalCoins: Int,
    val approxUcCost: Float,
    val approxInrCost: Float,
    val safeUserPoolInr: Int,
    val safeProfitInr: Int,
    val isWithinProfitPool: Boolean
)

object SquadPrizeHelper {

    fun estimateCoinsPerUc(ucPacks: List<UcPack>): Float {
        val valid = ucPacks.filter { it.ucAmount > 0 && it.coinCost > 0 }
        if (valid.isEmpty()) return 1000f / 60f
        return valid.minOf { it.coinCost.toFloat() / it.ucAmount.toFloat() }.coerceAtLeast(1f)
    }

    fun computeProfitPoolInr(economy: EconomyConfig, users: List<UserProfile>): Pair<Int, Int> {
        val proMembersCount = users.count { it.isPro }
        val adRev = (economy.totalAdViews * economy.adRatePerViewINR).roundToInt()
        val proRev = proMembersCount * economy.proPriceINR
        val gross = adRev + proRev + economy.sponsorMonthlyINR
        val userPool = ((gross * economy.giveawaySharePercent) / 100f).roundToInt()
        val adminProfit = (gross - userPool).coerceAtLeast(0)
        return userPool to adminProfit
    }

    fun buildSquadSplit(
        match: MatchItem,
        captainUserId: String,
        allUsers: List<UserProfile>,
        economy: EconomyConfig,
        ucPacks: List<UcPack>,
        totalCoins: Int,
        mvpIgn: String?,
        mvpSharePercent: Int = 40
    ): SquadPayoutPlan {
        val safeTotal = totalCoins.coerceAtLeast(0)
        val captain = allUsers.find { it.id == captainUserId }
        val team = match.joinedTeams[captainUserId]

        val rawRoster = team?.players
            ?.map { it.trim() }
            ?.filter { it.isNotBlank() }
            .orEmpty()
            .ifEmpty { listOfNotNull(captain?.ign?.takeIf { it.isNotBlank() } ?: "Captain") }

        // Deduplicate normalized IGNs while preserving order
        val seenNorm = mutableSetOf<String>()
        val roster = rawRoster.filter { ign ->
            seenNorm.add(AntiCheatHelper.normalizeIgn(ign))
        }

        val captainNorm = AntiCheatHelper.normalizeIgn(captain?.ign.orEmpty())
        val resolvedMembers = roster.mapIndexed { idx, ign ->
            val norm = AntiCheatHelper.normalizeIgn(ign)
            val isCap = if (captainNorm.isNotBlank()) norm == captainNorm else idx == 0
            val matchedUser = if (isCap && captain != null) {
                captain
            } else {
                allUsers.find { AntiCheatHelper.normalizeIgn(it.ign) == norm }
            }
            Triple(ign, matchedUser?.id ?: if (isCap) captainUserId else null, isCap)
        }

        val count = resolvedMembers.size.coerceAtLeast(1)
        val normalizedMvp = mvpIgn?.let { AntiCheatHelper.normalizeIgn(it) }?.takeIf { it.isNotBlank() }
        val mvpIndex = if (normalizedMvp != null && count > 1) {
            resolvedMembers.indexOfFirst { AntiCheatHelper.normalizeIgn(it.first) == normalizedMvp }
        } else {
            -1
        }

        val allocations = IntArray(count)
        if (safeTotal > 0) {
            if (mvpIndex >= 0 && count > 1) {
                val clampedPct = mvpSharePercent.coerceIn(25, 70)
                val rawMvp = ((safeTotal * clampedPct) / 100.0).roundToInt()
                val maxForMvp = (safeTotal - (count - 1)).coerceAtLeast(1)
                val mvpCoins = rawMvp.coerceIn(1, maxForMvp)
                val remainder = (safeTotal - mvpCoins).coerceAtLeast(0)
                val othersCount = count - 1
                val baseOther = remainder / othersCount
                var extra = remainder % othersCount

                for (i in 0 until count) {
                    if (i == mvpIndex) {
                        allocations[i] = mvpCoins
                    } else {
                        val bump = if (extra > 0) {
                            extra--
                            1
                        } else 0
                        allocations[i] = baseOther + bump
                    }
                }
            } else {
                val base = safeTotal / count
                var extra = safeTotal % count
                for (i in 0 until count) {
                    val bump = if (extra > 0) {
                        extra--
                        1
                    } else 0
                    allocations[i] = base + bump
                }
            }
        }

        val memberPayouts = resolvedMembers.mapIndexed { idx, (ign, uid, isCap) ->
            SquadMemberPayout(
                ign = ign,
                userId = uid,
                coins = allocations[idx],
                isCaptain = isCap,
                isMvp = idx == mvpIndex
            )
        }

        val coinsPerUc = estimateCoinsPerUc(ucPacks)
        val approxUc = safeTotal / coinsPerUc
        val approxInr = approxUc * 1.25f
        val (poolInr, profitInr) = computeProfitPoolInr(economy, allUsers)
        val isSafe = poolInr <= 0 || approxInr <= poolInr.toFloat()

        return SquadPayoutPlan(
            members = memberPayouts,
            totalCoins = safeTotal,
            approxUcCost = approxUc,
            approxInrCost = approxInr,
            safeUserPoolInr = poolInr,
            safeProfitInr = profitInr,
            isWithinProfitPool = isSafe
        )
    }
}
