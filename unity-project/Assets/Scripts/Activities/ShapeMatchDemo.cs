using UnityEngine;
using Atheer.BrainWars.Bridge;

namespace Atheer.BrainWars.Activities
{
    /// <summary>
    /// Non-clinical prototype: a simple shape-choice interaction.
    /// Scores describe task performance only and are not diagnostic.
    /// </summary>
    public sealed class ShapeMatchDemo : MonoBehaviour
    {
        [SerializeField] private string sessionId = "prototype-session";
        [SerializeField] private string activityId = "visual-shape-match-v1";
        [SerializeField] private int targetIndex = 1;

        private int attempts;
        private int correct;

        public void Choose(int optionIndex)
        {
            attempts++;
            var isCorrect = optionIndex == targetIndex;
            if (isCorrect) correct++;

            var payload = JsonUtility.ToJson(new AttemptPayload
            {
                attempt = attempts,
                selectedIndex = optionIndex,
                isCorrect = isCorrect,
                correctCount = correct
            });

            AndroidBridge.Instance?.Emit("AttemptRecorded", sessionId, activityId, payload);
        }

        public void Complete()
        {
            var payload = JsonUtility.ToJson(new CompletionPayload
            {
                attempts = attempts,
                correctCount = correct
            });
            AndroidBridge.Instance?.Emit("ActivityCompleted", sessionId, activityId, payload);
        }

        [System.Serializable] private sealed class AttemptPayload
        {
            public int attempt, selectedIndex, correctCount;
            public bool isCorrect;
        }

        [System.Serializable] private sealed class CompletionPayload
        {
            public int attempts, correctCount;
        }
    }
}
