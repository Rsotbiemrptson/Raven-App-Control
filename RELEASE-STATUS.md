# Raven App Control 1.3.0

- Disabled app cards show the date and time recorded by Raven. Earlier disables display date unavailable.
- Settings includes Export recovery list. The text file lists currently disabled packages and ADB re-enable commands, including system apps and apps disabled outside Raven.
- Search and scroll positions return after section changes, Settings, app details and activity recreation.
- The sidebar background fills the screen height. Its controls and main content stay clear of notification and gesture bars.

Tested on AYN Odin 3 with Android 15. Twenty feature checks passed, including disabled dates, recovery-file contents, retained fixture data and navigation state. The Android Save picker also produced a readable export. A scroll-restoration timing issue was fixed and the feature checks passed again. Temporary fixtures and exports were removed, and the original disabled-package inventory matched.

Normal power-menu restart and shutdown previously preserved disabled state. One immediate ADB reboot did not. This release does not address that firmware persistence edge case.

[Signed APK](https://github.com/Rsotbiemrptson/Raven-App-Control/releases/tag/v1.3.0) · [Checksum](releases/v1.3.0/SHA256SUMS.txt)
