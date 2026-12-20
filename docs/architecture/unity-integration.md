# Unity integration — Prototype 0.1

## Editor and packages
- Editor baseline: Unity 6.3 LTS (6000.3).
- AR Foundation: 6.3.5.
- Google ARCore XR Plugin: 6.3.5.
- XR Plug-in Management: 4.5.3.

These package versions target the Unity 6000.3 line. Confirm package resolution in Unity Package Manager before implementation is treated as build-verified.

## First scene
Create a scene named `ShapeMatchPrototype` with:
1. A persistent `AndroidBridge` GameObject.
2. A `ShapeMatchDemo` activity controller.
3. An AR Session and XR Origin configured through the AR Foundation scene workflow.
4. A separate 2D interaction canvas that can run without ARCore.
5. An explicit AR availability decision before requesting camera permission.

## Unity as a Library gate
Export the Unity project as an Android library and integrate it into the native Android host only after:
- Unity activity lifecycle is verified (launch, pause, resume, finish).
- memory use is measured on a physical device;
- structured events are received by Android, not merely logged by Unity;
- unsupported AR devices route to 2D without blocking the session.

## Scope boundary
The shape matching activity is a software integration demo, not a validated therapeutic protocol. It must not produce diagnoses, treatment recommendations, or clinical interpretations.
