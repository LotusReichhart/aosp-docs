# 03 · Process, thread và bộ nhớ

[Mục lục](../README.md) · [Từ điển](../tu-dien/README.md) · [Tra lệnh](../tu-dien/lenh.md) · [Giáo trình trang 7](../AOSP_Giao_trinh_Chinh_quy_v2.pdf#page=7) · [Cách chạy lệnh](../README.md#chay-lenh) · [Hai hình trên một trang](../hinh/so-do-aosp-16.pdf#page=4)

Khi Android chạy ứng dụng, nó tạo một [Process](../tu-dien/README.md#process) với không gian địa chỉ riêng. Mỗi [file descriptor](../tu-dien/README.md#file-descriptor) là một số mà process dùng để truy cập tệp hoặc kết nối đã mở. Một process có thể có nhiều [thread](../tu-dien/README.md#thread) chạy các công việc khác nhau. Chúng dùng chung [heap](../tu-dien/README.md#heap) để lưu đối tượng, nhưng mỗi thread có [stack](../tu-dien/README.md#stack) riêng để theo dõi chuỗi lời gọi hàm của mình.

[UI](../tu-dien/README.md#ui) thread (User Interface) có thể phải chờ [lock](../tu-dien/README.md#lock) mà [worker](../tu-dien/README.md#worker) thread đang giữ khi xử lý tác vụ nền. Vì vậy ngay cả khi [CPU](../tu-dien/README.md#cpu) (Central Processing Unit) còn rảnh, ứng dụng vẫn có thể bị báo [ANR](../tu-dien/README.md#anr) (Application Not Responding), tức không phản hồi đúng hạn.

Giả sử A có 6 [MiB](../tu-dien/README.md#mib) (Mebibyte) riêng, B có 2 MiB riêng và cả hai cùng dùng 8 MiB. Một MiB bằng 1.048.576 byte. Chỉ xét các trang đang nằm trong [RAM](../tu-dien/README.md#ram) (Random Access Memory), còn gọi là trang [resident](../tu-dien/README.md#resident).

| Cách đo | Quy tắc tính | A | B |
|---|---|---|---|
| [RSS](../tu-dien/README.md#rss) (Resident Set Size) | Mỗi process tính trọn vùng chung | 14 MiB | 10 MiB |
| [PSS](../tu-dien/README.md#pss) (Proportional Set Size) | Mỗi bên tính một nửa vùng chung | 10 MiB | 6 MiB |
| [USS](../tu-dien/README.md#uss) (Unique Set Size) | Chỉ tính phần riêng | 6 MiB | 2 MiB |

[GC](../tu-dien/README.md#gc) (Garbage Collection) thu hồi bộ nhớ của đối tượng không còn được dùng. Khi thiếu RAM, dịch vụ nền [lmkd](../tu-dien/README.md#lmkd) (Low Memory Killer Daemon) có thể kết thúc process ít quan trọng.

[![Vì sao cộng RSS lại thừa 8 MiB?](hinh/minh-hoa.svg)](hinh/minh-hoa.svg)

*Hình 1 · Vì sao cộng RSS lại thừa 8 MiB?*

## Thực hành trên mã nguồn

`psi_` dẫn tới [PSI](../tu-dien/README.md#psi) (Pressure Stall Information), chỉ số đo thời gian công việc bị trì hoãn vì thiếu tài nguyên. `kill_heaviest` liên quan lựa chọn process để giải phóng bộ nhớ.

Lệnh [rg](../tu-dien/README.md#rg) (ripgrep) tìm chữ trong tệp. Tùy chọn `-n` in cả số dòng để bạn mở đúng chỗ trong mã.

```bash
rg -n 'psi_|pressure|kill_heaviest' system/memory/lmkd/README.md | head -12
rg -n 'getTotalPss|getTotalPrivateDirty|getTotalRss' frameworks/base/core/java/android/os/Debug.java
rg -n 'package=' packages/apps/Car/Settings/AndroidManifest.xml
```

**Đọc kết quả.** Phân biệt PSI của toàn hệ thống với PSS của một process cụ thể, nhận diện bằng [PID](../tu-dien/README.md#pid) (Process Identifier).

[Intent](../tu-dien/README.md#intent) là thông điệp yêu cầu mở Cài đặt. [package](../tu-dien/README.md#package) xác định ứng dụng nào xử lý yêu cầu này. [ps](../tu-dien/README.md#ps) liệt kê process và luồng, [pidof](../tu-dien/README.md#pidof) tìm PID theo tên, [dumpsys](../tu-dien/README.md#dumpsys) in thông tin chẩn đoán. `meminfo` chọn báo cáo bộ nhớ. `resolve-activity` tìm màn hình xử lý yêu cầu. `-T` giúp xem [TID](../tu-dien/README.md#tid) (Thread Identifier) để phân biệt từng thread.

[![Đo bộ nhớ của cùng một process](hinh/luong.svg)](hinh/luong.svg)

*Hình 2 · Đo bộ nhớ của cùng một process*

Ghi PID ở mỗi lần đo. Chỉ so sánh các mẫu thuộc cùng process và cùng trạng thái giao diện.

## Khi có VM

Dùng [ADB](../tu-dien/README.md#adb) (Android Debug Bridge) để liên lạc với thiết bị. Phần sau `adb shell` chạy trên Android.

```bash
adb shell cmd package resolve-activity --brief --user current -a android.settings.SETTINGS
adb shell ps -A -T | grep -F com.android.car.settings
adb shell am start --user current -a android.settings.SETTINGS
adb shell pidof com.android.car.settings
adb shell dumpsys meminfo com.android.car.settings
```

Nếu intent ở dòng đầu ra package khác, thay package trong các lệnh đo. Trước khi mở có thể chưa có process. Sau khi mở, đo lại lúc rảnh và sau ba vòng vào/ra cùng màn hình. Đối chiếu PID để phát hiện process khởi động lại.

**Bài nộp.** Lập bảng thời điểm, PID, PSS, native heap và Java heap. Native heap ghi nhận bộ nhớ cấp phát động từ mã native. Java heap chứa các đối tượng do ART quản lý. PSS tăng một lần có thể do nạp tài nguyên hoặc thay đổi số bên chia sẻ. Để kiểm tra giả thuyết [memory leak](../tu-dien/README.md#memory-leak), tìm xu hướng tăng lặp lại ở cùng trạng thái và các đối tượng còn bị giữ.

---

**Mở mã nguồn** · [README.md](../../system/memory/lmkd/README.md) · [Debug.java](../../frameworks/base/core/java/android/os/Debug.java)

[← Linux kernel và system call](../02-linux-kernel/README.md) · [Mục lục](../README.md) · [ART, Zygote và system service →](../04-art-system-services/README.md)
