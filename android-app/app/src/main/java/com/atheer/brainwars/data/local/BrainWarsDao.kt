package com.atheer.brainwars.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface BrainWarsDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertBeneficiary(value: BeneficiaryEntity)

    @Query("SELECT * FROM beneficiaries WHERE archived = 0 ORDER BY updatedAt DESC")
    fun observeBeneficiaries(): Flow<List<BeneficiaryEntity>>

    @Query("SELECT * FROM beneficiaries WHERE teacherUserId = :teacherId AND archived = 0 ORDER BY updatedAt DESC")
    fun observeTeacherBeneficiaries(teacherId: String): Flow<List<BeneficiaryEntity>>

    @Query("SELECT * FROM beneficiaries WHERE id = :studentId AND teacherUserId = :teacherId AND archived = 0 LIMIT 1")
    suspend fun getBeneficiaryForTeacher(studentId: String, teacherId: String): BeneficiaryEntity?

    @Query("UPDATE beneficiaries SET displayName = :displayName, ageBand = :ageBand, updatedAt = :updatedAt WHERE id = :studentId AND teacherUserId = :teacherId AND archived = 0")
    suspend fun updateBeneficiaryForTeacher(studentId: String, teacherId: String, displayName: String, ageBand: String, updatedAt: Long): Int

    @Query("SELECT * FROM beneficiaries WHERE id = :id LIMIT 1")
    suspend fun getBeneficiary(id: String): BeneficiaryEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertGoal(value: GoalEntity)

    @Transaction
    suspend fun addGoalForTeacher(value: GoalEntity, teacherId: String): Boolean {
        if (getBeneficiaryForTeacher(value.beneficiaryId, teacherId) == null) return false
        insertGoal(value)
        return true
    }

    @Query("SELECT * FROM goals WHERE beneficiaryId = :beneficiaryId ORDER BY updatedAt DESC")
    fun observeGoals(beneficiaryId: String): Flow<List<GoalEntity>>

    @Query("""
        SELECT goals.* FROM goals
        INNER JOIN beneficiaries ON beneficiaries.id = goals.beneficiaryId
        WHERE goals.beneficiaryId = :studentId AND beneficiaries.teacherUserId = :teacherId
        AND beneficiaries.archived = 0 ORDER BY goals.updatedAt DESC
    """)
    fun observeTeacherGoals(studentId: String, teacherId: String): Flow<List<GoalEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertActivity(value: ActivityDefinitionEntity)

    @Query("SELECT * FROM app_users WHERE id = :teacherId AND role = 'teacher' AND active = 1 LIMIT 1")
    suspend fun getTeacherUser(teacherId: String): AppUserEntity?

    @Transaction
    suspend fun saveActivityDraftForTeacher(value: ActivityDefinitionEntity): Boolean {
        if (value.reviewStatus != "draft" || value.authorTeacherId.isBlank()) return false
        if (getTeacherUser(value.authorTeacherId) == null) return false
        insertActivity(value)
        return true
    }

    @Query("""
        SELECT * FROM activity_definitions
        WHERE id = :activityId AND authorTeacherId = :teacherId AND reviewStatus = 'draft'
        LIMIT 1
    """)
    suspend fun getTeacherDraft(activityId: String, teacherId: String): ActivityDefinitionEntity?


    @Query("""
        UPDATE activity_definitions SET reviewStatus = 'approved', updatedAt = :reviewedAt
        WHERE id = :activityId AND authorTeacherId = :teacherId AND reviewStatus = 'draft'
    """)
    suspend fun updateDraftApproval(activityId: String, teacherId: String, reviewedAt: Long): Int

    @Transaction
    suspend fun approveActivityDraftForTeacher(activityId: String, teacherId: String, reviewedAt: Long): Boolean {
        if (getTeacherUser(teacherId) == null) return false
        val draft = getTeacherDraft(activityId, teacherId) ?: return false
        val updated = updateDraftApproval(draft.id, teacherId, reviewedAt)
        return updated > 0
    }


    @Query("SELECT * FROM activity_definitions WHERE reviewStatus = 'approved' ORDER BY title COLLATE NOCASE")
    fun observeApprovedActivities(): Flow<List<ActivityDefinitionEntity>>

    @Query("""
        SELECT * FROM activity_definitions
        WHERE authorTeacherId = :teacherId AND reviewStatus = 'draft'
        ORDER BY updatedAt DESC
    """)
    fun observeTeacherActivityDrafts(teacherId: String): Flow<List<ActivityDefinitionEntity>>

    @Query("SELECT * FROM activity_definitions WHERE id = :id LIMIT 1")
    suspend fun getActivity(id: String): ActivityDefinitionEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSession(value: SessionEntity)


    @Transaction
    suspend fun createSessionForTeacher(session: SessionEntity, teacherId: String): Boolean {
        if (getBeneficiaryForTeacher(session.beneficiaryId, teacherId) == null) return false
        insertSession(session)
        return true
    }

    @Transaction
    suspend fun updateSessionForTeacher(
        sessionId: String,
        studentId: String,
        teacherId: String,
        status: String,
        startedAt: Long?,
        endedAt: Long?,
        updatedAt: Long
    ): Boolean {
        if (getBeneficiaryForTeacher(studentId, teacherId) == null) return false
        val session = getSession(sessionId) ?: return false
        if (session.beneficiaryId != studentId) return false
        return updateSessionState(sessionId, status, startedAt, endedAt, updatedAt) > 0
    }


    @Query("SELECT * FROM sessions WHERE beneficiaryId = :beneficiaryId ORDER BY createdAt DESC")
    fun observeSessions(beneficiaryId: String): Flow<List<SessionEntity>>

    @Query("""
        SELECT sessions.* FROM sessions
        INNER JOIN beneficiaries ON beneficiaries.id = sessions.beneficiaryId
        WHERE sessions.beneficiaryId = :studentId AND beneficiaries.teacherUserId = :teacherId
        AND beneficiaries.archived = 0 ORDER BY sessions.createdAt DESC
    """)
    fun observeTeacherSessions(studentId: String, teacherId: String): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE id = :id LIMIT 1")
    suspend fun getSession(id: String): SessionEntity?

    @Query("UPDATE sessions SET status = :status, startedAt = :startedAt, endedAt = :endedAt, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateSessionState(id: String, status: String, startedAt: Long?, endedAt: Long?, updatedAt: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSessionActivity(value: SessionActivityEntity)

    @Query("SELECT * FROM session_activities WHERE sessionId = :sessionId ORDER BY position")
    fun observeSessionActivities(sessionId: String): Flow<List<SessionActivityEntity>>


    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM session_activities
            WHERE sessionId = :sessionId AND activityId = :activityId
        )
    """)
    suspend fun isActivityInSession(sessionId: String, activityId: String): Boolean

    @Transaction
    suspend fun addActivityToSessionForTeacher(
        sessionId: String,
        studentId: String,
        teacherId: String,
        sessionActivity: SessionActivityEntity
    ): Boolean {
        if (getBeneficiaryForTeacher(studentId, teacherId) == null) return false
        val session = getSession(sessionId) ?: return false
        if (session.beneficiaryId != studentId || session.status == "completed") return false
        if (getActivity(sessionActivity.activityId)?.reviewStatus != "approved") return false
        if (sessionActivity.sessionId != sessionId) return false
        insertSessionActivity(sessionActivity)
        return true
    }


    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAttemptEvent(value: AttemptEventEntity)

    @Query("SELECT * FROM attempt_events WHERE sessionId = :sessionId ORDER BY occurredAt")
    fun observeAttemptEvents(sessionId: String): Flow<List<AttemptEventEntity>>

    @Query("SELECT * FROM attempt_events WHERE eventId = :eventId LIMIT 1")
    suspend fun getAttemptEvent(eventId: String): AttemptEventEntity?


    @Query("""
        SELECT attempt_events.* FROM attempt_events
        INNER JOIN sessions ON sessions.id = attempt_events.sessionId
        INNER JOIN beneficiaries ON beneficiaries.id = sessions.beneficiaryId
        WHERE beneficiaries.id = :studentId
        AND beneficiaries.teacherUserId = :teacherId
        AND beneficiaries.archived = 0
        ORDER BY attempt_events.occurredAt ASC
    """)
    fun observeTeacherAttemptEvents(studentId: String, teacherId: String): Flow<List<AttemptEventEntity>>


    @Transaction
    suspend fun recordAttemptIfNew(value: AttemptEventEntity): Boolean {
        if (getAttemptEvent(value.eventId) != null) return false
        insertAttemptEvent(value)
        return true
    }
}
