package br.com.eleoterio.dota2heroacademy.domain.repository

import br.com.eleoterio.dota2heroacademy.domain.model.DotaSnapshot
import br.com.eleoterio.dota2heroacademy.domain.model.HeroMatchup
import br.com.eleoterio.dota2heroacademy.domain.model.LocalizedHeroContent
import br.com.eleoterio.dota2heroacademy.domain.model.SnapshotLoadResult

interface DotaRepository {
    suspend fun refreshSnapshot(): SnapshotLoadResult
    suspend fun loadCachedSnapshot(): DotaSnapshot
    suspend fun loadMatchups(heroIds: List<Int>): Map<Int, List<HeroMatchup>>
    suspend fun loadLocalizedHero(heroId: Int): LocalizedHeroContent
}
