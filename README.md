# Root Temporal Manager

Kotlin Android utility for ADB-assisted maintenance, app inventory and device diagnostics.

## Initial version
- Installed-app inventory with system/user classification.
- Shortcuts to Android developer settings.
- Initial performance profile interface (informational only).
- Launcher icon included from the first build.

## Important limitations
An ordinary Android app cannot silently enable ADB, execute privileged package-manager commands, change CPU governors or remove protected system packages. This first version does not claim to perform those operations. A later authorized ADB/Shizuku module will provide supported package actions with confirmation and recovery guidance.

## Build
GitHub Actions builds the debug APK on pushes to main. Application ID: com.glowteddy.rootmanager.
