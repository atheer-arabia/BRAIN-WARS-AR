# Unity runtime scripts

- `Bridge/AndroidBridge.cs`: versioned JSON event envelope scaffold.
- `Activities/ShapeMatchDemo.cs`: non-clinical prototype activity; task performance only.
- `AR/ARAvailabilityGate.cs`: detects initialized XR loader; product flow must fall back to 2D.

The scripts are intentionally scene-agnostic. The Unity Editor integration pass must create and validate the scene hierarchy, XR Origin, AR Session, XR Plug-in Management settings, Android build profile, and the Unity as a Library export. Do not enable camera access until the AR activity is explicitly launched.
