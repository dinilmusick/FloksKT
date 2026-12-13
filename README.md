# FloksKT

Reusable UI Component Blocks (`Floks`) for Kotlin / Android in the **ULTRST Armada** ecosystem.

## Responsibilities
- `FloksStatusBadgeModel` & `FloksButtonModel`
- `LuthAuthGateModel` for protected mobile screens
- `RichMessageSanitizer` & `RichMessageBlock` models
- `AppUpdateBannerModel`

## Layering
`GutKT` -> `KrnlKT` -> `FrnlKT` -> `KloksKT` -> `FloksKT` -> `SkipoKT`.

## Build & Test
```bash
gradle test --no-daemon
```
