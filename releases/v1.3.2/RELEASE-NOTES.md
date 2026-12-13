# Raven App Control 1.3.2

App-disable switches now read **on = disabled** and **off = enabled**.
The switch returns to the confirmed state before an action is requested, so cancelling a system-app confirmation keeps the displayed state accurate. Accessibility descriptions identify the Disable action and actual app state.

The app-control engine, system-app confirmation and protected-app safeguards are unchanged. Existing settings and package states are retained by the update; no data-clear step is needed.

Installed on Odin 3 / Android 15 and accepted by the owner after review of this exact APK. Signature, package/version, installed APK hash and portable rebuild payload are verified. No automated UI suite or app-disable/enable functional regression was rerun for this small presentation change. Existing documented immediate-ADB-reboot persistence edge case remains outside this change.

Previous release: v1.3.1. GPL-3.0-only.
