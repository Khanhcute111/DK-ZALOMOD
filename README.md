# DK ZaloXposed Mod — Duy Khánh Mod

Bản khởi đầu trong repository cá nhân `Khanhcute111/DK-ZALOMOD`.

## Hiện trạng minh bạch

Repository đích ban đầu đang trống. Upstream [ElectroHeavenVN/ZaloXposed](https://github.com/ElectroHeavenVN/ZaloXposed) dùng AGPL-3.0 và có thư viện native `ZaloXposedNative` không công khai mã nguồn. Vì vậy commit này **không giả vờ là bản fork đầy đủ của Xposed engine** và không đóng gói native binary chưa được kiểm toán.

Bản đầu hiện tại là **DK Floating Menu companion**: một menu nổi do người dùng chủ động bật, có thể kéo thả khi Zalo đang mở, mở Zalo, sao chép câu trả lời nhanh do người dùng tự soạn và mở màn hình ghi chú/cấu hình. Nó không đọc nội dung chat, không tự gửi tin, không can thiệp tài khoản hoặc né cơ chế bảo vệ.

## Build

GitHub Actions tự build APK debug khi push lên nhánh `main`. Artifact tên `DK-ZaloMod-debug`.

## Cài đặt

1. Cài APK.
2. Mở DK Zalo Mod.
3. Cấp quyền "Hiển thị trên ứng dụng khác".
4. Bấm "Bật menu nổi DK".
5. Mở Zalo, kéo nút DK tới vị trí thuận tiện và chạm để mở menu.

## Yêu cầu

Android 8.0+; menu nổi cần quyền overlay của Android. Build debug chưa được ký bằng khóa phát hành riêng.

## Giấy phép / nguồn

Xem giấy phép upstream AGPL-3.0 tại https://github.com/ElectroHeavenVN/ZaloXposed/blob/main/LICENSE. Phần companion mới trong repository này có thể phân phối theo AGPL-3.0; không bao gồm mã nguồn native riêng tư của upstream.
