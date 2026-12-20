package com.atheer.brainwars.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

object UserRoles {
    const val TEACHER = "teacher"
    const val GUARDIAN = "guardian"
    const val STUDENT = "student"

    fun isValid(role: String): Boolean = role == TEACHER || role == GUARDIAN || role == STUDENT
}

@Dao
interface AccessDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: AppUserEntity)

    @Query("SELECT * FROM app_users WHERE id = :id AND active = 1 LIMIT 1")
    suspend fun getActiveUser(id: String): AppUserEntity?

    @Query("SELECT * FROM app_users WHERE id = :id AND role = :role AND active = 1 LIMIT 1")
    suspend fun getActiveUserWithRole(id: String, role: String): AppUserEntity?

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

    @Query("""
        UPDATE guardian_links SET verificationStatus = :status, linkedAt = :linkedAt, revokedAt = NULL
        WHERE guardianUserId = :guardianId AND studentId = :studentId
    """)
    suspend fun reactivateGuardianLink(guardianId: String, studentId: String, status: String, linkedAt: Long): Int

    @Query("SELECT * FROM guardian_links WHERE id = :linkId LIMIT 1")
    suspend fun getGuardianLinkById(linkId: String): GuardianLinkEntity?

    @Query("UPDATE guardian_links SET revokedAt = :revokedAt WHERE id = :linkId AND revokedAt IS NULL")
    suspend fun revokeGuardianLink(linkId: String, revokedAt: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertConsent(consent: ConsentRecordEntity)

    @Query("""
        SELECT * FROM consent_records
        WHERE studentId = :studentId AND guardianUserId = :guardianId
        AND consentType = :consentType
        ORDER BY recordedAt DESC LIMIT 1
    """)
    suspend fun getLatestConsent(studentId: String, guardianId: String, consentType: String): ConsentRecordEntity?

    @Transaction
    suspend fun hasValidConsent(studentId: String, guardianId: String, consentType: String, now: Long): Boolean {
        val latest = getLatestConsent(studentId, guardianId, consentType) ?: return false
        return latest.status == "granted" &&
            latest.revokedAt == null &&
            (latest.expiresAt == null || latest.expiresAt > now)
    }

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

    @Query("""
        UPDATE sharing_grants SET grantedByTeacherId = :teacherId, grantedAt = :grantedAt, revokedAt = NULL
        WHERE studentId = :studentId AND guardianUserId = :guardianId AND fieldKey = :fieldKey
    """)
    suspend fun reactivateSharingGrant(studentId: String, guardianId: String, fieldKey: String, teacherId: String, grantedAt: Long): Int

    @Query("SELECT * FROM sharing_grants WHERE id = :grantId LIMIT 1")
    suspend fun getSharingGrantById(grantId: String): SharingGrantEntity?

    @Query("UPDATE sharing_grants SET revokedAt = :revokedAt WHERE id = :grantId AND revokedAt IS NULL")
    suspend fun revokeSharingGrant(grantId: String, revokedAt: Long): Int

    @Query("""
        SELECT beneficiaries.displayName FROM beneficiaries
        INNER JOIN guardian_links ON guardian_links.studentId = beneficiaries.id
        INNER JOIN app_users ON app_users.id = guardian_links.guardianUserId
        INNER JOIN consent_records ON consent_records.studentId = beneficiaries.id
            AND consent_records.guardianUserId = guardian_links.guardianUserId
        INNER JOIN sharing_grants ON sharing_grants.studentId = beneficiaries.id
            AND sharing_grants.guardianUserId = guardian_links.guardianUserId
        WHERE beneficiaries.id = :studentId
        AND guardian_links.guardianUserId = :guardianId
        AND app_users.role = 'guardian' AND app_users.active = 1
        AND guardian_links.verificationStatus = 'verified' AND guardian_links.revokedAt IS NULL
        AND consent_records.id = (
            SELECT latest.id FROM consent_records AS latest
            WHERE latest.studentId = beneficiaries.id
            AND latest.guardianUserId = guardian_links.guardianUserId
            AND latest.consentType = 'student_data_sharing'
            ORDER BY latest.recordedAt DESC LIMIT 1
        )
        AND consent_records.status = 'granted' AND consent_records.revokedAt IS NULL
        AND (consent_records.expiresAt IS NULL OR consent_records.expiresAt > :now)
        AND sharing_grants.fieldKey = 'student_name' AND sharing_grants.revokedAt IS NULL
        AND beneficiaries.archived = 0 LIMIT 1
    """)
    suspend fun getGuardianVisibleStudentNameAtRead(guardianId: String, studentId: String, now: Long): String?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertHomeAssignment(assignment: HomePracticeAssignmentEntity)

    @Query("""
        SELECT home_practice_assignments.* FROM home_practice_assignments
        INNER JOIN guardian_links ON guardian_links.studentId = home_practice_assignments.studentId
            AND guardian_links.guardianUserId = home_practice_assignments.guardianUserId
        INNER JOIN app_users ON app_users.id = home_practice_assignments.guardianUserId
        INNER JOIN consent_records ON consent_records.studentId = home_practice_assignments.studentId
            AND consent_records.guardianUserId = home_practice_assignments.guardianUserId
        INNER JOIN sharing_grants ON sharing_grants.studentId = home_practice_assignments.studentId
            AND sharing_grants.guardianUserId = home_practice_assignments.guardianUserId
        WHERE home_practice_assignments.guardianUserId = :guardianId
        AND home_practice_assignments.studentId = :studentId
        AND app_users.role = 'guardian' AND app_users.active = 1
        AND guardian_links.verificationStatus = 'verified' AND guardian_links.revokedAt IS NULL
        AND consent_records.id = (
            SELECT latest.id FROM consent_records AS latest
            WHERE latest.studentId = home_practice_assignments.studentId
            AND latest.guardianUserId = home_practice_assignments.guardianUserId
            AND latest.consentType = 'student_data_sharing'
            ORDER BY latest.recordedAt DESC LIMIT 1
        )
        AND consent_records.status = 'granted' AND consent_records.revokedAt IS NULL
        AND (consent_records.expiresAt IS NULL OR consent_records.expiresAt > :now)
        AND sharing_grants.fieldKey = 'home_practice' AND sharing_grants.revokedAt IS NULL
        ORDER BY home_practice_assignments.createdAt DESC
    """)
    suspend fun getAuthorizedHomeAssignmentsAtRead(guardianId: String, studentId: String, now: Long): List<HomePracticeAssignmentEntity>

    @Query("""
        SELECT * FROM home_practice_assignments
        WHERE id = :assignmentId AND guardianUserId = :guardianId AND studentId = :studentId LIMIT 1
    """)
    suspend fun getGuardianAssignment(assignmentId: String, guardianId: String, studentId: String): HomePracticeAssignmentEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertGuardianFeedback(feedback: GuardianFeedbackEntity)

    @Query("""
        SELECT beneficiaries.id FROM beneficiaries
        WHERE beneficiaries.id = :studentId AND beneficiaries.teacherUserId = :teacherId
        AND beneficiaries.archived = 0 LIMIT 1
    """)
    suspend fun teacherOwnsStudent(teacherId: String, studentId: String): String?

    @Query("SELECT * FROM activity_definitions WHERE id = :activityId AND reviewStatus = 'approved' LIMIT 1")
    suspend fun getApprovedActivity(activityId: String): ActivityDefinitionEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertActivityAssignment(assignment: ActivityAssignmentEntity)

    @Query("""
        SELECT activity_assignments.* FROM activity_assignments
        INNER JOIN beneficiaries ON beneficiaries.id = activity_assignments.studentId
        INNER JOIN app_users ON app_users.id = beneficiaries.teacherUserId
        WHERE activity_assignments.studentId = :studentId
        AND app_users.role = 'teacher' AND app_users.active = 1
        AND beneficiaries.teacherUserId = :teacherId
        AND beneficiaries.archived = 0
        ORDER BY activity_assignments.createdAt DESC
    """)
    fun observeTeacherAssignments(teacherId: String, studentId: String): Flow<List<ActivityAssignmentEntity>>

    @Query("""
        SELECT activity_assignments.* FROM activity_assignments
        INNER JOIN activity_definitions ON activity_definitions.id = activity_assignments.activityId
        INNER JOIN app_users ON app_users.id = activity_assignments.studentId
        WHERE activity_assignments.studentId = :studentId
        AND app_users.role = 'student' AND app_users.active = 1
        AND activity_assignments.status IN ('assigned', 'in_progress')
        AND activity_definitions.reviewStatus = 'approved'
        ORDER BY activity_assignments.createdAt DESC
    """)
    fun observeStudentAssignments(studentId: String): Flow<List<ActivityAssignmentEntity>>

    @Query("""
        UPDATE activity_assignments SET status = :status, completedAt = :completedAt
        WHERE id = :assignmentId AND studentId = :studentId
    """)
    suspend fun updateStudentAssignmentStatus(assignmentId: String, studentId: String, status: String, completedAt: Long?): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAuditEvent(event: AuditEventEntity)

    @Query("SELECT * FROM audit_events WHERE studentId = :studentId ORDER BY occurredAt DESC")
    fun observeStudentAuditEvents(studentId: String): Flow<List<AuditEventEntity>>

    @Transaction
    suspend fun canGuardianReadField(
        guardianId: String,
        studentId: String,
        fieldKey: String,
        now: Long
    ): Boolean {
        if (getActiveUserWithRole(guardianId, UserRoles.GUARDIAN) == null) return false
        val link = getVerifiedLink(guardianId, studentId) ?: return false
        if (!hasValidConsent(studentId, guardianId, "student_data_sharing", now)) return false
        val grant = getActiveGrant(studentId, guardianId, fieldKey) ?: return false
        return link.revokedAt == null && grant.revokedAt == null
    }

    @Transaction
    suspend fun revokeGuardianLinkIfAuthorized(teacherId: String, linkId: String, now: Long): Boolean {
        if (getActiveUserWithRole(teacherId, UserRoles.TEACHER) == null) return false
        val link = getGuardianLinkById(linkId) ?: return false
        if (teacherOwnsStudent(teacherId, link.studentId) == null) return false
        val changed = revokeGuardianLink(linkId, now)
        if (changed == 0) return false
        insertAuditEvent(
            AuditEventEntity("link-revoked:" + linkId + ":" + now, teacherId, link.studentId,
                "guardian_link_revoked", "guardian_link", linkId, now)
        )
        return true
    }

    @Transaction
    suspend fun revokeSharingGrantIfAuthorized(teacherId: String, grantId: String, now: Long): Boolean {
        if (getActiveUserWithRole(teacherId, UserRoles.TEACHER) == null) return false
        val grant = getSharingGrantById(grantId) ?: return false
        if (teacherOwnsStudent(teacherId, grant.studentId) == null) return false
        val changed = revokeSharingGrant(grantId, now)
        if (changed == 0) return false
        insertAuditEvent(
            AuditEventEntity("grant-revoked:" + grantId + ":" + now, teacherId, grant.studentId,
                "sharing_grant_revoked", "sharing_grant", grantId, now)
        )
        return true
    }

    @Transaction
    suspend fun recordGuardianConsentIfAuthorized(consent: ConsentRecordEntity): Boolean {
        if (getActiveUserWithRole(consent.guardianUserId, UserRoles.GUARDIAN) == null) return false
        if (getVerifiedLink(consent.guardianUserId, consent.studentId) == null) return false
        if (consent.consentType != "student_data_sharing") return false
        if (consent.status != "granted" && consent.status != "revoked") return false
        insertConsent(consent)
        insertAuditEvent(
            AuditEventEntity(
                id = "consent:" + consent.id,
                actorUserId = consent.guardianUserId,
                studentId = consent.studentId,
                action = "guardian_consent_" + consent.status,
                targetType = "consent_record",
                targetId = consent.id,
                occurredAt = consent.recordedAt
            )
        )
        return true
    }

    @Transaction
    suspend fun createHomePracticeAssignmentIfAuthorized(
        assignment: HomePracticeAssignmentEntity
    ): Boolean {
        if (getActiveUserWithRole(assignment.assignedByTeacherId, UserRoles.TEACHER) == null) return false
        if (getActiveUserWithRole(assignment.guardianUserId, UserRoles.GUARDIAN) == null) return false
        if (teacherOwnsStudent(assignment.assignedByTeacherId, assignment.studentId) == null) return false
        if (getVerifiedLink(assignment.guardianUserId, assignment.studentId) == null) return false
        if (!hasValidConsent(assignment.studentId, assignment.guardianUserId, "student_data_sharing", assignment.createdAt)) return false
        if (getActiveGrant(assignment.studentId, assignment.guardianUserId, "home_practice") == null) return false
        if (getApprovedActivity(assignment.activityId) == null) return false
        insertHomeAssignment(assignment)
        insertAuditEvent(
            AuditEventEntity(
                id = "home-assignment:" + assignment.id,
                actorUserId = assignment.assignedByTeacherId,
                studentId = assignment.studentId,
                action = "home_practice_assigned",
                targetType = "home_practice_assignment",
                targetId = assignment.id,
                occurredAt = assignment.createdAt
            )
        )
        return true
    }

    @Transaction
    suspend fun verifyGuardianLinkIfAuthorized(
        teacherId: String,
        guardianId: String,
        studentId: String,
        linkId: String,
        now: Long
    ): Boolean {
        if (getActiveUserWithRole(teacherId, UserRoles.TEACHER) == null) return false
        if (getActiveUserWithRole(guardianId, UserRoles.GUARDIAN) == null) return false
        if (teacherOwnsStudent(teacherId, studentId) == null) return false
        val existing = getVerifiedLink(guardianId, studentId)
        if (existing != null) return true
        val updated = reactivateGuardianLink(guardianId, studentId, "verified", now)
        if (updated == 0) {
            insertGuardianLink(
                GuardianLinkEntity(
                    id = linkId,
                    guardianUserId = guardianId,
                    studentId = studentId,
                    verificationStatus = "verified",
                    linkedAt = now
                )
            )
        }
        insertAuditEvent(
            AuditEventEntity(linkId + ":verified", teacherId, studentId, "guardian_link_verified", "guardian_link", linkId, now)
        )
        return true
    }

    @Transaction
    suspend fun grantFieldToGuardianIfAuthorized(
        teacherId: String,
        guardianId: String,
        studentId: String,
        fieldKey: String,
        grantId: String,
        now: Long
    ): Boolean {
        if (getActiveUserWithRole(teacherId, UserRoles.TEACHER) == null) return false
        if (getActiveUserWithRole(guardianId, UserRoles.GUARDIAN) == null) return false
        if (teacherOwnsStudent(teacherId, studentId) == null) return false
        if (getVerifiedLink(guardianId, studentId) == null) return false
        if (!hasValidConsent(studentId, guardianId, "student_data_sharing", now)) return false
        val updated = reactivateSharingGrant(studentId, guardianId, fieldKey, teacherId, now)
        if (updated == 0) {
            insertSharingGrant(
                SharingGrantEntity(grantId, studentId, guardianId, fieldKey, teacherId, now)
            )
        }
        insertAuditEvent(
            AuditEventEntity(grantId + ":granted", teacherId, studentId, "sharing_granted", "sharing_grant", grantId, now)
        )
        return true
    }

    @Transaction
    suspend fun completeStudentAssignmentIfAuthorized(
        studentId: String,
        assignmentId: String,
        status: String,
        completedAt: Long?
    ): Boolean {
        if (getActiveUserWithRole(studentId, UserRoles.STUDENT) == null) return false
        if (status != "in_progress" && status != "completed") return false
        val changed = updateStudentAssignmentStatus(assignmentId, studentId, status, completedAt)
        if (changed == 0) return false
        insertAuditEvent(
            AuditEventEntity(
                id = "student-assignment:" + assignmentId + ":" + status,
                actorUserId = studentId,
                studentId = studentId,
                action = "student_assignment_" + status,
                targetType = "activity_assignment",
                targetId = assignmentId,
                occurredAt = completedAt ?: System.currentTimeMillis()
            )
        )
        return true
    }

    @Transaction
    suspend fun createStudentAssignmentIfAuthorized(
        assignment: ActivityAssignmentEntity
    ): Boolean {
        if (getActiveUserWithRole(assignment.assignedByTeacherId, UserRoles.TEACHER) == null) return false
        if (teacherOwnsStudent(assignment.assignedByTeacherId, assignment.studentId) == null) return false
        if (getApprovedActivity(assignment.activityId) == null) return false
        insertActivityAssignment(assignment)
        insertAuditEvent(
            AuditEventEntity(
                id = "assignment:${assignment.id}",
                actorUserId = assignment.assignedByTeacherId,
                studentId = assignment.studentId,
                action = "activity_assigned",
                targetType = "activity_assignment",
                targetId = assignment.id,
                occurredAt = assignment.createdAt
            )
        )
        return true
    }

    @Transaction
    suspend fun recordGuardianFeedbackIfAuthorized(feedback: GuardianFeedbackEntity): Boolean {
        if (getActiveUserWithRole(feedback.guardianUserId, UserRoles.GUARDIAN) == null) return false
        if (getVerifiedLink(feedback.guardianUserId, feedback.studentId) == null) return false
        if (!hasValidConsent(feedback.studentId, feedback.guardianUserId, "student_data_sharing", feedback.createdAt)) return false
        if (getActiveGrant(feedback.studentId, feedback.guardianUserId, "home_practice") == null) return false
        if (getGuardianAssignment(feedback.assignmentId, feedback.guardianUserId, feedback.studentId) == null) return false
        insertGuardianFeedback(feedback)
        insertAuditEvent(
            AuditEventEntity(
                id = "feedback:${feedback.id}",
                actorUserId = feedback.guardianUserId,
                studentId = feedback.studentId,
                action = "guardian_feedback_submitted",
                targetType = "home_practice_assignment",
                targetId = feedback.assignmentId,
                occurredAt = feedback.createdAt
            )
        )
        return true
    }
}
