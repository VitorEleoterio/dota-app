package br.com.eleoterio.dota2heroacademy.data.repository

import android.text.Html
import androidx.room.withTransaction
import br.com.eleoterio.dota2heroacademy.data.local.CachedOpenDotaResponse
import br.com.eleoterio.dota2heroacademy.data.local.OpenDotaDatabase
import br.com.eleoterio.dota2heroacademy.data.remote.AbilityDto
import br.com.eleoterio.dota2heroacademy.data.remote.HeroAbilitySetDto
import br.com.eleoterio.dota2heroacademy.data.remote.HeroDto
import br.com.eleoterio.dota2heroacademy.data.remote.HeroMatchupDto
import br.com.eleoterio.dota2heroacademy.data.remote.HeroStatsDto
import br.com.eleoterio.dota2heroacademy.data.remote.ItemDto
import br.com.eleoterio.dota2heroacademy.data.remote.OpenDotaApi
import br.com.eleoterio.dota2heroacademy.data.remote.ProPlayerDto
import br.com.eleoterio.dota2heroacademy.data.remote.ProTeamDto
import br.com.eleoterio.dota2heroacademy.data.remote.ValveAbilityDto
import br.com.eleoterio.dota2heroacademy.data.remote.ValveHeroDataResponse
import br.com.eleoterio.dota2heroacademy.domain.model.DotaItem
import br.com.eleoterio.dota2heroacademy.domain.model.DotaSnapshot
import br.com.eleoterio.dota2heroacademy.domain.model.HeroAbility
import br.com.eleoterio.dota2heroacademy.domain.model.HeroMatchup
import br.com.eleoterio.dota2heroacademy.domain.model.HeroProfile
import br.com.eleoterio.dota2heroacademy.domain.model.HeroTalent
import br.com.eleoterio.dota2heroacademy.domain.model.LocalizedAbilityContent
import br.com.eleoterio.dota2heroacademy.domain.model.LocalizedHeroContent
import br.com.eleoterio.dota2heroacademy.domain.model.ProPlayer
import br.com.eleoterio.dota2heroacademy.domain.model.ProTeam
import br.com.eleoterio.dota2heroacademy.domain.model.SnapshotLoadResult
import br.com.eleoterio.dota2heroacademy.domain.repository.DotaRepository
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.reflect.TypeToken
import java.io.IOException
import java.lang.reflect.Type
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import retrofit2.HttpException

private const val IMAGE_BASE_URL = "https://cdn.cloudflare.steamstatic.com"

