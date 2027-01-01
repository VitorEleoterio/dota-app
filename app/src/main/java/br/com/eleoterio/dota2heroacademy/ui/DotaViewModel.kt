package br.com.eleoterio.dota2heroacademy.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import br.com.eleoterio.dota2heroacademy.domain.model.DotaSnapshot
import br.com.eleoterio.dota2heroacademy.domain.model.HeroMatchup
import br.com.eleoterio.dota2heroacademy.domain.repository.DotaRepository
import br.com.eleoterio.dota2heroacademy.domain.usecase.LoadDotaSnapshotUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class DotaUiState(
    val snapshot: DotaSnapshot = DotaSnapshot(),
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val matchups: Map<Int, List<HeroMatchup>> = emptyMap()
)

class DotaViewModel(private val repository: DotaRepository) : ViewModel() {
    private val loadSnapshot = LoadDotaSnapshotUseCase(repository)
    private val mutableState = MutableStateFlow(DotaUiState(isRefreshing = true))
    val state: StateFlow<DotaUiState> = mutableState.asStateFlow()

    init {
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
                    errorMessage = result.warnings.takeIf { it.isNotEmpty() }?.joinToString()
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
}

class DotaViewModelFactory(private val repository: DotaRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(DotaViewModel::class.java)) {
            "Unsupported ViewModel: ${modelClass.name}"
        }
        return DotaViewModel(repository) as T
    }
}
