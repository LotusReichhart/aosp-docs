# 17 · Điều tra lỗi build, boot và runtime

[Mục lục](../README.md) · [Từ điển](../tu-dien/README.md) · [Tra lệnh](../tu-dien/lenh.md) · [Giáo trình trang 25](../AOSP_Giao_trinh_Chinh_quy_v2.pdf#page=25) · [Cách chạy lệnh](../README.md#chay-lenh) · [Hai hình trên một trang](../hinh/so-do-aosp-16.pdf#page=22)

Trước hết, xác định lỗi xảy ra khi [build](../tu-dien/README.md#build), khi [boot](../tu-dien/README.md#boot) hay trong lúc [runtime](../tu-dien/README.md#runtime). [log](../tu-dien/README.md#log) ở mỗi giai đoạn trả lời một câu hỏi khác nhau.

Ghi [target](../tu-dien/README.md#target), mã định danh phiên bản Git (thường gọi là [SHA](../tu-dien/README.md#sha) (Secure Hash Algorithm)), thao tác tái hiện và lỗi quan sát được. Đặt hai giả thuyết có dự đoán khác nhau rồi chọn phép đo phân biệt. Chỉ đổi một yếu tố sau khi đã lưu đối chứng.

Một [module](../tu-dien/README.md#module) cho phép bạn chọn riêng thành phần cần build, ví dụ `m CarSettings`. [RAM](../tu-dien/README.md#ram) (Random Access Memory) giữ mã và dữ liệu đang dùng. Hình dưới minh họa [Ninja](../tu-dien/README.md#ninja), công cụ chạy các tác vụ build. `FAILED` nghĩa là một tác vụ không hoàn tất thành công.

[![Nhiều dòng FAILED có thể cùng một nguyên nhân](hinh/minh-hoa.svg)](hinh/minh-hoa.svg)

*Hình 1 · Nhiều dòng FAILED có thể cùng một nguyên nhân*

## Thực hành trên mã nguồn

Khi thẩm định [checkout](../tu-dien/README.md#checkout), tệp error.log có các dòng FAILED cho [CarSystemUI](../tu-dien/README.md#carsystemui), module giao diện hệ thống của xe, và nhiều mục khác. Xem thông báo kết thúc trước khi sửa mã.

Lệnh [rg](../tu-dien/README.md#rg) (ripgrep) tìm chữ trong tệp. Tùy chọn `-n` in cả số dòng để bạn mở đúng chỗ trong mã.

```bash
if test -f out/error.log; then
    rg '^(FAILED:|Error:)' out/error.log | cut -c1-150 | head -20
fi
if test -f out/soong.log; then
    tail -n 30 out/soong.log | cut -c1-180
fi
rg -n 'waitForConnected|Failed to connect|addService' device/google/cuttlefish/guest/hals/vehicle/VehicleService.cpp
```

**Đọc kết quả.** `action cancelled when ninja exited` nghĩa là tác vụ bị hủy khi Ninja thoát. Tìm chẩn đoán sớm hơn, lỗi [I/O](../tu-dien/README.md#io) (Input/Output), tín hiệu dừng hoặc bằng chứng [OOM](../tu-dien/README.md#oom) (Out of Memory). Trong [shell](../tu-dien/README.md#shell) đã chọn đúng đích, [m](../tu-dien/README.md#m-build) thực sự chạy build. `mktemp` tạo tệp tạm, `tee` vừa hiển thị vừa lưu log. `pipefail` giúp giữ lỗi nếu bước build thất bại.

```bash
log=$(mktemp "$HOME/aaos-build.XXXXXX")
echo "$log"
(set -o pipefail; m -j2 2>&1 | tee "$log")
```

Hình theo dấu gói ứng dụng [APK](../tu-dien/README.md#apk) (Android Package) từ [host](../tu-dien/README.md#host) tới Android trong [guest](../tu-dien/README.md#guest). [PRODUCT_PACKAGES](../tu-dien/README.md#product_packages) chọn module, `installed-files` liệt kê tệp được cài và [fingerprint](../tu-dien/README.md#fingerprint) nhận diện bản build. `pm path` hỏi đường dẫn gói cho từng [user](../tu-dien/README.md#user). [lunch](../tu-dien/README.md#lunch) chọn cấu hình. [Intent](../tu-dien/README.md#intent) là thông điệp yêu cầu mở ứng dụng, [Launcher](../tu-dien/README.md#launcher) là màn hình chính.

[![Build xong nhưng không thấy ứng dụng](hinh/luong.svg)](hinh/luong.svg)

*Hình 2 · Build xong nhưng không thấy ứng dụng*

Bắt đầu ở máy build, sau đó mới chuyển sang guest. Ghi lại bước đầu tiên quan sát khác dự đoán.

## Khi có VM

[getprop](../tu-dien/README.md#getprop) đọc thuộc tính, [am](../tu-dien/README.md#am) hỏi người dùng hiện tại, [logcat](../tu-dien/README.md#logcat) in log. `crash` chỉ sự cố dừng bất thường. [gRPC](../tu-dien/README.md#grpc) là công nghệ gọi thủ tục từ xa mà dịch vụ xe dùng để kết nối với phần mô phỏng.

Dùng [ADB](../tu-dien/README.md#adb) (Android Debug Bridge) để liên lạc với thiết bị. Phần sau `adb shell` chạy trên Android.

```bash
adb shell getprop ro.build.fingerprint
adb shell am get-current-user
adb shell pm path --user current com.mybrand.platforminfo
adb logcat -b crash -d | tail -40
adb logcat -b all -d | grep -E 'Vehicle Service Ready|Failed to connect to GRPC' | tail
```

| Quan sát | Phép đo kế tiếp |
|---|---|
| Không biết module | Kiểm tra tên, danh sách tệp Android.bp, [namespace](../tu-dien/README.md#namespace) và [visibility](../tu-dien/README.md#visibility) của module |
| Undefined symbol (thiếu hàm hoặc biến) | Kiểm tra [symbol](../tu-dien/README.md#symbol), [ABI](../tu-dien/README.md#abi) (Application Binary Interface) và biến thể thư viện liên kết |
| APK có trên host, mất trên guest | So PRODUCT_PACKAGES, installed-files, fingerprint và user |
| [VHAL](../tu-dien/README.md#vhal) (Vehicle Hardware Abstraction Layer) không đăng ký | So trạng thái dịch vụ `init.svc`, log gRPC, sự cố, log [AVC](../tu-dien/README.md#avc) (Access Vector Cache) và [manifest](../tu-dien/README.md#manifest) |
| [ANR](../tu-dien/README.md#anr) (Application Not Responding) nhưng [CPU](../tu-dien/README.md#cpu) (Central Processing Unit) ít bận | Trong [trace](../tu-dien/README.md#trace), tìm [thread](../tu-dien/README.md#thread) chờ [Binder](../tu-dien/README.md#binder), I/O hoặc [lock](../tu-dien/README.md#lock) |

**Bài nộp.** Viết một giả thuyết có thể bác bỏ. Ví dụ nếu chỉ sai user thì đúng package phải tồn tại ở user khác trên cùng build. Không chia sẻ [bugreport](../tu-dien/README.md#bugreport), khóa, định danh hoặc log thô ra ngoài môi trường lab.

---

**Mở mã nguồn** · [VehicleService.cpp](../../device/google/cuttlefish/guest/hals/vehicle/VehicleService.cpp)

[← Đọc SELinux denial và kiểm tra nhãn](../16-selinux/README.md) · [Mục lục](../README.md) · [AVB, OTA, Virtual A/B và Mainline →](../18-avb-ota-apex/README.md)
