package com.atheer.brainwars

import android.util.Log
import org.json.JSONObject

/**
 * JNI entry point called by the Unity runtime.
 * This prototype validates and logs events; durable session persistence is a later milestone.
 */
object UnityEventReceiver {
    private const val TAG = "BrainWarsUnity"
    private const val PROTOCOL_VERSION = 1

    @JvmStatic
    fun onUnityEvent(json: String) {
        try {
            val event = JSONObject(json)
            require(event.optInt("protocolVersion") == PROTOCOL_VERSION) {
                "Unsupported Unity bridge protocol"
            }
            require(event.optString("eventId").isNotBlank()) { "Missing eventId" }
            require(event.optString("sessionId").isNotBlank()) { "Missing sessionId" }
            require(event.optString("activityId").isNotBlank()) { "Missing activityId" }
            Log.i(TAG, "Received ${event.optString("eventName")} for activity ${event.optString("activityId")}")
        } catch (error: Exception) {
            Log.e(TAG, "Rejected malformed Unity event", error)
        }
    }
}
