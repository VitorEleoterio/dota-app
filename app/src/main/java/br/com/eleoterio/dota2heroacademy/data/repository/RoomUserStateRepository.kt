package br.com.eleoterio.dota2heroacademy.data.repository

import br.com.eleoterio.dota2heroacademy.data.local.OpenDotaDatabase
import br.com.eleoterio.dota2heroacademy.data.local.UserStateEntity
import br.com.eleoterio.dota2heroacademy.domain.model.UserProfileData
import br.com.eleoterio.dota2heroacademy.domain.repository.UserStateRepository
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomUserStateRepository(
    private val database: OpenDotaDatabase,
    private val gson: Gson
) : UserStateRepository {
    override fun observeProfile(): Flow<UserProfileData> =
        database.userStateDao().observeProfile().map { stored ->
            stored?.let { gson.fromJson(it.dataJson, UserProfileData::class.java) }
                ?: UserProfileData()
        }

    override suspend fun saveProfile(profile: UserProfileData) {
        database.userStateDao().put(
            UserStateEntity(key = "profile", dataJson = gson.toJson(profile))
        )
    }
}
