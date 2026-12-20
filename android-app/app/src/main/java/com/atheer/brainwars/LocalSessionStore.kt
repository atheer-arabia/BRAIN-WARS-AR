package com.atheer.brainwars

import android.content.Context
import java.util.UUID

/**
 * Single-device prototype identity only.
 * This is not authentication and must not be used as a production access boundary.
 */
class LocalSessionStore(context: Context) {
    private val preferences = context.getSharedPreferences("brain_wars_local_session", Context.MODE_PRIVATE)

    fun teacherId(): String? = preferences.getString(KEY_TEACHER_ID, null)

    fun teacherName(): String? = preferences.getString(KEY_TEACHER_NAME, null)

    fun saveTeacher(name: String): String {
        val id = UUID.randomUUID().toString()
        preferences.edit()
            .putString(KEY_TEACHER_ID, id)
            .putString(KEY_TEACHER_NAME, name.trim())
            .apply()
        return id
    }

    fun clearTeacher() {
        preferences.edit().remove(KEY_TEACHER_ID).remove(KEY_TEACHER_NAME).apply()
    }

    companion object {
        private const val KEY_TEACHER_ID = "teacher_id"
        private const val KEY_TEACHER_NAME = "teacher_name"
    }
}
