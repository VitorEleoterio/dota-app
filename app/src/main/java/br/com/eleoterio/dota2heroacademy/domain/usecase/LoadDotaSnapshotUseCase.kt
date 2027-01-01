package br.com.eleoterio.dota2heroacademy.domain.usecase

import br.com.eleoterio.dota2heroacademy.domain.repository.DotaRepository

class LoadDotaSnapshotUseCase(private val repository: DotaRepository) {
    suspend operator fun invoke() = repository.refreshSnapshot()
}
