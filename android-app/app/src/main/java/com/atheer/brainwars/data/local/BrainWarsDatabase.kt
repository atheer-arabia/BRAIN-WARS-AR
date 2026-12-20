package com.atheer.brainwars.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        BeneficiaryEntity::class,
        GoalEntity::class,
        ActivityDefinitionEntity::class,
        SessionEntity::class,
        SessionActivityEntity::class,
        AttemptEventEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class BrainWarsDatabase : RoomDatabase() {
    abstract fun brainWarsDao(): BrainWarsDao

    companion object {
        @Volatile private var INSTANCE: BrainWarsDatabase? = null

        fun getInstance(context: Context): BrainWarsDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BrainWarsDatabase::class.java,
                    "brain-wars-local.db"
                ).build().also { INSTANCE = it }
            }
    }
}
