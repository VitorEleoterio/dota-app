package br.com.eleoterio.dota2heroacademy.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface OpenDotaApi {
    @GET("heroes")
    suspend fun heroes(): List<HeroDto>

    @GET("heroStats")
    suspend fun heroStats(): List<HeroStatsDto>

    @GET("teams")
    suspend fun teams(): List<ProTeamDto>

    @GET("proPlayers")
    suspend fun proPlayers(): List<ProPlayerDto>

    @GET("constants/hero_abilities")
    suspend fun heroAbilities(): Map<String, HeroAbilitySetDto>

    @GET("constants/hero_lore")
    suspend fun heroLore(): Map<String, String>

    @GET("constants/abilities")
    suspend fun abilities(): Map<String, AbilityDto>

    @GET("constants/items")
    suspend fun items(): Map<String, ItemDto>

    @GET("heroes/{heroId}/matchups")
    suspend fun matchups(@Path("heroId") heroId: Int): List<HeroMatchupDto>

    @GET("https://www.dota2.com/datafeed/herodata")
    suspend fun localizedHero(
        @Query("language") language: String = "brazilian",
        @Query("hero_id") heroId: Int
    ): ValveHeroDataResponse
}
