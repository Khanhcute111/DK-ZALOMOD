# DK-ZALOMOD — Duy Khánh Mod

Module Android cho Zalo, phát triển trên nhánh `dk-ultra-research`.

## Trạng thái hiện tại

Đã có:
- Ứng dụng DK companion/menu nổi do người dùng chủ động bật.
- Entry point LibXposed API 102 (`DKZaloModule`).
- Metadata Xposed khai báo scope duy nhất `com.zing.zalo`.
- CI được nâng lên JDK 21, Gradle 9.8.1, Android Gradle Plugin 9.4.1 và Android SDK 37.

**Quan trọng:** entry point hiện chỉ xác nhận module được framework nạp. Chưa có feature hook nào được bật trong Zalo và chưa có APK build/test được xác nhận. Không coi đây là bản hoàn thiện.

## Yêu cầu runtime

- Android 8.0+ (API 26+).
- Thiết bị đã root và cài framework tương thích LibXposed API 102.
- Bật DK-ZALOMOD trong framework và chỉ chọn scope Zalo (`com.zing.zalo`).
- Không cần thay thế hoặc gỡ ứng dụng Zalo chính thức.

Ứng dụng companion và Xposed module dùng cùng APK package `com.duykhanh.zalomod`; Xposed framework chịu trách nhiệm inject module vào process Zalo. Chỉ cài APK mà không có framework tương thích sẽ không kích hoạt hook.

## Build

Workflow GitHub Actions: `.github/workflows/dk-zalo-android.yml`.
- JDK 21
- Gradle 9.8.1
- Android Gradle Plugin 9.4.1
- compileSdk 37, minSdk 26
- LibXposed API 102.0.0 (compileOnly)

CI artifact dự kiến: `DK-ZALOMOD-debug`. Chỉ xác nhận build thành công khi workflow hoàn tất và artifact xuất hiện.

## Kế hoạch tích hợp tính năng

1. Xây dựng compatibility gate theo versionCode/chữ ký/DEX identity của Zalo.
2. Thêm từng hook độc lập với kiểm tra preflight và fail-closed khi không khớp.
3. Chuyển các tính năng phù hợp từ ZaloXposed sau khi loại bỏ phụ thuộc native riêng tư.
4. Chọn lọc tính năng từ Zalo Patch theo giấy phép MIT và kiểm tra tương thích API 102.
5. Thêm unit/instrumentation tests và kiểm thử trên thiết bị trước khi phát hành.

## Nguồn và giấy phép

- [ElectroHeavenVN/ZaloXposed](https://github.com/ElectroHeavenVN/ZaloXposed) — AGPL-3.0. Upstream công bố rằng mã nguồn `ZaloXposedNative` là riêng tư; DK không đóng gói binary này.
- [amarinne/zalo-patch](https://github.com/amarinne/zalo-patch) — MIT. Chỉ tích hợp phần mã được chọn lọc sau khi rà soát.
- [LibXposed API](https://github.com/libxposed/api) — Apache-2.0.

DK-ZALOMOD là dự án không chính thức, không liên kết hoặc được Zalo/VNG chứng thực. Việc dùng module có thể vi phạm điều khoản dịch vụ hoặc ảnh hưởng tài khoản; người dùng tự chịu trách nhiệm và nên thử trên tài khoản/thiết bị phụ.
