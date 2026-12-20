using UnityEngine;
using Atheer.BrainWars.Bridge;

namespace Atheer.BrainWars.Activities
{
    /// <summary>
    /// Non-clinical prototype: a simple shape-choice interaction.
    /// Scores describe task performance only and are not diagnostic.
    /// Session and activity identifiers must be supplied by the native host.
    /// </summary>
    public sealed class ShapeMatchDemo : MonoBehaviour
    {
        private string sessionId;
        private string activityId;
        private int targetIndex = 1;
        private int attempts;
        private int correct;
        private float activityStartedAt;
        private bool configured;

        public void Configure(string activeSessionId, string activeActivityId, int targetOption = 1)
        {
            if (string.IsNullOrWhiteSpace(activeSessionId) || string.IsNullOrWhiteSpace(activeActivityId))
            {
                Debug.LogWarning("BRAIN_WARS: ShapeMatchDemo requires native session context.");
                configured = false;
                return;
            }

            sessionId = activeSessionId;
            activityId = activeActivityId;
            targetIndex = Mathf.Max(0, targetOption);
            attempts = 0;
            correct = 0;
            activityStartedAt = Time.realtimeSinceStartup;
            configured = true;
            AndroidBridge.Instance?.Emit("ActivityReady", sessionId, activityId, "{}");
        }

        public void Choose(int optionIndex)
        {
            if (!configured) return;

            attempts++;
            var isCorrect = optionIndex == targetIndex;
            if (isCorrect) correct++;

            var payload = JsonUtility.ToJson(new AttemptPayload
            {
                attempt = attempts,
                selectedIndex = optionIndex,
                isCorrect = isCorrect,
                correctCount = correct,
                responseTimeMs = Mathf.Max(0, Mathf.RoundToInt((Time.realtimeSinceStartup - activityStartedAt) * 1000f)),
                supportLevel = "none"
            });

            AndroidBridge.Instance?.Emit("AttemptRecorded", sessionId, activityId, payload);
        }

        public void Complete()
        {
            if (!configured) return;
            var payload = JsonUtility.ToJson(new CompletionPayload
            {
                attempts = attempts,
                correctCount = correct
            });
            AndroidBridge.Instance?.Emit("ActivityCompleted", sessionId, activityId, payload);
            configured = false;
        }

        [System.Serializable] private sealed class AttemptPayload
        {
            public int attempt, selectedIndex, correctCount, responseTimeMs;
            public bool isCorrect;
            public string supportLevel;
        }

        [System.Serializable] private sealed class CompletionPayload
        {
            public int attempts, correctCount;
        }
    }
}
