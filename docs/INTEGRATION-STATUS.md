# DK-ZALOMOD — Integration status

**Branch:** `dk-ultra-research`  
**Status:** bootstrap stage; feature hooks are not yet integrated.

## Repository audit

The target branch initially contained a small overlay companion app, not an Xposed module engine. The existing AndroidManifest also contained a literal escaped newline after the XML declaration; it has been normalized to valid XML.

## Upstream comparison

| Source | Current tree snapshot | Runtime | Important constraint |
|---|---:|---|---|
| ElectroHeavenVN/ZaloXposed | 150 tracked files; 81 Java files | LibXposed API dependency 102.0.0; module metadata target API 101 | Loader unconditionally loads `ZaloXposedNative`; upstream says its source is private. Do not import or ship that opaque binary. |
| amarinne/zalo-patch | 438 tracked files; 322 Java files | LibXposed API 102 | Much stronger version-aware compatibility, tests and fail-closed behavior; integration is a substantial source migration, not a file-copy operation. |

## Changes made in this phase

- Added `DKZaloModule` as the LibXposed API 102 entry point.
- Added `META-INF/xposed/java_init.list`, `scope.list` and `module.prop`.
- Restricted declared module scope to `com.zing.zalo`.
- Updated compile toolchain to Android Gradle Plugin 9.4.1, Gradle 9.8.1, JDK 21 and compileSdk 37.
- Updated CI to run on `dk-ultra-research` and `main`.
- Fixed the Android manifest XML and added the module-settings intent category.

## Explicit non-goals

- No Zalo APK repackaging, resigning, signature spoofing or package spoofing.
- No opaque `ZaloXposedNative` binary.
- No claim that hooks currently work.
- No claim of a successful build until a GitHub Actions run and artifact are inspected.

## Next engineering gates

1. Confirm CI compiles the API 102 bootstrap.
2. Add Zalo artifact identity and exact-version compatibility profiles.
3. Add one low-risk, independently testable hook at a time.
4. Add tests for supported and unsupported Zalo versions; unsupported builds must fail closed.
5. Device-test with Zalo installed unchanged and confirm that disabling the module restores stock behavior.

## Latest implementation checkpoint — 2026-11-30

- Added a LibXposed API 102 hook on `Application.attach(Context)` solely to inspect the installed Zalo package identity after application context becomes available.
- The probe compares the installed versionCode against the exact catalog code `260801903` for Zalo 26.08.01.
- Unknown versions fail closed: no feature hooks are enabled.
- The exact-version match is only an admission check. It is **not** evidence that any user-facing feature works.
- CI for commit `925b38d0128bc9babab35acb2a1bddcdfdef1f10` completed successfully and uploaded `DK-ZALOMOD-debug`.
- Current state: bootstrap + package/version probe compile. Zalo feature adapters, settings provider, exact symbol preflight, and device behavior tests are still not integrated. Do not install this build expecting hidden ads/seen/typing/photo-quality functions to work yet.
