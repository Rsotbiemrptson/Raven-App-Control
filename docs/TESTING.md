# Version 1.3.2 acceptance

Exact signed APK installed over 1.3.1 on Odin 3 / Android 15; installed bytes matched the candidate. Owner reviewed the changed switches and said “looks good publish.” On now means disabled; off means enabled. Source review confirms the inverse confirmed-state reset and unchanged engine/protection paths. Public portable rebuild payload is verified separately in the private release record. No automated visual suite, app-disable/enable actions or reboot were performed for 1.3.2. This acceptance does not claim a repeat of the broader historical suite below.

# Device testing
Version 1.3.1 was tested on Odin 3 / Android 15 in portrait/landscape and Light/Dark.
158 visual assertions cover full-height/stable shell, theme controls, visible stateful tracks, all six presets, numeric/hex synchronization, action styling/order, Apply/Default/Cancel, About fit/outside dismissal and bundled License.
The launcher icon in the Files folder was visually checked and successfully launched the app.
Original appearance/filter/last-action preferences and disabled-package inventory were preserved.

The current instrumentation target is a visual suite. Build/install it signed with the same key as the app, then run:
    adb shell am instrument -w dev.raven.control.tests/dev.raven.control.SmokeTest
It changes and restores appearance preferences, captures local screenshots in the app's external files directory, and does not disable apps. Remove test runner/screenshots after inspection. Use a test device; do not publish raw device evidence.

Fixture and fixture2 targets remain available for separately supervised app-state/data/reboot regression work. Existing historical functional checks are not represented as newly rerun for 1.3.1. Direct wheel/slider gestures, exhaustive invalid inputs and keyboard fit were outside this visual run.
Version 1.3.3: owner explicitly waived device tests for the transparent sidebar/About artwork change. Previous 1.3.2 results are not acceptance for this APK.
