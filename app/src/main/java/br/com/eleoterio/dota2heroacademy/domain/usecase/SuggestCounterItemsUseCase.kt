package br.com.eleoterio.dota2heroacademy.domain.usecase

import br.com.eleoterio.dota2heroacademy.domain.model.DotaItem
import br.com.eleoterio.dota2heroacademy.domain.model.HeroMatchup
import br.com.eleoterio.dota2heroacademy.domain.model.HeroProfile

data class CounterItemSuggestion(
    val item: DotaItem,
    val probabilityGain: Int,
    val valuePerThousandGold: Float,
    val explanation: String
)

class SuggestCounterItemsUseCase(
    private val estimateDraft: EstimateDraftUseCase = EstimateDraftUseCase()
) {
    operator fun invoke(
        targetSlot: Int,
        teamA: List<DraftSelection>,
        teamB: List<DraftSelection>,
        heroes: Map<Int, HeroProfile>,
        items: Map<Int, DotaItem>,
        matchups: Map<Int, List<HeroMatchup>>
    ): List<CounterItemSuggestion> {
        val target = teamA.getOrNull(targetSlot) ?: return emptyList()
        if (target.heroId == null) return emptyList()
        val baseline = estimateDraft(teamA, teamB, heroes, items, matchups).teamA
        val enemyNames = teamB.mapNotNull { it.heroId?.let(heroes::get)?.name }
        val equipped = (target.itemIds + target.neutralItemId).filterNotNull().toSet()
        val hasEmptyRegularSlot = target.itemIds.size < 6 || target.itemIds.any { it == null }

        return items.values.asSequence()
            .filterNot { it.id in equipped }
            .filter { item -> if (item.isNeutral) target.neutralItemId == null else hasEmptyRegularSlot }
            .map { item ->
                val updatedTeam = teamA.toMutableList()
                val current = updatedTeam[targetSlot]
                updatedTeam[targetSlot] = if (item.isNeutral) {
                    current.copy(neutralItemId = item.id)
                } else {
                    val itemSlot = current.itemIds.indexOfFirst { it == null }.takeIf { it >= 0 }
                        ?: current.itemIds.size
                    current.copy(itemIds = current.itemIds.toMutableList().apply {
                        if (itemSlot < size) this[itemSlot] = item.id else add(item.id)
                    })
                }
                val gain = estimateDraft(updatedTeam, teamB, heroes, items, matchups).teamA - baseline
                CounterItemSuggestion(
                    item = item,
                    probabilityGain = gain,
                    valuePerThousandGold = if (item.cost > 0) gain * 1000f / item.cost else gain.toFloat(),
                    explanation = explain(item, gain, enemyNames)
                )
            }
            .sortedWith(
                compareByDescending<CounterItemSuggestion> { it.probabilityGain }
                    .thenByDescending(CounterItemSuggestion::valuePerThousandGold)
                    .thenBy { it.item.cost }
            )
            .take(20)
            .toList()
    }

    private fun explain(item: DotaItem, gain: Int, enemyNames: List<String>): String {
        val effects = item.attributes.entries.mapNotNull { (key, value) ->
            val description = when {
                "damage" in key -> "dano"
                "attack_speed" in key -> "velocidade de ataque"
                "armor" in key -> "armadura"
                "strength" in key -> "Força"
                "agility" in key -> "Agilidade"
                "intellect" in key -> "Inteligência"
                "health" in key -> "vida"
                "mana" in key -> "mana"
                "regen" in key -> "regeneração"
                else -> null
            } ?: return@mapNotNull null
            "$description ${format(value)}"
        }.distinct().take(3)
        val effectsText = effects.takeIf { it.isNotEmpty() }?.joinToString(", ")
            ?: "atributos oficiais considerados pela estimativa"
        val against = enemyNames.takeIf { it.isNotEmpty() }
            ?.joinToString(", ")
            ?.let { " contra $it" }
            .orEmpty()
        return if (gain > 0) {
            "Contribui com $effectsText$against e aumenta a estimativa heurística em +$gain p.p."
        } else {
            "Contribui com $effectsText$against, mas não altera a estimativa heurística neste confronto."
        }
    }

    private fun format(value: Float): String =
        if (value % 1f == 0f) value.toInt().toString()
        else String.format(java.util.Locale.forLanguageTag("pt-BR"), "%.1f", value)
}
