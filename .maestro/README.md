## Maestro

End-to-end flows for the example app on Android emulators and the iOS Simulator.

### Covered in CI

- **Default access (`never`)**: calls `checkAgeSignals()` without `requestAgeSignalsAccess()`. The CI emulator image has no Play Store, so Play Age Signals fails with `PLAY_STORE_NOT_FOUND` and the plugin rejects with that typed code. The flows accept `status=NOT_AVAILABLE`, `status=DECLINED_SHARING`, or a typed `code=API_NOT_AVAILABLE` / `code=PLAY_STORE_NOT_FOUND`, and reject `UNIMPLEMENTED`, untyped `PLUGIN_ERROR` and stale `status=pending`.
- **`whenMandatory` on Android**: exercises reflection/fallback for `getApplicableAgeFeatures()`, then `checkAgeSignals()`. CI accepts `status=NOT_AVAILABLE` or the same typed codes as the default flow.
- **iOS Simulator**: runs the real `DeclaredAgeRange` path (no plugin or Info.plist test bypass). CI accepts `status=NOT_AVAILABLE` or `status=ERROR` depending on simulator OS and example-app entitlements.

### Not runnable in CI

- The real Google Play in-app age signals sharing prompt (`requestAgeSignalsAccess()` with user consent).
- Verified tiers from a signed Play Store install (TIER_C/D production responses).

### Run locally

```bash
bun run example-app:prepare:android
bun run maestro:test:android:default-never
```