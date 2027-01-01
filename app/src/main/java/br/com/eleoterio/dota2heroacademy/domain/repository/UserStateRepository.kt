package br.com.eleoterio.dota2heroacademy.domain.repository

import br.com.eleoterio.dota2heroacademy.domain.model.UserProfileData
import kotlinx.coroutines.flow.Flow

interface UserStateRepository {
    fun observeProfile(): Flow<UserProfileData>
    suspend fun saveProfile(profile: UserProfileData)
}
