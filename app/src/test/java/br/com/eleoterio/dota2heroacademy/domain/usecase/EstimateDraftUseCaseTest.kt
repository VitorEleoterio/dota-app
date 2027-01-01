package br.com.eleoterio.dota2heroacademy.domain.usecase

import br.com.eleoterio.dota2heroacademy.domain.model.DotaItem
import br.com.eleoterio.dota2heroacademy.domain.model.HeroMatchup
import br.com.eleoterio.dota2heroacademy.domain.model.HeroProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EstimateDraftUseCaseTest {
    private val estimateDraft = EstimateDraftUseCase()
    private val heroes = mapOf(
        1 to hero(1, listOf("Carry", "Escape")),
        2 to hero(2, listOf("Carry", "Durable"))
    )

    @Test
    fun emptyDraftReturnsUnbiasedEstimateWithoutSample() {
        val result = estimateDraft(emptyList(), emptyList(), heroes, emptyMap(), emptyMap())

        assertEquals(50, result.teamA)
        assertEquals(50, result.teamB)
        assertEquals(0, result.sampleGames)
        assertEquals(0, result.matchupPairs)
        assertEquals(0, result.itemDelta)
    }

    @Test
    fun realMatchupEvidenceMovesEstimateAndReportsItsSample() {
        val result = estimateDraft(
            teamA = listOf(selection(1)),
            teamB = listOf(selection(2)),
            heroes = heroes,
            items = emptyMap(),
            matchups = mapOf(1 to listOf(HeroMatchup(heroId = 2, games = 200, wins = 120)))
        )

        assertTrue(result.teamA > 50)
        assertEquals(200, result.sampleGames)
        assertEquals(1, result.matchupPairs)
    }

    @Test
    fun replacingItemUpdatesTheEstimateAndCounterpart() {
        val sword = DotaItem(10, "sword", "Sword", "", 100, null, mapOf("bonus_damage" to 50f))
        val result = estimateDraft(
            teamA = listOf(selection(1, itemIds = listOf(10))),
            teamB = listOf(selection(2)),
            heroes = heroes,
            items = mapOf(sword.id to sword),
            matchups = emptyMap()
        )

        assertTrue(result.teamA > 50)
        assertEquals(100, result.teamA + result.teamB)
        assertTrue(result.itemDelta > 0)
    }

    private fun selection(heroId: Int, itemIds: List<Int?> = emptyList()) =
        DraftSelection(heroId, itemIds, neutralItemId = null)

    private fun hero(id: Int, roles: List<String>) = HeroProfile(
        id = id,
        key = "hero$id",
        name = "Hero $id",
        imageUrl = "",
        lore = "",
        primaryAttribute = "str",
        roles = roles,
        strength = 0,
        agility = 0,
        intelligence = 0,
        strengthGain = 0f,
        agilityGain = 0f,
        intelligenceGain = 0f,
        publicPicks = 0,
        publicWins = 0,
        professionalPicks = 0,
        professionalWins = 0,
        professionalBans = 0,
        abilities = emptyList(),
        talents = emptyList()
    )
}
