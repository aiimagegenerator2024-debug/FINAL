# NEXUS 50 — Fresh Motorola Edge 40 Launcher Project

A clean Android HOME launcher project for Motorola Edge 40.

## What it currently does
- Registers as an Android HOME launcher.
- Home dashboard with clock/date and graphite/titanium/orange styling.
- Favourite app grid using installed app icons.
- Separate searchable app drawer.
- Bottom dock shortcuts for app drawer, Android settings and wallpaper.
- Long-press app tile for launch or app information.

## Build
The included GitHub Actions workflow builds a debug APK on every push to `main`.
It verifies that the APK contains `classes.dex` and `AndroidManifest.xml`, and rejects unexpectedly tiny output before publishing the artifact.

## Important
This is a working starter launcher, not a complete commercial launcher. It does not yet implement Android widgets, draggable icon placement, folders, gesture configuration or custom 3D icon artwork. Those should be added in later tested stages.
