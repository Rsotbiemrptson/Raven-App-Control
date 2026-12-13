# Raven App Control 1.3.4
- Uniform 168dp sidebar in portrait and landscape, before safe edge insets.
- Transparent 40dp icon left of the three-line title, with an 8dp gap.
- Shared 18sp bold title, 24sp line height, 72dp minimum header and accessibility width formula.
- Existing app-control behavior, preferences and artwork preserved.

Installed and visually reviewed on Odin 3 in portrait and landscape; title and controls fit, background fills full height, and disabled-package inventory remained unchanged. Owner approved the layout. No broader functional/theme regression claimed.
Rollback: v1.3.3, retained at the owner's explicit request. Its device tests were waived when released.
# Raven App Control 1.3.3
Sidebar and About now show the approved Raven, red feather and power symbol on genuine transparency. The launcher retains its solid rounded charcoal tile. Artwork canvas/placement and 40dp/72dp display bounds remain unchanged. App-control behavior is unchanged from 1.3.2.

Build, signature, alignment and host artwork checks passed. Device testing was explicitly waived by the owner for this visual change; installation is not test acceptance.
Rollback: tested v1.3.2.
# Raven App Control 1.3.2

App-disable switches now read **on = disabled** and **off = enabled**.
The switch returns to the confirmed state before an action is requested, so cancelling a system-app confirmation keeps the displayed state accurate. Accessibility descriptions identify the Disable action and actual app state.

The app-control engine, system-app confirmation and protected-app safeguards are unchanged. Existing settings and package states are retained by the update; no data-clear step is needed.

Installed on Odin 3 / Android 15 and accepted by the owner after review of this exact APK. Signature, package/version, installed APK hash and portable rebuild payload are verified. No automated UI suite or app-disable/enable functional regression was rerun for this small presentation change. Existing documented immediate-ADB-reboot persistence edge case remains outside this change.

Previous release: v1.3.1. GPL-3.0-only.

# Raven App Control 1.3.1
- Shared full-height sidebar, matching card surfaces and consistent menus.
- Dark mode toggle and Follow system checkbox; restored visible toggle tracks.
- Six bare preset colors: five other Raven defaults plus reserved cyan.
- Text-only Cancel/Default/Apply picker actions, RGB numeric fields, sliders and hex.
- Approved fixed Raven icon template with red feather and power symbol.
- Compact About with common geometry, bundled GPL and outside dismissal.

Tested on Odin 3 / Android 15 in portrait and landscape, Light and Dark. 158 visual assertions passed; launcher folder icon and launch checked separately. Appearance and disabled-package inventory preserved. This is a visual release; the app-control engine is unchanged. Existing immediate-ADB-reboot persistence edge case remains unaddressed.
Rollback: v1.3.0.
# Changelog

## 1.3.0 — December 10, 2026

- Added disabled dates and Settings recovery-list export.
- Preserved search and list positions across navigation and screen recreation.
- Extended sidebar backgrounds behind system bars with safe control spacing.


## 1.2.2 — November 6, 2026

- Standardized About width, icon, type sizes and spacing across the Raven apps.


## 1.2.1 — November 6, 2026

- Moved System apps beside Search.
- Added Report an issue to the three-dot menu.


## 1.2.0 — 2026-10-29

- Add Settings, six accent presets, color wheel/RGB/hex and light/dark/system modes.
- Replace All apps navigation with Enabled and Disabled only.
- Compact non-scrolling About focused on App Control, with embedded license.
- Remove switch-instruction footer and toast app icons; shorten confirmations.
- Center overflow dots and use the shared Raven surface palette.
- Verify sequential app searches/disables remain independent across activity recreation.
- Serialize engine mutations and protect platform-signed/non-launchable system components and additional active services.


## 1.1.1 — 2026-10-25

- Match Raven Backup's Android icon loading in the sidebar, header and About.
- Match adaptive foreground inset and legacy icon background layering.
- Make exterior image corners transparent while preserving the power symbol and red feather.
- Validate native icon size, menu persistence and About/Help on Odin 2.

## 1.1.0 — 2026-10-24

- Raven Backup-style sidebar, compact app cards and portrait bottom navigation.
- Icon-derived red accents with contrast-adjusted text.

## 1.0.0 — 2026-10-24

- Initial AYN factory-root app controller with search, disable/restore switches, system-app filtering, essential-app protection, Help and About.
