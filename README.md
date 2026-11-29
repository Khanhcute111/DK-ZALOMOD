# DK-ZALOMOD — Duy Khánh Mod

Module Android cho Zalo, phát triển trên nhánh `dk-ultra-research`.

## Trạng thái kỹ thuật hiện tại

Đã tích hợp vào source:
- LibXposed API 102 entry point, scope giới hạn `com.zing.zalo`.
- Compatibility gate theo Zalo versionCode `260801903` (26.08.01); phiên bản khác fail-closed.
- Zinstant ad-card hook với công tắc bật/tắt.
- DexKit discovery adapters cho ẩn trạng thái đã xem và ẩn trạng thái đang nhập; mỗi adapter chỉ được cài nếu tìm thấy đúng một phương thức phù hợp.
- Màn hình DK có công tắc cho ba tính năng trên; thay đổi cần khởi động lại Zalo.
- Giữ nguyên ứng dụng Zalo chính thức, không đóng gói lại hoặc ký lại Zalo.
- Giấy phép và ghi công upstream được ghi trong [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md).

**Chưa xác nhận:** các hook chưa được kiểm thử hành vi trên điện thoại. CI build thành công chỉ xác nhận biên dịch/đóng gói, không chứng minh Zalo runtime ổn định hoặc tính năng hoạt động đúng.

Các tính năng chống thu hồi, gửi ảnh gốc, Mini Chat, khôi phục nhạc hồ sơ/Google Drive, nhạc chuông, AMOLED, menu nhóm mở rộng và import/export cấu hình vẫn chưa được tích hợp. Xem [bảng tiến độ](docs/FEATURE-PORTING-MATRIX.md).

## Yêu cầu runtime

- Android 8.0+ (API 26+).
- Framework root tương thích LibXposed API 102.
- Bật DK-ZALOMOD trong framework và chỉ chọn scope Zalo (`com.zing.zalo`).
- Không gỡ, thay thế hoặc ký lại ứng dụng Zalo chính thức.
- Chỉ bật các tính năng thử nghiệm trên Zalo 26.08.01 (versionCode 260801903).

Chỉ cài APK companion mà không có framework tương thích sẽ không kích hoạt hook.

## Build

Workflow: [DK-ZALOMOD Android CI](.github/workflows/dk-zalo-android.yml).
- JDK 21, Gradle 9.8.1, Android Gradle Plugin 9.4.1.
- compileSdk 36, minSdk 26.
- LibXposed API 102.0.0 (`compileOnly`).
- DexKit 2.3.0 (runtime dependency).

Artifact: `DK-ZALOMOD-debug`, khi workflow hoàn tất thành công.

## Nguồn và giấy phép

- [ElectroHeavenVN/ZaloXposed](https://github.com/ElectroHeavenVN/ZaloXposed) — AGPL-3.0; DK-ZALOMOD giữ lại ghi công và giấy phép cho phần được điều chỉnh.
- [amarinne/zalo-patch](https://github.com/amarinne/zalo-patch) — MIT; schema tương thích được dùng làm tài liệu tham chiếu.
- [LibXposed API](https://github.com/libxposed/api) — Apache-2.0.

DK-ZALOMOD là dự án không chính thức, không liên kết hoặc được Zalo/VNG chứng thực. Người dùng tự chịu trách nhiệm về việc sử dụng module và nên thử nghiệm thận trọng.
