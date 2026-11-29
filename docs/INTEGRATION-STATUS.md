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


## Functional feature checkpoint — Zinstant ad-card visibility

- Added an API 102 interceptor for the exact Zalo 26.08.01 profile:
  - class: `com.zing.zalo.ui.widget.ZinstantAdItemView`
  - bind method: `c`
- The interceptor proceeds with the original bind call, then sets the bound ad view to `View.GONE`.
- It is installed only after the package identity and exact versionCode `260801903` check succeeds.
- Other Zalo builds are fail-closed. A missing class, non-View target, or missing bind overload skips the feature without stopping Zalo startup.
- CI build succeeded for commit `cb213221c24b47567005ab817d44a8e4e3225557`; artifact `DK-ZALOMOD-debug` was uploaded.
- Evidence level: source integrated + CI compiled. The upstream symbol profile is static-verified; the hook has **not** yet been runtime-tested on the user's phone. Do not describe the feature as device-confirmed.
- Scope: this hides the Zinstant ad card view only. It does not block ad network requests or claim to remove every ad placement.
- The current hook is enabled by default for the exact profile; a user-facing toggle is not yet implemented.


## Upstream loader compatibility correction — 2026-11-30

A direct source audit confirms the current ZaloXposed Gradle dependency is `io.github.libxposed:api:102.0.0`, while its published `META-INF/xposed/module.prop` currently declares `targetApiVersion=101`. The loader imports the LibXposed API hook interfaces, but its static initializer also unconditionally loads `ZaloXposedNative` and invokes the JNI method `MorpheConstants.isPatchedByMorphe()`. The native library is explicitly documented by upstream as closed-source and is used for package/signature spoofing, MicroG support and anti-rebranding checks. DK-ZALOMOD will not copy or recreate that opaque library. A root-framework adapter must therefore deliberately exclude or replace native-dependent paths before upstream Java hooks can be enabled safely.

## Zinstant adapter anchor — schema revision 23

- Rechecked the exact schema block beginning at `min_code=260801903` (revision 23). It declares `ad_bind_method=c`.
- The previous note claiming method `i` was incorrect because it read the adjacent revision 22 block. The source adapter has been restored to `c`.
- Adapter accepts only one non-static `void` overload with that name; missing or ambiguous matches fail closed.
- This source change requires CI verification and on-device testing; no runtime success is claimed.