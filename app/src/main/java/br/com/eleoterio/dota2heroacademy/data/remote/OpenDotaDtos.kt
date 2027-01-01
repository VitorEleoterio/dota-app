package br.com.eleoterio.dota2heroacademy.data.remote

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

data class HeroDto(
    val id: Int,
    val name: String,
    @SerializedName("localized_name") val localizedName: String,
    @SerializedName("primary_attr") val primaryAttribute: String?,
    val roles: List<String>?
)

data class HeroStatsDto(
    val id: Int,
    val name: String,
    @SerializedName("localized_name") val localizedName: String?,
    @SerializedName("primary_attr") val primaryAttribute: String?,
    val roles: List<String>?,
    val img: String?,
    @SerializedName("base_str") val strength: Int?,
    @SerializedName("base_agi") val agility: Int?,
    @SerializedName("base_int") val intelligence: Int?,
    @SerializedName("str_gain") val strengthGain: Float?,
    @SerializedName("agi_gain") val agilityGain: Float?,
    @SerializedName("int_gain") val intelligenceGain: Float?,
    @SerializedName("pub_pick") val publicPicks: Int?,
    @SerializedName("pub_win") val publicWins: Int?,
    @SerializedName("pro_pick") val professionalPicks: Int?,
    @SerializedName("pro_win") val professionalWins: Int?,
    @SerializedName("pro_ban") val professionalBans: Int?
)

data class HeroAbilitySetDto(
    val abilities: List<String>?,
    val talents: List<TalentRefDto>?
)

data class TalentRefDto(val name: String, val level: Int)

data class AbilityDto(
    val dname: String?,
    val behavior: JsonElement?,
    val desc: String?,
    val img: String?,
    val mc: JsonElement?,
    val cd: JsonElement?,
    val attrib: List<AbilityAttributeDto>?
)

data class AbilityAttributeDto(
    val header: String?,
    val value: JsonElement?
)

data class ItemDto(
    val id: Int?,
    val dname: String?,
    val img: String?,
    val cost: Int?,
    val tier: Int?,
    val attrib: List<ItemAttributeDto>?
)

data class ItemAttributeDto(
    val key: String?,
    val value: JsonElement?
)

data class ProTeamDto(
    @SerializedName("team_id") val teamId: Int,
    val name: String?,
    val tag: String?,
    val rating: Float?,
    val wins: Int?,
    val losses: Int?,
    @SerializedName("logo_url") val logoUrl: String?
)

data class ProPlayerDto(
    @SerializedName("account_id") val accountId: Long?,
    @SerializedName("personaname") val personaName: String?,
    val name: String?,
    @SerializedName("team_id") val teamId: Int?,
    @SerializedName("team_name") val teamName: String?,
    @SerializedName("team_tag") val teamTag: String?,
    @SerializedName("avatarfull") val avatarUrl: String?
)

data class HeroMatchupDto(
    @SerializedName("hero_id") val heroId: Int,
    @SerializedName("games_played") val games: Int,
    val wins: Int
)

data class ValveHeroDataResponse(
    val result: ValveHeroResultDto?
)

data class ValveHeroResultDto(
    val data: ValveHeroDataContainerDto?
)

data class ValveHeroDataContainerDto(
    val heroes: List<ValveHeroDto>?
)

data class ValveHeroDto(
    val id: Int,
    @SerializedName("bio_loc") val localizedLore: String?,
    val abilities: List<ValveAbilityDto>?,
    val talents: List<ValveAbilityDto>?
)

data class ValveAbilityDto(
    val name: String?,
    @SerializedName("name_loc") val localizedName: String?,
    @SerializedName("desc_loc") val localizedDescription: String?,
    @SerializedName("max_level") val maxLevel: Int?,
    @SerializedName("mana_costs") val manaCosts: List<Int>?,
    val cooldowns: List<Float>?,
    @SerializedName("special_values") val specialValues: List<ValveSpecialValueDto>?
)

data class ValveSpecialValueDto(
    val name: String?,
    @SerializedName("heading_loc") val heading: String?,
    @SerializedName("values_float") val values: List<Float>?
)
