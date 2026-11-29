# DK ZaloXposed Ultra — Upstream Engineering Audit

Audit date: 2026-11-30

## Executive decision

Do not ship the current floating-menu companion as a ZaloXposed replacement. It is not an Xposed module and cannot hook Zalo by itself.

The original `ElectroHeavenVN/ZaloXposed` is a modern LibXposed module. Its Java entry point is `io.github.electroheavenvn.zaloxposed.ZaloXposedLoader`, declared in `META-INF/xposed/java_init.list`. Its loader initializes DexKit, discovers Zalo classes, loads `SettingsMenu`, then installs a collection of Java hooks.

The upstream loader also calls `System.loadLibrary("ZaloXposedNative")`. The upstream documentation says the native library source is private. The upstream release workflow downloads a private native artifact using a repository secret. A clean fork without authorized access to that artifact cannot honestly claim full feature parity or a working build of the original module.

## Important compatibility and safety constraints

- The Xposed scope is Zalo package `com.zing.zalo`; an ordinary Android companion app cannot perform in-process hooks without a compatible Xposed framework.
- Keep the existing installed Zalo and module untouched during development. Test using a separate package/application ID for the DK build.
- Do not spoof Zalo's package/signature, bypass anti-rebranding checks, or bundle a private native library from an unverified source.
- Preserve upstream license notices and comply with AGPL-3.0 if distributing derivative code.
- The original module warns that use may violate Zalo terms and can risk account restrictions.
- Never claim compatibility without testing against an exact Zalo build and a real supported framework/device.

## Alternative open-source base reviewed

Repository: https://github.com/amarinne/zalo-patch

This project is MIT-licensed and has a public, inspectable implementation. Its README documents a broad feature set and both rooted LSPosed/Vector and non-root LSPatch installation paths. It is a more practical base for a maintainable DK fork than a source tree that depends on a private native binary.

Its current build configuration uses LibXposed API 102, Android compile SDK 37, minimum SDK 26, and Java 17. This is a substantial modern Android project, not a simple copy-and-rename task. Its own compatibility catalog and exact-version hooks must be respected.

## Proposed DK engineering plan

1. Establish a dedicated branch and preserve the current main branch and all existing installed app identities.
2. Import a complete, license-compliant open-source base with its full source tree, assets, tests, Gradle wrapper, native source (if any), and CI workflow.
3. Rebrand only app-owned surfaces: application label, launcher icons, theme, onboarding, settings header, and attribution. Keep package identity changes deliberate and tested.
4. Add a DK-branded floating launcher as an optional user-controlled feature. It must request Android overlay permission explicitly, support drag/snap/dismiss, respect safe areas and gesture navigation, and stop cleanly.
5. Prefer an in-app module settings surface and native Zalo UI hooks over a generic overlay wherever the feature can be integrated safely and reliably.
6. Add automated unit, lint, manifest, dependency, and APK assembly checks. Test install/update behavior separately from the user's production Zalo installation.
7. Publish a debug APK artifact first. Only produce a signed release after the owner supplies/sets up their own signing key.

## Acceptance gates

- Source tree and license notices are complete.
- Gradle wrapper build succeeds from a clean CI runner.
- Unit tests and lint pass.
- APK package name, minSdk, targetSdk, ABI and signing identity are inspected.
- Module entry metadata and Zalo scope are present and correct.
- Exact Zalo version and framework combination is smoke-tested on a real device before advertising compatibility.
- No claim of 100% functionality unless every advertised feature is verified.

## Current status

This document records source-level findings and a safer implementation direction. It is not evidence that the original native-dependent ZaloXposed engine has been integrated, nor that a DK APK has passed runtime testing.
