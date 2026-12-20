using System;
using UnityEngine;

namespace Atheer.BrainWars.Bridge
{
    /// <summary>Unity-to-native event bridge. Payloads are JSON envelopes.</summary>
    public sealed class AndroidBridge : MonoBehaviour
    {
        public static AndroidBridge Instance { get; private set; }
        private const int ProtocolVersion = 1;

        private void Awake()
        {
            if (Instance != null && Instance != this) { Destroy(gameObject); return; }
            Instance = this;
            DontDestroyOnLoad(gameObject);
        }

        public void Emit(string eventName, string sessionId, string activityId, string payloadJson)
        {
            var envelope = new BridgeEnvelope
            {
                protocolVersion = ProtocolVersion,
                sessionId = sessionId,
                activityId = activityId,
                eventId = Guid.NewGuid().ToString("N"),
                timestampEpochMs = DateTimeOffset.UtcNow.ToUnixTimeMilliseconds(),
                eventName = eventName,
                payloadJson = payloadJson ?? "{}"
            };

#if UNITY_ANDROID && !UNITY_EDITOR
            try
            {
                using var unityPlayer = new AndroidJavaClass("com.unity3d.player.UnityPlayer");
                using var activity = unityPlayer.GetStatic<AndroidJavaObject>("currentActivity");
                activity.Call("runOnUiThread", new AndroidJavaRunnable(() =>
                {
                    // The Android host must expose a receiver before enabling this callback.
                    Debug.Log("BRAIN_WARS_EVENT:" + JsonUtility.ToJson(envelope));
                }));
            }
            catch (Exception ex) { Debug.LogError("Android bridge error: " + ex.Message); }
#else
            Debug.Log("BRAIN_WARS_EVENT:" + JsonUtility.ToJson(envelope));
#endif
        }

        [Serializable]
        private sealed class BridgeEnvelope
        {
            public int protocolVersion;
            public string sessionId;
            public string activityId;
            public string eventId;
            public long timestampEpochMs;
            public string eventName;
            public string payloadJson;
        }
    }
}
