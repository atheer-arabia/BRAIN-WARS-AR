package com.atheer.brainwars

import android.app.Application
import com.atheer.brainwars.data.local.BrainWarsDatabase
import com.atheer.brainwars.data.repository.OfflineRepository
import com.atheer.brainwars.data.repository.RoomOfflineRepository

class BrainWarsApplication : Application() {
    val database by lazy { BrainWarsDatabase.getInstance(this) }
    val offlineRepository: OfflineRepository by lazy {
        RoomOfflineRepository(database.brainWarsDao())
    }
}
