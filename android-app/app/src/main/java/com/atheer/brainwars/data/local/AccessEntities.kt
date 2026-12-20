package com.atheer.brainwars.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "app_users", indices = [Index("role")])
data class AppUserEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val role: String,
    val createdAt: Long,
    val active: Boolean = true
)

@Entity(
    tableName = "guardian_links",
    indices = [Index("guardianUserId"), Index("studentId"), Index(value = ["guardianUserId", "studentId"], unique = true)]
)
data class GuardianLinkEntity(
    @PrimaryKey val id: String,
    val guardianUserId: String,
    val studentId: String,
    val verificationStatus: String = "pending",
    val linkedAt: Long,
    val revokedAt: Long? = null
)

@Entity(tableName = "consent_records", indices = [Index("studentId"), Index("guardianUserId")])
data class ConsentRecordEntity(
    @PrimaryKey val id: String,
    val studentId: String,
    val guardianUserId: String,
    val consentType: String,
    val status: String,
    val recordedAt: Long,
    val expiresAt: Long? = null,
    val revokedAt: Long? = null
)

@Entity(
    tableName = "sharing_grants",
    indices = [Index("studentId"), Index("guardianUserId"), Index(value = ["studentId", "guardianUserId", "fieldKey"], unique = true)]
)
data class SharingGrantEntity(
    @PrimaryKey val id: String,
    val studentId: String,
    val guardianUserId: String,
    val fieldKey: String,
    val grantedByTeacherId: String,
    val grantedAt: Long,
    val revokedAt: Long? = null
)

@Entity(tableName = "home_practice_assignments", indices = [Index("studentId"), Index("guardianUserId"), Index("assignedByTeacherId")])
data class HomePracticeAssignmentEntity(
    @PrimaryKey val id: String,
    val studentId: String,
    val guardianUserId: String,
    val activityId: String,
    val assignedByTeacherId: String,
    val instructions: String,
    val dueAt: Long? = null,
    val status: String = "assigned",
    val createdAt: Long,
    val completedAt: Long? = null
)

@Entity(tableName = "guardian_feedback", indices = [Index("assignmentId"), Index("studentId")])
data class GuardianFeedbackEntity(
    @PrimaryKey val id: String,
    val assignmentId: String,
    val studentId: String,
    val guardianUserId: String,
    val completionStatus: String,
    val observation: String = "",
    val createdAt: Long
)


@Entity(
    tableName = "activity_assignments",
    indices = [Index("studentId"), Index("activityId"), Index("assignedByTeacherId"), Index("studentId", "status")]
)
data class ActivityAssignmentEntity(
    @PrimaryKey val id: String,
    val studentId: String,
    val activityId: String,
    val assignedByTeacherId: String,
    val dueAt: Long? = null,
    val status: String = "assigned",
    val createdAt: Long,
    val completedAt: Long? = null
)

@Entity(
    tableName = "audit_events",
    indices = [Index("actorUserId"), Index("studentId"), Index("occurredAt")]
)
data class AuditEventEntity(
    @PrimaryKey val id: String,
    val actorUserId: String,
    val studentId: String?,
    val action: String,
    val targetType: String,
    val targetId: String,
    val occurredAt: Long
)
