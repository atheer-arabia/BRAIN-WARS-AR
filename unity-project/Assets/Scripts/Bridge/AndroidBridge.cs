using System;
using UnityEngine;

namespace Atheer.BrainWars.Bridge
{
    /// <summary>Unity-to-native event bridge. Payloads use a versioned JSON envelope.</summary>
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
            var json = JsonUtility.ToJson(envelope);

#if UNITY_ANDROID && !UNITY_EDITOR
            try
            {
                using var receiver = new AndroidJavaClass("com.atheer.brainwars.UnityEventReceiver");
                receiver.CallStatic("onUnityEvent", json);
            }
            catch (Exception ex) { Debug.LogError("BRAIN_WARS native event delivery failed: " + ex.Message); }
#else
            Debug.Log("BRAIN_WARS_EVENT:" + json);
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
