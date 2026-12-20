package com.atheer.brainwars.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
abstract class StudentEnrollmentDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    protected abstract suspend fun insertStudentProfile(profile: BeneficiaryEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    protected abstract suspend fun insertStudentUser(user: AppUserEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    protected abstract suspend fun insertAudit(event: AuditEventEntity)

    @Query("SELECT * FROM app_users WHERE id = :teacherId AND role = 'teacher' AND active = 1 LIMIT 1")
    protected abstract suspend fun findActiveTeacher(teacherId: String): AppUserEntity?

    @Transaction
    open suspend fun enrollStudent(profile: BeneficiaryEntity): Boolean {
        val teacher = findActiveTeacher(profile.teacherUserId) ?: return false
        if (profile.id.isBlank() || profile.displayName.isBlank()) return false
        insertStudentUser(
            AppUserEntity(
                id = profile.id,
                displayName = profile.displayName,
                role = UserRoles.STUDENT,
                createdAt = profile.createdAt
            )
        )
        insertStudentProfile(profile)
        insertAudit(
            AuditEventEntity(
                id = "student-created:" + profile.id,
                actorUserId = teacher.id,
                studentId = profile.id,
                action = "student_profile_created",
                targetType = "student_profile",
                targetId = profile.id,
                occurredAt = profile.createdAt
            )
        )
        return true
    }
}
