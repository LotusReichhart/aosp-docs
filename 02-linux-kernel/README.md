# 02 · Linux kernel và system call

[Mục lục](../README.md) · [Từ điển](../tu-dien/README.md) · [Tra lệnh](../tu-dien/lenh.md) · [Giáo trình trang 6](../AOSP_Giao_trinh_Chinh_quy_v2.pdf#page=6) · [Cách chạy lệnh](../README.md#chay-lenh) · [Hai hình trên một trang](../hinh/so-do-aosp-16.pdf#page=3)

Android dùng [Linux](../tu-dien/README.md#linux) làm [kernel](../tu-dien/README.md#kernel) để quản lý CPU, bộ nhớ và thiết bị. Ứng dụng chạy bên ngoài kernel, trong [userspace](../tu-dien/README.md#userspace). Để yêu cầu kernel làm việc như đọc một file, ứng dụng thực hiện một [system call](../tu-dien/README.md#system-call).

Ví dụ, một [thread](../tu-dien/README.md#thread) gọi `read` để đọc tệp. Khi mở tệp, kernel trả về một số gọi là [FD](../tu-dien/README.md#fd) (File Descriptor). Thread truyền số này vào `read` để xác định tệp cần đọc. Kernel kiểm tra quyền và có thể trả dữ liệu từ [page cache](../tu-dien/README.md#page-cache) nếu dữ liệu đã có sẵn trong RAM. Nếu phải đợi thiết bị, thread có thể ngủ. [scheduler](../tu-dien/README.md#scheduler) chọn một thread khác đang ở trạng thái [runnable](../tu-dien/README.md#runnable), tức đã sẵn sàng dùng CPU. Thiết bị có thể báo sự kiện bằng [interrupt](../tu-dien/README.md#interrupt) để CPU xử lý kịp thời.

Android dùng [Bionic](../tu-dien/README.md#bionic) làm thư viện C. [driver](../tu-dien/README.md#driver) nằm trong kernel. [HAL](../tu-dien/README.md#hal) (Hardware Abstraction Layer) cung cấp giao diện phần cứng ở userspace. [Binder](../tu-dien/README.md#binder) là cơ chế giao tiếp giữa các process. Thư viện [libbinder](../tu-dien/README.md#libbinder) dùng lời gọi [ioctl](../tu-dien/README.md#ioctl) (Input/Output Control) để trao đổi với driver Binder. Khi thread chờ, bộ xử lý [CPU](../tu-dien/README.md#cpu) (Central Processing Unit) có thể chạy thread khác.

[![Biên giữa chương trình và kernel](hinh/minh-hoa.svg)](hinh/minh-hoa.svg)

*Hình 1 · Biên giữa chương trình và kernel*

## Thực hành trên mã nguồn

Trong mã C++, `talkWithDriver` là hàm trao đổi với driver. [BINDER_WRITE_READ](../tu-dien/README.md#binder_write_read) là mã yêu cầu đọc và ghi, còn `mDriverFD` giữ số đại diện cho kết nối tới driver.

Lệnh [rg](../tu-dien/README.md#rg) (ripgrep) tìm chữ trong tệp. Tùy chọn `-n` in cả số dòng để bạn mở đúng chỗ trong mã.

```bash
rg -n '^read\(|ioctl' bionic/libc/SYSCALLS.TXT
rg -n 'talkWithDriver|BINDER_WRITE_READ' frameworks/native/libs/binder/IPCThreadState.cpp
rg -n 'mDriverFD|open_driver' frameworks/native/libs/binder/ProcessState.cpp
```

**Đọc kết quả.** Trong talkWithDriver, tìm đối số fd, mã yêu cầu và địa chỉ cấu trúc chứa vùng đọc/ghi. Một Binder transaction có thể gồm nhiều bước chờ phản hồi. Không thể đếm số lần gọi giao diện lập trình [API](../tu-dien/README.md#api) (Application Programming Interface) bằng cách đếm ioctl.

Trong hình, [client](../tu-dien/README.md#client) là bên yêu cầu, [server](../tu-dien/README.md#server) là bên xử lý. “Đồng bộ” nghĩa là bên gọi đợi câu trả lời trước khi tiếp tục.

[![Một Binder transaction đồng bộ](hinh/luong.svg)](hinh/luong.svg)

*Hình 2 · Một Binder transaction đồng bộ*

Chọn một thời điểm giữa bước 1 và 4. Khi client chờ, thread nào có thể tiếp tục xử lý?

## Khi có VM

`/dev/binder` là [device node](../tu-dien/README.md#device-node). `/proc` cho phép đọc thông tin kernel. `head -n` giới hạn số dòng in ra.

Dùng [ADB](../tu-dien/README.md#adb) (Android Debug Bridge) để liên lạc với thiết bị. Phần sau `adb shell` chạy trên Android.

```bash
adb shell uname -r
adb shell ls -l /dev/binder
adb shell head -n 8 /proc/meminfo
adb shell head -n 6 /proc/mounts
```

**Tự kiểm.** Vì sao driver có mặt mà app vẫn lỗi? Điểm truy cập có thể đã tồn tại nhưng cần kiểm tra thêm quyền, process HAL, đăng ký Binder và [backend](../tu-dien/README.md#backend). Nếu thấy `Permission denied` (bị từ chối quyền), ghi danh tính của [shell](../tu-dien/README.md#shell) và đối tượng bị từ chối trước khi kết luận driver hỏng.

---

**Mở mã nguồn** · [SYSCALLS.TXT](../../bionic/libc/SYSCALLS.TXT) · [IPCThreadState.cpp](../../frameworks/native/libs/binder/IPCThreadState.cpp)

[← Phần cứng, firmware và BSP](../01-phan-cung-bsp/README.md) · [Mục lục](../README.md) · [Process, thread và bộ nhớ →](../03-process-thread-memory/README.md)
