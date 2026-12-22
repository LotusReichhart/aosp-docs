# 10 · VINTF, manifest và compatibility matrix

[Mục lục](../README.md) · [Từ điển](../tu-dien/README.md) · [Tra lệnh](../tu-dien/lenh.md) · [Giáo trình trang 14](../AOSP_Giao_trinh_Chinh_quy_v2.pdf#page=14) · [Cách chạy lệnh](../README.md#chay-lenh) · [Hai hình trên một trang](../hinh/so-do-aosp-16.pdf#page=11)

[VINTF](../tu-dien/README.md#vintf) (Vendor Interface) là cơ chế kiểm tra khả năng ghép [framework](../tu-dien/README.md#framework) với phần triển khai trên [device](../tu-dien/README.md#device). Hãy ghép **lời cam kết** với **yêu cầu**.

- [Manifest](../tu-dien/README.md#manifest) cho biết một bên khai báo cung cấp gì. Ví dụ, thiết bị cung cấp giao diện xe [IVehicle](../tu-dien/README.md#ivehicle) với [instance](../tu-dien/README.md#instance) là `default`.
- [Compatibility matrix](../tu-dien/README.md#compatibility-matrix) liệt kê những gì bên kia yêu cầu để hai phía có thể hoạt động cùng nhau. Ví dụ [FCM](../tu-dien/README.md#fcm) (Framework Compatibility Matrix) mô tả những phiên bản [HAL](../tu-dien/README.md#hal) (Hardware Abstraction Layer) mà framework chấp nhận.

Đọc mỗi hàng trong hình theo hai phía. Device manifest ghép với framework matrix. Framework manifest ghép với device matrix. Mức tương thích (`target-level`) và các [fragment](../tu-dien/README.md#fragment) phải được xét cùng nhau. Một đoạn [XML](../tu-dien/README.md#xml) (Extensible Markup Language), định dạng văn bản dùng thẻ, chưa đủ để kết luận.

Để theo bảng dưới, [product](../tu-dien/README.md#product) xác định bản Android cần tạo cho thiết bị nào. Tệp [Android.bp](../tu-dien/README.md#androidbp) mô tả module cho công cụ build [Soong](../tu-dien/README.md#soong). [APEX](../tu-dien/README.md#apex) (Android Pony EXpress) là gói thành phần hệ thống. [Service Manager](../tu-dien/README.md#service-manager) tra cứu dịch vụ theo tên qua [Binder](../tu-dien/README.md#binder), cơ chế giao tiếp giữa process. Một [property](../tu-dien/README.md#property) ở đây là một thuộc tính xe.

| Khi đang hỏi | Nơi tìm bằng chứng |
|---|---|
| Product sẽ cài gì? | device_vendor.mk và Android.bp của APEX |
| Phía thiết bị hứa cung cấp gì? | Device manifest và fragment đi kèm |
| Framework chấp nhận phiên bản nào? | Framework compatibility matrix áp dụng |
| Dịch vụ đã đăng ký chưa? | Service Manager ở máy đang chạy |
| Có trả về dữ liệu đúng không? | Phép đọc property từ một client có quyền |

[![Hai chiều kiểm tra của VINTF](hinh/minh-hoa.svg)](hinh/minh-hoa.svg)

*Hình 1 · Hai chiều kiểm tra của VINTF*

## Thực hành trên mã nguồn

`LOCAL_VHAL_PRODUCT_PACKAGE` chọn gói [VHAL](../tu-dien/README.md#vhal) (Vehicle Hardware Abstraction Layer). Tệp apex_manifest.json dùng [JSON](../tu-dien/README.md#json) (JavaScript Object Notation), định dạng dữ liệu theo tên và giá trị.

Lệnh [rg](../tu-dien/README.md#rg) (ripgrep) tìm chữ trong tệp. Tùy chọn `-n` in cả số dòng để bạn mở đúng chỗ trong mã.

```bash
v=device/google/cuttlefish/guest/hals/vehicle
rg -n 'LOCAL_VHAL_PRODUCT_PACKAGE' device/google/cuttlefish/shared/auto/device_vendor.mk
rg -n 'name:|binaries:|cf-service|vintf_fragment' "$v"/{apex/,}Android.bp
cat "$v/android.hardware.automotive.vehicle@V3-cf-service.xml"
rg -n -B1 -A7 'android.hardware.automotive.vehicle' hardware/interfaces/compatibility_matrices/compatibility_matrix.202504.xml
cat "$v/apex/apex_manifest.json"
```

**Đọc kết quả.** Ghép `android.hardware.automotive.vehicle` với `IVehicle/default` bằng dấu chấm. Version 3 khai báo trong fragment thuộc dải 1–4 ở matrix ví dụ. File 202504 được chọn để tập đọc. Xác nhận target-level từ manifest cài đặt trước khi xác định matrix áp dụng. Tên module Soong kết thúc bằng .cf, tên APEX trong JSON lại không có hậu tố này.

Trong hình, [INFO_MAKE](../tu-dien/README.md#info_make) là thuộc tính hãng xe. [init](../tu-dien/README.md#init) là process đầu tiên dịch vụ. [gRPC](../tu-dien/README.md#grpc) chuyển lời gọi từ xa tới [backend](../tu-dien/README.md#backend). Kiểm tra [log](../tu-dien/README.md#log) khi chương trình [crash](../tu-dien/README.md#crash) và kiểm tra hệ thống kiểm soát truy cập [SELinux](../tu-dien/README.md#selinux) (Security-Enhanced Linux).

[![Kiểm tra IVehicle/default trên Cuttlefish](hinh/luong.svg)](hinh/luong.svg)

*Hình 2 · Kiểm tra IVehicle/default trên Cuttlefish*

Ở mỗi hàng, chỉ chuyển xuống nếu đã xác nhận điều kiện bên trái. Cột phải gợi ý nơi điều tra.

## Khi có VM

Dùng [ADB](../tu-dien/README.md#adb) (Android Debug Bridge) để liên lạc với thiết bị. Phần sau `adb shell` chạy trên Android.

```bash
adb shell ls /vendor/etc/vintf
adb shell ls /apex/com.android.hardware.automotive.vehicle/etc
adb shell cat /vendor/etc/vintf/manifest.xml | head
adb shell service list | grep -F 'automotive.vehicle.IVehicle/'
```

**Tự kiểm.** Có fragment nhưng thiếu service, kiểm tra init, backend gRPC, log crash, nhãn và quyền đăng ký. Có service nhưng đọc lỗi, kiểm tra thuộc tính xe, quyền và [callback](../tu-dien/README.md#callback) ở chương 19. `lshal` chủ yếu liệt kê HAL dùng [HIDL](../tu-dien/README.md#hidl) (HAL Interface Definition Language), ngôn ngữ mô tả giao diện thế hệ trước [AIDL](../tu-dien/README.md#aidl) (Android Interface Definition Language). Không dùng nó làm danh sách đầy đủ AIDL HAL.

---

**Mở mã nguồn** · [android.hardware.automotive.vehicle@V3-cf-service.xml](../../device/google/cuttlefish/guest/hals/vehicle/android.hardware.automotive.vehicle@V3-cf-service.xml) · [compatibility_matrix.202504.xml](../../hardware/interfaces/compatibility_matrices/compatibility_matrix.202504.xml)

[← HAL và Stable AIDL](../09-hal-stable-aidl/README.md) · [Mục lục](../README.md) · [Đọc source tree và tìm đúng project →](../11-source-tree/README.md)
