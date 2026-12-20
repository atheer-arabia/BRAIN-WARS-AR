package com.atheer.brainwars.data.repository

import com.atheer.brainwars.data.local.*
import kotlinx.coroutines.flow.Flow

interface OfflineRepository {
    fun observeBeneficiaries(): Flow<List<BeneficiaryEntity>>
    suspend fun addBeneficiary(value: BeneficiaryEntity)
    fun observeGoals(beneficiaryId: String): Flow<List<GoalEntity>>
    suspend fun addGoal(value: GoalEntity)
    fun observeApprovedActivities(): Flow<List<ActivityDefinitionEntity>>
    suspend fun saveActivityDraft(value: ActivityDefinitionEntity)
    suspend fun addSession(value: SessionEntity)
    fun observeSessions(beneficiaryId: String): Flow<List<SessionEntity>>
    suspend fun recordAttempt(value: AttemptEventEntity): Boolean
    fun observeSessionResults(sessionId: String): Flow<List<AttemptEventEntity>>
}

class RoomOfflineRepository(private val dao: BrainWarsDao) : OfflineRepository {
    override fun observeBeneficiaries() = dao.observeBeneficiaries()
    override suspend fun addBeneficiary(value: BeneficiaryEntity) = dao.insertBeneficiary(value)
    override fun observeGoals(beneficiaryId: String) = dao.observeGoals(beneficiaryId)
    override suspend fun addGoal(value: GoalEntity) = dao.insertGoal(value)
    override fun observeApprovedActivities() = dao.observeApprovedActivities()
    override suspend fun saveActivityDraft(value: ActivityDefinitionEntity) = dao.insertActivity(value)
    override suspend fun addSession(value: SessionEntity) = dao.insertSession(value)
    override fun observeSessions(beneficiaryId: String) = dao.observeSessions(beneficiaryId)
    override suspend fun recordAttempt(value: AttemptEventEntity) = dao.recordAttemptIfNew(value)
    override fun observeSessionResults(sessionId: String) = dao.observeAttemptEvents(sessionId)
}
