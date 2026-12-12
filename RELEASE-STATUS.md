# Raven App Control 1.3.1
- Shared full-height sidebar, matching card surfaces and consistent menus.
- Dark mode toggle and Follow system checkbox; restored visible toggle tracks.
- Six bare preset colors: five other Raven defaults plus reserved cyan.
- Text-only Cancel/Default/Apply picker actions, RGB numeric fields, sliders and hex.
- Approved fixed Raven icon template with red feather and power symbol.
- Compact About with common geometry, bundled GPL and outside dismissal.

Tested on Odin 3 / Android 15 in portrait and landscape, Light and Dark. 158 visual assertions passed; launcher folder icon and launch checked separately. Appearance and disabled-package inventory preserved. This is a visual release; the app-control engine is unchanged. Existing immediate-ADB-reboot persistence edge case remains unaddressed.
Rollback: v1.3.0.