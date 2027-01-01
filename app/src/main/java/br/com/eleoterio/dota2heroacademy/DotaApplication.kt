package br.com.eleoterio.dota2heroacademy

import android.app.Application
import androidx.room.Room
import br.com.eleoterio.dota2heroacademy.api.NetworkUtils
import br.com.eleoterio.dota2heroacademy.data.local.OpenDotaDatabase
import br.com.eleoterio.dota2heroacademy.data.local.MIGRATION_1_2
import br.com.eleoterio.dota2heroacademy.data.remote.OpenDotaApi
import br.com.eleoterio.dota2heroacademy.data.repository.OpenDotaRepositoryImpl
import br.com.eleoterio.dota2heroacademy.data.repository.RoomUserStateRepository
import br.com.eleoterio.dota2heroacademy.ui.DotaViewModelFactory
import com.google.gson.Gson

class DotaApplication : Application() {
    private val database by lazy {
        Room.databaseBuilder(this, OpenDotaDatabase::class.java, "opendota-cache.db")
            .addMigrations(MIGRATION_1_2)
            .build()
    }

    val viewModelFactory: DotaViewModelFactory by lazy {
        val api = NetworkUtils.getRetrofitInstance("https://api.opendota.com/api/")
            .create(OpenDotaApi::class.java)
        val gson = Gson()
        DotaViewModelFactory(
            OpenDotaRepositoryImpl(api, database, gson),
            RoomUserStateRepository(database, gson)
        )
    }
}
