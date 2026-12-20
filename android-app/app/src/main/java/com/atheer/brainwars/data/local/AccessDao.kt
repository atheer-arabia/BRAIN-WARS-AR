package com.atheer.brainwars.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface AccessDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: AppUserEntity)

    @Query("SELECT * FROM app_users WHERE id = :id AND active = 1 LIMIT 1")
    suspend fun getActiveUser(id: String): AppUserEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertGuardianLink(link: GuardianLinkEntity)

    @Query("""
        SELECT * FROM guardian_links
        WHERE guardianUserId = :guardianId AND verificationStatus = 'verified' AND revokedAt IS NULL
    """)
    fun observeVerifiedLinksForGuardian(guardianId: String): Flow<List<GuardianLinkEntity>>

    @Query("""
        SELECT * FROM guardian_links
        WHERE guardianUserId = :guardianId AND studentId = :studentId
        AND verificationStatus = 'verified' AND revokedAt IS NULL LIMIT 1
    """)
    suspend fun getVerifiedLink(guardianId: String, studentId: String): GuardianLinkEntity?

    @Query("UPDATE guardian_links SET revokedAt = :revokedAt WHERE id = :linkId AND revokedAt IS NULL")
    suspend fun revokeGuardianLink(linkId: String, revokedAt: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertConsent(consent: ConsentRecordEntity)

    @Query("""
        SELECT * FROM consent_records
        WHERE studentId = :studentId AND guardianUserId = :guardianId
        AND consentType = :consentType AND status = 'granted'
        AND revokedAt IS NULL AND (expiresAt IS NULL OR expiresAt > :now)
        ORDER BY recordedAt DESC LIMIT 1
    """)
    suspend fun getActiveConsent(studentId: String, guardianId: String, consentType: String, now: Long): ConsentRecordEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSharingGrant(grant: SharingGrantEntity)

    @Query("""
        SELECT * FROM sharing_grants
        WHERE studentId = :studentId AND guardianUserId = :guardianId
        AND revokedAt IS NULL
    """)
    fun observeActiveSharingGrants(studentId: String, guardianId: String): Flow<List<SharingGrantEntity>>

    @Query("""
        SELECT * FROM sharing_grants
        WHERE studentId = :studentId AND guardianUserId = :guardianId
        AND fieldKey = :fieldKey AND revokedAt IS NULL LIMIT 1
    """)
    suspend fun getActiveGrant(studentId: String, guardianId: String, fieldKey: String): SharingGrantEntity?

    @Query("UPDATE sharing_grants SET revokedAt = :revokedAt WHERE id = :grantId AND revokedAt IS NULL")
    suspend fun revokeSharingGrant(grantId: String, revokedAt: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertHomeAssignment(assignment: HomePracticeAssignmentEntity)

    @Query("""
        SELECT * FROM home_practice_assignments
        WHERE guardianUserId = :guardianId AND studentId = :studentId
        ORDER BY createdAt DESC
    """)
    fun observeHomeAssignments(guardianId: String, studentId: String): Flow<List<HomePracticeAssignmentEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertGuardianFeedback(feedback: GuardianFeedbackEntity)

    @Transaction
    suspend fun canGuardianReadField(
        guardianId: String,
        studentId: String,
        fieldKey: String,
        now: Long
    ): Boolean {
        val link = getVerifiedLink(guardianId, studentId) ?: return false
        val consent = getActiveConsent(studentId, guardianId, "student_data_sharing", now) ?: return false
        val grant = getActiveGrant(studentId, guardianId, fieldKey) ?: return false
        return link.revokedAt == null && consent.revokedAt == null && grant.revokedAt == null
    }
}
