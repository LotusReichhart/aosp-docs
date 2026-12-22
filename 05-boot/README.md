# 05 · Từ reset đến Launcher

[Mục lục](../README.md) · [Từ điển](../tu-dien/README.md) · [Tra lệnh](../tu-dien/lenh.md) · [Giáo trình trang 9](../AOSP_Giao_trinh_Chinh_quy_v2.pdf#page=9) · [Cách chạy lệnh](../README.md#chay-lenh) · [Hai hình trên một trang](../hinh/so-do-aosp-16.pdf#page=6)

Sau khi [reset](../tu-dien/README.md#reset), [boot](../tu-dien/README.md#boot) bắt đầu. Đích trong bài là [Launcher](../tu-dien/README.md#launcher), ứng dụng màn hình chính đảm nhận vai trò [HOME](../tu-dien/README.md#home).

1. [firmware](../tu-dien/README.md#firmware) và [bootloader](../tu-dien/README.md#bootloader) chuẩn bị môi trường, chọn và xác minh boot image.
2. [kernel](../tu-dien/README.md#kernel) khởi tạo bộ nhớ, [scheduler](../tu-dien/README.md#scheduler) và [driver](../tu-dien/README.md#driver). Kernel chạy [init](../tu-dien/README.md#init), process đầu tiên có PID [PID](../tu-dien/README.md#pid) (Process Identifier) bằng 1.
3. init [mount](../tu-dien/README.md#mount) các [filesystem](../tu-dien/README.md#filesystem) cần thiết để truy cập tệp, nạp chính sách bảo mật [SELinux](../tu-dien/README.md#selinux) (Security-Enhanced Linux) rồi xử lý các tệp cấu hình [rc](../tu-dien/README.md#rc). Lệnh [exec](../tu-dien/README.md#exec) có thể thay chương trình đang chạy mà giữ nguyên PID.

Trong tệp rc, `service` khai báo cách chạy một chương trình. Một [action](../tu-dien/README.md#action) chứa nhóm lệnh cần chạy. [trigger](../tu-dien/README.md#trigger) xác định sự kiện hoặc điều kiện để init thực hiện nhóm lệnh đó.

[![Ba giai đoạn của init](hinh/minh-hoa.svg)](hinh/minh-hoa.svg)

*Hình 1 · Ba giai đoạn của init*

Trong sơ đồ tiếp theo, [Zygote](../tu-dien/README.md#zygote) tạo process con bằng thao tác [fork](../tu-dien/README.md#fork). Process [system_server](../tu-dien/README.md#system_server) chạy nhiều dịch vụ hệ thống. [Activity](../tu-dien/README.md#activity) là thành phần hiển thị giao diện ứng dụng.

<details>
<summary>Xem thêm sơ đồ tương tác giữa init, Zygote, system_server và HOME</summary>

```mermaid
sequenceDiagram
    participant K as Kernel
    participant I as init (PID 1)
    participant Z as Zygote
    participant S as system_server
    participant H as HOME
    K->>I: Chạy init
    I->>I: Mount sớm, SELinux, đọc rc
    I->>Z: start zygote
    Z->>S: forkSystemServer
    S->>S: Đưa các dịch vụ lên theo pha
    S->>Z: Yêu cầu tạo process HOME nếu cần
    Z->>H: Fork ứng dụng
    S->>H: Yêu cầu chạy Activity
```

Đây là ví dụ cần tạo process mới cho HOME. Dịch vụ viết bằng [native](../tu-dien/README.md#native) có thể chạy song song. Thời điểm xuất hiện [UI](../tu-dien/README.md#ui) (User Interface) còn phụ thuộc người dùng, màn hình và cấu hình khởi động.

</details>

## Thực hành trên mã nguồn

`FirstStageMain` xử lý giai đoạn đầu, `SetupSelinux` thiết lập bảo mật, `SecondStageMain` xử lý giai đoạn sau. [app_process64](../tu-dien/README.md#app_process64) là chương trình khởi chạy môi trường Android 64 bit, [ZygoteInit](../tu-dien/README.md#zygoteinit) là lớp khởi tạo Zygote, còn [SystemServer](../tu-dien/README.md#systemserver) là lớp khởi động dịch vụ trong process system_server.

Lệnh [rg](../tu-dien/README.md#rg) (ripgrep) tìm chữ trong tệp. Tùy chọn `-n` in cả số dòng để bạn mở đúng chỗ trong mã.

```bash
rg -n 'FirstStageMain|SetupSelinux|SecondStageMain' system/core/init/main.cpp
rg -n 'zygote-start|start zygote|ro.zygote' system/core/rootdir/init.rc
rg -n 'service zygote|start-system-server' system/core/rootdir/init.zygote64.rc
rg -n 'forkSystemServer|com.android.server.SystemServer' frameworks/base/core/java/com/android/internal/os/ZygoteInit.java
rg -n 'start(Bootstrap|Core|Other)Services' frameworks/base/services/java/com/android/server/SystemServer.java
rg -n 'sys.boot_completed' frameworks/base/services/core/java/com/android/server/am/ActivityManagerService.java
```

**Đọc kết quả.** Chạy theo thứ tự trigger → start → app_process64 → ZygoteInit → SystemServer. Đọc nhánh xử lý tham số trong main.cpp thay vì suy ra thứ tự thời gian từ thứ tự dòng. Tìm thêm mô tả action, class và restart trong [init README](../../system/core/init/README.md).

Khi đọc [log](../tu-dien/README.md#log), xem `sys.boot_completed` là dấu hiệu hệ thống báo hoàn tất khởi động.

Trong hình, [userspace](../tu-dien/README.md#userspace) là nơi ứng dụng và dịch vụ chạy ngoài kernel. [runtime](../tu-dien/README.md#runtime) là môi trường thực thi, [HAL](../tu-dien/README.md#hal) (Hardware Abstraction Layer) là lớp giao tiếp với phần cứng.

[![Từ reset đến giao diện HOME](hinh/luong.svg)](hinh/luong.svg)

*Hình 2 · Từ reset đến giao diện HOME*

Đánh dấu bước cuối có bằng chứng trong log boot của bạn. Những bước sau đó còn cần kiểm tra gì?

## Khi có VM

[getprop](../tu-dien/README.md#getprop) đọc thuộc tính hệ thống, [pidof](../tu-dien/README.md#pidof) tìm PID và [logcat](../tu-dien/README.md#logcat) đọc log. `-b events` chọn vùng sự kiện, `-d` in dữ liệu đang có rồi thoát.

Dùng [ADB](../tu-dien/README.md#adb) (Android Debug Bridge) để liên lạc với thiết bị. Phần sau `adb shell` chạy trên Android.

```bash
adb shell getprop ro.zygote
adb shell getprop init.svc.zygote
adb shell pidof system_server
adb shell getprop sys.boot_completed
adb logcat -b events -d -v threadtime | grep -E 'boot_progress|am_proc_start' | head -30
adb shell cmd package resolve-activity --brief --user current -a android.intent.action.MAIN -c android.intent.category.HOME
```

**Bài nộp.** Ghi ba mốc có [timestamp](../tu-dien/README.md#timestamp) cùng nguồn log. Nếu log đã xoay vòng, ghi thiếu dữ kiện. Khi hoạt ảnh khởi động lặp nhưng ADB đã kết nối, kiểm tra xem PID system_server có thay đổi và [crash](../tu-dien/README.md#crash) buffer của logcat có ghi lỗi hay không. Nếu boot_completed bằng 1 mà chưa thấy UI, kiểm tra HOME, user và display tiếp.

---

**Mở mã nguồn** · [main.cpp](../../system/core/init/main.cpp) · [init.rc](../../system/core/rootdir/init.rc) · [ZygoteInit.java](../../frameworks/base/core/java/com/android/internal/os/ZygoteInit.java) · [SystemServer.java](../../frameworks/base/services/java/com/android/server/SystemServer.java)

[← ART, Zygote và system service](../04-art-system-services/README.md) · [Mục lục](../README.md) · [Treble, GKI và ranh giới tương thích →](../06-treble-gki/README.md)