class OpenDotaRepositoryImpl(
    private val api: OpenDotaApi,
    private val database: OpenDotaDatabase,
    private val gson: Gson
) : DotaRepository {
    private val cache get() = database.cacheDao()

    override suspend fun refreshSnapshot(): SnapshotLoadResult = coroutineScope {
        val heroes = async { cachedEndpoint<List<HeroDto>>("heroes", listType<HeroDto>()) { api.heroes() } }
        val stats = async { cachedEndpoint<List<HeroStatsDto>>("heroStats", listType<HeroStatsDto>()) { api.heroStats() } }
        val teams = async { cachedEndpoint<List<ProTeamDto>>("teams", listType<ProTeamDto>()) { api.teams() } }
        val players = async { cachedEndpoint<List<ProPlayerDto>>("proPlayers", listType<ProPlayerDto>()) { api.proPlayers() } }
        val heroAbilities = async {
            cachedEndpoint<Map<String, HeroAbilitySetDto>>("heroAbilities", mapType<HeroAbilitySetDto>()) { api.heroAbilities() }
        }
        val heroLore = async {
            cachedEndpoint<Map<String, String>>("heroLore", mapType<String>()) { api.heroLore() }
        }
        val abilities = async { cachedEndpoint<Map<String, AbilityDto>>("abilities", mapType<AbilityDto>()) { api.abilities() } }
        val items = async { cachedEndpoint<Map<String, ItemDto>>("items", mapType<ItemDto>()) { api.items() } }

        val heroResult = heroes.await()
        val statResult = stats.await()
        val teamResult = teams.await()
        val playerResult = players.await()
        val heroAbilityResult = heroAbilities.await()
        val heroLoreResult = heroLore.await()
        val abilityResult = abilities.await()
        val itemResult = items.await()

        val warnings = listOf(
            heroResult.warning,
            statResult.warning,
            teamResult.warning,
            playerResult.warning,
            heroAbilityResult.warning,
            heroLoreResult.warning,
            abilityResult.warning,
            itemResult.warning
        ).filterNotNull()
        val snapshot = mapSnapshot(
            heroResult.value.orEmpty(),
            statResult.value.orEmpty(),
            teamResult.value.orEmpty(),
            playerResult.value.orEmpty(),
            heroAbilityResult.value.orEmpty(),
            heroLoreResult.value.orEmpty(),
            abilityResult.value.orEmpty(),
            itemResult.value.orEmpty(),
            warnings
        )
        SnapshotLoadResult(snapshot, warnings)
    }

    override suspend fun loadCachedSnapshot(): DotaSnapshot {
        val heroes = readCache<List<HeroDto>>("heroes", listType<HeroDto>()).orEmpty()
        val stats = readCache<List<HeroStatsDto>>("heroStats", listType<HeroStatsDto>()).orEmpty()
        val teams = readCache<List<ProTeamDto>>("teams", listType<ProTeamDto>()).orEmpty()
        val players = readCache<List<ProPlayerDto>>("proPlayers", listType<ProPlayerDto>()).orEmpty()
        val heroAbilities = readCache<Map<String, HeroAbilitySetDto>>("heroAbilities", mapType<HeroAbilitySetDto>()).orEmpty()
        val heroLore = readCache<Map<String, String>>("heroLore", mapType<String>()).orEmpty()
        val abilities = readCache<Map<String, AbilityDto>>("abilities", mapType<AbilityDto>()).orEmpty()
        val items = readCache<Map<String, ItemDto>>("items", mapType<ItemDto>()).orEmpty()
        return mapSnapshot(heroes, stats, teams, players, heroAbilities, heroLore, abilities, items, emptyList())
    }

    override suspend fun loadMatchups(heroIds: List<Int>): Map<Int, List<HeroMatchup>> = coroutineScope {
        heroIds.distinct().map { heroId ->
            async {
                val type = listType<HeroMatchupDto>()
                val result = cachedEndpoint("matchups:$heroId", type) { api.matchups(heroId) }
                if (result.value == null) throw IOException(result.warning ?: "Confronto do herói $heroId indisponível")
                heroId to result.value.orEmpty().map { it.toDomain() }
            }
        }.awaitAll().toMap()
    }

    override suspend fun loadLocalizedHero(heroId: Int): LocalizedHeroContent {
        val sourceUrl = "https://www.dota2.com/datafeed/herodata?language=brazilian&hero_id=$heroId"
        val response = cachedEndpoint(
            key = "valveHero:$heroId",
            type = ValveHeroDataResponse::class.java
        ) {
            api.localizedHero(heroId = heroId).also { result ->
                if (result.result?.data?.heroes.orEmpty().none { it.id == heroId }) {
                    throw IOException("A Valve não retornou dados localizados para o herói $heroId.")
                }
            }
        }
        val hero = response.value?.result?.data?.heroes.orEmpty().firstOrNull { it.id == heroId }
            ?: throw IOException(response.warning ?: "Dados localizados do herói $heroId indisponíveis.")
        val abilities = hero.abilities.orEmpty().mapNotNull { ability ->
            val key = ability.name?.takeIf(String::isNotBlank) ?: return@mapNotNull null
            key to LocalizedAbilityContent(
                name = ability.localizedName.orEmpty(),
                description = cleanPortugueseDescription(ability.localizedDescription.orEmpty()),
                levelValues = ability.specialValues.orEmpty().mapNotNull { value ->
                    val heading = value.heading?.replace(Regex("<[^>]+>"), "")?.trim().orEmpty()
                    val values = value.values.orEmpty()
                    if (heading.isBlank() || values.isEmpty()) null
                    else "$heading ${values.joinToString(" / ", transform = ::formatLocalizedNumber)}"
                }
            )
        }.toMap()
        val openDotaAbilities = readCache<Map<String, AbilityDto>>(
            "abilities",
            mapType<AbilityDto>()
        ).orEmpty()
        val talents = hero.talents.orEmpty().mapNotNull { talent ->
            val key = talent.name?.takeIf(String::isNotBlank) ?: return@mapNotNull null
            val openDotaName = openDotaAbilities[key]?.dname.orEmpty()
            key to resolveLocalizedTokens(talent.localizedName.orEmpty(), talent, openDotaName)
        }.toMap()
        return LocalizedHeroContent(
            heroId = hero.id,
            lore = decodeValveText(hero.localizedLore.orEmpty()),
            abilities = abilities,
            talents = talents,
            sourceUrl = sourceUrl
        )
    }

    private suspend fun <T> cachedEndpoint(
        key: String,
        type: Type,
        fetch: suspend () -> T
    ): CachedResult<T> {
        try {
            val value = fetch()
            database.withTransaction {
                cache.put(
                    CachedOpenDotaResponse(
                        cacheKey = key,
                        json = gson.toJson(value),
                        fetchedAtMillis = System.currentTimeMillis()
                    )
                )
            }
            return CachedResult(value, null)
        } catch (exception: IOException) {
            return staleCache(key, type, exception.message ?: "Falha de rede")
        } catch (exception: HttpException) {
            return staleCache(key, type, "OpenDota respondeu HTTP ${exception.code()}")
        }
    }

    private suspend fun <T> staleCache(key: String, type: Type, reason: String): CachedResult<T> {
        val cached = readCache<T>(key, type)
        val warning = if (cached == null) "$key indisponível: $reason" else "$key exibido do cache local"
        return CachedResult(cached, warning)
    }

    private suspend fun <T> readCache(key: String, type: Type): T? {
        val response = cache.get(key) ?: return null
        return gson.fromJson(response.json, type)
    }

    private fun mapSnapshot(
        heroes: List<HeroDto>,
        stats: List<HeroStatsDto>,
        teams: List<ProTeamDto>,
        players: List<ProPlayerDto>,
        heroAbilitySets: Map<String, HeroAbilitySetDto>,
        heroLore: Map<String, String>,
        abilities: Map<String, AbilityDto>,
        items: Map<String, ItemDto>,
        warnings: List<String>
    ): DotaSnapshot {
        val statsById = stats.associateBy(HeroStatsDto::id)
        val profiles = heroes.mapNotNull { hero ->
            val heroStats = statsById[hero.id]
            val key = hero.name.removePrefix("npc_dota_hero_")
            val abilitySet = heroAbilitySets[hero.name]
            val heroAbilities = abilitySet?.abilities.orEmpty()
                .asSequence()
                .filterNot { it == "generic_hidden" || it.endsWith("_stop") || it.endsWith("_empty") }
                .mapNotNull { abilityId ->
                    val ability = abilities[abilityId] ?: return@mapNotNull null
                    val name = ability.dname?.takeIf(String::isNotBlank) ?: return@mapNotNull null
                    HeroAbility(
                        id = abilityId,
                        name = name,
                        imageUrl = officialImageUrl(ability.img),
                        description = ability.desc.orEmpty().replace(Regex("<[^>]+>"), "").trim(),
                        behavior = formatValue(ability.behavior),
                        manaCost = formatValue(ability.mc),
                        cooldown = formatValue(ability.cd),
                        levelValues = ability.attrib.orEmpty().mapNotNull { attribute ->
                            val header = attribute.header?.trim().orEmpty()
                            val values = formatValue(attribute.value)
                            if (values.isBlank()) null else listOf(header, values).filter(String::isNotBlank).joinToString(" ")
                        }
                    )
                }.toList()
            val heroTalents = abilitySet?.talents.orEmpty().mapNotNull { talent ->
                val details = abilities[talent.name]
                val talentName = details?.dname?.takeIf(String::isNotBlank) ?: return@mapNotNull null
                    HeroTalent(
                        talent.name,
                        talentName,
                        when (talent.level) {
                            1 -> 10
                            2 -> 15
                            3 -> 20
                            4 -> 25
                            else -> talent.level
                        },
                        officialImageUrl(details.img)
                    )
            }.sortedWith(compareBy(HeroTalent::level, HeroTalent::name))

            HeroProfile(
                id = hero.id,
                key = key,
                name = hero.localizedName,
                imageUrl = officialImageUrl(heroStats?.img),
                lore = heroLore[key].orEmpty(),
                primaryAttribute = heroStats?.primaryAttribute ?: hero.primaryAttribute.orEmpty(),
                roles = heroStats?.roles ?: hero.roles.orEmpty(),
                strength = heroStats?.strength ?: 0,
                agility = heroStats?.agility ?: 0,
                intelligence = heroStats?.intelligence ?: 0,
                strengthGain = heroStats?.strengthGain ?: 0f,
                agilityGain = heroStats?.agilityGain ?: 0f,
                intelligenceGain = heroStats?.intelligenceGain ?: 0f,
                publicPicks = heroStats?.publicPicks ?: 0,
                publicWins = heroStats?.publicWins ?: 0,
                professionalPicks = heroStats?.professionalPicks ?: 0,
                professionalWins = heroStats?.professionalWins ?: 0,
                professionalBans = heroStats?.professionalBans ?: 0,
                abilities = heroAbilities,
                talents = heroTalents
            )
        }
        val mappedItems = items.mapNotNull { (key, item) ->
            val name = item.dname?.takeIf(String::isNotBlank) ?: return@mapNotNull null
            val id = item.id ?: return@mapNotNull null
            val image = officialImageUrl(item.img)
            if (image.isBlank()) return@mapNotNull null
            DotaItem(
                id = id,
                key = key,
                name = name,
                imageUrl = image,
                cost = item.cost ?: 0,
                neutralTier = item.tier,
                attributes = item.attrib.orEmpty().mapNotNull { attribute ->
                    val attributeKey = attribute.key ?: return@mapNotNull null
                    val number = firstNumber(attribute.value) ?: return@mapNotNull null
                    attributeKey to number
                }.toMap()
            )
        }
        return DotaSnapshot(
            heroes = profiles,
            items = mappedItems,
            teams = teams.map { it.toDomain() },
            proPlayers = players.mapNotNull { it.toDomain() },
            warnings = warnings
        )
    }

    private data class CachedResult<T>(val value: T?, val warning: String?)

    private fun officialImageUrl(path: String?): String {
        if (path.isNullOrBlank()) return ""
        return if (path.startsWith("http")) path else "$IMAGE_BASE_URL$path"
    }

    private fun formatValue(element: JsonElement?): String {
        if (element == null || element.isJsonNull) return ""
        if (element.isJsonArray) {
            return (element as JsonArray).mapNotNull { item ->
                if (item.isJsonNull) null else item.asString
            }.joinToString(" / ")
        }
        if (element.isJsonPrimitive && element.asJsonPrimitive.isBoolean && !element.asBoolean) return ""
        return element.asString.takeUnless { it == "0" && element.asJsonPrimitive.isBoolean }.orEmpty()
    }

    private fun firstNumber(element: JsonElement?): Float? {
        val text = formatValue(element)
        val match = Regex("-?\\d+(?:\\.\\d+)?").find(text) ?: return null
        return match.value.toFloatOrNull()
    }

    private fun cleanPortugueseDescription(value: String): String =
        decodeValveText(stripValveEnglishHeading(value))
            .lineSequence()
            .map(String::trim)
            .filter(String::isNotBlank)
            .joinToString("\n")

    private fun decodeValveText(value: String): String =
        Html.fromHtml(value, Html.FROM_HTML_MODE_LEGACY)
            .toString()
            .replace('\u00a0', ' ')
            .trim()

    private fun resolveLocalizedTokens(
        value: String,
        ability: ValveAbilityDto,
        canonicalName: String
    ): String {
        val specialValues = ability.specialValues.orEmpty().associateNotNull(
            keySelector = { it.name },
            valueTransform = { it.values?.firstOrNull()?.let(::formatLocalizedNumber) }
        )
        val canonicalValues = Regex("\\d+(?:\\.\\d+)?")
            .findAll(canonicalName)
            .mapNotNull { it.value.toFloatOrNull()?.let(::formatLocalizedNumber) }
            .toList()
        var valueIndex = 0
        return Regex("\\{s:([^}]+)\\}").replace(value) { match ->
            val canonicalValue = canonicalValues.getOrNull(valueIndex++)
            specialValues[match.groupValues[1]] ?: canonicalValue ?: match.value
        }
    }

    private fun formatLocalizedNumber(value: Float): String =
        if (value % 1f == 0f) value.toInt().toString()
        else String.format(java.util.Locale.forLanguageTag("pt-BR"), "%.2f", value).trimEnd('0').trimEnd(',')

    private inline fun <T, K : Any, V : Any> Iterable<T>.associateNotNull(
        keySelector: (T) -> K?,
        valueTransform: (T) -> V?
    ): Map<K, V> = mapNotNull { item ->
        val key = keySelector(item) ?: return@mapNotNull null
        val value = valueTransform(item) ?: return@mapNotNull null
        key to value
    }.toMap()

    private fun ProTeamDto.toDomain() = ProTeam(
        id = teamId,
        name = name.orEmpty(),
        tag = tag.orEmpty(),
        rating = rating ?: 0f,
        wins = wins ?: 0,
        losses = losses ?: 0,
        logoUrl = logoUrl.orEmpty()
    )

    private fun ProPlayerDto.toDomain(): ProPlayer? {
        val id = accountId ?: return null
        return ProPlayer(
            accountId = id,
            name = personaName ?: name ?: "Player $id",
            teamId = teamId,
            teamName = teamName.orEmpty(),
            teamTag = teamTag.orEmpty(),
            avatarUrl = avatarUrl.orEmpty()
        )
    }

    private fun HeroMatchupDto.toDomain() = HeroMatchup(heroId, games, wins)

    private inline fun <reified T> listType(): Type = object : TypeToken<List<T>>() {}.type
    private inline fun <reified T> mapType(): Type = object : TypeToken<Map<String, T>>() {}.type

}

internal fun stripValveEnglishHeading(value: String): String {
    val normalized = value.trim()
    if (!normalized.startsWith("Em inglês:", ignoreCase = true)) return normalized
    val lineBreak = Regex("<br\\s*/?>|\\r?\\n", RegexOption.IGNORE_CASE).find(normalized)
    return lineBreak?.let { normalized.substring(it.range.last + 1).trim() }.orEmpty()
}
