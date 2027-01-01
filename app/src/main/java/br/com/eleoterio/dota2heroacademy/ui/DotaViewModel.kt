package br.com.eleoterio.dota2heroacademy.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import br.com.eleoterio.dota2heroacademy.domain.model.DotaSnapshot
import br.com.eleoterio.dota2heroacademy.domain.model.HeroMatchup
import br.com.eleoterio.dota2heroacademy.domain.model.LocalizedHeroContent
import br.com.eleoterio.dota2heroacademy.domain.model.SavedTeamDraft
import br.com.eleoterio.dota2heroacademy.domain.model.AnalysisRecord
import br.com.eleoterio.dota2heroacademy.domain.model.UserProfileData
import br.com.eleoterio.dota2heroacademy.domain.repository.DotaRepository
import br.com.eleoterio.dota2heroacademy.domain.repository.UserStateRepository
import br.com.eleoterio.dota2heroacademy.domain.usecase.LoadDotaSnapshotUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

data class DotaUiState(
    val snapshot: DotaSnapshot = DotaSnapshot(),
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val matchups: Map<Int, List<HeroMatchup>> = emptyMap(),
    val userProfile: UserProfileData = UserProfileData(),
    val isUserProfileLoaded: Boolean = false,
    val localizedHeroes: Map<Int, LocalizedHeroContent> = emptyMap(),
    val localizedHeroLoading: Set<Int> = emptySet(),
    val localizedHeroErrors: Map<Int, String> = emptyMap()
)

