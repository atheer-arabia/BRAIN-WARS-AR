package com.atheer.brainwars

import android.app.Application
import com.atheer.brainwars.data.local.BrainWarsDatabase
import com.atheer.brainwars.data.repository.OfflineRepository
import com.atheer.brainwars.data.repository.RoomOfflineRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

class BrainWarsApplication : Application() {
    val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    val database by lazy { BrainWarsDatabase.getInstance(this) }
    val accessDao by lazy { database.accessDao() }
    val offlineRepository: OfflineRepository by lazy {
        RoomOfflineRepository(database.brainWarsDao())
    }
    val localSessionStore by lazy { LocalSessionStore(this) }

    override fun onTerminate() {
        ioScope.cancel()
        super.onTerminate()
    }
}
