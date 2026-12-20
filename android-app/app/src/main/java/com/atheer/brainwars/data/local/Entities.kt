package com.atheer.brainwars.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "beneficiaries")
data class BeneficiaryEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val ageBand: String,
    @androidx.room.ColumnInfo(defaultValue = "''") val teacherUserId: String = "",
    val notes: String = "",
    val createdAt: Long,
    val updatedAt: Long,
    val archived: Boolean = false
)

@Entity(tableName = "goals", indices = [Index("beneficiaryId")])
data class GoalEntity(
    @PrimaryKey val id: String,
    val beneficiaryId: String,
    val title: String,
    val description: String = "",
    val status: String = "active",
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "activity_definitions", indices = [Index("reviewStatus"), Index("skillDomain"), Index("authorTeacherId")])
data class ActivityDefinitionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val skillDomain: String,
    val objective: String,
    @androidx.room.ColumnInfo(defaultValue = "''") val authorTeacherId: String = "",
    val definitionJson: String,
    val version: Int = 1,
    val reviewStatus: String = "draft",
    val supports2d: Boolean = true,
    val supportsAr: Boolean = false,
    val updatedAt: Long
)

@Entity(tableName = "sessions", indices = [Index("beneficiaryId"), Index("startedAt")])
data class SessionEntity(
    @PrimaryKey val id: String,
    val beneficiaryId: String,
    val status: String = "planned",
    @androidx.room.ColumnInfo(name = "specialistNotes") val teacherPrivateNotes: String = "",
    val startedAt: Long? = null,
    val endedAt: Long? = null,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "session_activities", indices = [Index("sessionId"), Index("activityId")])
data class SessionActivityEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val activityId: String,
    val position: Int,
    val status: String = "pending"
)

@Entity(tableName = "attempt_events", indices = [Index("sessionId"), Index("activityId"), Index("occurredAt")])
data class AttemptEventEntity(
    @PrimaryKey val eventId: String,
    val sessionId: String,
    val activityId: String,
    val attemptNumber: Int,
    val outcome: String,
    val responseTimeMs: Long? = null,
    val supportLevel: String? = null,
    val occurredAt: Long,
    val schemaVersion: Int = 1
)
