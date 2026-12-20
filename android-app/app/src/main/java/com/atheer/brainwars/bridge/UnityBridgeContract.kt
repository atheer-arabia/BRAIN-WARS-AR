package com.atheer.brainwars.bridge

/**
 * Versioned contract between the native Android shell and the Unity runtime.
 * The first prototype will validate this boundary before embedding Unity.
 */
object UnityBridgeContract {
    const val PROTOCOL_VERSION = 1

    enum class Command {
        START_ACTIVITY, PAUSE_ACTIVITY, RESUME_ACTIVITY, END_ACTIVITY,
        SET_DIFFICULTY, SET_ACCESSIBILITY_OPTIONS
    }

    enum class Event {
        ACTIVITY_READY, ACTIVITY_STARTED, ATTEMPT_RECORDED,
        ACTIVITY_COMPLETED, ACTIVITY_INTERRUPTED, ACTIVITY_ERROR
    }

    data class Envelope(
        val protocolVersion: Int = PROTOCOL_VERSION,
        val sessionId: String,
        val activityId: String,
        val eventId: String,
        val timestampEpochMs: Long,
        val eventName: String,
        val payloadJson: String
    )
}
