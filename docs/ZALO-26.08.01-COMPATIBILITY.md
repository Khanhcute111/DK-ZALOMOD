# DK-ZALOMOD — Zalo 26.08.01 compatibility assessment

## Device-reported version

The supplied Zalo “Thông tin về Zalo” screen reports **26.08.01**.

The public Zalo Patch symbol catalog contains an exact profile for version code **260801903**, schema revision **23**, with 9 symbol anchors. Its own catalog note says this profile was remapped for Zalo 26.08.01 and that device behavior verification is pending.

## What this establishes

- There is a version-specific symbol profile available upstream for the reported release.
- The version is not an unknown release from the catalog's perspective.
- Static symbol mapping is not proof that a particular feature works on the user's device.
- The profile is not yet integrated into DK-ZALOMOD's bootstrap branch, and no feature hook is claimed to be active.

## Integration decision

Use the exact 26.08.01 profile only after importing the matching schema and its validation code with compatible licensing and dependencies. Every feature must pass its own symbol preflight. If an anchor is missing or ambiguous, skip that feature and leave Zalo unchanged.

Do not substitute a profile for 26.08.02 or a newer release. Do not enable broad hooks based only on the visible version string; the installed APK's versionCode and package identity must match.

## Feature verification gates

For each feature, record separately:
1. source integrated;
2. exact APK/versionCode match;
3. symbol preflight passed;
4. hook installation confirmed;
5. feature behavior verified on device;
6. Zalo remains stable after restart and module disable.

Until those gates are met, the feature is marked **not verified**, not “working”.

## Preservation constraints

- Keep the official `com.zing.zalo` installation intact.
- Do not repackage, resign, or replace Zalo.
- Do not import the opaque private `ZaloXposedNative` binary.
- Preserve upstream license notices and attribution when adapting code.


## Zinstant anchor correction — 2026-11-30

The schema revision 23 profile identifies the Zinstant ad item bind method as **`i`**, not `c`. DK-ZALOMOD's first adapter draft used the wrong method name and therefore must not be treated as a verified hook. The adapter has been corrected to target the exact `i` instance method with `void` return type, and now refuses installation if the anchor is missing or ambiguous. This remains static-profile integration only; runtime behavior is still pending on-device verification.
