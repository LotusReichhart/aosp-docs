# 15 · Bring-up thiết bị vật lý theo từng mốc

[Mục lục](../README.md) · [Từ điển](../tu-dien/README.md) · [Tra lệnh](../tu-dien/lenh.md) · [Giáo trình trang 23](../AOSP_Giao_trinh_Chinh_quy_v2.pdf#page=23) · [Cách chạy lệnh](../README.md#chay-lenh) · [Hai hình trên một trang](../hinh/so-do-aosp-16.pdf#page=20)

[Bring-up](../tu-dien/README.md#bring-up) là quá trình đưa một [board](../tu-dien/README.md#board) từ lúc mới cấp nguồn đến khi chạy đủ chức năng. Khi màn hình tối đen, hãy tìm mốc cuối quan sát được trước khi sửa [Launcher](../tu-dien/README.md#launcher).

Trên board thật, [log](../tu-dien/README.md#log) qua [serial](../tu-dien/README.md#serial) có thể là bằng chứng duy nhất trước khi Android hoạt động. [UART](../tu-dien/README.md#uart) (Universal Asynchronous Receiver/Transmitter) là kênh truyền nối tiếp thường dùng để lấy loại log này. Giữ một [reference](../tu-dien/README.md#reference) có thể khôi phục. G0 đến G4 là các mốc nghiệm thu trong bài.

| Mốc | Bằng chứng tối thiểu | Khi chưa đạt |
|---|---|---|
| G0 chuẩn bị | Phiên bản board, bộ hỗ trợ [BSP](../tu-dien/README.md#bsp) (Board Support Package), [firmware](../tu-dien/README.md#firmware), giấy phép, nguồn cấp, image đã kiểm chứng và [recovery](../tu-dien/README.md#recovery) đã duyệt | Xin đúng bộ tài liệu và người phụ trách |
| G1 khởi động sớm | Log của [bootloader](../tu-dien/README.md#bootloader) và [kernel](../tu-dien/README.md#kernel), [RAM](../tu-dien/README.md#ram) (Random Access Memory) và lưu trữ | So cấu hình và [DT](../tu-dien/README.md#dt) (Device Tree) nếu có |
| G2 [userspace](../tu-dien/README.md#userspace) | [mount](../tu-dien/README.md#mount) filesystem, [init](../tu-dien/README.md#init), chế độ [enforcing](../tu-dien/README.md#enforcing) | Xem [fstab](../tu-dien/README.md#fstab) và [AVB](../tu-dien/README.md#avb) (Android Verified Boot) |
| G3 Android | Process mẹ [Zygote](../tu-dien/README.md#zygote), process dịch vụ [system_server](../tu-dien/README.md#system_server), giao diện [UI](../tu-dien/README.md#ui) (User Interface), tương thích [VINTF](../tu-dien/README.md#vintf) (Vendor Interface) và lớp giao tiếp phần cứng [HAL](../tu-dien/README.md#hal) (Hardware Abstraction Layer) | Xem trình tự thời gian và lỗi [crash](../tu-dien/README.md#crash) |
| G4 chức năng | Màn hình, âm thanh, mạng, cảm biến, nguồn, nhiệt và [OTA](../tu-dien/README.md#ota) (Over-The-Air) | Ghi điều kiện, kết quả và giới hạn từng phép đo |

Trong hình, [ADB](../tu-dien/README.md#adb) (Android Debug Bridge) là công cụ kết nối với Android và [HOME](../tu-dien/README.md#home) là vai trò màn hình chính. [SoC](../tu-dien/README.md#soc) (System on Chip) là chip tích hợp nhiều khối xử lý. [Cuttlefish](../tu-dien/README.md#cuttlefish) là thiết bị Android ảo, [guest](../tu-dien/README.md#guest) là hệ điều hành chạy trong VM.

[![Tìm mốc cuối còn quan sát được](hinh/minh-hoa.svg)](hinh/minh-hoa.svg)

*Hình 1 · Tìm mốc cuối còn quan sát được*

## Thực hành trên mã nguồn

`virtio_blk` là [driver](../tu-dien/README.md#driver) lưu trữ ảo. `first_stage_mount` đánh dấu partition cần gắn sớm. Tệp [rc](../tu-dien/README.md#rc) mô tả dịch vụ và điều kiện để init chạy chúng.

Lệnh [rg](../tu-dien/README.md#rg) (ripgrep) tìm chữ trong tệp. Tùy chọn `-n` in cả số dòng để bạn mở đúng chỗ trong mã.

```bash
cf=device/google/cuttlefish
rg -n 'virtio_blk|BOARD_VENDOR_RAMDISK_KERNEL_MODULES :=' "$cf/shared/BoardConfig.mk"
rg -n 'first_stage_mount|logical' "$cf/shared/config/fstab.in" | head
rg -n 'service |class |disabled|enable ' "$cf/guest/hals/vehicle/apex/"*.rc
```

**Đọc kết quả.** Driver lưu trữ cần có trước khi đọc [filesystem](../tu-dien/README.md#filesystem) chứa các module khác. Nếu driver để đọc một [partition](../tu-dien/README.md#partition) chỉ nằm trên chính partition chưa thể gắn đó, ta có phụ thuộc vòng. Vendor ramdisk là phần filesystem do nhà cung cấp chuẩn bị trong RAM để có thể nạp module sớm.

[SELinux](../tu-dien/README.md#selinux) (Security-Enhanced Linux) là cơ chế thực thi chính sách bảo mật. `revision` chỉ phiên bản cụ thể của board, `storage` là thiết bị lưu trữ.

[![Đi qua từng mốc nghiệm thu bring-up](hinh/luong.svg)](hinh/luong.svg)

*Hình 2 · Đi qua từng mốc nghiệm thu bring-up*

Mỗi mốc cần ít nhất một bằng chứng. Giữ trạng thái chưa đo cho mốc chưa thể kiểm chứng trên phần cứng.

## Khi có VM

[getprop](../tu-dien/README.md#getprop) đọc thuộc tính hệ thống, [getenforce](../tu-dien/README.md#getenforce) hỏi chế độ bảo mật. [IVehicle](../tu-dien/README.md#ivehicle) là giao diện HAL xe, `default` là tên dịch vụ cụ thể cần tìm.

Phần sau `adb shell` chạy trên Android.

```bash
adb shell getprop ro.boot.hardware
adb shell getenforce
adb shell getprop sys.boot_completed
adb shell service check android.hardware.automotive.vehicle.IVehicle/default
```

**Bài nộp.** Điền đạt, lỗi hoặc chưa đo kèm nguồn cho G0–G4. Ví dụ ADB hoạt động, boot_completed bằng 1 nhưng thiếu IVehicle thì còn thiếu bằng chứng G3. Ghi G1 vật lý và các phép đo điện, nhiệt là chưa đo. Không [flash](../tu-dien/README.md#flash) image dành cho Cuttlefish lên board thật.

---

**Mở mã nguồn** · [fstab.in](../../device/google/cuttlefish/shared/config/fstab.in)

[← RRO, quyền đặc biệt và System API](../lab-04-rro/README.md) · [Mục lục](../README.md) · [Đọc SELinux denial và kiểm tra nhãn →](../16-selinux/README.md)
