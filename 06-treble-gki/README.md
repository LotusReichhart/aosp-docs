# 06 · Treble, GKI và ranh giới tương thích

[Mục lục](../README.md) · [Từ điển](../tu-dien/README.md) · [Tra lệnh](../tu-dien/lenh.md) · [Giáo trình trang 10](../AOSP_Giao_trinh_Chinh_quy_v2.pdf#page=10) · [Cách chạy lệnh](../README.md#chay-lenh) · [Hai hình trên một trang](../hinh/so-do-aosp-16.pdf#page=7)

[Treble](../tu-dien/README.md#treble) giúp tách [framework](../tu-dien/README.md#framework) khỏi phần [vendor](../tu-dien/README.md#vendor) do nhà cung cấp thiết bị triển khai. [GKI](../tu-dien/README.md#gki) (Generic Kernel Image) cho phép nhiều thiết bị dùng chung một bản kernel đã build. Hai cơ chế này giải quyết hai câu hỏi khác nhau.

**Có thể nâng framework khi vẫn dùng phần triển khai cũ không?** [HAL](../tu-dien/README.md#hal) (Hardware Abstraction Layer) là lớp giao tiếp với phần cứng. [AIDL](../tu-dien/README.md#aidl) (Android Interface Definition Language) mô tả phương thức và dữ liệu trao đổi. [Stable AIDL](../tu-dien/README.md#stable-aidl) bổ sung quy tắc giữ tương thích qua nhiều phiên bản. [VINTF](../tu-dien/README.md#vintf) (Vendor Interface) giúp đối chiếu khai báo và yêu cầu của hai phía.

**Kernel mới có nạp được driver cũ không?** [kernel](../tu-dien/README.md#kernel) có thể nạp [kernel module](../tu-dien/README.md#kernel-module) từ tệp `.ko`. [KMI](../tu-dien/README.md#kmi) (Kernel Module Interface) quy định giao diện nhị phân mà nhân cung cấp cho module. Cần kiểm tra cả [symbol](../tu-dien/README.md#symbol), kiến trúc, chữ ký và cấu hình.

Trong hình, system call là lời gọi từ phần mềm bên ngoài nhân vào kernel. [driver](../tu-dien/README.md#driver) có thể nhận lệnh qua [ioctl](../tu-dien/README.md#ioctl) (Input/Output Control). [backend](../tu-dien/README.md#backend) là phần xử lý phía sau HAL.

[![Treble và GKI bảo vệ hai ranh giới nào?](hinh/minh-hoa.svg)](hinh/minh-hoa.svg)

*Hình 1 · Treble và GKI bảo vệ hai ranh giới nào?*

## Thực hành trên mã nguồn

`prebuilts` chứa các [prebuilt](../tu-dien/README.md#prebuilt). Trong [Android.bp](../tu-dien/README.md#androidbp), tệp khai báo module, `frozen` cho biết trạng thái chốt phiên bản giao diện.

Lệnh [rg](../tu-dien/README.md#rg) (ripgrep) tìm chữ trong tệp. Tùy chọn `-n` in cả số dòng để bạn mở đúng chỗ trong mã.

```bash
rg -n 'TARGET_KERNEL_USE|SYSTEM_DLKM_SRC|KERNEL_MODULES_PATH|BOARD_VENDOR_KERNEL_MODULES :=' device/google/cuttlefish/shared/BoardConfig.mk | head -18
rg -n 'stability:|frozen:|version:' hardware/interfaces/automotive/vehicle/aidl/Android.bp
ls kernel
```

**Đọc kết quả.** Dòng chọn prebuilt và danh sách module giải thích cách ghép kernel. Dòng `stability: "vintf"` thuộc giao diện [userspace](../tu-dien/README.md#userspace). [VNDK](../tu-dien/README.md#vndk) (Vendor Native Development Kit) từng quy định tập thư viện mã máy dùng chung. [APEX](../tu-dien/README.md#apex) (Android Pony EXpress) là định dạng gói thành phần hệ thống, còn [property](../tu-dien/README.md#property) ở đây là thuộc tính hệ thống. [Từ Android 15](https://source.android.com/docs/core/architecture/vndk), đừng giả định thiết bị mới luôn có VNDK APEX hoặc property phiên bản VNDK.

Khi kiểm tra HAL, `init` là process đầu tiên dịch vụ. [instance](../tu-dien/README.md#instance) là một bản dịch vụ có tên cụ thể, chẳng hạn `default` của [IVehicle](../tu-dien/README.md#ivehicle), giao diện phần cứng xe. Khi lỗi, xem [log](../tu-dien/README.md#log) nạp [binary](../tu-dien/README.md#binary), [client](../tu-dien/README.md#client) và [manifest](../tu-dien/README.md#manifest).

[![Khoanh vùng lỗi sau khi đổi phiên bản](hinh/luong.svg)](hinh/luong.svg)

*Hình 2 · Khoanh vùng lỗi sau khi đổi phiên bản*

Đi xuống khi câu trả lời là có. Nếu rẽ sang phải, thu thập bằng chứng ở chính bước đó trước khi đi tiếp.

## Khi có VM

[uname](../tu-dien/README.md#uname) cho biết phiên bản kernel, [getprop](../tu-dien/README.md#getprop) đọc thuộc tính hệ thống. `/proc/modules` liệt kê module đã nạp, không gồm driver đã biên dịch thẳng vào nhân.

Dùng [ADB](../tu-dien/README.md#adb) (Android Debug Bridge) để liên lạc với thiết bị. Phần sau `adb shell` chạy trên Android.

```bash
adb shell uname -r
adb shell getprop ro.treble.enabled
adb shell head -n 5 /proc/modules
adb shell service list | grep -F automotive.vehicle
```

**Tự kiểm.** Gặp lỗi `unknown symbol` (không tìm thấy ký hiệu) khi nạp .ko, ưu tiên đối chiếu binary và KMI. Gặp lỗi không tìm thấy IVehicle/default, ưu tiên xem khai báo, init và đăng ký. Không dùng một giá trị ro.treble.enabled để chứng nhận cả hai.

---

**Mở mã nguồn** · [BoardConfig.mk](../../device/google/cuttlefish/shared/BoardConfig.mk) · [Android.bp](../../hardware/interfaces/automotive/vehicle/aidl/Android.bp)

[← Từ reset đến Launcher](../05-boot/README.md) · [Mục lục](../README.md) · [Partition, image và mount point →](../07-partition-image/README.md)
