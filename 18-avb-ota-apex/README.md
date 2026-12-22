# 18 · AVB, OTA, Virtual A/B và Mainline

[Mục lục](../README.md) · [Từ điển](../tu-dien/README.md) · [Tra lệnh](../tu-dien/lenh.md) · [Giáo trình trang 26](../AOSP_Giao_trinh_Chinh_quy_v2.pdf#page=26) · [Cách chạy lệnh](../README.md#chay-lenh) · [Hai hình trên một trang](../hinh/so-do-aosp-16.pdf#page=23)

[AVB](../tu-dien/README.md#avb) (Android Verified Boot) xác minh phần mềm khi khởi động. [OTA](../tu-dien/README.md#ota) (Over-The-Air) là cách phân phối cập nhật từ xa. [Virtual A/B](../tu-dien/README.md#virtual-ab) là cách áp dụng bản cập nhật bằng [snapshot](../tu-dien/README.md#snapshot). [Mainline](../tu-dien/README.md#mainline) cho phép phân phối riêng một số thành phần Android.

**Khi khởi động.** Thay một gói ứng dụng [APK](../tu-dien/README.md#apk) (Android Package) trong [partition](../tu-dien/README.md#partition) product sẽ thay đổi dữ liệu. AVB dựa vào chữ ký và [descriptor](../tu-dien/README.md#descriptor) chứa trong [vbmeta](../tu-dien/README.md#vbmeta) (Verified Boot Metadata). Cơ chế [dm-verity](../tu-dien/README.md#dm-verity) có thể kiểm tra từng khối khi đọc. [rollback index](../tu-dien/README.md#rollback-index) giúp chặn bản quá cũ. Giữ [metadata](../tu-dien/README.md#metadata) cũ khi thay product.img có thể khiến xác minh thất bại.

**Khi cập nhật.** [A/B](../tu-dien/README.md#ab) dùng hai vị trí khởi động. Virtual A/B có thể ghi thay đổi của dynamic partition vào [snapshot](../tu-dien/README.md#snapshot), khởi động để xác nhận rồi [merge](../tu-dien/README.md#merge). Khả năng quay lại bản cũ phụ thuộc giai đoạn cập nhật.

**Khi đóng gói.** [APEX](../tu-dien/README.md#apex) (Android Pony EXpress) là định dạng gói thành phần hệ thống. Một [module](../tu-dien/README.md#module) trong Mainline có thể dùng APK hoặc APEX. Ví dụ dùng thiết bị ảo [Cuttlefish](../tu-dien/README.md#cuttlefish) (CF). Trong hình, [bootloader](../tu-dien/README.md#bootloader) là bootloader. `vbmeta_system` chứa thông tin xác minh cho một nhóm partition hệ thống.

[![Chuỗi xác minh của nhóm partition hệ thống](hinh/minh-hoa.svg)](hinh/minh-hoa.svg)

*Hình 1 · Chuỗi xác minh của nhóm partition hệ thống*

## Thực hành trên mã nguồn

Lệnh [rg](../tu-dien/README.md#rg) (ripgrep) tìm chữ trong tệp. Tùy chọn `-n` in cả số dòng để bạn mở đúng chỗ trong mã.

```bash
cf=device/google/cuttlefish
rg -n 'BOARD_AVB_ENABLE|BOARD_AVB_VBMETA_SYSTEM :=|ROLLBACK_INDEX_LOCATION|AB_OTA_UPDATER' "$cf/shared/BoardConfig.mk"
rg -n 'virtual_ab|vabc' "$cf/shared/device.mk"
rg -n 'name:|updatable:|soc_specific:' "$cf/guest/hals/vehicle/apex/Android.bp"
cat "$cf/guest/hals/vehicle/apex/apex_manifest.json"
```

**Đọc kết quả.** Trên thiết bị ảo [CF](../tu-dien/README.md#cf) (Cuttlefish), vbmeta_system nhóm system (nền tảng), system_ext (phần mở rộng) và product (tùy biến sản phẩm). Gói lớp phần cứng xe [VHAL](../tu-dien/README.md#vhal) (Vehicle Hardware Abstraction Layer) có `updatable: false`, nghĩa là không cập nhật độc lập. Không thể suy từ đuôi APEX rằng gói sẽ được Google Play cập nhật.

[![Một bản cập nhật Virtual A/B thành công](hinh/luong.svg)](hinh/luong.svg)

*Hình 2 · Một bản cập nhật Virtual A/B thành công*

Tìm thời điểm máy đã khởi động vào bản mới nhưng dữ liệu thay đổi vẫn chưa được hợp nhất.

## Khi có VM

[getprop](../tu-dien/README.md#getprop) đọc thuộc tính hệ thống. `slot_suffix` cho biết hậu tố vị trí khởi động, `verifiedbootstate` cho biết trạng thái xác minh.

Dùng [ADB](../tu-dien/README.md#adb) (Android Debug Bridge) để liên lạc với thiết bị. Phần sau `adb shell` chạy trên Android.

```bash
adb shell getprop ro.boot.slot_suffix
adb shell getprop ro.boot.verifiedbootstate
adb shell getprop ro.virtual_ab.enabled
adb shell ls /apex | grep automotive
```

**Tự kiểm.** Giải thích cho người đánh giá vì sao super.img (image chứa nhiều logical partition), vbmeta.img và [payload](../tu-dien/README.md#payload) OTA (phần dữ liệu và chỉ dẫn cài đặt) không thay thế nhau. Ghi riêng thuộc tính rỗng hoặc trạng thái gỡ lỗi. Trước khi phát hành còn phải kiểm tra khóa ký, khả năng upgrade, dữ liệu người dùng, merge và test tương thích trên cấu hình đích. Không thay khóa hay tắt xác minh để làm bài.

---

**Mở mã nguồn** · [BoardConfig.mk](../../device/google/cuttlefish/shared/BoardConfig.mk) · [Android.bp](../../device/google/cuttlefish/guest/hals/vehicle/apex/Android.bp)

[← Điều tra lỗi build, boot và runtime](../17-debug/README.md) · [Mục lục](../README.md) · [AAOS và một lần đọc INFO_MAKE →](../19-aaos-vhal/README.md)
