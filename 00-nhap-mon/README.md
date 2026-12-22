# 00 · Nhập môn và bản đồ hệ điều hành

[Mục lục](../README.md) · [Từ điển](../tu-dien/README.md) · [Tra lệnh](../tu-dien/lenh.md) · [Giáo trình trang 3–4](../AOSP_Giao_trinh_Chinh_quy_v2.pdf#page=3) · [Cách chạy lệnh](../README.md#chay-lenh) · [Hai hình trên một trang](../hinh/so-do-aosp-16.pdf#page=1)

[AOSP](../tu-dien/README.md#aosp) (Android Open Source Project) là dự án mã nguồn mở Android. Trong giáo trình này bạn học trên [AAOS](../tu-dien/README.md#aaos) (Android Automotive OS), phiên bản Android chạy trực tiếp trên xe. Hãy bắt đầu từ một thao tác quen thuộc. Khi bạn chạm biểu tượng **Cài đặt** của [Settings](../tu-dien/README.md#settings) trên [Launcher](../tu-dien/README.md#launcher), Android biết phải mở ứng dụng nào bằng cách nào?

1. **Khi viết mã**, [app](../tu-dien/README.md#app) khai báo [Activity](../tu-dien/README.md#activity), thành phần hiển thị màn hình. Một thông điệp gọi là [Intent](../tu-dien/README.md#intent) mô tả việc người dùng muốn làm, chẳng hạn mở Cài đặt.
2. **Khi [build](../tu-dien/README.md#build) Android**, cấu hình [product](../tu-dien/README.md#product) quyết định những [module](../tu-dien/README.md#module) nào sẽ có trên thiết bị. Mỗi module là một đơn vị có thể build riêng, chẳng hạn một ứng dụng. [CarSettings](../tu-dien/README.md#carsettings) là tên module Cài đặt cho xe. Công cụ [Soong](../tu-dien/README.md#soong) đọc khai báo và tạo quy tắc build. Kết quả là tệp ứng dụng [APK](../tu-dien/README.md#apk) (Android Package), sau đó được đưa vào một [image](../tu-dien/README.md#image). File này chứa sẵn APK cùng các file khác cần có trên thiết bị khi cài bản Android đó.
3. **Khi máy chạy**, dịch vụ [Package Manager](../tu-dien/README.md#package-manager) tra [package](../tu-dien/README.md#package) và trạng thái cài đặt theo [user](../tu-dien/README.md#user). Nếu cần, [Activity Manager](../tu-dien/README.md#activity-manager), dịch vụ quản lý process, yêu cầu [Zygote](../tu-dien/README.md#zygote) tạo process con. Tệp APK vẫn có thể nằm trên đĩa ngay cả khi ứng dụng chưa chạy. Khi chạy, mỗi process có [PID](../tu-dien/README.md#pid) (Process Identifier).

**Đọc hình từ dưới lên.** [CPU](../tu-dien/README.md#cpu) (Central Processing Unit) thực thi lệnh máy, [RAM](../tu-dien/README.md#ram) (Random Access Memory) giữ mã và dữ liệu đang dùng. [kernel](../tu-dien/README.md#kernel) phân phối thời gian CPU, quản lý RAM và dùng các [driver](../tu-dien/README.md#driver) để điều khiển thiết bị. Phía trên có [SurfaceFlinger](../tu-dien/README.md#surfaceflinger), dịch vụ tổng hợp hình ảnh, và [framework](../tu-dien/README.md#framework), tập thư viện và dịch vụ cho ứng dụng. Mã [native](../tu-dien/README.md#native) là mã đã biên dịch cho kiến trúc máy.

Để đọc các đường gọi bên dưới, hãy nhớ rằng [init](../tu-dien/README.md#init) là process đầu tiên, [system_server](../tu-dien/README.md#system_server) chứa nhiều dịch vụ hệ thống. [API](../tu-dien/README.md#api) (Application Programming Interface) là giao diện mà mã khác gọi được. [HAL](../tu-dien/README.md#hal) (Hardware Abstraction Layer) che giấu chi tiết phần cứng sau một giao diện chung. [backend](../tu-dien/README.md#backend) là phần thực sự xử lý yêu cầu.

[![CarSettings nằm ở đâu trong Android?](hinh/minh-hoa.svg)](hinh/minh-hoa.svg)

*Hình 1 · CarSettings nằm ở đâu trong Android?*

```text
Học từ dưới lên     CPU → kernel → init → Zygote → system_server → ứng dụng
Lần theo yêu cầu    ứng dụng → API → dịch vụ → HAL (nếu cần) → driver hoặc backend
Lần theo bản build  product → module → tệp được cài → image → máy ảo
```

## Thực hành trên mã nguồn

Từ [root](../tu-dien/README.md#root) của [checkout](../tu-dien/README.md#checkout), tìm nơi định nghĩa CarSettings. [Android.bp](../tu-dien/README.md#androidbp) mô tả module, [AndroidManifest.xml](../tu-dien/README.md#androidmanifestxml) khai báo ứng dụng và tệp .mk chọn gói. [overrides](../tu-dien/README.md#override) chỉ module bị thay thế, `privileged` đánh dấu ứng dụng đặc quyền.

Lệnh [rg](../tu-dien/README.md#rg) (ripgrep) tìm chữ trong tệp. Tùy chọn `-n` in cả số dòng để bạn mở đúng chỗ trong mã.

```bash
rg -n 'name: "CarSettings"|overrides:|privileged:' packages/apps/Car/Settings/Android.bp
rg -n 'package=|android.settings.SETTINGS"' packages/apps/Car/Settings/AndroidManifest.xml
rg -n 'CarSettings\b' packages/services/Car/car_product/build/car_system.mk
```

**Đọc kết quả.** Hàm [m](../tu-dien/README.md#m-build) yêu cầu build theo tên module, chẳng hạn `m CarSettings`. Công cụ [pm](../tu-dien/README.md#pm) (Package Manager) trên Android lại cần tên gói `com.android.car.settings` khi tra đường dẫn. Dòng trong car_system.mk chỉ là một ví dụ. Để kết luận cho [target](../tu-dien/README.md#target), cần xem cấu hình đã hợp nhất và image dùng để [boot](../tu-dien/README.md#boot).

[![Điều gì xảy ra khi mở Cài đặt?](hinh/luong.svg)](hinh/luong.svg)

*Hình 2 · Điều gì xảy ra khi mở Cài đặt?*

Đọc theo số thứ tự từ trên xuống. Mỗi cột là một bên tham gia khi mở Cài đặt từ Launcher.

## Khi có VM

[am](../tu-dien/README.md#am) (Activity Manager) hỏi người đang dùng xe. [cmd](../tu-dien/README.md#cmd) gửi yêu cầu tới dịch vụ hệ thống. `resolve-activity` tìm [component](../tu-dien/README.md#component) xử lý Intent. `--user current` chọn người dùng hiện tại.

Dùng [ADB](../tu-dien/README.md#adb) (Android Debug Bridge) để liên lạc với thiết bị. Phần sau `adb shell` chạy trên Android.

```bash
adb shell am get-current-user
adb shell cmd package resolve-activity --brief --user current -a android.settings.SETTINGS
adb shell pm path --user current com.android.car.settings
```

**Tự kiểm.** Nếu thấy đường dẫn APK nhưng không có PID, điều gì đã được chứng minh? Package Manager biết đường dẫn cho user đang xét. Mở Settings rồi đo lại ở chương 3. Ghi lại tên module, package, component và PID thành bốn cột.

---

**Mở mã nguồn** · [Android.bp](../../packages/apps/Car/Settings/Android.bp) · [AndroidManifest.xml](../../packages/apps/Car/Settings/AndroidManifest.xml)

[Thẩm định](../KIEM-DINH.md) · [Mục lục](../README.md) · [Phần cứng, firmware và BSP →](../01-phan-cung-bsp/README.md)
