package br.com.eleoterio.dota2heroacademy.domain.usecase

import br.com.eleoterio.dota2heroacademy.domain.model.DotaItem
import br.com.eleoterio.dota2heroacademy.domain.model.HeroMatchup
import br.com.eleoterio.dota2heroacademy.domain.model.HeroProfile
import kotlin.math.roundToInt

data class DraftSelection(
    val heroId: Int?,
    val itemIds: List<Int?>,
    val neutralItemId: Int?,
    val level: Int = 1
)

data class DraftEstimate(
    val teamA: Int,
    val teamB: Int,
    val sampleGames: Int,
    val matchupPairs: Int,
    val itemDelta: Int
)

class EstimateDraftUseCase {
    private val positionRoles = listOf(
        setOf("Carry"),
        setOf("Mid", "Carry"),
        setOf("Offlane", "Durable"),
        setOf("Support", "Nuker", "Disabler"),
        setOf("Support", "Disabler")
    )

    operator fun invoke(
        teamA: List<DraftSelection>,
        teamB: List<DraftSelection>,
        heroes: Map<Int, HeroProfile>,
        items: Map<Int, DotaItem>,
        matchups: Map<Int, List<HeroMatchup>>
    ): DraftEstimate {
        var matchupPoints = 0f
        var sampleGames = 0
        var pairs = 0
        teamA.forEach { left ->
            val heroA = left.heroId?.let(heroes::get) ?: return@forEach
            teamB.forEach { right ->
                val heroB = right.heroId?.let(heroes::get) ?: return@forEach
                val direct = matchups[heroA.id]?.firstOrNull { it.heroId == heroB.id }
                val reverse = matchups[heroB.id]?.firstOrNull { it.heroId == heroA.id }
                val evidence = when {
                    direct != null && direct.games > 0 -> direct.winRate to direct.games
                    reverse != null && reverse.games > 0 -> (1f - reverse.winRate) to reverse.games
                    else -> null
                } ?: return@forEach
                matchupPoints += (evidence.first - 0.5f) * 100f
                sampleGames += evidence.second
                pairs++
            }
        }

        val matchupAdvantage = if (pairs > 0) matchupPoints / pairs * 0.45f else 0f
        val positionAdvantage = (positionScore(teamA, heroes) - positionScore(teamB, heroes)) * 1.2f
        val synergyAdvantage = (roleCoverage(teamA, heroes) - roleCoverage(teamB, heroes)) * 0.7f
        val levelAdvantage = (levelGrowth(teamA, heroes) - levelGrowth(teamB, heroes)) * 0.025f
        val baseA = (50f + matchupAdvantage + positionAdvantage + synergyAdvantage + levelAdvantage)
            .coerceIn(10f, 90f)
        val itemAdvantage = itemScore(teamA, heroes, items) - itemScore(teamB, heroes, items)
        val withItems = (baseA + itemAdvantage).coerceIn(10f, 90f).roundToInt()
        val withoutItems = baseA.roundToInt()
        return DraftEstimate(
            teamA = withItems,
            teamB = 100 - withItems,
            sampleGames = sampleGames,
            matchupPairs = pairs,
            itemDelta = withItems - withoutItems
        )
    }

    private fun positionScore(team: List<DraftSelection>, heroes: Map<Int, HeroProfile>): Float =
        team.mapIndexedNotNull { index, slot ->
            val hero = slot.heroId?.let(heroes::get) ?: return@mapIndexedNotNull null
            if (hero.roles.any { it in positionRoles[index] }) 1f else -0.25f
        }.sum()

    private fun roleCoverage(team: List<DraftSelection>, heroes: Map<Int, HeroProfile>): Float {
        val roleGroups = team.mapNotNull { slot ->
            val roles = slot.heroId?.let(heroes::get)?.roles.orEmpty()
            roles.firstOrNull { it in setOf("Carry", "Support", "Nuker", "Disabler", "Durable") }
        }.distinct().size
        return roleGroups / 5f
    }

    private fun levelGrowth(team: List<DraftSelection>, heroes: Map<Int, HeroProfile>): Float =
        team.sumOf { slot ->
            val hero = slot.heroId?.let(heroes::get) ?: return@sumOf 0.0
            val gainedAttributes = hero.strengthGain +
                hero.agilityGain +
                hero.intelligenceGain
            gainedAttributes.toDouble() * (slot.level.coerceIn(1, 30) - 1)
        }.toFloat()

    private fun itemScore(
        team: List<DraftSelection>,
        heroes: Map<Int, HeroProfile>,
        items: Map<Int, DotaItem>
    ): Float = team.mapIndexed { index, slot ->
        val equipped = (slot.itemIds + slot.neutralItemId).mapNotNull { it?.let(items::get) }
        val attributeScore = equipped.fold(0f) { score, item ->
            score + item.attributes.entries.fold(0f) { itemTotal, entry ->
                val key = entry.key.lowercase()
                val value = entry.value
                itemTotal + when {
                    "damage" in key -> value * 0.035f
                    "attack_speed" in key -> value * 0.008f
                    "armor" in key -> value * 0.08f
                    "strength" in key || "agility" in key || "intellect" in key -> value * 0.025f
                    "health" in key -> value * 0.0015f
                    "mana" in key -> value * 0.0008f
                    else -> 0f
                }
            }.coerceIn(-1.5f, 2f)
        }
        val roles = slot.heroId?.let(heroes::get)?.roles.orEmpty()
        val itemRoleSynergy = equipped.fold(0f) { score, item ->
            val attributes = item.attributes.keys.joinToString(" ").lowercase()
            val roleFit = roles.any { it in positionRoles[index] }
            score + when {
                roleFit && index <= 2 && ("damage" in attributes || "attack_speed" in attributes) -> 0.12f
                roleFit && index >= 3 && ("mana" in attributes || "regen" in attributes) -> 0.12f
                else -> 0f
            }
        }
        attributeScore + itemRoleSynergy
    }.sum().coerceIn(-8f, 8f)
}
