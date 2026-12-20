package com.atheer.brainwars.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AccessControlTest {
    private lateinit var database: BrainWarsDatabase
    private lateinit var brainDao: BrainWarsDao
    private lateinit var accessDao: AccessDao

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, BrainWarsDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        brainDao = database.brainWarsDao()
        accessDao = database.accessDao()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun guardianNeedsVerifiedLinkConsentAndFieldGrant() = runBlocking {
        val now = System.currentTimeMillis()
        val teacherId = "teacher-1"
        val guardianId = "guardian-1"
        val studentId = "student-1"

        accessDao.insertUser(AppUserEntity(teacherId, "Teacher", UserRoles.TEACHER, now))
        accessDao.insertUser(AppUserEntity(guardianId, "Guardian", UserRoles.GUARDIAN, now))
        accessDao.insertUser(AppUserEntity(studentId, "Student", UserRoles.STUDENT, now))
        brainDao.insertBeneficiary(
            BeneficiaryEntity(
                id = studentId,
                displayName = "Student One",
                ageBand = "6-8",
                teacherUserId = teacherId,
                createdAt = now,
                updatedAt = now
            )
        )
        accessDao.insertGuardianLink(
            GuardianLinkEntity("link-1", guardianId, studentId, "verified", now)
        )

        assertFalse(accessDao.canGuardianReadField(guardianId, studentId, "student_name", now))

        accessDao.insertConsent(
            ConsentRecordEntity("consent-1", studentId, guardianId, "student_data_sharing", "granted", now)
        )
        assertFalse(accessDao.canGuardianReadField(guardianId, studentId, "student_name", now))

        accessDao.insertSharingGrant(
            SharingGrantEntity("grant-1", studentId, guardianId, "student_name", teacherId, now)
        )
        assertTrue(accessDao.canGuardianReadField(guardianId, studentId, "student_name", now))
        assertTrue(accessDao.getGuardianVisibleStudentNameAtRead(guardianId, studentId, now) == "Student One")

        accessDao.revokeSharingGrant("grant-1", now + 1)
        assertFalse(accessDao.canGuardianReadField(guardianId, studentId, "student_name", now + 2))
        assertNull(accessDao.getGuardianVisibleStudentNameAtRead(guardianId, studentId, now + 2))
    }

    @Test
    fun teacherCannotAssignActivityToAnotherTeachersStudent() = runBlocking {
        val now = System.currentTimeMillis()
        accessDao.insertUser(AppUserEntity("teacher-a", "A", UserRoles.TEACHER, now))
        accessDao.insertUser(AppUserEntity("teacher-b", "B", UserRoles.TEACHER, now))
        accessDao.insertUser(AppUserEntity("student-a", "Student", UserRoles.STUDENT, now))
        brainDao.insertBeneficiary(
            BeneficiaryEntity(
                id = "student-a",
                displayName = "Student",
                ageBand = "6-8",
                teacherUserId = "teacher-a",
                createdAt = now,
                updatedAt = now
            )
        )
        brainDao.insertActivity(
            ActivityDefinitionEntity(
                id = "activity-1",
                title = "Shape match",
                skillDomain = "Visual",
                objective = "Match basic shapes",
                authorTeacherId = "teacher-a",
                definitionJson = """{"template":"matching"}""",
                reviewStatus = "approved",
                updatedAt = now
            )
        )

        val unauthorized = accessDao.createStudentAssignmentIfAuthorized(
            ActivityAssignmentEntity("assignment-1", "student-a", "activity-1", "teacher-b", createdAt = now)
        )
        assertFalse(unauthorized)

        val authorized = accessDao.createStudentAssignmentIfAuthorized(
            ActivityAssignmentEntity("assignment-2", "student-a", "activity-1", "teacher-a", createdAt = now)
        )
        assertTrue(authorized)
    }

    @Test
    fun expiredConsentDeniesGuardianRead() = runBlocking {
        val now = System.currentTimeMillis()
        accessDao.insertUser(AppUserEntity("guardian-exp", "Guardian", UserRoles.GUARDIAN, now))
        accessDao.insertGuardianLink(
            GuardianLinkEntity("link-exp", "guardian-exp", "student-exp", "verified", now)
        )
        accessDao.insertConsent(
            ConsentRecordEntity(
                "consent-exp", "student-exp", "guardian-exp",
                "student_data_sharing", "granted", now, expiresAt = now + 10
            )
        )
        accessDao.insertSharingGrant(
            SharingGrantEntity("grant-exp", "student-exp", "guardian-exp", "home_practice", "teacher-x", now)
        )

        assertTrue(accessDao.canGuardianReadField("guardian-exp", "student-exp", "home_practice", now + 5))
        assertFalse(accessDao.canGuardianReadField("guardian-exp", "student-exp", "home_practice", now + 20))
    }
    @Test
    fun newerRevokedConsentOverridesEarlierGrant() = runBlocking {
        val now = System.currentTimeMillis()
        accessDao.insertUser(AppUserEntity("guardian-revoke", "Guardian", UserRoles.GUARDIAN, now))
        accessDao.insertGuardianLink(
            GuardianLinkEntity("link-revoke", "guardian-revoke", "student-revoke", "verified", now)
        )
        accessDao.insertConsent(
            ConsentRecordEntity(
                "consent-granted", "student-revoke", "guardian-revoke",
                "student_data_sharing", "granted", now
            )
        )
        accessDao.insertSharingGrant(
            SharingGrantEntity("grant-revoke", "student-revoke", "guardian-revoke", "student_name", "teacher-z", now)
        )
        assertTrue(accessDao.canGuardianReadField("guardian-revoke", "student-revoke", "student_name", now + 1))

        accessDao.insertConsent(
            ConsentRecordEntity(
                "consent-withdrawn", "student-revoke", "guardian-revoke",
                "student_data_sharing", "revoked", now + 2, revokedAt = now + 2
            )
        )
        assertFalse(accessDao.canGuardianReadField("guardian-revoke", "student-revoke", "student_name", now + 3))
    }

    @Test
    fun teacherCannotAddGoalOrSessionToAnotherTeachersStudent() = runBlocking {
        val now = System.currentTimeMillis()
        accessDao.insertUser(AppUserEntity("teacher-own", "Own", UserRoles.TEACHER, now))
        accessDao.insertUser(AppUserEntity("teacher-other", "Other", UserRoles.TEACHER, now))
        brainDao.insertBeneficiary(
            BeneficiaryEntity(
                id = "student-own", displayName = "Student", ageBand = "6-8",
                teacherUserId = "teacher-own", createdAt = now, updatedAt = now
            )
        )

        assertFalse(
            brainDao.addGoalForTeacher(
                GoalEntity("goal-x", "student-own", "Goal", createdAt = now, updatedAt = now),
                "teacher-other"
            )
        )
        assertFalse(
            brainDao.createSessionForTeacher(
                SessionEntity("session-x", "student-own", createdAt = now, updatedAt = now),
                "teacher-other"
            )
        )
        assertTrue(
            brainDao.addGoalForTeacher(
                GoalEntity("goal-own", "student-own", "Goal", createdAt = now, updatedAt = now),
                "teacher-own"
            )
        )
    }
}
