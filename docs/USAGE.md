# Usage

**Enabled** lists currently enabled applications. Search by name or package, then turn its Disable switch on. On means disabled; off means enabled. A short, icon-free confirmation names the affected app. Search for another app normally: the first app remains disabled. Searches and section changes do not change any package state.

**Disabled** lists disabled applications and provides switches to restore them: turn an on switch off to enable that app. Each app has its own original-state record. Re-enabling one app does not re-enable another. Installed APKs and private data remain on the device.

The **System apps** switch beside Search is saved and applies to both lists. The three-dot menu contains **Settings**, **About**, and **Report an issue**. The issue form opens on GitHub with editable prompts and the app version. Protected system apps can be viewed and, if disabled, re-enabled; protected enabled apps cannot be disabled.

Settings uses a **Dark mode** toggle plus **Follow system**, which disables the manual toggle. **Accent color** opens the shared wheel, RGB sliders/numeric fields, hex and preview. Six bare circles use the five other Raven defaults plus cyan #00BCD4. Cancel is lower left; Default then Apply lower right, all text-only. Default selects App Control red as a draft; Apply saves it. Cards match the sidebar and action controls follow the shared theme.

Settings also explains always-on app safeguards and recovery/removal. About is specific to App Control, does not scroll, and includes version, build date, creator and the GPL license link.

Android stores disabled-user state across app exits and restarts. Raven has no boot receiver or watcher. The last enabled/disabled action and date remain in the main content area; the switch-instruction footer has been removed.

## Dates and recovery export

Disabled cards show the date Raven recorded. Older disables show date unavailable. Re-enabling clears the recorded date. Settings → Export recovery list saves currently disabled apps and ADB re-enable commands through the Android file picker. The export includes system apps regardless of the visible filter and requires an authorized ADB connection to run its commands. Export a fresh list after changing app states. Search and scroll positions are retained while navigating and recreating the screen.
