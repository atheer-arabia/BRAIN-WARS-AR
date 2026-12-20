package com.atheer.brainwars.data.repository

import com.atheer.brainwars.data.local.*
import kotlinx.coroutines.flow.Flow

/**
 * Offline data access for the app.
 * Every write is scoped to the acting teacher and goes through an ownership-checked DAO method.
 * Unscoped reads are intentionally absent: teacher screens use the teacher-scoped DAO queries.
 */
interface OfflineRepository {
    fun observeApprovedActivities(): Flow<List<ActivityDefinitionEntity>>
    suspend fun addGoalForTeacher(value: GoalEntity, teacherId: String): Boolean
    suspend fun createSessionForTeacher(value: SessionEntity, teacherId: String): Boolean
    suspend fun saveActivityDraftForTeacher(value: ActivityDefinitionEntity): Boolean
}

class RoomOfflineRepository(private val dao: BrainWarsDao) : OfflineRepository {
    override fun observeApprovedActivities() = dao.observeApprovedActivities()
    override suspend fun addGoalForTeacher(value: GoalEntity, teacherId: String) =
        dao.addGoalForTeacher(value, teacherId)
    override suspend fun createSessionForTeacher(value: SessionEntity, teacherId: String) =
        dao.createSessionForTeacher(value, teacherId)
    override suspend fun saveActivityDraftForTeacher(value: ActivityDefinitionEntity) =
        dao.saveActivityDraftForTeacher(value)
}
