package br.com.eleoterio.dota2heroacademy.domain.model

data class HeroProfile(
    val id: Int,
    val key: String,
    val name: String,
    val imageUrl: String,
    val lore: String,
    val primaryAttribute: String,
    val roles: List<String>,
    val strength: Int,
    val agility: Int,
    val intelligence: Int,
    val strengthGain: Float,
    val agilityGain: Float,
    val intelligenceGain: Float,
    val publicPicks: Int,
    val publicWins: Int,
    val professionalPicks: Int,
    val professionalWins: Int,
    val professionalBans: Int,
    val abilities: List<HeroAbility>,
    val talents: List<HeroTalent>
) {
    val publicWinRate: Float
        get() = if (publicPicks > 0) publicWins.toFloat() / publicPicks else 0f

    val professionalWinRate: Float
        get() = if (professionalPicks > 0) professionalWins.toFloat() / professionalPicks else 0f
}

data class HeroAbility(
    val id: String,
    val name: String,
    val imageUrl: String,
    val description: String,
    val behavior: String,
    val manaCost: String,
    val cooldown: String,
    val levelValues: List<String>
)

data class HeroTalent(
    val id: String,
    val name: String,
    val level: Int,
    val imageUrl: String
)

data class LocalizedHeroContent(
    val heroId: Int,
    val lore: String,
    val abilities: Map<String, LocalizedAbilityContent>,
    val talents: Map<String, String>,
    val sourceUrl: String
)

data class LocalizedAbilityContent(
    val name: String,
    val description: String,
    val levelValues: List<String>
)

data class DraftHeroData(
    val heroId: Int? = null,
    val itemIds: List<Int?> = List(6) { null },
    val neutralItemId: Int? = null,
    val level: Int = 1
)

data class SavedTeamDraft(
    val id: String,
    val name: String,
    val teamA: List<DraftHeroData>,
    val teamB: List<DraftHeroData>,
    val savedAtMillis: Long
)

data class AnalysisRecord(
    val id: String,
    val teamAIds: List<Int>,
    val teamBIds: List<Int>,
    val createdAtMillis: Long
)

data class UserProfileData(
    val displayName: String = "",
    val favoriteHeroId: Int? = null,
    val favoriteHeroIds: List<Int> = emptyList(),
    val savedTeams: List<SavedTeamDraft> = emptyList(),
    val currentDraft: SavedTeamDraft? = null,
    val analysisHistory: List<AnalysisRecord> = emptyList(),
    val reducedMotion: Boolean = false
)

data class DotaItem(
    val id: Int,
    val key: String,
    val name: String,
    val imageUrl: String,
    val cost: Int,
    val neutralTier: Int?,
    val attributes: Map<String, Float>
) {
    val isNeutral: Boolean get() = neutralTier != null
}

data class ProTeam(
    val id: Int,
    val name: String,
    val tag: String,
    val rating: Float,
    val wins: Int,
    val losses: Int,
    val logoUrl: String
)

data class ProPlayer(
    val accountId: Long,
    val name: String,
    val teamId: Int?,
    val teamName: String,
    val teamTag: String,
    val avatarUrl: String
)

data class HeroMatchup(
    val heroId: Int,
    val games: Int,
    val wins: Int
) {
    val winRate: Float
        get() = if (games > 0) wins.toFloat() / games else 0f
}

data class DotaSnapshot(
    val heroes: List<HeroProfile> = emptyList(),
    val items: List<DotaItem> = emptyList(),
    val teams: List<ProTeam> = emptyList(),
    val proPlayers: List<ProPlayer> = emptyList(),
    val warnings: List<String> = emptyList()
)

data class SnapshotLoadResult(
    val snapshot: DotaSnapshot,
    val warnings: List<String>
)