class DotaViewModel(
    private val repository: DotaRepository,
    private val userStateRepository: UserStateRepository
) : ViewModel() {
    private val loadSnapshot = LoadDotaSnapshotUseCase(repository)
    private val mutableState = MutableStateFlow(DotaUiState(isRefreshing = true))
    private val profileMutex = Mutex()
    private var profileGeneration = 0L
    private var persistedProfileGeneration = 0L
    private val localizedRequestMutex = Mutex()
    val state: StateFlow<DotaUiState> = mutableState.asStateFlow()

    init {
        viewModelScope.launch {
            userStateRepository.observeProfile()
                .flowOn(Dispatchers.IO)
                .catch { exception ->
                    mutableState.value = mutableState.value.copy(
                        errorMessage = exception.message ?: "Não foi possível carregar o perfil salvo.",
                        isUserProfileLoaded = true
                    )
                }
                .collect { profile ->
                    if (profileGeneration == persistedProfileGeneration) {
                        mutableState.value = mutableState.value.copy(
                            userProfile = profile,
                            isUserProfileLoaded = true
                        )
                    }
                }
        }
        viewModelScope.launch {
            try {
                val cachedSnapshot = withContext(Dispatchers.IO) { repository.loadCachedSnapshot() }
                if (cachedSnapshot.heroes.isNotEmpty()) {
                    mutableState.value = mutableState.value.copy(snapshot = cachedSnapshot)
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                mutableState.value = mutableState.value.copy(
                    errorMessage = exception.message ?: "Não foi possível ler o cache local do OpenDota."
                )
            }
            refresh()
        }
    }

    fun refresh() {
        viewModelScope.launch {
            mutableState.value = mutableState.value.copy(isRefreshing = true, errorMessage = null)
            try {
                val result = withContext(Dispatchers.IO) { loadSnapshot() }
                mutableState.value = DotaUiState(
                    snapshot = result.snapshot,
                    isRefreshing = false,
                    errorMessage = result.warnings.takeIf { it.isNotEmpty() }?.joinToString(),
                    matchups = mutableState.value.matchups,
                    userProfile = mutableState.value.userProfile,
                    isUserProfileLoaded = mutableState.value.isUserProfileLoaded,
                    localizedHeroes = mutableState.value.localizedHeroes,
                    localizedHeroLoading = mutableState.value.localizedHeroLoading,
                    localizedHeroErrors = mutableState.value.localizedHeroErrors
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                mutableState.value = mutableState.value.copy(
                    isRefreshing = false,
                    errorMessage = exception.message ?: "Não foi possível carregar os dados do OpenDota."
                )
            }
        }
    }

    fun refreshMatchups(heroIds: List<Int>) {
        viewModelScope.launch {
            try {
                val matchups = withContext(Dispatchers.IO) { repository.loadMatchups(heroIds) }
                mutableState.value = mutableState.value.copy(matchups = matchups)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                mutableState.value = mutableState.value.copy(
                    errorMessage = exception.message ?: "Não foi possível carregar os confrontos."
                )
            }
        }
    }

    fun loadLocalizedHero(heroId: Int) {
        viewModelScope.launch {
            val shouldLoad = localizedRequestMutex.withLock {
                if (heroId in mutableState.value.localizedHeroes ||
                    heroId in mutableState.value.localizedHeroLoading
                ) {
                    false
                } else {
                    mutableState.value = mutableState.value.copy(
                        localizedHeroLoading = mutableState.value.localizedHeroLoading + heroId,
                        localizedHeroErrors = mutableState.value.localizedHeroErrors - heroId
                    )
                    true
                }
            }
            if (!shouldLoad) return@launch
            try {
                val localized = withContext(Dispatchers.IO) { repository.loadLocalizedHero(heroId) }
                mutableState.value = mutableState.value.copy(
                    localizedHeroes = mutableState.value.localizedHeroes + (heroId to localized),
                    localizedHeroLoading = mutableState.value.localizedHeroLoading - heroId
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                mutableState.value = mutableState.value.copy(
                    localizedHeroLoading = mutableState.value.localizedHeroLoading - heroId,
                    localizedHeroErrors = mutableState.value.localizedHeroErrors +
                        (heroId to (exception.message ?: "Conteúdo oficial em português indisponível."))
                )
            }
        }
    }

    fun updateProfileName(name: String) = updateUserProfile { it.copy(displayName = name) }

    fun setFavoriteHero(heroId: Int?) = updateUserProfile { it.copy(favoriteHeroId = heroId) }

    fun toggleFavoriteHero(heroId: Int) = updateUserProfile { profile ->
        val updated = if (heroId in profile.favoriteHeroIds) {
            profile.favoriteHeroIds - heroId
        } else {
            profile.favoriteHeroIds + heroId
        }
        profile.copy(favoriteHeroIds = updated)
    }

    fun setReducedMotion(enabled: Boolean) = updateUserProfile { it.copy(reducedMotion = enabled) }

    fun saveTeamDraft(draft: SavedTeamDraft) = updateUserProfile { profile ->
        profile.copy(savedTeams = listOf(draft) + profile.savedTeams.filterNot { it.id == draft.id })
    }

    fun saveCurrentDraft(draft: SavedTeamDraft) = updateUserProfile { profile ->
        profile.copy(currentDraft = draft)
    }

    fun recordAnalysis(teamAIds: List<Int>, teamBIds: List<Int>) {
        if (teamAIds.isEmpty() && teamBIds.isEmpty()) return
        val record = AnalysisRecord(
            id = "${System.currentTimeMillis()}-${teamAIds.joinToString("-")}-${teamBIds.joinToString("-")}",
            teamAIds = teamAIds,
            teamBIds = teamBIds,
            createdAtMillis = System.currentTimeMillis()
        )
        updateUserProfile { profile ->
            profile.copy(analysisHistory = (listOf(record) + profile.analysisHistory).take(50))
        }
    }

    private fun updateUserProfile(update: (UserProfileData) -> UserProfileData) {
        val updated = update(mutableState.value.userProfile)
        mutableState.value = mutableState.value.copy(userProfile = updated)
        profileGeneration += 1

        viewModelScope.launch {
            profileMutex.withLock {
                val profileToSave = mutableState.value.userProfile
                val generationToSave = profileGeneration
                try {
                    withContext(Dispatchers.IO) { userStateRepository.saveProfile(profileToSave) }
                    persistedProfileGeneration = generationToSave
                } catch (exception: CancellationException) {
                    throw exception
                } catch (exception: Exception) {
                    mutableState.value = mutableState.value.copy(
                        errorMessage = exception.message ?: "Não foi possível salvar os dados do perfil."
                    )
                }
            }
        }
    }
}

class DotaViewModelFactory(
    private val repository: DotaRepository,
    private val userStateRepository: UserStateRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(DotaViewModel::class.java)) {
            "Unsupported ViewModel: ${modelClass.name}"
        }
        return DotaViewModel(repository, userStateRepository) as T
    }
}
