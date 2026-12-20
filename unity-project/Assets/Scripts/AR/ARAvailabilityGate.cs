using UnityEngine;
using UnityEngine.XR;
using UnityEngine.XR.Management;

namespace Atheer.BrainWars.AR
{
    /// <summary>Checks whether an XR loader initialized; caller must retain a 2D fallback.</summary>
    public sealed class ARAvailabilityGate : MonoBehaviour
    {
        public bool IsArRuntimeReady =>
            XRGeneralSettings.Instance != null &&
            XRGeneralSettings.Instance.Manager != null &&
            XRGeneralSettings.Instance.Manager.activeLoader != null;

        public void ReportAvailability()
        {
            Debug.Log(IsArRuntimeReady
                ? "BRAIN_WARS_AR: AR runtime initialized."
                : "BRAIN_WARS_AR: AR unavailable; use the 2D activity.");
        }
    }
}
