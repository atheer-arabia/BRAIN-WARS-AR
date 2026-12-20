package com.atheer.brainwars

import android.util.Log
import com.atheer.brainwars.data.local.AttemptEventEntity
import kotlinx.coroutines.launch
import org.json.JSONObject

/**
 * JNI entry point called by Unity.
 * Events are accepted only for the session/activity explicitly configured by the native host.
 */
object UnityEventReceiver {
    private const val TAG = "BrainWarsUnity"
    private const val PROTOCOL_VERSION = 1
    private const val MAX_ID_LENGTH = 128
    private const val MAX_PAYLOAD_CHARS = 4096
    private const val MAX_ATTEMPT_NUMBER = 1000
    private const val MAX_RESPONSE_TIME_MS = 3_600_000L
    private const val EVENT_ACTIVITY_READY = "ActivityReady"
    private const val EVENT_ATTEMPT_RECORDED = "AttemptRecorded"
    private const val EVENT_ACTIVITY_COMPLETED = "ActivityCompleted"

    @Volatile private var application: BrainWarsApplication? = null
    @Volatile private var activeContext: SessionContext? = null

    private data class SessionContext(
        val teacherId: String,
        val studentId: String,
        val sessionId: String,
        val activityId: String
    )

    @JvmStatic
    fun configure(
        app: BrainWarsApplication,
        teacherId: String,
        studentId: String,
        sessionId: String,
        activityId: String
    ) {
        require(teacherId.isNotBlank() && studentId.isNotBlank())
        require(sessionId.isNotBlank() && activityId.isNotBlank())
        application = app
        activeContext = SessionContext(teacherId, studentId, sessionId, activityId)
    }

    @JvmStatic
    fun clearSession() {
        activeContext = null
    }

    @JvmStatic
    fun onUnityEvent(json: String) {
        try {
            val event = JSONObject(json)
            require(event.optInt("protocolVersion") == PROTOCOL_VERSION) {
                "Unsupported Unity bridge protocol"
            }
            val eventId = event.optString("eventId")
            val sessionId = event.optString("sessionId")
            val activityId = event.optString("activityId")
            val eventName = event.optString("eventName")
            val occurredAt = event.optLong("timestampEpochMs", 0L)
            require(eventId.isNotBlank()) { "Missing eventId" }
            require(sessionId.isNotBlank()) { "Missing sessionId" }
            require(activityId.isNotBlank()) { "Missing activityId" }
            require(eventId.length <= MAX_ID_LENGTH && sessionId.length <= MAX_ID_LENGTH && activityId.length <= MAX_ID_LENGTH) {
                "Identifier exceeds bounds"
            }
            require(occurredAt > 0L) { "Missing event timestamp" }
            require(eventName == EVENT_ACTIVITY_READY || eventName == EVENT_ATTEMPT_RECORDED || eventName == EVENT_ACTIVITY_COMPLETED) {
                "Unsupported Unity event"
            }
            val rawPayload = event.optString("payloadJson", "{}")
            require(rawPayload.length <= MAX_PAYLOAD_CHARS) { "Payload exceeds bounds" }

            val context = activeContext ?: return
            if (context.sessionId != sessionId || context.activityId != activityId) {
                Log.w(TAG, "Rejected event outside active session context")
                return
            }
            val app = application ?: return
            val payload = JSONObject(rawPayload)

            app.ioScope.launch {
                val dao = app.database.brainWarsDao()
                val session = dao.getSession(context.sessionId) ?: return@launch
                if (session.beneficiaryId != context.studentId || session.status != "in_progress") return@launch
                if (dao.getBeneficiaryForTeacher(context.studentId, context.teacherId) == null) return@launch
                if (!dao.isActivityInSession(context.sessionId, context.activityId)) return@launch
                if (dao.getActivity(context.activityId)?.reviewStatus != "approved") return@launch

                when (eventName) {
                    EVENT_ACTIVITY_READY -> {
                        Log.i(TAG, "Validated Unity activity readiness for active session")
                    }
                    EVENT_ATTEMPT_RECORDED -> {
                        val attemptNumber = payload.optInt("attempt", 0)
                        if (attemptNumber !in 1..MAX_ATTEMPT_NUMBER || !payload.has("isCorrect")) return@launch
                        val responseTime = if (payload.has("responseTimeMs")) payload.optLong("responseTimeMs") else null
                        if (responseTime != null && responseTime !in 0L..MAX_RESPONSE_TIME_MS) return@launch
                        val supportLevel = payload.optString("supportLevel").takeIf { it.isNotBlank() }
                        dao.recordAttemptIfNew(
                            AttemptEventEntity(
                                eventId = eventId,
                                sessionId = context.sessionId,
                                activityId = context.activityId,
                                attemptNumber = attemptNumber,
                                outcome = if (payload.optBoolean("isCorrect")) "correct" else "incorrect",
                                responseTimeMs = responseTime,
                                supportLevel = supportLevel,
                                occurredAt = occurredAt
                            )
                        )
                    }
                    EVENT_ACTIVITY_COMPLETED -> {
                        dao.updateSessionForTeacher(
                            sessionId = context.sessionId,
                            studentId = context.studentId,
                            teacherId = context.teacherId,
                            status = "completed",
                            startedAt = session.startedAt,
                            endedAt = occurredAt,
                            updatedAt = occurredAt
                        )
                        clearSession()
                    }
                }
            }
        } catch (error: Exception) {
            Log.e(TAG, "Rejected malformed Unity event", error)
        }
    }
}
