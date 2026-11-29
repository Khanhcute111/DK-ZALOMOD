# DK ZaloXposed — Integration blueprint (ZaloXposed + Zalo Patch)

Status: engineering plan based on inspected upstream source trees. This document is **not** a claim that the engines have been merged or that an APK has been built.

## Decision

Use the existing DK-ZALOMOD repository as the destination and preserve its current history. Integrate by feature adapters and explicit compatibility gates, not by copying files over one another.

The two upstreams are not drop-in compatible:

- `ElectroHeavenVN/ZaloXposed` is Java, LibXposed API metadata targets API 101, and its loader currently loads `libZaloXposedNative.so` unconditionally in a static initializer. The native source is not public. Its module manifest and package names are upstream-specific.
- `amarinne/zalo-patch` is a much larger Java/Android project using LibXposed API 102, exact Zalo artifact identity and symbol profiles, fail-soft hook preflight, DexKit fallback/resolution, self-checks and a substantial test suite. It has a separate LSPatch source set with a different entry adapter.
- A mechanical source copy would cause API/manifest/package/resource collisions and could make the module fail during class initialization.

## Feature contribution map

| Area | Keep from ZaloXposed | Bring/adapt from Zalo Patch | Integration gate |
|---|---|---|---|
| Module entry | ZaloXposed menu and existing hook orchestration | API 102 adapter, process filtering, runtime status reporting | One entry point; one LibXposed API contract |
| Zalo compatibility | Existing DexKit usage where independently verified | Exact artifact identity, signed/bundled compatibility catalog, schema validation, fail-closed preflight | Never borrow a neighbouring Zalo version's obfuscated symbols without explicit evidence |
| Settings | Existing Zalo in-app settings entry and setting controls | Persistent settings model, backup/restore, pending-vs-applied state, restart flow | Preserve old setting IDs or provide migrations |
| UI / convenience | Custom backgrounds, bottom-row/menu extensions, Mini Chat, original-quality option | Cleaner inbox/navigation/Me surfaces, native emoji picker, improved Mini Chat and settings UX | Each hook isolated; no crash if a feature anchor is absent |
| Privacy / notifications | Existing opt-in toggles for supported status/privacy hooks | Conservative promo notification filtering, local notification history, privacy diagnostics | User-controlled toggles, local-first storage, clear data/export controls |
| Diagnostics | Existing logging | Self-check registry, hook outcome evidence, artifact/runtime status | No automatic upload; diagnostic export only after explicit user action |
| Native features | Existing Java hooks that do not require private native code | Public C++ components only where their build and license are clear | Do not bundle or claim parity with private `ZaloXposedNative` |
| Call recording | Do not silently enable | Consider only as a separate opt-in feature from Zalo Patch | Consent notice, local storage disclosure, legal compliance, tested device path |

## Build and compatibility contract

1. Keep the installed official Zalo package `com.zing.zalo` untouched. DK is a separate Xposed module APK, not a repackaged Zalo APK.
2. Select one runtime contract: LibXposed API 102. Migrate the ZaloXposed metadata/adapter and review every API call before importing API-102-dependent code.
3. Keep the modern LSPosed/LibXposed module artifact separate from any LSPatch artifact. LSPatch requires a different source set and changes the host APK signer; it must not be presented as a transparent update to official Zalo.
4. Use exact Zalo version/build profiles. Unknown builds must disable only the affected hooks and show a compatibility warning; never guess obfuscated method names.
5. Make the private native dependency optional at load time only after auditing every native-dependent hook. If an unavailable native library is still required by a feature, mark that feature unavailable instead of allowing a module-wide crash.
6. Keep upstream license texts and notices. ZaloXposed is AGPL-3.0; the combined derivative must comply with AGPL-3.0. Retain Zalo Patch MIT copyright/license notices for any code adapted from it. Do not imply upstream authors endorse DK.
7. Build debug first, then run JVM tests, lint, framework artifact verification and device smoke tests. Release signing requires a user-controlled keystore; do not invent signing credentials.

## Suggested implementation order

- Phase 0 — baseline: snapshot current DK branch, confirm Gradle/manifest/package identity, add license notices and CI.
- Phase 1 — compatibility foundation: migrate the module entry to API 102; add artifact identity, exact profile schema and fail-closed preflight.
- Phase 2 — settings foundation: stable feature IDs, settings migration, backup/restore, restart and self-check status.
- Phase 3 — port safe UX features: inbox/navigation cleanup, emoji picker, Mini Chat improvements, notification filtering/history.
- Phase 4 — port ZaloXposed-only features one by one, starting with custom backgrounds, bottom-row/menu customization, original-quality controls and profile music/backup restore where upstream hooks still resolve.
- Phase 5 — audit native-dependent and sensitive features separately; keep disabled unless dependencies, consent and runtime tests pass.
- Phase 6 — CI build, install as a separate module alongside official Zalo, verify scope and hooks on supported Zalo builds, then publish a debug artifact. No merge to `main` until gates pass.

## Acceptance gates

- [ ] Existing official Zalo remains installed and its app data is not touched.
- [ ] DK module installs as a separate package and appears in the framework module list.
- [ ] Module loads without missing-native-library crash.
- [ ] Exact supported Zalo build is detected correctly.
- [ ] Unknown Zalo build fails closed and reports why.
- [ ] Every imported feature has an individual toggle and a self-check result.
- [ ] Settings survive module upgrade.
- [ ] No automatic diagnostic upload.
- [ ] Unit tests, lint and framework artifact checks pass.
- [ ] Real-device smoke test confirms Zalo launches and unaffected features continue working.

## Sources

- ZaloXposed: https://github.com/ElectroHeavenVN/ZaloXposed
- Zalo Patch: https://github.com/amarinne/zalo-patch
- Zalo Patch releases and compatibility notes: https://github.com/amarinne/zalo-patch/releases

Last reviewed: 2026-11-30.
