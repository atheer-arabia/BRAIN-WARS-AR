package com.atheer.brainwars.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        BeneficiaryEntity::class,
        GoalEntity::class,
        ActivityDefinitionEntity::class,
        SessionEntity::class,
        SessionActivityEntity::class,
        AttemptEventEntity::class,
        AppUserEntity::class,
        GuardianLinkEntity::class,
        ConsentRecordEntity::class,
        SharingGrantEntity::class,
        HomePracticeAssignmentEntity::class,
        GuardianFeedbackEntity::class,
        ActivityAssignmentEntity::class,
        AuditEventEntity::class
    ],
    version = 4,
    exportSchema = true
)
abstract class BrainWarsDatabase : RoomDatabase() {
    abstract fun brainWarsDao(): BrainWarsDao
    abstract fun accessDao(): AccessDao
    abstract fun studentEnrollmentDao(): StudentEnrollmentDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS app_users (id TEXT NOT NULL, displayName TEXT NOT NULL, role TEXT NOT NULL, createdAt INTEGER NOT NULL, active INTEGER NOT NULL, PRIMARY KEY(id))")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_app_users_role ON app_users(role)")
                db.execSQL("CREATE TABLE IF NOT EXISTS guardian_links (id TEXT NOT NULL, guardianUserId TEXT NOT NULL, studentId TEXT NOT NULL, verificationStatus TEXT NOT NULL, linkedAt INTEGER NOT NULL, revokedAt INTEGER, PRIMARY KEY(id))")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_guardian_links_guardianUserId ON guardian_links(guardianUserId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_guardian_links_studentId ON guardian_links(studentId)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_guardian_links_guardianUserId_studentId ON guardian_links(guardianUserId, studentId)")
                db.execSQL("CREATE TABLE IF NOT EXISTS consent_records (id TEXT NOT NULL, studentId TEXT NOT NULL, guardianUserId TEXT NOT NULL, consentType TEXT NOT NULL, status TEXT NOT NULL, recordedAt INTEGER NOT NULL, expiresAt INTEGER, revokedAt INTEGER, PRIMARY KEY(id))")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_consent_records_studentId ON consent_records(studentId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_consent_records_guardianUserId ON consent_records(guardianUserId)")
                db.execSQL("CREATE TABLE IF NOT EXISTS sharing_grants (id TEXT NOT NULL, studentId TEXT NOT NULL, guardianUserId TEXT NOT NULL, fieldKey TEXT NOT NULL, grantedByTeacherId TEXT NOT NULL, grantedAt INTEGER NOT NULL, revokedAt INTEGER, PRIMARY KEY(id))")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_sharing_grants_studentId ON sharing_grants(studentId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_sharing_grants_guardianUserId ON sharing_grants(guardianUserId)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_sharing_grants_studentId_guardianUserId_fieldKey ON sharing_grants(studentId, guardianUserId, fieldKey)")
                db.execSQL("CREATE TABLE IF NOT EXISTS home_practice_assignments (id TEXT NOT NULL, studentId TEXT NOT NULL, guardianUserId TEXT NOT NULL, activityId TEXT NOT NULL, assignedByTeacherId TEXT NOT NULL, instructions TEXT NOT NULL, dueAt INTEGER, status TEXT NOT NULL, createdAt INTEGER NOT NULL, completedAt INTEGER, PRIMARY KEY(id))")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_home_practice_assignments_studentId ON home_practice_assignments(studentId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_home_practice_assignments_guardianUserId ON home_practice_assignments(guardianUserId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_home_practice_assignments_assignedByTeacherId ON home_practice_assignments(assignedByTeacherId)")
                db.execSQL("CREATE TABLE IF NOT EXISTS guardian_feedback (id TEXT NOT NULL, assignmentId TEXT NOT NULL, studentId TEXT NOT NULL, guardianUserId TEXT NOT NULL, completionStatus TEXT NOT NULL, observation TEXT NOT NULL, createdAt INTEGER NOT NULL, PRIMARY KEY(id))")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_guardian_feedback_assignmentId ON guardian_feedback(assignmentId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_guardian_feedback_studentId ON guardian_feedback(studentId)")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE beneficiaries ADD COLUMN teacherUserId TEXT NOT NULL DEFAULT ''")
                db.execSQL("CREATE TABLE IF NOT EXISTS activity_assignments (id TEXT NOT NULL, studentId TEXT NOT NULL, activityId TEXT NOT NULL, assignedByTeacherId TEXT NOT NULL, dueAt INTEGER, status TEXT NOT NULL, createdAt INTEGER NOT NULL, completedAt INTEGER, PRIMARY KEY(id))")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_activity_assignments_studentId ON activity_assignments(studentId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_activity_assignments_activityId ON activity_assignments(activityId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_activity_assignments_assignedByTeacherId ON activity_assignments(assignedByTeacherId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_activity_assignments_studentId_status ON activity_assignments(studentId, status)")
                db.execSQL("CREATE TABLE IF NOT EXISTS audit_events (id TEXT NOT NULL, actorUserId TEXT NOT NULL, studentId TEXT, action TEXT NOT NULL, targetType TEXT NOT NULL, targetId TEXT NOT NULL, occurredAt INTEGER NOT NULL, PRIMARY KEY(id))")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_audit_events_actorUserId ON audit_events(actorUserId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_audit_events_studentId ON audit_events(studentId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_audit_events_occurredAt ON audit_events(occurredAt)")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE activity_definitions ADD COLUMN authorTeacherId TEXT NOT NULL DEFAULT ''")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_activity_definitions_authorTeacherId ON activity_definitions(authorTeacherId)")
            }
        }

        @Volatile private var INSTANCE: BrainWarsDatabase? = null

        fun getInstance(context: Context): BrainWarsDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BrainWarsDatabase::class.java,
                    "brain-wars-local.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4).build().also { INSTANCE = it }
            }
    }
}
