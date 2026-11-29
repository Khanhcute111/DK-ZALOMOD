# DK-ZALOMOD feature porting matrix

Target profile: Zalo package `com.zing.zalo`, versionCode `260801903` (26.08.01).
Runtime: LibXposed API 102. Unsupported versions fail closed.

## Current implementation

| Feature | Source state | Runtime state | Notes |
|---|---|---|---|
| Hide Zinstant card | Adapter integrated | Build/device verification pending | Targets `ZinstantAdItemView.c`; exact schema revision 23 anchor; user toggle `ads.hide_zinstant`. |
| Hide seen status | DexKit adapter integrated | Build/device verification pending | Ported from upstream discovery pattern; disabled by default; setting key `privacy.hide_seen`. |
| Silent typing | DexKit adapter integrated | Build/device verification pending | Ported from upstream discovery pattern; disabled by default; setting key `privacy.silent_typing`. |
| Restore profile music | Adapter integrated | Build/device verification pending | Ported from upstream preference-gate matcher; requires exact unique method match; setting `profile.restore_music`. |\n| Feature settings UI | Integrated | Build/device verification pending | Main activity toggles; Zalo reads state through exported read-only provider. Restart Zalo after changes. |

## Not yet integrated

- Anti-recall / anti-delete message payload handling.
- Original-quality photo/video sending.
- Restore Google Drive backup.
- Mini Chat / chat heads.
- Custom ringtone and custom chat background.
- AMOLED theme and menu customization.
- Extended group menus and hidden sticker sharing.
- Import/export configuration.
- Additional ad placements / feed ad filtering.

These remain explicitly **not implemented**. They must not be advertised as working in the APK until source, symbol preflight, build and device behavior have each been checked.

## Deliberately excluded

- Fake admin/owner role or other privilege impersonation.
- Opaque `ZaloXposedNative` binary, native hook proxies, MicroG/signature-spoofing and Morphe-specific paths. The upstream loader calls this native library unconditionally; DK-ZALOMOD does not bundle an unverified replacement.

## Test gates

1. CI build completes and APK artifact is uploaded.
2. Zalo 26.08.01 exact versionCode admission check passes.
3. Each DexKit search returns a bounded, unique set of targets.
4. Hook installs without crashing Zalo.
5. Toggle off restores original behavior after Zalo restart.
6. Toggle on produces the expected behavior in a real chat test.
7. Disable module and verify official Zalo returns to stock behavior.

CI success is not equivalent to device verification.
